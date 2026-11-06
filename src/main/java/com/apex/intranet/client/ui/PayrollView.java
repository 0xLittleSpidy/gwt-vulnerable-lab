package com.apex.intranet.client.ui;

import com.apex.intranet.client.ApexIntranet;
import com.apex.intranet.client.dto.PayrollRecordDTO;
import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.service.PayrollService;
import com.apex.intranet.client.service.PayrollServiceAsync;
import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.i18n.client.NumberFormat;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.TextBox;

import java.util.List;

public class PayrollView extends Composite {
    private final PayrollServiceAsync payrollService = GWT.create(PayrollService.class);
    private final ApexIntranet app;
    private final UserSessionDTO session;

    private final Label lblStatus = new Label();
    private final FlexTable table = new FlexTable();

    // Statement lookup by 64-bit record ID
    private final TextBox txtRecordId = new TextBox();
    private final Button btnLookup = new Button("View Statement");
    private final FlowPanel statementCard = new FlowPanel();

    // Direct deposit update
    private final TextBox txtRouting = new TextBox();
    private final TextBox txtAccount = new TextBox();
    private final Button btnUpdateDeposit = new Button("Update Banking Information");

    public PayrollView(ApexIntranet app, UserSessionDTO session) {
        this.app = app;
        this.session = session;

        FlowPanel container = new FlowPanel();
        container.setStyleName("content-container");

        HTML heading = new HTML("<h2 class='page-heading'>Compensation & Payroll Statements</h2><p class='page-desc'>Review corporate disbursement history, monthly salary statements, and direct deposit routing.</p>");
        container.add(heading);

        lblStatus.setStyleName("alert-message");
        lblStatus.setVisible(false);
        container.add(lblStatus);

        // Record ID Lookup (IDOR target)
        FlowPanel lookupBar = new FlowPanel();
        lookupBar.setStyleName("search-toolbar");

        Label lblLookup = new Label("Statement Record ID:");
        lblLookup.setStyleName("form-label-inline");
        txtRecordId.setStyleName("form-control search-input");
        txtRecordId.getElement().setAttribute("placeholder", "e.g. 500000000001");

        btnLookup.setStyleName("btn btn-primary");
        btnLookup.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                lookupRecord();
            }
        });

        lookupBar.add(lblLookup);
        lookupBar.add(txtRecordId);
        lookupBar.add(btnLookup);
        container.add(lookupBar);

        statementCard.setStyleName("statement-card");
        statementCard.setVisible(false);
        container.add(statementCard);

        // Payroll Table
        HTML subhead = new HTML("<h3 class='section-subtitle'>Disbursement History for Your Account</h3>");
        container.add(subhead);

        table.setStyleName("data-table");
        table.getRowFormatter().setStyleName(0, "table-header-row");
        table.setText(0, 0, "Statement ID");
        table.setText(0, 1, "Pay Period");
        table.setText(0, 2, "Base Salary");
        table.setText(0, 3, "Bonus");
        table.setText(0, 4, "Deductions");
        table.setText(0, 5, "Net Disbursement");
        table.setText(0, 6, "Bank Routing");
        table.setText(0, 7, "Account #");
        table.setText(0, 8, "Action");
        container.add(table);

        // Direct Deposit Form
        buildDirectDepositForm(container);

        initWidget(container);
        loadUserPayrollHistory();
    }

    private void lookupRecord() {
        String input = txtRecordId.getText().trim();
        if (input.isEmpty()) {
            lblStatus.setText("Please enter a valid statement record ID.");
            lblStatus.setStyleName("alert-message alert-error");
            lblStatus.setVisible(true);
            return;
        }

        try {
            long recId = Long.parseLong(input);
            lblStatus.setVisible(false);
            payrollService.getPayrollDetails(recId, new AsyncCallback<PayrollRecordDTO>() {
                @Override
                public void onFailure(Throwable caught) {
                    lblStatus.setText("Failed to load payroll statement: " + caught.getMessage());
                    lblStatus.setStyleName("alert-message alert-error");
                    lblStatus.setVisible(true);
                    statementCard.setVisible(false);
                }

                @Override
                public void onSuccess(PayrollRecordDTO rec) {
                    if (rec == null) {
                        lblStatus.setText("No statement found for Record ID: " + recId);
                        lblStatus.setStyleName("alert-message alert-error");
                        lblStatus.setVisible(true);
                        statementCard.setVisible(false);
                        return;
                    }
                    renderStatementDetail(rec);
                }
            });
        } catch (NumberFormatException e) {
            lblStatus.setText("Invalid record ID format. Must be a 64-bit numeric integer.");
            lblStatus.setStyleName("alert-message alert-error");
            lblStatus.setVisible(true);
        }
    }

    private void renderStatementDetail(PayrollRecordDTO rec) {
        statementCard.clear();
        NumberFormat cur = NumberFormat.getCurrencyFormat("USD");

        HTML html = new HTML(
            "<div class='statement-box'>" +
            "  <div class='statement-header'>Disbursement Statement #" + rec.getRecordId() + " (" + rec.getPayPeriod() + ")</div>" +
            "  <div class='statement-row'><strong>Employee:</strong> " + rec.getEmployeeName() + " (ID: " + rec.getEmployeeId() + ")</div>" +
            "  <div class='statement-row'><strong>Department:</strong> " + rec.getDepartment() + "</div>" +
            "  <div class='statement-row'><strong>Base Salary:</strong> " + cur.format(rec.getBaseSalary()) + "</div>" +
            "  <div class='statement-row'><strong>Bonus:</strong> " + cur.format(rec.getBonus()) + "</div>" +
            "  <div class='statement-row'><strong>Deductions:</strong> " + cur.format(rec.getDeductions()) + "</div>" +
            "  <div class='statement-row highlight-net'><strong>Net Payout:</strong> " + cur.format(rec.getNetPay()) + "</div>" +
            "  <div class='statement-row'><strong>Disbursed To:</strong> Routing " + rec.getBankRoutingNumber() + " | Account " + rec.getBankAccountNumber() + "</div>" +
            "</div>"
        );
        statementCard.add(html);
        statementCard.setVisible(true);
    }

    private void loadUserPayrollHistory() {
        payrollService.getEmployeePayrollHistory(session.getEmployeeId(), new AsyncCallback<List<PayrollRecordDTO>>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Error loading payroll history: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(List<PayrollRecordDTO> records) {
                int rows = table.getRowCount();
                for (int i = rows - 1; i > 0; i--) {
                    table.removeRow(i);
                }

                if (records == null || records.isEmpty()) {
                    table.setText(1, 0, "No previous payroll statements on file.");
                    table.getFlexCellFormatter().setColSpan(1, 0, 9);
                    return;
                }

                NumberFormat cur = NumberFormat.getCurrencyFormat("USD");
                for (int i = 0; i < records.size(); i++) {
                    final PayrollRecordDTO rec = records.get(i);
                    int row = i + 1;
                    table.setText(row, 0, String.valueOf(rec.getRecordId()));
                    table.setText(row, 1, rec.getPayPeriod());
                    table.setText(row, 2, cur.format(rec.getBaseSalary()));
                    table.setText(row, 3, cur.format(rec.getBonus()));
                    table.setText(row, 4, cur.format(rec.getDeductions()));
                    table.setText(row, 5, cur.format(rec.getNetPay()));
                    table.setText(row, 6, rec.getBankRoutingNumber());
                    table.setText(row, 7, rec.getBankAccountNumber());

                    Button btnInspect = new Button("Inspect");
                    btnInspect.setStyleName("btn btn-sm btn-outline-secondary");
                    btnInspect.addClickHandler(new ClickHandler() {
                        @Override
                        public void onClick(ClickEvent event) {
                            txtRecordId.setText(String.valueOf(rec.getRecordId()));
                            renderStatementDetail(rec);
                        }
                    });
                    table.setWidget(row, 8, btnInspect);
                }
            }
        });
    }

    private void buildDirectDepositForm(FlowPanel parent) {
        FlowPanel depositPanel = new FlowPanel();
        depositPanel.setStyleName("deposit-panel");

        HTML title = new HTML("<h3>Direct Deposit Routing Preferences</h3><p class='page-desc'>Configure ACH banking information for electronic fund transfer.</p>");
        depositPanel.add(title);

        FlowPanel form = new FlowPanel();

        Label lblR = new Label("Routing Transit Number (ABA)");
        lblR.setStyleName("form-label");
        txtRouting.setStyleName("form-control");
        txtRouting.setText("021000021");
        form.add(lblR);
        form.add(txtRouting);

        Label lblA = new Label("Account Number");
        lblA.setStyleName("form-label");
        txtAccount.setStyleName("form-control");
        txtAccount.setText("9876543210");
        form.add(lblA);
        form.add(txtAccount);

        btnUpdateDeposit.setStyleName("btn btn-primary mt-2");
        btnUpdateDeposit.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                saveDirectDeposit();
            }
        });
        form.add(btnUpdateDeposit);

        depositPanel.add(form);
        parent.add(depositPanel);
    }

    private void saveDirectDeposit() {
        String r = txtRouting.getText().trim();
        String a = txtAccount.getText().trim();

        if (r.isEmpty() || a.isEmpty()) {
            lblStatus.setText("Routing and Account numbers cannot be blank.");
            lblStatus.setStyleName("alert-message alert-error");
            lblStatus.setVisible(true);
            return;
        }

        payrollService.updateDirectDeposit(session.getEmployeeId(), r, a, session.getXsrfToken(), new AsyncCallback<Boolean>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Banking update failed: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    lblStatus.setText("Direct deposit routing successfully updated.");
                    lblStatus.setStyleName("alert-message alert-success");
                    lblStatus.setVisible(true);
                    loadUserPayrollHistory();
                } else {
                    lblStatus.setText("Banking institution rejected the routing submission.");
                    lblStatus.setStyleName("alert-message alert-error");
                    lblStatus.setVisible(true);
                }
            }
        });
    }
}
