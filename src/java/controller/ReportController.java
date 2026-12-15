package controller;

import exception.AppException;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Campaign;
import model.Customer;
import model.CustomerSegment;
import model.PredictionRecord;
import model.User;
import service.CampaignService;
import service.MLPredictionService;
import service.ReportService;
import service.RuleBasedPredictionService;

/**
 * Controller untuk Fitur 13: Laporan Efektivitas Kampanye (Admin & Marketing Staff).
 */
@WebServlet(name = "ReportController", urlPatterns = {"/reports"})
public class ReportController extends BaseController {

    private static final long serialVersionUID = 1L;

    private ReportService reportService;
    private CampaignService campaignService;

    @Override
    public void init() throws ServletException {
        this.reportService = new ReportService();
        this.campaignService = new CampaignService();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("apiCampaignSummary".equalsIgnoreCase(action)) {
            handleApiCampaignSummary(req, resp);
            return;
        }
        showCampaignReport(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        String action = req.getParameter("action");
        if ("apiSimulate".equalsIgnoreCase(action)) {
            handleApiSimulatePrediction(req, resp);
            return;
        }
        showCampaignReport(req, resp);
    }

    private void handleApiSimulatePrediction(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            int age = Integer.parseInt(defaultIfBlank(req.getParameter("age"), "35"));
            double balance = Double.parseDouble(defaultIfBlank(req.getParameter("balance"), "2500"));
            String job = defaultIfBlank(req.getParameter("job"), "management");
            String marital = defaultIfBlank(req.getParameter("marital"), "married");
            String education = defaultIfBlank(req.getParameter("education"), "tertiary");
            String contact = defaultIfBlank(req.getParameter("contactType"), "cellular");
            String poutcome = defaultIfBlank(req.getParameter("previousOutcome"), "unknown");
            boolean housing = "true".equalsIgnoreCase(req.getParameter("hasHousingLoan"));
            boolean loan = "true".equalsIgnoreCase(req.getParameter("hasPersonalLoan"));
            int prevContacts = "unknown".equalsIgnoreCase(poutcome) ? 0 : 2;
            int pdays = "unknown".equalsIgnoreCase(poutcome) ? -1 : 45;

            Customer simulated = new Customer(
                    "SIM-API", age, job, marital, education, false, balance,
                    housing, loan, contact, 1, pdays, prevContacts, poutcome, false
            );

            RuleBasedPredictionService rbService = new RuleBasedPredictionService();
            PredictionRecord rbRec = rbService.predict(simulated);

            MLPredictionService mlService = MLPredictionService.getSharedInstance();
            boolean mlReady = mlService.isTrained();
            PredictionRecord mlRec = mlReady ? mlService.predict(simulated) : null;

            StringBuilder json = new StringBuilder();
            json.append("{\"status\":\"ok\",");
            json.append("\"ageGroup\":\"").append(escapeJson(simulated.getAgeGroup())).append("\",");
            json.append("\"ruleBased\":{")
                    .append("\"modelName\":\"").append(escapeJson(rbService.getModelName())).append("\",")
                    .append("\"probability\":").append(String.format(Locale.US, "%.4f", rbRec.getProbability())).append(",")
                    .append("\"subscribe\":").append(rbRec.isPredictedSubscribe()).append(",")
                    .append("\"potential\":\"").append(escapeJson(rbRec.getPotentialLevel())).append("\"")
                    .append("},");
            json.append("\"mlTrained\":").append(mlReady);
            if (mlRec != null) {
                json.append(",\"machineLearning\":{")
                        .append("\"modelName\":\"").append(escapeJson(mlService.getModelName())).append("\",")
                        .append("\"probability\":").append(String.format(Locale.US, "%.4f", mlRec.getProbability())).append(",")
                        .append("\"subscribe\":").append(mlRec.isPredictedSubscribe()).append(",")
                        .append("\"potential\":\"").append(escapeJson(mlRec.getPotentialLevel())).append("\"")
                        .append("}");
            }
            json.append("}");
            writeJson(resp, HttpServletResponse.SC_OK, json.toString());
        } catch (NumberFormatException e) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"status\":\"error\",\"errorCode\":\"VALIDATION_ERROR\","
                    + "\"message\":\"Usia dan saldo harus berupa angka yang valid.\"}");
        } catch (AppException e) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"status\":\"error\",\"errorCode\":\"" + escapeJson(e.getErrorCode())
                    + "\",\"message\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void handleApiCampaignSummary(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            String campaignId = req.getParameter("campaignId");
            Campaign selected = (campaignId != null && !campaignId.trim().isEmpty())
                    ? campaignService.findCampaignById(campaignId.trim())
                    : null;
            if (selected == null) {
                writeJson(resp, HttpServletResponse.SC_NOT_FOUND,
                        "{\"status\":\"error\",\"message\":\"Kampanye tidak ditemukan.\"}");
                return;
            }
            double acc = reportService.calculatePredictionAccuracy(selected);
            StringBuilder json = new StringBuilder();
            json.append("{\"status\":\"ok\",")
                    .append("\"campaignId\":\"").append(escapeJson(selected.getCampaignId())).append("\",")
                    .append("\"namaCampaign\":\"").append(escapeJson(selected.getNamaCampaign())).append("\",")
                    .append("\"targets\":").append(selected.getTargetCustomers().size()).append(",")
                    .append("\"conversionRate\":").append(String.format(Locale.US, "%.4f", selected.getConversionRate())).append(",")
                    .append("\"predictionAccuracy\":").append(String.format(Locale.US, "%.4f", acc)).append(",")
                    .append("\"segments\":[");
            List<CustomerSegment> segs = selected.getSegments();
            for (int i = 0; i < segs.size(); i++) {
                if (i > 0) {
                    json.append(",");
                }
                CustomerSegment s = segs.get(i);
                json.append("{\"name\":\"").append(escapeJson(s.getSegmentName())).append("\",")
                        .append("\"size\":").append(s.getSize()).append("}");
            }
            json.append("]}");
            writeJson(resp, HttpServletResponse.SC_OK, json.toString());
        } catch (AppException e) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"status\":\"error\",\"message\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private String defaultIfBlank(String val, String fallback) {
        return (val == null || val.trim().isEmpty()) ? fallback : val.trim();
    }

    public void showCampaignReport(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Campaign> campaigns = campaignService.getCampaigns();
            req.setAttribute("campaigns", campaigns);

            String campaignId = req.getParameter("campaignId");
            Campaign selected = null;
            if (campaignId != null && !campaignId.trim().isEmpty()) {
                selected = campaignService.findCampaignById(campaignId.trim());
            } else if (!campaigns.isEmpty()) {
                selected = campaigns.get(0);
            }

            if (selected != null) {
                req.setAttribute("selectedCampaign", selected);
                req.setAttribute("reportText", reportService.generateCampaignReport(selected));
                req.setAttribute("predictionAccuracy",
                        reportService.calculatePredictionAccuracy(selected));
            }
        } catch (AppException e) {
            handleError(e);
            req.setAttribute("campaigns", Collections.emptyList());
        }
        forward(req, resp, "/laporan.jsp");
    }

    @Override
    public String getRequiredFeature() {
        return User.FEATURE_VIEW_REPORTS;
    }
}
