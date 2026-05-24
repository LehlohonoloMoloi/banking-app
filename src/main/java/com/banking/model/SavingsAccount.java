package com.banking.model;

import com.banking.strategy.InterestStrategy;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 100.00;

    public SavingsAccount() {}

    public SavingsAccount(String accountNumber, String ownerName, double initialDeposit, InterestStrategy strategy) {
        super(accountNumber, ownerName, initialDeposit, strategy);
    }

    @Override
    protected void validateWithdrawal(double amount) {
        if ((getBalance() - amount) < MINIMUM_BALANCE) {
            throw new IllegalStateException(
                    String.format("Savings accounts must maintain a minimum balance of R%.2f.", MINIMUM_BALANCE)
            );
        }
    }

    @Override
    public String getAccountType() { return "Savings Account"; }
}
