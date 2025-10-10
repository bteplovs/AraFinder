from __future__ import annotations
import argparse, os, random
import numpy as np
import pandas as pd
import torch

from src.alpine_model.config import DEFAULT_INPUT_SEQ_LEN

def parse_args():
    """
    These are the various arguments passed into the command line to adjust training however there are defaults set:
     --csv (str, required): Input CSV path.
     --train_start/end, --val_start/end, --test_start/end (str): for defining different values
     --seq_len: Input history length in hours.
     --stride: Window stride for dataset construction.
     --batch: Batch size.
     --epochs: Number of training epochs.
     --lr: Max LR for One-Cycle scheduler.
     --weight_decay: AdamW weight decay.
     --dropout: Model dropout rate.
     --hidden: Hidden channels in TCN blocks.
     --blocks: Number of TCN blocks.
     --kernel: Conv1d kernel size.
     --device: 'cuda' | 'mps' | 'cpu'.
     --save_dir: Output directory for artifacts.
     --progress: Show tqdm bars.
     --export_onnx: Export ONNX after training.
     --swa: Use SWA in last ~⅓ epochs.
     --early_patience: Early-stop patience on val loss.
     --grad_clip: Max grad norm; <=0 disables.
     --accum_steps: Grad accumulation steps.
     --seed: RNG seed.
     --resume: Checkpoint path to load weights.
     --no_plots: Skip plot generation.
    :return: the set of arguments
    """
    p = argparse.ArgumentParser()
    p.add_argument('--csv', type=str, required=True)
    p.add_argument('--train_start', type=str, default='2014-01-01')
    p.add_argument('--train_end', type=str, default='2021-12-31')
    p.add_argument('--val_start', type=str, default='2022-01-01')
    p.add_argument('--val_end', type=str, default='2023-12-31')
    p.add_argument('--test_start', type=str, default='2024-01-01')
    p.add_argument('--test_end', type=str, default='2024-12-31')
    p.add_argument('--seq_len', type=int, default=DEFAULT_INPUT_SEQ_LEN)
    p.add_argument('--stride', type=int, default=3)
    p.add_argument('--batch', type=int, default=64)
    p.add_argument('--epochs', type=int, default=8)
    p.add_argument('--lr', type=float, default=7e-4)
    p.add_argument('--weight_decay', type=float, default=8e-4)
    p.add_argument('--dropout', type=float, default=0.30)
    p.add_argument('--hidden', type=int, default=96)
    p.add_argument('--blocks', type=int, default=3)
    p.add_argument('--kernel', type=int, default=3)
    p.add_argument('--device', type=str, default='cuda' if torch.cuda.is_available()
    else ('mps' if torch.backends.mps.is_available() else 'cpu'))
    p.add_argument('--save_dir', type=str, default='./artifacts')
    p.add_argument('--progress', action='store_true')
    p.add_argument('--export_onnx', action='store_true')
    p.add_argument('--swa', action='store_true', help='enable SWA in last third of epochs')
    p.add_argument('--early_patience', type=int, default=4)
    p.add_argument('--grad_clip', type=float, default=1.0)
    p.add_argument('--accum_steps', type=int, default=1)
    p.add_argument('--seed', type=int, default=42)
    p.add_argument('--resume', type=str, default='')
    p.add_argument('--no_plots', action='store_true')
    return p.parse_args()


def set_seed(seed: int):
    """
    Seed RNG
    :param seed: seed value
    :return:  the seeds in random, np.random and torch.manual_seed
    """
    random.seed(seed)
    np.random.seed(seed)
    torch.manual_seed(seed)

def ensure_dir(directory: str):
    """
    Create a directory if it doesn't exist'
    :param directory: the directory
    :return: the directory path
    """
    os.makedirs(directory, exist_ok=True)

def dateTime_to_TimeSeries(series: pd.Series) -> pd.Series:
    """
    Convert a datetime to a pandas time stamp
    :param series: dateTime or numeric column
    :return: pd.Series timestamps
    """
    if np.issubdtype(series.dtype, np.number):
        return pd.to_datetime(series, unit='s', utc=True)
    return pd.to_datetime(series, utc=True)

