package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.SupportTicketDTO;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import java.util.List;

@RemoteServiceRelativePath("supportService")
public interface SupportService extends RemoteService {
    List<SupportTicketDTO> getTickets();
    boolean submitTicket(SupportTicketDTO ticket);
    SupportTicketDTO getTicketById(long ticketId);
}
