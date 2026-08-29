package com.diviso.spot_fix.web.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.diviso.spot_fix.service.AIChatService;
import com.diviso.spot_fix.service.dto.TicketAiResponseDTO;
import com.diviso.spot_fix.service.dto.TicketDTO;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/ai")
public class TicketAiResource {

    private final AIChatService ticketAiService;

    public TicketAiResource(AIChatService ticketAiService) {
        this.ticketAiService = ticketAiService;
    }

    @PostMapping("/ticket")
    public ResponseEntity<TicketAiResponseDTO> generateTicket(
        @RequestBody TicketDTO ticket
    ) {
        return ResponseEntity.ok(
            ticketAiService.generateTicket(ticket)
        );
    }
}