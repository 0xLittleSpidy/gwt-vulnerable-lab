package com.apex.intranet.client;

import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.service.AuthService;
import com.apex.intranet.client.service.AuthServiceAsync;
import com.apex.intranet.client.ui.AdminManagementView;
import com.apex.intranet.client.ui.DirectoryView;
import com.apex.intranet.client.ui.EditProfileView;
import com.apex.intranet.client.ui.LoginView;
import com.apex.intranet.client.ui.NavigationHeader;
import com.apex.intranet.client.ui.PayrollView;
import com.apex.intranet.client.ui.SupportTicketsView;
import com.apex.intranet.client.util.DiagnosticsHelper;
import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.core.client.GWT;
import com.google.gwt.core.client.RunAsyncCallback;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.SimplePanel;

public class ApexIntranet implements EntryPoint {
    private final AuthServiceAsync authService = GWT.create(AuthService.class);

    private final FlowPanel rootContainer = new FlowPanel();
    private final SimplePanel contentPanel = new SimplePanel();
    private UserSessionDTO currentSession = null;

    @Override
    public void onModuleLoad() {
        rootContainer.setStyleName("app-root");
        RootPanel.get().add(rootContainer);

        // Permutation-specific diagnostics helper (only active in gecko1_8)
        DiagnosticsHelper diagnosticsHelper = GWT.create(DiagnosticsHelper.class);
        diagnosticsHelper.collectDiagnostics();

        // Check for existing authenticated session
        authService.checkSession(new AsyncCallback<UserSessionDTO>() {
            @Override
            public void onFailure(Throwable caught) {
                showLoginView();
            }

            @Override
            public void onSuccess(UserSessionDTO session) {
                if (session != null) {
                    onLoginSuccess(session);
                } else {
                    showLoginView();
                }
            }
        });
    }

    public void onLoginSuccess(UserSessionDTO session) {
        this.currentSession = session;
        rootContainer.clear();

        // Render persistent corporate navigation header
        NavigationHeader header = new NavigationHeader(this, session);
        rootContainer.add(header);

        contentPanel.setStyleName("main-viewport");
        rootContainer.add(contentPanel);

        // Default landing view
        showDirectoryView();
    }

    public void showLoginView() {
        this.currentSession = null;
        rootContainer.clear();
        rootContainer.add(new LoginView(this));
    }

    public void logout() {
        authService.logout(new AsyncCallback<Void>() {
            @Override
            public void onFailure(Throwable caught) {
                showLoginView();
            }

            @Override
            public void onSuccess(Void result) {
                showLoginView();
            }
        });
    }

    public void showDirectoryView() {
        if (currentSession != null) {
            contentPanel.setWidget(new DirectoryView(this, currentSession));
        }
    }

    public void showEditProfileView() {
        if (currentSession != null) {
            contentPanel.setWidget(new EditProfileView(this, currentSession));
        }
    }

    public void showPayrollView() {
        if (currentSession != null) {
            contentPanel.setWidget(new PayrollView(this, currentSession));
        }
    }

    public void showSupportTicketsView() {
        if (currentSession != null) {
            contentPanel.setWidget(new SupportTicketsView(this, currentSession));
        }
    }

    /**
     * Privileged Administrative module loaded dynamically via GWT code splitting (GWT.runAsync).
     * This creates a deferred JavaScript fragment (deferredjs/{permutation}/1.cache.js).
     */
    public void showAdminViewDeferred() {
        if (currentSession == null) {
            return;
        }

        GWT.runAsync(new RunAsyncCallback() {
            @Override
            public void onFailure(Throwable reason) {
                Window.alert("Unable to load the administrative module fragment: " + reason.getMessage());
            }

            @Override
            public void onSuccess() {
                AdminManagementView adminView = new AdminManagementView(ApexIntranet.this, currentSession);
                contentPanel.setWidget(adminView);
            }
        });
    }

    public UserSessionDTO getCurrentSession() {
        return currentSession;
    }
}
