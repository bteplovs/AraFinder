package data;

import filter.FilterParameters;

import java.util.List;

public interface Dao<T> {
    // TODO: use CompletableFuture for non blocking data retrieval
    List<T> get(FilterParameters filterParameters);
    List<T> getAll();
    void save(T t);
    void delete(T t);
    void deleteAll(FilterParameters filterParameters);
}
