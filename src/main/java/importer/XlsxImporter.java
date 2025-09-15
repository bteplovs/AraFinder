package importer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.sqlite.util.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;




/**
 * XLSX importer that can import a list of any type of object
 * Uses the {@link RowParser} to handle converting a row to an object
 * @param <T> type of object to import
 */
public class XlsxImporter<T> {

    //private static final Logger logger = LogManager.getLogger(XlsxImporter.class);


    private final RowParser<T> rowParser;

    /**
     * Constructs an importer that will use the provided parser for the type
     * @param rowParser The specific parser e.g. {@link importer.parsers.HutRowParser} to use
     */
    public XlsxImporter(RowParser<T> rowParser) {
        this.rowParser = rowParser;
    }

    /**
     * Imports data from a spreadsheet's input stream
     * @param inputStream the stream of the .xlsx file
     * @return a list of populated objects of type T
     */
    public List<T> importFromStream(InputStream inputStream) throws IOException {
        List<T> result = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);


            /* -- Read Header row to create column map -- */
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                // logger
                return result;
            }

            Map<String, Integer> headerMap = new HashMap<>();
            for (Cell cell : headerRow) {
                /* -- Store header name and col. index -- */
                headerMap.put(cell.getStringCellValue().toLowerCase(), cell.getColumnIndex());
            }

            /* -- Loop through data rows, skipping header -- */
            for (int i = 1; i < sheet.getLastRowNum(); i++) {
                Row currentRow = sheet.getRow(i);
                if (currentRow == null) {
                    continue;
                }
                /* -- Delegate parsing to specific RowParser -- */
                try {
                    T entity = rowParser.parse(currentRow, headerMap);
                    if (entity != null) {
                        result.add(entity);
                    }
                } catch (Exception e) {
                    // log
                }
            }
        } catch (Exception e) {
            // log
        }
        return result;
    }
}
