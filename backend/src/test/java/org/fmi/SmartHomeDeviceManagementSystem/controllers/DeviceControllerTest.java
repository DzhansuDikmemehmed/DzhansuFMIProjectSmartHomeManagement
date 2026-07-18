package org.fmi.SmartHomeDeviceManagementSystem.controllers;


import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.*;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.LIGHT;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.LOCK;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAccessDeniedHandler;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationEntryPoint;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationFilter;
import org.fmi.SmartHomeDeviceManagementSystem.config.RoleHierarchyConfig;
import org.fmi.SmartHomeDeviceManagementSystem.config.SecurityConfig;
import org.fmi.SmartHomeDeviceManagementSystem.services.DeviceService;
import org.fmi.SmartHomeDeviceManagementSystem.services.JwtService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.FirmwareUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.*;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.List;
import java.util.UUID;


@WebMvcTest(DeviceController.class)
@Import({SecurityConfig.class, RoleHierarchyConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
public class DeviceControllerTest {


    @Autowired
    private MockMvc mockMvc;


    @MockitoBean
    private DeviceService deviceService;


    @Autowired
    private ObjectMapper objectMapper;


    @MockitoBean
    private JwtService jwtService;


    @MockitoBean
    private UserDetailsService userDetailsService;


    @Test
    @WithMockUser(roles = "ADMIN")
    void testRegisterDevice_shouldCreate_whenAdminIsCreating() throws Exception {
        // Given
        DeviceCreateDTO createDTO = createDeviceCreateDTO();
        DeviceResponseDTO responseDTO = createDeviceResponseDTO();
        when(deviceService.createDevice(Mockito.any(DeviceCreateDTO.class)))
                .thenReturn(responseDTO);


        // When & Then
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Smart Light"))
                .andExpect(jsonPath("$.deviceType").value("LIGHT"))
                .andExpect(jsonPath("$.deviceStatus").value("ACTIVE"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testRegisterDevice_shouldNotCreate_whenUserIsCreating() throws Exception {
        // Given
        DeviceCreateDTO createDTO = createDeviceCreateDTO();
        DeviceResponseDTO responseDTO = createDeviceResponseDTO();
        when(deviceService.createDevice(Mockito.any(DeviceCreateDTO.class)))
                .thenReturn(responseDTO);


        // When & Then
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetAllDevices_shouldReturnAllDevices_whenUserGetAllDevicesFiltered() throws Exception {
        //Given
        DeviceResponseDTO deviceResponseDTO = createDeviceResponseDTO();
        when(deviceService.getAllDevicesFiltered(ACTIVE, LIGHT)).thenReturn(List.of(deviceResponseDTO));


        //When Then
        mockMvc.perform(get("/api/devices")
                        .param("deviceStatus", "ACTIVE")
                        .param("deviceType", "LIGHT")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"))
                .andExpect(jsonPath("$[0].deviceStatus").value("ACTIVE"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllDevices_shouldReturnAllDevices_whenAdminGetAllDevicesFiltered() throws Exception {
        // Given
        DeviceResponseDTO deviceResponseDTO = createDeviceResponseDTO();
        when(deviceService.getAllDevicesFiltered(ACTIVE, LIGHT)).thenReturn(List.of(deviceResponseDTO));


        // When Then
        mockMvc.perform(get("/api/devices")
                        .param("deviceStatus", "ACTIVE")
                        .param("deviceType", "LIGHT")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"))
                .andExpect(jsonPath("$[0].deviceStatus").value("ACTIVE"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetAllDevices_shouldReturnFilteredDevices_whenUserFilterByStatus() throws Exception {
        // Given
        DeviceResponseDTO firstDeviceResponseDTO = createDeviceResponseDTO();
        DeviceResponseDTO secondDeviceResponseDTO = new DeviceResponseDTO(
                UUID.randomUUID(),
                "Smart Lock",
                LOCK,
                ACTIVE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.getAllDevicesFiltered(ACTIVE, null))
                .thenReturn(List.of(firstDeviceResponseDTO, secondDeviceResponseDTO));


        // When Then
        mockMvc.perform(get("/api/devices")
                        .param("deviceStatus", "ACTIVE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"))
                .andExpect(jsonPath("$[1].deviceType").value("LOCK"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllDevices_shouldReturnFilteredDevices_whenAdminFilterByStatus() throws Exception {
        // Given
        DeviceResponseDTO firstDeviceResponseDTO = createDeviceResponseDTO();
        DeviceResponseDTO secondDeviceResponseDTO = new DeviceResponseDTO(
                UUID.randomUUID(),
                "Smart Lock",
                LOCK,
                ACTIVE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.getAllDevicesFiltered(ACTIVE, null))
                .thenReturn(List.of(firstDeviceResponseDTO, secondDeviceResponseDTO));


        // When Then
        mockMvc.perform(get("/api/devices")
                        .param("deviceStatus", "ACTIVE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"))
                .andExpect(jsonPath("$[1].deviceType").value("LOCK"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetDeviceById_shouldReturnDevice_whenUserSearchingById() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                id,
                "LOCK",
                LOCK,
                ACTIVE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.getDeviceById(id)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(get("/api/devices/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("LOCK"))
                .andExpect(jsonPath("$.deviceStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.id").value(id.toString()));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetDeviceById_shouldReturnDevice_whenAdminSearchingById() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                id,
                "LOCK",
                LOCK,
                ACTIVE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.getDeviceById(id)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(get("/api/devices/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("LOCK"))
                .andExpect(jsonPath("$.deviceStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.id").value(id.toString()));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateDevice_shouldUpdate_whenAdminUpdatingFields() throws Exception {
        // Given
        UUID deviceId = UUID.randomUUID();
        DeviceUpdateDTO deviceUpdateDTO = createDeviceUpdateDTO();
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                deviceId,
                "Updated Light",
                LIGHT,
                ACTIVE,
                "Light OOD",
                "2.0",
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.updateDevice(Mockito.eq(deviceId), Mockito.any(DeviceUpdateDTO.class)))
                .thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(put("/api/devices/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceUpdateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Light"))
                .andExpect(jsonPath("$.deviceStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.firmwareVersion").value("2.0"))
                .andExpect(jsonPath("$.manufacturer").value("Light OOD"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testUpdateDevice_shouldNotUpdate_whenUserUpdatingFields() throws Exception {
        // Given
        UUID deviceId = UUID.randomUUID();
        DeviceUpdateDTO deviceUpdateDTO = createDeviceUpdateDTO();
        DeviceResponseDTO deviceResponseDTO = createDeviceResponseDTO();
        when(deviceService.updateDevice(Mockito.eq(deviceId), Mockito.any(DeviceUpdateDTO.class)))
                .thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(put("/api/devices/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceUpdateDTO)))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateStatus_shouldUpdate_whenAdminUpdating() throws Exception {
        // Given
        UUID deviceId = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                deviceId,
                "LOCK",
                LOCK,
                ACTIVE,
                "Light OOD",
                "2.0",
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.updateStatus(deviceId, ACTIVE)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/status", deviceId)
                        .param("deviceStatus", "ACTIVE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.deviceType").value("LOCK"))
                .andExpect(jsonPath("$.name").value("LOCK"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testUpdateStatus_shouldNotUpdate_whenUserUpdating() throws Exception {
        // Given
        UUID deviceId = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = createDeviceResponseDTO();
        when(deviceService.updateStatus(deviceId, ACTIVE)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/status", deviceId)
                        .param("deviceStatus", "ACTIVE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteDevice_shouldDelete_whenAdminDeleting() throws Exception {
        // Given
        UUID deviceId = UUID.randomUUID();
        doNothing().when(deviceService).deleteDevice(deviceId);


        // When Then
        mockMvc.perform(delete("/api/devices/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }


    @Test
    @WithMockUser(roles = "USER")
    void testDeleteDevice_shouldNotDelete_whenUserDeleting() throws Exception {
        // Given
        UUID deviceId = UUID.randomUUID();
        doNothing().when(deviceService).deleteDevice(deviceId);


        // When Then
        mockMvc.perform(delete("/api/devices/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateFirmware_shouldUpdateFirmware_whenIdsMatchAndRoleAdmin() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        FirmwareUpdateDTO firmwareUpdateDTO = new FirmwareUpdateDTO(
                id,
                "2.0");
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                id,
                null,
                null,
                null,
                null,
                "2.0",
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.updateFirmware(Mockito.any(FirmwareUpdateDTO.class))).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/update-firmware", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firmwareUpdateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firmwareVersion").value("2.0"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testUpdateFirmware_shouldNotUpdateFirmware_whenIdsMatchAndRoleUser() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        FirmwareUpdateDTO firmwareUpdateDTO = new FirmwareUpdateDTO(
                id,
                "2.0");
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(
                id,
                null,
                null,
                null,
                null,
                "2.0",
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.updateFirmware(Mockito.any(FirmwareUpdateDTO.class))).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/update-firmware", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firmwareUpdateDTO)))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testActivateDevice_shouldUpdateStatusActive_whenAdminActivating() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = createDeviceResponseDTO();
        when(deviceService.updateStatus(id, ACTIVE)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/activate", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceStatus").value("ACTIVE"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testActivateDevice_shouldNotUpdateStatusActive_whenUserActivating() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = createDeviceResponseDTO();
        when(deviceService.updateStatus(id, ACTIVE)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/activate", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeactivateDevice_shouldUpdateStatusInactive_whenAdminDeactivating() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(id,
                null,
                null,
                INACTIVE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.updateStatus(id, INACTIVE)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/deactivate", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviceStatus").value("INACTIVE"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testDeactivateDevice_shouldNotUpdateStatusInactive_whenUserDeactivating() throws Exception {
        // Given
        UUID id = UUID.randomUUID();
        DeviceResponseDTO deviceResponseDTO = new DeviceResponseDTO(id,
                null,
                null,
                INACTIVE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
        when(deviceService.updateStatus(id, INACTIVE)).thenReturn(deviceResponseDTO);


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/deactivate", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testHandleDeviceNotFoundException_shouldReturn404_whenDeviceNotFoundWithRoleAdmin() throws Exception {
        // Given
        UUID nonExistingId = UUID.randomUUID();
        when(deviceService.getDeviceById(nonExistingId))
                .thenThrow(new DeviceNotFoundException("Device not found"));


        // When Then
        mockMvc.perform(get("/api/devices/{id}", nonExistingId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Device not found"))
                .andExpect(jsonPath("$.path").value("/api/devices/" + nonExistingId));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testHandleDeviceNotFoundException_shouldReturn404_whenDeviceNotFoundWithRoleUser() throws Exception {
        // Given
        UUID nonExistingId = UUID.randomUUID();
        when(deviceService.getDeviceById(nonExistingId))
                .thenThrow(new DeviceNotFoundException("Device not found"));


        // When Then
        mockMvc.perform(get("/api/devices/{id}", nonExistingId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Device not found"))
                .andExpect(jsonPath("$.path").value("/api/devices/" + nonExistingId));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testHandleDeviceGroupNotFound_shouldReturn404_whenDeviceGroupNotFoundWhenRoleAdmin() throws Exception {
        // Given
        UUID nonExistingId = UUID.randomUUID();
        DeviceCreateDTO deviceCreateDTO = createDeviceCreateDTO();
        when(deviceService.createDevice(deviceCreateDTO))
                .thenThrow(new DeviceGroupNotFoundException("Device group not found"));


        // When Then
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceCreateDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Device group not found"))
                .andExpect(jsonPath("$.path").value("/api/devices"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testHandleMethodArgumentNotFoundException_shouldReturn400_whenValidationFails() throws Exception {
        // Given
        DeviceCreateDTO invalidDTO = new DeviceCreateDTO(
                null,
                LIGHT,
                "DefaultManufacturer",
                ACTIVE,
                null,
                null,
                "192.168.0.10",
                "AA:BB:CC:DD:EE:FF",
                null,
                List.of());


        // When Then
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("400"))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.fieldErrors").isArray())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"))
                .andExpect(jsonPath("$.fieldErrors[0].message").exists());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testHandleDataIntegrityViolationException_shouldReturn400_whenDataIntegrityViolation() throws Exception {
        // Given
        DeviceCreateDTO deviceCreateDTO = createDeviceCreateDTO();
        when(deviceService.createDevice(Mockito.any(DeviceCreateDTO.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry"));


        // When Then
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceCreateDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Duplicate entry"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testHandleLocationNotFoundException_shouldReturn404_whenLocationNotFound() throws Exception {
        // Given
        UUID invalidLocationId = UUID.randomUUID();
        when(deviceService.createDevice(any()))
                .thenThrow(new LocationNotFoundException("Location not found for ID: "
                        + invalidLocationId));
        DeviceCreateDTO dto = createDeviceCreateDTO();


        // When Then
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Location not found for ID: " + invalidLocationId))
                .andExpect(jsonPath("$.path").value("/api/devices"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testHandleDuplicateDeviceException_shouldReturnConflict_whenDeviceExists() throws Exception {
        // Given
        DeviceCreateDTO deviceCreateDTO = createDeviceCreateDTO();
        when(deviceService.createDevice(any(DeviceCreateDTO.class)))
                .thenThrow(new DuplicateDeviceException(
                        "Device with this MAC address already exists."));


        // When Then
        mockMvc.perform(post("/api/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceCreateDTO)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value("409"))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Device with this MAC address already exists."));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testHandleInvalidDeviceStatusException_shouldReturn400_whenInvalidTransition() throws Exception {
        // Given
        UUID uuid = UUID.randomUUID();
        Mockito.when(deviceService.updateStatus(eq(uuid), eq(MAINTENANCE)))
                .thenThrow(new InvalidDeviceStatusException(
                        "Invalid status transition: INACTIVE → MAINTENANCE"));


        // When Then
        mockMvc.perform(patch("/api/devices/{id}/status", uuid)
                        .param("deviceStatus", "MAINTENANCE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("400"))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Invalid status transition: INACTIVE → MAINTENANCE"))
                .andExpect(jsonPath("$.path").value("/api/devices/" + uuid + "/status"))
                .andExpect(jsonPath("$.localDateTime").exists());
    }


    private DeviceCreateDTO createDeviceCreateDTO() {
        return new DeviceCreateDTO("Lock",
                LIGHT,
                "DefaultManufacturer",
                ACTIVE,
                null,
                null,
                "192.168.0.10",
                "AA:BB:CC:DD:EE:FF",
                null,
                List.of());
    }


    private DeviceResponseDTO createDeviceResponseDTO() {
        return new DeviceResponseDTO(
                UUID.randomUUID(),
                "Smart Light",
                LIGHT,
                ACTIVE,
                null,
                null,
                null,
                null,
                null,
                null,
                List.of(),
                null,
                List.of());
    }


    private DeviceUpdateDTO createDeviceUpdateDTO() {
        return new DeviceUpdateDTO(
                "Updated Light",
                "Light OOD",
                ACTIVE,
                null,
                "2.0",
                null,
                List.of());
    }
}


