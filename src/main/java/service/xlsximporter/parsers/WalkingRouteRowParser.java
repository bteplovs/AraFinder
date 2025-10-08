package service.xlsximporter.parsers;

import data.model.Difficulty;
import data.model.Point;
import data.model.WalkingRoute;
import java.net.URL;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import org.apache.poi.ss.usermodel.Row;
import service.CompletionTimeNormaliser;
import service.DifficultyNormaliser;
import service.WKTParser;
import service.xlsximporter.ParserUtils;
import service.xlsximporter.RowParseException;
import service.xlsximporter.RowParser;

public class WalkingRouteRowParser implements RowParser<WalkingRoute> {

    private static final String HEADER_ID = "route_id";
    private static final String HEADER_NAME = "name";
    private static final String HEADER_DESCRIPTION = "description";
    private static final String HEADER_REGION = "region";
    private static final String HEADER_DIFFICULTY = "difficulty";
    private static final String HEADER_COMPLETION_TIME = "completiontime";
    private static final String HEADER_LENGTH = "length_m";
    private static final String HEADER_URL_WEBSITE = "url_webpage";
    private static final String HEADER_URL_THUMBNAIL = "url_thumbnail";
    private static final String HEADER_ROUTE = "geometry_wkt_elevated";

    @Override
    public WalkingRoute parse(Row row, Map<String, Integer> headerMap) throws RowParseException {

        int route_id =
                Double.valueOf(ParserUtils.getStringValue(row, headerMap, HEADER_ID)).intValue();

        String name = ParserUtils.getStringValue(row, headerMap, HEADER_NAME);
        String description = ParserUtils.getStringValue(row, headerMap, HEADER_DESCRIPTION);
        String region = ParserUtils.getStringValue(row, headerMap, HEADER_REGION);
        String difficultyString = ParserUtils.getStringValue(row, headerMap, HEADER_DIFFICULTY);
        String completionTimeString =
                ParserUtils.getStringValue(row, headerMap, HEADER_COMPLETION_TIME);
        String urlWebsite = ParserUtils.getStringValue(row, headerMap, HEADER_URL_WEBSITE);
        URL thumbnail = ParserUtils.getURLValue(row, headerMap, HEADER_URL_THUMBNAIL);
        int length =
                Objects.requireNonNull(ParserUtils.getNumericValue(row, headerMap, HEADER_LENGTH))
                        .intValue();
        String route = ParserUtils.getStringValue(row, headerMap, HEADER_ROUTE);

        /* -- Validate -- */
        if (name == null || name.isEmpty()) {
            throw new RowParseException("Name is required");
        }
        if (region == null || region.isEmpty()) {
            throw new RowParseException("Region is required");
        }
        if (route == null || route.isEmpty()) {
            throw new RowParseException("Route is required");
        }

        /* -- Process where needs to be processed -- */
        CompletionTimeNormaliser.CompletionTime completionTime =
                CompletionTimeNormaliser.parse(completionTimeString);

        Point location = WKTParser.getFirstCoordinate(route);

        EnumSet<Difficulty> difficultyEnumSet = DifficultyNormaliser.normalise(difficultyString);
        Difficulty difficulty =
                difficultyEnumSet.toArray(new Difficulty[0])[0]; // take the first difficulty

        int minMinutes = Objects.requireNonNullElse(completionTime.minMinutes(), 0);
        int maxMinutes = Objects.requireNonNullElse(completionTime.maxMinutes(), 0);
        WalkingRoute.RouteType routeType = completionTime.routeType();

        return new WalkingRoute(
                route_id,
                name,
                description,
                location,
                urlWebsite,
                thumbnail,
                region,
                route,
                length,
                difficulty,
                minMinutes,
                maxMinutes,
                routeType);
    }
}
