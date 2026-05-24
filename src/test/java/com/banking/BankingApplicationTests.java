package com.banking;

import com.banking.factory.AccountFactory;
import com.banking.service.BankingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BankingApplicationTests {

    @Autowired
    private BankingService bankingService;

    @Test
    void contextLoads() {
        assertNotNull(bankingService);
    }

    @Test
    void createAccountAndDeposit() {
        var account = bankingService.createAccount("Test User", 1000.00, AccountFactory.AccountType.CHEQUE);
        assertNotNull(account.accountNumber());
        assertEquals(1000.00, account.balance());

        var updated = bankingService.deposit(account.accountNumber(), 500.00, "Test deposit");
        assertEquals(1500.00, updated.balance());
    }

    @Test
    void savingsAccountMinimumBalanceEnforced() {
        var account = bankingService.createAccount("Test Saver", 200.00, AccountFactory.AccountType.SAVINGS);

        // This should throw — would leave balance below R100 minimum
        assertThrows(IllegalStateException.class, () ->
                bankingService.withdraw(account.accountNumber(), 150.00, "Too much")
        );
    }

    @Test
    void undoRevertsLastTransaction() {
        var account = bankingService.createAccount("Undo Tester", 1000.00, AccountFactory.AccountType.CHEQUE);
        bankingService.deposit(account.accountNumber(), 300.00, "To be undone");

        var afterDeposit = bankingService.getAccount(account.accountNumber());
        assertEquals(1300.00, afterDeposit.balance());

        bankingService.undoLastTransaction();

        var afterUndo = bankingService.getAccount(account.accountNumber());
        assertEquals(1000.00, afterUndo.balance());
    }
}
