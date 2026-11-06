package com.apex.intranet.client.ui;

import com.apex.intranet.client.ApexIntranet;
import com.apex.intranet.client.dto.AuditLogDTO;
import com.apex.intranet.client.dto.EmployeeDTO;
import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.service.AdminService;
import com.apex.intranet.client.service.AdminServiceAsync;
import com.apex.intranet.client.service.SystemAuditService;
import com.apex.intranet.client.service.SystemAuditServiceAsync;
import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.TextArea;
import com.google.gwt.user.client.ui.TextBox;

import java.util.List;

public class AdminManagementView extends Composite {
    private final AdminServiceAsync adminService = GWT.create(AdminService.class);
    private final SystemAuditServiceAsync auditService = GWT.create(SystemAuditService.class);
    private final ApexIntranet app;
    private final UserSessionDTO session;

    private final Label lblStatus = new Label();

    // User Roles Table
    private final FlexTable userTable = new FlexTable();

    // Audit Log Query Controls (SQLi point)
    private final TextBox txtActor = new TextBox();
    private final TextBox txtAction = new TextBox();
    private final Button btnQueryAudit = new Button("Search Audit Logs");
    private final FlexTable auditTable = new FlexTable();

    // Export console
    private final TextArea txtDumpOutput = new TextArea();
    private final Button btnExport = new Button("Export Database Dump");
    private final Button btnResetDb = new Button("Reset Intranet Database");

    public AdminManagementView(ApexIntranet app, UserSessionDTO session) {
        this.app = app;
        this.session = session;

        FlowPanel container = new FlowPanel();
        container.setStyleName("content-container");

        HTML heading = new HTML("<h2 class='page-heading'>System Administration & Security Console</h2><p class='page-desc'>Privileged internal controls, role permissions, audit logging, and database operations.</p>");
        container.add(heading);

        lblStatus.setStyleName("alert-message");
        lblStatus.setVisible(false);
        container.add(lblStatus);

        // Section 1: User Role Administration
        HTML s1 = new HTML("<h3 class='section-subtitle'>User Access & Role Assignment</h3>");
        container.add(s1);

        userTable.setStyleName("data-table");
        userTable.getRowFormatter().setStyleName(0, "table-header-row");
        userTable.setText(0, 0, "ID");
        userTable.setText(0, 1, "Username");
        userTable.setText(0, 2, "Full Name");
        userTable.setText(0, 3, "Department");
        userTable.setText(0, 4, "Current Role");
        userTable.setText(0, 5, "Modify Role");
        container.add(userTable);

        // Section 2: Audit Logs (SQLi target)
        HTML s2 = new HTML("<h3 class='section-subtitle mt-4'>System Security Audit Log Inspection</h3><p class='page-desc'>Query and inspect corporate audit trail records.</p>");
        container.add(s2);

        FlowPanel auditBar = new FlowPanel();
        auditBar.setStyleName("search-toolbar");

        Label lblActor = new Label("Actor Filter:");
        lblActor.setStyleName("form-label-inline");
        txtActor.setStyleName("form-control search-input");
        txtActor.getElement().setAttribute("placeholder", "e.g. admin");

        Label lblAct = new Label("Action Filter:");
        lblAct.setStyleName("form-label-inline");
        txtAction.setStyleName("form-control search-input");
        txtAction.getElement().setAttribute("placeholder", "e.g. POLICY_UPDATE");

        btnQueryAudit.setStyleName("btn btn-primary");
        btnQueryAudit.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                queryAuditLogs();
            }
        });

        auditBar.add(lblActor);
        auditBar.add(txtActor);
        auditBar.add(lblAct);
        auditBar.add(txtAction);
        auditBar.add(btnQueryAudit);
        container.add(auditBar);

        auditTable.setStyleName("data-table");
        auditTable.getRowFormatter().setStyleName(0, "table-header-row");
        auditTable.setText(0, 0, "ID");
        auditTable.setText(0, 1, "Timestamp");
        auditTable.setText(0, 2, "Actor");
        auditTable.setText(0, 3, "Action");
        auditTable.setText(0, 4, "Target Resource");
        auditTable.setText(0, 5, "Details");
        container.add(auditTable);

        // Section 3: Database Dump and Maintenance
        HTML s3 = new HTML("<h3 class='section-subtitle mt-4'>Database Operations & Backups</h3>");
        container.add(s3);

        FlowPanel maintenanceBar = new FlowPanel();
        maintenanceBar.setStyleName("button-toolbar");

        btnExport.setStyleName("btn btn-secondary");
        btnExport.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                exportDump();
            }
        });
        maintenanceBar.add(btnExport);

        btnResetDb.setStyleName("btn btn-danger");
        btnResetDb.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                resetDatabase();
            }
        });
        maintenanceBar.add(btnResetDb);

        container.add(maintenanceBar);

        txtDumpOutput.setStyleName("form-control dump-box mt-2");
        txtDumpOutput.setVisibleLines(6);
        txtDumpOutput.setReadOnly(true);
        txtDumpOutput.getElement().setAttribute("placeholder", "Exported database records will appear here...");
        container.add(txtDumpOutput);

        initWidget(container);
        loadUsers();
        queryAuditLogs();
    }

    private void loadUsers() {
        adminService.getAllUsersWithRoles(new AsyncCallback<List<EmployeeDTO>>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Failed to load user roles: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(List<EmployeeDTO> users) {
                int rows = userTable.getRowCount();
                for (int i = rows - 1; i > 0; i--) {
                    userTable.removeRow(i);
                }

                if (users == null || users.isEmpty()) {
                    userTable.setText(1, 0, "No user records returned.");
                    userTable.getFlexCellFormatter().setColSpan(1, 0, 6);
                    return;
                }

                for (int i = 0; i < users.size(); i++) {
                    final EmployeeDTO u = users.get(i);
                    final int row = i + 1;
                    userTable.setText(row, 0, String.valueOf(u.getId()));
                    userTable.setText(row, 1, u.getUsername());
                    userTable.setText(row, 2, u.getFullName());
                    userTable.setText(row, 3, u.getDepartment());
                    userTable.setText(row, 4, u.getRole());

                    FlowPanel actionCell = new FlowPanel();
                    final ListBox lbRole = new ListBox();
                    lbRole.setStyleName("form-control select-role-sm");
                    lbRole.addItem("ROLE_EMPLOYEE", "ROLE_EMPLOYEE");
                    lbRole.addItem("ROLE_MANAGER", "ROLE_MANAGER");
                    lbRole.addItem("ROLE_ADMIN", "ROLE_ADMIN");

                    if ("ROLE_ADMIN".equalsIgnoreCase(u.getRole())) {
                        lbRole.setSelectedIndex(2);
                    } else if ("ROLE_MANAGER".equalsIgnoreCase(u.getRole())) {
                        lbRole.setSelectedIndex(1);
                    } else {
                        lbRole.setSelectedIndex(0);
                    }

                    Button btnSave = new Button("Apply");
                    btnSave.setStyleName("btn btn-sm btn-primary");
                    btnSave.addClickHandler(new ClickHandler() {
                        @Override
                        public void onClick(ClickEvent event) {
                            String chosen = lbRole.getSelectedValue();
                            changeRole(u.getId(), chosen);
                        }
                    });

                    actionCell.add(lbRole);
                    actionCell.add(btnSave);
                    userTable.setWidget(row, 5, actionCell);
                }
            }
        });
    }

    private void changeRole(long empId, String newRole) {
        adminService.updateUserRole(empId, newRole, new AsyncCallback<Boolean>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Role update failed: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    lblStatus.setText("Role updated successfully.");
                    lblStatus.setStyleName("alert-message alert-success");
                    lblStatus.setVisible(true);
                    loadUsers();
                } else {
                    lblStatus.setText("Role update was rejected.");
                    lblStatus.setStyleName("alert-message alert-error");
                    lblStatus.setVisible(true);
                }
            }
        });
    }

    private void queryAuditLogs() {
        String actor = txtActor.getText().trim();
        String act = txtAction.getText().trim();

        auditService.queryAuditLogs(actor, act, new AsyncCallback<List<AuditLogDTO>>() {
            @Override
            public void onFailure(Throwable caught) {
                // Serialized GWT server exception display (SQL syntax errors)
                lblStatus.setText("Audit Query Error: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(List<AuditLogDTO> logs) {
                int rows = auditTable.getRowCount();
                for (int i = rows - 1; i > 0; i--) {
                    auditTable.removeRow(i);
                }

                if (logs == null || logs.isEmpty()) {
                    auditTable.setText(1, 0, "No audit records matched the criteria.");
                    auditTable.getFlexCellFormatter().setColSpan(1, 0, 6);
                    return;
                }

                for (int i = 0; i < logs.size(); i++) {
                    AuditLogDTO log = logs.get(i);
                    int row = i + 1;
                    auditTable.setText(row, 0, String.valueOf(log.getId()));
                    auditTable.setText(row, 1, log.getTimestamp());
                    auditTable.setText(row, 2, log.getActor());
                    auditTable.setText(row, 3, log.getAction());
                    auditTable.setText(row, 4, log.getTargetResource());
                    auditTable.setText(row, 5, log.getDetails());
                }
            }
        });
    }

    private void exportDump() {
        adminService.exportDatabaseDump(new AsyncCallback<String>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Export failed: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(String result) {
                txtDumpOutput.setText(result);
                lblStatus.setText("Database records dumped successfully.");
                lblStatus.setStyleName("alert-message alert-success");
                lblStatus.setVisible(true);
            }
        });
    }

    private void resetDatabase() {
        adminService.executeSystemMaintenance("RESET_DATABASE", new AsyncCallback<Boolean>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Database reset failed: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(Boolean result) {
                lblStatus.setText("Database successfully reset to factory defaults.");
                lblStatus.setStyleName("alert-message alert-success");
                lblStatus.setVisible(true);
                loadUsers();
                queryAuditLogs();
            }
        });
    }
}
