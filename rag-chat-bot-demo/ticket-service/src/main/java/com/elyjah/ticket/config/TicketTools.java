package com.elyjah.ticket.config;

import com.elyjah.ticket.service.TicketService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TicketTools {

    @Bean
    public ToolCallbackProvider getTicketInfo(TicketService ticketService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(ticketService)
                .build();
    }
}
