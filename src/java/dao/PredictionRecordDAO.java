package dao;

import exception.DatabaseException;
import exception.ValidationException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Customer;
import model.PredictionRecord;
import util.DBConnection;

/**
 * DAO untuk mengelola hasil prediksi kampanye pada tabel prediction_records.
 */
public class PredictionRecordDAO implements GenericDAO<PredictionRecord> {

    private static final String SELECT_JOIN_SQL =
            "SELECT pr.record_id, pr.campaign_id, pr.probability, pr.predicted_subscribe, "
            + "pr.model_name, pr.predicted_at, pr.actual_outcome, "
            + "c.customer_id, c.age, c.job, c.marital, c.education, c.has_credit_default, "
            + "c.balance, c.has_housing_loan, c.has_personal_loan, c.contact_type, "
            + "c.campaign_contacts, c.pdays, c.previous_contacts, c.previous_outcome, c.subscribed "
            + "FROM prediction_records pr "
            + "INNER JOIN customers c ON pr.customer_id = c.customer_id ";

    @Override
    public void insert(PredictionRecord record) throws DatabaseException {
        if (record == null) {
            throw new DatabaseException("Data PredictionRecord tidak boleh null.");
        }
        if (record.getCampaignId() == null || record.getCampaignId().trim().isEmpty()) {
            throw new DatabaseException(
                    "Campaign ID wajib diset pada PredictionRecord sebelum disimpan.");
        }
        insertByCampaign(record.getCampaignId(), record);
    }

    public void insertByCampaign(String campaignId, PredictionRecord record)
            throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            throw new DatabaseException("Campaign ID tidak boleh kosong.");
        }
        if (record == null || record.getCustomer() == null) {
            throw new DatabaseException("PredictionRecord dan Customer tidak boleh null.");
        }
        record.setCampaignId(campaignId.trim());

        String deleteExistingSql = "DELETE FROM prediction_records "
                + "WHERE campaign_id = ? AND customer_id = ? AND record_id <> ?";
        String sql = "INSERT INTO prediction_records "
                + "(record_id, campaign_id, customer_id, probability, predicted_subscribe, "
                + "model_name, predicted_at, actual_outcome) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "probability = VALUES(probability), "
                + "predicted_subscribe = VALUES(predicted_subscribe), "
                + "model_name = VALUES(model_name), "
                + "predicted_at = VALUES(predicted_at), "
                + "actual_outcome = COALESCE(VALUES(actual_outcome), actual_outcome)";

        Connection conn = DBConnection.getConnection();
        try (PreparedStatement delPs = conn.prepareStatement(deleteExistingSql);
                PreparedStatement ps = conn.prepareStatement(sql)) {
            delPs.setString(1, campaignId.trim());
            delPs.setString(2, record.getCustomer().getCustomerId());
            delPs.setString(3, record.getRecordId());
            delPs.executeUpdate();

            bindPredictionParameters(ps, campaignId.trim(), record);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan hasil prediksi '"
                    + record.getRecordId() + "': " + e.getMessage(), e);
        }
    }

    public void saveBatchByCampaign(String campaignId, List<PredictionRecord> records)
            throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            throw new DatabaseException("Campaign ID tidak boleh kosong.");
        }
        String deleteSql = "DELETE FROM prediction_records WHERE campaign_id = ?";
        String insertSql = "INSERT INTO prediction_records "
                + "(record_id, campaign_id, customer_id, probability, predicted_subscribe, "
                + "model_name, predicted_at, actual_outcome) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        boolean prevAutoCommit = true;
        try {
            prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement delPs = conn.prepareStatement(deleteSql)) {
                delPs.setString(1, campaignId.trim());
                delPs.executeUpdate();
            }
            if (records != null && !records.isEmpty()) {
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    for (PredictionRecord record : records) {
                        if (record == null || record.getCustomer() == null) {
                            continue;
                        }
                        record.setCampaignId(campaignId.trim());
                        bindPredictionParameters(ps, campaignId.trim(), record);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Diabaikan jika rollback gagal
            }
            throw new DatabaseException("Gagal menyimpan batch hasil prediksi kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(prevAutoCommit);
            } catch (SQLException ignored) {
                // Diabaikan saat pemulihan autoCommit
            }
        }
    }

    @Override
    public void update(PredictionRecord record) throws DatabaseException {
        if (record == null) {
            throw new DatabaseException("Data PredictionRecord yang diperbarui tidak boleh null.");
        }
        String sql = "UPDATE prediction_records SET probability = ?, predicted_subscribe = ?, "
                + "model_name = ?, predicted_at = ?, actual_outcome = ? WHERE record_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, record.getProbability());
            ps.setBoolean(2, record.isPredictedSubscribe());
            ps.setString(3, record.getModelName());
            LocalDateTime predictedAt = record.getPredictedAt() != null
                    ? record.getPredictedAt()
                    : LocalDateTime.now();
            ps.setTimestamp(4, Timestamp.valueOf(predictedAt));
            if (record.getActualOutcome() == null) {
                ps.setNull(5, Types.TINYINT);
            } else {
                ps.setBoolean(5, record.getActualOutcome());
            }
            ps.setString(6, record.getRecordId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui PredictionRecord '"
                    + record.getRecordId() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String recordId) throws DatabaseException {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new DatabaseException("Record ID yang dihapus tidak boleh kosong.");
        }
        String sql = "DELETE FROM prediction_records WHERE record_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recordId.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus PredictionRecord '"
                    + recordId + "': " + e.getMessage(), e);
        }
    }

    @Override
    public PredictionRecord findById(String recordId) throws DatabaseException {
        if (recordId == null || recordId.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_JOIN_SQL + "WHERE pr.record_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recordId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToPredictionRecord(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari PredictionRecord dengan ID '"
                    + recordId + "': " + e.getMessage(), e);
        }
    }

    @Override
    public List<PredictionRecord> findAll() throws DatabaseException {
        String sql = SELECT_JOIN_SQL + "ORDER BY pr.predicted_at DESC, pr.record_id ASC";
        List<PredictionRecord> records = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                records.add(mapRowToPredictionRecord(rs));
            }
            return records;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil seluruh PredictionRecord: "
                    + e.getMessage(), e);
        }
    }

    public List<PredictionRecord> findByCampaign(String campaignId) throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String sql = SELECT_JOIN_SQL
                + "WHERE pr.campaign_id = ? ORDER BY pr.probability DESC, c.customer_id ASC";
        List<PredictionRecord> records = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campaignId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRowToPredictionRecord(rs));
                }
            }
            return records;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil hasil prediksi untuk kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        }
    }

    public void updateActualOutcome(String recordId, boolean actualOutcome)
            throws DatabaseException {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new DatabaseException("Record ID tidak boleh kosong saat mencatat hasil aktual.");
        }
        String sql = "UPDATE prediction_records SET actual_outcome = ? WHERE record_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, actualOutcome);
            ps.setString(2, recordId.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui hasil aktual untuk record '"
                    + recordId + "': " + e.getMessage(), e);
        }
    }

    public void updateActualOutcomeByCustomer(String campaignId, String customerId,
            boolean actualOutcome) throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()
                || customerId == null || customerId.trim().isEmpty()) {
            throw new DatabaseException("Campaign ID dan Customer ID tidak boleh kosong.");
        }
        String sql = "UPDATE prediction_records SET actual_outcome = ? "
                + "WHERE campaign_id = ? AND customer_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, actualOutcome);
            ps.setString(2, campaignId.trim());
            ps.setString(3, customerId.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui hasil aktual nasabah '"
                    + customerId + "' pada kampanye '" + campaignId + "': " + e.getMessage(), e);
        }
    }

    private void bindPredictionParameters(PreparedStatement ps, String campaignId,
            PredictionRecord record) throws SQLException {
        ps.setString(1, record.getRecordId());
        ps.setString(2, campaignId);
        ps.setString(3, record.getCustomer().getCustomerId());
        ps.setDouble(4, record.getProbability());
        ps.setBoolean(5, record.isPredictedSubscribe());
        ps.setString(6, record.getModelName());
        LocalDateTime predictedAt = record.getPredictedAt() != null
                ? record.getPredictedAt()
                : LocalDateTime.now();
        ps.setTimestamp(7, Timestamp.valueOf(predictedAt));
        if (record.getActualOutcome() == null) {
            ps.setNull(8, Types.TINYINT);
        } else {
            ps.setBoolean(8, record.getActualOutcome());
        }
    }

    private PredictionRecord mapRowToPredictionRecord(ResultSet rs)
            throws SQLException, DatabaseException {
        Customer customer = CustomerDAO.mapRowToCustomer(rs);
        Timestamp ts = rs.getTimestamp("predicted_at");
        LocalDateTime predictedAt = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

        boolean rawActual = rs.getBoolean("actual_outcome");
        Boolean actualOutcome = rs.wasNull() ? null : Boolean.valueOf(rawActual);

        try {
            PredictionRecord record = new PredictionRecord(
                    rs.getString("record_id"),
                    customer,
                    rs.getDouble("probability"),
                    rs.getBoolean("predicted_subscribe"),
                    rs.getString("model_name"),
                    predictedAt,
                    actualOutcome
            );
            record.setCampaignId(rs.getString("campaign_id"));
            return record;
        } catch (ValidationException e) {
            throw new DatabaseException("Data PredictionRecord pada database tidak valid: "
                    + e.getMessage(), e);
        }
    }
}
