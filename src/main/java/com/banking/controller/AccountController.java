package com.banking.controller;

import com.banking.dto.AccountResponse;
import com.banking.dto.Requests;
import com.banking.service.BankingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final BankingService bankingService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody Requests.CreateAccountRequest request) {
        AccountResponse response = bankingService.createAccount(
                request.ownerName(),
                request.initialDeposit(),
                request.accountType()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(bankingService.getAllAccounts());
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(bankingService.getAccount(accountNumber));
    }

    @PostMapping("/{accountNumber}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable String accountNumber,
            @Valid @RequestBody Requests.TransactionRequest request
    ) {
        return ResponseEntity.ok(bankingService.deposit(accountNumber, request.amount(), request.description()));
    }

    @PostMapping("/{accountNumber}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable String accountNumber,
            @Valid @RequestBody Requests.TransactionRequest request
    ) {
        return ResponseEntity.ok(bankingService.withdraw(accountNumber, request.amount(), request.description()));
    }

    @PostMapping("/{accountNumber}/transfer")
    public ResponseEntity<Map<String, String>> transfer(
            @PathVariable String accountNumber,
            @Valid @RequestBody Requests.TransferRequest request
    ) {
        String result = bankingService.transfer(accountNumber, request.toAccountNumber(), request.amount());
        return ResponseEntity.ok(Map.of("message", result));
    }

    @GetMapping("/{accountNumber}/summary")
    public ResponseEntity<Map<String, Object>> getSummary(@PathVariable String accountNumber) {
        return ResponseEntity.ok(bankingService.getTransactionSummary(accountNumber));
    }

    @PostMapping("/undo")
    public ResponseEntity<Map<String, String>> undo() {
        return ResponseEntity.ok(Map.of("message", bankingService.undoLastTransaction()));
    }

    @PostMapping("/apply-interest")
    public ResponseEntity<Map<String, String>> applyInterest() {
        return ResponseEntity.ok(Map.of("message", bankingService.applyInterestToAll()));
    }
}
