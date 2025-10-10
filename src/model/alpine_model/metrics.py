import torch
from tqdm.auto import tqdm


def bucket_slices():
    """
    horizon buckets for evaluation:
        broken into 1-6hr, 7-24hr, 25-48hr
    :return: the slices
    """
    return {'h1_6': slice(0, 6), 'h7_24': slice(6, 24), 'h25_48': slice(24, 48)}

def _mae(a, b):
    """
    computes the mean absolute error for regression metrics between two tensors - used for validation
    :param a: first tensor
    :param b: second tensor
    :return: the mean absolute error as a float
    """
    return float(torch.mean(torch.abs(a-b)).detach().cpu())

def _brier(logits, targets):
    """
    computes the brier score for classification metrics between sigmoid(logits) and targets
    :param logits:
    :param targets:
    :return: the brier score as a float
    """
    return float(torch.mean((torch.sigmoid(logits)-targets)**2).detach().cpu())


@torch.no_grad()
def eval_epoch(model, loss_fn, loader, device, progress=False, desc='val'):
    """
    evaluates an individual epoch
    :param model: the model that has been training
    :param loss_fn: the loss function
    :param loader: the loader
    :param device: the device (CPU / CUDA /
    :param progress: progress bar from tqdm
    :param desc: str label for progress bar
    :return: a mean loss: metrics dictionary bucketed into the time windows in bucket_slices()
    """
    model.eval()
    iterator = tqdm(loader, total=len(loader), desc=desc, leave=False) if progress else loader
    running = 0.0
    buckets = bucket_slices()
    agg = {k: {m:0.0 for m in ['mae_temp','mae_wu','mae_wv','mae_spd','brier_rain','brier_snow']} for k in buckets}
    counts = {k:0 for k in buckets}
    rain_amt_num = {k:0.0 for k in buckets}; rain_amt_den = {k:0 for k in buckets}
    snow_amt_num = {k:0.0 for k in buckets}; snow_amt_den = {k:0 for k in buckets}

    for X, Y in iterator:
        X = X.to(device); Y = Y.to(device)
        pred = model(X)
        loss, _ = loss_fn(pred, Y)
        running += loss.item() * X.size(0)

        temp_p,u_p,v_p,spd_p = pred[...,0],pred[...,1],pred[...,2],pred[...,3]
        rlog_p, rlog1p_p = pred[...,4], pred[...,5]
        slog_p, slog1p_p = pred[...,6], pred[...,7]
        temp_t,u_t,v_t,spd_t = Y[...,0],Y[...,1],Y[...,2],Y[...,3]
        rprob_t, rlog1p_t = Y[...,4], Y[...,5]
        sprob_t, slog1p_t = Y[...,6], Y[...,7]

        B = X.size(0)
        for name, sl in buckets.items():
            agg[name]['mae_temp'] += _mae(temp_p[:,sl], temp_t[:,sl]) * B
            agg[name]['mae_wu']   += _mae(u_p[:,sl],    u_t[:,sl])    * B
            agg[name]['mae_wv']   += _mae(v_p[:,sl],    v_t[:,sl])    * B
            agg[name]['mae_spd']  += _mae(spd_p[:,sl],  spd_t[:,sl])  * B
            agg[name]['brier_rain'] += _brier(rlog_p[:,sl], rprob_t[:,sl]) * B
            agg[name]['brier_snow'] += _brier(slog_p[:,sl], sprob_t[:,sl]) * B
            counts[name] += B
            rmask = (rprob_t[:,sl] > 0.5)
            if rmask.any():
                diff = torch.abs(rlog1p_p[:,sl][rmask] - rlog1p_t[:,sl][rmask]).detach().cpu()
                rain_amt_num[name] += float(diff.sum()); rain_amt_den[name] += int(diff.numel())
            smask = (sprob_t[:,sl] > 0.5)
            if smask.any():
                diff = torch.abs(slog1p_p[:,sl][smask] - slog1p_t[:,sl][smask]).detach().cpu()
                snow_amt_num[name] += float(diff.sum()); snow_amt_den[name] += int(diff.numel())

    metrics = {}
    for name in buckets:
        denom = max(1, counts[name])
        metrics[f'{name}_mae_temp'] = agg[name]['mae_temp']/denom
        metrics[f'{name}_mae_wu']   = agg[name]['mae_wu']/denom
        metrics[f'{name}_mae_wv']   = agg[name]['mae_wv']/denom
        metrics[f'{name}_mae_spd']  = agg[name]['mae_spd']/denom
        metrics[f'{name}_brier_rain'] = agg[name]['brier_rain']/denom
        metrics[f'{name}_brier_snow'] = agg[name]['brier_snow']/denom
        metrics[f'{name}_mae_rain_amt'] = rain_amt_num[name] / max(1, rain_amt_den[name])
        metrics[f'{name}_mae_snow_amt'] = snow_amt_num[name] / max(1, snow_amt_den[name])

    return running / len(loader.dataset), metrics
