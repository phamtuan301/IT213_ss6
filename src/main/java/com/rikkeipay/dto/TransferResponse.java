package com.rikkeipay.dto;

import com.rikkeipay.enums.TransferStatus;

public record TransferResponse(
    String transactionId,
    TransferStatus status,
    String message
) {}
