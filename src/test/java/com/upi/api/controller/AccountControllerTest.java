package com.upi.api.controller;

import com.upi.api.dto.BalanceResponse;
import com.upi.api.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AccountControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AccountService accountService;

    @Mock
    private Authentication authentication;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        AccountController controller = new AccountController(accountService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void testGetBalance() throws Exception {
        when(authentication.getPrincipal()).thenReturn("user@upi");
        when(accountService.getBalance("user@upi"))
                .thenReturn(new BalanceResponse("user@upi", "1000"));

        mockMvc.perform(get("/api/account/balance")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upiId").value("user@upi"))
                .andExpect(jsonPath("$.balance").value("1000"));

        verify(accountService, times(1)).getBalance("user@upi");
    }

    @Test
    void testGetDetails() throws Exception {
        when(authentication.getPrincipal()).thenReturn("user@upi");

        mockMvc.perform(get("/api/account/details")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(content().string("Account details for user@upi"));
    }
}
