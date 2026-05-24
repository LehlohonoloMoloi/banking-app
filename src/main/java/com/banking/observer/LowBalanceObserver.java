package com.banking.observer;

import com.banking.model.Account;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LowBalanceObserver implements AccountObserver {

    private static final double THRESHOLD = 500.00;

    @Override
    public void onBalanceChanged(Account account) {
        if (account.getBalance() < THRESHOLD) {
            log.warn("LOW BALANCE ALERT: {} ({}) — balance is R{} (below R{} threshold)",
                    account.getOwnerName(),
                    account.getAccountNumber(),
                    String.format("%.2f", account.getBalance()),
                    String.format("%.2f", THRESHOLD));
        }
    }
}
