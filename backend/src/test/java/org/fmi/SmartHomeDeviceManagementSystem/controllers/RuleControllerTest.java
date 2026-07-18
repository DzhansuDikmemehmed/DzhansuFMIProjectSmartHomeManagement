package org.fmi.SmartHomeDeviceManagementSystem.controllers;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ActionType.TURN_OFF;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ConditionType.TIME;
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
import org.fmi.SmartHomeDeviceManagementSystem.services.JwtService;
import org.fmi.SmartHomeDeviceManagementSystem.services.RuleService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ActionRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ConditionRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.DeviceNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.RuleNotFoundException;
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

@WebMvcTest(RuleController.class)
@Import({SecurityConfig.class, RoleHierarchyConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
public class RuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RuleService ruleService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateRule_shouldCreateRule_whenAdminCreating() throws Exception {
        //Given
        RuleCreateDTO ruleCreateDTO = createRuleCreateDTO();
        RuleResponseDTO ruleResponseDTO = createRuleResponseDTO(UUID.randomUUID());
        when(ruleService.createRule(any(RuleCreateDTO.class))).thenReturn(ruleResponseDTO);

        //When Then
        mockMvc.perform(post("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleCreateDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Turn off lights at night"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testCreateRule_shouldNotCreateRule_whenUserCreating() throws Exception {
        //Given
        RuleCreateDTO ruleCreateDTO = createRuleCreateDTO();
        when(ruleService.createRule(any(RuleCreateDTO.class))).thenReturn(createRuleResponseDTO(UUID.randomUUID()));

        //When Then
        mockMvc.perform(post("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleCreateDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateRule_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        RuleCreateDTO ruleCreateDTO = createRuleCreateDTO();
        when(ruleService.createRule(any(RuleCreateDTO.class)))
                .thenThrow(new DeviceNotFoundException("Device not found"));

        //When Then
        mockMvc.perform(post("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleCreateDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetRuleById_shouldGetRule_whenExistsRoleAdmin() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        RuleResponseDTO ruleResponseDTO = createRuleResponseDTO(ruleId);
        when(ruleService.getRuleById(ruleId)).thenReturn(ruleResponseDTO);

        //When Then
        mockMvc.perform(get("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ruleId.toString()))
                .andExpect(jsonPath("$.name").value("Turn off lights at night"));

        verify(ruleService).getRuleById(ruleId);
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetRuleById_shouldGetRule_whenExistsRoleUser() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        RuleResponseDTO ruleResponseDTO = createRuleResponseDTO(ruleId);
        when(ruleService.getRuleById(ruleId)).thenReturn(ruleResponseDTO);

        //When Then
        mockMvc.perform(get("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ruleId.toString()));


        verify(ruleService).getRuleById(ruleId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetRuleById_shouldReturn404_whenNotExists() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        when(ruleService.getRuleById(ruleId)).thenThrow(new RuleNotFoundException("Rule not found"));

        //When Then
        mockMvc.perform(get("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        verify(ruleService).getRuleById(ruleId);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllRules_shouldReturnAllRules_whenGettingRoleAdmin() throws Exception {
        //Given
        RuleResponseDTO firstRule = createRuleResponseDTO(UUID.randomUUID());
        RuleResponseDTO secondRule = createRuleResponseDTO(UUID.randomUUID());
        when(ruleService.getAllRules()).thenReturn(List.of(firstRule, secondRule));

        //When Then
        mockMvc.perform(get("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));

        verify(ruleService).getAllRules();
    }

    @Test
    @WithMockUser(roles = "USER")
    void testGetAllRules_shouldReturnAllRules_whenGettingRoleUser() throws Exception {
        //Given
        when(ruleService.getAllRules()).thenReturn(List.of(createRuleResponseDTO(UUID.randomUUID())));

        //When Then
        mockMvc.perform(get("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(1));

        verify(ruleService).getAllRules();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateRule_shouldUpdate_whenAdminUpdating() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        RuleUpdateDTO ruleUpdateDTO = createRuleUpdateDTO();
        RuleResponseDTO ruleResponseDTO = createRuleResponseDTO(ruleId);
        when(ruleService.updateRule(eq(ruleId), any(RuleUpdateDTO.class))).thenReturn(ruleResponseDTO);

        //When Then
        mockMvc.perform(put("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleUpdateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Turn off lights at night"));

        verify(ruleService).updateRule(eq(ruleId), any(RuleUpdateDTO.class));
    }

    @Test
    @WithMockUser(roles = "USER")
    void testUpdateRule_shouldNotUpdate_whenUserUpdating() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        RuleUpdateDTO ruleUpdateDTO = createRuleUpdateDTO();

        //When Then
        mockMvc.perform(put("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleUpdateDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateRule_shouldReturn404_whenRuleNotFound() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        RuleUpdateDTO ruleUpdateDTO = createRuleUpdateDTO();
        when(ruleService.updateRule(eq(ruleId), any(RuleUpdateDTO.class)))
                .thenThrow(new RuleNotFoundException("Rule not found"));

        //When Then
        mockMvc.perform(put("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ruleUpdateDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteRule_shouldDeleteRule_whenExistsRoleAdmin() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        doNothing().when(ruleService).deleteRule(ruleId);

        //When Then
        mockMvc.perform(delete("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(ruleService).deleteRule(ruleId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDeleteRule_shouldNotDeleteRule_whenExistsRoleUser() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();

        //When Then
        mockMvc.perform(delete("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteRule_shouldReturn404_whenNotExists() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        doThrow(new RuleNotFoundException("Rule not found")).when(ruleService).deleteRule(ruleId);

        //When Then
        mockMvc.perform(delete("/api/rules/{id}", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testActivateRule_shouldActivate_whenAdminActivating() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        doNothing().when(ruleService).activateRule(ruleId);

        //When Then
        mockMvc.perform(patch("/api/rules/{id}/activate", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(ruleService).activateRule(ruleId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testActivateRule_shouldNotActivate_whenUserActivating() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();

        //When Then
        mockMvc.perform(patch("/api/rules/{id}/activate", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testActivateRule_shouldReturn404_whenNotFound() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        doThrow(new RuleNotFoundException("Rule not found")).when(ruleService).activateRule(ruleId);

        //When Then
        mockMvc.perform(patch("/api/rules/{id}/activate", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeactivateRule_shouldDeactivate_whenAdminDeactivating() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        doNothing().when(ruleService).deactivateRule(ruleId);

        //When Then
        mockMvc.perform(patch("/api/rules/{id}/deactivate", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(ruleService).deactivateRule(ruleId);
    }

    @Test
    @WithMockUser(roles = "USER")
    void testDeactivateRule_shouldNotDeactivate_whenUserDeactivating() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();

        //When Then
        mockMvc.perform(patch("/api/rules/{id}/deactivate", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeactivateRule_shouldReturn404_whenNotFound() throws Exception {
        //Given
        UUID ruleId = UUID.randomUUID();
        doThrow(new RuleNotFoundException("Rule not found")).when(ruleService).deactivateRule(ruleId);

        //When Then
        mockMvc.perform(patch("/api/rules/{id}/deactivate", ruleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    private RuleCreateDTO createRuleCreateDTO() {
        return new RuleCreateDTO(
                "Turn off lights at night",
                "Automatically turns off all living room lights every day after 23:00.",
                List.of(),
                List.of(),
                List.of(new ConditionRequestDTO(TIME, "23:00")),
                List.of(new ActionRequestDTO(TURN_OFF, "Living Room Lamp"))
        );
    }

    private RuleUpdateDTO createRuleUpdateDTO() {
        return new RuleUpdateDTO(
                "Turn off lights at night",
                "Automatically turns off all living room lights every day after 23:00.",
                List.of(),
                List.of(),
                List.of(new ConditionRequestDTO(TIME, "23:00")),
                List.of(new ActionRequestDTO(TURN_OFF, "Living Room Lamp"))
        );
    }

    private RuleResponseDTO createRuleResponseDTO(UUID ruleId) {
        return new RuleResponseDTO(
                ruleId,
                "Turn off lights at night",
                "Automatically turns off all living room lights every day after 23:00.",
                true,
                List.of("Living Room Lamp"),
                List.of(),
                List.of(),
                List.of()
        );
    }
}
