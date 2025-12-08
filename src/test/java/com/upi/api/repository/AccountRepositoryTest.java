package com.upi.api.repository;

import com.upi.api.model.Account;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AccountRepositoryTest {

    @Test
    void testFindByUpiIdMethodExists() {
        AccountRepository mockRepo = Mockito.mock(AccountRepository.class);

        Mockito.when(mockRepo.findByUpiId("a@upi"))
                .thenReturn(Optional.empty());

        assertTrue(mockRepo.findByUpiId("a@upi").isEmpty());
    }
}
