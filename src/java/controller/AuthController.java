package controller;

import exception.AppException;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Campaign;
import model.Customer;
import model.User;
import service.CampaignService;
import service.CustomerService;
import service.MLPredictionService;
import service.UserService;

/**
 * Controller untuk Fitur 1: Login, Logout, dan halaman utama Dashboard sesuai role.
 */
@WebServlet(name = "AuthController", urlPatterns = {"/auth", "/login", "/logout", "/dashboard"})
public class AuthController extends BaseController {

    private static final long serialVersionUID = 1L;

    private UserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserService();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String servletPath = req.getServletPath();
        String action = req.getParameter("action");

        if ("/logout".equals(servletPath) || "logout".equalsIgnoreCase(action)) {
            logout(req, resp);
            return;
        }

        if ("/dashboard".equals(servletPath) || "dashboard".equalsIgnoreCase(action)) {
            User currentUser = getLoggedInUser(req);
            if (currentUser == null) {
                resp.sendRedirect(req.getContextPath() + "/auth");
                return;
            }
            populateDashboardSummary(req);
            forward(req, resp, "/dashboard.jsp");
            return;
        }

        if (getLoggedInUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        forward(req, resp, "/login.jsp");
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("logout".equalsIgnoreCase(action)) {
            logout(req, resp);
            return;
        }

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User authenticatedUser = userService.authenticate(username, password);
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute(SESSION_USER_KEY, authenticatedUser);
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        } catch (AppException e) {
            handleError(e);
            req.setAttribute("enteredUsername", username);
            forward(req, resp, "/login.jsp");
        }
    }

    public void logout(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/auth");
    }

    @Override
    public String getRequiredFeature() {
        return User.FEATURE_LOGIN;
    }

    private void populateDashboardSummary(HttpServletRequest req) {
        try {
            CustomerService customerService = new CustomerService();
            List<Customer> customers = customerService.getAllCustomers();
            int subscribedCount = 0;
            for (Customer c : customers) {
                if (c.isSubscribed()) {
                    subscribedCount++;
                }
            }
            req.setAttribute("totalCustomers", customers.size());
            req.setAttribute("subscribedCustomers", subscribedCount);

            CampaignService campaignService = new CampaignService();
            List<Campaign> campaigns = campaignService.getCampaigns();
            req.setAttribute("totalCampaigns", campaigns.size());
            req.setAttribute("recentCampaigns",
                    campaigns.size() > 5 ? campaigns.subList(0, 5) : campaigns);

            req.setAttribute("mlTrained", MLPredictionService.getSharedInstance().isTrained());
            if (getLoggedInUser(req) != null
                    && getLoggedInUser(req).hasAccess(User.FEATURE_MANAGE_USERS)) {
                req.setAttribute("totalUsers", userService.getAllUsers().size());
            }
        } catch (AppException e) {
            handleError(e);
        }
    }
}
