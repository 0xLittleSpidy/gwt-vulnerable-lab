package com.apex.intranet.server.service;

import com.apex.intranet.client.service.DiagnosticsService;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

/**
 * Permutation-specific diagnostics endpoint.
 * Compiled only into the gecko1_8 (Firefox) GWT permutation, but exposed to any caller.
 */
public class DiagnosticsServiceImpl extends RemoteServiceServlet implements DiagnosticsService {

    @Override
    public String getServerDiagnostics() {
        // Deliberate unauthenticated sensitive diagnostics exposure
        StringBuilder sb = new StringBuilder();
        sb.append("JVM: ").append(System.getProperty("java.version")).append("\n");
        sb.append("OS: ").append(System.getProperty("os.name")).append(" ").append(System.getProperty("os.arch")).append("\n");
        sb.append("DB_URL: jdbc:h2:mem:apexintranet;DB_CLOSE_DELAY=-1\n");
        sb.append("INTERNAL_API_KEY: apex_diag_9f82c1d4e7b3a059\n");
        sb.append("ADMIN_PORTAL_HOST: internal-admin.apex.local:8443\n");
        return sb.toString();
    }
}
