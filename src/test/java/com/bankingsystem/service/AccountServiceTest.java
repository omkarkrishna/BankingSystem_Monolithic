package com.bankingsystem.service;

import com.bankingsystem.exception.AccountNotFoundException;
import com.bankingsystem.exception.InsufficientBalanceException;
import com.bankingsystem.exception.InvalidAmountException;
import com.bankingsystem.model.Account;
import com.bankingsystem.model.Transaction;
import com.bankingsystem.repository.AccountRepository;
import com.bankingsystem.repository.TransactionRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    private Account sampleAccount;

    @BeforeEach
    void setup() {
        sampleAccount = new Account();
        sampleAccount.setId("1");
        sampleAccount.setAccountNumber("RAV1234");
        sampleAccount.setHolderName("Ravi");
        sampleAccount.setBalance(1000.0);
        sampleAccount.setStatus("ACTIVE");
        sampleAccount.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateAccount_Success() {
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account created = accountService.createAccount("Ravi Kumar");

        Assertions.assertNotNull(created);
        Assertions.assertEquals("Ravi Kumar", created.getHolderName());
        Assertions.assertEquals(0.0, created.getBalance());

        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void testCreateAccount_EmptyName_ThrowsException() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("   "));
    }

    @Test
    void testGetAccountByAccountNumber_Found() {
        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(sampleAccount));

        Account result = accountService.getAccountByAccountNumber("RAV1234");

        Assertions.assertNotNull(result);
        Assertions.assertEquals("RAV1234", result.getAccountNumber());
    }

    @Test
    void testGetAccountByAccountNumber_NotFound_ThrowsException() {
        when(accountRepository.findByAccountNumber("ABC9999"))
                .thenReturn(Optional.empty());

        Assertions.assertThrows(AccountNotFoundException.class,
                () -> accountService.getAccountByAccountNumber("ABC9999"));
    }

    @Test
    void testDeposit_Success() {
        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(sampleAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account updated = accountService.deposit("RAV1234", 500.0);

        Assertions.assertEquals(1500.0, updated.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testDeposit_InvalidAmount_ThrowsException() {
        Assertions.assertThrows(InvalidAmountException.class,
                () -> accountService.deposit("RAV1234", 0.0));
    }

    @Test
    void testWithdraw_Success() {
        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(sampleAccount));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Account updated = accountService.withdraw("RAV1234", 400.0);

        Assertions.assertEquals(600.0, updated.getBalance());
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testWithdraw_InsufficientBalance_ThrowsException() {
        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(sampleAccount));

        Assertions.assertThrows(InsufficientBalanceException.class,
                () -> accountService.withdraw("RAV1234", 5000.0));
    }

    @Test
    void testTransfer_Success() {
        Account destination = new Account();
        destination.setId("2");
        destination.setAccountNumber("RAM5678");
        destination.setHolderName("Ram");
        destination.setBalance(200.0);
        destination.setStatus("ACTIVE");
        destination.setCreatedAt(LocalDateTime.now());

        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(sampleAccount));
        when(accountRepository.findByAccountNumber("RAM5678"))
                .thenReturn(Optional.of(destination));

        accountService.transfer("RAV1234", "RAM5678", 300.0);

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository, atLeast(2)).save(accountCaptor.capture());

        Account saved1 = accountCaptor.getAllValues().get(0);
        Account saved2 = accountCaptor.getAllValues().get(1);

        boolean case1 = (saved1.getBalance() == 700.0 && saved2.getBalance() == 500.0);
        boolean case2 = (saved1.getBalance() == 500.0 && saved2.getBalance() == 700.0);

        Assertions.assertTrue(case1 || case2);

        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testTransfer_SameSourceAndDestination_ThrowsException() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer("RAV1234", "RAV1234", 100.0));
    }

    @Test
    void testTransfer_InsufficientBalance_ThrowsException() {
        when(accountRepository.findByAccountNumber("RAV1234"))
                .thenReturn(Optional.of(sampleAccount));
        when(accountRepository.findByAccountNumber("RAM5678"))
                .thenReturn(Optional.of(new Account()));

        Assertions.assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer("RAV1234", "RAM5678", 5000.0));
    }
}
