package data.dao.builder;

import org.jetbrains.annotations.Contract;

/**
 * @param <T> The type that this builder builds
 */
public interface Builder<T> {
    /**
     * When this method returns it is guaranteed that the object has been saved, or it is scheduled to be very soon (in case of saving off thread)
     * @return The object that has been built.
     */
    @Contract(mutates = "io")
    T build();
}
