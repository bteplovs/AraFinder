package service.xlsximporter.parsers;

import data.model.Campsite;
import data.model.Point;
import java.net.URL;
import java.util.Map;
import java.util.Set;
import org.apache.poi.ss.usermodel.Row;
import service.xlsximporter.ParserUtils;
import service.xlsximporter.RowParseException;
import service.xlsximporter.RowParser;

public class CampsiteRowParser implements RowParser<Campsite> {

    private static final String HEADER_NAME = "name";
    private static final String HEADER_DESCRIPTION = "description";
    private static final String HEADER_REGION = "region";
    private static final String HEADER_BOOKABLE = "bookable";
    private static final String HEADER_FACILITIES = "facilities";
    private static final String HEADER_CATEGORY = "category";
    private static final String HEADER_ACTIVITIES = "activities";
    private static final String HEADER_ACCESS_BY = "access by";
    private static final String HEADER_URL_WEBSITE = "url_website";
    private static final String HEADER_URL_THUMBNAIL = "url_thumbnail";
    private static final String HEADER_LAT = "lat";
    private static final String HEADER_LONG = "long";
    private static final String HEADER_ELEVATION = "elevation_m";

    @Override
    public Campsite parse(Row row, Map<String, Integer> headerMap) throws RowParseException {

        /* -- Extract data into local variables -- */
        String name = ParserUtils.getStringValue(row, headerMap, HEADER_NAME);
        String description = ParserUtils.getStringValue(row, headerMap, HEADER_DESCRIPTION);
        String region = ParserUtils.getStringValue(row, headerMap, HEADER_REGION);
        Boolean bookable = ParserUtils.getBooleanValue(row, headerMap, HEADER_BOOKABLE);
        String category = ParserUtils.getStringValue(row, headerMap, HEADER_CATEGORY);
        String activitiesStr = ParserUtils.getStringValue(row, headerMap, HEADER_ACTIVITIES);
        String facilitiesStr = ParserUtils.getStringValue(row, headerMap, HEADER_FACILITIES);
        String accessByStr = ParserUtils.getStringValue(row, headerMap, HEADER_ACCESS_BY);
        String urlWebsite = ParserUtils.getStringValue(row, headerMap, HEADER_URL_WEBSITE);
        URL thumbnail = ParserUtils.getURLValue(row, headerMap, HEADER_URL_THUMBNAIL);
        Double lat = ParserUtils.getNumericValue(row, headerMap, HEADER_LAT);
        Double lon = ParserUtils.getNumericValue(row, headerMap, HEADER_LONG);
        Double elevation = ParserUtils.getNumericValue(row, headerMap, HEADER_ELEVATION);

        /* -- Validate -- */
        if (name == null || name.isEmpty()) {
            throw new RowParseException("Name is required");
        }
        if (lat == null || lon == null) {
            throw new RowParseException("Lat/Lon is required");
        }
        if (region == null || region.isEmpty()) {
            throw new RowParseException("Region is required");
        }

        /* -- Process where needs to be processed -- */

        Point location = new Point(lat, lon, elevation);
        Set<String> facilities = ParserUtils.parseCsvToSet(facilitiesStr);
        Set<String> accessBy = ParserUtils.parseCsvToSet(accessByStr);
        Set<String> activities = ParserUtils.parseCsvToSet(activitiesStr);

        return new Campsite(
                -1,
                name,
                description,
                location,
                urlWebsite,
                thumbnail,
                region,
                bookable,
                facilities,
                category,
                activities,
                accessBy);
    }
}
