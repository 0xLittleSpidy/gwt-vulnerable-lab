package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.SupportTicketDTO;
import com.google.gwt.user.client.rpc.AsyncCallback;

import java.util.List;

public interface SupportServiceAsync {
    void getTickets(AsyncCallback<List<SupportTicketDTO>> callback);
    void submitTicket(SupportTicketDTO ticket, AsyncCallback<Boolean> callback);
    void getTicketById(long ticketId, AsyncCallback<SupportTicketDTO> callback);
}
