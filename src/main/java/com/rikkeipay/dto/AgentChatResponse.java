package com.rikkeipay.dto;

public record AgentChatResponse(
    boolean success,
    String conversationId,
    String message,
    String transactionId
) {}
