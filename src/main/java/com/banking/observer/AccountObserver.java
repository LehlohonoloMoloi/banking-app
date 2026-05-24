package com.banking.observer;

import com.banking.model.Account;

public interface AccountObserver {
    void onBalanceChanged(Account account);
}
