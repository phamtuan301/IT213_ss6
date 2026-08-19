package com.rikkeipay.service;

import com.rikkeipay.context.TransactionContext;
import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import com.rikkeipay.enums.TransferStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BankTransactionService {

    private static final Logger log = LoggerFactory.getLogger(BankTransactionService.class);
    
    private final AuditLogService auditLogService;
    private final Map<String, BigDecimal> accounts = new ConcurrentHashMap<>();

    public BankTransactionService(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
        accounts.put("ACC-123", new BigDecimal("10000000.00")); // 10,000,000 VND
        accounts.put("ACC-999", new BigDecimal("50000.00"));    // 50,000 VND
    }

    public TransferResponse executeTransfer(TransferRequest request) {
        String threadName = Thread.currentThread().getName();
        log.info("Executing transfer on thread={}: {}", threadName, request);

        String sender = request.senderAccountId();
        BigDecimal amount = request.amount();

        BigDecimal balance = accounts.get(sender);
        if (balance == null) {
            balance = new BigDecimal("10000000.00");
            accounts.put(sender, balance);
            log.info("Initialized balance for new sender account {}: 10,000,000 VND", sender);
        }

        if (balance.compareTo(amount) < 0) {
            String errorMsg = String.format("Giao dịch thất bại: Số dư tài khoản %s không đủ (%s VND) để chuyển %s VND",
                    sender, balance, amount);
            log.warn(errorMsg);
            TransferResponse response = new TransferResponse(null, TransferStatus.FAILED, errorMsg);
            TransactionContext.setResponse(response);
            return response;
        }

        BigDecimal newBalance = balance.subtract(amount);
        accounts.put(sender, newBalance);
        String transactionId = "TX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("Core Banking: Transferred {} to account {} ({}) from {}. New balance: {} VND",
                amount, request.receiverAccountNumber(), request.bankCode(), sender, newBalance);

        auditLogService.writeAuditLog(transactionId, request.receiverAccountNumber(), amount);

        String successMsg = String.format("Giao dịch chuyển khoản thành công. Số dư còn lại: %s VND", newBalance);
        TransferResponse response = new TransferResponse(transactionId, TransferStatus.SUCCESS, successMsg);
        TransactionContext.setResponse(response);
        return response;
    }
    
    public BigDecimal getBalance(String accountId) {
        return accounts.getOrDefault(accountId, BigDecimal.ZERO);
    }
}
