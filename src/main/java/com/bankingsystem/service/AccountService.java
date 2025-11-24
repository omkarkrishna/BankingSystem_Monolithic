package com.bankingsystem.service;

import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.exception.InsufficientBalanceException;
import com.bankingsystem.exception.InvalidAmountException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    // ---------- CREATE ACCOUNT ----------
    public Account createAccount(String holderName) {
        log.info("Request to create account for holderName={}", holderName);

        if (holderName == null || holderName.trim().isEmpty()) {
            log.warn("Attempt to create account with empty holder name");
            throw new IllegalArgumentException("Holder name cannot be empty");
        }

        Account account = new Account();
        String accountNumber = generateAccountNumber(holderName);

        account.setAccountNumber(accountNumber);
        account.setHolderName(holderName.trim());
        account.setBalance(0.0);
        account.setStatus("ACTIVE");
        account.setCreatedAt(LocalDateTime.now());

        Account saved = accountRepository.save(account);
        log.info("Account created successfully, accountNumber={}", saved.getAccountNumber());
        return saved;
    }

    // ---------- GET ACCOUNT ----------
    public Account getAccountByAccountNumber(String accountNumber) {
        log.info("Fetching account details for accountNumber={}", accountNumber);

        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    log.warn("Account not found with accountNumber={}", accountNumber);
                    return new AccountNotFoundException("Account Not Found With Number:" + accountNumber);
                });
    }

    // ---------- DEPOSIT ----------
    public Account deposit(String accountNumber, Double amount) {
        log.info("Deposit request: accountNumber={}, amount={}", accountNumber, amount);

        if (amount == null || amount <= 0) {
            log.warn("Invalid deposit amount: {}", amount);
            throw new InvalidAmountException("Deposit Amount Must Be Greater Than 0");
        }

        Account account = getAccountByAccountNumber(accountNumber);

        double newBalance = account.getBalance() + amount;
        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = new Transaction(
                generateTransactionId(),
                "DEPOSIT",
                amount,
                accountNumber,
                null,
                "SUCCESS",
                LocalDateTime.now()
        );
        transactionRepository.save(transaction);

        log.info("Deposit successful: accountNumber={}, amount={}, newBalance={}",
                accountNumber, amount, newBalance);

        return account;
    }

    // ---------- WITHDRAW ----------
    public Account withdraw(String accountNumber, Double amount) {
        log.info("Withdraw request: accountNumber={}, amount={}", accountNumber, amount);

        if (amount == null || amount <= 0) {
            log.warn("Invalid withdraw amount: {}", amount);
            throw new InvalidAmountException("Withdrawal amount must be greater than 0");
        }

        Account account = getAccountByAccountNumber(accountNumber);

        if (account.getBalance() < amount) {
            log.warn("Insufficient balance for withdraw: accountNumber={}, balance={}, requested={}",
                    accountNumber, account.getBalance(), amount);
            throw new InsufficientBalanceException("Insufficient balance in account : " + accountNumber);
        }

        double newBalance = account.getBalance() - amount;
        account.setBalance(newBalance);
        accountRepository.save(account);

        Transaction transaction = new Transaction(
                generateTransactionId(),
                "WITHDRAW",
                amount,
                accountNumber,
                null,
                "SUCCESS",
                LocalDateTime.now()
        );
        transactionRepository.save(transaction);

        log.info("Withdraw successful: accountNumber={}, amount={}, newBalance={}",
                accountNumber, amount, newBalance);

        return account;
    }

    // ---------- TRANSFER ----------
    public void transfer(String sourceAccountNumber, String destinationAccountNumber, Double amount) {
        log.info("Transfer request: from={}, to={}, amount={}",
                sourceAccountNumber, destinationAccountNumber, amount);

        if (amount == null || amount <= 0) {
            log.warn("Invalid transfer amount: {}", amount);
            throw new InvalidAmountException("Transfer amount must be greater than 0");
        }
        if (sourceAccountNumber.equals(destinationAccountNumber)) {
            log.warn("Source and destination are same: {}", sourceAccountNumber);
            throw new IllegalArgumentException("Source and destination accounts cannot be same");
        }

        Account sourceAccount = getAccountByAccountNumber(sourceAccountNumber);
        Account destinationAccount = getAccountByAccountNumber(destinationAccountNumber);

        if (sourceAccount.getBalance() < amount) {
            log.warn("Insufficient balance for transfer: source={}, balance={}, requested={}",
                    sourceAccountNumber, sourceAccount.getBalance(), amount);
            throw new InsufficientBalanceException("Insufficient balance in source account" + sourceAccountNumber);
        }

        sourceAccount.setBalance(sourceAccount.getBalance() - amount);
        accountRepository.save(sourceAccount);

        destinationAccount.setBalance(destinationAccount.getBalance() + amount);
        accountRepository.save(destinationAccount);

        Transaction transaction = new Transaction(
                generateTransactionId(),
                "TRANSFER",
                amount,
                sourceAccountNumber,
                destinationAccountNumber,
                "SUCCESS",
                LocalDateTime.now()
        );
        transactionRepository.save(transaction);

        log.info("Transfer successful: from={}, to={}, amount={}",
                sourceAccountNumber, destinationAccountNumber, amount);
    }

    // ---------- GET TRANSACTIONS FOR ACCOUNT ----------
    public List<Transaction> getTransactionsForAccount(String accountNumber) {
        log.info("Fetching transactions for accountNumber={}", accountNumber);
        return transactionRepository.findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }

    // ---------- HELPERS ----------
    public String generateAccountNumber(String holderName) {
        String name = holderName.trim().toUpperCase();
        String prefix = name.length() >= 3 ? name.substring(0, 3) : name;
        int randomNumber = 1000 + new Random().nextInt(9000);

        return prefix + randomNumber;
    }

    public String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis();
    }
}
