package model;

import exception.ValidationException;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Menyimpan hasil prediksi minat deposito berjangka untuk satu nasabah
 * beserta pencatatan hasil aktual setelah kampanye dijalankan.
 */
public class PredictionRecord {

    public static final String POTENTIAL_HIGH = "TINGGI";
    public static final String POTENTIAL_MEDIUM = "SEDANG";
    public static final String POTENTIAL_LOW = "RENDAH";

    private String recordId;
    private String campaignId;
    private Customer customer;
    private double probability;
    private boolean predictedSubscribe;
    private String modelName;
    private LocalDateTime predictedAt;
    private Boolean actualOutcome;

    public PredictionRecord() {
        this.recordId = "PRD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.campaignId = null;
        this.probability = 0.0;
        this.predictedSubscribe = false;
        this.modelName = "";
        this.predictedAt = LocalDateTime.now();
        this.actualOutcome = null;
    }

    public PredictionRecord(Customer customer, double probability, String modelName)
            throws ValidationException {
        this();
        setCustomer(customer);
        setProbability(probability);
        this.predictedSubscribe = probability >= 0.5;
        setModelName(modelName);
    }

    public PredictionRecord(String recordId, Customer customer, double probability,
            boolean predictedSubscribe, String modelName,
            LocalDateTime predictedAt, Boolean actualOutcome) throws ValidationException {
        setRecordId(recordId);
        setCustomer(customer);
        setProbability(probability);
        setPredictedSubscribe(predictedSubscribe);
        setModelName(modelName);
        setPredictedAt(predictedAt);
        this.actualOutcome = actualOutcome;
    }

    public double getProbability() {
        return probability;
    }

    public final void setProbability(double probability) throws ValidationException {
        if (Double.isNaN(probability) || Double.isInfinite(probability)
                || probability < 0.0 || probability > 1.0) {
            throw new ValidationException(
                    "Probabilitas prediksi harus berada pada rentang 0.0 hingga 1.0 (diterima: "
                    + probability + ").");
        }
        this.probability = probability;
    }

    public String getPotentialLevel() {
        if (probability >= 0.7) {
            return POTENTIAL_HIGH;
        } else if (probability >= 0.4) {
            return POTENTIAL_MEDIUM;
        } else {
            return POTENTIAL_LOW;
        }
    }

    public void setActualOutcome(boolean actualOutcome) {
        this.actualOutcome = Boolean.valueOf(actualOutcome);
    }

    public void setActualOutcomeObject(Boolean actualOutcome) {
        this.actualOutcome = actualOutcome;
    }

    public Boolean getActualOutcome() {
        return actualOutcome;
    }

    public boolean isCorrect() {
        return actualOutcome != null && actualOutcome.booleanValue() == predictedSubscribe;
    }

    public String getRecordId() {
        return recordId;
    }

    public final void setRecordId(String recordId) throws ValidationException {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new ValidationException("Record ID prediksi tidak boleh kosong.");
        }
        this.recordId = recordId.trim();
    }

    public String getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(String campaignId) {
        this.campaignId = (campaignId == null || campaignId.trim().isEmpty())
                ? null
                : campaignId.trim();
    }

    public Customer getCustomer() {
        return customer;
    }

    public final void setCustomer(Customer customer) throws ValidationException {
        if (customer == null) {
            throw new ValidationException("Objek nasabah pada hasil prediksi tidak boleh null.");
        }
        this.customer = customer;
    }

    public boolean isPredictedSubscribe() {
        return predictedSubscribe;
    }

    public final void setPredictedSubscribe(boolean predictedSubscribe) {
        this.predictedSubscribe = predictedSubscribe;
    }

    public String getModelName() {
        return modelName;
    }

    public final void setModelName(String modelName) throws ValidationException {
        if (modelName == null || modelName.trim().isEmpty()) {
            throw new ValidationException("Nama model prediksi tidak boleh kosong.");
        }
        this.modelName = modelName.trim();
    }

    public LocalDateTime getPredictedAt() {
        return predictedAt;
    }

    public final void setPredictedAt(LocalDateTime predictedAt) throws ValidationException {
        if (predictedAt == null) {
            throw new ValidationException("Waktu prediksi (predictedAt) tidak boleh null.");
        }
        this.predictedAt = predictedAt;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PredictionRecord)) {
            return false;
        }
        PredictionRecord other = (PredictionRecord) obj;
        return Objects.equals(this.recordId, other.recordId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recordId);
    }
}
