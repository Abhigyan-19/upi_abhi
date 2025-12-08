package com.upi.api.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void testTransactionFields() {
        Account a1 = new Account();
        Account a2 = new Account();
        Transaction t = new Transaction();

        t.setId(5L);
        t.setAmount(new BigDecimal("50"));
        t.setReference("ref123");
        t.setFromAccount(a1);
        t.setToAccount(a2);
        t.setStatus("SUCCESS");

        assertEquals(5L, t.getId());
        assertEquals(new BigDecimal("50"), t.getAmount());
        assertEquals("ref123", t.getReference());
        assertEquals(a1, t.getFromAccount());
        assertEquals(a2, t.getToAccount());
        assertEquals("SUCCESS", t.getStatus());
    }

    @Test
    void testEquals() {
        Transaction t1 = new Transaction();
        Transaction t2 = new Transaction();

        t1.setId(7L);
        t2.setId(7L);

        assertEquals(t1, t2);
    }
}
