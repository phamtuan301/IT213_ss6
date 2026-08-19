2026-08-19T12:28:15.798+07:00  INFO 21716 --- [rikkeipay] [    Test worker] c.rikkeipay.AsyncAuditAndSecurityTest    : Starting AsyncAuditAndSecurityTest using Java 21.0.10 with PID 21716 (started by Admin in C:\IT213\ss6)
2026-08-19T12:28:15.801+07:00  INFO 21716 --- [rikkeipay] [    Test worker] c.rikkeipay.AsyncAuditAndSecurityTest    : No active profile set, falling back to 1 default profile: "default"
2026-08-19T12:28:18.749+07:00  INFO 21716 --- [rikkeipay] [    Test worker] com.rikkeipay.config.AiConfig            : Rikkeipay: Configuring ChatClient bean
2026-08-19T12:28:18.963+07:00  INFO 21716 --- [rikkeipay] [    Test worker] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-08-19T12:28:20.356+07:00  INFO 21716 --- [rikkeipay] [    Test worker] c.rikkeipay.AsyncAuditAndSecurityTest    : Started AsyncAuditAndSecurityTest in 4.949 seconds (process running for 6.288)

# [MAIN HTTP THREAD] Bắt đầu thực hiện giao dịch chuyển tiền
2026-08-19T12:28:21.109+07:00  INFO 21716 --- [rikkeipay] [    Test worker] c.r.service.BankTransactionService       : Executing transfer on thread=Test worker: TransferRequest[senderAccountId=ACC-123, receiverAccountNumber=987654321, bankCode=VCB, amount=100000, description=chuyển khoản test async]
2026-08-19T12:28:21.116+07:00  INFO 21716 --- [rikkeipay] [    Test worker] c.r.service.BankTransactionService       : Core Banking: Transferred 100000 to account 987654321 (VCB) from ACC-123. New balance: 9900000.00 VND

# [ASYNC THREAD] AuditLog bắt đầu chạy bất đồng bộ trên thread rikkeipay-audit-1
2026-08-19T12:28:21.123+07:00  INFO 21716 --- [rikkeipay] [kkeipay-audit-1] com.rikkeipay.service.AuditLogService    : Audit log starting for transactionId=TX-FFF30925 on thread=rikkeipay-audit-1

# [SECURITY PROPAGATION CHECK] Đọc được user=demo-user từ SecurityContextHolder trong thread bất đồng bộ
2026-08-19T12:28:22.127+07:00  INFO 21716 --- [rikkeipay] [kkeipay-audit-1] com.rikkeipay.service.AuditLogService    : Audit log: transactionId=TX-FFF30925, user=demo-user, receiver=987654321, amount=100000, timestamp=2026-08-19T12:28:22.127608200, thread=rikkeipay-audit-1
2026-08-19T12:28:22.127+07:00  INFO 21716 --- [rikkeipay] [kkeipay-audit-1] com.rikkeipay.service.AuditLogService    : Audit log successfully written for transactionId=TX-FFF30925
