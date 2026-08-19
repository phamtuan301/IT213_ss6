package com.rikkeipay.service;

import com.rikkeipay.context.TransactionContext;
import com.rikkeipay.dto.AgentChatResponse;
import com.rikkeipay.dto.TransferResponse;
import com.rikkeipay.enums.TransferStatus;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class BankingAgentService {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory = new InMemoryChatMemory();

    public BankingAgentService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
            .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
            .defaultFunctions("bankTransferTool")
            .build();
    }

    public AgentChatResponse chat(String conversationId, String prompt) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        
        String systemPrompt = """
            You are an intelligent, polite, and extremely careful bank teller assistant for RIKKEIPAY.
            Your job is to assist the user with bank transfers.

            To perform a transfer, you MUST gather the following 4 pieces of information (slots):
            1. Source Account ID (senderAccountId)
            2. Destination Account Number (receiverAccountNumber)
            3. Bank Code (bankCode)
            4. Transfer Amount (amount)

            Rules for collecting slots:
            - Analyze the user request to extract these slots.
            - You must remember slots that the user provided in previous turns of the conversation.
            - If any required slots are missing, you MUST NOT call the bank transfer tool. Instead, ask the user politely to provide the missing information.
            - Do not make up, guess, or invent any slots (like account numbers or bank codes).
            - The bankCode must be one of: VCB, TCB, MB, BIDV, ACB, VPB.
            - Automatically map bank names to their bankCode:
              * Vietcombank -> VCB
              * Techcombank -> TCB
              * MB Bank / Quân đội -> MB
              * BIDV -> BIDV
              * ACB -> ACB
              * VPBank / VP -> VPB
              If the user specifies a bank that does not map clearly to one of these 6 codes, politely explain that you only support these 6 banks.
            - If the user uses abbreviations for amounts (e.g. "100k", "1M"), interpret them correctly:
              * 100k = 100000
              * 500k = 500000
              * 1M / 1 triệu = 1000000
              Amount is always in VND and must be strictly greater than 10,000.
            - The currently logged-in user is '%s'. If the user does not specify their source account (senderAccountId), you can assume they want to use their default account 'ACC-123' associated with profile '%s'.
            - Once and ONLY once you have successfully gathered all 4 required slots (senderAccountId, receiverAccountNumber, bankCode, and amount), you must invoke the 'bankTransferTool' tool.
            - Tell the user the outcome of the transfer. Do not report success unless the tool has actually run and returned a SUCCESS status.
            """.formatted(username, username);

        try {
            TransactionContext.clear();
            
            String llmResponse = this.chatClient.prompt()
                .system(systemPrompt)
                .user(prompt)
                .advisors(advisorSpec -> advisorSpec
                    .param(MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, conversationId)
                    .param(MessageChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10)
                )
                .call()
                .content();

            TransferResponse transferResponse = TransactionContext.getResponse();
            if (transferResponse != null) {
                boolean success = transferResponse.status() == TransferStatus.SUCCESS;
                return new AgentChatResponse(
                    success,
                    conversationId,
                    llmResponse,
                    transferResponse.transactionId()
                );
            } else {
                return new AgentChatResponse(
                    true,
                    conversationId,
                    llmResponse,
                    null
                );
            }
        } finally {
            TransactionContext.clear();
        }
    }
}
