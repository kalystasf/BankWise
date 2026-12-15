package controller;

import exception.AppException;
import java.io.IOException;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.User;

/**
 * Abstract base controller untuk seluruh Servlet MVC pada aplikasi BankWise.
 * Menggunakan javax.servlet.* (Apache Tomcat 8.5) serta menerapkan pemeriksaan
 * hak akses berbasis polimorfisme User.getAllowedFeatures().
 */
public abstract class BaseController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    public static final String SESSION_USER_KEY = "currentUser";

    private static final ThreadLocal<HttpServletRequest> CURRENT_REQUEST = new ThreadLocal<>();
    private static final ThreadLocal<HttpServletResponse> CURRENT_RESPONSE = new ThreadLocal<>();

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        CURRENT_REQUEST.set(req);
        CURRENT_RESPONSE.set(resp);
        try {
            super.service(req, resp);
        } finally {
            CURRENT_REQUEST.remove();
            CURRENT_RESPONSE.remove();
        }
    }

    protected boolean checkAccess(HttpServletRequest req) {
        User user = getLoggedInUser(req);
        if (user == null) {
            return false;
        }
        String requiredFeature = getRequiredFeature();
        if (requiredFeature == null || requiredFeature.trim().isEmpty()) {
            return true;
        }
        return user.hasAccess(requiredFeature);
    }

    protected void forward(HttpServletRequest req, String viewPath)
            throws ServletException, IOException {
        HttpServletResponse resp = CURRENT_RESPONSE.get();
        if (resp == null) {
            throw new ServletException("Response context tidak tersedia untuk forward ke " + viewPath);
        }
        forward(req, resp, viewPath);
    }

    protected void forward(HttpServletRequest req, HttpServletResponse resp, String viewPath)
            throws ServletException, IOException {
        String normalizedPath = viewPath.startsWith("/") ? viewPath : "/" + viewPath;
        RequestDispatcher dispatcher = req.getRequestDispatcher(normalizedPath);
        dispatcher.forward(req, resp);
    }

    protected void handleError(AppException e) {
        HttpServletRequest req = CURRENT_REQUEST.get();
        if (req != null && e != null) {
            req.setAttribute("errorCode", e.getErrorCode());
            req.setAttribute("errorMessage", e.getMessage());
        }
    }

    protected void writeJson(HttpServletResponse resp, int statusCode, String jsonPayload)
            throws IOException {
        resp.setStatus(statusCode);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(jsonPayload);
    }

    protected String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    protected User getLoggedInUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(SESSION_USER_KEY);
        return (obj instanceof User) ? (User) obj : null;
    }

    /**
     * Memastikan pengguna sudah login dan memiliki hak akses ke fitur controller ini.
     * Mengembalikan false bila request sudah dialihkan (redirect/forward).
     */
    protected boolean ensureAuthorized(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getLoggedInUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return false;
        }
        if (!checkAccess(req)) {
            req.setAttribute("errorCode", "ACCESS_DENIED");
            req.setAttribute("errorMessage",
                    "Akses ditolak: Role " + user.getRole()
                    + " tidak memiliki izin untuk mengakses fitur tersebut.");
            forward(req, resp, "/dashboard.jsp");
            return false;
        }
        return true;
    }

    public abstract String getRequiredFeature();
}
