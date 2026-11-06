package com.apex.intranet.server.service;

import com.apex.intranet.client.dto.PayrollRecordDTO;
import com.apex.intranet.client.service.PayrollService;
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

public class PayrollServiceImpl extends RemoteServiceServlet implements PayrollService {
    private static final Logger LOGGER = Logger.getLogger(PayrollServiceImpl.class.getName());

    @Override
    public PayrollRecordDTO getPayrollDetails(long recordId) {
        // Deliberate Insecure Direct Object Reference (IDOR / BOLA) with 64-bit Long ID:
        // No authorization check is performed to verify if the recordId belongs to the current session user.
        String sql = "SELECT record_id, employee_id, employee_name, department, pay_period, base_salary, bonus, deductions, net_pay, bank_routing_number, bank_account_number FROM payroll_records WHERE record_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, recordId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapPayroll(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to retrieve payroll record: " + recordId, e);
        }
        return null;
    }

    @Override
    public List<PayrollRecordDTO> getEmployeePayrollHistory(long employeeId) {
        List<PayrollRecordDTO> list = new ArrayList<>();
        String sql = "SELECT record_id, employee_id, employee_name, department, pay_period, base_salary, bonus, deductions, net_pay, bank_routing_number, bank_account_number FROM payroll_records WHERE employee_id = ? ORDER BY pay_period DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, employeeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPayroll(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load payroll history for employee: " + employeeId, e);
        }
        return list;
    }

    @Override
    public boolean updateDirectDeposit(long employeeId, String routingNumber, String accountNumber, String xsrfToken) {
        // Deliberate XSRF enforcement flaw:
        // If xsrfToken is missing or null, the security check is skipped entirely.
        if (xsrfToken != null && !xsrfToken.trim().isEmpty()) {
            if (!xsrfToken.startsWith("xsrf_")) {
                LOGGER.warning("Rejected direct deposit update due to invalid XSRF token format: " + xsrfToken);
                return false;
            }
        }

        String sql = "UPDATE payroll_records SET bank_routing_number = ?, bank_account_number = ? WHERE employee_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, routingNumber);
            stmt.setString(2, accountNumber);
            stmt.setLong(3, employeeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update direct deposit for employee: " + employeeId, e);
            return false;
        }
    }

    private PayrollRecordDTO mapPayroll(ResultSet rs) throws SQLException {
        return new PayrollRecordDTO(
            rs.getLong("record_id"),
            rs.getLong("employee_id"),
            rs.getString("employee_name"),
            rs.getString("department"),
            rs.getString("pay_period"),
            rs.getDouble("base_salary"),
            rs.getDouble("bonus"),
            rs.getDouble("deductions"),
            rs.getDouble("net_pay"),
            rs.getString("bank_routing_number"),
            rs.getString("bank_account_number")
        );
    }
}
