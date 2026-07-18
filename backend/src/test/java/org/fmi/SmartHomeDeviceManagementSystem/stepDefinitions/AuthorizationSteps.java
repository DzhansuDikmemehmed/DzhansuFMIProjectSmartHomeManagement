package org.fmi.SmartHomeDeviceManagementSystem.stepDefinitions;


import org.fmi.SmartHomeDeviceManagementSystem.entities.Role;
import org.fmi.SmartHomeDeviceManagementSystem.entities.User;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.RoleType;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.RoleRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.UserRepository;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.util.UUID;


import static org.assertj.core.api.Assertions.assertThat;


public class AuthorizationSteps {


    public static final int IP_MAX_OCTET = 200;


    public static final int MAC_BYTE_MAX = 256;


    @Autowired
    private TestRestTemplate restTemplate;


    private ResponseEntity<String> responseEntity;


    @Autowired
    private UserRepository userRepository;


    @Autowired
    private RoleRepository roleRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;


    private String jwtToken;


    private String deviceId;


    private String deviceGroupId;


    @Before
    public void setUp() {
        Role userRole = getUserRole(RoleType.ROLE_USER);


        Role adminRole = getUserRole(RoleType.ROLE_ADMIN);


        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User admin = getUser(adminRole);
            userRepository.save(admin);
        }
    }


    @Given("a user exists with email- {string} and password- {string}")
    public void a_user_exists(String email, String password) {
        String body = buildUserRegistrationBody(email, password);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> registerResponse = restTemplate.postForEntity("/auth/register", new HttpEntity<>(body, headers), String.class);
    }


    @Given("an admin creates a device")
    public void adminCreatesDevice() {
        loginUser("admin@example.com", "Password1!");


        String ip = getRandomIp();


        String mac = getRandomMac();


        String body = buildDeviceCreateBody(ip, mac);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> stringResponseEntity = restTemplate.postForEntity("/api/devices", new HttpEntity<>(body, headers), String.class);
        assertThat(stringResponseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String responseBody = stringResponseEntity.getBody();
        deviceId = getById(responseBody);
    }


    @Given("an admin creates a device group")
    public void adminCreatesDeviceGroup() {
        loginUser("admin@example.com", "Password1!");
        UUID randomUUID = UUID.randomUUID();
        String body = buildDeviceGroupCreateBody(randomUUID);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> stringResponseEntity = restTemplate.postForEntity("/api/device-groups", new HttpEntity<>(body, headers), String.class);
        assertThat(stringResponseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String responseEntityBody = stringResponseEntity.getBody();
        if (responseEntityBody != null && responseEntityBody.contains("\"id\":\"")) {
            this.deviceGroupId = getById(responseEntityBody);
        }
    }


    @When("the user logs in with username: {string} and password: {string}")
    public void loginUser(String email, String password) {
        String body = buildLoginUserBody(email, password);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.postForEntity("/auth/login", entity, String.class);
        String bodyResponse = responseEntity.getBody();
        if (bodyResponse != null && bodyResponse.contains("token")) {
            jwtToken = getJwtToken(bodyResponse);
        }
    }


    @When("the user attempts to create a device")
    public void theUserAttemptsToCreateADevice() {
        String ip = getRandomIp();
        String mac = getRandomMac();
        String body = buildDeviceCreateBody(ip, mac);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.postForEntity("/api/devices", entity, String.class);
    }


    @When("the user attempts to create a device group")
    public void theUserAttemptsToCreateADeviceGroup() {
        UUID randomId = UUID.randomUUID();
        String body = buildDeviceGroupCreateBody(randomId);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.postForEntity("/api/device-groups", entity, String.class);
    }


    @When("the user attempts to update the device firmware")
    public void userAttemptsToUpdateDeviceFirmware() {
        String body = buildUpdateDeviceBody();
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.exchange("/api/devices/" + deviceId + "/update-firmware", HttpMethod.PATCH, entity, String.class);
    }


    @When("the user updates the device")
    public void userUpdatesDevice() {
        String body = buildDeviceUpdateBody();
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.exchange("/api/devices/" + deviceId, HttpMethod.PUT, entity, String.class);
    }


    @When("the user updates the device group")
    public void userUpdatesDeviceGroup() {
        String body = buildUpdateDeviceGroupBody();
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.exchange("/api/device-groups/" + deviceGroupId, HttpMethod.PUT, entity, String.class);
    }


    @When("the user attempts to record a usage event")
    public void userRecordsUsageEvent() {
        String body = buildRecordUsageEventBody();
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        String endPoint = "/api/devices/" + deviceId + "/usage";
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.postForEntity(endPoint, entity, String.class);
    }


    @When("the user views the list of devices")
    public void theUserViewsTheListOfDevices() {
        sendGetWithJWT("/api/devices");
    }


    @When("the user views the device by id")
    public void theUserViewsDeviceById() {
        sendGetWithJWT("/api/devices/{id}");
    }


    @When("the user deletes the device")
    public void theUserDeletesTheDevice() {
        sendDeleteWithJWT("/api/devices/{id}");
    }


    @When("the user attempts to deactivate device")
    public void theUserDeactivateDevice() {
        sendPatchWithJWT("/api/devices/{id}/deactivate");
    }


    @When("the user attempts to activate device")
    public void theUserActivateDevice() {
        sendPatchWithJWT("/api/devices/{id}/activate");
    }


    @When("the user attempts to delete device group")
    public void theUserDeletesDeviceGroup() {
        sendDeleteWithJWT("/api/device-groups/{id}");
    }


    @When("the user attempts to activate all devices in device group")
    public void theUserActivatesAllDevicesInGroup() {
        sendPatchWithJWT("/api/device-groups/{id}/activate-all");
    }


    @When("the user attempts to deactivate all devices in device group")
    public void theUserDeactivatesAllDevicesInGroup() {
        sendPatchWithJWT("/api/device-groups/{id}/deactivate-all");
    }


    @When("the user attempts to get device statics by id")
    public void theUserGetDeviceStatisticsById() {
        sendGetWithJWT("/api/devices/{id}/statistics");
    }


    @When("the user attempts to generate daily reports")
    public void theUserGeneratesDailyReports() {
        sendGetWithJWT("/api/usage/reports/daily/{id}?date=2025-12-15");
    }


    @When("the user attempts to generate monthly reports")
    public void theUserGeneratesMonthlyReports() {
        sendGetWithJWT("/api/usage/reports/monthly/{id}?year=2025&month=12");
    }


    @When("the user attempts to get energy consumption data for specific device")
    public void theUserGetsEnergyConsumptionData() {
        sendGetWithJWT("/api/devices/{id}/statistics/energy?start=2025-12-01&end=2025-12-15");
    }


    @When("the user attempts to get inactive devices")
    public void theUserGetsInactiveDevices() {
        sendGetWithJWT("/api/usage/inactive-devices?threshold=30");
    }


    @When("the user attempts to generate comparative report")
    public void theUserGeneratesComparativeReport() {
        sendGetWithJWT("/api/statistics/energy/comparative/{id}?startCurrent=2025-12-01&endCurrent=2025-12-15&startPrevious=2025-11-01&endPrevious=2025-11-15");
    }


    @Then("the response status should be {int}.")
    public void verifyStatus(Integer expected) {
        assertThat(expected).isEqualTo(responseEntity.getStatusCode().value());
    }


    private Role getUserRole(RoleType roleUser) {
        return roleRepository.findByName(roleUser)
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName(roleUser);
                    return roleRepository.save(r);
                });
    }


    private void sendGetWithJWT(String endPoint) {
        endPoint = getValidEndPoint(endPoint);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        responseEntity = restTemplate.exchange(endPoint, HttpMethod.GET, entity, String.class);
    }


    private void sendPostWithJwt(String endPoint, String body) {
        endPoint = getValidEndPoint(endPoint);
        if (body.contains("{id}")) {
            body = getValidBody(body);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.postForEntity(endPoint, entity, String.class);
    }


    private void sendPatchWithBody(String endPoint, String body) {
        endPoint = getValidEndPoint(endPoint);
        if (body.contains("{id}")) {
            body = getValidBody(body);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.exchange(endPoint, HttpMethod.PATCH, entity, String.class);
    }


    private void sendPutWithJWT(String endPoint, String body) {
        endPoint = getValidEndPoint(endPoint);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        responseEntity = restTemplate.exchange(endPoint, HttpMethod.PUT, entity, String.class);
    }


    private void sendDeleteWithJWT(String endPoint) {
        endPoint = getValidEndPoint(endPoint);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        responseEntity = restTemplate.exchange(endPoint, HttpMethod.DELETE, entity, String.class);
    }


    private void sendPatchWithJWT(String endPoint) {
        endPoint = getValidEndPoint(endPoint);
        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", "access_token=" + jwtToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);
        responseEntity = restTemplate.exchange(endPoint, HttpMethod.PATCH, entity, String.class);
    }


    private User getUser(Role adminRole) {
        User admin = new User();
        admin.setFirstName("Admin");
        admin.setLastName("Admin");
        admin.setEmail("admin@example.com");
        admin.setPhoneNumber("0877765489");
        admin.setPassword(passwordEncoder.encode("Password1!"));
        admin.getRoles().add(adminRole);
        return admin;
    }


    private String buildUserRegistrationBody(String email, String password) {
        return """
                {
               "email": "%s",
               "password": "%s",
               "confirmPassword": "%s",
               "phoneNumber": "0877765489",
               "firstName": "Dzhansu",
               "lastName": "Dikmemehmed"
               }
               """.formatted(email, password, password);
    }


    private String buildDeviceCreateBody(String ip, String mac) {
        return """
               {
                 "name": "Test Device",
                 "deviceType": "LOCK",
                 "manufacturer": "Philips",
                 "deviceStatus": "ACTIVE",
                 "locationId": null,
                 "firmwareVersion": "v1.0.0",
                 "ipAddress": "%s",
                 "macAddress": "%s",
                 "installationDate": "2025-10-15",
                 "groupIds": []
               }
               """.formatted(ip, mac);
    }


    private String buildDeviceGroupCreateBody(UUID randomUUID) {
        return """
               {
                 "name": "Test Device Group - %s",
                 "description": "This is a test device group for authorization scenarios.",
                 "locationId": null,
                 "deviceIds": []
               }
               """.formatted(randomUUID);
    }


    private String buildLoginUserBody(String email, String password) {
        return """
               {
                   "email": "%s",
                   "password": "%s"
               }
               """.formatted(email, password);
    }


    private String buildUpdateDeviceBody() {
        return """
               {
                 "id": "%s",
                 "newFirmware": "v3.0.0"
               }
               """.formatted(deviceId);
    }


    private String buildDeviceUpdateBody() {
        return """
               {
                 "name": "Updated Device Name",
                 "manufacturer": "Updated Manufacturer",
                 "deviceStatus": "ACTIVE",
                 "locationId": null,
                 "firmwareVersion": "v2.0.0",
                 "installationDate": "2025-12-01",
                 "groupIds": []
               }
               """;
    }


    private String buildUpdateDeviceGroupBody() {
        return """
               {
                 "description": "Updated description for kitchen lights",
                 "locationId": null,
                 "deviceIds": []
               }
               """;
    }


    private String buildRecordUsageEventBody() {
        return """
               {
                   "deviceId": "%s",
                   "timestamp": "2025-12-15T12:00:00",
                   "operationType": "ON",
                   "energyConsumption": 3.5,
                   "runtime": "PT1H"
               }
               """.formatted(deviceId);
    }


    private String getById(String responseEntity) {
        return responseEntity.split("\"id\":\"")[1].split("\"")[0];
    }


    private String getValidEndPoint(String endPoint) {
        if (endPoint.contains("{id}")) {
            if (deviceId != null && (endPoint.contains("/devices") || endPoint.contains("reports") || endPoint.contains("energy"))) {
                endPoint = endPoint.replace("{id}", deviceId);
            } else if (deviceGroupId != null && endPoint.contains("/device-groups")) {
                endPoint = endPoint.replace("{id}", deviceGroupId);
            }
        }
        return endPoint;
    }


    private String getValidBody(String body) {
        if (deviceId != null) {
            body = body.replace("{id}", deviceId);
        } else if (deviceGroupId != null) {
            body = body.replace("{id}", deviceGroupId);
        }
        return body;
    }


    private String getJwtToken(String bodyResponse) {
        return bodyResponse.split("\"token\":\"")[1].split("\"")[0];
    }


    private String getRandomMac() {
        return String.format(
                "00:11:%02X:%02X:%02X:%02X",
                (int) (Math.random() * MAC_BYTE_MAX),
                (int) (Math.random() * MAC_BYTE_MAX),
                (int) (Math.random() * MAC_BYTE_MAX),
                (int) (Math.random() * MAC_BYTE_MAX)
        );
    }


    private String getRandomIp() {
        return String.format(
                "10.%d.%d.%d",
                (int) (Math.random() * IP_MAX_OCTET) + 1,
                (int) (Math.random() * IP_MAX_OCTET) + 1,
                (int) (Math.random() * IP_MAX_OCTET) + 1
        );
    }
}


