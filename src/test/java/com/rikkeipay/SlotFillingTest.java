package com.rikkeipay;

import com.rikkeipay.dto.AgentChatResponse;
import com.rikkeipay.service.BankingAgentService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@SpringBootTest(classes = RikkeipayApplication.class)
public class SlotFillingTest {

    @Autowired
    private BankingAgentService agentService;

    @MockitoBean
    private ChatModel chatModel;

    @Test
    public void testSlotFillingFlow() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "demo-user",
                        "password",
                        AuthorityUtils.createAuthorityList("ROLE_USER")
                )
        );

        ChatResponse response1 = Mockito.mock(ChatResponse.class);
        org.springframework.ai.chat.metadata.ChatResponseMetadata metadata1 = Mockito.mock(org.springframework.ai.chat.metadata.ChatResponseMetadata.class);
        Mockito.when(response1.getResult()).thenReturn(new org.springframework.ai.chat.model.Generation(
                new org.springframework.ai.chat.messages.AssistantMessage("Tôi cần thêm thông tin số tài khoản nhận và ngân hàng nhận.")
        ));
        Mockito.when(response1.getMetadata()).thenReturn(metadata1);

        ChatResponse response2 = Mockito.mock(ChatResponse.class);
        org.springframework.ai.chat.metadata.ChatResponseMetadata metadata2 = Mockito.mock(org.springframework.ai.chat.metadata.ChatResponseMetadata.class);
        Mockito.when(response2.getResult()).thenReturn(new org.springframework.ai.chat.model.Generation(
                new org.springframework.ai.chat.messages.AssistantMessage("Giao dịch chuyển khoản đã được thực hiện thành công.")
        ));
        Mockito.when(response2.getMetadata()).thenReturn(metadata2);

        Mockito.when(chatModel.call(any(Prompt.class)))
                .thenReturn(response1)
                .thenReturn(response2);

        String conversationId = "slot-test-session";

        AgentChatResponse res1 = agentService.chat(conversationId, "Chuyển giúp tôi 100k");
        assertTrue(res1.success());
        assertEquals(conversationId, res1.conversationId());
        assertTrue(res1.message().contains("số tài khoản nhận"));
        assertNull(res1.transactionId());

        AgentChatResponse res2 = agentService.chat(conversationId, "Tài khoản nhận là 123456 ngân hàng Techcombank");
        assertTrue(res2.success());
        assertEquals(conversationId, res2.conversationId());
        assertTrue(res2.message().contains("thành công"));
    }
}
