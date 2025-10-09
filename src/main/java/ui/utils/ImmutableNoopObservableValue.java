package ui.utils;

import javafx.beans.InvalidationListener;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

/**
 * A utility interface for making an observable value that no-ops all observer related methods because it is immutable.
 * @param <T> Self type.
 */
public interface ImmutableNoopObservableValue<T extends ImmutableNoopObservableValue<T>>
        extends ObservableValue<T> {
    @Override
    default void addListener(ChangeListener<? super T> listener) {}

    @Override
    default void removeListener(ChangeListener<? super T> listener) {}

    @Override
    default void addListener(InvalidationListener listener) {}

    @Override
    default void removeListener(InvalidationListener listener) {}

    @Override
    @SuppressWarnings("unchecked")
    default T getValue() {
        return (T) this;
    }
}
