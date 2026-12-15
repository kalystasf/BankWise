package controller;

import exception.AppException;
import exception.DatasetException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Customer;
import model.User;
import service.CustomerService;
import service.DatasetService;

/**
 * Controller untuk Fitur 3: Import dan Pembersihan Dataset CSV (khusus Admin).
 */
@WebServlet(name = "DatasetController", urlPatterns = {"/dataset"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 25 * 1024 * 1024,
        maxRequestSize = 30 * 1024 * 1024
)
public class DatasetController extends BaseController {

    private static final long serialVersionUID = 1L;

    private DatasetService datasetService;

    @Override
    public void init() throws ServletException {
        this.datasetService = new DatasetService();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        loadDatasetOverviewAndForward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        importDataset(req, resp);
    }

    public void importDataset(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        DatasetService localService = new DatasetService();
        try {
            String sourceMode = req.getParameter("sourceMode");
            if ("localPath".equalsIgnoreCase(sourceMode)) {
                String filePath = req.getParameter("filePath");
                localService.loadCsv(filePath);
            } else {
                Part filePart = req.getPart("csvFile");
                if (filePart == null || filePart.getSize() == 0) {
                    throw new DatasetException("Silakan pilih file CSV untuk diunggah terlebih dahulu.");
                }
                String fileName = extractFileName(filePart);
                try (InputStream in = filePart.getInputStream()) {
                    localService.loadCsv(in, fileName);
                }
            }

            localService.cleanData();
            localService.saveToDatabase();
            this.datasetService = localService;

            int savedCount = localService.getData().size();
            int skippedCount = localService.getSkippedRowsCount();
            int normalizedCount = localService.getNormalizedFieldsCount();
            req.setAttribute("lastSavedCount", savedCount);
            req.setAttribute("lastSkippedCount", skippedCount);
            req.setAttribute("lastNormalizedCount", normalizedCount);
            req.setAttribute("successMessage",
                    "Import & pembersihan dataset selesai: " + savedCount
                    + " data nasabah bersih disimpan ke database ("
                    + normalizedCount + " atribut dinormalisasi, "
                    + skippedCount + " baris tidak valid/duplikat dibuang).");
        } catch (AppException e) {
            handleError(e);
        } catch (IllegalStateException e) {
            handleError(new DatasetException("Ukuran file melebihi batas maksimum upload (25 MB).", e));
        }

        loadDatasetOverviewAndForward(req, resp);
    }

    @Override
    public String getRequiredFeature() {
        return User.FEATURE_IMPORT_DATASET;
    }

    private void loadDatasetOverviewAndForward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            CustomerService customerService = new CustomerService();
            List<Customer> allCustomers = customerService.getAllCustomers();
            req.setAttribute("totalCustomersInDb", allCustomers.size());
            req.setAttribute("previewCustomers",
                    allCustomers.size() > 15 ? allCustomers.subList(0, 15) : allCustomers);
            req.setAttribute("lastImportedPath", datasetService.getFilePath());
        } catch (AppException e) {
            handleError(e);
        }
        forward(req, resp, "/import_dataset.jsp");
    }

    private String extractFileName(Part part) {
        String submitted = part.getSubmittedFileName();
        if (submitted != null && !submitted.trim().isEmpty()) {
            return submitted.trim();
        }
        return "uploaded_dataset.csv";
    }
}
