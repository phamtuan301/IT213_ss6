package com.rikkeipay.context;

import com.rikkeipay.dto.TransferResponse;

public class TransactionContext {
    private static final ThreadLocal<TransferResponse> CONTEXT = new ThreadLocal<>();

    public static void setResponse(TransferResponse response) {
        CONTEXT.set(response);
    }

    public static TransferResponse getResponse() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
