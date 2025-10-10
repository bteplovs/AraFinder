import torch
import torch.nn as nn
import torch.nn.functional as F


class Chomp1d(nn.Module):
    """
    Removes the RH side padding to keep convolutions casual

    so given a Conv1d with padding P and dilation D, output has P extra steps
    that would leak into future info, this slices them off to avoid data leakage
    """
    def __init__(self, chomp_size): super().__init__(); self.chomp_size = chomp_size
    def forward(self, x): return x[:, :, :-self.chomp_size].contiguous() if self.chomp_size > 0 else x


class TemporalBlock(nn.Module):

    """
    Residual dilated 1D convolution block with casual padding , GELU and channel dropout

    Flow:
        Conv1d -> Chomp1d -> GELU -> Dropout2d
        Conv1d -> Chomp1d -> GELU -> Dropout2d
    + residual
    -> GELU

    Design:
        Padding: kernel size - 1 * dilation then chomped by chomp1d to ensure no data leakage
        Dropout2d: zeroes entire channels
        Residual path: path stabilises deep stacks
    """
    def __init__(self, n_inputs, n_outputs, kernel_size, dilation, dropout):
        """

        :param n_inputs: input channels
        :param n_outputs: output channels
        :param kernel_size: Conv1d kernel size
        :param dilation: dilation for both convolutions
        :param dropout:
        """
        super().__init__()
        padding = (kernel_size - 1) * dilation
        self.conv1 = nn.Conv1d(n_inputs, n_outputs, kernel_size, padding=padding, dilation=dilation)
        self.chomp1 = Chomp1d(padding)
        self.act1 = nn.GELU()
        self.dropc1 = nn.Dropout2d(p=dropout)  # channel dropout
        self.conv2 = nn.Conv1d(n_outputs, n_outputs, kernel_size, padding=padding, dilation=dilation)
        self.chomp2 = Chomp1d(padding)
        self.act2 = nn.GELU()
        self.dropc2 = nn.Dropout2d(p=dropout)
        self.downsample = nn.Conv1d(n_inputs, n_outputs, 1) if n_inputs != n_outputs else None
        self._init()


    def _init(self):

        for m in [self.conv1, self.conv2]:
            nn.init.kaiming_normal_(m.weight, nonlinearity='linear')
            if m.bias is not None: nn.init.zeros_(m.bias)
        if self.downsample is not None:
            nn.init.kaiming_normal_(self.downsample.weight, nonlinearity='linear')
            if self.downsample.bias is not None: nn.init.zeros_(self.downsample.bias)

    def forward(self, x):
        """
        :param x: [B, C_in, T]
        :return: tensor: [B, C_out, T]
        """
        out = self.conv1(x)
        out = self.chomp1(out)
        out = self.act1(out)
        out = self.dropc1(out.unsqueeze(-1)).squeeze(-1)  # channel dropout
        out = self.conv2(out)
        out = self.chomp2(out)
        out = self.act2(out)
        out = self.dropc2(out.unsqueeze(-1)).squeeze(-1)
        res = x if self.downsample is None else self.downsample(x)
        return F.gelu(out + res)
