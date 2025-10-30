package com.upi.api.integration;

import com.upi.api.dto.BalanceResponse;
import com.upi.api.dto.LoginRequest;
import com.upi.api.dto.LoginResponse;
import com.upi.api.dto.RegisterRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccountIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Get balance after register/login")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    void balance_afterRegisterAndLogin() {
        // register user; set username == upiId for this demo
        RegisterRequest reg = new RegisterRequest("carol", "pwd", "carol", "1500.50");
        ResponseEntity<String> r = restTemplate.postForEntity("/api/auth/register", reg, String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);

        // login to obtain token
        LoginRequest login = new LoginRequest("carol", "pwd");
        ResponseEntity<LoginResponse> loginResp = restTemplate.postForEntity("/api/auth/login", login, LoginResponse.class);
        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        String token = loginResp.getBody().token();

        // call /api/account/balance with Bearer token
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<BalanceResponse> balResp = restTemplate.exchange("/api/account/balance", HttpMethod.GET, entity, BalanceResponse.class);
        assertThat(balResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        BalanceResponse br = balResp.getBody();
        assertThat(br).isNotNull();
        assertThat(br.upiId()).isEqualTo("carol");
        assertThat(br.balance()).isEqualTo("1500.50");
    }
}
