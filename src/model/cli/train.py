from __future__ import annotations
import os
import torch
import torch.optim as optim
import pandas as pd
from torch.utils.data import DataLoader
from src.alpine_model.train_utils import train_epoch


from src.alpine_model import (
    FEATURE_COLS,
WeatherSeqDataset, JitteredWeatherSeqDataset,
split_by_time, build_scaler, standardize, compute_pos_weight, collate,
MultiTaskLoss, eval_epoch, export_onnx, TCN,
)

from src.alpine_model.utils import parse_args, set_seed, ensure_dir

def main():
    args = parse_args()
    set_seed(args.seed)
    ensure_dir(args.save_dir)
    device = torch.device(args.device)

    # Load & basic checks
    df = pd.read_csv(args.csv)
    missing = [c for c in FEATURE_COLS + ['site','dt','rain_1h','snow_1h','wind_u','wind_v','temp'] if c not in df.columns]
    if missing:
        raise ValueError(f"Missing required columns: {missing}")
    df = df.sort_values(['site','dt']).reset_index(drop=True)

    # Split
    train_df, val_df, test_df = split_by_time(df, args.train_start, args.train_end, args.val_start, args.val_end, args.test_start, args.test_end)

    # Scaler
    scaler = build_scaler(train_df)
    scaler.save(os.path.join(args.save_dir, 'scaler.json'))
    train_df = standardize(train_df, scaler)
    val_df   = standardize(val_df, scaler)
    test_df  = standardize(test_df, scaler)

    # Datasets / loaders (train uses jitter + aug)
    train_ds = JitteredWeatherSeqDataset(train_df, args.seq_len, stride=args.stride,
                                         jitter_back=2, time_mask_p=0.5, feat_mask_p=0.5,
                                         time_mask_frac=0.05, feat_mask_frac=0.05)
    val_ds   = WeatherSeqDataset(val_df,   args.seq_len, stride=args.stride)
    test_ds  = WeatherSeqDataset(test_df,  args.seq_len, stride=args.stride)

    if len(train_ds) == 0:
        raise RuntimeError("No training windows found. Check seq_len/stride/date ranges & per-site continuity.")

    train_loader = DataLoader(train_ds, batch_size=args.batch, shuffle=True,  num_workers=0, collate_fn=collate, drop_last=True)
    val_loader   = DataLoader(val_ds,   batch_size=args.batch, shuffle=False, num_workers=0, collate_fn=collate)
    test_loader  = DataLoader(test_ds,  batch_size=args.batch, shuffle=False, num_workers=0, collate_fn=collate)

    n_features = len(FEATURE_COLS)

    # Class imbalance weights from train
    rain_pos_w = compute_pos_weight(train_df['rain_1h'])
    snow_pos_w = compute_pos_weight(train_df['snow_1h'])
    print(f"pos_weight rain={rain_pos_w:.2f} | snow={snow_pos_w:.2f}")

    # Model / loss / opt
    model = TCN(in_channels=n_features, hidden=args.hidden, n_blocks=args.blocks,
                kernel_size=args.kernel, dropout=args.dropout).to(device)
    loss_fn = MultiTaskLoss(rain_pos_weight=rain_pos_w, snow_pos_weight=snow_pos_w,
                            spd_consistency_weight=0.10, horizon_weight_end=1.30).to(device)
    opt = optim.AdamW(model.parameters(), lr=args.lr, weight_decay=args.weight_decay)

    # One-Cycle LR
    steps_per_epoch = max(1, len(train_loader))
    sched = optim.lr_scheduler.OneCycleLR(
        opt, max_lr=args.lr, epochs=args.epochs, steps_per_epoch=steps_per_epoch,
        pct_start=0.15, div_factor=10.0, final_div_factor=1e3, three_phase=False
    )

    # SWA (optional)
    swa_model = None
    swa_start_epoch = max(2, int(args.epochs * 2 / 3)) if args.swa else None
    if args.swa:
        from torch.optim.swa_utils import AveragedModel
        swa_model = AveragedModel(model)

    # AMP policy: CUDA ok; MPS mixed precision is inconsistent, keep disabled by default
    use_amp = (device.type == 'cuda')

    # Resume (weights only; sched/opt re-created fresh to match One-Cycle)
    if args.resume and os.path.isfile(args.resume):
        print(f"Resuming from checkpoint: {args.resume}")
        ckpt = torch.load(args.resume, map_location=device)
        state_dict = ckpt["model_state_dict"]

        # Handle SWA checkpoints: strip "module." and drop "n_averaged"
        if any(k.startswith("module.") for k in state_dict.keys()):
            print("  Detected SWA checkpoint → stripping 'module.' prefixes")
            state_dict = {
                k.replace("module.", ""): v
                for k, v in state_dict.items()
                if not k.startswith("n_averaged")
            }

        model.load_state_dict(state_dict, strict=True)

    # Train loop
    history = {"epoch": [], "train_loss": [], "val_loss": [],
               "h1_6_temp": [], "h7_24_temp": [], "h25_48_temp": [],
               "h1_6_brier": [], "h7_24_brier": [], "h25_48_brier": [],
               "h1_6_wu": [], "h7_24_wu": [], "h25_48_wu": [],
               "h1_6_wv": [], "h7_24_wv": [], "h25_48_wv": [],
               "h1_6_wspd": [], "h7_24_wspd": [], "h25_48_wspd": []
               }

    best_val = float('inf')
    best_path = os.path.join(args.save_dir, 'model.pt')
    stale = 0

    for epoch in range(1, args.epochs + 1):
        tr = train_epoch(model, loss_fn, train_loader, opt, sched, device,
                         accum_steps=max(1, args.accum_steps),
                         grad_clip=args.grad_clip, progress=args.progress, use_amp=use_amp)

        va, va_metrics = eval_epoch(model, loss_fn, val_loader, device, progress=args.progress, desc=f'val (epoch {epoch:03d})')
        print(
            f"Epoch {epoch:03d} | train {tr:.4f} | val {va:.4f} | "
            f"T(MAE) h1-6 {va_metrics['h1_6_mae_temp']:.3f} / h7-24 {va_metrics['h7_24_mae_temp']:.3f} / h25-48 {va_metrics['h25_48_mae_temp']:.3f} | "
            f"Rain Brier h1-6 {va_metrics['h1_6_brier_rain']:.3f} / h7-24 {va_metrics['h7_24_brier_rain']:.3f} / h25-48 {va_metrics['h25_48_brier_rain']:.3f}"
        )

        history["epoch"].append(epoch); history["train_loss"].append(tr); history["val_loss"].append(va)
        history["h1_6_temp"].append(va_metrics["h1_6_mae_temp"])
        history["h7_24_temp"].append(va_metrics["h7_24_mae_temp"])
        history["h25_48_temp"].append(va_metrics["h25_48_mae_temp"])
        history["h1_6_brier"].append(va_metrics["h1_6_brier_rain"])
        history["h7_24_brier"].append(va_metrics["h7_24_brier_rain"])
        history["h25_48_brier"].append(va_metrics["h25_48_brier_rain"])
        history["h1_6_wu"].append(va_metrics["h1_6_mae_wu"])
        history["h7_24_wu"].append(va_metrics["h7_24_mae_wu"])
        history["h25_48_wu"].append(va_metrics["h25_48_mae_wu"])

        history["h1_6_wv"].append(va_metrics["h1_6_mae_wv"])
        history["h7_24_wv"].append(va_metrics["h7_24_mae_wv"])
        history["h25_48_wv"].append(va_metrics["h25_48_mae_wv"])

        history["h1_6_wspd"].append(va_metrics["h1_6_mae_spd"])
        history["h7_24_wspd"].append(va_metrics["h7_24_mae_spd"])
        history["h25_48_wspd"].append(va_metrics["h25_48_mae_spd"])

        # SWA update
        if args.swa and epoch >= swa_start_epoch:
            swa_model.update_parameters(model)

        # Early stopping & checkpoint
        if va < best_val - 1e-4:
            best_val = va; stale = 0
            torch.save({'model_state_dict': model.state_dict(),
                        'n_features': n_features, 'seq_len': args.seq_len}, best_path)
            print(f"  → saved new best to {best_path}")
        else:
            stale += 1
            if stale >= args.early_patience:
                print(f"Early stopping at epoch {epoch} (no val improvement for {args.early_patience} epochs)")
                break

    # SWA: batch-norm update + save averaged model (replacing best)
    if args.swa:
        from torch.optim.swa_utils import update_bn
        print("Updating BN stats for SWA model...")
        update_bn(train_loader, swa_model, device=device)
        torch.save({'model_state_dict': swa_model.state_dict(),
                    'n_features': n_features, 'seq_len': args.seq_len},
                   best_path)
        print(f"SWA model saved to {best_path}")

    # Save history & plots


    # Final test on best (or SWA) weights
    ckpt = torch.load(best_path, map_location=device)
    model.load_state_dict(ckpt['model_state_dict'])
    test_loss, test_metrics = eval_epoch(model, loss_fn, test_loader, device)
    print(
        f"Epoch {epoch:03d} | train {tr:.4f} | val {va:.4f}\n"
        f"  Temp MAE:    h1-6 {va_metrics['h1_6_mae_temp']:.3f} | "
        f"h7-24 {va_metrics['h7_24_mae_temp']:.3f} | "
        f"h25-48 {va_metrics['h25_48_mae_temp']:.3f}\n"
        f"  Wind U MAE:  h1-6 {va_metrics['h1_6_mae_wu']:.3f} | "
        f"h7-24 {va_metrics['h7_24_mae_wu']:.3f} | "
        f"h25-48 {va_metrics['h25_48_mae_wu']:.3f}\n"
        f"  Wind V MAE:  h1-6 {va_metrics['h1_6_mae_wv']:.3f} | "
        f"h7-24 {va_metrics['h7_24_mae_wv']:.3f} | "
        f"h25-48 {va_metrics['h25_48_mae_wv']:.3f}\n"
        f"  WindSpd MAE: h1-6 {va_metrics['h1_6_mae_spd']:.3f} | "
        f"h7-24 {va_metrics['h7_24_mae_spd']:.3f} | "
        f"h25-48 {va_metrics['h25_48_mae_spd']:.3f}\n"
        f"  Rain Brier:  h1-6 {va_metrics['h1_6_brier_rain']:.3f} | "
        f"h7-24 {va_metrics['h7_24_brier_rain']:.3f} | "
        f"h25-48 {va_metrics['h25_48_brier_rain']:.3f}\n"
        f"  Snow Brier:  h1-6 {va_metrics['h1_6_brier_snow']:.3f} | "
        f"h7-24 {va_metrics['h7_24_brier_snow']:.3f} | "
        f"h25-48 {va_metrics['h25_48_brier_snow']:.3f}\n"
        f"  Rain Amt MAE: h1-6 {va_metrics['h1_6_mae_rain_amt']:.3f} | "
        f"h7-24 {va_metrics['h7_24_mae_rain_amt']:.3f} | "
        f"h25-48 {va_metrics['h25_48_mae_rain_amt']:.3f}\n"
        f"  Snow Amt MAE: h1-6 {va_metrics['h1_6_mae_snow_amt']:.3f} | "
        f"h7-24 {va_metrics['h7_24_mae_snow_amt']:.3f} | "
        f"h25-48 {va_metrics['h25_48_mae_snow_amt']:.3f}"
    )

    if args.export_onnx:
        onnx_path = os.path.join(args.save_dir, 'alpine_weather.onnx')
        export_onnx(model, n_features, args.seq_len, onnx_path)


if __name__ == "__main__":
    main()