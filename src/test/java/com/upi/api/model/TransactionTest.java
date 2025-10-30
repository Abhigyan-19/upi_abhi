package com.upi.api.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionTest {

    @Test
    void testGettersSettersAndConstructor() {
        Account from = new Account();
        from.setUpiId("alice_upi");

        Account to = new Account();
        to.setUpiId("bob_upi");

        BigDecimal amount = new BigDecimal("150.50");

        Transaction tx = new Transaction(from, to, amount, "test-ref", "SUCCESS");

        // timestamp auto created
        assertThat(tx.getTimestamp()).isNotNull();

        // verify fields
        assertThat(tx.getFromAccount()).isEqualTo(from);
        assertThat(tx.getToAccount()).isEqualTo(to);
        assertThat(tx.getAmount()).isEqualByComparingTo(amount);
        assertThat(tx.getReference()).isEqualTo("test-ref");
        assertThat(tx.getStatus()).isEqualTo("SUCCESS");

        // setters
        Instant now = Instant.now();
        tx.setTimestamp(now);
        tx.setReference("updated-ref");
        tx.setStatus("FAILED");

        assertThat(tx.getTimestamp()).isEqualTo(now);
        assertThat(tx.getReference()).isEqualTo("updated-ref");
        assertThat(tx.getStatus()).isEqualTo("FAILED");
    }

    @Test
    void testEqualsAndHashCode() {
        Transaction tx1 = new Transaction();
        Transaction tx2 = new Transaction();

        tx1.setId(10L);
        tx2.setId(10L);

        assertThat(tx1).isEqualTo(tx2);
        assertThat(tx1.hashCode()).isEqualTo(tx2.hashCode());

        tx2.setId(20L);
        assertThat(tx1).isNotEqualTo(tx2);
    }

    @Test
    void testAllFieldsSetIndividually() {
        Transaction tx = new Transaction();
        tx.setId(1L);
        tx.setTimestamp(Instant.EPOCH);

        Account a = new Account();
        Account b = new Account();
        tx.setFromAccount(a);
        tx.setToAccount(b);

        tx.setAmount(new BigDecimal("10.00"));
        tx.setReference("ABC");
        tx.setStatus("PENDING");

        assertThat(tx.getId()).isEqualTo(1L);
        assertThat(tx.getTimestamp()).isEqualTo(Instant.EPOCH);
        assertThat(tx.getFromAccount()).isEqualTo(a);
        assertThat(tx.getToAccount()).isEqualTo(b);
        assertThat(tx.getAmount()).isEqualByComparingTo("10.00");
        assertThat(tx.getReference()).isEqualTo("ABC");
        assertThat(tx.getStatus()).isEqualTo("PENDING");
    }
}
