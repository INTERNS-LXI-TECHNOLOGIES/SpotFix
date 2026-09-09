package com.diviso.spot_fix.service;

import com.diviso.spot_fix.service.dto.TicketDTO;

public interface AIChatService {
    
    public TicketDTO genarateTicketUsingLLM(TicketDTO ticketDTO);
    
}
