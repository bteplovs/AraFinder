package service.xlsximporter;



import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;

import java.net.URI;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * Where all the helper methods for the XLSX importer feature will sit
 */
public final class ParserUtils {

    private static final Logger logger = LogManager.getLogger(ParserUtils.class);

    private ParserUtils() {}

    /**
     * Extracts a cell from a table using row and index
     * @param row the row of the cell
     * @param headerMap used to map index and headerName
     * @param headerName the name of the header of the cell we want to extract
     * @return the desired cell
     */

    public static Cell getCell(Row row, Map<String, Integer> headerMap, String headerName) {
        Integer index = headerMap.get(headerName);
        if (index == null) {
            return null;
        }
        return row.getCell(index);
    }

    /**
     * For getting STRING type from a cell
     * @param row the row of the cell
     * @param headerMap used to map index and headerName
     * @param headerName the name of the header of the cell we want to extract
     * @return the value as a string type
     */
    public static String getStringValue(Row row, Map<String, Integer> headerMap, String headerName) {
        Cell cell = getCell(row, headerMap, headerName);
        if (cell == null) {
            return null;
        }
        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }

        if (cell.getCellType() == CellType.NUMERIC) {
            String numericString = String.valueOf(cell.getNumericCellValue());
            return numericString.endsWith(".0") ? numericString.substring(0, numericString.length() - 2) : numericString;
        }
        return null;
    }
    /**
     * For getting NUMERIC type from a cell
     * @param row the row of the cell
     * @param headerMap used to map index and headerName
     * @param headerName the name of the header of the cell we want to extract
     * @return the value as type
     */
    public static Double getNumericValue(Row row, Map<String, Integer> headerMap, String headerName) {
        Cell cell = getCell(row, headerMap, headerName);
        if (cell == null || cell.getCellType()  != CellType.NUMERIC) {
            return null;
        }
        return cell.getNumericCellValue();
    }

    /**
     * Used for getting boolean type from cell - currently has a narrow application for "Yes" in the bookable field
     * @param row the row of the cell
     * @param headerMap used to map index and headerName
     * @param headerName the name of the header of the cell we want to extact
     * @return value as a boolean
     */
    public static boolean getBooleanValue(Row row, Map<String, Integer> headerMap, String headerName) {
        String value = ParserUtils.getStringValue(row, headerMap, headerName);
        return "yes".equalsIgnoreCase(value);
    }

    /**
     * Used for getting URL type from cell - has a narrow application for thumbnails and doc links
     * @param row the row of the cell
     * @param headerMap used to map index and headerName
     * @param headerName the name of the header of the cell we want to extract
     * @return the value as URL type
     */

    public static URL getURLValue(Row row, Map<String, Integer> headerMap, String headerName) {
        String urlString = getStringValue(row, headerMap, headerName);
        if (urlString == null || urlString.isEmpty()) {
            return null;
        }
        try {
            return URI.create(urlString).toURL();
        } catch (Exception e) {
            logger.warn("Skipping invalid URL in row {}: {}", row.getRowNum() + 1, urlString, e);
            return null;
        }
    }

    /**
     * Used for splitting the lists of strings in a cell into a string set in java
     * @param csv the comma seperated values
     * @return a string set of the values
     */
    public static Set<String> parseCsvToSet(String csv) {
        if (csv == null || csv.isEmpty()) {
            return new HashSet<>();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
    }
}
