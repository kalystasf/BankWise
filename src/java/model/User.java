package model;

import exception.ValidationException;
import java.util.List;
import java.util.Objects;

/**
 * Abstract class yang merepresentasikan pengguna sistem BankWise.
 * Menerapkan encapsulation (password tidak memiliki getter) serta abstract method
 * untuk polymorphism berbasis role (Admin dan MarketingStaff).
 */
public abstract class User {

    // Konstanta kode fitur sesuai Tabel 2.1 pada proposal
    public static final String FEATURE_LOGIN = "LOGIN";
    public static final String FEATURE_MANAGE_USERS = "MANAGE_USERS";
    public static final String FEATURE_IMPORT_DATASET = "IMPORT_DATASET";
    public static final String FEATURE_TRAIN_MODEL = "TRAIN_MODEL";
    public static final String FEATURE_EVALUATE_MODEL = "EVALUATE_MODEL";
    public static final String FEATURE_VIEW_CUSTOMERS = "VIEW_CUSTOMERS";
    public static final String FEATURE_CREATE_CAMPAIGN = "CREATE_CAMPAIGN";
    public static final String FEATURE_SELECT_TARGETS = "SELECT_TARGETS";
    public static final String FEATURE_PREDICT_INTEREST = "PREDICT_INTEREST";
    public static final String FEATURE_SELECT_MODEL = "SELECT_MODEL";
    public static final String FEATURE_SEGMENT_CUSTOMERS = "SEGMENT_CUSTOMERS";
    public static final String FEATURE_RECORD_OUTCOME = "RECORD_OUTCOME";
    public static final String FEATURE_VIEW_REPORTS = "VIEW_REPORTS";

    private String userId;
    private String username;
    private String password;
    private String namaLengkap;

    public User(String userId, String username, String password, String namaLengkap)
            throws ValidationException {
        setUserId(userId);
        setUsername(username);
        setPassword(password);
        setNamaLengkap(namaLengkap);
    }

    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return this.username.equals(username) && this.password.equals(password);
    }

    // Sesuai dokumen proposal (Bab 2.2.e), atribut password tidak memiliki getter.
    public final void setPassword(String password) throws ValidationException {
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password tidak boleh kosong.");
        }
        if (password.length() < 4) {
            throw new ValidationException("Password minimal terdiri dari 4 karakter.");
        }
        this.password = password;
    }

    public String getUserId() {
        return userId;
    }

    public final void setUserId(String userId) throws ValidationException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID tidak boleh kosong.");
        }
        this.userId = userId.trim();
    }

    public String getUsername() {
        return username;
    }

    public final void setUsername(String username) throws ValidationException {
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public final void setNamaLengkap(String namaLengkap) throws ValidationException {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new ValidationException("Nama lengkap pengguna tidak boleh kosong.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public boolean hasAccess(String feature) {
        if (feature == null) {
            return false;
        }
        List<String> allowed = getAllowedFeatures();
        return allowed != null && allowed.contains(feature);
    }

    public abstract String getRole();

    public abstract List<String> getAllowedFeatures();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof User)) {
            return false;
        }
        User other = (User) obj;
        return Objects.equals(this.userId, other.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }
}
