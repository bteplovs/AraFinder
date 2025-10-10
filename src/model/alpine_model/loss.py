import torch
import torch.nn as nn
import torch.nn.functional as F
class MultiTaskLoss(nn.Module):

    """
    The loss function for evaluating the general direction of model training by evaluating all targets in a single loss function:

        Targets:                Type/Loss Function
        0 - temp                regression (MSE)
        1 - wind_u              regression (MSE)
        2 - wind_v              regression (MSE)
        3 - wind_speed          regression (L1)
        4 - rain_logit          classification (BCEWithLogits - (Brier))
        5 - rain_log1p          regression (MSE)
        6 - snow_logit          classification (BCEWithLogits - (Brier))
        7 - snow_log1p          regression (MSE)
    """
    def __init__(self, rain_pos_weight: float = 1.0, snow_pos_weight: float = 1.0,
                 spd_consistency_weight: float = 0.1, horizon_weight_end: float = 1.3, device: str = 'cpu'):
        super().__init__()
        self.mse = nn.MSELoss(reduction='none')
        self.l1  = nn.L1Loss(reduction='none')
        # register pos_weight buffers to device; scalar tensors broadcast
        self.register_buffer('rain_pw', torch.tensor(rain_pos_weight, dtype=torch.float32))
        self.register_buffer('snow_pw', torch.tensor(snow_pos_weight, dtype=torch.float32))
        self.spd_cons_w = float(spd_consistency_weight)
        # horizon weights 1.0 -> horizon_weight_end across 48 steps
        h = torch.linspace(1.0, float(horizon_weight_end), 48)
        self.register_buffer('h_weights', h)

    def bce_logits(self, logits, targets, pos_weight):
        """
        Used to handle rare precipitation events as it can either be 0, minimal or a lot this was the appropriate way to
        handle them
        :param logits: the raw scores
        :param targets: the same in binary (0 or 1)
        :param pos_weight: scalar tensor
        :return:
        """
        loss = F.binary_cross_entropy_with_logits(logits, targets, reduction='none', pos_weight=pos_weight)
        return loss

    def forward(self, pred, target):
        """
        computes total loss and per-term logs
        :param pred: [B, 48, 8]
        :param target: [B, 48, 8]
        :return: scalar tensor and per-term logs
        """
        temp_p, u_p, v_p, spd_p = pred[..., 0], pred[..., 1], pred[..., 2], pred[..., 3]
        rain_logit_p, rain_log1p_p = pred[..., 4], pred[..., 5]
        snow_logit_p, snow_log1p_p = pred[..., 6], pred[..., 7]
        temp_t, u_t, v_t, spd_t = target[..., 0], target[..., 1], target[..., 2], target[..., 3]
        rain_prob_t, rain_log1p_t = target[..., 4], target[..., 5]
        snow_prob_t, snow_log1p_t = target[..., 6], target[..., 7]

        # horizon-weighted scalars
        hw = self.h_weights.view(1, 48)

        l_temp = (self.mse(temp_p, temp_t) * hw).mean()
        l_u = (self.mse(u_p,    u_t) * hw).mean()
        l_v = (self.mse(v_p,    v_t) * hw).mean()
        l_spd = (self.l1(spd_p,   spd_t) * hw).mean()

        l_rain_prob = (self.bce_logits(rain_logit_p, rain_prob_t, self.rain_pw) * hw).mean()
        l_snow_prob = (self.bce_logits(snow_logit_p, snow_prob_t, self.snow_pw) * hw).mean()

        # amount errors only on positive cases
        rain_mask = (rain_prob_t > 0.5)
        snow_mask = (snow_prob_t > 0.5)
        if rain_mask.any():
            l_rain_amt = (self.mse(rain_log1p_p[rain_mask], rain_log1p_t[rain_mask])).mean()
        else:
            l_rain_amt = torch.zeros([], device=pred.device)
        if snow_mask.any():
            l_snow_amt = (self.mse(snow_log1p_p[snow_mask], snow_log1p_t[snow_mask])).mean()
        else:
            l_snow_amt = torch.zeros([], device=pred.device)

        spd_from_uv = torch.sqrt(torch.clamp(u_p**2 + v_p**2, min=1e-6))
        l_cons = self.l1(spd_from_uv, spd_p).mean()

        loss = (
            1.00*l_temp + 0.50*l_u + 0.50*l_v + 0.75*l_spd +
            1.00*l_rain_prob + 0.60*l_rain_amt +
            1.00*l_snow_prob + 0.60*l_snow_amt +
            self.spd_cons_w * l_cons
        )
        logs = {
            'l_temp': float(l_temp.detach().item()), 'l_u': float(l_u.detach().item()),
            'l_v': float(l_v.detach().item()), 'l_spd': float(l_spd.detach().item()),
            'l_rain_prob': float(l_rain_prob.detach().item()), 'l_rain_amt': float(l_rain_amt.detach().item()),
            'l_snow_prob': float(l_snow_prob.detach().item()), 'l_snow_amt': float(l_snow_amt.detach().item()),
            'l_cons': float(l_cons.detach().item())
        }
        return loss, logs
