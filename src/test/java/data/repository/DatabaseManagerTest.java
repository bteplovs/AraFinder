package data.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
/**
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
        void testConnectionWorks() throws Exception {
            try (Connection conn = databaseManager.connect()) {
                assertNotNull(conn);
                assertFalse(conn.isClosed());
            }
        }

        @Test
        public void testRunSQL() throws SQLException{

            databaseManager.runSql("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            databaseManager.runSql("INSERT INTO test (name) VALUES ('Alice')");


            try (Connection conn = databaseManager.connect(); Statement stmt = conn.createStatement()) {

                // test does table exist have expected rows
                ResultSet rs = stmt.executeQuery("SELECT name FROM test WHERE id = 1");
                assertTrue(rs.next());
                assertEquals("Alice", rs.getString("name"));
                assertFalse(rs.next(), "Should only be one row");

            } catch (SQLException e) {
                System.out.println(e.getMessage());
                fail();
            }
        }


        @Test
        public void testRunSQLWithArgs() throws SQLException{

            databaseManager.runSql("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            databaseManager.runSql("INSERT INTO test (name) VALUES (?)","Alice");

            try (Connection conn = databaseManager.connect(); Statement stmt = conn.createStatement()) {

                // test does table exist have expected rows
                ResultSet rs = stmt.executeQuery("SELECT name FROM test WHERE id = 1");
                assertTrue(rs.next());
                assertEquals("Alice", rs.getString("name"));
                assertFalse(rs.next(), "Should only be one row");

            } catch (SQLException e) {
                System.out.println(e.getMessage());
                fail();
            }
        }



        @Test
        void testRunSqlFromFile() throws SQLException, IOException {
            databaseManager.runSqlFromFile("test.sql");

            try (Connection conn = databaseManager.connect(); Statement stmt = conn.createStatement()) {

                // test does table exist have expected rows
                ResultSet rs = stmt.executeQuery("SELECT name FROM test WHERE id = 1");
                assertTrue(rs.next());
                assertEquals("Alice", rs.getString("name"));
                assertFalse(rs.next(), "Should only be one row");
            } catch (SQLException e) {
                System.out.println(e.getMessage());
                fail();
            }
        }


    }

    @Nested
    class UnitTests {

        @Mock
        private Connection connection;

        @Spy
        private DatabaseManager databaseManager;

        @BeforeEach
        public void setUp() {
            MockitoAnnotations.openMocks(this);
            databaseManager = Mockito.spy(new DatabaseManager());

            doReturn(connection).when(databaseManager).connect();
        }

        @Test
        void testConnectionWorks() {
            assertEquals(connection, databaseManager.connect());
        }

        @Test
        void testRunSQL() throws SQLException {

            PreparedStatement preparedStatement = Mockito.mock(PreparedStatement.class);
            doReturn(preparedStatement).when(connection).prepareStatement(Mockito.anyString());

            String query = "Select * FROM test";

            databaseManager.runSql(query);

            verify(connection).prepareStatement(query);
            verify(preparedStatement).execute();
        }

        @Test
        void testRunSQLWithCorrectArgs() throws SQLException {

            PreparedStatement preparedStatement = Mockito.mock(PreparedStatement.class);
            doReturn(preparedStatement).when(connection).prepareStatement(Mockito.anyString());

            String query = "INSERT INTO users (name, age) VALUES (?, ?)";

            databaseManager.runSql(query, "Alice", 30);

            verify(connection).prepareStatement(query);
            verify(preparedStatement).setObject(1, "Alice");
            verify(preparedStatement).setObject(2, 30);
            verify(preparedStatement).execute();
        }


        @Test
        void testRunSQLWithIncorrectNumberOfArgs() {
            assertThrows(IllegalArgumentException.class, () -> databaseManager.runSql("Select * FROM test", 30));
            assertThrows(IllegalArgumentException.class, () -> databaseManager.runSql("INSERT INTO users (name, age) VALUES (?, ?)", 30));
            assertThrows(IllegalArgumentException.class, () -> databaseManager.runSql("INSERT INTO users (name, age) VALUES (?, ?)", "Hello World",20,20));
        }

        @Test
        void testRunSqlFromFile() throws SQLException, IOException {
            PreparedStatement preparedStatement = Mockito.mock(PreparedStatement.class);
            doReturn(preparedStatement).when(connection).prepareStatement(Mockito.anyString());

            databaseManager.runSqlFromFile("test.sql");

            verify(connection).setAutoCommit(false);
            verify(connection).prepareStatement("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            verify(connection).prepareStatement("INSERT INTO test (name) VALUES ('Alice')");
        }

        @Test
        void testRunSqlFromFileWithComments() throws SQLException, IOException {
            PreparedStatement preparedStatement = Mockito.mock(PreparedStatement.class);
            doReturn(preparedStatement).when(connection).prepareStatement(Mockito.anyString());

            databaseManager.runSqlFromFile("test_comment.sql");

            verify(connection).setAutoCommit(false);
            verify(connection).prepareStatement("CREATE TABLE test (id INTEGER PRIMARY KEY, name TEXT)");
            verify(connection).prepareStatement("INSERT INTO test (name) VALUES ('Alice')");
        }

    }
}
*/

