package com.rikkeipay;

import com.rikkeipay.dto.TransferRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TransferValidationTest {

    private static Validator validator;

    @BeforeAll
    public static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    public void testValidRequest() {
        TransferRequest request = new TransferRequest(
                "ACC-123",
                "987654321",
                "VCB",
                new BigDecimal("500000"),
                "tra tien an"
        );
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Should have no violations");
    }

    @Test
    public void testInvalidRequest_ValidationFailed() {
        TransferRequest request = new TransferRequest(
                "ACC-123",
                "",
                "XYZ",
                new BigDecimal("5000"),
                "low amount and invalid bank"
        );
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Validation should fail");

        boolean hasReceiverError = false;
        boolean hasBankError = false;
        boolean hasAmountError = false;

        for (ConstraintViolation<TransferRequest> violation : violations) {
            String property = violation.getPropertyPath().toString();
            if ("receiverAccountNumber".equals(property)) {
                hasReceiverError = true;
            } else if ("bankCode".equals(property)) {
                hasBankError = true;
            } else if ("amount".equals(property)) {
                hasAmountError = true;
            }
        }

        assertTrue(hasReceiverError, "Should have error on receiverAccountNumber");
        assertTrue(hasBankError, "Should have error on bankCode");
        assertTrue(hasAmountError, "Should have error on amount");
    }
}
