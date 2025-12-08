package com.upi.api.service;

import com.upi.api.dto.TransactionResponse;
import com.upi.api.exception.AccountNotFoundException;
import com.upi.api.exception.InsufficientBalanceException;
import com.upi.api.model.Account;
import com.upi.api.model.Transaction;
import com.upi.api.repository.AccountRepository;
import com.upi.api.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TransactionServiceTest {

    private AccountRepository accountRepo;
    private TransactionRepository transactionRepo;
    private TransactionService service;

    @BeforeEach
    void setup() {
        accountRepo = mock(AccountRepository.class);
        transactionRepo = mock(TransactionRepository.class);
        service = new TransactionService(accountRepo, transactionRepo);
    }

    // ------------------------------------------------------------
    // 1. Cover branch: amount <= 0 (IllegalArgumentException)
    // ------------------------------------------------------------
    @Test
    void test_makeTransfer_negativeAmount() {
        assertThrows(IllegalArgumentException.class, () ->
                service.makeTransfer("a", "b", BigDecimal.ZERO, "ref"));
    }

    // ------------------------------------------------------------
    // 2. Cover branch: sender account NOT found
    // ------------------------------------------------------------
    @Test
    void test_makeTransfer_senderNotFound() {
        when(accountRepo.findByUpiId("from")).thenReturn(Optional.empty());
        assertThrows(AccountNotFoundException.class, () ->
                service.makeTransfer("from", "to", BigDecimal.TEN, "ref"));
    }

    // ------------------------------------------------------------
    // 3. Cover branch: recv account NOT found
    // ------------------------------------------------------------
    @Test
    void test_makeTransfer_receiverNotFound() {
        Account from = new Account();
        from.setUpiId("from");
        from.setBalance(BigDecimal.TEN);

        when(accountRepo.findByUpiId("from")).thenReturn(Optional.of(from));
        when(accountRepo.findByUpiId("to")).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () ->
                service.makeTransfer("from", "to", BigDecimal.ONE, "ref"));
    }

    // ------------------------------------------------------------
    // 4. Cover branch: insufficient balance (line 27 true branch)
    // ------------------------------------------------------------
    @Test
    void test_makeTransfer_insufficientBalance() {
        Account from = new Account();
        from.setUpiId("from");
        from.setBalance(BigDecimal.ONE); // insufficient

        Account to = new Account();
        to.setUpiId("to");
        to.setBalance(BigDecimal.ZERO);

        when(accountRepo.findByUpiId("from")).thenReturn(Optional.of(from));
        when(accountRepo.findByUpiId("to")).thenReturn(Optional.of(to));

        assertThrows(InsufficientBalanceException.class, () ->
                service.makeTransfer("from", "to", BigDecimal.TEN, "ref"));

        verify(transactionRepo, times(1)).save(any(Transaction.class)); // failed t saved
    }

    // ------------------------------------------------------------
    // 5. Cover branch: SUCCESS path (line 27 false branch)
    // ------------------------------------------------------------
    @Test
void test_makeTransfer_success() {
    Account from = new Account();
    from.setUpiId("from");
    from.setBalance(new BigDecimal("100"));

    Account to = new Account();
    to.setUpiId("to");
    to.setBalance(new BigDecimal("50"));

    when(accountRepo.findByUpiId("from")).thenReturn(Optional.of(from));
    when(accountRepo.findByUpiId("to")).thenReturn(Optional.of(to));

    when(transactionRepo.save(any(Transaction.class))).thenAnswer(invocation -> {
        Transaction t = invocation.getArgument(0);
        t.setId(99L);
        return t;
    });

    Transaction t = service.makeTransfer("from", "to", BigDecimal.TEN, "ref");

    // validate transaction
    assertEquals(99L, t.getId());
    assertEquals("SUCCESS", t.getStatus());

    // verify saves
    verify(accountRepo, atLeastOnce()).save(from);
    verify(accountRepo, atLeastOnce()).save(to);

    // total save calls = 2
    verify(accountRepo, times(2)).save(any(Account.class));

    // transaction saved exactly once
    verify(transactionRepo, times(1)).save(any(Transaction.class));
}

    // ------------------------------------------------------------
    // 6. historyFor() : null fromAccount branch (line 53)
    // ------------------------------------------------------------
    @Test
    void test_historyFor_nullFromAccount() {
        Account acc = new Account();
        acc.setUpiId("u");

        Transaction t = new Transaction();
        t.setId(1L);
        t.setTimestamp(Instant.now());
        t.setFromAccount(null);         // hit null branch
        t.setToAccount(acc);
        t.setAmount(BigDecimal.ONE);
        t.setStatus("S");
        t.setReference("r");

        when(accountRepo.findByUpiId("u")).thenReturn(Optional.of(acc));
        when(transactionRepo.findByFromAccountOrToAccountOrderByTimestampDesc(acc, acc))
                .thenReturn(List.of(t));

        List<TransactionResponse> list = service.historyFor("u");

        assertEquals(1, list.size());
        assertNull(list.get(0).fromUpi());   // branch covered
    }

    // ------------------------------------------------------------
    // 7. historyFor() : null toAccount branch (line 54)
    // ------------------------------------------------------------
    @Test
    void test_historyFor_nullToAccount() {
        Account acc = new Account();
        acc.setUpiId("u");

        Transaction t = new Transaction();
        t.setId(1L);
        t.setTimestamp(Instant.now());
        t.setFromAccount(acc);
        t.setToAccount(null);          // hit null branch
        t.setAmount(BigDecimal.ONE);
        t.setStatus("S");
        t.setReference("r");

        when(accountRepo.findByUpiId("u")).thenReturn(Optional.of(acc));
        when(transactionRepo.findByFromAccountOrToAccountOrderByTimestampDesc(acc, acc))
                .thenReturn(List.of(t));

        List<TransactionResponse> list = service.historyFor("u");

        assertEquals(1, list.size());
        assertNull(list.get(0).toUpi());     
    }
}
