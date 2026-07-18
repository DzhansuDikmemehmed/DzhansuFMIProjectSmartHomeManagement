Feature: Role-based authorization for device management

  Background:
   # Admin already exists via TestDataSetup
    Given a user exists with email- "user@example.com" and password- "Password1!"

  Scenario: USER can list devices
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user views the list of devices
    Then the response status should be 200.

  Scenario: ADMIN can list devices
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user views the list of devices
    Then the response status should be 200.

  Scenario: User cannot create a device
    Given a user exists with email- "user@example.com" and password- "Password1!"
    And the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to create a device
    Then the response status should be 403.

  Scenario: ADMIN can create a device
    Given a user exists with email- "admin@example.com" and password- "Password1!"
    And the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to create a device
    Then the response status should be 201.

  Scenario: USER can get device by id
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user views the device by id
    Then the response status should be 200.

  Scenario: ADMIN can get device by id
    Given an admin creates a device
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user views the device by id
    Then the response status should be 200.

  Scenario: ADMIN can update a device
    Given an admin creates a device
    And the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user updates the device
    Then the response status should be 200.

  Scenario: USER cannot update a device
    Given an admin creates a device
    And the user logs in with username: "user@example.com" and password: "Password1!"
    When the user updates the device
    Then the response status should be 403.

  Scenario: ADMIN can delete a device
    Given an admin creates a device
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user deletes the device
    Then the response status should be 204.

  Scenario: USER cannot delete a device
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user deletes the device
    Then the response status should be 403.

  Scenario: ADMIN can deactivate a device
    Given an admin creates a device
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to deactivate device
    Then the response status should be 200.

  Scenario: USER cannot deactivate a device
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to deactivate device
    Then the response status should be 403.

  Scenario: ADMIN can activate a device
    Given an admin creates a device
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to activate device
    Then the response status should be 200.

  Scenario: USER cannot activate a device
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to activate device
    Then the response status should be 403.
    
  Scenario: User cannot update device firmware
    Given an admin creates a device
    And the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to update the device firmware
    Then the response status should be 403.
    
  Scenario: Admin can update device firmware
    Given an admin creates a device
    And the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to update the device firmware
    Then the response status should be 200.

  Scenario: User cannot create a device group
    Given a user exists with email- "user@example.com" and password- "Password1!"
    And the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to create a device group
    Then the response status should be 403.

  Scenario: Admin can create a device group
    Given a user exists with email- "admin@example.com" and password- "Password1!"
    And the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to create a device group
    Then the response status should be 201.

  Scenario: ADMIN can update a device group
    Given an admin creates a device group
    And the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user updates the device group
    Then the response status should be 200.

  Scenario: USER cannot update a device group
    Given an admin creates a device group
    And the user logs in with username: "user@example.com" and password: "Password1!"
    When the user updates the device group
    Then the response status should be 403.

  Scenario: ADMIN can delete a device group
    Given an admin creates a device group
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to delete device group
    Then the response status should be 204.

  Scenario: USER cannot delete a device group
    Given an admin creates a device group
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to delete device group
    Then the response status should be 403.

  Scenario: ADMIN can activate all devices in a group
    Given an admin creates a device group
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to activate all devices in device group
    Then the response status should be 200.

  Scenario: ADMIN can deactivate all devices in a group
    Given an admin creates a device group
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to deactivate all devices in device group
    Then the response status should be 200.

  Scenario: USER cannot activate all devices in a group
    Given an admin creates a device group
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to activate all devices in device group
    Then the response status should be 403.

  Scenario: USER cannot deactivate all devices in a group
    Given an admin creates a device group
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to deactivate all devices in device group
    Then the response status should be 403.

  Scenario: USER can record a usage event
    Given an admin creates a device
    And the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to record a usage event
    Then the response status should be 200.
    
  Scenario: USER can get all statistics for a device
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to get device statics by id
    Then the response status should be 200.

  Scenario: USER can generate daily report
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to generate daily reports
    Then the response status should be 200.

  Scenario: USER can generate monthly report
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to generate monthly reports
    Then the response status should be 200.

  Scenario: USER can get inactive devices
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to get inactive devices
    Then the response status should be 200.

  Scenario: USER can generate comparative report
    Given an admin creates a device
    When the user logs in with username: "user@example.com" and password: "Password1!"
    When the user attempts to generate comparative report
    Then the response status should be 200.

  Scenario: ADMIN can record a usage event
    Given an admin creates a device
    And the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to record a usage event
    Then the response status should be 200.

  Scenario: ADMIN can get all statistics for a device
    Given an admin creates a device
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to get device statics by id
    Then the response status should be 200.

  Scenario: ADMIN can get energy consumption data
    Given an admin creates a device
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to get energy consumption data for specific device
    Then the response status should be 200.

  Scenario: ADMIN can generate daily reports
    Given an admin creates a device
    When the user logs in with username: "admin@example.com" and password: "Password1!"
    When the user attempts to generate daily reports
    Then the response status should be 200.

  Scenario: ADMIN can generate monthly reports
    Given an admin creates a device
    When the user attempts to generate monthly reports
    Then the response status should be 200.

  Scenario: ADMIN can generate comparative reports
    Given an admin creates a device
    When the user attempts to generate comparative report
    Then the response status should be 200.
