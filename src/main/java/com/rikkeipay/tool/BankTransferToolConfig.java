package com.rikkeipay.tool;

import com.rikkeipay.dto.TransferRequest;
import com.rikkeipay.dto.TransferResponse;
import com.rikkeipay.service.BankTransactionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;
import java.util.function.Function;

@Configuration
public class BankTransferToolConfig {

    private final BankTransactionService transactionService;

    public BankTransferToolConfig(BankTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Bean("bankTransferTool")
    @Description("Execute bank transfer between accounts. Required parameters: senderAccountId (source account), receiverAccountNumber (destination account), bankCode (supported codes: VCB, TCB, MB, BIDV, ACB, VPB), amount (VND, strictly greater than 10,000). Optional parameter: description. Do NOT invoke this tool if any of the required parameters are missing.")
    public Function<TransferRequest, TransferResponse> bankTransfer() {
        return transactionService::executeTransfer;
    }
}
