import torch
from .config import OPSET_VERSION

def export_onnx(model, n_features: int, seq_len: int, out_path: str):
    """
    Export the model to .onnx format using the ONNX library
    :param model: the model to export
    :param n_features: the number of features the model has
    :param seq_len: the length of the input
    :param out_path: the path to output to
    :return: the model exported as .onnx format
    """
    model.eval()
    torch.onnx.export(model, out_path,
                      input_names=['x'], output_names=['y'],
                      dynamic_axes={'x': {0:'batch'}, 'y': {0:'batch'}},
                      opset_version=OPSET_VERSION)
    print(f"Exported ONNX to {out_path}")