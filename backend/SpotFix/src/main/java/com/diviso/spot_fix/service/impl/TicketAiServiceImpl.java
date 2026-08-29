package com.diviso.spot_fix.service.impl;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.diviso.spot_fix.service.AIChatService;
import com.diviso.spot_fix.service.dto.TicketAiResponseDTO;
import com.diviso.spot_fix.service.dto.TicketDTO;

@Service
public class TicketAiServiceImpl implements AIChatService {

    private final ChatClient chatClient;

    public TicketAiServiceImpl(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public TicketAiResponseDTO generateTicket(TicketDTO ticket) {

        String prompt = """
            You are the AI assistant for SpotFix.

            Improve the user's civic complaint.

            Rules:
            - Improve the title if necessary.
            - Rewrite the description clearly and professionally.
            - Select the most appropriate category.
            - Select an appropriate priority.
            - Generate a short summary.
            - Give a confidence score between 0 and 1.
            - Never invent facts.
            - If the user already provided a good value, preserve it.

            USER INPUT

            Title:
            %s

            Description:
            %s

            Category:
            %s

            Priority:
            %s

            Visibility:
            %s
            """.formatted(
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getVisibility()
            );

        return chatClient
            .prompt()
            .system("""
                You are SpotFix's civic complaint AI.

                Return ONLY valid JSON.
                Do not use markdown.
                Do not use ```json.
            """)
            .user(prompt)
            .call()
            .entity(TicketAiResponseDTO.class);
    }

    @Override
    public TicketDTO genarateTicketUsingLLM(TicketDTO ticket) {
        // TODO Auto-generated method stub
       String prompt = """
            You are the AI assistant for SpotFix.

            Improve the user's civic complaint.

            Rules:
            - Improve the title if necessary.
            - Rewrite the description clearly and professionally.
            - Select the most appropriate category.
            - Select an appropriate priority.
            - Generate a short summary.
            - Give a confidence score between 0 and 1.
            - Never invent facts.
            - If the user already provided a good value, preserve it.

            USER INPUT

            Title:
            %s

            Description:
            %s

            Category:
            %s

            Priority:
            %s

            Visibility:
            %s
            """.formatted(
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getVisibility()
            );

        return chatClient
            .prompt()
            .system("""
                You are SpotFix's civic complaint AI.

                Return ONLY valid JSON.
                Do not use markdown.
                Do not use ```json.
            """)
            .user(prompt)
            .call()
            .entity(TicketDTO.class);
    }
}
