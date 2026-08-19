package com.rikkeipay.controller;

import com.rikkeipay.dto.AgentChatRequest;
import com.rikkeipay.dto.AgentChatResponse;
import com.rikkeipay.service.BankingAgentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private final BankingAgentService agentService;

    public BankingAgentController(BankingAgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/chat")
    public AgentChatResponse chat(@Valid @RequestBody AgentChatRequest request) {
        return agentService.chat(request.conversationId(), request.prompt());
    }
}
