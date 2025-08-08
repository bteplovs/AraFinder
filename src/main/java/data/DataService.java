package data;

import data.dao.WalkingRouteDao;
import org.locationtech.proj4j.*;

import java.util.Objects;
import java.util.zip.ZipInputStream;

public class DataService {

    private WalkingRouteDao walkingRouteDao;

    public static final int HGT_SIZE = 3601; // SRTM1 one arc second

    public DataService() {
        this.walkingRouteDao = new WalkingRouteDao();
        System.out.println("Total walks loaded:" + walkingRouteDao.getAll().size());
    }

    public WalkingRouteDao getWalkingRouteDao() {
        return walkingRouteDao;
    }


    public static ProjCoordinate getWGS84Coordinates(double x, double y) {
        CRSFactory crsFactory = new CRSFactory();
        CoordinateReferenceSystem sourceCRS = crsFactory.createFromName("EPSG:2193"); // NZTM2000
        CoordinateReferenceSystem targetCRS = crsFactory.createFromName("EPSG:4326"); // WGS84

        CoordinateTransformFactory ctFactory = new CoordinateTransformFactory();
        CoordinateTransform transform = ctFactory.createTransform(sourceCRS, targetCRS);

        ProjCoordinate xy = new ProjCoordinate(x, y); // from
        ProjCoordinate latlon = new ProjCoordinate(); // to

        transform.transform(xy, latlon);
        return latlon;
    }


    public int getElevation(double x, double y) {
        ProjCoordinate latlong = getWGS84Coordinates(x, y);

        double latitude = latlong.y;
        double longitude = latlong.x;

        double latitudeFloor = Math.floor(Math.abs(latitude));
        double longitudeFloor = Math.floor(longitude);

        // fund the location of the byte within the hgt file
        double latitudeDiff = Math.abs(latitude) - latitudeFloor;
        double longitudeDiff = Math.abs(longitude) - longitudeFloor;

        int row = (int) ((latitudeDiff) * (HGT_SIZE - 1));
        int col = (int) (longitudeDiff * (HGT_SIZE - 1));

        String filename = String.format("S%.0fE%.0f.zip", latitudeFloor + 1, longitudeFloor);

        try (ZipInputStream zis = new ZipInputStream(Objects.requireNonNull(getClass().getResourceAsStream("/data/HGT/" + filename)))) {
            zis.getNextEntry();
            byte[] data = zis.readAllBytes();

            int bytePosition = ((row * HGT_SIZE) + col) * 2;
            short elevation = (short) (data[bytePosition] << 8 | data[bytePosition + 1]);

            zis.closeEntry();
            return elevation;
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error Reading ZIP file:" + e.getMessage());
        }
        return -1;
    }
}
