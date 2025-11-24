package com.bankingsystem.controller;

import com.bankingsystem.model.Account;
import com.bankingsystem.model.AmountRequest;
import com.bankingsystem.model.CreateAccountRequest;
import com.bankingsystem.model.TransferRequest;
import com.bankingsystem.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AccountControllerTest {

    private MockMvc mockMvc;
    private AccountService accountService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {

        accountService = Mockito.mock(AccountService.class);
        AccountController controller = new AccountController(accountService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    // ---------- Create Account ----------
    @Test
    void testCreateAccount() throws Exception {
        Account acc = new Account();
        acc.setAccountNumber("RAV1234");
        acc.setHolderName("Ravi");
        acc.setBalance(0.0);
        acc.setStatus("ACTIVE");
        acc.setCreatedAt(LocalDateTime.now());

        Mockito.when(accountService.createAccount(any()))
                .thenReturn(acc);

        CreateAccountRequest req = new CreateAccountRequest("Ravi");

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("RAV1234"))
                .andExpect(jsonPath("$.holderName").value("Ravi"));
    }

    // ---------- Get Account ----------
    @Test
    void testGetAccount() throws Exception {
        Account acc = new Account();
        acc.setAccountNumber("RAV1234");
        acc.setHolderName("Ravi");
        acc.setBalance(1000.0);

        Mockito.when(accountService.getAccountByAccountNumber("RAV1234"))
                .thenReturn(acc);

        mockMvc.perform(get("/api/accounts/RAV1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holderName").value("Ravi"));
    }

    // ---------- Deposit ----------
    @Test
    void testDeposit() throws Exception {
        Account acc = new Account();
        acc.setAccountNumber("RAV1234");
        acc.setHolderName("Ravi");
        acc.setBalance(1500.0);

        Mockito.when(accountService.deposit(eq("RAV1234"), eq(500.0)))
                .thenReturn(acc);

        AmountRequest req = new AmountRequest(500.0);

        mockMvc.perform(put("/api/accounts/RAV1234/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500.0));
    }

    // ---------- Withdraw ----------
    @Test
    void testWithdraw() throws Exception {
        Account acc = new Account();
        acc.setAccountNumber("RAV1234");
        acc.setHolderName("Ravi");
        acc.setBalance(600.0);

        Mockito.when(accountService.withdraw(eq("RAV1234"), eq(400.0)))
                .thenReturn(acc);

        AmountRequest req = new AmountRequest(400.0);

        mockMvc.perform(put("/api/accounts/RAV1234/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(600.0));
    }

    // ---------- Transfer ----------
    @Test
    void testTransfer() throws Exception {
        TransferRequest req = new TransferRequest("RAV1234", "RAM5678", 300.0);

        mockMvc.perform(post("/api/accounts/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("Transfer successful"));
    }

    // ---------- Get Transactions ----------
    @Test
    void testGetTransactions() throws Exception {
        Mockito.when(accountService.getTransactionsForAccount("RAV1234"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/accounts/RAV1234/transactions"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
