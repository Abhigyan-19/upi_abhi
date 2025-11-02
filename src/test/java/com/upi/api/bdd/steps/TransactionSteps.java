package com.upi.api.bdd.steps;

import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Value;

import static org.hamcrest.Matchers.containsString;
import static io.restassured.RestAssured.given;

public class TransactionSteps {

    private Response response;

    @Value("${local.server.port}")
    private int port;

    @Given("the transaction API is available")
    public void the_transaction_api_is_available() {}

    @When("I send {int} to UPI {string}")
    public void i_send_to_user(Integer amount, String upi) {

        String token = AuthSteps.getToken();
        RestAssured.baseURI = "http://localhost:" + port;

        response = given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body("{\"receiverUpi\":\"" + upi + "\",\"amount\":" + amount + "}")
                .post("/api/transaction/send");
    }

    @Then("transaction status should be {int}")
    public void transactionStatusShouldBe(Integer code) {
        response.then().statusCode(code);
    }

    @Then("transaction response should contain {string}")
    public void transactionResponseShouldContain(String msg) {
        response.then().body("message", containsString(msg));
    }
}
