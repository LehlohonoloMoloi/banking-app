package com.banking.model;

import com.banking.observer.AccountObserver;
import com.banking.strategy.InterestStrategy;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
@Table(name = "accounts")
@DiscriminatorColumn(name = "account_type")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String accountNumber;

    @Column(nullable = false)
    private String ownerName;

    @Column(nullable = false)
    private double balance;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @OrderBy("timestamp ASC")
    private List<Transaction> transactions = new ArrayList<>();

    @Transient
    private final List<AccountObserver> observers = new ArrayList<>();

    @Transient
    private InterestStrategy interestStrategy;

    protected Account(String accountNumber, String ownerName, double initialDeposit, InterestStrategy interestStrategy) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialDeposit;
        this.interestStrategy = interestStrategy;
    }

    public Transaction deposit(double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        balance += amount;
        Transaction tx = new Transaction(Transaction.TransactionType.DEPOSIT, amount, balance, description, this);
        transactions.add(tx);
        notifyObservers();
        return tx;
    }

    public Transaction withdraw(double amount, String description) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive.");
        if (amount > balance) throw new IllegalStateException("Insufficient funds.");
        validateWithdrawal(amount);
        balance -= amount;
        Transaction tx = new Transaction(Transaction.TransactionType.WITHDRAWAL, amount, balance, description, this);
        transactions.add(tx);
        notifyObservers();
        return tx;
    }

    protected void validateWithdrawal(double amount) {}

    public double applyInterest() {
        if (interestStrategy == null) return 0;
        double interest = interestStrategy.calculateInterest(balance);
        if (interest > 0) {
            deposit(interest, "Interest applied (" + interestStrategy.getDescription() + ")");
        }
        return interest;
    }

    public void addObserver(AccountObserver observer) { observers.add(observer); }
    public void removeObserver(AccountObserver observer) { observers.remove(observer); }

    private void notifyObservers() {
        observers.forEach(o -> o.onBalanceChanged(this));
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public abstract String getAccountType();
}
