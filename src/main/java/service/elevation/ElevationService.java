package service.elevation;

import com.google.gson.JsonSyntaxException;
import data.model.Point;
import java.io.IOException;
import java.net.URISyntaxException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ElevationService {

    private static final Logger logger = LogManager.getLogger(ElevationService.class);
    private final OpenTopoClient openTopoClient;

    /**
     * Constructs a new Elevation Service
     * @param openTopoClient The client used to fetch data from Open Topo NZ DEM 8m API
     */
    public ElevationService(OpenTopoClient openTopoClient) {
        this.openTopoClient = openTopoClient;
    }


    /**
     * Fetches the elevation for a given latitude and longitude
     * @param point the point to call to
     * @return result.elevation the elevation of the point OR a NaN if the request fails
     * @throws IOException                  if an I/O error occurs during the request, or if server returns none 200 SC
     * @throws URISyntaxException           if the API url is malformed
     * @throws InterruptedException         if the API is not configured
     * @throws JsonSyntaxException          if the API response body cannot be parsed into ElevationDTO object
     */
    public double getElevation(Point point)
            throws IOException, URISyntaxException, InterruptedException {

        try {
            ElevationDTO response =
                    openTopoClient.fetchElevation(point.latitude(), point.longitude());

            ElevationDTO.Result result = response.results.getFirst();
            return result.elevation;
        } catch (Exception e) {
            logger.warn("Failed to fetch elevation for location = {}", point, e);
            return Double.NaN;
        }
    }
}
