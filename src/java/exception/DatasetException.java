package exception;

/**
 * Exception untuk kesalahan saat membaca atau membersihkan file dataset CSV.
 */
public class DatasetException extends AppException {

    private static final long serialVersionUID = 1L;

    public DatasetException(String message) {
        super("DATASET_ERROR", message);
    }

    public DatasetException(String message, Throwable cause) {
        super("DATASET_ERROR", message, cause);
    }
}
