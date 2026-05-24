package com.banking.config;

import com.banking.factory.AccountFactory;
import com.banking.service.BankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final BankingService bankingService;

    @Override
    public void run(String... args) {
        log.info("Seeding demo accounts...");

        var sire  = bankingService.createAccount("Sire",  5_000.00, AccountFactory.AccountType.CHEQUE);
        var alice = bankingService.createAccount("Alice", 12_000.00, AccountFactory.AccountType.PREMIUM_SAVINGS);
        var bob   = bankingService.createAccount("Bob",   800.00,   AccountFactory.AccountType.SAVINGS);

        // Seed some transactions so the history isn't empty
        bankingService.deposit(sire.accountNumber(),  2_000.00, "Salary");
        bankingService.withdraw(bob.accountNumber(),    200.00, "Groceries");
        bankingService.transfer(alice.accountNumber(), sire.accountNumber(), 500.00);

        log.info("Demo data ready:");
        log.info("  {} — Cheque Account  (R{})", sire.accountNumber(),  sire.balance());
        log.info("  {} — Premium Savings (R{})", alice.accountNumber(), alice.balance());
        log.info("  {} — Savings Account (R{})", bob.accountNumber(),   bob.balance());
    }
}
