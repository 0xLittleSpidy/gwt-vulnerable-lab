package com.apex.intranet.client.ui;

import com.apex.intranet.client.ApexIntranet;
import com.apex.intranet.client.dto.SupportTicketDTO;
import com.apex.intranet.client.dto.UserSessionDTO;
import com.apex.intranet.client.service.SupportService;
import com.apex.intranet.client.service.SupportServiceAsync;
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

public class SupportTicketsView extends Composite {
    private final SupportServiceAsync supportService = GWT.create(SupportService.class);
    private final ApexIntranet app;
    private final UserSessionDTO session;

    private final Label lblStatus = new Label();
    private final FlowPanel ticketsListPanel = new FlowPanel();

    // Submission form
    private final TextBox txtTitle = new TextBox();
    private final ListBox lbCategory = new ListBox();
    private final TextArea txtContent = new TextArea();
    private final Button btnSubmit = new Button("Submit Request / Post");

    public SupportTicketsView(ApexIntranet app, UserSessionDTO session) {
        this.app = app;
        this.session = session;

        FlowPanel container = new FlowPanel();
        container.setStyleName("content-container");

        HTML heading = new HTML("<h2 class='page-heading'>Corporate Announcements & Internal Support</h2><p class='page-desc'>Publish internal notices, submit facility requests, and report corporate operational issues.</p>");
        container.add(heading);

        lblStatus.setStyleName("alert-message");
        lblStatus.setVisible(false);
        container.add(lblStatus);

        // Submit Form
        FlowPanel formCard = new FlowPanel();
        formCard.setStyleName("ticket-form-card");

        HTML formTitle = new HTML("<h3>Submit New Ticket or Announcement</h3>");
        formCard.add(formTitle);

        FlowPanel form = new FlowPanel();

        Label lblT = new Label("Subject / Title");
        lblT.setStyleName("form-label");
        txtTitle.setStyleName("form-control");
        txtTitle.getElement().setAttribute("placeholder", "Brief summary of request or notice");
        form.add(lblT);
        form.add(txtTitle);

        Label lblC = new Label("Category");
        lblC.setStyleName("form-label");
        lbCategory.setStyleName("form-control");
        lbCategory.addItem("Facilities & Office", "Facilities");
        lbCategory.addItem("IT & Systems Support", "IT Support");
        lbCategory.addItem("Corporate Announcements", "Announcements");
        lbCategory.addItem("General Feedback", "General");
        form.add(lblC);
        form.add(lbCategory);

        Label lblMsg = new Label("Message Body (Rich Text / HTML Supported)");
        lblMsg.setStyleName("form-label");
        txtContent.setStyleName("form-control textarea-input");
        txtContent.setVisibleLines(4);
        txtContent.getElement().setAttribute("placeholder", "Provide details, formatted notices, or notes...");
        form.add(lblMsg);
        form.add(txtContent);

        btnSubmit.setStyleName("btn btn-primary mt-2");
        btnSubmit.addClickHandler(new ClickHandler() {
            @Override
            public void onClick(ClickEvent event) {
                submitNewTicket();
            }
        });
        form.add(btnSubmit);

        formCard.add(form);
        container.add(formCard);

        // Tickets & Feed
        HTML feedTitle = new HTML("<h3 class='section-subtitle'>Recent Internal Notices & Support Stream</h3>");
        container.add(feedTitle);

        ticketsListPanel.setStyleName("tickets-feed");
        container.add(ticketsListPanel);

        initWidget(container);
        loadTickets();
    }

    private void loadTickets() {
        supportService.getTickets(new AsyncCallback<List<SupportTicketDTO>>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Failed to load tickets: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(List<SupportTicketDTO> list) {
                ticketsListPanel.clear();
                if (list == null || list.isEmpty()) {
                    ticketsListPanel.add(new HTML("<div class='no-records'>No active tickets or notices found.</div>"));
                    return;
                }

                for (SupportTicketDTO ticket : list) {
                    FlowPanel card = new FlowPanel();
                    card.setStyleName("ticket-item-card");

                    String headerHtml = "<div class='ticket-item-header'>" +
                            "<span class='ticket-category-tag'>" + ticket.getCategory() + "</span> " +
                            "<span class='ticket-title-text'>" + ticket.getTitle() + "</span> " +
                            "<span class='ticket-meta-info'>By: " + ticket.getAuthor() + " on " + ticket.getCreatedAt() + "</span>" +
                            "</div>";
                    card.add(new HTML(headerHtml));

                    // Deliberate Stored HTML Injection vulnerability:
                    // Rendering unsanitized HTML directly into the GWT DOM via HTML widget
                    HTML bodyWidget = new HTML("<div class='ticket-item-body'>" + ticket.getContent() + "</div>");
                    card.add(bodyWidget);

                    ticketsListPanel.add(card);
                }
            }
        });
    }

    private void submitNewTicket() {
        String title = txtTitle.getText().trim();
        String cat = lbCategory.getSelectedValue();
        String content = txtContent.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            lblStatus.setText("Subject and message content cannot be empty.");
            lblStatus.setStyleName("alert-message alert-error");
            lblStatus.setVisible(true);
            return;
        }

        SupportTicketDTO ticket = new SupportTicketDTO(
            0,
            session.getFullName() + " (" + session.getUsername() + ")",
            title,
            content,
            cat,
            "OPEN",
            ""
        );

        supportService.submitTicket(ticket, new AsyncCallback<Boolean>() {
            @Override
            public void onFailure(Throwable caught) {
                lblStatus.setText("Submission error: " + caught.getMessage());
                lblStatus.setStyleName("alert-message alert-error");
                lblStatus.setVisible(true);
            }

            @Override
            public void onSuccess(Boolean success) {
                if (Boolean.TRUE.equals(success)) {
                    lblStatus.setText("Ticket submitted successfully to the stream.");
                    lblStatus.setStyleName("alert-message alert-success");
                    lblStatus.setVisible(true);
                    txtTitle.setText("");
                    txtContent.setText("");
                    loadTickets();
                } else {
                    lblStatus.setText("Server rejected the ticket submission.");
                    lblStatus.setStyleName("alert-message alert-error");
                    lblStatus.setVisible(true);
                }
            }
        });
    }
}
