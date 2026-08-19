package com.rikkeipay.dto;

import java.util.List;

public record ErrorResponse(
    boolean success,
    String message,
    List<String> errors
) {}
