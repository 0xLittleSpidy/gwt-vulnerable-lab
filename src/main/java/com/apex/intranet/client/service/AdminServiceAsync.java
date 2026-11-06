package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.EmployeeDTO;
import com.google.gwt.user.client.rpc.AsyncCallback;

import java.util.List;

public interface AdminServiceAsync {
    void getAllUsersWithRoles(AsyncCallback<List<EmployeeDTO>> callback);
    void updateUserRole(long employeeId, String newRole, AsyncCallback<Boolean> callback);
    void executeSystemMaintenance(String command, AsyncCallback<Boolean> callback);
    void exportDatabaseDump(AsyncCallback<String> callback);
}
