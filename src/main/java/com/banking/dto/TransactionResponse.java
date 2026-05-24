package com.banking.dto;

import com.banking.model.Transaction;

import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        Transaction.TransactionType type,
        double amount,
        double balanceAfter,
        String description,
        LocalDateTime timestamp
) {
    public static TransactionResponse from(Transaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getType(),
                tx.getAmount(),
                tx.getBalanceAfter(),
                tx.getDescription(),
                tx.getTimestamp()
        );
    }
}
