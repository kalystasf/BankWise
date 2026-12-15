package controller;

import exception.AppException;
import exception.ValidationException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Campaign;
import model.Customer;
import model.MarketingStaff;
import model.PredictionRecord;
import model.User;
import service.CampaignService;
import service.CustomerService;
import service.MLPredictionService;
import service.PredictionService;
import service.RuleBasedPredictionService;

/**
 * Controller untuk Fitur 7-12: Pembuatan Kampanye, Penentuan Target, Pemilihan Model,
 * Prediksi Minat, Segmentasi Nasabah, dan Pencatatan Hasil Kampanye (Marketing Staff).
 */
@WebServlet(name = "CampaignController", urlPatterns = {"/campaigns"})
public class CampaignController extends BaseController {

    private static final long serialVersionUID = 1L;
    private static final String SESSION_MODEL_CHOICE = "selectedModelType";

    private CampaignService campaignService;
    private CustomerService customerService;

    @Override
    public void init() throws ServletException {
        this.campaignService = new CampaignService(new RuleBasedPredictionService());
        this.customerService = new CustomerService();
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        syncPredictionModelFromSession(req);

        String view = req.getParameter("view");
        if ("targets".equalsIgnoreCase(view)) {
            prepareTargetsView(req, resp);
        } else if ("predict".equalsIgnoreCase(view)) {
            preparePredictView(req, resp);
        } else if ("segments".equalsIgnoreCase(view)) {
            showSegments(req, resp);
        } else if ("outcomes".equalsIgnoreCase(view)) {
            prepareOutcomesView(req, resp);
        } else {
            showCampaignList(req, resp);
        }
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!ensureAuthorized(req, resp)) {
            return;
        }
        syncPredictionModelFromSession(req);

        String action = req.getParameter("action");
        if ("create".equalsIgnoreCase(action)) {
            createCampaign(req, resp);
        } else if ("selectTargets".equalsIgnoreCase(action)) {
            selectTargets(req, resp);
        } else if ("selectModel".equalsIgnoreCase(action)) {
            selectModel(req, resp);
        } else if ("runPrediction".equalsIgnoreCase(action)) {
            runPrediction(req, resp);
        } else if ("showSegments".equalsIgnoreCase(action)) {
            showSegments(req, resp);
        } else if ("recordOutcome".equalsIgnoreCase(action)) {
            recordOutcome(req, resp);
        } else {
            showCampaignList(req, resp);
        }
    }

    public void createCampaign(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User currentUser = getLoggedInUser(req);
        if (!(currentUser instanceof MarketingStaff)) {
            handleError(new ValidationException("Hanya Marketing Staff yang dapat membuat kampanye."));
            showCampaignList(req, resp);
            return;
        }

        String namaCampaign = req.getParameter("namaCampaign");
        String startStr = req.getParameter("tanggalMulai");
        String endStr = req.getParameter("tanggalSelesai");

        try {
            MarketingStaff staff = (MarketingStaff) currentUser;
            Campaign created;
            if (startStr != null && !startStr.trim().isEmpty()
                    && endStr != null && !endStr.trim().isEmpty()) {
                LocalDate startDate = parseDate(startStr, "Tanggal mulai");
                LocalDate endDate = parseDate(endStr, "Tanggal selesai");
                created = campaignService.createCampaign(staff, namaCampaign, startDate, endDate);
            } else {
                created = campaignService.createCampaign(staff, namaCampaign);
            }
            req.setAttribute("successMessage",
                    "Kampanye '" + created.getNamaCampaign() + "' (" + created.getCampaignId()
                    + ") berhasil dibuat.");
        } catch (AppException e) {
            handleError(e);
        }

        showCampaignList(req, resp);
    }

    public void selectTargets(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String campaignId = req.getParameter("campaignId");
        String selectionMode = req.getParameter("selectionMode");

        try {
            Campaign campaign = requireCampaign(campaignId);
            List<Customer> selectedCustomers = new ArrayList<>();

            if ("filtered".equalsIgnoreCase(selectionMode)) {
                selectedCustomers = resolveFilteredCustomers(req);
                String maxLimitStr = req.getParameter("maxTargets");
                if (maxLimitStr != null && !maxLimitStr.trim().isEmpty()) {
                    int limit = Integer.parseInt(maxLimitStr.trim());
                    if (limit > 0 && selectedCustomers.size() > limit) {
                        selectedCustomers = new ArrayList<>(selectedCustomers.subList(0, limit));
                    }
                }
            } else {
                String[] customerIds = req.getParameterValues("customerIds");
                if (customerIds != null) {
                    for (String id : customerIds) {
                        Customer c = customerService.findById(id);
                        if (c != null) {
                            selectedCustomers.add(c);
                        }
                    }
                }
            }

            campaignService.setTargets(campaign, selectedCustomers);
            req.setAttribute("successMessage",
                    "Berhasil menyimpan " + selectedCustomers.size()
                    + " nasabah sebagai sasaran kampanye '" + campaign.getNamaCampaign() + "'.");
        } catch (NumberFormatException e) {
            handleError(new ValidationException("Batas jumlah target harus berupa angka bulat."));
        } catch (AppException e) {
            handleError(e);
        }

        prepareTargetsView(req, resp);
    }

    public void selectModel(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String modelType = req.getParameter("modelType");
        String campaignId = req.getParameter("campaignId");

        try {
            PredictionService chosen = resolveModelByType(modelType);
            campaignService.setPredictionService(chosen);
            HttpSession session = req.getSession(true);
            session.setAttribute(SESSION_MODEL_CHOICE,
                    "ML".equalsIgnoreCase(modelType) ? "ML" : "RULE_BASED");
            req.setAttribute("successMessage",
                    "Model prediksi aktif berhasil diubah menjadi: " + chosen.getModelName());
        } catch (AppException e) {
            handleError(e);
        }

        if (campaignId != null && !campaignId.trim().isEmpty()) {
            preparePredictView(req, resp);
        } else {
            showCampaignList(req, resp);
        }
    }

    public void runPrediction(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String campaignId = req.getParameter("campaignId");
        String modelType = req.getParameter("modelType");

        try {
            if (modelType != null && !modelType.trim().isEmpty()) {
                PredictionService chosen = resolveModelByType(modelType);
                campaignService.setPredictionService(chosen);
                req.getSession(true).setAttribute(SESSION_MODEL_CHOICE,
                        "ML".equalsIgnoreCase(modelType) ? "ML" : "RULE_BASED");
            }

            Campaign campaign = requireCampaign(campaignId);
            campaignService.runPrediction(campaign);
            campaignService.buildSegments(campaign);

            req.setAttribute("successMessage",
                    "Prediksi minat dan segmentasi selesai dijalankan untuk "
                    + campaign.getPredictions().size() + " nasabah menggunakan "
                    + campaignService.getPredictionService().getModelName() + ".");
        } catch (AppException e) {
            handleError(e);
        }

        preparePredictView(req, resp);
    }

    public void showSegments(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String campaignId = req.getParameter("campaignId");
        try {
            Campaign campaign = requireCampaign(campaignId);
            if (!campaign.getPredictions().isEmpty() && campaign.getSegments().isEmpty()) {
                campaignService.buildSegments(campaign);
            } else if ("showSegments".equalsIgnoreCase(req.getParameter("action"))) {
                campaignService.buildSegments(campaign);
                req.setAttribute("successMessage",
                        "Segmentasi nasabah berhasil diperbarui berdasarkan hasil prediksi.");
            }
            req.setAttribute("campaign", campaign);
        } catch (AppException e) {
            handleError(e);
        }
        forward(req, resp, "/kampanye/segmentasi.jsp");
    }

    public void recordOutcome(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String campaignId = req.getParameter("campaignId");
        String mode = req.getParameter("mode");

        try {
            Campaign campaign = requireCampaign(campaignId);

            if ("batch".equalsIgnoreCase(mode)) {
                int updatedCount = 0;
                for (PredictionRecord rec : campaign.getPredictions()) {
                    String val = req.getParameter("outcome_" + rec.getRecordId());
                    if ("true".equalsIgnoreCase(val) || "false".equalsIgnoreCase(val)) {
                        campaignService.recordOutcome(
                                campaign, rec.getRecordId(), Boolean.parseBoolean(val));
                        updatedCount++;
                    }
                }
                if ("COMPLETED".equalsIgnoreCase(req.getParameter("markCompleted"))) {
                    campaignService.updateCampaignStatus(campaign, Campaign.STATUS_COMPLETED);
                }
                req.setAttribute("successMessage",
                        "Berhasil menyimpan pencatatan hasil aktual untuk "
                        + updatedCount + " nasabah.");
            } else {
                String recordId = req.getParameter("recordId");
                boolean subscribed = Boolean.parseBoolean(req.getParameter("actualOutcome"));
                campaignService.recordOutcome(campaign, recordId, subscribed);
                req.setAttribute("successMessage",
                        "Hasil aktual nasabah pada record '" + recordId + "' berhasil dicatat.");
            }
        } catch (AppException e) {
            handleError(e);
        }

        prepareOutcomesView(req, resp);
    }

    @Override
    public String getRequiredFeature() {
        return User.FEATURE_CREATE_CAMPAIGN;
    }

    private void showCampaignList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("campaigns", campaignService.getCampaigns());
            populateModelMeta(req);
        } catch (AppException e) {
            handleError(e);
            req.setAttribute("campaigns", Collections.emptyList());
        }
        forward(req, resp, "/kampanye/daftar_kampanye.jsp");
    }

    private void prepareTargetsView(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String campaignId = req.getParameter("campaignId");
        try {
            Campaign campaign = requireCampaign(campaignId);
            req.setAttribute("campaign", campaign);

            Set<String> existingTargetIds = new HashSet<>();
            for (Customer t : campaign.getTargetCustomers()) {
                existingTargetIds.add(t.getCustomerId());
            }
            req.setAttribute("existingTargetIds", existingTargetIds);
            req.setAttribute("availableJobs", customerService.getAvailableJobs());

            List<Customer> candidates = resolveFilteredCustomers(req);
            req.setAttribute("totalMatchingCandidates", candidates.size());
            req.setAttribute("candidateCustomers",
                    candidates.size() > 100 ? candidates.subList(0, 100) : candidates);
        } catch (AppException e) {
            handleError(e);
        }
        forward(req, resp, "/kampanye/pilih_target.jsp");
    }

    private void preparePredictView(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String campaignId = req.getParameter("campaignId");
        try {
            Campaign campaign = requireCampaign(campaignId);
            req.setAttribute("campaign", campaign);
            populateModelMeta(req);
        } catch (AppException e) {
            handleError(e);
        }
        forward(req, resp, "/kampanye/prediksi.jsp");
    }

    private void prepareOutcomesView(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String campaignId = req.getParameter("campaignId");
        try {
            Campaign campaign = requireCampaign(campaignId);
            req.setAttribute("campaign", campaign);
        } catch (AppException e) {
            handleError(e);
        }
        forward(req, resp, "/kampanye/catat_hasil.jsp");
    }

    private List<Customer> resolveFilteredCustomers(HttpServletRequest req) throws AppException {
        String filterJob = req.getParameter("filterJob");
        String minAgeStr = req.getParameter("minAge");
        String maxAgeStr = req.getParameter("maxAge");

        req.setAttribute("filterJob", filterJob);
        req.setAttribute("minAge", minAgeStr);
        req.setAttribute("maxAge", maxAgeStr);

        if (minAgeStr != null && !minAgeStr.trim().isEmpty()
                && maxAgeStr != null && !maxAgeStr.trim().isEmpty()) {
            try {
                int minAge = Integer.parseInt(minAgeStr.trim());
                int maxAge = Integer.parseInt(maxAgeStr.trim());
                List<Customer> byAge = customerService.filterCustomers(minAge, maxAge);
                if (filterJob != null && !filterJob.trim().isEmpty()
                        && !"ALL".equalsIgnoreCase(filterJob.trim())) {
                    List<Customer> combined = new ArrayList<>();
                    for (Customer c : byAge) {
                        if (filterJob.trim().equalsIgnoreCase(c.getJob())) {
                            combined.add(c);
                        }
                    }
                    return combined;
                }
                return byAge;
            } catch (NumberFormatException e) {
                throw new ValidationException("Filter rentang usia harus berupa angka bulat.");
            }
        }

        if (filterJob != null && !filterJob.trim().isEmpty()
                && !"ALL".equalsIgnoreCase(filterJob.trim())) {
            return customerService.filterCustomers(filterJob.trim());
        }
        return customerService.getAllCustomers();
    }

    private Campaign requireCampaign(String campaignId) throws AppException {
        Campaign campaign = campaignService.findCampaignById(campaignId);
        if (campaign == null) {
            throw new ValidationException(
                    "Kampanye dengan ID '" + campaignId + "' tidak ditemukan.");
        }
        return campaign;
    }

    private PredictionService resolveModelByType(String modelType) throws ValidationException {
        if ("ML".equalsIgnoreCase(modelType)) {
            return MLPredictionService.getSharedInstance();
        } else if ("RULE_BASED".equalsIgnoreCase(modelType) || modelType == null) {
            return new RuleBasedPredictionService();
        }
        throw new ValidationException("Tipe model prediksi tidak dikenali: " + modelType);
    }

    private void syncPredictionModelFromSession(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String choice = (session != null)
                ? (String) session.getAttribute(SESSION_MODEL_CHOICE)
                : null;
        try {
            if ("ML".equalsIgnoreCase(choice)) {
                campaignService.setPredictionService(MLPredictionService.getSharedInstance());
            } else {
                campaignService.setPredictionService(new RuleBasedPredictionService());
            }
        } catch (ValidationException ignored) {
            // Aman karena instance tidak null
        }
    }

    private void populateModelMeta(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        String choice = (session != null && session.getAttribute(SESSION_MODEL_CHOICE) != null)
                ? (String) session.getAttribute(SESSION_MODEL_CHOICE)
                : "RULE_BASED";
        req.setAttribute("selectedModelType", choice);
        req.setAttribute("activeModelName", campaignService.getPredictionService().getModelName());
        req.setAttribute("mlTrained", MLPredictionService.getSharedInstance().isTrained());
    }

    private LocalDate parseDate(String raw, String fieldLabel) throws ValidationException {
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException(
                    fieldLabel + " harus berformat YYYY-MM-DD (diterima: " + raw + ").");
        }
    }
}
