package service;

import dao.UserDAO;
import exception.AppException;
import exception.AuthenticationException;
import exception.DatabaseException;
import exception.ValidationException;
import java.util.List;
import model.User;

/**
 * Layanan bisnis untuk autentikasi login dan pengelolaan akun pengguna.
 */
public class UserService {

    private UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    public UserService(UserDAO userDAO) {
        this.userDAO = (userDAO != null) ? userDAO : new UserDAO();
    }

    public User authenticate(String username, String password) throws AppException {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            throw new AuthenticationException("Username dan password wajib diisi.");
        }

        User user = userDAO.findByUsername(username.trim());
        if (user == null || !user.login(username.trim(), password)) {
            throw new AuthenticationException("Username atau password tidak valid.");
        }
        return user;
    }

    public void tambahUser(User user) throws AppException {
        if (user == null) {
            throw new ValidationException("Data pengguna baru tidak boleh null.");
        }
        if (userDAO.findById(user.getUserId()) != null) {
            throw new ValidationException(
                    "User ID '" + user.getUserId() + "' sudah terdaftar.");
        }
        if (userDAO.findByUsername(user.getUsername()) != null) {
            throw new ValidationException(
                    "Username '" + user.getUsername() + "' sudah digunakan oleh pengguna lain.");
        }
        userDAO.insert(user);
    }

    public void hapusUser(String userId) throws AppException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new ValidationException("User ID yang akan dihapus tidak boleh kosong.");
        }
        User existing = userDAO.findById(userId.trim());
        if (existing == null) {
            throw new ValidationException(
                    "Pengguna dengan ID '" + userId.trim() + "' tidak ditemukan.");
        }
        userDAO.delete(userId.trim());
    }

    public List<User> getAllUsers() throws DatabaseException {
        return userDAO.findAll();
    }

    public User findById(String userId) throws DatabaseException {
        return userDAO.findById(userId);
    }
}
