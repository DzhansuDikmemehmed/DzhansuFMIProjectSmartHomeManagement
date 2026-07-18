Feature: Web Login
  Scenario: User should be able to login with valid credentials
    Given a user exists with username "test@example.com" and password "Password123!"
    When the user enters valid credentials: "test@example.com" "Password123!"
    Then the response status should be 200
    And a JWT token should be returned

  Scenario: Login with non-existing user
    When the user logs in with username "non@example.com" and password "Password123!"
    Then the response status should be 401
    And a JWT token should not be returned

  Scenario: Login fails with incorrect password
    Given a user exists with username "testtest@example.com" and password "Password1!"
    When the user logs in with username "testtest@example.com" and password "Password2!"
    Then the response status should be 401
    And a JWT token should not be returned

  Scenario: Login fails with empty username and password
    When the user logs in with username "" and password ""
    Then the response status should be 400
    And a JWT token should not be returned

  Scenario: Login fails with invalid email format
    When the user logs in with username "invalid-email-format" and password "password123"
    Then the response status should be 401
    And a JWT token should not be returned
