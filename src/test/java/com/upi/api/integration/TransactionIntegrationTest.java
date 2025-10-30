package com.upi.api.integration;

import com.upi.api.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransactionIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private LoginResponse registerAndLogin(String username, String initialBalance) {
        RegisterRequest reg = new RegisterRequest(username, "pwd", username, initialBalance);
        restTemplate.postForEntity("/api/auth/register", reg, String.class);
        ResponseEntity<LoginResponse> loginResp = restTemplate.postForEntity("/api/auth/login",
                new LoginRequest(username, "pwd"), LoginResponse.class);
        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        return loginResp.getBody();
    }

    private void assertBalance(ResponseEntity<BalanceResponse> resp, String expected) {
        BigDecimal bal = new BigDecimal(resp.getBody().balance());
        assertThat(bal).isEqualByComparingTo(new BigDecimal(expected));
    }

    @Test
    @DisplayName("Successful transfer updates balances and appears in history")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    void transfer_success_and_history() {
        // create two users
        LoginResponse alice = registerAndLogin("alice_tx", "1000");
        LoginResponse bob = registerAndLogin("bob_tx", "300");

        // Alice transfers 200 to Bob
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(alice.token());
        TransferRequest transfer = new TransferRequest("bob_tx", "200", "rent");
        HttpEntity<TransferRequest> entity = new HttpEntity<>(transfer, headers);

        ResponseEntity<TransactionResponse> txResp = restTemplate.exchange(
                "/api/transaction/transfer", HttpMethod.POST, entity, TransactionResponse.class
        );

        assertThat(txResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        TransactionResponse txBody = txResp.getBody();
        assertThat(txBody).isNotNull();
        assertThat(txBody.status()).isEqualTo("SUCCESS");
        assertThat(txBody.fromUpi()).isEqualTo("alice_tx");
        assertThat(txBody.toUpi()).isEqualTo("bob_tx");
        assertThat(new BigDecimal(txBody.amount())).isEqualByComparingTo(new BigDecimal("200"));

        // Check balances: Alice -> 800, Bob -> 500
        HttpHeaders aHead = new HttpHeaders();
        aHead.setBearerAuth(alice.token());
        ResponseEntity<BalanceResponse> aliceBal = restTemplate.exchange("/api/account/balance", HttpMethod.GET, new HttpEntity<>(aHead), BalanceResponse.class);
        assertBalance(aliceBal, "800");

        HttpHeaders bHead = new HttpHeaders();
        bHead.setBearerAuth(bob.token());
        ResponseEntity<BalanceResponse> bobBal = restTemplate.exchange("/api/account/balance", HttpMethod.GET, new HttpEntity<>(bHead), BalanceResponse.class);
        assertBalance(bobBal, "500");

        // Get Alice history & verify
        ResponseEntity<List<TransactionResponse>> historyResp =
                restTemplate.exchange("/api/transaction/history", HttpMethod.GET, new HttpEntity<>(aHead),
                        new ParameterizedTypeReference<List<TransactionResponse>>() {});
        assertThat(historyResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<TransactionResponse> list = historyResp.getBody();
        assertThat(list).isNotEmpty();
        assertThat(list.get(0).fromUpi()).isEqualTo("alice_tx");
    }

    @Test
    @DisplayName("Transfer with insufficient balance returns 400 and does not change balances")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    void transfer_insufficientFunds() {
        LoginResponse small = registerAndLogin("small", "50");
        LoginResponse receiver = registerAndLogin("rcv", "100");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(small.token());
        TransferRequest transfer = new TransferRequest("rcv", "500", "bigpay");
        HttpEntity<TransferRequest> entity = new HttpEntity<>(transfer, headers);

        ResponseEntity<String> resp = restTemplate.exchange("/api/transaction/transfer", HttpMethod.POST, entity, String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        // balances unchanged
        HttpHeaders sHead = new HttpHeaders();
        sHead.setBearerAuth(small.token());
        ResponseEntity<BalanceResponse> smallBal = restTemplate.exchange("/api/account/balance", HttpMethod.GET, new HttpEntity<>(sHead), BalanceResponse.class);
        assertBalance(smallBal, "50");

        HttpHeaders rHead = new HttpHeaders();
        rHead.setBearerAuth(receiver.token());
        ResponseEntity<BalanceResponse> recvBal = restTemplate.exchange("/api/account/balance", HttpMethod.GET, new HttpEntity<>(rHead), BalanceResponse.class);
        assertBalance(recvBal, "100");
    }
}
