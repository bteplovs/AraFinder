from typing import List
import numpy as np
import pandas as pd
import torch
from torch.utils.data import Dataset

from .config import FEATURE_COLS, NO_SCALE_COLS
from .standardizer import Standardizer
from .utils import dateTime_to_TimeSeries


class WeatherSeqDataset(Dataset):
    """
    Windowed weather dataset for a sequence-to-forecast

    Given a time sorted Dataframe (it detects different sites) it produces:

    X: [seq_len, F] inputs where F is the features from FEATURE_COLS and seq_len is 168
    Y: [48, 8] outputs targets for steps 1.....48 (2 days) of
        [temp, wind_u, wind_v, wind_speed, rain_logit, rain_log1p, snow_logit, snow_log1p]
    """

    def __init__(self, df: pd.DataFrame, seq_len: int, stride: int = 1):
        """
        initialises the class
        :param df: the Dataframe
        :param seq_len: the sequence length
        :param stride: the skips
        """
        self.seq_len = int(seq_len)
        self.stride = max(1, int(stride))
        self.df = df.reset_index(drop=True)

        # Pre-extract arrays to numpy - performance based decision as pandas was too slow
        self.X = self.df[FEATURE_COLS].to_numpy(np.float32)
        self.temp   = self.df['temp'   ].to_numpy(np.float32)
        self.wind_u = self.df['wind_u' ].to_numpy(np.float32)
        self.wind_v = self.df['wind_v' ].to_numpy(np.float32)
        self.rain_1h = self.df['rain_1h'].to_numpy(np.float32)
        self.snow_1h = self.df['snow_1h'].to_numpy(np.float32)
        self.sites   = self.df['site'   ].to_numpy()

        self.indexes = self._build_indexes()


    def _build_indexes(self) -> List[int]:
        """
        Builds the end indices of valid windows (48 steps over the same site)
        :return: the indices of the valid windows
        """
        idxs = []
        T = len(self.df)
        # end index i is the last obs of the input window
        for i in range(self.seq_len - 1, T - 48, self.stride):
            start = i - self.seq_len + 1
            end_future = i + 48
            # enforce same site across history and future targets
            if np.all(self.sites[start:end_future + 1] == self.sites[i]):
                idxs.append(i)
        return idxs

    def __len__(self):
        """
        returns then length of the windows based on the indices
        :return: the length of the windows
        """
        return len(self.indexes)

    def _make_targets(self, i: int) -> np.ndarray:
        """
        make the target tensor for the steps 1...48 after index i

        For each step:
            temp - degrees Celsius
            wind_u, wind_v - vector components of wind
            wind_speed - sqrt(u^2 + v^2)
            rain prob - 1 if rain1h > 0 else 0
            rain log1p - log1p(max(0, rain1h))
            snow prob - 1 is snow1h> 0 else 0
            snow log1p - log1p(max(0, snow1h))

        :param i: the end of the input window
        :return: np.ndarray of [48, 8] targets
        """
        y = np.zeros((48, 8), dtype=np.float32)
        for h in range(1, 49):
            idx = i + h
            temp = self.temp[idx]
            u, v = self.wind_u[idx], self.wind_v[idx]
            spd = np.float32(np.sqrt(u*u + v*v))
            r = self.rain_1h[idx]; s = self.snow_1h[idx]
            r_prob = 1.0 if r > 0 else 0.0
            s_prob = 1.0 if s > 0 else 0.0
            y[h-1] = np.array([
                temp, u, v, spd,
                r_prob, np.log1p(max(r, 0.0)),
                s_prob, np.log1p(max(s, 0.0))
            ], dtype=np.float32)
        return y

    def __getitem__(self, k: int):
        """
        gets the k-th sample
        :param k: the index
        :return: the corresponding tuple (X: [seq_len, F], Y: [48, 8])
        """
        i = self.indexes[k]
        j0 = i - self.seq_len + 1
        x = self.X[j0:i+1]      # [T,F]
        y = self._make_targets(i)
        return x, y

class JitteredWeatherSeqDataset(WeatherSeqDataset):
    """
    Same as my WeatherSeqDataset class except with variability logic - this came as a solution to overfitting during the
    first training run - courtesy of OpenAI's fantastic LLMs

    The changes are:
        That it randomly shifts the end window by up to jitter_back, reduces overfitting
        Masks time which encourages the model to use a longer range scope to identify patterns
        Masks features which prevents the model from relying too heavily on a small group, or even one feature
    """

    def __init__(self, df, seq_len, stride=1, jitter_back=2, time_mask_p=0.5, feat_mask_p=0.5, time_mask_frac=0.05, feat_mask_frac=0.05):
        super().__init__(df, seq_len, stride)
        self.jitter_back = int(max(0, jitter_back))
        self.time_mask_p = float(time_mask_p)
        self.feat_mask_p = float(feat_mask_p)
        self.time_mask_frac = float(time_mask_frac)
        self.feat_mask_frac = float(feat_mask_frac)

    def __getitem__(self, k: int):
        """
        Gets a training sample with allowance for "jitter" changes
        :param k: the index
        :return: the corresponding tuple (X: [seq_len, F], Y: [48, 8])
        """

        i = self.indexes[k]
        if self.jitter_back > 0:
            # Shift the end of the window backward by up to jitter_back hours
            i = max(i - np.random.randint(0, self.jitter_back + 1), self.seq_len - 1)
        j0 = i - self.seq_len + 1
        x = self.X[j0:i+1].copy()
        y = self._make_targets(i)

        T, F = x.shape
        # Time mask
        if np.random.rand() < self.time_mask_p and T > 1:
            w = max(1, int(self.time_mask_frac * T))
            t0 = np.random.randint(0, T - w + 1)
            x[t0:t0+w, :] = 0.0
        # Feature mask
        if np.random.rand() < self.feat_mask_p and F > 1:
            kdrop = max(1, int(self.feat_mask_frac * F))
            cols = np.random.choice(F, kdrop, replace=False)
            x[:, cols] = 0.0
        return x, y


def split_by_time(df: pd.DataFrame, train_start, train_end, val_start, val_end, test_start, test_end):
    """
    splits the dataframe into training, validation and testing splits based on years (the input data is sequentially organised over all 5 sites
    so row wouldn't be logical)
    :param df: the dataframe
    :param train_start: the training start date
    :param train_end: the training end date
    :param val_start: the validation start date
    :param val_end: the validation end date
    :param test_start: the testing start date
    :param test_end: the testing end date
    :return: the partitioned dataframes
    """
    ts = dateTime_to_TimeSeries(df['dt'])
    df = df.assign(ts=ts)
    train = df[(df.ts >= pd.Timestamp(train_start, tz='UTC')) & (df.ts <= pd.Timestamp(train_end, tz='UTC'))].copy()
    val   = df[(df.ts >= pd.Timestamp(val_start,   tz='UTC')) & (df.ts <= pd.Timestamp(val_end,   tz='UTC'))].copy()
    test  = df[(df.ts >= pd.Timestamp(test_start,  tz='UTC')) & (df.ts <= pd.Timestamp(test_end,  tz='UTC'))].copy()
    return train.drop(columns=['ts']), val.drop(columns=['ts']), test.drop(columns=['ts'])

def build_scaler(train_df: pd.DataFrame) -> Standardizer:
    """
    fits a z-score to each column of the training dataframe except ones included in NO_SCALE_COLS
    :param train_df: the training dataframe
    :return: a scaled dataframe
    """
    cols = [c for c in FEATURE_COLS if c not in NO_SCALE_COLS]
    return Standardizer.fit(train_df, cols)

def standardize(df: pd.DataFrame, scaler: Standardizer) -> pd.DataFrame:
    """
    applies a standardizer to the dataframe except ones included in NO_SCALE_COLS
    :param df: the dataframe
    :param scaler: the fitted standardizer
    :return: a dataframe with scale columns
    """
    cols = [c for c in FEATURE_COLS if c not in NO_SCALE_COLS]
    return scaler.transform(df, cols)

def compute_pos_weight(amount_series: pd.Series) -> float:
    """
    computes the positive class weight for BCE using prevalence of >0 precipitation - applied only to our classification targets
    :param amount_series: series of rain_1h or snow_1h vals
    :return: the positive class weight using the formula below
    """
    # prevalence of >0
    p = float((amount_series > 0).mean() + 1e-6)
    return (1.0 - p) / p

def collate(batch):
    """
    converts a list of (X, Y) arrays into a stacked torch tensor where:
        X: [B, seq_len, F] , Y: [B, 48, 8]
    :param batch: list of X, Y tuples
    :return: tensors for X, Y
    """
    X = np.stack([b[0] for b in batch], axis=0)
    Y = np.stack([b[1] for b in batch], axis=0)
    return torch.from_numpy(X), torch.from_numpy(Y)

