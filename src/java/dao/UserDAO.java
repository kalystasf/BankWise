package dao;

import exception.DatabaseException;
import exception.ValidationException;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Admin;
import model.MarketingStaff;
import model.User;
import util.DBConnection;

/**
 * DAO untuk mengelola persistensi pengguna (Admin & MarketingStaff) pada tabel users.
 */
public class UserDAO implements GenericDAO<User> {

    @Override
    public void insert(User user) throws DatabaseException {
        if (user == null) {
            throw new DatabaseException("Data user yang disimpan tidak boleh null.");
        }
        String sql = "INSERT INTO users (user_id, username, password, nama_lengkap, role, divisi) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUserId());
            ps.setString(2, user.getUsername());
            ps.setString(3, extractPassword(user));
            ps.setString(4, user.getNamaLengkap());
            ps.setString(5, user.getRole());
            if (user instanceof MarketingStaff) {
                ps.setString(6, ((MarketingStaff) user).getDivisi());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan akun pengguna '"
                    + user.getUsername() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void update(User user) throws DatabaseException {
        if (user == null) {
            throw new DatabaseException("Data user yang diperbarui tidak boleh null.");
        }
        String sql = "UPDATE users SET username = ?, password = ?, nama_lengkap = ?, "
                + "role = ?, divisi = ? WHERE user_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, extractPassword(user));
            ps.setString(3, user.getNamaLengkap());
            ps.setString(4, user.getRole());
            if (user instanceof MarketingStaff) {
                ps.setString(5, ((MarketingStaff) user).getDivisi());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            ps.setString(6, user.getUserId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui akun pengguna '"
                    + user.getUserId() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String userId) throws DatabaseException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new DatabaseException("User ID yang dihapus tidak boleh kosong.");
        }
        String sql = "DELETE FROM users WHERE user_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus pengguna '"
                    + userId + "': " + e.getMessage(), e);
        }
    }

    @Override
    public User findById(String userId) throws DatabaseException {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT user_id, username, password, nama_lengkap, role, divisi "
                + "FROM users WHERE user_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari pengguna berdasarkan ID '"
                    + userId + "': " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() throws DatabaseException {
        String sql = "SELECT user_id, username, password, nama_lengkap, role, divisi "
                + "FROM users ORDER BY role ASC, username ASC";
        List<User> users = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil daftar seluruh pengguna: "
                    + e.getMessage(), e);
        }
    }

    public User findByUsername(String username) throws DatabaseException {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT user_id, username, password, nama_lengkap, role, divisi "
                + "FROM users WHERE username = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari pengguna dengan username '"
                    + username + "': " + e.getMessage(), e);
        }
    }

    static User mapRowToUser(ResultSet rs) throws SQLException, DatabaseException {
        String userId = rs.getString("user_id");
        String username = rs.getString("username");
        String password = rs.getString("password");
        String namaLengkap = rs.getString("nama_lengkap");
        String role = rs.getString("role");
        String divisi = rs.getString("divisi");

        try {
            if (Admin.ROLE_ADMIN.equalsIgnoreCase(role)) {
                return new Admin(userId, username, password, namaLengkap);
            } else {
                String safeDivisi = (divisi == null || divisi.trim().isEmpty())
                        ? "General Marketing"
                        : divisi;
                return new MarketingStaff(userId, username, password, namaLengkap, safeDivisi);
            }
        } catch (ValidationException e) {
            throw new DatabaseException("Data pengguna pada database tidak valid ("
                    + userId + "): " + e.getMessage(), e);
        }
    }

    /**
     * Membaca field private password secara internal di layer persistensi
     * agar class User tetap mematuhi aturan enkapsulasi tanpa getter getPassword().
     */
    private String extractPassword(User user) throws DatabaseException {
        try {
            Field passwordField = User.class.getDeclaredField("password");
            passwordField.setAccessible(true);
            return (String) passwordField.get(user);
        } catch (ReflectiveOperationException e) {
            throw new DatabaseException("Gagal membaca kredensial password pengguna.", e);
        }
    }
}
