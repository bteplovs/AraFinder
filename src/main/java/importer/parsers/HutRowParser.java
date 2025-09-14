package importer.parsers;

import data.Hut;
import data.Point;
import importer.ParserUtils;
import importer.RowParseException;
import importer.RowParser;
import importer.ParserUtils.*;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;

import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;



public class HutRowParser implements RowParser<Hut> {

    private static final String HEADER_NAME = "name";
    private static final String HEADER_PLACE = "place";
    private static final String HEADER_REGION = "region";
    private static final String HEADER_BOOKABLE = "bookable";
    private static final String HEADER_FACILITIES = "facilities";
    private static final String HEADER_URL_WEBSITE = "url_website";
    private static final String HEADER_URL_THUMBNAIL = "url_thumbnail";
    private static final String HEADER_LAT = "lat";
    private static final String HEADER_LONG = "long";

    @Override
    public Hut parse(Row row, Map<String, Integer> headerMap) throws RowParseException {

        /* -- Extract data into local variables -- */
        String name = ParserUtils.getStringValue(row, headerMap, HEADER_NAME);
        String place = ParserUtils.getStringValue(row, headerMap, HEADER_PLACE);
        String region = ParserUtils.getStringValue(row, headerMap, HEADER_REGION);
        Boolean bookable = ParserUtils.getBooleanValue(row, headerMap, HEADER_BOOKABLE);
        String facilitiesStr = ParserUtils.getStringValue(row, headerMap, HEADER_FACILITIES);
        String urlWebsite = ParserUtils.getStringValue(row, headerMap, HEADER_URL_WEBSITE);
        URL thumbnail = ParserUtils.getURLValue(row, headerMap, HEADER_URL_THUMBNAIL);
        String url = ParserUtils.getStringValue(row, headerMap, HEADER_URL_THUMBNAIL);
        Double lat = ParserUtils.getNumericValue(row, headerMap, HEADER_LAT);
        Double lon = ParserUtils.getNumericValue(row, headerMap, HEADER_LONG);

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

        Point location = new Point(lat, lon);
        Set<String> facilities = ParserUtils.parseCsvToSet(facilitiesStr);

        return new Hut(0, name, "", location, urlWebsite, thumbnail, region, place, bookable, facilities);
    }


}
