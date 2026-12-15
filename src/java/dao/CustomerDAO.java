package dao;

import exception.DatabaseException;
import exception.ValidationException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import util.DBConnection;

/**
 * DAO untuk mengelola persistensi data nasabah pada tabel customers.
 */
public class CustomerDAO implements GenericDAO<Customer> {

    private static final int BATCH_SIZE = 500;

    private static final String SELECT_COLUMNS = "customer_id, age, job, marital, education, "
            + "has_credit_default, balance, has_housing_loan, has_personal_loan, "
            + "contact_type, campaign_contacts, pdays, previous_contacts, "
            + "previous_outcome, subscribed";

    @Override
    public void insert(Customer customer) throws DatabaseException {
        if (customer == null) {
            throw new DatabaseException("Data nasabah yang disimpan tidak boleh null.");
        }
        String sql = "INSERT INTO customers (" + SELECT_COLUMNS + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bindCustomerParameters(ps, customer);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan data nasabah '"
                    + customer.getCustomerId() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Customer customer) throws DatabaseException {
        if (customer == null) {
            throw new DatabaseException("Data nasabah yang diperbarui tidak boleh null.");
        }
        String sql = "UPDATE customers SET age = ?, job = ?, marital = ?, education = ?, "
                + "has_credit_default = ?, balance = ?, has_housing_loan = ?, "
                + "has_personal_loan = ?, contact_type = ?, campaign_contacts = ?, "
                + "pdays = ?, previous_contacts = ?, previous_outcome = ?, subscribed = ? "
                + "WHERE customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customer.getAge());
            ps.setString(2, customer.getJob());
            ps.setString(3, customer.getMarital());
            ps.setString(4, customer.getEducation());
            ps.setBoolean(5, customer.isHasCreditDefault());
            ps.setDouble(6, customer.getBalance());
            ps.setBoolean(7, customer.isHasHousingLoan());
            ps.setBoolean(8, customer.isHasPersonalLoan());
            ps.setString(9, customer.getContactType());
            ps.setInt(10, customer.getCampaignContacts());
            ps.setInt(11, customer.getPdays());
            ps.setInt(12, customer.getPreviousContacts());
            ps.setString(13, customer.getPreviousOutcome());
            ps.setBoolean(14, customer.isSubscribed());
            ps.setString(15, customer.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data nasabah '"
                    + customer.getCustomerId() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String customerId) throws DatabaseException {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new DatabaseException("Customer ID yang dihapus tidak boleh kosong.");
        }
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus data nasabah '"
                    + customerId + "': " + e.getMessage(), e);
        }
    }

    @Override
    public Customer findById(String customerId) throws DatabaseException {
        if (customerId == null || customerId.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT " + SELECT_COLUMNS + " FROM customers WHERE customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari nasabah dengan ID '"
                    + customerId + "': " + e.getMessage(), e);
        }
    }

    @Override
    public List<Customer> findAll() throws DatabaseException {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM customers ORDER BY customer_id ASC";
        List<Customer> customers = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(mapRowToCustomer(rs));
            }
            return customers;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil daftar seluruh nasabah: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Menyimpan banyak data nasabah sekaligus (batch import dari CSV) dalam satu transaksi.
     */
    public void insertBatch(List<Customer> customers) throws DatabaseException {
        if (customers == null || customers.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO customers (" + SELECT_COLUMNS + ") "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "age = VALUES(age), job = VALUES(job), marital = VALUES(marital), "
                + "education = VALUES(education), has_credit_default = VALUES(has_credit_default), "
                + "balance = VALUES(balance), has_housing_loan = VALUES(has_housing_loan), "
                + "has_personal_loan = VALUES(has_personal_loan), contact_type = VALUES(contact_type), "
                + "campaign_contacts = VALUES(campaign_contacts), pdays = VALUES(pdays), "
                + "previous_contacts = VALUES(previous_contacts), "
                + "previous_outcome = VALUES(previous_outcome), subscribed = VALUES(subscribed)";

        Connection conn = DBConnection.getConnection();
        boolean previousAutoCommit = true;
        try {
            previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int count = 0;
                for (Customer customer : customers) {
                    if (customer == null) {
                        continue;
                    }
                    bindCustomerParameters(ps, customer);
                    ps.addBatch();
                    count++;
                    if (count % BATCH_SIZE == 0) {
                        ps.executeBatch();
                    }
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Diabaikan jika rollback gagal
            }
            throw new DatabaseException("Gagal menyimpan batch dataset nasabah: "
                    + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(previousAutoCommit);
            } catch (SQLException ignored) {
                // Diabaikan saat pengembalian mode autoCommit
            }
        }
    }

    public List<Customer> findByJob(String job) throws DatabaseException {
        if (job == null || job.trim().isEmpty()) {
            return findAll();
        }
        String sql = "SELECT " + SELECT_COLUMNS
                + " FROM customers WHERE LOWER(job) = LOWER(?) ORDER BY customer_id ASC";
        List<Customer> customers = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, job.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRowToCustomer(rs));
                }
            }
            return customers;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memfilter nasabah berdasarkan pekerjaan '"
                    + job + "': " + e.getMessage(), e);
        }
    }

    public List<Customer> findByAgeRange(int minAge, int maxAge) throws DatabaseException {
        String sql = "SELECT " + SELECT_COLUMNS
                + " FROM customers WHERE age BETWEEN ? AND ? ORDER BY age ASC, customer_id ASC";
        List<Customer> customers = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, minAge);
            ps.setInt(2, maxAge);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRowToCustomer(rs));
                }
            }
            return customers;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memfilter nasabah berdasarkan rentang usia ("
                    + minAge + " - " + maxAge + "): " + e.getMessage(), e);
        }
    }

    public List<String> findDistinctJobs() throws DatabaseException {
        String sql = "SELECT DISTINCT job FROM customers ORDER BY job ASC";
        List<String> jobs = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jobs.add(rs.getString("job"));
            }
            return jobs;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil daftar jenis pekerjaan nasabah: "
                    + e.getMessage(), e);
        }
    }

    static Customer mapRowToCustomer(ResultSet rs) throws SQLException, DatabaseException {
        try {
            return new Customer(
                    rs.getString("customer_id"),
                    rs.getInt("age"),
                    rs.getString("job"),
                    rs.getString("marital"),
                    rs.getString("education"),
                    rs.getBoolean("has_credit_default"),
                    rs.getDouble("balance"),
                    rs.getBoolean("has_housing_loan"),
                    rs.getBoolean("has_personal_loan"),
                    rs.getString("contact_type"),
                    rs.getInt("campaign_contacts"),
                    rs.getInt("pdays"),
                    rs.getInt("previous_contacts"),
                    rs.getString("previous_outcome"),
                    rs.getBoolean("subscribed")
            );
        } catch (ValidationException e) {
            throw new DatabaseException("Data nasabah pada database tidak valid: "
                    + e.getMessage(), e);
        }
    }

    private void bindCustomerParameters(PreparedStatement ps, Customer customer)
            throws SQLException {
        ps.setString(1, customer.getCustomerId());
        ps.setInt(2, customer.getAge());
        ps.setString(3, customer.getJob());
        ps.setString(4, customer.getMarital());
        ps.setString(5, customer.getEducation());
        ps.setBoolean(6, customer.isHasCreditDefault());
        ps.setDouble(7, customer.getBalance());
        ps.setBoolean(8, customer.isHasHousingLoan());
        ps.setBoolean(9, customer.isHasPersonalLoan());
        ps.setString(10, customer.getContactType());
        ps.setInt(11, customer.getCampaignContacts());
        ps.setInt(12, customer.getPdays());
        ps.setInt(13, customer.getPreviousContacts());
        ps.setString(14, customer.getPreviousOutcome());
        ps.setBoolean(15, customer.isSubscribed());
    }
}
