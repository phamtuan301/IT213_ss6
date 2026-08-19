package com.rikkeipay.enums;

public enum BankCode {
    VCB,
    TCB,
    MB,
    BIDV,
    ACB,
    VPB;

    public static boolean isValid(String code) {
        if (code == null) return false;
        try {
            valueOf(code.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
