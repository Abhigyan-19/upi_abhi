package com.upi.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upi.api.dto.*;
import com.upi.api.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    private MockMvc mvc;
    private AuthService service;
    private final ObjectMapper om = new ObjectMapper();

    @BeforeEach
    void setup() {
        service = Mockito.mock(AuthService.class);
        mvc = MockMvcBuilders.standaloneSetup(new AuthController(service)).build();
    }

    @Test
    void testRegister() throws Exception {
        RegisterRequest req = new RegisterRequest("a", "b", "c@upi", "100");

        mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().string("registered"));

        verify(service, times(1)).register(req);
    }

    @Test
    void testLogin() throws Exception {
        LoginRequest req = new LoginRequest("user", "123");
        LoginResponse resp = new LoginResponse("token123", "user");

        when(service.login(req)).thenReturn(resp);

        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token123"))
                .andExpect(jsonPath("$.username").value("user"));
    }
}
