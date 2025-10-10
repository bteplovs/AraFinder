
from dataclasses import dataclass
from typing import Dict, List
import json
import numpy as np
import pandas as pd

@dataclass
class Standardizer:
    """
    z-score scaler for pandas data frames:

    Stores per column mean and standard deviation computed on a dataframe and applies:
        z_score = (x - mean[c]) / standard deviation[c]

    Notes:
        columns must be numeric
        if a column has a standard deviation of 0 then defaults to 1
        only columns passed to 'fit' are transformed by 'transform'

    """

    mean: Dict[str, float]
    std: Dict[str, float]

    @staticmethod
    def fit(df: pd.DataFrame, cols: List[str]) -> 'Standardizer':
        """
        computes per col. mean and standard deviation on df[cols]
        :param df: source dataframe
        :param cols: columns to compute mean and standard deviation for
        :return: fitted scaler
        """
        mean, std = {}, {}
        for c in cols:
            x = df[c].astype(float).values
            m = float(np.nanmean(x))
            s = float(np.nanstd(x))
            if not np.isfinite(s) or s == 0.0:
                s = 1.0
            mean[c] = m; std[c] = s
        return Standardizer(mean, std)

    def transform(self, df: pd.DataFrame, cols: List[str]) -> pd.DataFrame:
        """
        Applies z-score normalisation to df[cols] using the stored mean and standard deviation
        :param df: the source dataframe
        :param cols: columns to transform
        :return: transformed dataframe
        """
        out = df.copy()
        for c in cols:
            x = out[c].astype(float).values
            out[c] = (x - self.mean[c]) / self.std[c]
        return out

    def save(self, path: str):
        """
        serialises the scaler to a json
        :param path: the path to output to
        :return: the scaler.json
        """
        with open(path, 'w') as f:
            json.dump({'mean': self.mean, 'std': self.std}, f)

    @staticmethod
    def load(path: str) -> 'Standardizer':
        """
        loads the scaler.json created by save()
        :param path: the path of the scaler.json
        :return: the scaler.json
        """
        with open(path, 'r') as f:
            obj = json.load(f)
        return Standardizer(obj['mean'], obj['std'])
