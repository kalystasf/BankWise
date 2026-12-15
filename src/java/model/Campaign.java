package model;

import exception.ValidationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representasi kampanye pemasaran deposito berjangka.
 * Memiliki relasi asosiasi dengan MarketingStaff, agregasi dengan Customer,
 * serta komposisi dengan PredictionRecord dan CustomerSegment.
 */
public class Campaign {

    public static final String STATUS_DRAFT = "DRAFT";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private String campaignId;
    private String namaCampaign;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private String status;
    private MarketingStaff createdBy;
    private List<Customer> targetCustomers;
    private List<PredictionRecord> predictions;
    private List<CustomerSegment> segments;

    public Campaign() {
        this.campaignId = "";
        this.namaCampaign = "";
        this.tanggalMulai = LocalDate.now();
        this.tanggalSelesai = LocalDate.now().plusMonths(1);
        this.status = STATUS_DRAFT;
        this.targetCustomers = new ArrayList<>();
        this.predictions = new ArrayList<>();
        this.segments = new ArrayList<>();
    }

    public Campaign(String campaignId, String namaCampaign, MarketingStaff createdBy)
            throws ValidationException {
        this();
        setCampaignId(campaignId);
        setNamaCampaign(namaCampaign);
        setCreatedBy(createdBy);
    }

    public Campaign(String campaignId, String namaCampaign, LocalDate tanggalMulai,
            LocalDate tanggalSelesai, String status, MarketingStaff createdBy)
            throws ValidationException {
        this();
        setCampaignId(campaignId);
        setNamaCampaign(namaCampaign);
        setPeriode(tanggalMulai, tanggalSelesai);
        setStatus(status);
        setCreatedBy(createdBy);
    }

    public void addTarget(Customer customer) throws ValidationException {
        if (customer == null) {
            throw new ValidationException("Nasabah target tidak boleh null.");
        }
        if (!targetCustomers.contains(customer)) {
            targetCustomers.add(customer);
        }
    }

    public void addPrediction(PredictionRecord prediction) throws ValidationException {
        if (prediction == null) {
            throw new ValidationException("Data hasil prediksi tidak boleh null.");
        }
        if (this.campaignId != null && !this.campaignId.isEmpty()) {
            prediction.setCampaignId(this.campaignId);
        }
        // Ganti record lama bila nasabah yang sama diprediksi ulang dalam kampanye ini
        for (int i = 0; i < predictions.size(); i++) {
            Customer existingCustomer = predictions.get(i).getCustomer();
            if (existingCustomer != null && existingCustomer.equals(prediction.getCustomer())) {
                predictions.set(i, prediction);
                return;
            }
        }
        predictions.add(prediction);
    }

    public void addSegment(CustomerSegment segment) throws ValidationException {
        if (segment == null) {
            throw new ValidationException("Segmen nasabah tidak boleh null.");
        }
        segments.add(segment);
    }

    /**
     * Menghitung tingkat konversi (0.0 - 1.0) dari nasabah yang hasil aktualnya telah dicatat.
     */
    public double getConversionRate() {
        if (predictions.isEmpty()) {
            return 0.0;
        }
        int recordedCount = 0;
        int subscribedCount = 0;
        for (PredictionRecord record : predictions) {
            if (record.getActualOutcome() != null) {
                recordedCount++;
                if (Boolean.TRUE.equals(record.getActualOutcome())) {
                    subscribedCount++;
                }
            }
        }
        if (recordedCount == 0) {
            return 0.0;
        }
        return (double) subscribedCount / recordedCount;
    }

    public String getStatus() {
        return status;
    }

    public final void setStatus(String status) throws ValidationException {
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status kampanye tidak boleh kosong.");
        }
        this.status = status.trim().toUpperCase();
    }

    public String getCampaignId() {
        return campaignId;
    }

    public final void setCampaignId(String campaignId) throws ValidationException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            throw new ValidationException("Campaign ID tidak boleh kosong.");
        }
        this.campaignId = campaignId.trim();
    }

    public String getNamaCampaign() {
        return namaCampaign;
    }

    public final void setNamaCampaign(String namaCampaign) throws ValidationException {
        if (namaCampaign == null || namaCampaign.trim().isEmpty()) {
            throw new ValidationException("Nama kampanye tidak boleh kosong.");
        }
        this.namaCampaign = namaCampaign.trim();
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public final void setTanggalMulai(LocalDate tanggalMulai) throws ValidationException {
        if (tanggalMulai == null) {
            throw new ValidationException("Tanggal mulai kampanye tidak boleh null.");
        }
        if (this.tanggalSelesai != null && this.tanggalSelesai.isBefore(tanggalMulai)) {
            throw new ValidationException("Tanggal mulai tidak boleh melewati tanggal selesai kampanye.");
        }
        this.tanggalMulai = tanggalMulai;
    }

    public LocalDate getTanggalSelesai() {
        return tanggalSelesai;
    }

    public final void setTanggalSelesai(LocalDate tanggalSelesai) throws ValidationException {
        if (tanggalSelesai == null) {
            throw new ValidationException("Tanggal selesai kampanye tidak boleh null.");
        }
        if (this.tanggalMulai != null && tanggalSelesai.isBefore(this.tanggalMulai)) {
            throw new ValidationException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai kampanye.");
        }
        this.tanggalSelesai = tanggalSelesai;
    }

    public final void setPeriode(LocalDate tanggalMulai, LocalDate tanggalSelesai)
            throws ValidationException {
        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new ValidationException("Tanggal mulai dan tanggal selesai kampanye wajib diisi.");
        }
        if (tanggalSelesai.isBefore(tanggalMulai)) {
            throw new ValidationException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai kampanye.");
        }
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
    }

    public MarketingStaff getCreatedBy() {
        return createdBy;
    }

    public final void setCreatedBy(MarketingStaff createdBy) throws ValidationException {
        if (createdBy == null) {
            throw new ValidationException("Pembuat kampanye (MarketingStaff) tidak boleh null.");
        }
        this.createdBy = createdBy;
    }

    public List<Customer> getTargetCustomers() {
        return Collections.unmodifiableList(targetCustomers);
    }

    public void setTargetCustomers(List<Customer> targetCustomers) throws ValidationException {
        if (targetCustomers == null) {
            throw new ValidationException("Daftar target nasabah tidak boleh null.");
        }
        this.targetCustomers.clear();
        for (Customer customer : targetCustomers) {
            addTarget(customer);
        }
    }

    public List<PredictionRecord> getPredictions() {
        return Collections.unmodifiableList(predictions);
    }

    public void setPredictions(List<PredictionRecord> predictions) throws ValidationException {
        if (predictions == null) {
            throw new ValidationException("Daftar hasil prediksi tidak boleh null.");
        }
        this.predictions.clear();
        for (PredictionRecord record : predictions) {
            addPrediction(record);
        }
    }

    public void clearPredictions() {
        this.predictions.clear();
    }

    public List<CustomerSegment> getSegments() {
        return Collections.unmodifiableList(segments);
    }

    public void setSegments(List<CustomerSegment> segments) throws ValidationException {
        if (segments == null) {
            throw new ValidationException("Daftar segmen nasabah tidak boleh null.");
        }
        this.segments.clear();
        for (CustomerSegment segment : segments) {
            addSegment(segment);
        }
    }

    public void clearSegments() {
        this.segments.clear();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Campaign)) {
            return false;
        }
        Campaign other = (Campaign) obj;
        return Objects.equals(this.campaignId, other.campaignId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(campaignId);
    }
}
