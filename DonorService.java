package blooddonor.service;

import blooddonor.db.DBConnection;
import blooddonor.exception.DatabaseException;
import blooddonor.exception.InvalidDonorException;
import blooddonor.model.Donor;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * DonorService — Business logic + JDBC queries for Donor operations.
 *
 * OOP Concepts:
 *   - Encapsulation: all DB logic hidden from UI layer
 *   - Abstraction: callers work with Donor objects, not SQL
 *   - Exception Handling: wraps SQLException in DatabaseException
 *   - Collections: returns List<Donor>
 *
 * JDBC Queries demonstrated:
 *   - INSERT with PreparedStatement + generated keys
 *   - SELECT with JOIN, GROUP BY, HAVING, DATE functions
 *   - UPDATE (availability, suspension)
 *   - DELETE with CASCADE
 *   - Aggregate: COUNT, GROUP BY
 */
public class DonorService {

    private Connection conn() throws DatabaseException {
        return DBConnection.getInstance().getConnection();
    }

    // ══════════════════════════════════════════════════════════════
    //  CREATE
    // ══════════════════════════════════════════════════════════════

    /**
     * Registers a new donor after validation.
     * @return the generated donor_id
     */
    public int registerDonor(Donor donor)
            throws InvalidDonorException, DatabaseException {
        donor.validate();   // throws InvalidDonorException if invalid

        String sql = "INSERT INTO donors " +
                     "(full_name, blood_group, city, phone, email, gender, date_of_birth, is_available) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps =
                conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString (1, donor.getFullName());
            ps.setString (2, donor.getBloodGroup());
            ps.setString (3, donor.getCity());
            ps.setString (4, donor.getPhone());
            ps.setString (5, donor.getEmail());
            ps.setString (6, donor.getGender());
            ps.setDate   (7, Date.valueOf(donor.getDateOfBirth()));
            ps.setBoolean(8, donor.isAvailable());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
            return -1;

        } catch (SQLException e) {
            throw new DatabaseException("Failed to register donor: " + e.getMessage(), e);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  READ
    // ══════════════════════════════════════════════════════════════

    public Donor getDonorById(int donorId) throws DatabaseException {
        String sql = "SELECT * FROM donors WHERE donor_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, donorId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch donor #" + donorId, e);
        }
    }

    public List<Donor> getAllDonors() throws DatabaseException {
        List<Donor> list = new ArrayList<>();
        String sql = "SELECT * FROM donors ORDER BY registered_date DESC";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch donor list", e);
        }
        return list;
    }

    /**
     * Search donors by blood group + city.
     * Excludes suspended donors and those who donated within 3 months.
     *
     * SQL Concepts Used:
     *   - JOIN (donors ⟵ donation_history)
     *   - GROUP BY + HAVING
     *   - DATE_SUB + INTERVAL 3 MONTH
     *   - PreparedStatement (prevents SQL injection)
     */
    public List<Donor> searchDonors(String bloodGroup, String city) throws DatabaseException {
        List<Donor> list = new ArrayList<>();
        String sql =
            "SELECT d.* FROM donors d " +
            "LEFT JOIN donation_history dh ON d.donor_id = dh.donor_id " +
            "WHERE d.blood_group = ? " +
            "  AND LOWER(d.city) = LOWER(?) " +
            "  AND d.is_available = TRUE " +
            "  AND d.is_suspended = FALSE " +
            "GROUP BY d.donor_id " +
            "HAVING MAX(dh.donation_date) IS NULL " +
            "    OR MAX(dh.donation_date) < DATE_SUB(CURDATE(), INTERVAL 3 MONTH) " +
            "ORDER BY d.full_name";

        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, bloodGroup);
            ps.setString(2, city);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Search failed", e);
        }
        return list;
    }

    /** Count donors per blood group — used for statistics. */
    public List<String[]> getBloodGroupStats() throws DatabaseException {
        List<String[]> result = new ArrayList<>();
        String sql = "SELECT blood_group, COUNT(*) AS cnt FROM donors " +
                     "WHERE is_suspended = FALSE GROUP BY blood_group ORDER BY blood_group";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                result.add(new String[]{ rs.getString("blood_group"), rs.getString("cnt") });
        } catch (SQLException e) {
            throw new DatabaseException("Stats query failed", e);
        }
        return result;
    }

    public int getTotalCount() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM donors WHERE is_suspended = FALSE";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Count query failed", e);
        }
        return 0;
    }

    // ══════════════════════════════════════════════════════════════
    //  UPDATE
    // ══════════════════════════════════════════════════════════════

    public boolean updateAvailability(int donorId, boolean available) throws DatabaseException {
        String sql = "UPDATE donors SET is_available = ? WHERE donor_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setBoolean(1, available);
            ps.setInt    (2, donorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update availability", e);
        }
    }

    public boolean updateSuspension(int donorId, boolean suspended) throws DatabaseException {
        String sql = "UPDATE donors SET is_suspended = ? WHERE donor_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setBoolean(1, suspended);
            ps.setInt    (2, donorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update suspension", e);
        }
    }

    public boolean updateDonor(Donor donor) throws DatabaseException, InvalidDonorException {
        donor.validate();
        String sql = "UPDATE donors SET full_name=?, blood_group=?, city=?, phone=?, " +
                     "email=?, gender=?, date_of_birth=?, is_available=? WHERE donor_id=?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString (1, donor.getFullName());
            ps.setString (2, donor.getBloodGroup());
            ps.setString (3, donor.getCity());
            ps.setString (4, donor.getPhone());
            ps.setString (5, donor.getEmail());
            ps.setString (6, donor.getGender());
            ps.setDate   (7, Date.valueOf(donor.getDateOfBirth()));
            ps.setBoolean(8, donor.isAvailable());
            ps.setInt    (9, donor.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update donor", e);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  DELETE
    // ══════════════════════════════════════════════════════════════

    public boolean deleteDonor(int donorId) throws DatabaseException {
        String sql = "DELETE FROM donors WHERE donor_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, donorId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete donor", e);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  HELPER — ResultSet → Donor (avoids code duplication)
    // ══════════════════════════════════════════════════════════════

    private Donor mapRow(ResultSet rs) throws SQLException {
        Donor d = new Donor();
        d.setId          (rs.getInt    ("donor_id"));
        d.setFullName    (rs.getString ("full_name"));
        d.setBloodGroup  (rs.getString ("blood_group"));
        d.setCity        (rs.getString ("city"));
        d.setPhone       (rs.getString ("phone"));
        d.setEmail       (rs.getString ("email"));
        d.setGender      (rs.getString ("gender"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) d.setDateOfBirth(dob.toLocalDate());
        d.setAvailable   (rs.getBoolean("is_available"));
        d.setSuspended   (rs.getBoolean("is_suspended"));
        Timestamp reg = rs.getTimestamp("registered_date");
        if (reg != null) d.setRegisteredDate(reg.toLocalDateTime());
        return d;
    }
}
