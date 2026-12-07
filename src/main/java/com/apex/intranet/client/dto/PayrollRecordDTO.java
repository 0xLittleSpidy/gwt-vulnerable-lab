package com.apex.intranet.client.dto;

import java.io.Serializable;

public class PayrollRecordDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private long recordId;
    private long employeeId;
    private String employeeName;
    private String department;
    private String payPeriod;
    private double baseSalary;
    private double bonus;
    private double netPay;
    private String bankAccountNumber;

    public PayrollRecordDTO() {
    }

    public PayrollRecordDTO(long recordId, long employeeId, String employeeName, String department, String payPeriod, double baseSalary, double bonus, double netPay, String bankAccountNumber) {
        this.recordId = recordId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.department = department;
        this.payPeriod = payPeriod;
        this.baseSalary = baseSalary;
        this.bonus = bonus;
        this.netPay = netPay;
        this.bankAccountNumber = bankAccountNumber;
    }

    public long getRecordId() {
        return recordId;
    }

    public void setRecordId(long recordId) {
        this.recordId = recordId;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPayPeriod() {
        return payPeriod;
    }

    public void setPayPeriod(String payPeriod) {
        this.payPeriod = payPeriod;
    }

    public double getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }

    public double getNetPay() {
        return netPay;
    }

    public void setNetPay(double netPay) {
        this.netPay = netPay;
    }

    public String getBankAccountNumber() {
        return bankAccountNumber;
    }

    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }
}
