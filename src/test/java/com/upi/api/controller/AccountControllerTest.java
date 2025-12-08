package com.upi.api.controller;

import com.upi.api.dto.BalanceResponse;
import com.upi.api.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountControllerTest {

    private MockMvc mvc;
    private AccountService service;

    @BeforeEach
    void setup() {
        service = Mockito.mock(AccountService.class);
        mvc = MockMvcBuilders.standaloneSetup(new AccountController(service)).build();
    }

    @Test
    void testBalance() throws Exception {
        BalanceResponse resp = new BalanceResponse("a@upi", "500");

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn("john");

        when(service.getBalance("john")).thenReturn(resp);

        mvc.perform(get("/api/account/balance")
                .principal(auth))   
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upiId").value("a@upi"))
                .andExpect(jsonPath("$.balance").value("500"));
    }

    @Test
    void testDetails() throws Exception {

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn("john");

        mvc.perform(get("/api/account/details")
                .principal(auth))   
                .andExpect(status().isOk())
                .andExpect(content().string("Account details for john"));
    }
}
