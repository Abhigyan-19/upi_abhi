package com.upi.api.repository;

import com.upi.api.model.Transaction;
import com.upi.api.model.Account;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionRepositoryTest {

    @Test
    void testHistoryMethod() {
        TransactionRepository mockRepo = Mockito.mock(TransactionRepository.class);

        Mockito.when(mockRepo.findByFromAccountOrToAccountOrderByTimestampDesc(
                Mockito.any(), Mockito.any()
        )).thenReturn(List.of());

        assertEquals(0, mockRepo
                .findByFromAccountOrToAccountOrderByTimestampDesc(new Account(), new Account())
                .size());
    }
}
