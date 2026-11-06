package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.EmployeeDTO;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import java.util.List;

@RemoteServiceRelativePath("employeeService")
public interface EmployeeService extends RemoteService {
    List<EmployeeDTO> getEmployees();
    List<EmployeeDTO> searchEmployees(String department, String query) throws IntranetServiceException;
    EmployeeDTO getEmployeeById(long id);
    boolean updateProfile(EmployeeDTO profile);
}
