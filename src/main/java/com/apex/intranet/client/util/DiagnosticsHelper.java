package com.apex.intranet.client.util;

/**
 * Default diagnostics helper used for WebKit/Safari/Chrome (safari) permutations.
 * Performs no RPC calls so DiagnosticsService is dead-code eliminated from the safari permutation.
 */
public class DiagnosticsHelper {
    public void collectDiagnostics() {
        // No-op on safari/WebKit permutation
    }
}
