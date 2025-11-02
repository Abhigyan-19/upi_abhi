package com.upi.api.bdd.steps;

import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Value;

import static org.hamcrest.Matchers.*;
import static io.restassured.RestAssured.given;

public class AuthSteps {

    private Response response;
    private static String token;

    @Value("${local.server.port}")
    private int port;

    @Given("the registration API is available")
    public void the_registration_api_is_available() {}

    @When("I register with email {string} and password {string}")
    public void i_register(String email, String password) {
        RestAssured.baseURI = "http://localhost:" + port;

        response = given()
                .contentType("application/json")
                .body("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}")
                .post("/api/auth/register");
    }

    @Then("registration status should be {int}")
    public void registration_status_should_be(Integer code) {
        response.then().statusCode(code);
    }

    @Then("registration message should contain {string}")
    public void registration_message_should_contain(String msg) {
        response.then().body("message", containsString(msg));
    }

    @Given("the login API is available")
    public void the_login_api_is_available() {}

    @When("I login with email {string} and password {string}")
    public void i_login(String email, String password) {
        RestAssured.baseURI = "http://localhost:" + port;

        response = given()
                .contentType("application/json")
                .body("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}")
                .post("/api/auth/login");

        if(response.statusCode() == 200) {
            token = response.jsonPath().getString("token");
        }
    }

    @Then("login status should be {int}")
    public void login_status_should_be(Integer code) {
        response.then().statusCode(code);
    }

    @Then("login response should contain JWT token")
    public void login_response_should_contain_token() {
        response.then().body("token", notNullValue());
    }

    public static String getToken() {
        return token;
    }
}
