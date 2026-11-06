package com.apex.intranet.client.dto;

import java.io.Serializable;

public class EmployeeDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;
    private String username;
    private String fullName;
    private String email;
    private String department;
    private String position;
    private String phone;
    private String emergencyContact;
    private String role;
    private boolean salaryAuditor;

    public EmployeeDTO() {
    }

    public EmployeeDTO(long id, String username, String fullName, String email, String department, String position, String phone, String emergencyContact, String role, boolean salaryAuditor) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.position = position;
        this.phone = phone;
        this.emergencyContact = emergencyContact;
        this.role = role;
        this.salaryAuditor = salaryAuditor;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isSalaryAuditor() {
        return salaryAuditor;
    }

    public void setSalaryAuditor(boolean salaryAuditor) {
        this.salaryAuditor = salaryAuditor;
    }
}
