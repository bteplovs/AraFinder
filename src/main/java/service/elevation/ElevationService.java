package service.elevation;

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
     * @return result.elevation the elevation from the response OR if the response fails, then a Nan of type Double
     */
    public ElevationService(OpenTopoClient openTopoClient) {
        this.openTopoClient = openTopoClient;
    }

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
