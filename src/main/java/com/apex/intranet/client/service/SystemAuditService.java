package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.AuditLogDTO;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import java.util.List;

@RemoteServiceRelativePath("systemAuditService")
public interface SystemAuditService extends RemoteService {
    List<AuditLogDTO> queryAuditLogs(String actorFilter, String actionFilter) throws IntranetServiceException;
    boolean purgeAuditLogs(int olderThanDays);
}
