package com.upi.api.service;

import com.upi.api.dto.TransactionResponse;
import com.upi.api.exception.AccountNotFoundException;
import com.upi.api.exception.InsufficientBalanceException;
import com.upi.api.model.*;
import com.upi.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionService {
    private final AccountRepository accountRepo;
    private final TransactionRepository transactionRepo;

    public TransactionService(AccountRepository accountRepo, TransactionRepository transactionRepo){
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
    }

    @Transactional
    public Transaction makeTransfer(String fromUpi, String toUpi, BigDecimal amount, String reference){
        if(amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("amount must be positive");
        Account from = accountRepo.findByUpiId(fromUpi).orElseThrow(() -> new AccountNotFoundException("from account not found"));
        Account to = accountRepo.findByUpiId(toUpi).orElseThrow(() -> new AccountNotFoundException("to account not found"));

        if(from.getBalance().compareTo(amount) < 0) {
            var tx = new Transaction(from, to, amount, reference, "FAILED");
            transactionRepo.save(tx);
            throw new InsufficientBalanceException("insufficient funds");
        }

        // debit & credit
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepo.save(from);
        accountRepo.save(to);

        var tx = new Transaction(from, to, amount, reference, "SUCCESS");
        transactionRepo.save(tx);
        return tx;
    }

    public List<TransactionResponse> historyFor(String upi){
        var account = accountRepo.findByUpiId(upi).orElseThrow(() -> new AccountNotFoundException("account not found"));
        var list = transactionRepo.findByFromAccountOrToAccountOrderByTimestampDesc(account, account);
        return list.stream().map(t -> new TransactionResponse(
                t.getId(), t.getTimestamp(),
                t.getFromAccount()!=null ? t.getFromAccount().getUpiId() : null,
                t.getToAccount()!=null ? t.getToAccount().getUpiId() : null,
                t.getAmount().toPlainString(),
                t.getStatus(),
                t.getReference()
        )).collect(Collectors.toList());
    }
}
