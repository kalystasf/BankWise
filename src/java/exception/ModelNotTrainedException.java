package exception;

/**
 * Exception ketika model Machine Learning dijalankan untuk prediksi sebelum dilatih.
 */
public class ModelNotTrainedException extends AppException {

    private static final long serialVersionUID = 1L;

    public ModelNotTrainedException(String message) {
        super("MODEL_NOT_TRAINED", message);
    }

    public ModelNotTrainedException(String message, Throwable cause) {
        super("MODEL_NOT_TRAINED", message, cause);
    }
}
