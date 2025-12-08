package com.upi.api.service;

import com.upi.api.dto.BalanceResponse;
import com.upi.api.exception.AccountNotFoundException;
import com.upi.api.model.Account;
import com.upi.api.model.User;
import com.upi.api.repository.AccountRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    @Test
    void getBalance_found_returnsBalanceResponse() {
        AccountRepository repo = mock(AccountRepository.class);
        AccountService svc = new AccountService(repo);

        var user = new User("bob", "pwd");
        var account = new Account("bob@upi", new BigDecimal("123.45"), user);
        when(repo.findByUpiId("bob@upi")).thenReturn(Optional.of(account));

        BalanceResponse resp = svc.getBalance("bob@upi");
        assertEquals("bob@upi", resp.upiId());
        assertEquals("123.45", resp.balance());
        verify(repo, times(1)).findByUpiId("bob@upi");
    }

    @Test
    void getBalance_notFound_throws() {
        AccountRepository repo = mock(AccountRepository.class);
        AccountService svc = new AccountService(repo);

        when(repo.findByUpiId("x")).thenReturn(Optional.empty());
        var ex = assertThrows(AccountNotFoundException.class, () -> svc.getBalance("x"));
        assertTrue(ex.getMessage().contains("account not found"));
        verify(repo, times(1)).findByUpiId("x");
    }

    @Test
    void findByUpi_found_returnsAccount() {
        AccountRepository repo = mock(AccountRepository.class);
        AccountService svc = new AccountService(repo);

        var acc = new Account("u@upi", new BigDecimal("10"), new User("u", "p"));
        when(repo.findByUpiId("u@upi")).thenReturn(Optional.of(acc));

        Account found = svc.findByUpi("u@upi");
        assertSame(acc, found);
    }

    @Test
    void findByUpi_notFound_throws() {
        AccountRepository repo = mock(AccountRepository.class);
        AccountService svc = new AccountService(repo);

        when(repo.findByUpiId("no")).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () -> svc.findByUpi("no"));
    }
}
