package com.upi.api.security;

import com.upi.api.model.User;
import com.upi.api.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthFilterTest {

    @AfterEach
    void teardown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_withValidToken_setsAuthentication() throws Exception {
        JwtService jwtService = mock(JwtService.class);
        UserRepository userRepo = mock(UserRepository.class);

        when(jwtService.validateAndGetUsername("good")).thenReturn("bob");
        when(userRepo.findByUsername("bob")).thenReturn(Optional.of(new User("bob", "pwd")));

        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userRepo);

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer good");
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilterInternal(req, res, chain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("bob", auth.getPrincipal());
        verify(jwtService, times(1)).validateAndGetUsername("good");
        verify(userRepo, times(1)).findByUsername("bob");
    }

    @Test
    void doFilterInternal_invalidToken_noAuthSet() throws Exception {
        JwtService jwtService = mock(JwtService.class);
        UserRepository userRepo = mock(UserRepository.class);

        when(jwtService.validateAndGetUsername("bad")).thenReturn(null);

        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userRepo);

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer bad");
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilterInternal(req, res, chain);

        var auth = SecurityContextHolder.getContext().getAuthentication();
        assertNull(auth);
        verify(jwtService, times(1)).validateAndGetUsername("bad");
        verifyNoInteractions(userRepo);
    }

    @Test
    void doFilterInternal_noHeader_noAuthSet() throws Exception {
        JwtService jwtService = mock(JwtService.class);
        UserRepository userRepo = mock(UserRepository.class);

        JwtAuthFilter filter = new JwtAuthFilter(jwtService, userRepo);

        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilterInternal(req, res, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService);
        verifyNoInteractions(userRepo);
    }
}
