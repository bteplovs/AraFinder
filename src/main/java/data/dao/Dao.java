package data.dao;

import filter.FilterParameters;

import java.util.List;
import java.util.Optional;

public interface Dao<T> {
    // TODO: use CompletableFuture for non blocking data retrieval
    List<T> get(FilterParameters filterParameters);
    List<T> getAll();
    void save(T t);
    void delete(T t);
    void deleteAll(FilterParameters filterParameters);
}
