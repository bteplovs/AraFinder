package data;

public class SimpleDaoTest extends DaoTest {
    @Override
    protected Dao getEmptyDao() {
        return new SimpleDao();
    }
}
