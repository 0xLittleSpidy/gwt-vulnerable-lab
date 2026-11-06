package com.apex.intranet.server.service;

import com.apex.intranet.client.dto.EmployeeDTO;
import com.apex.intranet.client.service.EmployeeService;
import com.apex.intranet.client.service.IntranetServiceException;
import com.apex.intranet.server.db.DatabaseManager;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmployeeServiceImpl extends RemoteServiceServlet implements EmployeeService {
    private static final Logger LOGGER = Logger.getLogger(EmployeeServiceImpl.class.getName());

    @Override
    public List<EmployeeDTO> getEmployees() {
        List<EmployeeDTO> list = new ArrayList<>();
        String sql = "SELECT id, username, full_name, email, department, position, phone, emergency_contact, role, is_salary_auditor FROM employees ORDER BY id ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapEmployee(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load employees", e);
        }
        return list;
    }

    @Override
    public List<EmployeeDTO> searchEmployees(String department, String query) throws IntranetServiceException {
        List<EmployeeDTO> list = new ArrayList<>();
        // Deliberate SQL Injection vulnerability: direct string concatenation
        StringBuilder sql = new StringBuilder("SELECT id, username, full_name, email, department, position, phone, emergency_contact, role, is_salary_auditor FROM employees WHERE ");
        
        if (department != null && !department.trim().isEmpty() && !"All".equalsIgnoreCase(department)) {
            sql.append("department = '").append(department).append("' AND ");
        }

        if (query != null && !query.trim().isEmpty()) {
            sql.append("(full_name LIKE '%").append(query).append("%' OR position LIKE '%").append(query).append("%' OR email LIKE '%").append(query).append("%')");
        } else {
            sql.append("1=1");
        }

        sql.append(" ORDER BY id ASC");

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            while (rs.next()) {
                list.add(mapEmployee(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "SQL execution failed: " + sql, e);
            // Returns serialized GWT exception //EX[...IntranetServiceException...] revealing SQL error message
            throw new IntranetServiceException("SQL query execution error: " + e.getMessage());
        }

        return list;
    }

    @Override
    public EmployeeDTO getEmployeeById(long id) {
        String sql = "SELECT id, username, full_name, email, department, position, phone, emergency_contact, role, is_salary_auditor FROM employees WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapEmployee(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to get employee by id: " + id, e);
        }
        return null;
    }

    @Override
    public boolean updateProfile(EmployeeDTO profile) {
        if (profile == null) {
            return false;
        }

        // Deliberate Mass Assignment / DTO Tampering vulnerability:
        // Updating privileged role and is_salary_auditor properties directly from client-supplied DTO
        String sql = "UPDATE employees SET phone = ?, emergency_contact = ?, role = ?, is_salary_auditor = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, profile.getPhone());
            stmt.setString(2, profile.getEmergencyContact());
            stmt.setString(3, profile.getRole() != null ? profile.getRole() : "ROLE_EMPLOYEE");
            stmt.setBoolean(4, profile.isSalaryAuditor());
            stmt.setLong(5, profile.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update employee profile: " + profile.getId(), e);
            return false;
        }
    }

    private EmployeeDTO mapEmployee(ResultSet rs) throws SQLException {
        return new EmployeeDTO(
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
        );
    }
}
