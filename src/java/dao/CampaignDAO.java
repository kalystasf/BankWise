package dao;

import exception.DatabaseException;
import exception.ValidationException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Campaign;
import model.Customer;
import model.CustomerSegment;
import model.MarketingStaff;
import model.PredictionRecord;
import util.DBConnection;

/**
 * DAO untuk mengelola kampanye pemasaran beserta target nasabah dan segmennya.
 */
public class CampaignDAO implements GenericDAO<Campaign> {

    private static final String SELECT_CAMPAIGN_SQL =
            "SELECT c.campaign_id, c.nama_campaign, c.tanggal_mulai, c.tanggal_selesai, "
            + "c.status, u.user_id, u.username, u.password, u.nama_lengkap, u.divisi "
            + "FROM campaigns c "
            + "INNER JOIN users u ON c.created_by = u.user_id ";

    private final PredictionRecordDAO predictionRecordDAO;

    public CampaignDAO() {
        this.predictionRecordDAO = new PredictionRecordDAO();
    }

    @Override
    public void insert(Campaign campaign) throws DatabaseException {
        if (campaign == null || campaign.getCreatedBy() == null) {
            throw new DatabaseException("Data kampanye dan pembuat kampanye tidak boleh null.");
        }
        String sql = "INSERT INTO campaigns "
                + "(campaign_id, nama_campaign, tanggal_mulai, tanggal_selesai, status, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campaign.getCampaignId());
            ps.setString(2, campaign.getNamaCampaign());
            ps.setDate(3, Date.valueOf(campaign.getTanggalMulai()));
            ps.setDate(4, Date.valueOf(campaign.getTanggalSelesai()));
            ps.setString(5, campaign.getStatus());
            ps.setString(6, campaign.getCreatedBy().getUserId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan kampanye '"
                    + campaign.getNamaCampaign() + "': " + e.getMessage(), e);
        }

        if (!campaign.getTargetCustomers().isEmpty()) {
            saveTargets(campaign.getCampaignId(), campaign.getTargetCustomers());
        }
        if (!campaign.getSegments().isEmpty()) {
            saveSegments(campaign.getCampaignId(), campaign.getSegments());
        }
    }

    @Override
    public void update(Campaign campaign) throws DatabaseException {
        if (campaign == null || campaign.getCreatedBy() == null) {
            throw new DatabaseException("Data kampanye yang diperbarui tidak boleh null.");
        }
        String sql = "UPDATE campaigns SET nama_campaign = ?, tanggal_mulai = ?, "
                + "tanggal_selesai = ?, status = ?, created_by = ? WHERE campaign_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campaign.getNamaCampaign());
            ps.setDate(2, Date.valueOf(campaign.getTanggalMulai()));
            ps.setDate(3, Date.valueOf(campaign.getTanggalSelesai()));
            ps.setString(4, campaign.getStatus());
            ps.setString(5, campaign.getCreatedBy().getUserId());
            ps.setString(6, campaign.getCampaignId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui kampanye '"
                    + campaign.getCampaignId() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String campaignId) throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            throw new DatabaseException("Campaign ID yang dihapus tidak boleh kosong.");
        }
        String sql = "DELETE FROM campaigns WHERE campaign_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campaignId.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        }
    }

    @Override
    public Campaign findById(String campaignId) throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_CAMPAIGN_SQL + "WHERE c.campaign_id = ?";
        Campaign campaign = null;
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campaignId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    campaign = mapRowToCampaign(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari kampanye dengan ID '"
                    + campaignId + "': " + e.getMessage(), e);
        }

        if (campaign != null) {
            hydrateCampaignDetails(campaign);
        }
        return campaign;
    }

    @Override
    public List<Campaign> findAll() throws DatabaseException {
        String sql = SELECT_CAMPAIGN_SQL + "ORDER BY c.tanggal_mulai DESC, c.campaign_id DESC";
        List<Campaign> campaigns = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                campaigns.add(mapRowToCampaign(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil daftar seluruh kampanye: "
                    + e.getMessage(), e);
        }

        for (Campaign campaign : campaigns) {
            hydrateCampaignDetails(campaign);
        }
        return campaigns;
    }

    public void saveTargets(String campaignId, List<Customer> customers) throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            throw new DatabaseException("Campaign ID tidak boleh kosong saat menyimpan target.");
        }
        String deleteSql = "DELETE FROM campaign_targets WHERE campaign_id = ?";
        String insertSql = "INSERT INTO campaign_targets (campaign_id, customer_id) VALUES (?, ?)";

        Connection conn = DBConnection.getConnection();
        boolean prevAutoCommit = true;
        try {
            prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
                deletePs.setString(1, campaignId.trim());
                deletePs.executeUpdate();
            }

            if (customers != null && !customers.isEmpty()) {
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    for (Customer customer : customers) {
                        if (customer == null) {
                            continue;
                        }
                        insertPs.setString(1, campaignId.trim());
                        insertPs.setString(2, customer.getCustomerId());
                        insertPs.addBatch();
                    }
                    insertPs.executeBatch();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Diabaikan jika rollback gagal
            }
            throw new DatabaseException("Gagal menyimpan target nasabah untuk kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(prevAutoCommit);
            } catch (SQLException ignored) {
                // Diabaikan saat pemulihan autoCommit
            }
        }
    }

    public List<Campaign> findByStaff(String staffUserId) throws DatabaseException {
        if (staffUserId == null || staffUserId.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String sql = SELECT_CAMPAIGN_SQL
                + "WHERE c.created_by = ? ORDER BY c.tanggal_mulai DESC, c.campaign_id DESC";
        List<Campaign> campaigns = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffUserId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    campaigns.add(mapRowToCampaign(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil daftar kampanye milik staf '"
                    + staffUserId + "': " + e.getMessage(), e);
        }

        for (Campaign campaign : campaigns) {
            hydrateCampaignDetails(campaign);
        }
        return campaigns;
    }

    public void saveSegments(String campaignId, List<CustomerSegment> segments)
            throws DatabaseException {
        if (campaignId == null || campaignId.trim().isEmpty()) {
            throw new DatabaseException("Campaign ID tidak boleh kosong saat menyimpan segmen.");
        }
        String deleteSql = "DELETE FROM customer_segments WHERE campaign_id = ?";
        String insertSegmentSql = "INSERT INTO customer_segments "
                + "(campaign_id, segment_name, min_probability, max_probability) "
                + "VALUES (?, ?, ?, ?)";
        String insertMemberSql = "INSERT INTO segment_members (segment_id, customer_id) "
                + "VALUES (?, ?)";

        Connection conn = DBConnection.getConnection();
        boolean prevAutoCommit = true;
        try {
            prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {
                deletePs.setString(1, campaignId.trim());
                deletePs.executeUpdate();
            }

            if (segments != null && !segments.isEmpty()) {
                try (PreparedStatement segPs = conn.prepareStatement(
                        insertSegmentSql, Statement.RETURN_GENERATED_KEYS);
                        PreparedStatement memPs = conn.prepareStatement(insertMemberSql)) {
                    for (CustomerSegment segment : segments) {
                        if (segment == null) {
                            continue;
                        }
                        segPs.setString(1, campaignId.trim());
                        segPs.setString(2, segment.getSegmentName());
                        segPs.setDouble(3, segment.getMinProbability());
                        segPs.setDouble(4, segment.getMaxProbability());
                        segPs.executeUpdate();

                        int segmentId;
                        try (ResultSet keys = segPs.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException("Gagal memperoleh segment_id.");
                            }
                            segmentId = keys.getInt(1);
                        }

                        for (Customer member : segment.getMembers()) {
                            memPs.setInt(1, segmentId);
                            memPs.setString(2, member.getCustomerId());
                            memPs.addBatch();
                        }
                        memPs.executeBatch();
                    }
                }
            }
            conn.commit();
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // Diabaikan jika rollback gagal
            }
            throw new DatabaseException("Gagal menyimpan segmentasi nasabah untuk kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        } finally {
            try {
                conn.setAutoCommit(prevAutoCommit);
            } catch (SQLException ignored) {
                // Diabaikan saat pemulihan autoCommit
            }
        }
    }

    public List<Customer> findTargetsByCampaign(String campaignId) throws DatabaseException {
        String sql = "SELECT c.customer_id, c.age, c.job, c.marital, c.education, "
                + "c.has_credit_default, c.balance, c.has_housing_loan, c.has_personal_loan, "
                + "c.contact_type, c.campaign_contacts, c.pdays, c.previous_contacts, "
                + "c.previous_outcome, c.subscribed "
                + "FROM campaign_targets ct "
                + "INNER JOIN customers c ON ct.customer_id = c.customer_id "
                + "WHERE ct.campaign_id = ? ORDER BY c.customer_id ASC";
        List<Customer> targets = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, campaignId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    targets.add(CustomerDAO.mapRowToCustomer(rs));
                }
            }
            return targets;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat target nasabah kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        }
    }

    private List<CustomerSegment> findSegmentsByCampaign(String campaignId)
            throws DatabaseException {
        String segSql = "SELECT segment_id, segment_name, min_probability, max_probability "
                + "FROM customer_segments WHERE campaign_id = ? ORDER BY max_probability DESC";
        String memSql = "SELECT c.customer_id, c.age, c.job, c.marital, c.education, "
                + "c.has_credit_default, c.balance, c.has_housing_loan, c.has_personal_loan, "
                + "c.contact_type, c.campaign_contacts, c.pdays, c.previous_contacts, "
                + "c.previous_outcome, c.subscribed "
                + "FROM segment_members sm "
                + "INNER JOIN customers c ON sm.customer_id = c.customer_id "
                + "WHERE sm.segment_id = ? ORDER BY c.customer_id ASC";

        List<Integer> segmentIds = new ArrayList<>();
        List<CustomerSegment> segments = new ArrayList<>();
        Connection conn = DBConnection.getConnection();

        try (PreparedStatement ps = conn.prepareStatement(segSql)) {
            ps.setString(1, campaignId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    segmentIds.add(rs.getInt("segment_id"));
                    segments.add(new CustomerSegment(
                            rs.getString("segment_name"),
                            rs.getDouble("min_probability"),
                            rs.getDouble("max_probability")
                    ));
                }
            }
        } catch (SQLException | ValidationException e) {
            throw new DatabaseException("Gagal memuat segmen kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        }

        try (PreparedStatement memPs = conn.prepareStatement(memSql)) {
            for (int i = 0; i < segments.size(); i++) {
                memPs.setInt(1, segmentIds.get(i));
                try (ResultSet memRs = memPs.executeQuery()) {
                    while (memRs.next()) {
                        segments.get(i).addMember(CustomerDAO.mapRowToCustomer(memRs));
                    }
                }
            }
        } catch (SQLException | ValidationException e) {
            throw new DatabaseException("Gagal memuat anggota segmen kampanye '"
                    + campaignId + "': " + e.getMessage(), e);
        }

        return segments;
    }

    private void hydrateCampaignDetails(Campaign campaign) throws DatabaseException {
        try {
            List<Customer> targets = findTargetsByCampaign(campaign.getCampaignId());
            campaign.setTargetCustomers(targets);

            List<PredictionRecord> predictions =
                    predictionRecordDAO.findByCampaign(campaign.getCampaignId());
            campaign.setPredictions(predictions);

            List<CustomerSegment> segments = findSegmentsByCampaign(campaign.getCampaignId());
            campaign.setSegments(segments);
        } catch (ValidationException e) {
            throw new DatabaseException("Gagal merangkai relasi kampanye '"
                    + campaign.getCampaignId() + "': " + e.getMessage(), e);
        }
    }

    private Campaign mapRowToCampaign(ResultSet rs) throws SQLException, DatabaseException {
        String divisi = rs.getString("divisi");
        String safeDivisi = (divisi == null || divisi.trim().isEmpty())
                ? "General Marketing"
                : divisi;
        try {
            MarketingStaff staff = new MarketingStaff(
                    rs.getString("user_id"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getString("nama_lengkap"),
                    safeDivisi
            );
            return new Campaign(
                    rs.getString("campaign_id"),
                    rs.getString("nama_campaign"),
                    rs.getDate("tanggal_mulai").toLocalDate(),
                    rs.getDate("tanggal_selesai").toLocalDate(),
                    rs.getString("status"),
                    staff
            );
        } catch (ValidationException e) {
            throw new DatabaseException("Data kampanye pada database tidak valid: "
                    + e.getMessage(), e);
        }
    }
}
