package data;

import data.repository.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Iterator;
import java.util.Map;
import java.util.stream.Stream;


//@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DatabaseDaoTest extends DaoTest {
    @TempDir
    static Path tempDir;
    static int testCount = 0;
    @Override
    protected Dao getEmptyDao() {
        return new DatabaseDao(new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("database_dao_test_" + testCount++ + ".db")), false);
    }
}
