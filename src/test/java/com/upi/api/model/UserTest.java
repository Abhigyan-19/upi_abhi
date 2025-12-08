package com.upi.api.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void testUserFields() {
        User u = new User();
        u.setId(2L);
        u.setUsername("hello");
        u.setPassword("pass123");

        assertEquals(2L, u.getId());
        assertEquals("hello", u.getUsername());
        assertEquals("pass123", u.getPassword());
    }

    @Test
    void testEqualsHashcode() {
        User u1 = new User();
        User u2 = new User();

        u1.setId(1L);
        u2.setId(1L);

        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
    }
}
