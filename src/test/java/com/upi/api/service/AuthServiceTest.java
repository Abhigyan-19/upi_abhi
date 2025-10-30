package com.upi.api.service;

import com.upi.api.dto.LoginRequest;
import com.upi.api.dto.RegisterRequest;
import com.upi.api.repository.AccountRepository;
import com.upi.api.repository.UserRepository;
import com.upi.api.security.JwtService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

@DataJpaTest
@Import({AuthService.class, JwtService.class, BCryptPasswordEncoder.class})
class AuthServiceTest {
    @Autowired UserRepository userRepo;
    @Autowired AccountRepository accountRepo;
    @Autowired AuthService authService;
    @Autowired JwtService jwtService;

    @Test
    void registerAndLoginFlow(){
        RegisterRequest register = new RegisterRequest("alice","pass","alice@upi","1000");
        authService.register(register);

        var loginResp = authService.login(new LoginRequest("alice","pass"));
        assertNotNull(loginResp.token());
        assertEquals("alice", loginResp.username());
    }

    @Test
    void loginInvalidPassword(){
        RegisterRequest register = new RegisterRequest("bob","p","bob@upi","100");
        authService.register(register);
        assertThrows(RuntimeException.class, () -> authService.login(new LoginRequest("bob","wrong")));
    }
}
