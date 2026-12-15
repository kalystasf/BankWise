package model;

import exception.ValidationException;
import java.util.Objects;

/**
 * Representasi data nasabah bank berdasarkan atribut Bank Marketing Dataset.
 */
public class Customer {

    public static final int MIN_VALID_AGE = 17;
    public static final int MAX_VALID_AGE = 120;
    public static final double MIN_VALID_BALANCE = -1_000_000_000.0;
    public static final double MAX_VALID_BALANCE = 1_000_000_000.0;

    private String customerId;
    private int age;
    private String job;
    private String marital;
    private String education;
    private boolean hasCreditDefault;
    private double balance;
    private boolean hasHousingLoan;
    private boolean hasPersonalLoan;
    private String contactType;
    private int campaignContacts;
    private int pdays;
    private int previousContacts;
    private String previousOutcome;
    private boolean subscribed;

    public Customer() {
        this.customerId = "";
        this.age = 18;
        this.job = "unknown";
        this.marital = "unknown";
        this.education = "unknown";
        this.hasCreditDefault = false;
        this.balance = 0.0;
        this.hasHousingLoan = false;
        this.hasPersonalLoan = false;
        this.contactType = "unknown";
        this.campaignContacts = 0;
        this.pdays = -1;
        this.previousContacts = 0;
        this.previousOutcome = "unknown";
        this.subscribed = false;
    }

    public Customer(String customerId, int age, String job, double balance)
            throws ValidationException {
        this();
        setCustomerId(customerId);
        setAge(age);
        setJob(job);
        setBalance(balance);
    }

    public Customer(String customerId, int age, String job, String marital,
            String education, boolean hasCreditDefault, double balance,
            boolean hasHousingLoan, boolean hasPersonalLoan, String contactType,
            int campaignContacts, int pdays, int previousContacts,
            String previousOutcome, boolean subscribed) throws ValidationException {
        setCustomerId(customerId);
        setAge(age);
        setJob(job);
        setMarital(marital);
        setEducation(education);
        setHasCreditDefault(hasCreditDefault);
        setBalance(balance);
        setHasHousingLoan(hasHousingLoan);
        setHasPersonalLoan(hasPersonalLoan);
        setContactType(contactType);
        setCampaignContacts(campaignContacts);
        setPdays(pdays);
        setPreviousContacts(previousContacts);
        setPreviousOutcome(previousOutcome);
        setSubscribed(subscribed);
    }

    public final void setAge(int age) throws ValidationException {
        if (age < MIN_VALID_AGE || age > MAX_VALID_AGE) {
            throw new ValidationException(
                    "Usia nasabah tidak wajar (" + age + "). Usia harus berada pada rentang "
                    + MIN_VALID_AGE + " hingga " + MAX_VALID_AGE + " tahun.");
        }
        this.age = age;
    }

    public int getAge() {
        return age;
    }

    public final void setBalance(double balance) throws ValidationException {
        if (Double.isNaN(balance) || Double.isInfinite(balance)
                || balance < MIN_VALID_BALANCE || balance > MAX_VALID_BALANCE) {
            throw new ValidationException("Nilai saldo (balance) nasabah tidak valid: " + balance);
        }
        this.balance = balance;
    }

    public double getBalance() {
        return balance;
    }

    public String getAgeGroup() {
        if (age < 30) {
            return "Muda (< 30)";
        } else if (age <= 50) {
            return "Produktif (30-50)";
        } else {
            return "Senior (> 50)";
        }
    }

    public boolean isSubscribed() {
        return subscribed;
    }

    public final void setSubscribed(boolean subscribed) {
        this.subscribed = subscribed;
    }

    public String getCustomerId() {
        return customerId;
    }

    public final void setCustomerId(String customerId) throws ValidationException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new ValidationException("Customer ID tidak boleh kosong.");
        }
        this.customerId = customerId.trim();
    }

    public String getJob() {
        return job;
    }

    public final void setJob(String job) throws ValidationException {
        if (job == null || job.trim().isEmpty()) {
            throw new ValidationException("Pekerjaan (job) nasabah tidak boleh kosong.");
        }
        this.job = job.trim();
    }

    public String getMarital() {
        return marital;
    }

    public final void setMarital(String marital) throws ValidationException {
        if (marital == null || marital.trim().isEmpty()) {
            throw new ValidationException("Status pernikahan (marital) tidak boleh kosong.");
        }
        this.marital = marital.trim();
    }

    public String getEducation() {
        return education;
    }

    public final void setEducation(String education) throws ValidationException {
        if (education == null || education.trim().isEmpty()) {
            throw new ValidationException("Tingkat pendidikan (education) tidak boleh kosong.");
        }
        this.education = education.trim();
    }

    public boolean isHasCreditDefault() {
        return hasCreditDefault;
    }

    public final void setHasCreditDefault(boolean hasCreditDefault) {
        this.hasCreditDefault = hasCreditDefault;
    }

    public boolean isHasHousingLoan() {
        return hasHousingLoan;
    }

    public final void setHasHousingLoan(boolean hasHousingLoan) {
        this.hasHousingLoan = hasHousingLoan;
    }

    public boolean isHasPersonalLoan() {
        return hasPersonalLoan;
    }

    public final void setHasPersonalLoan(boolean hasPersonalLoan) {
        this.hasPersonalLoan = hasPersonalLoan;
    }

    public String getContactType() {
        return contactType;
    }

    public final void setContactType(String contactType) throws ValidationException {
        if (contactType == null || contactType.trim().isEmpty()) {
            throw new ValidationException("Jenis kontak (contactType) tidak boleh kosong.");
        }
        this.contactType = contactType.trim();
    }

    public int getCampaignContacts() {
        return campaignContacts;
    }

    public final void setCampaignContacts(int campaignContacts) throws ValidationException {
        if (campaignContacts < 0) {
            throw new ValidationException("Jumlah kontak kampanye tidak boleh bernilai negatif.");
        }
        this.campaignContacts = campaignContacts;
    }

    public int getPdays() {
        return pdays;
    }

    public final void setPdays(int pdays) throws ValidationException {
        // Pada Bank Marketing Dataset, nilai -1 menandakan nasabah belum pernah dihubungi sebelumnya
        if (pdays < -1) {
            throw new ValidationException("Nilai pdays tidak valid (minimal -1).");
        }
        this.pdays = pdays;
    }

    public int getPreviousContacts() {
        return previousContacts;
    }

    public final void setPreviousContacts(int previousContacts) throws ValidationException {
        if (previousContacts < 0) {
            throw new ValidationException("Jumlah kontak sebelumnya tidak boleh bernilai negatif.");
        }
        this.previousContacts = previousContacts;
    }

    public String getPreviousOutcome() {
        return previousOutcome;
    }

    public final void setPreviousOutcome(String previousOutcome) throws ValidationException {
        if (previousOutcome == null || previousOutcome.trim().isEmpty()) {
            throw new ValidationException("Hasil kampanye sebelumnya (previousOutcome) tidak boleh kosong.");
        }
        this.previousOutcome = previousOutcome.trim();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Customer)) {
            return false;
        }
        Customer other = (Customer) obj;
        return Objects.equals(this.customerId, other.customerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }
}
