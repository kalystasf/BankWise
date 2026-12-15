package model;

import exception.ValidationException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Mengelompokkan nasabah ke dalam segmen potensi minat (Tinggi, Sedang, Rendah)
 * berdasarkan rentang probabilitas hasil prediksi.
 */
public class CustomerSegment {

    private String segmentName;
    private double minProbability;
    private double maxProbability;
    private List<Customer> members;

    public CustomerSegment() {
        this.segmentName = "";
        this.minProbability = 0.0;
        this.maxProbability = 1.0;
        this.members = new ArrayList<>();
    }

    public CustomerSegment(String segmentName, double minProbability, double maxProbability)
            throws ValidationException {
        this.members = new ArrayList<>();
        setSegmentName(segmentName);
        setProbabilityRange(minProbability, maxProbability);
    }

    public boolean isInSegment(double probability) {
        if (Double.isNaN(probability) || probability < 0.0 || probability > 1.0) {
            return false;
        }
        if (Math.abs(minProbability - maxProbability) < 1e-9) {
            return Math.abs(probability - minProbability) < 1e-9;
        }
        if (Math.abs(maxProbability - 1.0) < 1e-9) {
            return probability >= minProbability && probability <= maxProbability;
        }
        return probability >= minProbability && probability < maxProbability;
    }

    public void addMember(Customer customer) throws ValidationException {
        if (customer == null) {
            throw new ValidationException("Anggota segmen nasabah tidak boleh null.");
        }
        if (!members.contains(customer)) {
            members.add(customer);
        }
    }

    public int getSize() {
        return members.size();
    }

    public String getSegmentName() {
        return segmentName;
    }

    public final void setSegmentName(String segmentName) throws ValidationException {
        if (segmentName == null || segmentName.trim().isEmpty()) {
            throw new ValidationException("Nama segmen nasabah tidak boleh kosong.");
        }
        this.segmentName = segmentName.trim();
    }

    public double getMinProbability() {
        return minProbability;
    }

    public final void setMinProbability(double minProbability) throws ValidationException {
        validateProbabilityValue(minProbability, "minProbability");
        if (minProbability > this.maxProbability) {
            throw new ValidationException(
                    "Batas minimum probabilitas tidak boleh lebih besar dari batas maksimum.");
        }
        this.minProbability = minProbability;
    }

    public double getMaxProbability() {
        return maxProbability;
    }

    public final void setMaxProbability(double maxProbability) throws ValidationException {
        validateProbabilityValue(maxProbability, "maxProbability");
        if (maxProbability < this.minProbability) {
            throw new ValidationException(
                    "Batas maksimum probabilitas tidak boleh lebih kecil dari batas minimum.");
        }
        this.maxProbability = maxProbability;
    }

    public final void setProbabilityRange(double minProbability, double maxProbability)
            throws ValidationException {
        validateProbabilityValue(minProbability, "minProbability");
        validateProbabilityValue(maxProbability, "maxProbability");
        if (minProbability > maxProbability) {
            throw new ValidationException(
                    "Rentang probabilitas segmen tidak valid: minProbability ("
                    + minProbability + ") > maxProbability (" + maxProbability + ").");
        }
        this.minProbability = minProbability;
        this.maxProbability = maxProbability;
    }

    public List<Customer> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public void setMembers(List<Customer> members) throws ValidationException {
        if (members == null) {
            throw new ValidationException("Daftar anggota segmen tidak boleh null.");
        }
        this.members.clear();
        for (Customer customer : members) {
            addMember(customer);
        }
    }

    private void validateProbabilityValue(double value, String fieldName)
            throws ValidationException {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0 || value > 1.0) {
            throw new ValidationException(
                    "Nilai " + fieldName + " harus berada pada rentang 0.0 hingga 1.0.");
        }
    }
}
