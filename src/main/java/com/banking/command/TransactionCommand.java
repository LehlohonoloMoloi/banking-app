package com.banking.command;

public interface TransactionCommand {
    void execute();
    void undo();
    String getDescription();
}
