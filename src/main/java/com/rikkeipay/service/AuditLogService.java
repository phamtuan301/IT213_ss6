package com.rikkeipay.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.function.BiConsumer;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    // Static hook for integration tests to capture async thread state
    public static BiConsumer<String, String> testHook = null;

    @Async("securityContextTaskExecutor")
    public void writeAuditLog(String transactionId, String receiverAccountNumber, BigDecimal amount) {
        String threadName = Thread.currentThread().getName();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = (auth != null) ? auth.getName() : "anonymous";
        
        log.info("Audit log starting for transactionId={} on thread={}", transactionId, threadName);
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        log.info("Audit log: transactionId={}, user={}, receiver={}, amount={}, timestamp={}, thread={}",
                transactionId, currentUser, receiverAccountNumber, amount, LocalDateTime.now(), threadName);
        
        log.info("Audit log successfully written for transactionId={}", transactionId);

        if (testHook != null) {
            testHook.accept(threadName, currentUser);
        }
    }
}
