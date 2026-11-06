package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.PayrollRecordDTO;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import java.util.List;

@RemoteServiceRelativePath("payrollService")
public interface PayrollService extends RemoteService {
    PayrollRecordDTO getPayrollDetails(long recordId);
    List<PayrollRecordDTO> getEmployeePayrollHistory(long employeeId);
    boolean updateDirectDeposit(long employeeId, String routingNumber, String accountNumber, String xsrfToken);
}
