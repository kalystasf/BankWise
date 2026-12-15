package service;

import exception.AppException;
import exception.ValidationException;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import model.PredictionRecord;

/**
 * Model prediksi berbasis aturan (Rule-Based) sebagai baseline pembanding.
 * Menghitung skor peluang berlangganan dari saldo, status pinjaman, profil nasabah,
 * dan riwayat kampanye sebelumnya.
 */
public class RuleBasedPredictionService implements PredictionService {

    public static final String MODEL_NAME = "Rule-Based Baseline";

    private double minBalance;
    private double threshold;

    public RuleBasedPredictionService() {
        this.minBalance = 1500.0;
        this.threshold = 0.50;
    }

    public RuleBasedPredictionService(double minBalance, double threshold)
            throws ValidationException {
        setMinBalance(minBalance);
        setThreshold(threshold);
    }

    @Override
    public PredictionRecord predict(Customer customer) throws AppException {
        if (customer == null) {
            throw new ValidationException("Data nasabah yang diprediksi tidak boleh null.");
        }
        double score = hitungSkor(customer);
        PredictionRecord record = new PredictionRecord(customer, score, getModelName());
        record.setPredictedSubscribe(score >= threshold);
        return record;
    }

    @Override
    public List<PredictionRecord> predictAll(List<Customer> customers) throws AppException {
        if (customers == null) {
            throw new ValidationException("Daftar nasabah yang diprediksi tidak boleh null.");
        }
        List<PredictionRecord> results = new ArrayList<>(customers.size());
        for (Customer customer : customers) {
            if (customer != null) {
                results.add(predict(customer));
            }
        }
        return results;
    }

    @Override
    public String getModelName() {
        return MODEL_NAME;
    }

    private double hitungSkor(Customer customer) {
        double score = 0.12;

        // 1. Riwayat hasil kampanye sebelumnya (faktor paling signifikan)
        String prevOutcome = safeLower(customer.getPreviousOutcome());
        if ("success".equals(prevOutcome)) {
            score += 0.48;
        } else if ("other".equals(prevOutcome)) {
            score += 0.14;
        } else if ("failure".equals(prevOutcome)) {
            score += 0.04;
        }

        // 2. Kondisi saldo rata-rata tahunan
        double balance = customer.getBalance();
        if (balance >= minBalance * 2.0) {
            score += 0.16;
        } else if (balance >= minBalance) {
            score += 0.11;
        } else if (balance > 200.0) {
            score += 0.05;
        } else if (balance < 0.0) {
            score -= 0.08;
        }

        // 3. Status kredit macet dan tanggungan pinjaman
        if (customer.isHasCreditDefault()) {
            score -= 0.10;
        }
        if (!customer.isHasHousingLoan()) {
            score += 0.08;
        } else {
            score -= 0.03;
        }
        if (!customer.isHasPersonalLoan()) {
            score += 0.06;
        } else {
            score -= 0.06;
        }

        // 4. Karakteristik demografis & saluran komunikasi
        String job = safeLower(customer.getJob());
        if ("retired".equals(job) || "student".equals(job)) {
            score += 0.12;
        } else if ("management".equals(job) || "admin.".equals(job)) {
            score += 0.04;
        } else if ("blue-collar".equals(job)) {
            score -= 0.04;
        }

        int age = customer.getAge();
        if (age < 28 || age >= 60) {
            score += 0.07;
        }

        if ("tertiary".equals(safeLower(customer.getEducation()))) {
            score += 0.04;
        }

        String contact = safeLower(customer.getContactType());
        if ("cellular".equals(contact) || "telephone".equals(contact)) {
            score += 0.06;
        } else if ("unknown".equals(contact)) {
            score -= 0.07;
        }

        if (customer.getCampaignContacts() > 4) {
            score -= 0.05;
        }

        // Batasi probabilitas pada rentang wajar [0.01, 0.99]
        if (score < 0.01) {
            score = 0.01;
        } else if (score > 0.99) {
            score = 0.99;
        }
        return score;
    }

    public double getMinBalance() {
        return minBalance;
    }

    public final void setMinBalance(double minBalance) throws ValidationException {
        if (Double.isNaN(minBalance) || Double.isInfinite(minBalance)) {
            throw new ValidationException("Nilai minBalance tidak valid.");
        }
        this.minBalance = minBalance;
    }

    public double getThreshold() {
        return threshold;
    }

    public final void setThreshold(double threshold) throws ValidationException {
        if (Double.isNaN(threshold) || threshold <= 0.0 || threshold >= 1.0) {
            throw new ValidationException("Nilai threshold harus berada di antara 0.0 dan 1.0.");
        }
        this.threshold = threshold;
    }

    private String safeLower(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }
}
