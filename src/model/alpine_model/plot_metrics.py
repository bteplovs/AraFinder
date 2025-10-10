import matplotlib
matplotlib.use("macosx")
import matplotlib.pyplot as plt

# --- Epochs ---
epochs = list(range(1, 12))  # 1–11

# --- Losses ---
train_loss = [2.5530, 1.9182, 1.8042, 1.7593, 1.7260,
              1.7029, 1.6851, 1.6695, 1.6556, 1.6417, 1.6298]
val_loss   = [3.8004, 3.3749, 3.2922, 3.2261, 3.2121,
              3.1627, 3.1379, 3.1568, 3.1409, 3.1497, 3.1425]

# --- Temperature MAE ---
temp_h1_6   = [0.316, 0.222, 0.202, 0.195, 0.184, 0.186, 0.182, 0.177, 0.176, 0.176, 0.174]
temp_h7_24  = [0.346, 0.284, 0.271, 0.264, 0.256, 0.254, 0.253, 0.254, 0.250, 0.249, 0.248]
temp_h25_48 = [0.395, 0.339, 0.330, 0.326, 0.324, 0.318, 0.318, 0.319, 0.317, 0.316, 0.315]

# --- Rain Brier ---
rain_h1_6   = [0.159, 0.103, 0.108, 0.093, 0.088, 0.097, 0.090, 0.083, 0.087, 0.089, 0.085]
rain_h7_24  = [0.203, 0.164, 0.168, 0.166, 0.165, 0.161, 0.163, 0.157, 0.151, 0.163, 0.155]
rain_h25_48 = [0.235, 0.221, 0.207, 0.212, 0.223, 0.203, 0.217, 0.207, 0.192, 0.211, 0.210]


def plot_metric(values_list, labels, title, ylabel, filename):
    plt.figure()
    for values, label in zip(values_list, labels):
        plt.plot(epochs, values, marker="o", label=label)
    plt.title(title)
    plt.xlabel("Epoch")
    plt.ylabel(ylabel)
    plt.legend()
    plt.grid(True, linestyle="--", alpha=0.5)
    plt.savefig(filename, dpi=200, bbox_inches="tight")
    plt.close()
    print(f"Saved {filename}")


if __name__ == "__main__":
    # Loss curves
    plot_metric([train_loss, val_loss],
                ["Train Loss", "Val Loss"],
                "Training & Validation Loss", "Loss",
                "../../artifacts/loss.png")

    # Temperature MAE
    plot_metric([temp_h1_6, temp_h7_24, temp_h25_48],
                ["h1-6", "h7-24", "h25-48"],
                "Temperature MAE", "MAE",
                "../../artifacts/temp_mae.png")

    # Rain Brier
    plot_metric([rain_h1_6, rain_h7_24, rain_h25_48],
                ["h1-6", "h7-24", "h25-48"],
                "Rain Brier Score", "Brier",
                "../../artifacts/rain_brier.png")
