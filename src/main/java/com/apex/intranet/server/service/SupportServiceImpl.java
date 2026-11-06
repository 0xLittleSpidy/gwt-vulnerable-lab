package com.apex.intranet.server.service;

import com.apex.intranet.client.dto.SupportTicketDTO;
import com.apex.intranet.client.service.SupportService;
import com.apex.intranet.server.db.DatabaseManager;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SupportServiceImpl extends RemoteServiceServlet implements SupportService {
    private static final Logger LOGGER = Logger.getLogger(SupportServiceImpl.class.getName());

    @Override
    public List<SupportTicketDTO> getTickets() {
        List<SupportTicketDTO> list = new ArrayList<>();
        String sql = "SELECT id, author, title, content, category, status, created_at FROM support_tickets ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new SupportTicketDTO(
                    rs.getLong("id"),
                    rs.getString("author"),
                    rs.getString("title"),
                    rs.getString("content"),
                    rs.getString("category"),
                    rs.getString("status"),
                    rs.getString("created_at")
                ));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load support tickets", e);
        }
        return list;
    }

    @Override
    public boolean submitTicket(SupportTicketDTO ticket) {
        if (ticket == null || ticket.getTitle() == null) {
            return false;
        }

        // Stores raw unsanitized HTML/JS content
        String sql = "INSERT INTO support_tickets (author, title, content, category, status, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, ticket.getAuthor() != null ? ticket.getAuthor() : "Anonymous");
            stmt.setString(2, ticket.getTitle());
            stmt.setString(3, ticket.getContent());
            stmt.setString(4, ticket.getCategory() != null ? ticket.getCategory() : "General");
            stmt.setString(5, "OPEN");
            stmt.setString(6, now);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to submit ticket", e);
            return false;
        }
    }

    @Override
    public SupportTicketDTO getTicketById(long ticketId) {
        String sql = "SELECT id, author, title, content, category, status, created_at FROM support_tickets WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, ticketId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new SupportTicketDTO(
                        rs.getLong("id"),
                        rs.getString("author"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("category"),
                        rs.getString("status"),
                        rs.getString("created_at")
                    );
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load ticket: " + ticketId, e);
        }
        return null;
    }
}
