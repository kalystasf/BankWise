package exception;

/**
 * Exception untuk kegagalan proses autentikasi / login pengguna.
 */
public class AuthenticationException extends AppException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super("AUTH_ERROR", message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super("AUTH_ERROR", message, cause);
    }
}
