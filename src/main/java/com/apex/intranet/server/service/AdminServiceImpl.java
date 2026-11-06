package com.apex.intranet.server.service;

import com.apex.intranet.client.dto.EmployeeDTO;
import com.apex.intranet.client.service.AdminService;
import com.apex.intranet.server.db.DatabaseManager;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminServiceImpl extends RemoteServiceServlet implements AdminService {
    private static final Logger LOGGER = Logger.getLogger(AdminServiceImpl.class.getName());

    @Override
    public List<EmployeeDTO> getAllUsersWithRoles() {
        // Missing Authorization check: Any caller knowing the GWT-RPC signature can dump all privileged user metadata
        List<EmployeeDTO> list = new ArrayList<>();
        String sql = "SELECT id, username, full_name, email, department, position, phone, emergency_contact, role, is_salary_auditor FROM employees ORDER BY id ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new EmployeeDTO(
                    rs.getLong("id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("department"),
                    rs.getString("position"),
                    rs.getString("phone"),
                    rs.getString("emergency_contact"),
                    rs.getString("role"),
                    rs.getBoolean("is_salary_auditor")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load admin user list", e);
        }
        return list;
    }

    @Override
    public boolean updateUserRole(long employeeId, String newRole) {
        // Missing Authorization: Allows unauthenticated or low-privileged callers to change user roles
        String sql = "UPDATE employees SET role = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newRole);
            stmt.setLong(2, employeeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update user role", e);
            return false;
        }
    }

    @Override
    public boolean executeSystemMaintenance(String command) {
        LOGGER.info("System maintenance command executed: " + command);
        if ("RESET_DATABASE".equalsIgnoreCase(command)) {
            DatabaseManager.initDatabase();
            return true;
        }
        return true;
    }

    @Override
    public String exportDatabaseDump() {
        // Sensitive administrative data leakage
        StringBuilder dump = new StringBuilder();
        dump.append("-- APEX CORPORATE INTRANET SYSTEM EXPORT --\n");
        String sql = "SELECT id, username, role, email FROM employees";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                dump.append(String.format("USER:%d|%s|%s|%s\n",
                    rs.getLong("id"),
                    rs.getString("username"),
                    rs.getString("role"),
                    rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database export error", e);
        }
        return dump.toString();
    }
}
