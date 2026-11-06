package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.AuditLogDTO;
import com.google.gwt.user.client.rpc.AsyncCallback;

import java.util.List;

public interface SystemAuditServiceAsync {
    void queryAuditLogs(String actorFilter, String actionFilter, AsyncCallback<List<AuditLogDTO>> callback);
    void purgeAuditLogs(int olderThanDays, AsyncCallback<Boolean> callback);
}
