package com.ujnc.banking.dto;

import com.ujnc.banking.model.Account;
import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        String accountNumber,
        String customerName,
        BigDecimal balance,
        String currency,
        String status,
        Instant createdAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getAccountNumber(),
                account.getCustomerName(), account.getBalance(), account.getCurrency(),
                account.getStatus(), account.getCreatedAt());
    }
}
