package exception;

/**
 * Exception untuk kegagalan koneksi atau operasi query ke database MySQL.
 */
public class DatabaseException extends AppException {

    private static final long serialVersionUID = 1L;

    public DatabaseException(String message) {
        super("DATABASE_ERROR", message);
    }

    public DatabaseException(String message, Throwable cause) {
        super("DATABASE_ERROR", message, cause);
    }
}
