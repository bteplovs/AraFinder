package data.dao;

import data.filter.SqlSpecification;
import java.util.List;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * <h3>DESIGN NOTE:</h3>
 *
 * @param <T> The type of object this Dao is for
 * @param <F> The type of object this Dao filters by
 * @param <B> The type of the builder for this Dao
 */
@NotNullByDefault
public interface Dao<T, B extends Dao.Builder<T>> {

    /**
     * @param filter The object to filter by. How this filters is implementation dependent.
     * @return A list of all objects that match the filter
     */
    List<T> get(SqlSpecification<T> filter);

    /**
     * @return All saved objects
     */
    List<T> getAll();

    /**
     * @return null if no object with that id exists in the database.
     */
    @Nullable
    T getById(int id);

    /**
     * Create a builder for building a new type of this object. The built object will be saved upon calling build() and have a new unique id.
     * There are no requirements on the lifecycle of the builder, you may choose to never call build on it.
     * @return A new builder for building a new object.
     */
    B create();

    /**
     * Creates all objects in the list. Behaviour is undefined if the objects have duplicate ids or other unique properties.
     * Used for batching a bunch of creations for performance.
     */
    void createAll(List<T> list);

    /**
     * Create a builder for updating the given object. The modified built object will be saved upon calling build().
     * There are no requirements on the lifecycle of the builder, you may choose to never call build on it.
     * @param t The object to update.
     * @return A builder prefilled with the existing values of from {@code t}. Upon biu
     */
    B update(T t);

    void delete(List<T> t);

    /**
     * @param <T> The type that this builder builds
     */
    abstract class Builder<T> {
        /** The unique id of the object being built. null if this object is new and so has no known id yet. */
        @Nullable protected final Integer id;

        /** Make a builder for an existing object with an existing id */
        protected Builder(int id) {
            this.id = id;
        }

        /** Make a builder with a new object with no existing id */
        protected Builder() {
            this.id = null;
        }

        /**
         * When this method returns it is guaranteed that the object has been saved, or it is scheduled to be very soon (in case of saving off thread)
         * @return The object that has been built.
         */
        @Contract(mutates = "io")
        public abstract T build();
    }
}
