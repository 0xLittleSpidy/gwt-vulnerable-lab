package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.EmployeeDTO;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import java.util.List;

@RemoteServiceRelativePath("adminService")
public interface AdminService extends RemoteService {
    List<EmployeeDTO> getAllUsersWithRoles();
    boolean updateUserRole(long employeeId, String newRole);
    boolean executeSystemMaintenance(String command);
    String exportDatabaseDump();
}
