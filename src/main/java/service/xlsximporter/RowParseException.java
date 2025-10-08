package service.xlsximporter;

public class RowParseException extends Exception {

    /**
     * Constructs a new RowParseException
     * @param message details why parsing failed
     */

    public RowParseException(String message) {
        super(message);
    }
}
