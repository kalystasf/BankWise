package controller;

import exception.AppException;
import exception.ValidationException;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Customer;
import model.User;
import service.CustomerService;

/**
 * Controller untuk Fitur 6: Lihat dan Filter Data Nasabah (Admin & Marketing Staff).
 */
@WebServlet(name = "CustomerController", urlPatterns = {"/customers"})
public class CustomerController extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 50;

    private CustomerService customerService;

    @Override
    public void init() throws ServletException {
        this.customerService = new CustomerService();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        String filterType = req.getParameter("filterType");
        if ("job".equalsIgnoreCase(filterType)) {
            filterByJob(req, resp);
        } else if ("age".equalsIgnoreCase(filterType)) {
            filterByAge(req, resp);
        } else if ("id".equalsIgnoreCase(filterType)) {
            searchById(req, resp);
        } else {
            String editId = req.getParameter("editId");
            if (editId != null && !editId.trim().isEmpty()) {
                try {
                    req.setAttribute("editCustomer", customerService.findById(editId.trim()));
                } catch (AppException e) {
                    handleError(e);
                }
            }
            showAllCustomers(req, resp);
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("update".equalsIgnoreCase(action)) {
            updateCustomerData(req, resp);
            return;
        }
        doGet(req, resp);
    }

    private void searchById(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String customerId = req.getParameter("customerId");
        req.setAttribute("activeFilterType", "id");
        req.setAttribute("searchedCustomerId", customerId);
        try {
            Customer found = customerService.findById(customerId);
            List<Customer> singleList = (found != null)
                    ? Collections.singletonList(found)
                    : Collections.emptyList();
            applyPaginationAndForward(req, resp, singleList);
        } catch (AppException e) {
            handleError(e);
            applyPaginationAndForward(req, resp, Collections.emptyList());
        }
    }

    private void updateCustomerData(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String customerId = req.getParameter("customerId");
        try {
            Customer existing = customerService.findById(customerId);
            if (existing == null) {
                throw new ValidationException("Nasabah dengan ID '" + customerId + "' tidak ditemukan.");
            }
            int age = parseAgeParam(req.getParameter("age"), "Usia nasabah");
            double balance;
            try {
                balance = Double.parseDouble(req.getParameter("balance").trim());
            } catch (NumberFormatException | NullPointerException ex) {
                throw new ValidationException("Saldo harus berupa angka yang valid.");
            }
            existing.setAge(age);
            existing.setJob(req.getParameter("job"));
            existing.setMarital(req.getParameter("marital"));
            existing.setEducation(req.getParameter("education"));
            existing.setBalance(balance);
            existing.setContactType(req.getParameter("contactType"));
            existing.setHasHousingLoan("true".equalsIgnoreCase(req.getParameter("hasHousingLoan")));
            existing.setHasPersonalLoan("true".equalsIgnoreCase(req.getParameter("hasPersonalLoan")));

            customerService.updateCustomer(existing);
            req.setAttribute("successMessage",
                    "Data nasabah '" + existing.getCustomerId() + "' berhasil diperbarui.");
        } catch (AppException e) {
            handleError(e);
        }
        showAllCustomers(req, resp);
    }

    public void filterByJob(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String job = req.getParameter("job");
        try {
            List<Customer> filtered = customerService.filterCustomers(job);
            req.setAttribute("activeFilterType", "job");
            req.setAttribute("selectedJob", job);
            applyPaginationAndForward(req, resp, filtered);
        } catch (AppException e) {
            handleError(e);
            applyPaginationAndForward(req, resp, Collections.emptyList());
        }
    }

    public void filterByAge(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String minAgeStr = req.getParameter("minAge");
        String maxAgeStr = req.getParameter("maxAge");
        req.setAttribute("activeFilterType", "age");
        req.setAttribute("minAge", minAgeStr);
        req.setAttribute("maxAge", maxAgeStr);

        try {
            int minAge = parseAgeParam(minAgeStr, "Usia minimum");
            int maxAge = parseAgeParam(maxAgeStr, "Usia maksimum");
            List<Customer> filtered = customerService.filterCustomers(minAge, maxAge);
            applyPaginationAndForward(req, resp, filtered);
        } catch (AppException e) {
            handleError(e);
            applyPaginationAndForward(req, resp, Collections.emptyList());
        }
    }

    @Override
    public String getRequiredFeature() {
        return User.FEATURE_VIEW_CUSTOMERS;
    }

    private void showAllCustomers(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Customer> all = customerService.getAllCustomers();
            applyPaginationAndForward(req, resp, all);
        } catch (AppException e) {
            handleError(e);
            applyPaginationAndForward(req, resp, Collections.emptyList());
        }
    }

    private void applyPaginationAndForward(HttpServletRequest req, HttpServletResponse resp,
            List<Customer> fullList) throws ServletException, IOException {
        try {
            req.setAttribute("availableJobs", customerService.getAvailableJobs());
        } catch (AppException ignored) {
            req.setAttribute("availableJobs", Collections.emptyList());
        }

        int totalItems = fullList.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PAGE_SIZE));
        int currentPage = 1;
        String pageParam = req.getParameter("page");
        if (pageParam != null && !pageParam.trim().isEmpty()) {
            try {
                currentPage = Integer.parseInt(pageParam.trim());
            } catch (NumberFormatException ignored) {
                currentPage = 1;
            }
        }
        currentPage = Math.max(1, Math.min(totalPages, currentPage));

        int fromIndex = (currentPage - 1) * PAGE_SIZE;
        int toIndex = Math.min(totalItems, fromIndex + PAGE_SIZE);
        List<Customer> pageItems = (fromIndex < totalItems)
                ? fullList.subList(fromIndex, toIndex)
                : Collections.emptyList();

        req.setAttribute("customers", pageItems);
        req.setAttribute("totalFilteredCustomers", totalItems);
        req.setAttribute("currentPage", currentPage);
        req.setAttribute("totalPages", totalPages);
        forward(req, resp, "/data_nasabah.jsp");
    }

    private int parseAgeParam(String raw, String label) throws ValidationException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(label + " wajib diisi.");
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " harus berupa angka bulat.");
        }
    }
}
