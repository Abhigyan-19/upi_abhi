package com.upi.api.controller;

import com.upi.api.dto.*;
import com.upi.api.model.Transaction;
import com.upi.api.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {
    private final TransactionService txService;
    public TransactionController(TransactionService txService){ this.txService = txService; }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(Authentication auth, @RequestBody TransferRequest req){
        String fromUpi = (String) auth.getPrincipal();
        Transaction tx = txService.makeTransfer(fromUpi, req.toUpiId(), new BigDecimal(req.amount()), req.reference());
        var resp = new TransactionResponse(tx.getId(), tx.getTimestamp(), tx.getFromAccount().getUpiId(), tx.getToAccount().getUpiId(), tx.getAmount().toPlainString(), tx.getStatus(), tx.getReference());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/history")
    public ResponseEntity<List<TransactionResponse>> history(Authentication auth){
        String upi = (String) auth.getPrincipal();
        return ResponseEntity.ok(txService.historyFor(upi));
    }

    @GetMapping("/{id}")
    public ResponseEntity<String> getById(@PathVariable Long id){
        return ResponseEntity.ok("transaction " + id);
    }
}
