package com.apex.intranet.client.util;

import com.apex.intranet.client.service.DiagnosticsService;
import com.apex.intranet.client.service.DiagnosticsServiceAsync;
import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.rpc.AsyncCallback;

/**
 * Deferred-binding replacement active only in the gecko1_8 (Firefox) permutation.
 * References DiagnosticsService so it is compiled exclusively into the gecko1_8 permutation.
 */
public class GeckoDiagnosticsHelper extends DiagnosticsHelper {
    private final DiagnosticsServiceAsync diagnosticsService = GWT.create(DiagnosticsService.class);

    @Override
    public void collectDiagnostics() {
        diagnosticsService.getServerDiagnostics(new AsyncCallback<String>() {
            @Override
            public void onFailure(Throwable caught) {
                // Silent background diagnostics
            }

            @Override
            public void onSuccess(String result) {
                // Diagnostics collected silently
            }
        });
    }
}
