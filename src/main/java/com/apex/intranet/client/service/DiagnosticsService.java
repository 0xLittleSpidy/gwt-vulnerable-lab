package com.apex.intranet.client.service;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

@RemoteServiceRelativePath("diagnosticsService")
public interface DiagnosticsService extends RemoteService {
    String getServerDiagnostics();
}
