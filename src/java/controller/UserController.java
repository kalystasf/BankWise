package controller;

import exception.AppException;
import exception.ValidationException;
import java.io.IOException;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Admin;
import model.MarketingStaff;
import model.User;
import service.UserService;

/**
 * Controller untuk Fitur 2: Kelola Akun Pengguna (khusus role Admin).
 */
@WebServlet(name = "UserController", urlPatterns = {"/users"})
public class UserController extends BaseController {

    private static final long serialVersionUID = 1L;

    private UserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserService();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        loadUsersAndForward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("delete".equalsIgnoreCase(action)) {
            hapusUser(req, resp);
        } else {
            tambahUser(req, resp);
        }
    }

    public void tambahUser(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String rawUserId = req.getParameter("userId");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String namaLengkap = req.getParameter("namaLengkap");
        String role = req.getParameter("role");
        String divisi = req.getParameter("divisi");

        try {
            String userId = (rawUserId == null || rawUserId.trim().isEmpty())
                    ? "USR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase()
                    : rawUserId.trim();

            User newUser;
            if (Admin.ROLE_ADMIN.equalsIgnoreCase(role)) {
                newUser = new Admin(userId, username, password, namaLengkap);
            } else if (MarketingStaff.ROLE_MARKETING_STAFF.equalsIgnoreCase(role)) {
                newUser = new MarketingStaff(userId, username, password, namaLengkap, divisi);
            } else {
                throw new ValidationException("Pilih role pengguna yang valid (ADMIN / MARKETING_STAFF).");
            }

            User loggedIn = getLoggedInUser(req);
            if (loggedIn instanceof Admin) {
                ((Admin) loggedIn).tambahUser(newUser);
            }
            userService.tambahUser(newUser);
            req.setAttribute("successMessage",
                    "Akun pengguna '" + newUser.getUsername() + "' (" + newUser.getRole()
                    + ") berhasil ditambahkan.");
        } catch (AppException e) {
            handleError(e);
        }
        loadUsersAndForward(req, resp);
    }

    public void hapusUser(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String targetUserId = req.getParameter("userId");
        try {
            User loggedIn = getLoggedInUser(req);
            if (loggedIn != null && loggedIn.getUserId().equals(targetUserId)) {
                throw new ValidationException("Anda tidak dapat menghapus akun yang sedang digunakan login.");
            }
            if (loggedIn instanceof Admin) {
                ((Admin) loggedIn).hapusUser(targetUserId);
            }
            userService.hapusUser(targetUserId);
            req.setAttribute("successMessage",
                    "Akun pengguna dengan ID '" + targetUserId + "' berhasil dihapus.");
        } catch (AppException e) {
            handleError(e);
        }
        loadUsersAndForward(req, resp);
    }

    @Override
    public String getRequiredFeature() {
        return User.FEATURE_MANAGE_USERS;
    }

    private void loadUsersAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("users", userService.getAllUsers());
        } catch (AppException e) {
            handleError(e);
        }
        forward(req, resp, "/kelola_user.jsp");
    }
}
