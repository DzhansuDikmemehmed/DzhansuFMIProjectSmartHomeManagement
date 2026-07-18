package org.fmi.SmartHomeDeviceManagementSystem.controllers;


import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceStatus.ACTIVE;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.LIGHT;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAccessDeniedHandler;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationEntryPoint;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationFilter;
import org.fmi.SmartHomeDeviceManagementSystem.config.RoleHierarchyConfig;
import org.fmi.SmartHomeDeviceManagementSystem.config.SecurityConfig;
import org.fmi.SmartHomeDeviceManagementSystem.services.DeviceGroupService;
import org.fmi.SmartHomeDeviceManagementSystem.services.JwtService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.device.DeviceResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.DeviceGroupUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceGroups.GroupStatisticsDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.DeviceGroupNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.DeviceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.List;
import java.util.UUID;


@WebMvcTest(DeviceGroupController.class)
@Import({SecurityConfig.class, RoleHierarchyConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
public class DeviceGroupControllerTest {


    @Autowired
    private MockMvc mockMvc;


    @Autowired
    private ObjectMapper objectMapper;


    @MockitoBean
    private DeviceGroupService deviceGroupService;


    @MockitoBean
    private JwtService jwtService;


    @MockitoBean
    private UserDetailsService userDetailsService;


    @Test
    @WithMockUser(roles = "ADMIN")
    void testRegisterDeviceGroup_shouldCreateDeviceGroup_whenAdminCreating() throws Exception {
        //Given
        DeviceGroupCreateDTO deviceGroupCreateDTO = createDeviceGroupCreateDTO(UUID.randomUUID());
        DeviceGroupResponseDTO deviceGroupResponseDTO = createDeviceGroupResponseDTO(UUID.randomUUID());
        when(deviceGroupService.createDeviceGroup(any(DeviceGroupCreateDTO.class)))
                .thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(post("/api/device-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceGroupCreateDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Living room lights"))
                .andExpect(jsonPath("$.description").value("Description for living room devices"))
                .andExpect(jsonPath("$.locationName").value("Living room"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testRegisterDeviceGroup_shouldNotCreateDeviceGroup_whenUserCreating() throws Exception {
        //Given
        DeviceGroupCreateDTO deviceGroupCreateDTO = createDeviceGroupCreateDTO(UUID.randomUUID());
        DeviceGroupResponseDTO deviceGroupResponseDTO = createDeviceGroupResponseDTO(UUID.randomUUID());
        when(deviceGroupService.createDeviceGroup(any(DeviceGroupCreateDTO.class)))
                .thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(post("/api/device-groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceGroupCreateDTO)))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetDeviceGroupById_shouldGetGroup_whenExistsAndRoleIsAdmin() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroupResponseDTO deviceGroupResponseDTO = createDeviceGroupResponseDTO(groupId);
        when(deviceGroupService.getDeviceGroupById(groupId)).thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(get("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(groupId.toString()))
                .andExpect(jsonPath("$.name").value("Living room lights"))
                .andExpect(jsonPath("$.description").value("Description for living room devices"));


        verify(deviceGroupService).getDeviceGroupById(groupId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetDeviceGroupById_shouldGetGroup_whenExistsAndRoleIsUser() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroupResponseDTO deviceGroupResponseDTO = createDeviceGroupResponseDTO(groupId);
        when(deviceGroupService.getDeviceGroupById(groupId)).thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(get("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(groupId.toString()))
                .andExpect(jsonPath("$.name").value("Living room lights"))
                .andExpect(jsonPath("$.description").value("Description for living room devices"));


        verify(deviceGroupService).getDeviceGroupById(groupId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetDeviceGroupById_shouldReturn404_whenDoesNotExists() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        when(deviceGroupService.getDeviceGroupById(groupId))
                .thenThrow(new DeviceGroupNotFoundException("Device group not found"));


        //When Then
        mockMvc.perform(get("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());


        verify(deviceGroupService).getDeviceGroupById(groupId);
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateDeviceGroup_shouldUpdate_whenAdminUpdatingFields() throws Exception {
        // Given
        UUID groupId = UUID.randomUUID();
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = getDeviceGroupUpdateDTO();
        DeviceGroupResponseDTO deviceGroupResponseDTO = getDeviceGroupResponseDTO(groupId);
        when(deviceGroupService.updateDeviceGroup(groupId, deviceGroupUpdateDTO))
                .thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(put("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceGroupUpdateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Group Name"))
                .andExpect(jsonPath("$.description").value("This is an updated description for the device group in the system."))
                .andExpect(jsonPath("$.locationName").value("Living Room"))
                .andExpect(jsonPath("$.deviceNames[0]").value("Ceiling Lamp"))
                .andExpect(jsonPath("$.deviceNames[1]").value("Table Lamp"));


        verify(deviceGroupService).updateDeviceGroup(groupId, deviceGroupUpdateDTO);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testUpdateDeviceGroup_shouldNotUpdate_whenUserUpdatingFields() throws Exception {
        // Given
        UUID groupId = UUID.randomUUID();
        DeviceGroupUpdateDTO deviceGroupUpdateDTO = getDeviceGroupUpdateDTO();
        DeviceGroupResponseDTO deviceGroupResponseDTO = getDeviceGroupResponseDTO(groupId);
        when(deviceGroupService.updateDeviceGroup(groupId, deviceGroupUpdateDTO))
                .thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(put("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceGroupUpdateDTO)))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateDeviceGroup_shouldReturn404_whenGroupNotFound() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        DeviceGroupUpdateDTO updateDTO = new DeviceGroupUpdateDTO(
                "This group controls all smart lights in the living room",
                UUID.randomUUID(),
                List.of());
        when(deviceGroupService.updateDeviceGroup(groupId, updateDTO))
                .thenThrow(new DeviceGroupNotFoundException("Device group not found"));


        //When Then
        mockMvc.perform(put("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isNotFound());


        verify(deviceGroupService).updateDeviceGroup(groupId, updateDTO);
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteDeviceGroup_shouldDeleteGroup_whenExistsRoleAdmin() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doNothing().when(deviceGroupService).deleteDeviceGroup(groupId);


        //When Then
        mockMvc.perform(delete("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());


        verify(deviceGroupService).deleteDeviceGroup(groupId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testDeleteDeviceGroup_shouldNotDeleteGroup_whenExistsRoleUser() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doNothing().when(deviceGroupService).deleteDeviceGroup(groupId);


        //When Then
        mockMvc.perform(delete("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteDeviceGroup_shouldReturn404_whenNotExists() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doThrow(new DeviceGroupNotFoundException("Device group not found"))
                .when(deviceGroupService).deleteDeviceGroup(groupId);


        //When Then
        mockMvc.perform(delete("/api/device-groups/{id}", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());


        verify(deviceGroupService).deleteDeviceGroup(groupId);
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testAddDevicesToGroup_shouldAddDevices_whenExistRoleAdmin() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        List<UUID> deviceIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        DeviceGroupResponseDTO deviceGroupResponseDTO = getGroupResponseDTO(groupId);
        when(deviceGroupService.addDevicesToGroup(groupId, deviceIds)).thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(post("/api/device-groups/{groupId}/devices", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceIds))).andExpect(jsonPath("$.id").value(groupId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Living Room Lights"))
                .andExpect(jsonPath("$.deviceNames[0]").value("Ceiling Lamp"))
                .andExpect(jsonPath("$.deviceNames[1]").value("Table Lamp"));


        verify(deviceGroupService).addDevicesToGroup(groupId, deviceIds);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testAddDevicesToGroup_shouldNotAddDevices_whenExistRoleUser() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        List<UUID> deviceIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        DeviceGroupResponseDTO deviceGroupResponseDTO = getGroupResponseDTO(groupId);
        when(deviceGroupService.addDevicesToGroup(groupId, deviceIds)).thenReturn(deviceGroupResponseDTO);


        //When Then
        mockMvc.perform(post("/api/device-groups/{groupId}/devices", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceIds)))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testAddDevicesToGroup_shouldReturnNotFound_whenGroupDoesNotExist() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        List<UUID> deviceIds = List.of(UUID.randomUUID(), UUID.randomUUID());
        doThrow(new DeviceGroupNotFoundException("Device group not found"))
                .when(deviceGroupService).addDevicesToGroup(eq(groupId), anyList());


        //When Then
        mockMvc.perform(post("/api/device-groups/{groupId}/devices", groupId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceIds)))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteDevicesFromGroup_shouldDeleteDevices_whenExistsRoleAdmin() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        doNothing().when(deviceGroupService).deleteDeviceFromGroup(groupId, deviceId);


        //When Then
        mockMvc.perform(delete("/api/device-groups/{id}/devices/{deviceId}", groupId, deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());


        verify(deviceGroupService).deleteDeviceFromGroup(groupId, deviceId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testDeleteDevicesFromGroup_shouldNotDeleteDevices_whenExistsRoleUser() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        doNothing().when(deviceGroupService).deleteDeviceFromGroup(groupId, deviceId);


        //When Then
        mockMvc.perform(delete("/api/device-groups/{id}/devices/{deviceId}", groupId, deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteDeviceFromGroup_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        doThrow(new DeviceNotFoundException("Device not found"))
                .when(deviceGroupService).deleteDeviceFromGroup(eq(groupId), eq(deviceId));


        //When Then
        mockMvc.perform(delete("/api/device-groups/{id}/devices/{deviceId}", groupId, deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testActivateAllDevicesInGroup_shouldActivateALlDevices_whenAdminActivating() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doNothing().when(deviceGroupService).activateAllDevices(groupId);


        //When Then
        mockMvc.perform(patch("/api/device-groups/{id}/activate-all", groupId)
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk());


        verify(deviceGroupService).activateAllDevices(groupId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testActivateAllDevicesInGroup_shouldActivateALlDevices_whenUserActivating() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doNothing().when(deviceGroupService).activateAllDevices(groupId);


        //When Then
        mockMvc.perform(patch("/api/device-groups/{id}/activate-all", groupId)
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeactivateAllDevicesInGroup_shouldDeactivateDevices_whenDeactivatingRoleAdmin() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doNothing().when(deviceGroupService).deactivateAllDevices(groupId);


        //When Then
        mockMvc.perform(patch("/api/device-groups/{id}/deactivate-all", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());


        verify(deviceGroupService).deactivateAllDevices(groupId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testDeactivateAllDevicesInGroup_shouldNotDeactivateDevices_whenDeactivatingRoleUser() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doNothing().when(deviceGroupService).deactivateAllDevices(groupId);


        //When Then
        mockMvc.perform(patch("/api/device-groups/{id}/deactivate-all", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testActivateAllDevicesInGroup_shouldReturn404_whenGroupNotFound() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doThrow(new DeviceGroupNotFoundException("Device group not found"))
                .when(deviceGroupService).activateAllDevices(groupId);


        //When Then
        mockMvc.perform(patch("/api/device-groups/{id}/activate-all", groupId)
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeactivateAllDevicesInGroup_shouldReturn404_whenGroupNotFound() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        doThrow(new DeviceGroupNotFoundException("Device group not found"))
                .when(deviceGroupService).deactivateAllDevices(groupId);


        //When Then
        mockMvc.perform(patch("/api/device-groups/{id}/deactivate-all", groupId)
                .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testCalculateDeviceStatistics_shouldCReturnStatistics_whenCalculatingRoleAdmin() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        GroupStatisticsDTO groupStatisticsDTO = new GroupStatisticsDTO(
                groupId,
                "Lights",
                6,
                3,
                15.0,
                20
        );
        when(deviceGroupService.calculateGroupStatistics(groupId)).thenReturn(groupStatisticsDTO);


        //When Then
        mockMvc.perform(get("/api/device-groups/{id}/statistics", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupName").value("Lights"))
                .andExpect(jsonPath("$.groupId").value(groupId.toString()))
                .andExpect(jsonPath("$.totalDevices").value(6))
                .andExpect(jsonPath("$.totalEnergyConsumption").value(15.0));


        verify(deviceGroupService).calculateGroupStatistics(groupId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testCalculateDeviceStatistics_shouldCReturnStatistics_whenCalculatingRoleUser() throws Exception {
        //Given
        UUID groupId = UUID.randomUUID();
        GroupStatisticsDTO groupStatisticsDTO = new GroupStatisticsDTO(
                groupId,
                "Lights",
                6,
                3,
                15.0,
                20
        );
        when(deviceGroupService.calculateGroupStatistics(groupId)).thenReturn(groupStatisticsDTO);


        //When Then
        mockMvc.perform(get("/api/device-groups/{id}/statistics", groupId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupName").value("Lights"))
                .andExpect(jsonPath("$.groupId").value(groupId.toString()))
                .andExpect(jsonPath("$.totalDevices").value(6))
                .andExpect(jsonPath("$.totalEnergyConsumption").value(15.0));


        verify(deviceGroupService).calculateGroupStatistics(groupId);
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllDeviceGroups_shouldGiveAllGroups_whenGettingRoleAdmin() throws Exception {
        //Given
        DeviceGroupResponseDTO firstDeviceGroupResponseDTO = new DeviceGroupResponseDTO(
                UUID.randomUUID(),
                "Living Room",
                "Lights in living room",
                "Living Room",
                List.of("Ceiling Lamp")
        );
        DeviceGroupResponseDTO secondDeviceGroupResponseDTO = new DeviceGroupResponseDTO(
                UUID.randomUUID(),
                "Bedroom",
                "Lights in bedroom",
                "Bedroom",
                List.of("Bedside Lamp")
        );
        when(deviceGroupService.getAllDeviceGroups()).thenReturn(List.of(firstDeviceGroupResponseDTO, secondDeviceGroupResponseDTO));


        //When Then
        mockMvc.perform(get("/api/device-groups")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Living Room"))
                .andExpect(jsonPath("$[1].name").value("Bedroom"));


        verify(deviceGroupService).getAllDeviceGroups();
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetAllDeviceGroups_shouldGiveAllGroups_whenGettingRoleUser() throws Exception {
        //Given
        DeviceGroupResponseDTO firstDeviceGroupResponseDTO = createDeviceGroupResponseDTO(UUID.randomUUID());
        DeviceGroupResponseDTO secondDeviceGroupResponseDTO = createDeviceGroupResponseDTO(UUID.randomUUID());
        when(deviceGroupService.getAllDeviceGroups()).thenReturn(List.of(firstDeviceGroupResponseDTO, secondDeviceGroupResponseDTO));


        //When Then
        mockMvc.perform(get("/api/device-groups")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Living room lights"))
                .andExpect(jsonPath("$[1].locationName").value("Living room"));


        verify(deviceGroupService).getAllDeviceGroups();
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetGroupsDeviceByGroupName_shouldListAllDevices_whenSearchByGroupNameRoleAdmin() throws Exception {
        //Given
        String groupName = "Living Room Devices";
        DeviceResponseDTO firstDeviceResponseDTO = new DeviceResponseDTO(
                UUID.randomUUID(),
                "Ceiling Lamp",
                LIGHT,
                ACTIVE,
                "Philips",
                "1.0",
                null,
                "192.168.1.2",
                "AA:BB:CC:DD:EE:FF",
                "Living Room",
                List.of("Living Room Devices"),
                null,
                List.of()
        );


        DeviceResponseDTO secondDeviceResponseDTO = new DeviceResponseDTO(
                UUID.randomUUID(),
                "Table Lamp",
                LIGHT,
                ACTIVE,
                "Philips",
                "1.0",
                null,
                "192.168.1.2",
                "AA:BB:CC:DD:EE:FF",
                "Living Room",
                List.of("Living Room Devices"),
                null,
                List.of()
        );
        when(deviceGroupService.getDevicesByGroupName(groupName))
                .thenReturn(List.of(firstDeviceResponseDTO, secondDeviceResponseDTO));




        //When Then
        mockMvc.perform(get("/api/device-groups/by-name")
                        .param("groupName", groupName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ceiling Lamp"))
                .andExpect(jsonPath("$[1].name").value("Table Lamp"));


        verify(deviceGroupService).getDevicesByGroupName(groupName);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetGroupsDeviceByGroupName_shouldListAllDevices_whenSearchByGroupNameRoleUser() throws Exception {
        //Given
        String groupName = "Living Room Devices";
        DeviceResponseDTO firstDeviceResponseDTO = new DeviceResponseDTO(
                UUID.randomUUID(),
                "Ceiling Lamp",
                LIGHT,
                ACTIVE,
                "Philips",
                "1.0",
                null,
                "192.168.1.2",
                "AA:BB:CC:DD:EE:FF",
                "Living Room",
                List.of("Living Room Devices"),
                null,
                List.of()
        );


        DeviceResponseDTO secondDeviceResponseDTO = new DeviceResponseDTO(
                UUID.randomUUID(),
                "Table Lamp",
                LIGHT,
                ACTIVE,
                "Philips",
                "1.0",
                null,
                "192.168.1.2",
                "AA:BB:CC:DD:EE:FF",
                "Living Room",
                List.of("Living Room Devices"),
                null,
                List.of()
        );
        when(deviceGroupService.getDevicesByGroupName(groupName))
                .thenReturn(List.of(firstDeviceResponseDTO, secondDeviceResponseDTO));




        //When Then
        mockMvc.perform(get("/api/device-groups/by-name")
                        .param("groupName", groupName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ceiling Lamp"))
                .andExpect(jsonPath("$[1].name").value("Table Lamp"));


        verify(deviceGroupService).getDevicesByGroupName(groupName);
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetGroupsDeviceByGroupName_shouldReturn404_whenNoDevicesFound() throws Exception {
        //Given
        String groupName = "Nonexistent group";
        when(deviceGroupService.getDevicesByGroupName(groupName))
                .thenThrow(new DeviceGroupNotFoundException("No devices found for group name: " + groupName));


        //When Then
        mockMvc.perform(get("/api/device-groups/by-name")
                        .param("groupName", groupName)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No devices found for group name: " + groupName));
    }


    private DeviceGroupCreateDTO createDeviceGroupCreateDTO(UUID locationId) {
        return new DeviceGroupCreateDTO(
                "Living Room Group",
                "This group controls all smart lights in the living room",
                locationId,
                List.of()
        );
    }


    private DeviceGroupResponseDTO createDeviceGroupResponseDTO(UUID groupId) {
        return new DeviceGroupResponseDTO(
                groupId,
                "Living room lights",
                "Description for living room devices",
                "Living room",
                List.of());
    }


    private DeviceGroupUpdateDTO getDeviceGroupUpdateDTO() {
        return new DeviceGroupUpdateDTO(
                "This group controls all smart lights in the living room",
                UUID.randomUUID(),
                List.of(UUID.randomUUID(), UUID.randomUUID())
        );
    }


    private DeviceGroupResponseDTO getDeviceGroupResponseDTO(UUID groupId) {
        return new DeviceGroupResponseDTO(
                groupId,
                "Group Name",
                "This is an updated description for the device group in the system.",
                "Living Room",
                List.of("Ceiling Lamp", "Table Lamp")
        );
    }


    private DeviceGroupResponseDTO getGroupResponseDTO(UUID groupId) {
        return new DeviceGroupResponseDTO(
                groupId,
                "Living Room Lights",
                "Group controlling all living room lights",
                "Living Room",
                List.of("Ceiling Lamp", "Table Lamp")
        );
    }
}


