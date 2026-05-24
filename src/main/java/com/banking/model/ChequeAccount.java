package com.banking.model;

import com.banking.strategy.InterestStrategy;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CHEQUE")
public class ChequeAccount extends Account {

    public ChequeAccount() {}

    public ChequeAccount(String accountNumber, String ownerName, double initialDeposit, InterestStrategy strategy) {
        super(accountNumber, ownerName, initialDeposit, strategy);
    }

    @Override
    public String getAccountType() { return "Cheque Account"; }
}
