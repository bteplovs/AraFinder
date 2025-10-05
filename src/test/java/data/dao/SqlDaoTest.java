package data.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import data.dao.builder.Builder;
import data.model.Point;
import data.repository.DatabaseManager;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.io.TempDir;

@SuppressWarnings("NullableProblems")
public abstract class SqlDaoTest<T, B extends Builder<T>, S extends SqlDao<T, B>> {

    @TempDir static Path tempDir;
    protected final Point dissaPOINTment = new Point(-50.60362522772499, 165.9869932060928);
    protected final Point maraePoint = new Point(-35.2747458877657, 174.079156585252);

    protected S dao;

    @BeforeEach
    public void setup(TestInfo testInfo) {
        String name =
                (getClass().getName() + '_' + testInfo.getDisplayName())
                        .replaceAll("[^_\\-.$a-zA-Z0-9]+", "_");
        DatabaseManager database =
                new DatabaseManager(
                        "jdbc:sqlite:" + tempDir.resolve("database_dao_test_" + name + ".db"));
        dao = makeDao(database);
        fillDatabase(database);
    }

    protected abstract void fillDatabase(DatabaseManager database);

    protected abstract S makeDao(DatabaseManager database);

    @Test
    final void getById() {
        T obj = createObjectA();
        assertEquals(obj, dao.getById(getId(obj)));
    }

    @Test
    final void idsAreUnique() {
        T a = createObjectA();
        T b = createObjectB();

        assertNotEquals(getId(a), getId(b));
    }

    /** create an object for use in testing */
    protected abstract T createObjectA();

    /** create an object for use in testing that is distinct from {@link SqlDaoTest#createObjectA()} */
    protected abstract T createObjectB();

    /** create a distinct object for use in testing based on index i */
    protected abstract T createObjectI(int i);

    protected abstract int getId(T t);

    @Test
    final void getAll() {
        List<T> objs =
                IntStream.range(0, 25)
                        .sequential() // createObjectI has side effects so it must be not parallel
                        .mapToObj(this::createObjectI)
                        .sorted(Comparator.comparingInt(this::getId))
                        .toList();

        List<T> result = new ArrayList<>(dao.getAll());
        result.sort(Comparator.comparingInt(this::getId));
        assertEquals(objs, result);
    }

    @Test
    abstract void update();

    @Test
    final void deleteAll() {
        List<T> objs =
                IntStream.range(0, 25)
                        .sequential() // createObjectI has side effects so it must be not parallel
                        .mapToObj(this::createObjectI)
                        .sorted(Comparator.comparingInt(this::getId))
                        .toList();

        dao.delete(objs);
        assertEquals(List.of(), dao.getAll());
    }

    @Test
    final void deleteOne() {
        List<T> safe = new ArrayList<>(4);
        safe.add(createObjectI(1));
        T danger = createObjectA();
        safe.add(createObjectI(2));
        safe.add(createObjectB());

        dao.delete(danger);

        List<T> result = dao.getAll();
        safe.sort(Comparator.comparingInt(this::getId));
        result.sort(Comparator.comparingInt(this::getId));
        assertEquals(safe, result);
    }

    @Test
    final void deleteAllButOne() {
        List<T> danger = new ArrayList<>(4);
        danger.add(createObjectB());
        danger.add(createObjectI(1));
        T safe = createObjectA();
        danger.add(createObjectI(2));

        dao.delete(danger);

        List<T> result = dao.getAll();
        result.sort(Comparator.comparingInt(this::getId));
        assertEquals(List.of(safe), result);
    }
}
