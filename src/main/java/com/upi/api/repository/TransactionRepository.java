package com.upi.api.repository;

import com.upi.api.model.Transaction;
import com.upi.api.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByFromAccountOrToAccountOrderByTimestampDesc(Account from, Account to);
}
