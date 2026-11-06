package com.apex.intranet.client.ui;

import com.apex.intranet.client.ApexIntranet;
import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.service.AuthService;
import com.apex.intranet.client.service.AuthServiceAsync;
import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.event.dom.client.KeyCodes;
import com.google.gwt.event.dom.client.KeyDownEvent;
import com.google.gwt.event.dom.client.KeyDownHandler;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.PasswordTextBox;
import com.google.gwt.user.client.ui.TextBox;

public class LoginView extends Composite {
    private final AuthServiceAsync authService = GWT.create(AuthService.class);
    private final ApexIntranet app;

    private final TextBox txtUsername = new TextBox();
    private final PasswordTextBox txtPassword = new PasswordTextBox();
    private final Label lblMessage = new Label();
    private final Button btnLogin = new Button("Sign In");

    public LoginView(final ApexIntranet app) {
        this.app = app;

        FlowPanel container = new FlowPanel();
        container.setStyleName("login-wrapper");

        FlowPanel card = new FlowPanel();
        card.setStyleName("login-card");

        HTML logoHeader = new HTML(
            "<div class='login-header'>" +
            "  <div class='login-logo-title'>APEX GLOBAL</div>" +
            "  <div class='login-subtitle'>Corporate Staff Portal</div>" +
            "</div>"
        );
        card.add(logoHeader);

        lblMessage.setStyleName("alert-message");
        lblMessage.setVisible(false);
        card.add(lblMessage);

        FlowPanel form = new FlowPanel();
        form.setStyleName("login-form");

        Label lblUser = new Label("Username or Corporate ID");
        lblUser.setStyleName("form-label");
        txtUsername.setStyleName("form-control");
        txtUsername.getElement().setAttribute("placeholder", "e.g. jdoe");
        form.add(lblUser);
        form.add(txtUsername);

        Label lblPass = new Label("Password");
        lblPass.setStyleName("form-label");
        txtPassword.setStyleName("form-control");
        txtPassword.getElement().setAttribute("placeholder", "Enter your credentials");
        form.add(lblPass);
        form.add(txtPassword);

        btnLogin.setStyleName("btn btn-primary btn-block");
        btnLogin.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                doLogin();
            }
        });

        KeyDownHandler enterHandler = new KeyDownHandler() {
            @Override
            public void onKeyDown(KeyDownEvent event) {
                if (event.getNativeKeyCode() == KeyCodes.KEY_ENTER) {
                    doLogin();
                }
            }
        };
        txtUsername.addKeyDownHandler(enterHandler);
        txtPassword.addKeyDownHandler(enterHandler);

        form.add(btnLogin);
        card.add(form);

        // Demo Quick Login Switcher
        FlowPanel demoBox = new FlowPanel();
        demoBox.setStyleName("demo-accounts-panel");

        HTML demoTitle = new HTML("<div class='demo-panel-title'>Demo Quick-Login Accounts</div>");
        demoBox.add(demoTitle);

        FlowPanel btnGrid = new FlowPanel();
        btnGrid.setStyleName("demo-buttons-grid");

        addQuickLoginButton(btnGrid, "John Doe (Employee)", "jdoe", "welcome123");
        addQuickLoginButton(btnGrid, "Alice Smith (Employee)", "asmith", "welcome123");
        addQuickLoginButton(btnGrid, "Mark Manager (Finance)", "mmanager", "manage2026!");
        addQuickLoginButton(btnGrid, "Apex Admin (Executive)", "admin", "ApexSuperSec99!");

        demoBox.add(btnGrid);
        card.add(demoBox);

        container.add(card);
        initWidget(container);
    }

    private void addQuickLoginButton(FlowPanel panel, String label, final String username, final String password) {
        Button btn = new Button(label);
        btn.setStyleName("btn btn-sm btn-outline-secondary demo-login-btn");
        btn.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                txtUsername.setText(username);
                txtPassword.setText(password);
                doLogin();
            }
        });
        panel.add(btn);
    }

    private void doLogin() {
        final String u = txtUsername.getText().trim();
        final String p = txtPassword.getText();

        if (u.isEmpty() || p.isEmpty()) {
            showMessage("Please provide both username and password.", true);
            return;
        }

        btnLogin.setEnabled(false);
        lblMessage.setVisible(false);

        authService.login(u, p, new AsyncCallback<UserSessionDTO>() {
            @Override
            public void onFailure(Throwable caught) {
                btnLogin.setEnabled(true);
                showMessage(caught.getMessage(), true);
            }

            @Override
            public void onSuccess(UserSessionDTO result) {
                btnLogin.setEnabled(true);
                app.onLoginSuccess(result);
            }
        });
    }

    private void showMessage(String text, boolean isError) {
        lblMessage.setText(text);
        lblMessage.setStyleName(isError ? "alert-message alert-error" : "alert-message alert-success");
        lblMessage.setVisible(true);
    }
}
