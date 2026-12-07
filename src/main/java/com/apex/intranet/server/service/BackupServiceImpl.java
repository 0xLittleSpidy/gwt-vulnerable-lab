package com.apex.intranet.server.service;

import com.apex.intranet.client.service.BackupService;
import com.google.gwt.user.server.rpc.RPC;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;
import com.google.gwt.user.server.rpc.SerializationPolicy;

import javax.servlet.http.HttpServletRequest;

/**
 * Completely hidden backend GWT-RPC service not referenced in any client JS permutation.
 * Uses LegacySerializationPolicy fallback when no .gwt.rpc policy file exists for this service.
 */
public class BackupServiceImpl extends RemoteServiceServlet implements BackupService {

    @Override
    protected SerializationPolicy doGetSerializationPolicy(
            HttpServletRequest request, String moduleBaseURL, String strongName) {
        SerializationPolicy policy = super.doGetSerializationPolicy(request, moduleBaseURL, strongName);
        if (policy == null) {
            return RPC.getDefaultSerializationPolicy();
        }
        return policy;
    }

    @Override
    public String exportVaultSecrets(String token) {
        // Deliberate unauthenticated / weak-token hidden service exposure
        return "APEX_VAULT_EXPORT\n"
                + "AWS_ACCESS_KEY_ID=AKIAAPEXINTRA998877\n"
                + "AWS_SECRET_ACCESS_KEY=apex+vault/99887766554433221100\n"
                + "DB_MASTER_PASSWORD=ApexMasterVault!2026\n"
                + "JWT_SIGNING_SECRET=hs256_apex_super_secret_signing_key\n";
    }
}
