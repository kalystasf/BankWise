package exception;

/**
 * Base exception untuk seluruh kesalahan terkelola pada aplikasi BankWise.
 */
public class AppException extends Exception {

    private static final long serialVersionUID = 1L;

    private String errorCode;

    public AppException(String errorCode, String message) {
        super(message);
        this.errorCode = (errorCode == null || errorCode.trim().isEmpty())
                ? "APP_ERROR"
                : errorCode.trim();
    }

    public AppException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = (errorCode == null || errorCode.trim().isEmpty())
                ? "APP_ERROR"
                : errorCode.trim();
    }

    public String getErrorCode() {
        return errorCode;
    }
}
