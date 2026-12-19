package service;

import dao.CustomerDAO;
import exception.AppException;
import exception.DatabaseException;
import exception.DatasetException;
import exception.ValidationException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import model.Customer;

/**
 * Layanan bisnis untuk memuat file CSV Bank Marketing Dataset, membersihkan data,
 * membagi data latih & uji secara deterministik, serta menyimpannya ke database.
 */
public class DatasetService {

    private static final long SPLIT_RANDOM_SEED = 42L;

    private String filePath;
    private List<Customer> data;
    private CustomerDAO customerDAO;
    private int skippedRowsCount;
    private int normalizedFieldsCount;

    public DatasetService() {
        this.filePath = "";
        this.data = new ArrayList<>();
        this.customerDAO = new CustomerDAO();
        this.skippedRowsCount = 0;
        this.normalizedFieldsCount = 0;
    }

    public DatasetService(CustomerDAO customerDAO) {
        this();
        if (customerDAO != null) {
            this.customerDAO = customerDAO;
        }
    }

    public List<Customer> loadCsv(String filePath) throws AppException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new DatasetException("Path file CSV tidak boleh kosong.");
        }
        File file = new File(filePath.trim());
        if (!file.exists() || !file.isFile()) {
            throw new DatasetException("File dataset CSV tidak ditemukan: " + filePath);
        }
        this.filePath = file.getAbsolutePath();
        try (InputStream in = new FileInputStream(file)) {
            return loadCsv(in, file.getName());
        } catch (IOException e) {
            throw new DatasetException("Gagal membaca file CSV: " + e.getMessage(), e);
        }
    }

    public List<Customer> loadCsv(InputStream inputStream, String sourceName)
            throws AppException {
        if (inputStream == null) {
            throw new DatasetException("Stream file CSV tidak boleh null.");
        }
        if (sourceName != null && !sourceName.trim().isEmpty() && this.filePath.isEmpty()) {
            this.filePath = sourceName.trim();
        }

        List<Customer> loaded = new ArrayList<>();
        int skipped = 0;
        this.normalizedFieldsCount = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.trim().isEmpty()) {
                throw new DatasetException("File CSV kosong atau tidak memiliki baris header.");
            }
            // Bersihkan UTF-8 BOM bila ada
            if (headerLine.startsWith("\uFEFF")) {
                headerLine = headerLine.substring(1);
            }

            char delimiter = detectDelimiter(headerLine);
            List<String> headers = parseCsvLine(headerLine, delimiter);
            Map<String, Integer> colMap = buildHeaderMap(headers);
            validateRequiredColumns(colMap);

            String line;
            int rowNumber = 0;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                rowNumber++;
                List<String> tokens = parseCsvLine(line, delimiter);
                try {
                    Customer customer = parseCustomerFromTokens(tokens, colMap, rowNumber);
                    loaded.add(customer);
                } catch (RuntimeException | ValidationException rowEx) {
                    skipped++;
                }
            }
        } catch (IOException e) {
            throw new DatasetException("Terjadi kesalahan I/O saat memproses CSV: "
                    + e.getMessage(), e);
        }

        if (loaded.isEmpty()) {
            throw new DatasetException(
                    "Tidak ada baris data nasabah yang valid pada file CSV.");
        }

        this.data = loaded;
        this.skippedRowsCount = skipped;
        return Collections.unmodifiableList(this.data);
    }

    /**
     * Membersihkan data nasabah dari duplikasi ID serta menormalisasi nilai kategorikal kosong.
     */
    public void cleanData() {
        if (this.data == null || this.data.isEmpty()) {
            return;
        }
        List<Customer> cleaned = new ArrayList<>(this.data.size());
        Set<String> seenIds = new LinkedHashSet<>();

        for (Customer c : this.data) {
            if (c == null || c.getCustomerId() == null || c.getCustomerId().trim().isEmpty()) {
                skippedRowsCount++;
                continue;
            }
            if (!seenIds.add(c.getCustomerId())) {
                skippedRowsCount++;
                continue;
            }
            try {
                c.setJob(normalizeCategory(c.getJob()));
                c.setMarital(normalizeCategory(c.getMarital()));
                c.setEducation(normalizeCategory(c.getEducation()));
                c.setContactType(normalizeCategory(c.getContactType()));
                c.setPreviousOutcome(normalizeCategory(c.getPreviousOutcome()));
                cleaned.add(c);
            } catch (ValidationException e) {
                skippedRowsCount++;
            }
        }
        this.data = cleaned;
    }

        public List<Customer> getTrainData(double trainRatio) throws AppException {
        double normalizedRatio = normalizeRatio(trainRatio, "trainRatio");
        ensureDataAvailable();
        return stratifiedSlice(normalizedRatio, true);
    }

    public List<Customer> getTestData(double testRatio) throws AppException {
        double normalizedRatio = normalizeRatio(testRatio, "testRatio");
        ensureDataAvailable();
        return stratifiedSlice(normalizedRatio, false);
    }

    /**
     * Stratified split: data dipisah per kelas (subscribed yes/no), lalu masing-masing
     * kelas dipotong dengan rasio yang sama. Dengan begitu proporsi kelas positif
     * (~11.5% pada dataset deposito) di data latih dan data uji tetap seimbang.
     * Data latih diambil dari awal urutan acak tiap kelas, data uji dari akhirnya,
     * sehingga keduanya tidak saling tumpang tindih selama trainRatio + testRatio <= 1.
     */
    private List<Customer> stratifiedSlice(double ratio, boolean fromStart) {
        List<Customer> positives = new ArrayList<>();
        List<Customer> negatives = new ArrayList<>();
        for (Customer c : getDeterministicallyShuffledData()) {
            if (c.isSubscribed()) {
                positives.add(c);
            } else {
                negatives.add(c);
            }
        }

        List<Customer> result = new ArrayList<>();
        result.addAll(sliceClass(positives, ratio, fromStart));
        result.addAll(sliceClass(negatives, ratio, fromStart));

        // Fallback: jika hasil kosong (dataset sangat kecil), ambil minimal satu data
        if (result.isEmpty()) {
            List<Customer> all = getDeterministicallyShuffledData();
            result.add(fromStart ? all.get(0) : all.get(all.size() - 1));
        }
        Collections.shuffle(result, new Random(SPLIT_RANDOM_SEED));
        return result;
    }

    private List<Customer> sliceClass(List<Customer> classData, double ratio, boolean fromStart) {
        int count = (int) Math.round(classData.size() * ratio);
        count = Math.max(0, Math.min(classData.size(), count));
        return fromStart
                ? classData.subList(0, count)
                : classData.subList(classData.size() - count, classData.size());
    }

    public void saveToDatabase() throws AppException {
        if (this.data == null || this.data.isEmpty()) {
            throw new DatasetException(
                    "Belum ada data nasabah yang dimuat untuk disimpan ke database.");
        }
        customerDAO.insertBatch(this.data);
    }

    public List<Customer> loadFromDatabase() throws DatabaseException {
        this.data = new ArrayList<>(customerDAO.findAll());
        return Collections.unmodifiableList(this.data);
    }

    public List<Customer> getData() {
        return Collections.unmodifiableList(this.data);
    }

    public String getFilePath() {
        return filePath;
    }

    public int getSkippedRowsCount() {
        return skippedRowsCount;
    }

    public int getNormalizedFieldsCount() {
        return normalizedFieldsCount;
    }

    private void ensureDataAvailable() throws AppException {
        if (this.data.isEmpty()) {
            this.data = new ArrayList<>(customerDAO.findAll());
        }
        if (this.data.size() < 2) {
            throw new DatasetException(
                    "Dataset nasabah kosong atau terlalu sedikit. Silakan import dataset terlebih dahulu.");
        }
    }

    private List<Customer> getDeterministicallyShuffledData() {
        List<Customer> copy = new ArrayList<>(this.data);
        Collections.shuffle(copy, new Random(SPLIT_RANDOM_SEED));
        return copy;
    }

    private double normalizeRatio(double ratio, String paramName) throws ValidationException {
        double r = ratio;
        if (r > 1.0 && r <= 100.0) {
            r = r / 100.0;
        }
        if (Double.isNaN(r) || r <= 0.0 || r >= 1.0) {
            throw new ValidationException("Nilai " + paramName
                    + " harus berada di antara 0.0 dan 1.0 (diterima: " + ratio + ").");
        }
        return r;
    }

    private char detectDelimiter(String headerLine) {
        int semicolons = 0;
        int commas = 0;
        for (int i = 0; i < headerLine.length(); i++) {
            char ch = headerLine.charAt(i);
            if (ch == ';') {
                semicolons++;
            } else if (ch == ',') {
                commas++;
            }
        }
        return (semicolons >= commas) ? ';' : ',';
    }

    private List<String> parseCsvLine(String line, char delimiter) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == delimiter && !inQuotes) {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }

    private Map<String, Integer> buildHeaderMap(List<String> headers) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < headers.size(); i++) {
            map.put(headers.get(i).trim().toLowerCase(), i);
        }
        return map;
    }

    private void validateRequiredColumns(Map<String, Integer> colMap) throws DatasetException {
        boolean hasAge = colMap.containsKey("age");
        boolean hasJob = colMap.containsKey("job");
        boolean hasBalance = colMap.containsKey("balance");
        boolean hasTarget = colMap.containsKey("y") || colMap.containsKey("subscribed");

        if (!hasAge || !hasJob || !hasBalance || !hasTarget) {
            throw new DatasetException(
                    "Format header CSV tidak sesuai. Kolom wajib: age, job, balance, dan y/subscribed.");
        }
    }

    private Customer parseCustomerFromTokens(List<String> tokens, Map<String, Integer> colMap,
            int rowNumber) throws ValidationException {
        String rawId = getToken(tokens, colMap, "customer_id", null);
        String customerId = (rawId == null || rawId.isEmpty())
                ? String.format("CUST-%05d", rowNumber)
                : rawId;

        int age = Integer.parseInt(getToken(tokens, colMap, "age", "0"));
        String job = normalizeCategory(getToken(tokens, colMap, "job", "unknown"));
        String marital = normalizeCategory(getToken(tokens, colMap, "marital", "unknown"));
        String education = normalizeCategory(getToken(tokens, colMap, "education", "unknown"));

        String creditDefaultStr = getTokenWithFallback(
                tokens, colMap, "default", "has_credit_default", "no");
        boolean hasCreditDefault = parseYesNoBoolean(creditDefaultStr);

        double balance = Double.parseDouble(getToken(tokens, colMap, "balance", "0"));

        String housingStr = getTokenWithFallback(
                tokens, colMap, "housing", "has_housing_loan", "no");
        boolean hasHousingLoan = parseYesNoBoolean(housingStr);

        String loanStr = getTokenWithFallback(
                tokens, colMap, "loan", "has_personal_loan", "no");
        boolean hasPersonalLoan = parseYesNoBoolean(loanStr);

        String contactType = normalizeCategory(getTokenWithFallback(
                tokens, colMap, "contact", "contact_type", "unknown"));

        int campaignContacts = Integer.parseInt(getTokenWithFallback(
                tokens, colMap, "campaign", "campaign_contacts", "0"));
        int pdays = Integer.parseInt(getToken(tokens, colMap, "pdays", "-1"));
        int previousContacts = Integer.parseInt(getTokenWithFallback(
                tokens, colMap, "previous", "previous_contacts", "0"));
        String previousOutcome = normalizeCategory(getTokenWithFallback(
                tokens, colMap, "poutcome", "previous_outcome", "unknown"));

        String subscribedStr = getTokenWithFallback(
                tokens, colMap, "y", "subscribed", "no");
        boolean subscribed = parseYesNoBoolean(subscribedStr);

        return new Customer(
                customerId,
                age,
                job,
                marital,
                education,
                hasCreditDefault,
                balance,
                hasHousingLoan,
                hasPersonalLoan,
                contactType,
                campaignContacts,
                pdays,
                previousContacts,
                previousOutcome,
                subscribed
        );
    }

    private String getToken(List<String> tokens, Map<String, Integer> colMap,
            String key, String defaultValue) {
        Integer idx = colMap.get(key);
        if (idx == null || idx < 0 || idx >= tokens.size()) {
            return defaultValue;
        }
        String val = tokens.get(idx);
        return (val == null || val.isEmpty()) ? defaultValue : val;
    }

    private String getTokenWithFallback(List<String> tokens, Map<String, Integer> colMap,
            String primaryKey, String fallbackKey, String defaultValue) {
        String val = getToken(tokens, colMap, primaryKey, null);
        if (val != null) {
            return val;
        }
        return getToken(tokens, colMap, fallbackKey, defaultValue);
    }

    private boolean parseYesNoBoolean(String raw) {
        if (raw == null) {
            return false;
        }
        String v = raw.trim().toLowerCase();
        return "yes".equals(v) || "true".equals(v) || "1".equals(v);
    }

    private String normalizeCategory(String raw) {
        if (raw == null) {
            normalizedFieldsCount++;
            return "unknown";
        }
        String cleaned = raw.trim().toLowerCase();
        if (cleaned.isEmpty() || "?".equals(cleaned)
                || "null".equals(cleaned) || "na".equals(cleaned) || "n/a".equals(cleaned)) {
            normalizedFieldsCount++;
            return "unknown";
        }
        if ("unknown".equals(cleaned) || !raw.equals(cleaned)) {
            normalizedFieldsCount++;
        }
        return cleaned;
    }
}
