package com.upi.api.integration;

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
class AuthIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Register then login returns JWT token and username")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    void registerAndLogin_success() {
        RegisterRequest reg = new RegisterRequest("alice", "pass123", "alice", "1000");
        ResponseEntity<String> regResp = restTemplate.postForEntity("/api/auth/register", reg, String.class);
        assertThat(regResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(regResp.getBody()).isEqualTo("registered");

        LoginRequest login = new LoginRequest("alice", "pass123");
        ResponseEntity<LoginResponse> loginResp = restTemplate.postForEntity("/api/auth/login", login, LoginResponse.class);
        assertThat(loginResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResp.getBody()).isNotNull();
        assertThat(loginResp.getBody().token()).isNotBlank();
        assertThat(loginResp.getBody().username()).isEqualTo("alice");
    }

    @Test
    @DisplayName("Register duplicate username returns server error")
    @DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
    void registerDuplicate_shouldFail() {
        RegisterRequest reg1 = new RegisterRequest("bob", "pwd", "bob", "50");
        restTemplate.postForEntity("/api/auth/register", reg1, String.class);

        RegisterRequest reg2 = new RegisterRequest("bob", "pwd2", "bob2", "100");
        ResponseEntity<String> resp = restTemplate.postForEntity("/api/auth/register", reg2, String.class);

        // AuthService throws IllegalArgumentException -> GlobalExceptionHandler maps to 500
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
