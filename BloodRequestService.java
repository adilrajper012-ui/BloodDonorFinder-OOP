package blooddonor.service;

import blooddonor.db.DBConnection;
import blooddonor.exception.DatabaseException;
import blooddonor.model.BloodRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BloodRequestService — Business logic + JDBC for blood requests.
 */
public class BloodRequestService {

    private Connection conn() throws DatabaseException {
        return DBConnection.getInstance().getConnection();
    }

    // ── CREATE ────────────────────────────────────────────────────

    public int submitRequest(BloodRequest req) throws DatabaseException {
        String sql = "INSERT INTO blood_requests " +
                     "(requester_name, blood_group_needed, city, contact_no, urgency_level) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps =
                conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, req.getRequesterName());
            ps.setString(2, req.getBloodGroupNeeded());
            ps.setString(3, req.getCity());
            ps.setString(4, req.getContactNo());
            ps.setString(5, req.getUrgencyLevel());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
            return -1;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to submit request: " + e.getMessage(), e);
        }
    }

    // ── READ ──────────────────────────────────────────────────────

    public List<BloodRequest> getAllRequests() throws DatabaseException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM blood_requests ORDER BY request_date DESC";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch requests", e);
        }
        return list;
    }

    public List<BloodRequest> getPendingRequests() throws DatabaseException {
        List<BloodRequest> list = new ArrayList<>();
        String sql = "SELECT * FROM blood_requests WHERE is_fulfilled = FALSE " +
                     "ORDER BY FIELD(urgency_level,'Critical','High','Medium','Low'), request_date";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch pending requests", e);
        }
        return list;
    }

    public int countPending() throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM blood_requests WHERE is_fulfilled = FALSE";
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Count query failed", e);
        }
        return 0;
    }

    // ── UPDATE ────────────────────────────────────────────────────

    public boolean markFulfilled(int requestId) throws DatabaseException {
        String sql = "UPDATE blood_requests SET is_fulfilled = TRUE WHERE request_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update request", e);
        }
    }

    // ── DELETE ────────────────────────────────────────────────────

    public boolean deleteRequest(int requestId) throws DatabaseException {
        String sql = "DELETE FROM blood_requests WHERE request_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete request", e);
        }
    }

    // ── HELPER ───────────────────────────────────────────────────

    private BloodRequest mapRow(ResultSet rs) throws SQLException {
        BloodRequest br = new BloodRequest();
        br.setRequestId       (rs.getInt    ("request_id"));
        br.setRequesterName   (rs.getString ("requester_name"));
        br.setBloodGroupNeeded(rs.getString ("blood_group_needed"));
        br.setCity            (rs.getString ("city"));
        br.setContactNo       (rs.getString ("contact_no"));
        br.setUrgencyLevel    (rs.getString ("urgency_level"));
        br.setFulfilled       (rs.getBoolean("is_fulfilled"));
        Timestamp ts = rs.getTimestamp("request_date");
        if (ts != null) br.setRequestDate(ts.toLocalDateTime());
        return br;
    }
}
