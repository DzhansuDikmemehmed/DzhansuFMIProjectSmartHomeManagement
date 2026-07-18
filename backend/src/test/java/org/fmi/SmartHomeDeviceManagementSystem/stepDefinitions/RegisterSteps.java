package org.fmi.SmartHomeDeviceManagementSystem.stepDefinitions;


import org.fmi.SmartHomeDeviceManagementSystem.repositories.UserRepository;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;


import java.util.List;


import static org.assertj.core.api.Assertions.assertThat;


public class RegisterSteps {


    /**
     * Emails used by scenarios in register.feature. Deleted before each scenario so the
     * suite stays idempotent across repeated runs against a shared/reused database
     * (e.g. Testcontainers reuse), instead of leftover users causing spurious
     * EmailAlreadyExistsException failures.
     */
    private static final List<String> TEST_EMAILS = List.of(
            "newuser@example.com",
            "existing@example.com",
            "user2@example.com",
            "user3@example.com"
    );


    @Autowired
    private TestRestTemplate restTemplate;


    @Autowired
    private UserRepository userRepository;


    private ResponseEntity<String> responseEntity;


    @Before
    public void cleanUpTestUsers() {
        TEST_EMAILS.forEach(email -> userRepository.findByEmail(email).ifPresent(userRepository::delete));
    }


    @Given("a user exists with email {string} and password {string}")
    public void aUserExistsWithEmailAndPassword(String email, String password) {
        String body = buildRegisterUserBody(email, password, password);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        restTemplate.postForEntity("/auth/register", entity, String.class);
    }


    @When("the user registers with email {string}, password {string}, confirmPassword {string}")
    public void registerUser(String email, String password, String confirmPassword) {
        String body = buildRegisterUserBody(email, password, confirmPassword);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity =  new HttpEntity<>(body, headers);
        responseEntity = restTemplate.postForEntity("/auth/register", entity, String.class);
    }


    @Then("the response status should be: {int}")
    public void verifyStatusRegister(int expectedStatus) {
        assertThat(responseEntity.getStatusCode().value()).isEqualTo(expectedStatus);
    }


    @Then("the user should be successfully created")
    public void verifyUserCreated() {
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody()).contains("id", "email");
    }


    @Then("a JWT token should be returned.")
    public void verifyJWTTokenRegister() {
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody()).contains("token");
    }


    @Then("a JWT token should not be returned.")
    public void verifyJWTTokenNotReturned() {
        isTokenReturned();
    }


    @Then("the user should not be created")
    public void verifyUserNotCreated() {
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody()).contains( "error");
    }


    private String buildRegisterUserBody(String email, String password, String confirmPassword) {
        return """
               {
               "email": "%s",
               "password": "%s",
               "confirmPassword": "%s",
               "phoneNumber": "0877765489",
               "firstName": "Dzhansu",
               "lastName": "Dikmemehmed"
               }
               """.formatted(email, password, confirmPassword);
    }


    private void isTokenReturned() {
        if (responseEntity.getBody() != null) {
            assertThat(responseEntity.getBody()).doesNotContain("token");
        }
    }
}



