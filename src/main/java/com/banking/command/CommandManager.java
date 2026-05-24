package com.banking.command;

import com.banking.model.Account;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;

@Component
public class CommandManager {

    private final Deque<TransactionCommand> history = new ArrayDeque<>();

    public void deposit(Account account, double amount, String description) {
        run(new DepositCommand(account, amount, description));
    }

    public void withdraw(Account account, double amount, String description) {
        run(new WithdrawCommand(account, amount, description));
    }

    public void transfer(Account from, Account to, double amount) {
        run(new TransferCommand(from, to, amount));
    }

    public String undo() {
        if (history.isEmpty()) return "Nothing to undo.";
        TransactionCommand last = history.pop();
        last.undo();
        return "Undone: " + last.getDescription();
    }

    public boolean hasHistory() { return !history.isEmpty(); }

    private void run(TransactionCommand command) {
        command.execute();
        history.push(command);
    }
}
