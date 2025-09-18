package data;

import data.repository.DatabaseManager;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;


public class DatabaseDaoTest extends DaoTest {
    @TempDir
    static Path tempDir;// = Paths.get(System.getProperty("java.io.tmpdir")).resolve("DatabaseDaoTest");
    static int testCount = 0;
    @Override
    protected Dao getEmptyDao() {
        return new DatabaseDao(new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("database_dao_test_" + testCount++ + ".db")), false);
    }
}
