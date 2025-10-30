package com.upi.api.service;

import com.upi.api.dto.*;
import com.upi.api.model.*;
import com.upi.api.repository.*;
import com.upi.api.exception.InvalidCredentialsException;
import com.upi.api.exception.AccountNotFoundException;
import com.upi.api.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final AccountRepository accountRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepo, AccountRepository accountRepo,
                       PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepo = userRepo;
        this.accountRepo = accountRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public void register(RegisterRequest req){
        if(userRepo.existsByUsername(req.username())) {
            throw new IllegalArgumentException("username already exists");
        }
        var user = new User(req.username(), passwordEncoder.encode(req.password()));
        var account = new Account(req.upiId(), new BigDecimal(req.initialBalance()), user);
        user.setAccount(account);
        userRepo.save(user);
        accountRepo.save(account);
    }

    public LoginResponse login(LoginRequest req){
        var u = userRepo.findByUsername(req.username()).orElseThrow(() -> new InvalidCredentialsException("invalid credentials"));
        if(!passwordEncoder.matches(req.password(), u.getPassword())) throw new InvalidCredentialsException("invalid credentials");
        var token = jwtService.generateToken(u.getUsername());
        return new LoginResponse(token, u.getUsername());
    }

    public User getByUsername(String username){
        return userRepo.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("user not found"));
    }
}
