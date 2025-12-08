package com.upi.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.upi.api.dto.*;
import com.upi.api.model.*;
import com.upi.api.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;


import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransactionControllerTest {

    private MockMvc mvc;
    private TransactionService service;
    private final ObjectMapper om = new ObjectMapper();

    @BeforeEach
    void setup() {
        service = Mockito.mock(TransactionService.class);
        mvc = MockMvcBuilders.standaloneSetup(new TransactionController(service)).build();
    }
    @Test
void testTransfer() throws Exception {

    Authentication auth = mock(Authentication.class);
    when(auth.getPrincipal()).thenReturn("john");

    TransferRequest req = new TransferRequest("b@upi", "50", "ref");

    Account a1 = new Account();
    a1.setUpiId("john@upi");
    Account a2 = new Account();
    a2.setUpiId("b@upi");

    Transaction t = new Transaction(a1, a2, new BigDecimal("50"), "ref", "SUCCESS");
    t.setId(45L);
    t.setTimestamp(Instant.now());

    when(service.makeTransfer("john", "b@upi", new BigDecimal("50"), "ref")).thenReturn(t);

    mvc.perform(post("/api/transaction/transfer")
            .principal(auth)
            .contentType(MediaType.APPLICATION_JSON)
            .content(om.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(45L))
            .andExpect(jsonPath("$.fromUpi").value("john@upi"))
            .andExpect(jsonPath("$.toUpi").value("b@upi"))
            .andExpect(jsonPath("$.amount").value("50"));
}

@Test
void testHistory() throws Exception {

    Authentication auth = mock(Authentication.class);
    when(auth.getPrincipal()).thenReturn("john");

    TransactionResponse r = new TransactionResponse(
            1L, Instant.now(), "a", "b", "10", "SUCCESS", "ref"
    );

    when(service.historyFor("john")).thenReturn(List.of(r));

    mvc.perform(get("/api/transaction/history")
            .principal(auth))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fromUpi").value("a"));
}

@Test
void testGetById() throws Exception {
    mvc.perform(get("/api/transaction/20"))
            .andExpect(status().isOk())
            .andExpect(content().string("transaction 20"));
}

}
