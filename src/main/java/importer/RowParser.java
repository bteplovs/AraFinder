package importer;

import org.apache.poi.ss.usermodel.Row;
import java.util.Map;


/**
 * An interface for classes that can parse a spreadsheet row into an object of type T
 * using a map of header names to column indices
 *
 * This interface ensures that every parser has a consistent way to be called
 * @param <T> the type of object - Routes, Huts, Campsites, etc)
 */

public interface RowParser<T> {

    /**
     * Parses a single row from a spreadsheet into an object type T
     *
     * @param row The spreadsheet row to parse
     * @param headerMap A map where hte key is the column header and value is column index
     * @return A populated object of type T
     * @throws RowParseException if row contains invalid/missing data
     */

    T parse(Row row, Map<String, Integer> headerMap) throws RowParseException;

}
