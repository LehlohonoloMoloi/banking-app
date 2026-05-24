package com.banking.factory;

import com.banking.model.Account;
import com.banking.model.ChequeAccount;
import com.banking.model.SavingsAccount;
import com.banking.observer.LowBalanceObserver;
import com.banking.observer.TransactionLoggerObserver;
import com.banking.strategy.InterestStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AccountFactory {

    public enum AccountType { CHEQUE, SAVINGS, PREMIUM_SAVINGS }

    private final InterestStrategy noInterest;
    private final InterestStrategy standardInterest;
    private final InterestStrategy premiumInterest;
    private final LowBalanceObserver lowBalanceObserver;
    private final TransactionLoggerObserver loggerObserver;

    private static final AtomicInteger counter = new AtomicInteger(1000);

    public AccountFactory(
            @Qualifier("noInterest")      InterestStrategy noInterest,
            @Qualifier("standardInterest") InterestStrategy standardInterest,
            @Qualifier("premiumInterest")  InterestStrategy premiumInterest,
            LowBalanceObserver lowBalanceObserver,
            TransactionLoggerObserver loggerObserver
    ) {
        this.noInterest = noInterest;
        this.standardInterest = standardInterest;
        this.premiumInterest = premiumInterest;
        this.lowBalanceObserver = lowBalanceObserver;
        this.loggerObserver = loggerObserver;
    }

    public Account create(String ownerName, double initialDeposit, AccountType type) {
        String accNumber = generateNumber(type);

        Account account = switch (type) {
            case CHEQUE          -> new ChequeAccount(accNumber, ownerName, initialDeposit, noInterest);
            case SAVINGS         -> new SavingsAccount(accNumber, ownerName, initialDeposit, standardInterest);
            case PREMIUM_SAVINGS -> new SavingsAccount(accNumber, ownerName, initialDeposit, premiumInterest);
        };

        account.addObserver(lowBalanceObserver);
        account.addObserver(loggerObserver);

        return account;
    }

    private static String generateNumber(AccountType type) {
        String prefix = switch (type) {
            case CHEQUE          -> "CHQ";
            case SAVINGS         -> "SAV";
            case PREMIUM_SAVINGS -> "PRM";
        };
        return prefix + "-" + counter.getAndIncrement();
    }
}
