package com.apex.intranet.client.service;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

/**
 * Unreferenced backend-only GWT-RPC service.
 * Intentionally never called or GWT.create()'d in any client permutation.
 */
@RemoteServiceRelativePath("backupService")
public interface BackupService extends RemoteService {
    String exportVaultSecrets(String token);
}
