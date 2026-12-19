package service;

import exception.AppException;
import exception.ModelNotTrainedException;
import exception.ValidationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import model.Customer;
import model.PredictionRecord;

/**
 * Layanan prediksi Machine Learning menggunakan algoritma Class-Weighted
 * Logistic Regression dengan regularisasi L2 dan One-Hot + Z-Score encoding.
 */
public class MLPredictionService implements PredictionService {

    public static final String MODEL_NAME = "Machine Learning (Logistic Regression)";

    private static final List<String> JOB_CATEGORIES = Arrays.asList(
            "admin.", "blue-collar", "entrepreneur", "housemaid", "management",
            "retired", "self-employed", "services", "student", "technician",
            "unemployed", "unknown"
    );
    private static final List<String> MARITAL_CATEGORIES = Arrays.asList(
            "divorced", "married", "single", "unknown"
    );
    private static final List<String> EDUCATION_CATEGORIES = Arrays.asList(
            "primary", "secondary", "tertiary", "unknown"
    );
    private static final List<String> CONTACT_CATEGORIES = Arrays.asList(
            "cellular", "telephone", "unknown"
    );
    private static final List<String> POUTCOME_CATEGORIES = Arrays.asList(
            "failure", "other", "success", "unknown"
    );

    // 10 fitur numerik/biner + total kategori one-hot + 1 bias
    private static final int NUMERIC_FEATURE_COUNT = 10;
    private static final int TOTAL_FEATURES = 1
            + NUMERIC_FEATURE_COUNT
            + JOB_CATEGORIES.size()
            + MARITAL_CATEGORIES.size()
            + EDUCATION_CATEGORIES.size()
            + CONTACT_CATEGORIES.size()
            + POUTCOME_CATEGORIES.size();

    private static final MLPredictionService SHARED_INSTANCE = new MLPredictionService();

    private double threshold;
    private boolean trained;
    private double[] weights;
    private double[] numericMeans;
    private double[] numericStds;

    public MLPredictionService() {
        this.threshold = 0.55;
        this.trained = false;
    }

    public MLPredictionService(double threshold) throws ValidationException {
        setThreshold(threshold);
        this.trained = false;
    }

    public static MLPredictionService getSharedInstance() {
        return SHARED_INSTANCE;
    }

    public synchronized void trainModel(List<Customer> trainData) throws AppException {
        if (trainData == null || trainData.size() < 10) {
            throw new ValidationException(
                    "Data latih minimal terdiri dari 10 data nasabah untuk melatih model ML.");
        }

        int n = trainData.size();
        int positiveCount = 0;
        double[][] rawNumeric = new double[n][NUMERIC_FEATURE_COUNT];
        int[] labels = new int[n];

        for (int i = 0; i < n; i++) {
            Customer c = trainData.get(i);
            if (c == null) {
                throw new ValidationException("Data latih mengandung objek Customer bernilai null.");
            }
            rawNumeric[i] = extractRawNumeric(c);
            labels[i] = c.isSubscribed() ? 1 : 0;
            positiveCount += labels[i];
        }

        if (positiveCount == 0 || positiveCount == n) {
            throw new ValidationException(
                    "Data latih harus memiliki variasi kelas positif dan negatif (subscribed yes/no).");
        }

        // Hitung rata-rata dan standar deviasi untuk Z-score standardization
        this.numericMeans = new double[NUMERIC_FEATURE_COUNT];
        this.numericStds = new double[NUMERIC_FEATURE_COUNT];

        for (int j = 0; j < NUMERIC_FEATURE_COUNT; j++) {
            double sum = 0.0;
            for (int i = 0; i < n; i++) {
                sum += rawNumeric[i][j];
            }
            numericMeans[j] = sum / n;

            double sqSum = 0.0;
            for (int i = 0; i < n; i++) {
                double diff = rawNumeric[i][j] - numericMeans[j];
                sqSum += diff * diff;
            }
            double std = Math.sqrt(sqSum / n);
            numericStds[j] = (std < 1e-8) ? 1.0 : std;
        }

        double[][] featureMatrix = new double[n][TOTAL_FEATURES];
        for (int i = 0; i < n; i++) {
            featureMatrix[i] = buildFeatureVector(trainData.get(i));
        }

        // Pembobotan kelas moderat untuk menangani ketidakseimbangan kelas deposito (~11.5% yes)
        int negativeCount = n - positiveCount;
        double rawRatio = (double) negativeCount / positiveCount;
        double posWeight = Math.min(2.8, Math.max(1.0, Math.sqrt(rawRatio) * 0.90));
        double negWeight = 1.0;

        double[] w = new double[TOTAL_FEATURES];
        double[] gradSqAccum = new double[TOTAL_FEATURES];
        double baseLr = 0.30;
        double l2Lambda = 0.002;
        int epochs = 300;

        for (int epoch = 0; epoch < epochs; epoch++) {
            double[] gradients = new double[TOTAL_FEATURES];
            for (int i = 0; i < n; i++) {
                double z = dotProduct(w, featureMatrix[i]);
                double pred = sigmoid(z);
                double sampleWeight = (labels[i] == 1) ? posWeight : negWeight;
                double error = sampleWeight * (pred - labels[i]);
                for (int j = 0; j < TOTAL_FEATURES; j++) {
                    gradients[j] += error * featureMatrix[i][j];
                }
            }

            for (int j = 0; j < TOTAL_FEATURES; j++) {
                double reg = (j == 0) ? 0.0 : l2Lambda * w[j];
                double g = (gradients[j] / n) + reg;
                gradSqAccum[j] += g * g;
                w[j] -= (baseLr / Math.sqrt(gradSqAccum[j] + 1e-8)) * g;
            }
        }

        this.weights = w;
        this.trained = true;

        // Kalibrasi threshold otomatis pada data latih untuk memaksimalkan F1-Score
        tuneOptimalThreshold(featureMatrix, labels);
    }

    @Override
    public synchronized PredictionRecord predict(Customer customer) throws AppException {
        if (!trained || weights == null) {
            throw new ModelNotTrainedException(
                    "Model Machine Learning belum dilatih. Silakan jalankan pelatihan model terlebih dahulu.");
        }
        if (customer == null) {
            throw new ValidationException("Data nasabah yang diprediksi tidak boleh null.");
        }

        double[] x = buildFeatureVector(customer);
        double probability = sigmoid(dotProduct(weights, x));
        PredictionRecord record = new PredictionRecord(customer, probability, getModelName());
        record.setPredictedSubscribe(probability >= threshold);
        return record;
    }

    @Override
    public synchronized List<PredictionRecord> predictAll(List<Customer> customers)
            throws AppException {
        if (!trained || weights == null) {
            throw new ModelNotTrainedException(
                    "Model Machine Learning belum dilatih. Silakan jalankan pelatihan model terlebih dahulu.");
        }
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

    public boolean isTrained() {
        return trained;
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

    private void tuneOptimalThreshold(double[][] featureMatrix, int[] labels) {
        double bestThreshold = 0.50;
        double bestF1 = -1.0;

        double[] probs = new double[featureMatrix.length];
        for (int i = 0; i < featureMatrix.length; i++) {
            probs[i] = sigmoid(dotProduct(weights, featureMatrix[i]));
        }

                // Loop memakai bilangan bulat (44..78, langkah 2) lalu dibagi 100,
        // agar tidak terjadi akumulasi galat floating-point yang bisa melewatkan 0.78.
        for (int step = 44; step <= 78; step += 2) {
            double cand = step / 100.0;
            int tp = 0;
            int fp = 0;
            int fn = 0;
            for (int i = 0; i < probs.length; i++) {
                boolean pred = probs[i] >= cand;
                if (pred && labels[i] == 1) {
                    tp++;
                } else if (pred && labels[i] == 0) {
                    fp++;
                } else if (!pred && labels[i] == 1) {
                    fn++;
                }
            }
            double precision = (tp + fp == 0) ? 0.0 : (double) tp / (tp + fp);
            double recall = (tp + fn == 0) ? 0.0 : (double) tp / (tp + fn);
            double f1 = (precision + recall == 0.0)
                    ? 0.0
                    : (2.0 * precision * recall) / (precision + recall);
            if (f1 > bestF1) {
                bestF1 = f1;
                bestThreshold = cand;
            }
        }
        this.threshold = bestThreshold;
    }

    private double[] extractRawNumeric(Customer c) {
        double bal = c.getBalance();
        double signedLogBalance = Math.signum(bal) * Math.log1p(Math.abs(bal));
        double previouslyContacted = (c.getPdays() >= 0) ? 1.0 : 0.0;
        double recentContactScore = (c.getPdays() >= 0) ? 1.0 / (1.0 + c.getPdays() / 30.0) : 0.0;
        double ageExtremes = (c.getAge() < 28 || c.getAge() >= 60) ? 1.0 : 0.0;

        return new double[]{
            c.getAge(),
            ageExtremes,
            signedLogBalance,
            c.isHasCreditDefault() ? 1.0 : 0.0,
            c.isHasHousingLoan() ? 1.0 : 0.0,
            c.isHasPersonalLoan() ? 1.0 : 0.0,
            Math.log1p(Math.max(0, c.getCampaignContacts())),
            previouslyContacted,
            recentContactScore,
            Math.log1p(Math.max(0, c.getPreviousContacts()))
        };
    }

    private double[] buildFeatureVector(Customer c) {
        double[] x = new double[TOTAL_FEATURES];
        int idx = 0;
        x[idx++] = 1.0; // Bias term

        double[] rawNum = extractRawNumeric(c);
        for (int j = 0; j < NUMERIC_FEATURE_COUNT; j++) {
            x[idx++] = (rawNum[j] - numericMeans[j]) / numericStds[j];
        }

        idx = encodeOneHot(x, idx, JOB_CATEGORIES, c.getJob());
        idx = encodeOneHot(x, idx, MARITAL_CATEGORIES, c.getMarital());
        idx = encodeOneHot(x, idx, EDUCATION_CATEGORIES, c.getEducation());
        idx = encodeOneHot(x, idx, CONTACT_CATEGORIES, c.getContactType());
        encodeOneHot(x, idx, POUTCOME_CATEGORIES, c.getPreviousOutcome());

        return x;
    }

    private int encodeOneHot(double[] vector, int startIdx, List<String> categories, String value) {
        String norm = (value == null || value.trim().isEmpty())
                ? "unknown"
                : value.trim().toLowerCase();
        int matched = categories.indexOf(norm);
        if (matched < 0) {
            matched = categories.indexOf("unknown");
        }
        if (matched >= 0) {
            vector[startIdx + matched] = 1.0;
        }
        return startIdx + categories.size();
    }

    private double dotProduct(double[] a, double[] b) {
        double sum = 0.0;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    private double sigmoid(double z) {
        if (z >= 35.0) {
            return 0.999999999999999;
        }
        if (z <= -35.0) {
            return 0.000000000000001;
        }
        return 1.0 / (1.0 + Math.exp(-z));
    }
}
