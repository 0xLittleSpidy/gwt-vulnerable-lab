package com.apex.intranet.client.service;

import com.google.gwt.user.client.rpc.AsyncCallback;

public interface DiagnosticsServiceAsync {
    void getServerDiagnostics(AsyncCallback<String> callback);
}
