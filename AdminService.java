package blooddonor.service;

import blooddonor.db.DBConnection;
import blooddonor.exception.AuthenticationException;
import blooddonor.exception.DatabaseException;
import blooddonor.model.Admin;
import blooddonor.util.PasswordUtil;

import java.sql.*;

/**
 * AdminService — Handles admin authentication and admin-level operations.
 *
 * OOP Concepts:
 *   - Encapsulation: password hash never exposed
 *   - Custom exceptions: AuthenticationException, DatabaseException
 */
public class AdminService {

    private Connection conn() throws DatabaseException {
        return DBConnection.getInstance().getConnection();
    }

    /**
     * Authenticates an admin by username + plain-text password.
     * Hashes the password and compares with the stored SHA-256 hash.
     *
     * @throws AuthenticationException if credentials are wrong
     * @throws DatabaseException if DB query fails
     */
    public Admin login(String username, String plainPassword)
            throws AuthenticationException, DatabaseException {

        String sql = "SELECT * FROM admin WHERE username = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (!rs.next())
                throw new AuthenticationException("Admin username not found: " + username);

            String storedHash = rs.getString("password_hash");
            if (!PasswordUtil.verify(plainPassword, storedHash))
                throw new AuthenticationException("Incorrect password.");

            return mapRow(rs);

        } catch (SQLException e) {
            throw new DatabaseException("Login query failed", e);
        }
    }

    public boolean changePassword(int adminId, String newPlain) throws DatabaseException {
        String sql = "UPDATE admin SET password_hash = ? WHERE admin_id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(newPlain));
            ps.setInt   (2, adminId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to change password", e);
        }
    }

    private Admin mapRow(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setId          (rs.getInt   ("admin_id"));
        a.setUsername    (rs.getString("username"));
        a.setPasswordHash(rs.getString("password_hash"));
        a.setFullName    (rs.getString("full_name"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) a.setCreatedAt(ts.toLocalDateTime());
        return a;
    }
}
