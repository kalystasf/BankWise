package service;

import dao.CampaignDAO;
import dao.PredictionRecordDAO;
import exception.AppException;
import exception.DatabaseException;
import exception.ValidationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import model.Campaign;
import model.Customer;
import model.CustomerSegment;
import model.MarketingStaff;
import model.PredictionRecord;

/**
 * Layanan bisnis untuk siklus hidup kampanye pemasaran: pembuatan kampanye,
 * pemilihan target nasabah, eksekusi prediksi polimorfik, segmentasi, dan pencatatan hasil.
 */
public class CampaignService {

    private PredictionService predictionService;
    private CampaignDAO campaignDAO;
    private PredictionRecordDAO recordDAO;
    private List<Campaign> campaigns;

    public CampaignService() {
        this(new RuleBasedPredictionService());
    }

    public CampaignService(PredictionService predictionService) {
        this.predictionService = (predictionService != null)
                ? predictionService
                : new RuleBasedPredictionService();
        this.campaignDAO = new CampaignDAO();
        this.recordDAO = new PredictionRecordDAO();
        this.campaigns = new ArrayList<>();
    }

    public CampaignService(PredictionService predictionService,
            CampaignDAO campaignDAO, PredictionRecordDAO recordDAO) {
        this.predictionService = (predictionService != null)
                ? predictionService
                : new RuleBasedPredictionService();
        this.campaignDAO = (campaignDAO != null) ? campaignDAO : new CampaignDAO();
        this.recordDAO = (recordDAO != null) ? recordDAO : new PredictionRecordDAO();
        this.campaigns = new ArrayList<>();
    }

    public void setPredictionService(PredictionService predictionService)
            throws ValidationException {
        if (predictionService == null) {
            throw new ValidationException("Model PredictionService tidak boleh null.");
        }
        this.predictionService = predictionService;
    }

    public PredictionService getPredictionService() {
        return predictionService;
    }

    public Campaign createCampaign(MarketingStaff staff, String namaCampaign)
            throws AppException {
        if (staff == null) {
            throw new ValidationException("Staf pemasaran pembuat kampanye tidak boleh null.");
        }
        Campaign campaign = staff.buatCampaign(namaCampaign);
        campaignDAO.insert(campaign);
        campaigns.add(0, campaign);
        return campaign;
    }

    public Campaign createCampaign(MarketingStaff staff, String namaCampaign,
            LocalDate tanggalMulai, LocalDate tanggalSelesai) throws AppException {
        if (staff == null) {
            throw new ValidationException("Staf pemasaran pembuat kampanye tidak boleh null.");
        }
        Campaign campaign = staff.buatCampaign(namaCampaign);
        campaign.setPeriode(tanggalMulai, tanggalSelesai);
        campaignDAO.insert(campaign);
        campaigns.add(0, campaign);
        return campaign;
    }

    public void setTargets(Campaign campaign, List<Customer> targets) throws AppException {
        if (campaign == null) {
            throw new ValidationException("Objek kampanye tidak boleh null.");
        }
        if (targets == null || targets.isEmpty()) {
            throw new ValidationException(
                    "Pilih minimal satu nasabah untuk dijadikan target kampanye.");
        }
        campaign.setTargetCustomers(targets);
        campaignDAO.saveTargets(campaign.getCampaignId(), campaign.getTargetCustomers());

        if (Campaign.STATUS_DRAFT.equalsIgnoreCase(campaign.getStatus())) {
            campaign.setStatus(Campaign.STATUS_ACTIVE);
            campaignDAO.update(campaign);
        }
    }

    public void runPrediction(Campaign campaign) throws AppException {
        if (campaign == null) {
            throw new ValidationException("Objek kampanye tidak boleh null.");
        }
        if (predictionService == null) {
            throw new ValidationException("Model prediksi belum dipilih.");
        }

        List<Customer> targets = campaign.getTargetCustomers();
        if (targets.isEmpty()) {
            targets = campaignDAO.findTargetsByCampaign(campaign.getCampaignId());
            campaign.setTargetCustomers(targets);
        }
        if (targets.isEmpty()) {
            throw new ValidationException(
                    "Kampanye belum memiliki nasabah target. Tentukan target terlebih dahulu.");
        }

        List<PredictionRecord> results = predictionService.predictAll(targets);
        for (PredictionRecord record : results) {
            record.setCampaignId(campaign.getCampaignId());
        }

        campaign.setPredictions(results);
        recordDAO.saveBatchByCampaign(campaign.getCampaignId(), results);
    }

    public void buildSegments(Campaign campaign) throws AppException {
        if (campaign == null) {
            throw new ValidationException("Objek kampanye tidak boleh null.");
        }

        List<PredictionRecord> predictions = campaign.getPredictions();
        if (predictions.isEmpty()) {
            predictions = recordDAO.findByCampaign(campaign.getCampaignId());
            campaign.setPredictions(predictions);
        }
        if (predictions.isEmpty()) {
            throw new ValidationException(
                    "Belum ada hasil prediksi pada kampanye ini untuk disegmentasi.");
        }

        CustomerSegment highSegment = new CustomerSegment("Potensi Tinggi", 0.70, 1.00);
        CustomerSegment mediumSegment = new CustomerSegment("Potensi Sedang", 0.40, 0.70);
        CustomerSegment lowSegment = new CustomerSegment("Potensi Rendah", 0.00, 0.40);

        List<CustomerSegment> builtSegments = Arrays.asList(
                highSegment, mediumSegment, lowSegment
        );

        for (PredictionRecord record : predictions) {
            double prob = record.getProbability();
            Customer customer = record.getCustomer();
            for (CustomerSegment segment : builtSegments) {
                if (segment.isInSegment(prob)) {
                    segment.addMember(customer);
                    break;
                }
            }
        }

        campaign.setSegments(builtSegments);
        campaignDAO.saveSegments(campaign.getCampaignId(), builtSegments);
    }

    /**
     * Mencatat hasil aktual kampanye berdasarkan recordId atau customerId.
     */
    public void recordOutcome(Campaign campaign, String recordOrCustomerId,
            boolean actualOutcome) throws AppException {
        if (campaign == null) {
            throw new ValidationException("Objek kampanye tidak boleh null.");
        }
        if (recordOrCustomerId == null || recordOrCustomerId.trim().isEmpty()) {
            throw new ValidationException("ID hasil prediksi / nasabah tidak boleh kosong.");
        }

        List<PredictionRecord> predictions = campaign.getPredictions();
        if (predictions.isEmpty()) {
            predictions = recordDAO.findByCampaign(campaign.getCampaignId());
            campaign.setPredictions(predictions);
        }

        String key = recordOrCustomerId.trim();
        PredictionRecord matched = null;
        for (PredictionRecord record : campaign.getPredictions()) {
            if (record.getRecordId().equals(key)
                    || (record.getCustomer() != null
                    && record.getCustomer().getCustomerId().equals(key))) {
                matched = record;
                break;
            }
        }

        if (matched == null) {
            throw new ValidationException(
                    "Data prediksi untuk ID '" + key + "' tidak ditemukan pada kampanye ini.");
        }

        matched.setActualOutcome(actualOutcome);
        recordDAO.updateActualOutcome(matched.getRecordId(), actualOutcome);
    }

    public List<Campaign> getCampaigns() throws DatabaseException {
        this.campaigns = new ArrayList<>(campaignDAO.findAll());
        return Collections.unmodifiableList(this.campaigns);
    }

    public List<Campaign> getCampaignsByStaff(String staffUserId) throws DatabaseException {
        return campaignDAO.findByStaff(staffUserId);
    }

    public Campaign findCampaignById(String campaignId) throws AppException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            throw new ValidationException("Campaign ID tidak boleh kosong.");
        }
        return campaignDAO.findById(campaignId.trim());
    }

    public void updateCampaignStatus(Campaign campaign, String newStatus) throws AppException {
        if (campaign == null) {
            throw new ValidationException("Objek kampanye tidak boleh null.");
        }
        campaign.setStatus(newStatus);
        campaignDAO.update(campaign);
    }
}
