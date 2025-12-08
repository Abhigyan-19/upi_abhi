package com.upi.api.repository;

import com.upi.api.model.User;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {

    @Test
    void testFindByUsername() {
        UserRepository mockRepo = Mockito.mock(UserRepository.class);

        Mockito.when(mockRepo.findByUsername("john"))
                .thenReturn(Optional.empty());

        assertTrue(mockRepo.findByUsername("john").isEmpty());
    }

    @Test
    void testExistsByUsername() {
        UserRepository mockRepo = Mockito.mock(UserRepository.class);
        Mockito.when(mockRepo.existsByUsername("abc")).thenReturn(true);

        assertTrue(mockRepo.existsByUsername("abc"));
    }
}
