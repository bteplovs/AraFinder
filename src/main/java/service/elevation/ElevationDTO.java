package service.elevation;

import com.google.gson.annotations.SerializedName;

import java.util.List;


/**
 * Data Transfer Object (DTO) for deserializing the JSON response from the Open Topo Data public API which queries the NZ DEM 8m data set
 * <p>
 * This class and its nested static classes map to the structure of the JSON
 * @see <a> https://www.opentopodata.org/datasets/nzdem/ </a>
 */

public class ElevationDTO {

    public String status;
    public List<Result> results;

    public static class Result {
        public double elevation;
        public Location location;
        public String dataset;
    }

    public static class Location {
        @SerializedName("lat")
        public double lat;
        @SerializedName("lon")
        public double lon;

    }
}
