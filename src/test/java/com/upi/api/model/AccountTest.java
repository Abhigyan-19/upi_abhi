package com.upi.api.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void testAccountGettersSetters() {
        User user = new User("test", "pass");
        Account account = new Account();

        account.setId(1L);
        account.setUpiId("test@upi");
        account.setBalance(new BigDecimal("500"));
        account.setOwner(user);

        assertEquals(1L, account.getId());
        assertEquals("test@upi", account.getUpiId());
        assertEquals(new BigDecimal("500"), account.getBalance());
        assertEquals(user, account.getOwner());
    }

    @Test
    void testEqualsAndHashcode() {
        Account a1 = new Account();
        Account a2 = new Account();

        a1.setId(10L);
        a2.setId(10L);

        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }
}
