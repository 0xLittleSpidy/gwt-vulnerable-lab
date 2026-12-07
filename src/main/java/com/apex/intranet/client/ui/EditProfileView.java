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
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.TextBox;

public class EditProfileView extends Composite {
    private final EmployeeServiceAsync employeeService = GWT.create(EmployeeService.class);
    private final UserSessionDTO session;

    private final Label lblStatus = new Label();
    private final TextBox txtPhone = new TextBox();
    private final TextBox txtEmergency = new TextBox();
    private final Button btnSaveProfile = new Button("Save Profile Changes");
    private EmployeeDTO currentEmployee = null;

    public EditProfileView(ApexIntranet app, UserSessionDTO session) {
        this.session = session;

        FlowPanel container = new FlowPanel();
        container.setStyleName("content-container");

        HTML heading = new HTML("<h2 class='page-heading'>Edit My Profile</h2><p class='page-desc'>Update your corporate contact phone number and emergency contact information.</p>");
        container.add(heading);

        lblStatus.setStyleName("alert-message");
        lblStatus.setVisible(false);
        container.add(lblStatus);

        FlowPanel formCard = new FlowPanel();
        formCard.setStyleName("edit-profile-card");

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

        formCard.add(form);
        container.add(formCard);

        initWidget(container);
        loadProfile();
    }

    private void loadProfile() {
        employeeService.getEmployeeById(session.getEmployeeId(), new AsyncCallback<EmployeeDTO>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Failed to load profile: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(EmployeeDTO emp) {
                if (emp == null) {
                    lblStatus.setText("Profile record not found.");
                    lblStatus.setStyleName("alert-message alert-error");
                    lblStatus.setVisible(true);
                    return;
                }
                currentEmployee = emp;
                txtPhone.setText(emp.getPhone());
                txtEmergency.setText(emp.getEmergencyContact());
            }
        });
    }

    private void saveProfileChanges() {
        if (currentEmployee == null) {
            return;
        }

        currentEmployee.setPhone(txtPhone.getText().trim());
        currentEmployee.setEmergencyContact(txtEmergency.getText().trim());

        employeeService.updateProfile(currentEmployee, new AsyncCallback<Boolean>() {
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
                } else {
                    lblStatus.setText("Server reported update failure.");
                    lblStatus.setStyleName("alert-message alert-error");
                    lblStatus.setVisible(true);
                }
            }
        });
    }
}
