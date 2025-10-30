package com.upi.api.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void constructorAndGettersSetters() {
        User u = new User("alice", "secret");
        // constructor set values
        assertThat(u.getUsername()).isEqualTo("alice");
        assertThat(u.getPassword()).isEqualTo("secret");

        // setters
        u.setId(42L);
        u.setUsername("alice_new");
        u.setPassword("newpass");

        Account acc = new Account();
        acc.setUpiId("alice_upi");
        u.setAccount(acc);

        assertThat(u.getId()).isEqualTo(42L);
        assertThat(u.getUsername()).isEqualTo("alice_new");
        assertThat(u.getPassword()).isEqualTo("newpass");
        assertThat(u.getAccount()).isEqualTo(acc);
    }

    @Test
    void equalsAndHashCode_behaviour() {
        User u1 = new User();
        User u2 = new User();

        u1.setId(10L);
        u2.setId(10L);

        assertThat(u1).isEqualTo(u2);
        assertThat(u1.hashCode()).isEqualTo(u2.hashCode());

        u2.setId(20L);
        assertThat(u1).isNotEqualTo(u2);
    }

    @Test
    void allFields_individually() {
        User u = new User();
        u.setId(7L);
        u.setUsername("bob");
        u.setPassword("pwd");

        Account a = new Account();
        a.setUpiId("bob_upi");
        u.setAccount(a);

        assertThat(u.getId()).isEqualTo(7L);
        assertThat(u.getUsername()).isEqualTo("bob");
        assertThat(u.getPassword()).isEqualTo("pwd");
        assertThat(u.getAccount()).isSameAs(a);
    }
}
