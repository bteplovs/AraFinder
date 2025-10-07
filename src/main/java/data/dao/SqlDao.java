package data.dao;

import data.dao.builder.Builder;
import data.filter.SqlSpecification;
import java.util.List;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * SqlDao describes the required CRUD operations for interacting with data in the database, including
 * filtering it using {@link SqlSpecification} built into {@link SqlCondition}.
 * @param <T> The object
 * @param <B> The builder typed used to create/update the object
 */
@NotNullByDefault
public interface SqlDao<T, B extends Builder<T>> {

    /**
     * @param filter The Specification for creating the filter.
     * @return A list of all objects that match the filter
     */
    List<T> get(SqlSpecification<T> filter);

    /**
     * @return All saved objects
     */
    List<T> getAll();

    /**
     * @return null if no object with that id exists in the database, otherwise it returns object with that id.
     */
    @Nullable
    T getById(int id);

    /**
     * Create a builder for building a new type of this object. The built object will be saved upon calling {@link Builder#build()} and have a new unique id.
     * There are no requirements on the lifecycle of the builder, you may keep it around for a while or even never call {@link Builder#build()} on it
     * @return A new builder for building a new object.
     */
    B create();

    /**
     * Creates all objects in the list.
     * Used for batching a bunch of creations for performance.
     * Objects with an id of -1 are assigned new ids by the database. Because of this, you should not use the list passed
     * to this method after you call it as the ids may have changed.
     * If any objects currently in the database have unique properties (id and typically location) that are identical to
     * the saved ones, those are overwritten.
     *
     * @throws UnsupportedOperationException if this Dao type does not support mass creation.
     */
    void createAll(List<T> list);

    /**
     * Create a builder for updating the given object. The modified object will be saved upon calling build().
     * There are no requirements on the lifecycle of the builder, you may keep it around for a while or even never call {@link Builder#build()} on it.
     * Note that any parameters you do not explicitly set will be set to the values in the object you pass it, not their current values in the database.
     * @param t The object to update.
     * @return A builder prefilled with the existing values of from {@code t}. Upon building the object will be saved, or be scheduled to be saved very shortly in the case of concurrent saving.
     */
    B update(T t);

    /** @param list The list of things to delete */
    void delete(List<T> list);

    /** @param t The object to delete */
    default void delete(T t) {
        delete(List.of(t));
    }

    /** @see Builder */
    abstract class BaseBuilder<T> implements Builder<T> {
        /** The unique id of the object being built. null if this object is new and so has no known id yet. */
        @Nullable protected final Integer id;

        /** Make a builder for an existing object with an existing id */
        protected BaseBuilder(int id) {
            this.id = id;
        }

        /** Make a builder with a new object with no existing id */
        protected BaseBuilder() {
            this.id = null;
        }
    }
}
