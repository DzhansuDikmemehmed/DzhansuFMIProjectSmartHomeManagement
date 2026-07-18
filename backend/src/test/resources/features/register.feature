Feature: User Registration
  Scenario: User registers successfully
    When the user registers with email "newuser@example.com", password "Password1!", confirmPassword "Password1!"
    Then the response status should be: 201
    And a JWT token should be returned.
    And the user should be successfully created
  Scenario: User registration fails with existing email
    Given a user exists with email "existing@example.com" and password "Password1!"
    When the user registers with email "existing@example.com", password "Password1!", confirmPassword "Password1!"
    Then the response status should be: 400
    And a JWT token should not be returned.
    And the user should not be created
  Scenario: User registration fails with invalid email
    When the user registers with email "invalid-email", password "Password1!", confirmPassword "Password1!"
    Then the response status should be: 400
    And a JWT token should not be returned.
    And the user should not be created
  Scenario: User registration fails when passwords do not match
    When the user registers with email "user2@example.com", password "Password1!", confirmPassword "Password2!"
    Then the response status should be: 400
    And a JWT token should not be returned.
    And the user should not be created
  Scenario: User registration fails with invalid passwords
    When the user registers with email "user3@example.com", password "password11", confirmPassword "password11"
    Then the response status should be: 400
    And a JWT token should not be returned.
    And the user should not be created
