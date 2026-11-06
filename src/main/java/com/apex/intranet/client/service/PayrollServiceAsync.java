package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.PayrollRecordDTO;
import com.google.gwt.user.client.rpc.AsyncCallback;

import java.util.List;

public interface PayrollServiceAsync {
    void getPayrollDetails(long recordId, AsyncCallback<PayrollRecordDTO> callback);
    void getEmployeePayrollHistory(long employeeId, AsyncCallback<List<PayrollRecordDTO>> callback);
    void updateDirectDeposit(long employeeId, String routingNumber, String accountNumber, String xsrfToken, AsyncCallback<Boolean> callback);
}
