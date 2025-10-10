import torch.nn as nn
from tqdm.auto import tqdm

def train_epoch(model, loss_fn, loader, opt, sched, device,
                accum_steps=1, grad_clip=1.0, progress=False, use_amp=False):
    """
    Runs one epoch
    :param model: model to train
    :param loss_fn: the loss function
    :param loader: the data loader
    :param opt: optimiser for updates
    :param sched: learning rate scheduler stepping after each epoch
    :param device: CPU/CUDA/MPS - this was an optimisation from initial epochs taking 10+ hrs, trained using CUDA (Nvidia)
    :param accum_steps: Gradient accumulation factor
    :param grad_clip: Max global gradient norm
    :param progress: wraps the loader in a tqdm progress bar
    :param use_amp: placeholder here
    :return:
    """
    model.train()
    running = 0.0
    iterator = tqdm(loader, total=len(loader), desc='train', leave=False) if progress else loader

    opt.zero_grad(set_to_none=True)
    for b, (X, Y) in enumerate(iterator, start=1):
        X = X.to(device); Y = Y.to(device)

        pred = model(X)
        loss, _ = loss_fn(pred, Y)
        loss = loss / accum_steps
        loss.backward()

        if b % accum_steps == 0:
            nn.utils.clip_grad_norm_(model.parameters(), grad_clip)
            opt.step()
            sched.step()
            opt.zero_grad(set_to_none=True)

        running += loss.item() * X.size(0)

    return running / len(loader.dataset)