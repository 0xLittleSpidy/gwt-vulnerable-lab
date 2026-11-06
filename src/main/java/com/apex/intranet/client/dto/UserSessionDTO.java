package com.apex.intranet.client.dto;

import java.io.Serializable;

public class UserSessionDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String fullName;
    private String role;
    private String department;
    private long employeeId;
    private String sessionToken;
    private String xsrfToken;

    public UserSessionDTO() {
    }

    public UserSessionDTO(String username, String fullName, String role, String department, long employeeId, String sessionToken, String xsrfToken) {
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.department = department;
        this.employeeId = employeeId;
        this.sessionToken = sessionToken;
        this.xsrfToken = xsrfToken;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(long employeeId) {
        this.employeeId = employeeId;
    }

    public String getSessionToken() {
        return sessionToken;
    }

    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    public String getXsrfToken() {
        return xsrfToken;
    }

    public void setXsrfToken(String xsrfToken) {
        this.xsrfToken = xsrfToken;
    }
}
