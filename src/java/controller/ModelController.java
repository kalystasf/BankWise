package controller;

import exception.AppException;
import exception.ValidationException;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Customer;
import model.User;
import service.CustomerService;
import service.DatasetService;
import service.EvaluationResult;
import service.MLPredictionService;
import service.ReportService;
import service.RuleBasedPredictionService;

/**
 * Controller untuk Fitur 4-5: Pelatihan Model ML serta Evaluasi & Perbandingan Model (Admin).
 */
@WebServlet(name = "ModelController", urlPatterns = {"/models"})
public class ModelController extends BaseController {

    private static final long serialVersionUID = 1L;

    private DatasetService datasetService;
    private ReportService reportService;
    private MLPredictionService mlService;

    @Override
    public void init() throws ServletException {
        this.datasetService = new DatasetService();
        this.reportService = new ReportService();
        this.mlService = MLPredictionService.getSharedInstance();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("apiEvaluation".equalsIgnoreCase(action)) {
            handleApiEvaluation(req, resp);
            return;
        }
        String page = req.getParameter("page");
        if ("evaluasi".equalsIgnoreCase(page)) {
            populateModelStatus(req);
            if (mlService.isTrained()) {
                compareModels(req, resp);
            } else {
                forward(req, resp, "/evaluasi.jsp");
            }
        } else {
            populateModelStatus(req);
            forward(req, resp, "/latih_model.jsp");
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("compare".equalsIgnoreCase(action)) {
            compareModels(req, resp);
        } else {
            trainModel(req, resp);
        }
    }

    public void trainModel(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        double trainRatio = parseTrainRatio(req.getParameter("trainRatio"));
        req.setAttribute("selectedTrainRatio", (int) Math.round(trainRatio * 100));

        try {
            DatasetService localDataset = new DatasetService();
            localDataset.loadFromDatabase();
            List<Customer> trainData = localDataset.getTrainData(trainRatio);
            List<Customer> testData = localDataset.getTestData(1.0 - trainRatio);

            long startTime = System.currentTimeMillis();
            mlService.trainModel(trainData);
            long durationMs = System.currentTimeMillis() - startTime;

            this.datasetService = localDataset;
            getServletContext().setAttribute("lastTrainRatio", trainRatio);
            getServletContext().setAttribute("lastTrainCount", trainData.size());
            getServletContext().setAttribute("lastTestCount", testData.size());
            getServletContext().setAttribute("lastTrainDurationMs", durationMs);

            req.setAttribute("successMessage", String.format(Locale.US,
                    "Model Machine Learning berhasil dilatih dalam %d ms menggunakan %d data latih "
                    + "(data uji: %d, optimal threshold: %.2f).",
                    durationMs, trainData.size(), testData.size(), mlService.getThreshold()));
        } catch (AppException e) {
            handleError(e);
        }

        populateModelStatus(req);
        forward(req, resp, "/latih_model.jsp");
    }

    public void compareModels(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Double savedRatio = (Double) getServletContext().getAttribute("lastTrainRatio");
        double trainRatio = (savedRatio != null)
                ? savedRatio
                : parseTrainRatio(req.getParameter("trainRatio"));
        double testRatio = 1.0 - trainRatio;

        try {
            if (!mlService.isTrained()) {
                // Melempar ModelNotTrainedException lewat percobaan evaluasi bila belum dilatih
                DatasetService localDataset = new DatasetService();
                localDataset.loadFromDatabase();
                List<Customer> testData = localDataset.getTestData(testRatio);
                mlService.predictAll(testData);
            }

            DatasetService localDataset = new DatasetService();
            localDataset.loadFromDatabase();
            List<Customer> testData = localDataset.getTestData(testRatio);

            ReportService evaluator = new ReportService();
            evaluator.setTestData(testData);
            evaluator.addModel(new RuleBasedPredictionService());
            evaluator.addModel(mlService);

            List<EvaluationResult> results = evaluator.compareModels();
            this.reportService = evaluator;

            req.setAttribute("evaluationResults", results);
            req.setAttribute("testSampleCount", testData.size());
            req.setAttribute("usedTestRatioPct", (int) Math.round(testRatio * 100));
        } catch (AppException e) {
            handleError(e);
        }

        populateModelStatus(req);
        forward(req, resp, "/evaluasi.jsp");
    }

    @Override
    public String getRequiredFeature() {
        return User.FEATURE_TRAIN_MODEL;
    }

    private void handleApiEvaluation(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            Double savedRatio = (Double) getServletContext().getAttribute("lastTrainRatio");
            double testRatio = 1.0 - (savedRatio != null ? savedRatio : 0.80);
            DatasetService localDataset = new DatasetService();
            localDataset.loadFromDatabase();
            List<Customer> testData = localDataset.getTestData(testRatio);

            ReportService evaluator = new ReportService();
            evaluator.setTestData(testData);
            evaluator.addModel(new RuleBasedPredictionService());
            if (mlService.isTrained()) {
                evaluator.addModel(mlService);
            }

            List<EvaluationResult> results = evaluator.compareModels();
            StringBuilder json = new StringBuilder();
            json.append("{\"status\":\"ok\",\"mlTrained\":").append(mlService.isTrained())
                    .append(",\"testSamples\":").append(testData.size())
                    .append(",\"models\":[");
            for (int i = 0; i < results.size(); i++) {
                if (i > 0) {
                    json.append(",");
                }
                EvaluationResult r = results.get(i);
                json.append("{\"modelName\":\"").append(escapeJson(r.getModelName())).append("\",")
                        .append("\"accuracy\":").append(String.format(Locale.US, "%.4f", r.getAccuracy())).append(",")
                        .append("\"precision\":").append(String.format(Locale.US, "%.4f", r.getPrecision())).append(",")
                        .append("\"recall\":").append(String.format(Locale.US, "%.4f", r.getRecall())).append(",")
                        .append("\"f1Score\":").append(String.format(Locale.US, "%.4f", r.getF1Score())).append("}");
            }
            json.append("]}");
            writeJson(resp, HttpServletResponse.SC_OK, json.toString());
        } catch (AppException e) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"status\":\"error\",\"errorCode\":\"" + escapeJson(e.getErrorCode())
                    + "\",\"message\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void populateModelStatus(HttpServletRequest req) {
        req.setAttribute("mlTrained", mlService.isTrained());
        req.setAttribute("mlThreshold", mlService.getThreshold());
        req.setAttribute("mlModelName", mlService.getModelName());
        try {
            CustomerService cs = new CustomerService();
            req.setAttribute("datasetSize", cs.getAllCustomers().size());
        } catch (AppException ignored) {
            req.setAttribute("datasetSize", 0);
        }
    }

    private double parseTrainRatio(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return 0.80;
        }
        try {
            double val = Double.parseDouble(raw.trim());
            if (val > 1.0 && val <= 95.0) {
                val = val / 100.0;
            }
            if (val >= 0.50 && val <= 0.90) {
                return val;
            }
        } catch (NumberFormatException ignored) {
            // Gunakan default 80%
        }
        return 0.80;
    }
}
