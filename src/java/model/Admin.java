package model;

import exception.ValidationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Representasi pengguna dengan peran Admin.
 * Memiliki akses pengelolaan akun, import dataset, pelatihan/evaluasi model,
 * melihat data nasabah, dan laporan efektivitas kampanye.
 */
public class Admin extends User {

    public static final String ROLE_ADMIN = "ADMIN";

    private static final List<String> ALLOWED_FEATURES = Collections.unmodifiableList(
            Arrays.asList(
                    FEATURE_LOGIN,
                    FEATURE_MANAGE_USERS,
                    FEATURE_IMPORT_DATASET,
                    FEATURE_TRAIN_MODEL,
                    FEATURE_EVALUATE_MODEL,
                    FEATURE_VIEW_CUSTOMERS,
                    FEATURE_VIEW_REPORTS
            )
    );

    private List<User> managedUsers;

    public Admin(String userId, String username, String password, String namaLengkap)
            throws ValidationException {
        super(userId, username, password, namaLengkap);
        this.managedUsers = new ArrayList<>();
    }

    @Override
    public String getRole() {
        return ROLE_ADMIN;
    }

    @Override
    public List<String> getAllowedFeatures() {
        return ALLOWED_FEATURES;
    }

    public void tambahUser(User user) throws ValidationException {
        if (user == null) {
            throw new ValidationException("Objek user yang ditambahkan tidak boleh null.");
        }
        for (User existing : managedUsers) {
            if (existing.getUserId().equals(user.getUserId())) {
                throw new ValidationException("User dengan ID '" + user.getUserId() + "' sudah terdaftar.");
            }
            if (existing.getUsername().equalsIgnoreCase(user.getUsername())) {
                throw new ValidationException("Username '" + user.getUsername() + "' sudah digunakan.");
            }
        }
        managedUsers.add(user);
    }

    public void hapusUser(String userId) throws ValidationException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID yang akan dihapus tidak boleh kosong.");
        }
        String trimmedId = userId.trim();
        if (getUserId().equals(trimmedId)) {
            throw new ValidationException("Admin tidak dapat menghapus akun miliknya sendiri.");
        }
        Iterator<User> iterator = managedUsers.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getUserId().equals(trimmedId)) {
                iterator.remove();
                break;
            }
        }
    }

    public List<User> getManagedUsers() {
        return Collections.unmodifiableList(managedUsers);
    }
}
