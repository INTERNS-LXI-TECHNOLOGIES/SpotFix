package com.diviso.spot_fix.service.dto;

import com.diviso.spot_fix.domain.enumeration.Priority;
import com.diviso.spot_fix.domain.enumeration.TicketCategory;

public record TicketAiResponseDTO(
    String title,
    String description,
    TicketCategory category,
    Priority priority,
    String aiSummary,
    Double aiConfidence
) {}