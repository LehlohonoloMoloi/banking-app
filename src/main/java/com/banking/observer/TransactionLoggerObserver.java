package com.banking.observer;

import com.banking.model.Account;
import com.banking.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class TransactionLoggerObserver implements AccountObserver {

    @Override
    public void onBalanceChanged(Account account) {
        List<Transaction> txs = account.getTransactions();
        if (!txs.isEmpty()) {
            Transaction latest = txs.get(txs.size() - 1);
            log.info("TX [{}] {} | {} | R{} | balance: R{}",
                    account.getAccountNumber(),
                    latest.getType(),
                    latest.getDescription(),
                    String.format("%.2f", latest.getAmount()),
                    String.format("%.2f", latest.getBalanceAfter()));
        }
    }
}
