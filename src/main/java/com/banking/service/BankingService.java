package com.banking.service;

import com.banking.command.CommandManager;
import com.banking.dto.AccountResponse;
import com.banking.factory.AccountFactory;
import com.banking.model.Account;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BankingService {

    private final AccountRepository accountRepository;
    private final AccountFactory accountFactory;
    private final CommandManager commandManager;

    @Transactional
    public AccountResponse createAccount(String ownerName, double initialDeposit, AccountFactory.AccountType type) {
        Account account = accountFactory.create(ownerName, initialDeposit, type);
        accountRepository.save(account);
        return AccountResponse.from(account);
    }

    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountResponse::from)
                .toList();
    }

    public AccountResponse getAccount(String accountNumber) {
        return AccountResponse.from(findOrThrow(accountNumber));
    }

    @Transactional
    public AccountResponse deposit(String accountNumber, double amount, String description) {
        Account account = findOrThrow(accountNumber);
        commandManager.deposit(account, amount, description);
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse withdraw(String accountNumber, double amount, String description) {
        Account account = findOrThrow(accountNumber);
        commandManager.withdraw(account, amount, description);
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional
    public String transfer(String fromNumber, String toNumber, double amount) {
        Account from = findOrThrow(fromNumber);
        Account to   = findOrThrow(toNumber);
        commandManager.transfer(from, to, amount);
        accountRepository.save(from);
        accountRepository.save(to);
        return String.format("Transferred R%.2f from %s to %s", amount, fromNumber, toNumber);
    }

    @Transactional
    public String undoLastTransaction() {
        return commandManager.undo();
    }

    @Transactional
    public String applyInterestToAll() {
        List<Account> accounts = accountRepository.findAll();
        double totalApplied = accounts.stream()
                .mapToDouble(Account::applyInterest)
                .sum();
        accountRepository.saveAll(accounts);
        return String.format("Interest applied to %d accounts. Total paid out: R%.2f",
                accounts.size(), totalApplied);
    }

    public Map<String, Object> getTransactionSummary(String accountNumber) {
        Account account = findOrThrow(accountNumber);

        var grouped = account.getTransactions().stream()
                .collect(Collectors.groupingBy(
                        tx -> tx.getType().name(),
                        Collectors.summarizingDouble(tx -> tx.getAmount())
                ));

        return Map.of(
                "accountNumber", accountNumber,
                "currentBalance", account.getBalance(),
                "totalTransactions", account.getTransactions().size(),
                "summary", grouped
        );
    }

    private Account findOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new NoSuchElementException("Account not found: " + accountNumber));
    }
}
