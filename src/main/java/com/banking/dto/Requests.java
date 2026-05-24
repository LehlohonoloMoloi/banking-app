package com.banking.dto;

import com.banking.factory.AccountFactory;
import com.banking.model.Account;
import com.banking.model.Transaction;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.List;

public class Requests {

    public record CreateAccountRequest(
            @NotBlank(message = "Owner name is required")
            String ownerName,

            @Positive(message = "Initial deposit must be positive")
            double initialDeposit,

            @NotNull(message = "Account type is required")
            AccountFactory.AccountType accountType
    ) {}

    public record TransactionRequest(
            @Positive(message = "Amount must be positive")
            double amount,

            @NotBlank(message = "Description is required")
            String description
    ) {}

    public record TransferRequest(
            @NotBlank(message = "Target account number is required")
            String toAccountNumber,

            @Positive(message = "Amount must be positive")
            double amount
    ) {}
}

class Responses {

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
}
