package data.dao;

import data.dao.builder.Builder;
import data.filter.SqlSpecification;
import data.repository.DatabaseManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("NullableProblems")
public abstract class SqlDaoTest<T, B extends Builder<T>, S extends SqlDao<T, B>> {

    @TempDir
    static Path tempDir;
    static int testCount = 0;
    @BeforeEach
    void initTestInfo(TestInfo testInfo) {
        // replace all characters not in this whitelist with underscores so that its a valid file name
        name = testInfo.getDisplayName().replaceAll("[^_\\-.$a-zA-Z0-9]+", "_") + '_' + testCount++;
    }
    protected String name;
    protected DatabaseManager emptyDatabase() {
        return new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("database_dao_test_" + name + ".db"));
    }
}
