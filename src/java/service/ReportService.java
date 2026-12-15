package service;

import exception.AppException;
import exception.ValidationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import model.Campaign;
import model.Customer;
import model.CustomerSegment;
import model.PredictionRecord;

/**
 * Layanan bisnis untuk mengevaluasi dan membandingkan performa model prediksi,
 * serta menyusun laporan efektivitas kampanye pemasaran.
 */
public class ReportService {

    private List<PredictionService> models;
    private List<Customer> testData;

    public ReportService() {
        this.models = new ArrayList<>();
        this.testData = new ArrayList<>();
    }

    public void addModel(PredictionService model) throws ValidationException {
        if (model == null) {
            throw new ValidationException("Model prediksi yang ditambahkan tidak boleh null.");
        }
        for (int i = 0; i < models.size(); i++) {
            if (models.get(i).getModelName().equalsIgnoreCase(model.getModelName())) {
                models.set(i, model);
                return;
            }
        }
        models.add(model);
    }

    public void setTestData(List<Customer> testData) throws ValidationException {
        if (testData == null || testData.isEmpty()) {
            throw new ValidationException("Data uji (testData) untuk evaluasi tidak boleh kosong.");
        }
        this.testData = new ArrayList<>(testData);
    }

    public EvaluationResult evaluateModel(PredictionService model) throws AppException {
        if (model == null) {
            throw new ValidationException("Model yang akan dievaluasi tidak boleh null.");
        }
        if (testData == null || testData.isEmpty()) {
            throw new ValidationException(
                    "Data uji belum disiapkan. Panggil setTestData() terlebih dahulu.");
        }

        List<PredictionRecord> predictions = model.predictAll(testData);
        int tp = 0;
        int fp = 0;
        int tn = 0;
        int fn = 0;

        for (int i = 0; i < testData.size(); i++) {
            boolean actual = testData.get(i).isSubscribed();
            boolean predicted = predictions.get(i).isPredictedSubscribe();

            if (predicted && actual) {
                tp++;
            } else if (predicted && !actual) {
                fp++;
            } else if (!predicted && !actual) {
                tn++;
            } else {
                fn++;
            }
        }

        return new EvaluationResult(model.getModelName(), tp, fp, tn, fn);
    }

    public List<EvaluationResult> compareModels() throws AppException {
        if (models.isEmpty()) {
            throw new ValidationException("Belum ada model yang didaftarkan untuk dibandingkan.");
        }
        if (testData == null || testData.isEmpty()) {
            throw new ValidationException("Data uji belum tersedia untuk perbandingan model.");
        }

        List<EvaluationResult> results = new ArrayList<>(models.size());
        for (PredictionService model : models) {
            results.add(evaluateModel(model));
        }
        return results;
    }

    public String generateCampaignReport(Campaign campaign) throws ValidationException {
        if (campaign == null) {
            throw new ValidationException("Objek kampanye tidak boleh null.");
        }

        int totalTargets = campaign.getTargetCustomers().size();
        List<PredictionRecord> predictions = campaign.getPredictions();
        int totalPredictions = predictions.size();
        int predictedInterested = 0;
        int recordedCount = 0;
        int subscribedCount = 0;
        int correctPredictions = 0;
        String activeModelName = "-";

        for (PredictionRecord record : predictions) {
            if (activeModelName.equals("-") && record.getModelName() != null
                    && !record.getModelName().isEmpty()) {
                activeModelName = record.getModelName();
            }
            if (record.isPredictedSubscribe()) {
                predictedInterested++;
            }
            if (record.getActualOutcome() != null) {
                recordedCount++;
                if (Boolean.TRUE.equals(record.getActualOutcome())) {
                    subscribedCount++;
                }
                if (record.isCorrect()) {
                    correctPredictions++;
                }
            }
        }

        double conversionRatePct = campaign.getConversionRate() * 100.0;
        double predictionAccuracyPct = (recordedCount == 0)
                ? 0.0
                : ((double) correctPredictions / recordedCount) * 100.0;

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("LAPORAN EFEKTIVITAS KAMPANYE BANKWISE\n");
        sb.append("============================================================\n");
        sb.append("ID Kampanye          : ").append(campaign.getCampaignId()).append("\n");
        sb.append("Nama Kampanye        : ").append(campaign.getNamaCampaign()).append("\n");
        sb.append("Staf Pembuat         : ").append(campaign.getCreatedBy() != null
                ? campaign.getCreatedBy().getNamaLengkap()
                : "-").append("\n");
        sb.append("Periode Pelaksanaan  : ").append(campaign.getTanggalMulai())
                .append(" s/d ").append(campaign.getTanggalSelesai()).append("\n");
        sb.append("Status Kampanye      : ").append(campaign.getStatus()).append("\n");
        sb.append("Model Prediksi       : ").append(activeModelName).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Total Nasabah Target : ").append(totalTargets).append(" nasabah\n");
        sb.append("Total Diprediksi     : ").append(totalPredictions).append(" nasabah\n");
        sb.append("Prediksi Berminat    : ").append(predictedInterested).append(" nasabah\n");
        sb.append("Hasil Aktual Tercatat: ").append(recordedCount).append(" nasabah\n");
        sb.append("Aktual Berlangganan  : ").append(subscribedCount).append(" nasabah\n");
        sb.append(String.format(Locale.US, "Tingkat Konversi     : %.2f%%\n", conversionRatePct));
        sb.append(String.format(Locale.US, "Ketepatan Prediksi   : %.2f%% (%d/%d tepat)\n",
                predictionAccuracyPct, correctPredictions, recordedCount));

        if (!campaign.getSegments().isEmpty()) {
            sb.append("------------------------------------------------------------\n");
            sb.append("Distribusi Segmentasi Nasabah:\n");
            for (CustomerSegment segment : campaign.getSegments()) {
                sb.append(" - ").append(segment.getSegmentName())
                        .append(": ").append(segment.getSize()).append(" nasabah\n");
            }
        }
        sb.append("============================================================");
        return sb.toString();
    }

    public double calculatePredictionAccuracy(Campaign campaign) {
        if (campaign == null || campaign.getPredictions().isEmpty()) {
            return 0.0;
        }
        int recorded = 0;
        int correct = 0;
        for (PredictionRecord record : campaign.getPredictions()) {
            if (record.getActualOutcome() != null) {
                recorded++;
                if (record.isCorrect()) {
                    correct++;
                }
            }
        }
        return (recorded == 0) ? 0.0 : (double) correct / recorded;
    }

    public List<PredictionService> getModels() {
        return Collections.unmodifiableList(models);
    }

    public List<Customer> getTestData() {
        return Collections.unmodifiableList(testData);
    }
}
