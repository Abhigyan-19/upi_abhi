package com.upi.api.repository;

import com.upi.api.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUpiId(String upiId); // optional to avoid null pointer exception
}
