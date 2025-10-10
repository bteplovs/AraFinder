import torch
import torch.nn as nn
import torch.nn.functional as F
from .blocks import TemporalBlock

class TCN(nn.Module):

    """
    The actual TCN model!

    Architecture:
        Stack of dilated 1D residual blocks over time
        Global feature aggregation via:
            * h_last - last time step features
            * h_avg - global average over time
        then a small fusion mlp and a linear head
        Output is reshaped to [B, 48, 8]

    Purpose:
        Dilated convolutional layers: capture long-term patterns
        Residual path: stabilise training
        h_last + h_avg: combines recency with longer-term patterns
    """
    def __init__(self, in_channels: int, hidden: int = 128, n_blocks: int = 4, kernel_size: int = 5, dropout: float = 0.1):
        """

        :param in_channels: number of features input per step
        :param hidden: channels inside the temporal block and fusion mlp
        :param n_blocks: the number of stacked temporal blocks; dilation grows as 2**b
        :param kernel_size: Convolution 1D kernel size within each block
        :param dropout: channel dropout prob within each block
        """
        super().__init__()
        layers = []
        channels = in_channels
        for b in range(n_blocks):
            layers.append(TemporalBlock(channels, hidden, kernel_size, dilation=2**b, dropout=dropout))
            channels = hidden
        self.network = nn.Sequential(*layers)
        self.pool = nn.AdaptiveAvgPool1d(1)
        self.fuse = nn.Linear(hidden * 2, hidden)
        self.head = nn.Linear(hidden, 48 * 8)

    def forward(self, x):
        """
        transposes to [B, T, F] for convolutional 1D layers, passes thru dilated TCN, aggregates last step features with
        global average, fuse with GELU MP, reshapes to horizons * targets
        :param x: Tensor to shape [B, T, F]
        :return: horizons * targets
        """
        x = x.transpose(1, 2)
        h = self.network(x)
        h_last = h[:, :, -1]
        h_avg  = self.pool(h).squeeze(-1)
        z = torch.cat([h_last, h_avg], dim=1)
        fused = F.gelu(self.fuse(z))
        out = self.head(fused).view(x.size(0), 48, 8)
        return out