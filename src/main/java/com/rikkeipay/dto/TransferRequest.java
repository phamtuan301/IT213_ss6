package com.rikkeipay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record TransferRequest(
    @NotBlank(message = "Tài khoản gửi không được để trống")
    String senderAccountId,

    @NotBlank(message = "Số tài khoản nhận không được để trống")
    @Pattern(regexp = "^\\d{6,15}$", message = "Số tài khoản nhận phải là chữ số và có độ dài từ 6 đến 15 ký tự")
    String receiverAccountNumber,

    @NotBlank(message = "Mã ngân hàng không được để trống")
    @Pattern(regexp = "^(VCB|TCB|MB|BIDV|ACB|VPB)$", message = "Ngân hàng không được hỗ trợ")
    String bankCode,

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "10000.00", inclusive = false, message = "Số tiền chuyển phải lớn hơn 10,000 VND")
    BigDecimal amount,

    @Size(max = 255, message = "Mô tả không được vượt quá 255 ký tự")
    String description
) {}
