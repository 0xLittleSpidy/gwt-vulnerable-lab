package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.EmployeeDTO;
import com.google.gwt.user.client.rpc.AsyncCallback;

import java.util.List;

public interface EmployeeServiceAsync {
    void getEmployees(AsyncCallback<List<EmployeeDTO>> callback);
    void searchEmployees(String department, String query, AsyncCallback<List<EmployeeDTO>> callback);
    void getEmployeeById(long id, AsyncCallback<EmployeeDTO> callback);
    void updateProfile(EmployeeDTO profile, AsyncCallback<Boolean> callback);
}
