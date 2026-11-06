package com.apex.intranet.server.service;

import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.service.AuthService;
import com.apex.intranet.server.db.DatabaseManager;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

import javax.servlet.http.HttpSession;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AuthServiceImpl extends RemoteServiceServlet implements AuthService {
    private static final Logger LOGGER = Logger.getLogger(AuthServiceImpl.class.getName());

    @Override
    public UserSessionDTO login(String username, String password) throws IllegalArgumentException {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username and password must not be empty.");
        }

        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "SELECT id, username, full_name, department, role FROM employees WHERE username = ? AND password = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        long empId = rs.getLong("id");
                        String fullName = rs.getString("full_name");
                        String dept = rs.getString("department");
                        String role = rs.getString("role");
                        String sessionToken = UUID.randomUUID().toString();
                        String xsrfToken = "xsrf_" + username + "_" + System.currentTimeMillis();

                        UserSessionDTO sessionDTO = new UserSessionDTO(username, fullName, role, dept, empId, sessionToken, xsrfToken);
                        HttpSession session = getThreadLocalRequest().getSession(true);
                        session.setAttribute("CURRENT_USER", sessionDTO);
                        return sessionDTO;
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Login error", e);
            throw new IllegalArgumentException("Authentication service internal error.");
        }

        throw new IllegalArgumentException("Invalid credentials entered for user: " + username);
    }

    @Override
    public void logout() {
        HttpSession session = getThreadLocalRequest().getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @Override
    public UserSessionDTO checkSession() {
        HttpSession session = getThreadLocalRequest().getSession(false);
        if (session != null) {
            return (UserSessionDTO) session.getAttribute("CURRENT_USER");
        }
        return null;
    }
}
