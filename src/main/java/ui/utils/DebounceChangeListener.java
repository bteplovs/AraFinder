package ui.utils;

import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

public abstract class DebounceChangeListener<T> implements ChangeListener<T> {

    private final PauseTransition pause = new PauseTransition(javafx.util.Duration.seconds(0.3));
    private T value;

    public DebounceChangeListener() {
        this.pause.setOnFinished(
                event -> {
                    onChanged(value);
                });
    }

    @Override
    public void changed(ObservableValue<? extends T> observableValue, T t, T t1) {
        this.value = t1;
        pause.playFromStart();
    }

    public abstract void onChanged(T value);
}
