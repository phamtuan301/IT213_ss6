package com.rikkeipay;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import com.rikkeipay.enums.TransferStatus;
import com.rikkeipay.service.AuditLogService;
import com.rikkeipay.service.BankTransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class BankTransferToolTest {

    private BankTransactionService transactionService;
    private AuditLogService auditLogService;

    @BeforeEach
    public void setUp() {
        auditLogService = Mockito.mock(AuditLogService.class);
        transactionService = new BankTransactionService(auditLogService);
    }

    @Test
    public void testTransferSuccess() {
        TransferRequest request = new TransferRequest(
                "ACC-123",
                "987654321",
                "VCB",
                new BigDecimal("500000"),
                "trả tiền ăn"
        );

        TransferResponse response = transactionService.executeTransfer(request);

        assertEquals(TransferStatus.SUCCESS, response.status());
        assertNotNull(response.transactionId());
        assertTrue(response.message().contains("thành công"));

        assertEquals(new BigDecimal("9500000.00"), transactionService.getBalance("ACC-123"));

        Mockito.verify(auditLogService).writeAuditLog(
                Mockito.eq(response.transactionId()),
                Mockito.eq("987654321"),
                Mockito.eq(new BigDecimal("500000"))
        );
    }

    @Test
    public void testTransferInsufficientBalance() {
        TransferRequest request = new TransferRequest(
                "ACC-123",
                "987654321",
                "VCB",
                new BigDecimal("20000000"),
                "mua laptop"
        );

        TransferResponse response = transactionService.executeTransfer(request);

        assertEquals(TransferStatus.FAILED, response.status());
        assertNull(response.transactionId());
        assertTrue(response.message().contains("không đủ"));

        assertEquals(new BigDecimal("10000000.00"), transactionService.getBalance("ACC-123"));

        Mockito.verifyNoInteractions(auditLogService);
    }
}
