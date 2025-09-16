package data.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;
import org.sql2o.Connection;
import org.sql2o.Query;
import org.sql2o.Sql2o;
import org.sql2o.Sql2oException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DatabaseManagerTest {

    @Nested
    class IntegrationTests {


        @TempDir
        Path tempDir;

        private static final String DATABASE_NAME = "test_database.db";

        private DatabaseManager databaseManager;

        @BeforeEach
        public void setUp() {
            Path dbFile = tempDir.resolve(DATABASE_NAME);
            String dbUrl = "jdbc:sqlite:" + dbFile.toString();

            databaseManager = new DatabaseManager(dbUrl);
        }

        @Test
        public void testRunSQL() throws Sql2oException {

            databaseManager.runSql("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            databaseManager.runSql("INSERT INTO test (name) VALUES ('Alice')");


            try (Connection conn = databaseManager.getSql2o().open()) {


                List<String> names = conn.createQuery("SELECT name FROM test WHERE id = 1").executeAndFetch(String.class);

                assertEquals("Alice", names.getFirst());
                assertNotEquals(0, names.size(), "Should only be one row");

            } catch (Sql2oException e) {
                System.out.println(e.getMessage());
                fail();
            }
        }


        @Test
        public void testRunSQLWithArgs() throws Sql2oException {

            databaseManager.runSql("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");

            Map<String, Object> args = Map.of("name", "Alice");
            databaseManager.runSql("INSERT INTO test (name) VALUES (:name)", args);

            try (Connection conn = databaseManager.getSql2o().open()) {
                List<String> names = conn.createQuery("SELECT name FROM test WHERE id = 1").executeAndFetch(String.class);

                assertEquals("Alice", names.getFirst());
                assertEquals(1, names.size(), "Should only be one row");
            } catch (Sql2oException e) {
                System.out.println(e.getMessage());
                fail();
            }
        }

        @Test
        public void testRunBatchedSql() throws Sql2oException {

            databaseManager.runSql("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");

            List<Map<String, Object>> batchedParams = List.of(Map.of("name", "Alice"), Map.of("name", "Bob"), Map.of("name", "Brian"));
            databaseManager.runBatchedSql("INSERT INTO test (name) VALUES (:name)", batchedParams);

            try (Connection conn = databaseManager.getSql2o().open()) {
                List<String> names = conn.createQuery("SELECT name FROM test").executeAndFetch(String.class);

                assertEquals("Alice", names.get(0));
                assertEquals("Bob", names.get(1));
                assertEquals("Brian", names.get(2));
                assertEquals(3, names.size(), "Should only be one row");
            } catch (Sql2oException e) {
                System.out.println(e.getMessage());
                fail();
            }
        }

        @Test
        public void testQuerySqlSql() throws Sql2oException {

            databaseManager.runSql("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            databaseManager.runSql("INSERT INTO test (name) VALUES ('Alice')");
            databaseManager.runSql("INSERT INTO test (name) VALUES ('Bob')");
            databaseManager.runSql("INSERT INTO test (name) VALUES ('Brian')");

            List<String> names = databaseManager.querySql("SELECT name FROM test WHERE id = (:id)", Map.of("id", 1), rs -> rs.getString("name"));

            assertEquals("Alice", names.getFirst());

        }


        @Test
        void testRunSqlFromFile() throws Sql2oException, IOException {
            databaseManager.runSqlFromFile("test.sql");

            try (Connection conn = databaseManager.getSql2o().open()) {
                List<String> names = conn.createQuery("SELECT name FROM test WHERE id = 1").executeAndFetch(String.class);

                assertEquals("Alice", names.getFirst());
                assertNotEquals(0, names.size(), "Should only be one row");
            } catch (Sql2oException e) {
                System.out.println(e.getMessage());
                fail();
            }
        }

        @Test
        void testIsTableEmptyWhenIs() throws Sql2oException {
            databaseManager.runSql("CREATE TABLE empty_table (id INTEGER PRIMARY KEY, name TEXT)");

            boolean isTableEmpty = databaseManager.isTableEmpty("empty_table");

            assertTrue(isTableEmpty);
        }

        @Test
        void testIsTableEmptyWhenIsNot() throws Sql2oException {
            databaseManager.runSql("CREATE TABLE empty_table (id INTEGER PRIMARY KEY, name TEXT)");
            databaseManager.runSql("INSERT INTO empty_table (name) VALUES ('Alice')");

            boolean isTableEmpty = databaseManager.isTableEmpty("empty_table");

            assertFalse(isTableEmpty);
        }


    }

    @Nested
    class UnitTests {

        @Mock
        private Sql2o mockSql2o;

        @Spy
        private DatabaseManager databaseManager;

        @BeforeEach
        public void setUp() {
            MockitoAnnotations.openMocks(this);
            databaseManager = Mockito.spy(new DatabaseManager());

            doReturn(mockSql2o).when(databaseManager).getSql2o();
        }

        @Test
        void testRunSQL() throws Sql2oException {
            Connection conn = mock(Connection.class);
            Query query = mock(Query.class);

            when(mockSql2o.open()).thenReturn(conn);
            when(conn.createQuery(anyString())).thenReturn(query);

            String sql = "CREATE TABLE test1 (id INTEGER PRIMARY KEY AUTOINCREMENT);";

            databaseManager.runSql(sql);

            verify(conn).createQuery(sql);
            verify(query).executeUpdate();
        }

        @Test
        void testRunSQLWithCorrectArgs() throws Sql2oException {

            Connection conn = mock(Connection.class);
            Query query = mock(Query.class);

            when(mockSql2o.open()).thenReturn(conn);
            when(conn.createQuery(anyString())).thenReturn(query);

            Map<String, Object> args = Map.of("name", "Alice", "age", 30);
            String sql = "INSERT INTO users (name, age) VALUES (:name, :age)";

            databaseManager.runSql(sql, args);

            verify(conn).createQuery(sql);
            verify(query).addParameter("name", args.get("name"));
            verify(query).addParameter("age", args.get("age"));
            verify(query).executeUpdate();
        }


        @Test
        void testRunSQLWithEmptySql() {
            assertThrows(IllegalArgumentException.class, () -> databaseManager.runSql(null));
            assertThrows(IllegalArgumentException.class, () -> databaseManager.runSql(""));
            assertThrows(IllegalArgumentException.class, () -> databaseManager.runSql(" "));
        }

        @Test
        void testRunSqlFromFile() throws Sql2oException, IOException {

            Connection conn = mock(Connection.class);
            Query query1 = mock(Query.class);
            Query query2 = mock(Query.class);

            when(mockSql2o.beginTransaction()).thenReturn(conn);
            when(conn.createQuery(anyString())).thenReturn(query1).thenReturn(query2);

            databaseManager.runSqlFromFile("test.sql");

            verify(conn).createQuery("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            verify(query1).executeUpdate();
            verify(conn).createQuery("INSERT INTO test (name) VALUES ('Alice')");
            verify(query2).executeUpdate();
        }

        @Test
        void testRunSqlFromFileWithComments() throws Sql2oException, IOException {
            Connection conn = mock(Connection.class);
            Query query1 = mock(Query.class);
            Query query2 = mock(Query.class);

            when(mockSql2o.beginTransaction()).thenReturn(conn);
            when(conn.createQuery(anyString())).thenReturn(query1).thenReturn(query2);

            databaseManager.runSqlFromFile("test.sql");

            verify(conn).createQuery("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            verify(query1).executeUpdate();
            verify(conn).createQuery("INSERT INTO test (name) VALUES ('Alice')");
            verify(query2).executeUpdate();
        }

        @Test
        void testRunBatchedSql() throws Sql2oException {
            Connection conn = mock(Connection.class);
            Query query = mock(Query.class);

            when(mockSql2o.beginTransaction()).thenReturn(conn);
            when(conn.createQuery(anyString())).thenReturn(query);

            // language=SQLite
            String sql = "INSERT INTO test (name) VALUES (:name)";

            List<Map<String, Object>> batchedParams = List.of(Map.of("name", "Alice"), Map.of("name", "Brian"));

            databaseManager.runBatchedSql(sql, batchedParams);

            InOrder inOrder = inOrder(query);

            // For first batch
            inOrder.verify(query).addParameter("name", batchedParams.get(0).get("name"));
            inOrder.verify(query).addToBatch();

            // For second batch
            inOrder.verify(query).addParameter("name", batchedParams.get(1).get("name") );
            inOrder.verify(query).addToBatch();

            inOrder.verify(query).executeBatch();

            verify(conn).commit();


        }

    }
}


