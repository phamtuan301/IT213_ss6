package com.rikkeipay.dto;

import jakarta.validation.constraints.NotBlank;

public record AgentChatRequest(
    @NotBlank(message = "Session ID không được để trống")
    String conversationId,
    
    @NotBlank(message = "Nội dung yêu cầu không được để trống")
    String prompt
) {}
