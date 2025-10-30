package com.upi.api.service;

import com.upi.api.dto.BalanceResponse;
import com.upi.api.exception.AccountNotFoundException;
import com.upi.api.model.Account;
import com.upi.api.repository.AccountRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class AccountService {
    private final AccountRepository accountRepo;

    public AccountService(AccountRepository accountRepo){ this.accountRepo = accountRepo; }

    public BalanceResponse getBalance(String upiId){
        var acc = accountRepo.findByUpiId(upiId).orElseThrow(() -> new AccountNotFoundException("account not found"));
        return new BalanceResponse(acc.getUpiId(), acc.getBalance().toPlainString());
    }

    public Account findByUpi(String upiId){
        return accountRepo.findByUpiId(upiId).orElseThrow(() -> new AccountNotFoundException("account not found"));
    }
}
