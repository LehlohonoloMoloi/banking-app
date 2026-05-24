package com.banking.command;

import com.banking.model.Account;

record DepositCommand(Account account, double amount, String description) implements TransactionCommand {
    @Override public void execute() { account.deposit(amount, description); }
    @Override public void undo()    { account.withdraw(amount, "UNDO: " + description); }
    @Override public String getDescription() {
        return String.format("Deposit R%.2f → %s", amount, account.getAccountNumber());
    }
}

record WithdrawCommand(Account account, double amount, String description) implements TransactionCommand {
    @Override public void execute() { account.withdraw(amount, description); }
    @Override public void undo()    { account.deposit(amount, "UNDO: " + description); }
    @Override public String getDescription() {
        return String.format("Withdraw R%.2f ← %s", amount, account.getAccountNumber());
    }
}

record TransferCommand(Account from, Account to, double amount) implements TransactionCommand {
    @Override public void execute() {
        from.withdraw(amount, "Transfer to "   + to.getAccountNumber());
        to.deposit(amount,   "Transfer from " + from.getAccountNumber());
    }
    @Override public void undo() {
        to.withdraw(amount,   "UNDO transfer to "   + to.getAccountNumber());
        from.deposit(amount,  "UNDO transfer from " + from.getAccountNumber());
    }
    @Override public String getDescription() {
        return String.format("Transfer R%.2f from %s → %s",
                amount, from.getAccountNumber(), to.getAccountNumber());
    }
}
