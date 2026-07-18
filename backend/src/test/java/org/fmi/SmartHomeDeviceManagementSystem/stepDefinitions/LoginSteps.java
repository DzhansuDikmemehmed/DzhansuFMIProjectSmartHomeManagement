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


public class LoginSteps {


    /**
     * Emails used by scenarios in login.feature. Deleted before each scenario so the
     * suite stays idempotent across repeated runs against a shared/reused database.
     */
    private static final List<String> TEST_EMAILS = List.of(
            "test@example.com",
            "testtest@example.com"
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


    @Given("a user exists with username {string} and password {string}")
    public void createUser(String email, String password) {
        String body = buildCreateUserBody(email, password);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, httpHeaders);
        restTemplate.postForEntity("/auth/register", entity, String.class);
    }


    @When("the user enters valid credentials: {string} {string}")
    public void loginUserWithValidCredentials(String email, String password) {
        login(email, password);
    }


    @Then("a JWT token should be returned")
    public void verifyJWTToken() {
        assertThat(responseEntity.getBody()).isNotNull();
        assertThat(responseEntity.getBody()).contains("token");
    }


    @When("the user logs in with username {string} and password {string}")
    public void loginUserWithCredentials(String email, String password) {
        login(email, password);
    }


    @Then("the response status should be {int}")
    public void verifyStatus(Integer expected) {
        assertThat(expected).isEqualTo(responseEntity.getStatusCode().value());
    }


    @Then("a JWT token should not be returned")
    public void verifyJWTTokenNotReturned() {
        if (responseEntity.getBody() != null) {
            assertThat(responseEntity.getBody()).doesNotContain("token");
        }
    }


    private void login(String email, String password) {
        String body = buildLoginBody(email, password);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, httpHeaders);
        responseEntity = restTemplate.postForEntity("/auth/login", entity, String.class);
    }


    private String buildCreateUserBody(String email, String password) {
        return """
               {
                 "email": "%s",
                 "password": "%s",
                 "confirmPassword": "%s",
                 "phoneNumber": "+359888123456",
                 "firstName": "John",
                 "lastName": "Doe",
                 "roles": ["USER"]
               }
               """.formatted(email, password, password);
    }


    private String buildLoginBody(String email, String password) {
        return """
               {
                 "email": "%s",
                 "password": "%s"
               }
               """.formatted(email, password);
    }
}


