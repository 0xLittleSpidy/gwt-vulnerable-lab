package com.apex.intranet.server.service;

import com.apex.intranet.client.dto.AuditLogDTO;
import com.apex.intranet.client.service.IntranetServiceException;
import com.apex.intranet.client.service.SystemAuditService;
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

public class SystemAuditServiceImpl extends RemoteServiceServlet implements SystemAuditService {
    private static final Logger LOGGER = Logger.getLogger(SystemAuditServiceImpl.class.getName());

    @Override
    public List<AuditLogDTO> queryAuditLogs(String actorFilter, String actionFilter) throws IntranetServiceException {
        List<AuditLogDTO> list = new ArrayList<>();
        // Deliberate SQL injection via unescaped string concatenation
        StringBuilder sql = new StringBuilder("SELECT id, timestamp, actor, action, target_resource, details FROM audit_logs WHERE 1=1 ");

        if (actorFilter != null && !actorFilter.trim().isEmpty()) {
            sql.append("AND actor = '").append(actorFilter).append("' ");
        }

        if (actionFilter != null && !actionFilter.trim().isEmpty()) {
            sql.append("AND action = '").append(actionFilter).append("' ");
        }

        sql.append("ORDER BY id DESC");

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            while (rs.next()) {
                list.add(new AuditLogDTO(
                    rs.getLong("id"),
                    rs.getString("timestamp"),
                    rs.getString("actor"),
                    rs.getString("action"),
                    rs.getString("target_resource"),
                    rs.getString("details")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Audit log SQL execution failed: " + sql, e);
            // Returns serialized GWT exception //EX[...]
            throw new IntranetServiceException("Audit query error in SQL statement: " + e.getMessage());
        }

        return list;
    }

    @Override
    public boolean purgeAuditLogs(int olderThanDays) {
        String sql = "DELETE FROM audit_logs WHERE id > 0";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            return stmt.executeUpdate() >= 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to purge audit logs", e);
            return false;
        }
    }
}
