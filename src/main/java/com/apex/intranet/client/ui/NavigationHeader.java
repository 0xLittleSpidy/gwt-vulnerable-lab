package com.apex.intranet.client.ui;

import com.apex.intranet.client.ApexIntranet;
import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.util.RoleUtils;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HorizontalPanel;

public class NavigationHeader extends Composite {
    private final ApexIntranet app;

    public NavigationHeader(final ApexIntranet app, UserSessionDTO session) {
        this.app = app;

        FlowPanel headerContainer = new FlowPanel();
        headerContainer.setStyleName("apex-header");

        FlowPanel topRow = new FlowPanel();
        topRow.setStyleName("apex-header-top");

        HTML brand = new HTML("<div class='brand-title'>APEX GLOBAL MANAGEMENT</div><div class='brand-subtitle'>Enterprise Corporate Intranet</div>");
        brand.setStyleName("brand-container");
        topRow.add(brand);

        FlowPanel userBadge = new FlowPanel();
        userBadge.setStyleName("user-badge");
        HTML userInfo = new HTML("<span class='user-name'>" + session.getFullName() + "</span> " +
                "<span class='user-role badge-" + session.getRole().toLowerCase() + "'>" + RoleUtils.formatRole(session.getRole()) + "</span> " +
                "<span class='user-dept'>(" + session.getDepartment() + ")</span>");
        userBadge.add(userInfo);

        Button btnEditProfile = new Button("Edit Profile");
        btnEditProfile.setStyleName("btn btn-logout");
        btnEditProfile.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                app.showEditProfileView();
            }
        });
        userBadge.add(btnEditProfile);

        Button btnLogout = new Button("Sign Out");
        btnLogout.setStyleName("btn btn-logout");
        btnLogout.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                app.logout();
            }
        });
        userBadge.add(btnLogout);
        topRow.add(userBadge);

        headerContainer.add(topRow);

        FlowPanel navBar = new FlowPanel();
        navBar.setStyleName("apex-nav-bar");

        Button btnDirectory = new Button("Employee Directory");
        btnDirectory.setStyleName("nav-btn");
        btnDirectory.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                app.showDirectoryView();
            }
        });
        navBar.add(btnDirectory);

        Button btnPayroll = new Button("Payroll & Compensation");
        btnPayroll.setStyleName("nav-btn");
        btnPayroll.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                app.showPayrollView();
            }
        });
        navBar.add(btnPayroll);

        Button btnSupport = new Button("Announcements");
        btnSupport.setStyleName("nav-btn");
        btnSupport.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                app.showSupportTicketsView();
            }
        });
        navBar.add(btnSupport);

        // Only render the Admin button in UI for admins, while the module is code-split
        if ("ROLE_ADMIN".equalsIgnoreCase(session.getRole())) {
            Button btnAdmin = new Button("System Administration");
            btnAdmin.setStyleName("nav-btn nav-btn-admin");
            btnAdmin.addClickHandler(new ClickHandler() {
                @Override
                public void onClick(ClickEvent event) {
                    app.showAdminViewDeferred();
                }
            });
            navBar.add(btnAdmin);
        }

        headerContainer.add(navBar);
        initWidget(headerContainer);
    }
}
