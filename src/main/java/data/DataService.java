package data;

import data.dao.Dao;
import data.dao.WalkingRouteDao;

public class DataService {

    private WalkingRouteDao walkingRouteDao;

    public DataService() {
        this.walkingRouteDao = new WalkingRouteDao();
        System.out.println(walkingRouteDao.getAll().get(100));
    }

    public WalkingRouteDao getWalkingRouteDao() {
        return walkingRouteDao;
    }
}
