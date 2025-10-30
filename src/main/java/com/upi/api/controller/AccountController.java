package com.upi.api.controller;

import com.upi.api.dto.BalanceResponse;
import com.upi.api.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
public class AccountController {
    private final AccountService accountService;
    public AccountController(AccountService accountService){ this.accountService = accountService; }

    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> balance(Authentication auth){
        String username = (String) auth.getPrincipal();
        // in this simple demo we assume upiId == username's linked account upi - fetch via accountRepo by username would be better
        // but we used upiId as unique. For demo we retrieve account by username equality to upiId if such mapping created.
        var res = accountService.getBalance(username);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/details")
    public ResponseEntity<String> details(Authentication auth){
        return ResponseEntity.ok("Account details for " + auth.getPrincipal());
    }
}
