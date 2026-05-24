package com.banking.dto;

import com.banking.model.Account;
import com.banking.model.Transaction;

import java.time.LocalDateTime;
import java.util.List;

public record AccountResponse(
        Long id,
        String accountNumber,
        String ownerName,
        String accountType,
        double balance,
        List<TransactionResponse> transactions
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getOwnerName(),
                account.getAccountType(),
                account.getBalance(),
                account.getTransactions().stream().map(TransactionResponse::from).toList()
        );
    }
}
