package com.upi.api.service;

import com.upi.api.exception.InsufficientBalanceException;
import com.upi.api.model.Account;
import com.upi.api.model.User;
import com.upi.api.repository.AccountRepository;
import com.upi.api.repository.TransactionRepository;
import com.upi.api.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({TransactionService.class})
class TransactionServiceTest {

    @Autowired AccountRepository accountRepo;
    @Autowired TransactionRepository txRepo;
    @Autowired UserRepository userRepo;
    @Autowired TransactionService txService;

    Account a1;
    Account a2;

    @BeforeEach
    void setUp() {
        // ✅ Create & save users first
        User u1 = new User("u1", "password1");
        User u2 = new User("u2", "password2");

        u1 = userRepo.save(u1);
        u2 = userRepo.save(u2);

        // ✅ Now create accounts linked to persisted users
        a1 = new Account("u1", new BigDecimal("500.00"), u1);
        a2 = new Account("u2", new BigDecimal("200.00"), u2);

        a1 = accountRepo.save(a1);
        a2 = accountRepo.save(a2);
    }

    @Test
    void successfulTransfer() {
        var tx = txService.makeTransfer("u1","u2", new BigDecimal("100.00"), "ref1");

        assertEquals("SUCCESS", tx.getStatus());

        var updatedFrom = accountRepo.findByUpiId("u1").get();
        var updatedTo = accountRepo.findByUpiId("u2").get();

        assertEquals(new BigDecimal("400.00"), updatedFrom.getBalance());
        assertEquals(new BigDecimal("300.00"), updatedTo.getBalance());
    }

    @Test
    void insufficientBalanceThrowsAndRecordsFailed() {
        assertThrows(InsufficientBalanceException.class,
                () -> txService.makeTransfer("u2","u1", new BigDecimal("500.00"), "ref2")
        );

        assertEquals(new BigDecimal("200.00"),
                accountRepo.findByUpiId("u2").get().getBalance());
    }
}
