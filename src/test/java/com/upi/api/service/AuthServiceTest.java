package com.upi.api.service;

import com.upi.api.dto.LoginRequest;
import com.upi.api.dto.LoginResponse;
import com.upi.api.dto.RegisterRequest;
import com.upi.api.exception.InvalidCredentialsException;
import com.upi.api.model.User;
import com.upi.api.repository.AccountRepository;
import com.upi.api.repository.UserRepository;
import com.upi.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Test
    void register_whenUsernameExists_throws() {
        UserRepository userRepo = mock(UserRepository.class);
        AccountRepository accRepo = mock(AccountRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtService jwt = mock(JwtService.class);

        when(userRepo.existsByUsername("bob")).thenReturn(true);

        AuthService svc = new AuthService(userRepo, accRepo, encoder, jwt);

        var req = new RegisterRequest("bob", "p", "bob@upi", "10");
        assertThrows(IllegalArgumentException.class, () -> svc.register(req));
        verify(userRepo, times(1)).existsByUsername("bob");
        verifyNoMoreInteractions(userRepo, accRepo);
    }

    @Test
    void register_success_savesUserAndAccount() {
        UserRepository userRepo = mock(UserRepository.class);
        AccountRepository accRepo = mock(AccountRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtService jwt = mock(JwtService.class);

        when(userRepo.existsByUsername("alice")).thenReturn(false);
        when(encoder.encode("pw")).thenReturn("hashed");

        AuthService svc = new AuthService(userRepo, accRepo, encoder, jwt);

        var req = new RegisterRequest("alice", "pw", "alice@upi", "100.00");
        svc.register(req);

        ArgumentCaptor<User> userCap = ArgumentCaptor.forClass(User.class);
        verify(userRepo, times(1)).save(userCap.capture());
        User saved = userCap.getValue();
        assertEquals("alice", saved.getUsername());
        assertEquals("hashed", saved.getPassword());
        verify(accRepo, times(1)).save(any());
    }

    @Test
    void login_userNotFound_throws() {
        UserRepository userRepo = mock(UserRepository.class);
        AccountRepository accRepo = mock(AccountRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtService jwt = mock(JwtService.class);

        when(userRepo.findByUsername("x")).thenReturn(Optional.empty());

        AuthService svc = new AuthService(userRepo, accRepo, encoder, jwt);

        var req = new LoginRequest("x", "p");
        assertThrows(InvalidCredentialsException.class, () -> svc.login(req));
    }

    @Test
    void login_passwordMismatch_throws() {
        UserRepository userRepo = mock(UserRepository.class);
        AccountRepository accRepo = mock(AccountRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtService jwt = mock(JwtService.class);

        var u = new User("u", "realhash");
        when(userRepo.findByUsername("u")).thenReturn(Optional.of(u));
        when(encoder.matches("bad", "realhash")).thenReturn(false);

        AuthService svc = new AuthService(userRepo, accRepo, encoder, jwt);
        var req = new LoginRequest("u", "bad");
        assertThrows(InvalidCredentialsException.class, () -> svc.login(req));
    }

    @Test
    void login_success_returnsToken() {
        UserRepository userRepo = mock(UserRepository.class);
        AccountRepository accRepo = mock(AccountRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        JwtService jwt = mock(JwtService.class);

        var u = new User("sam", "hash");
        when(userRepo.findByUsername("sam")).thenReturn(Optional.of(u));
        when(encoder.matches("pw", "hash")).thenReturn(true);
        when(jwt.generateToken("sam")).thenReturn("tok");

        AuthService svc = new AuthService(userRepo, accRepo, encoder, jwt);
        var resp = svc.login(new LoginRequest("sam", "pw"));
        assertEquals("tok", resp.token());
        assertEquals("sam", resp.username());
    }
}
