package com.rikkeipay;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.service.AuditLogService;
import com.rikkeipay.service.BankTransactionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = RikkeipayApplication.class)
public class AsyncAuditAndSecurityTest {

    @Autowired
    private BankTransactionService transactionService;

    @AfterEach
    public void tearDown() {
        AuditLogService.testHook = null;
        SecurityContextHolder.clearContext();
    }

    @Test
    public void testAsyncAuditAndSecurityContextPropagation() throws InterruptedException {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "demo-user",
                        "password",
                        AuthorityUtils.createAuthorityList("ROLE_USER")
                )
        );

        String mainThreadName = Thread.currentThread().getName();
        AtomicReference<String> asyncThreadName = new AtomicReference<>();
        AtomicReference<String> asyncUser = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        AuditLogService.testHook = (threadName, user) -> {
            asyncThreadName.set(threadName);
            asyncUser.set(user);
            latch.countDown();
        };

        TransferRequest request = new TransferRequest(
                "ACC-123",
                "987654321",
                "VCB",
                new BigDecimal("100000"),
                "chuyển khoản test async"
        );

        transactionService.executeTransfer(request);

        boolean completed = latch.await(5, TimeUnit.SECONDS);

        assertTrue(completed, "Async audit log should complete execution within 5 seconds");
        assertNotNull(asyncThreadName.get(), "Async thread name should be captured");
        assertNotNull(asyncUser.get(), "Async user should be captured");

        assertTrue(asyncThreadName.get().startsWith("rikkeipay-audit-"),
                "Async thread name '" + asyncThreadName.get() + "' should start with prefix 'rikkeipay-audit-'");

        assertNotEquals(mainThreadName, asyncThreadName.get(),
                "Main thread (" + mainThreadName + ") and Async thread (" + asyncThreadName.get() + ") must be different");

        assertEquals("demo-user", asyncUser.get(),
                "SecurityContext user in async thread must be 'demo-user'");
    }
}
