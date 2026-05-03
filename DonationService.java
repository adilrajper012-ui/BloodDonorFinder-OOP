package blooddonor.service;

import blooddonor.db.DBConnection;
import blooddonor.exception.DatabaseException;
import blooddonor.model.DonationHistory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DonationService — Business logic + JDBC queries for donation records.
 *
 * SQL Concepts:
 *   - INSERT with auto-generated key
 *   - SELECT with JOIN (donors + donation_history)
 *   - Aggregate COUNT with MONTH/YEAR functions
 */
public class DonationService {

    private Connection conn() throws DatabaseException {
        return DBConnection.getInstance().getConnection();
    }

    // ── CREATE ────────────────────────────────────────────────────

    public int addDonation(DonationHistory dh) throws DatabaseException {
        String sql = "INSERT INTO donation_history " +
                     "(donor_id, donation_date, recipient_name, hospital_name, city, units_donated) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps =
                conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, dh.getDonorId());
            ps.setDate  (2, Date.valueOf(dh.getDonationDate()));
            ps.setString(3, dh.getRecipientName());
            ps.setString(4, dh.getHospitalName());
            ps.setString(5, dh.getCity());
            ps.setInt   (6, dh.getUnitsDonated());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
            return -1;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to add donation record: " + e.getMessage(), e);
        }
    }

    // ── READ ──────────────────────────────────────────────────────

    public List<DonationHistory> getByDonorId(int donorId) throws DatabaseException {
        List<DonationHistory> list = new ArrayList<>();
        String sql = "SELECT dh.*, d.full_name FROM donation_history dh " +
                     "JOIN donors d ON dh.donor_id = d.donor_id " +
                     "WHERE dh.donor_id = ? ORDER BY dh.donation_date DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, donorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch donation history", e);
        }
        return list;
    }

    public List<DonationHistory> getAllDonations() throws DatabaseException {
        List<DonationHistory> list = new ArrayList<>();
        String sql = "SELECT dh.*, d.full_name FROM donation_history dh " +
                     "JOIN donors d ON dh.donor_id = d.donor_id " +
                     "ORDER BY dh.donation_date DESC";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch all donations", e);
        }
        return list;
    }

    public int countThisMonth() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM donation_history " +
                     "WHERE MONTH(donation_date) = MONTH(CURDATE()) " +
                     "  AND YEAR(donation_date)  = YEAR(CURDATE())";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Count query failed", e);
        }
        return 0;
    }

    // ── HELPER ───────────────────────────────────────────────────

    private DonationHistory mapRow(ResultSet rs) throws SQLException {
        DonationHistory dh = new DonationHistory();
        dh.setDonationId   (rs.getInt   ("donation_id"));
        dh.setDonorId      (rs.getInt   ("donor_id"));
        dh.setDonorName    (rs.getString("full_name"));
        Date d = rs.getDate("donation_date");
        if (d != null) dh.setDonationDate(d.toLocalDate());
        dh.setRecipientName(rs.getString("recipient_name"));
        dh.setHospitalName (rs.getString("hospital_name"));
        dh.setCity         (rs.getString("city"));
        dh.setUnitsDonated (rs.getInt   ("units_donated"));
        return dh;
    }
}
