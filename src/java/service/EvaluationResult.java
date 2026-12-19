package service;

/**
 * Menyimpan matriks evaluasi (Confusion Matrix) suatu model prediksi
 * dan menghitung metrik Accuracy, Precision, Recall, serta F1-Score.
 */
public class EvaluationResult {

    private String modelName;
    private int truePositive;
    private int falsePositive;
    private int trueNegative;
    private int falseNegative;

    public EvaluationResult(String modelName, int truePositive, int falsePositive,
            int trueNegative, int falseNegative) {
        this.modelName = (modelName == null || modelName.trim().isEmpty())
                ? "Unknown Model"
                : modelName.trim();
        this.truePositive = Math.max(0, truePositive);
        this.falsePositive = Math.max(0, falsePositive);
        this.trueNegative = Math.max(0, trueNegative);
        this.falseNegative = Math.max(0, falseNegative);
    }

    public double getAccuracy() {
        int total = getTotalSamples();
        if (total == 0) {
            return 0.0;
        }
        return (double) (truePositive + trueNegative) / total;
    }

    public double getPrecision() {
        int predictedPositives = truePositive + falsePositive;
        if (predictedPositives == 0) {
            return 0.0;
        }
        return (double) truePositive / predictedPositives;
    }

    public double getRecall() {
        int actualPositives = truePositive + falseNegative;
        if (actualPositives == 0) {
            return 0.0;
        }
        return (double) truePositive / actualPositives;
    }

    public double getF1Score() {
        double precision = getPrecision();
        double recall = getRecall();
        if (precision + recall == 0.0) {
            return 0.0;
        }
        return (2.0 * precision * recall) / (precision + recall);
    }

    /**
     * Specificity (True Negative Rate): kemampuan model mengenali nasabah
     * yang memang tidak berlangganan deposito.
     */
    public double getSpecificity() {
        int actualNegatives = trueNegative + falsePositive;
        if (actualNegatives == 0) {
            return 0.0;
        }
        return (double) trueNegative / actualNegatives;
    }

    /**
     * Balanced Accuracy: rata-rata Recall dan Specificity. Lebih adil daripada
     * Accuracy biasa untuk data tidak seimbang, karena model yang selalu menebak
     * "tidak berlangganan" tidak lagi terlihat bagus.
     */
    public double getBalancedAccuracy() {
        return (getRecall() + getSpecificity()) / 2.0;
    }

    public int getTotalSamples() {
        return truePositive + falsePositive + trueNegative + falseNegative;
    }

    public String getModelName() {
        return modelName;
    }

    public int getTruePositive() {
        return truePositive;
    }

    public int getFalsePositive() {
        return falsePositive;
    }

    public int getTrueNegative() {
        return trueNegative;
    }

    public int getFalseNegative() {
        return falseNegative;
    }
}
