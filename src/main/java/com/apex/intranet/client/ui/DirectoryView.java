package com.apex.intranet.client.ui;

import com.apex.intranet.client.ApexIntranet;
import com.apex.intranet.client.dto.EmployeeDTO;
import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.service.EmployeeService;
import com.apex.intranet.client.service.EmployeeServiceAsync;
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
import com.google.gwt.user.client.ui.TextBox;

import java.util.List;

public class DirectoryView extends Composite {
    private final EmployeeServiceAsync employeeService = GWT.create(EmployeeService.class);
    private final ApexIntranet app;
    private final UserSessionDTO session;

    private final ListBox lbDepartment = new ListBox();
    private final TextBox txtQuery = new TextBox();
    private final Button btnSearch = new Button("Search Directory");
    private final Label lblStatus = new Label();
    private final FlexTable table = new FlexTable();

    // Edit Profile Modal / Form
    private final FlowPanel editPanel = new FlowPanel();
    private final TextBox txtPhone = new TextBox();
    private final TextBox txtEmergency = new TextBox();
    private final Button btnSaveProfile = new Button("Save Profile Changes");
    private EmployeeDTO currentEditingEmployee = null;

    public DirectoryView(ApexIntranet app, UserSessionDTO session) {
        this.app = app;
        this.session = session;

        FlowPanel container = new FlowPanel();
        container.setStyleName("content-container");

        HTML heading = new HTML("<h2 class='page-heading'>Employee & Staff Directory</h2><p class='page-desc'>Browse and query staff members across global corporate divisions.</p>");
        container.add(heading);

        // Search Controls Bar
        FlowPanel searchBar = new FlowPanel();
        searchBar.setStyleName("search-toolbar");

        lbDepartment.setStyleName("form-control select-dept");
        lbDepartment.addItem("All Departments", "All");
        lbDepartment.addItem("Engineering", "Engineering");
        lbDepartment.addItem("Marketing", "Marketing");
        lbDepartment.addItem("Finance", "Finance");
        lbDepartment.addItem("Executive", "Executive");

        txtQuery.setStyleName("form-control search-input");
        txtQuery.getElement().setAttribute("placeholder", "Search name, title, or email...");

        btnSearch.setStyleName("btn btn-primary");
        btnSearch.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                executeSearch();
            }
        });

        searchBar.add(lbDepartment);
        searchBar.add(txtQuery);
        searchBar.add(btnSearch);
        container.add(searchBar);

        lblStatus.setStyleName("alert-message");
        lblStatus.setVisible(false);
        container.add(lblStatus);

        // Results Table
        table.setStyleName("data-table");
        table.getRowFormatter().setStyleName(0, "table-header-row");
        table.setText(0, 0, "Employee ID");
        table.setText(0, 1, "Full Name");
        table.setText(0, 2, "Department");
        table.setText(0, 3, "Position");
        table.setText(0, 4, "Email");
        table.setText(0, 5, "Phone");
        table.setText(0, 6, "Access Role");
        table.setText(0, 7, "Action");
        container.add(table);

        // Edit Profile Section
        buildEditPanel();
        container.add(editPanel);

        initWidget(container);
        executeSearch();
    }

    private void executeSearch() {
        String dept = lbDepartment.getSelectedValue();
        String query = txtQuery.getText().trim();

        lblStatus.setVisible(false);
        employeeService.searchEmployees(dept, query, new AsyncCallback<List<EmployeeDTO>>() {
            @Override
            public void onFailure(Throwable caught) {
                // Serialized GWT server exception display (e.g. SQL syntax errors)
                lblStatus.setText("Directory Query Error: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(List<EmployeeDTO> results) {
                renderTable(results);
            }
        });
    }

    private void renderTable(List<EmployeeDTO> results) {
        int rows = table.getRowCount();
        for (int i = rows - 1; i > 0; i--) {
            table.removeRow(i);
        }

        if (results == null || results.isEmpty()) {
            table.setText(1, 0, "No employee records matched the search criteria.");
            table.getFlexCellFormatter().setColSpan(1, 0, 8);
            return;
        }

        for (int i = 0; i < results.size(); i++) {
            final EmployeeDTO emp = results.get(i);
            int row = i + 1;
            table.setText(row, 0, String.valueOf(emp.getId()));
            table.setText(row, 1, emp.getFullName());
            table.setText(row, 2, emp.getDepartment());
            table.setText(row, 3, emp.getPosition());
            table.setText(row, 4, emp.getEmail());
            table.setText(row, 5, emp.getPhone());
            table.setText(row, 6, emp.getRole());

            boolean canEdit = "ROLE_ADMIN".equals(session.getRole()) || emp.getId() == session.getEmployeeId();
            if (canEdit) {
                Button btnEdit = new Button("Edit Profile");
                btnEdit.setStyleName("btn btn-sm btn-outline-primary");
                btnEdit.addClickHandler(new ClickHandler() {
                    @Override
                    public void onClick(ClickEvent event) {
                        openEditPanel(emp);
                    }
                });
                table.setWidget(row, 7, btnEdit);
            } else {
                Label lblReadOnly = new Label("View Only");
                lblReadOnly.setStyleName("text-muted");
                table.setWidget(row, 7, lblReadOnly);
            }
        }
    }

    private void buildEditPanel() {
        editPanel.setStyleName("edit-profile-card");
        editPanel.setVisible(false);

        HTML editTitle = new HTML("<h3>Update Employee Profile</h3>");
        editPanel.add(editTitle);

        FlowPanel form = new FlowPanel();

        Label lblP = new Label("Phone Number");
        lblP.setStyleName("form-label");
        txtPhone.setStyleName("form-control");
        form.add(lblP);
        form.add(txtPhone);

        Label lblE = new Label("Emergency Contact Info");
        lblE.setStyleName("form-label");
        txtEmergency.setStyleName("form-control");
        form.add(lblE);
        form.add(txtEmergency);

        btnSaveProfile.setStyleName("btn btn-success mt-2");
        btnSaveProfile.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                saveProfileChanges();
            }
        });
        form.add(btnSaveProfile);

        editPanel.add(form);
    }

    private void openEditPanel(EmployeeDTO emp) {
        this.currentEditingEmployee = emp;
        txtPhone.setText(emp.getPhone());
        txtEmergency.setText(emp.getEmergencyContact());
        editPanel.setVisible(true);
    }

    private void saveProfileChanges() {
        if (currentEditingEmployee == null) {
            return;
        }

        currentEditingEmployee.setPhone(txtPhone.getText().trim());
        currentEditingEmployee.setEmergencyContact(txtEmergency.getText().trim());

        employeeService.updateProfile(currentEditingEmployee, new AsyncCallback<Boolean>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Profile update failed: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    lblStatus.setText("Profile updated successfully.");
                    lblStatus.setStyleName("alert-message alert-success");
                    lblStatus.setVisible(true);
                    editPanel.setVisible(false);
                    executeSearch();
                } else {
                    lblStatus.setText("Server reported update failure.");
                    lblStatus.setStyleName("alert-message alert-error");
                    lblStatus.setVisible(true);
                }
            }
        });
    }
}
