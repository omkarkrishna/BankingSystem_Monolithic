package com.bankingsystem.controller;

import com.bankingsystem.model.*;
import com.bankingsystem.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    // Constructor injection
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // ---------- CREATE ACCOUNT ----------
    @PostMapping
    public ResponseEntity<Account> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        Account created = accountService.createAccount(request.getHolderName());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // ---------- GET ACCOUNT DETAILS ----------
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccount(@PathVariable String accountNumber) {
        Account account = accountService.getAccountByAccountNumber(accountNumber);
        return ResponseEntity.ok(account);
    }

    // ---------- DEPOSIT ----------
    @PutMapping("/{accountNumber}/deposit")
    public ResponseEntity<Account> deposit(@PathVariable String accountNumber,
                                           @Valid @RequestBody AmountRequest request) {
        Account updated = accountService.deposit(accountNumber, request.getAmount());
        return ResponseEntity.ok(updated);
    }

    // ---------- WITHDRAW ----------
    @PutMapping("/{accountNumber}/withdraw")
    public ResponseEntity<Account> withdraw(@PathVariable String accountNumber,
                                            @Valid @RequestBody AmountRequest request) {
        Account updated = accountService.withdraw(accountNumber, request.getAmount());
        return ResponseEntity.ok(updated);
    }

    // ---------- TRANSFER ----------
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest request) {
        accountService.transfer(
                request.getSourceAccountNumber(),
                request.getDestinationAccountNumber(),
                request.getAmount()
        );
        return ResponseEntity.ok("Transfer successful");
    }

    // ---------- GET ALL TRANSACTIONS FOR ACCOUNT ----------
    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String accountNumber) {
        List<Transaction> transactions = accountService.getTransactionsForAccount(accountNumber);
        return ResponseEntity.ok(transactions);
    }
}
