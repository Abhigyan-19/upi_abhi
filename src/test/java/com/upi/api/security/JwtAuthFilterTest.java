package com.upi.api.security;

import com.upi.api.repository.UserRepository;
import com.upi.api.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.servlet.FilterChain;
import java.util.Optional;

class JwtAuthFilterTest {

    private JwtService jwtService;
    private UserRepository userRepository;
    private JwtAuthFilter filter;
    private FilterChain chain;

    @BeforeEach
    void setup() {
        jwtService = Mockito.mock(JwtService.class);
        userRepository = Mockito.mock(UserRepository.class);
        filter = new JwtAuthFilter(jwtService, userRepository);
        chain = Mockito.mock(FilterChain.class);

        SecurityContextHolder.clearContext();
    }

    @Test
    void test_NoAuthorizationHeader() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilterInternal(req, res, chain);

        Mockito.verify(chain).doFilter(req, res);
    }

    @Test
    void test_InvalidHeaderFormat() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Token abc123");
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilterInternal(req, res, chain);

        Mockito.verify(chain).doFilter(req, res);
    }

    @Test
    void test_InvalidTokenUsernameNull() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer token123");
        MockHttpServletResponse res = new MockHttpServletResponse();

        Mockito.when(jwtService.validateAndGetUsername("token123")).thenReturn(null);

        filter.doFilterInternal(req, res, chain);

        Mockito.verify(chain).doFilter(req, res);
    }

    @Test
    void test_ValidTokenUserNotFound() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer token123");
        MockHttpServletResponse res = new MockHttpServletResponse();

        Mockito.when(jwtService.validateAndGetUsername("token123")).thenReturn("john");
        Mockito.when(userRepository.findByUsername("john")).thenReturn(Optional.empty());

        filter.doFilterInternal(req, res, chain);

        Mockito.verify(chain).doFilter(req, res);
    }

    @Test
    void test_ValidTokenUserFound() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer token123");
        MockHttpServletResponse res = new MockHttpServletResponse();

        Mockito.when(jwtService.validateAndGetUsername("token123")).thenReturn("john");
        Mockito.when(userRepository.findByUsername("john")).thenReturn(Optional.of(new User()));

        filter.doFilterInternal(req, res, chain);

        Mockito.verify(chain).doFilter(req, res);
    }

    @Test
    void test_AuthenticationAlreadyExists() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("existUser", null, null)
        );

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer token123");
        MockHttpServletResponse res = new MockHttpServletResponse();

        Mockito.when(jwtService.validateAndGetUsername("token123")).thenReturn("john");

        filter.doFilterInternal(req, res, chain);

        Mockito.verify(chain).doFilter(req, res);
    }
}
