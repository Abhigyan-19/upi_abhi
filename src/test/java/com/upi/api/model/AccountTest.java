package com.upi.api.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTest {

    @Test
    void constructorAndGettersSetters() {
        User user = new User("alice", "pwd");
        Account acc = new Account("alice@upi", new BigDecimal("500"), user);

        // constructor
        assertThat(acc.getUpiId()).isEqualTo("alice@upi");
        assertThat(acc.getBalance()).isEqualTo(new BigDecimal("500"));
        assertThat(acc.getOwner()).isEqualTo(user);

        // setters & getters
        acc.setId(10L);
        acc.setUpiId("alice_new@upi");
        acc.setBalance(new BigDecimal("999"));
        User user2 = new User("bob", "pwd2");
        acc.setOwner(user2);

        assertThat(acc.getId()).isEqualTo(10L);
        assertThat(acc.getUpiId()).isEqualTo("alice_new@upi");
        assertThat(acc.getBalance()).isEqualTo(new BigDecimal("999"));
        assertThat(acc.getOwner()).isEqualTo(user2);
    }

    @Test
    void equalsAndHashCode_behaviour() {
        Account a1 = new Account();
        Account a2 = new Account();

        a1.setId(1L);
        a2.setId(1L);

        assertThat(a1).isEqualTo(a2);
        assertThat(a1.hashCode()).isEqualTo(a2.hashCode());

        a2.setId(2L);
        assertThat(a1).isNotEqualTo(a2);
    }

    @Test
    void noNullPointer_onEmptyObject() {
        Account a = new Account();
        a.setId(5L);
        a.setUpiId(null);
        a.setBalance(null);
        a.setOwner(null);

        // ensure getters simply return null, no crash
        assertThat(a.getId()).isEqualTo(5L);
        assertThat(a.getUpiId()).isNull();
        assertThat(a.getBalance()).isNull();
        assertThat(a.getOwner()).isNull();
    }
}
