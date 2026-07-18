package org.fmi.SmartHomeDeviceManagementSystem.controllers;


import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAccessDeniedHandler;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationEntryPoint;
import org.fmi.SmartHomeDeviceManagementSystem.config.JwtAuthenticationFilter;
import org.fmi.SmartHomeDeviceManagementSystem.config.RoleHierarchyConfig;
import org.fmi.SmartHomeDeviceManagementSystem.config.SecurityConfig;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType;
import org.fmi.SmartHomeDeviceManagementSystem.services.DeviceUsageStatisticsService;
import org.fmi.SmartHomeDeviceManagementSystem.services.JwtService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.*;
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


import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@WebMvcTest(DeviceUsageStatisticsController.class)
@Import({SecurityConfig.class, RoleHierarchyConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class})
public class DeviceUsageStatisticsControllerTest {


    @Autowired
    private MockMvc mockMvc;


    @Autowired
    private ObjectMapper objectMapper;


    @MockitoBean
    private DeviceUsageStatisticsService deviceUsageStatisticsService;


    @MockitoBean
    private JwtService jwtService;


    @MockitoBean
    private UserDetailsService userDetailsService;


    @Test
    @WithMockUser(roles = "ADMIN")
    void testRecordDeviceUsageEvent_shouldRecordEvent_whenRecordingRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUsageEventDTO deviceUsageEventDTO = getDeviceUsageEventDTO(deviceId);
        doNothing().when(deviceUsageStatisticsService).recordDeviceUsageStatistics(deviceUsageEventDTO);


        //When Then
        mockMvc.perform(post("/api/devices/{id}/usage", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceUsageEventDTO)))
                .andExpect(status().isOk());
    }


    @Test
    @WithMockUser(roles = "USER")
    void testRecordDeviceUsageEvent_shouldRecordEvent_whenRecordingRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUsageEventDTO deviceUsageEventDTO = getDeviceUsageEventDTO(deviceId);
        doNothing().when(deviceUsageStatisticsService).recordDeviceUsageStatistics(deviceUsageEventDTO);


        //When Then
        mockMvc.perform(post("/api/devices/{id}/usage", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceUsageEventDTO)))
                .andExpect(status().isOk());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testRecordDeviceUsageEvent_Return404_whenDeviceNotFound() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUsageEventDTO deviceUsageEventDTO = getDeviceUsageEventDTO(deviceId);
        doThrow(DeviceNotFoundException.class)
                .when(deviceUsageStatisticsService).recordDeviceUsageStatistics(deviceUsageEventDTO);


        //When Then
        mockMvc.perform(post("/api/devices/{id}/usage", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deviceUsageEventDTO)))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllStatistics_shouldReturnAllStatistics_whenDateIsProvideRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUsageStatisticsResponseDTO deviceUsageStatisticsResponseDTO = getDeviceUsageStatisticsResponseDTO();
        LocalDate start = LocalDate.of(2025, 10, 10);
        LocalDate end = LocalDate.of(2025, 11, 10);
        when(deviceUsageStatisticsService
                .getAllStatistics(deviceId, start.atStartOfDay(), end.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(deviceUsageStatisticsResponseDTO));


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("start", start.atStartOfDay().toString())
                        .param("end", end.plusDays(1).atStartOfDay().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceName").value("Living room Lamp"))
                .andExpect(jsonPath("$[0].energyConsumption").value(12.5))
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetAllStatistics_shouldReturnAllStatistics_whenDateIsProvideRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUsageStatisticsResponseDTO deviceUsageStatisticsResponseDTO = getDeviceUsageStatisticsResponseDTO();
        LocalDate start = LocalDate.of(2025, 10, 10);
        LocalDate end = LocalDate.of(2025, 11, 10);
        when(deviceUsageStatisticsService
                .getAllStatistics(deviceId, start.atStartOfDay(), end.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(deviceUsageStatisticsResponseDTO));


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("start", start.atStartOfDay().toString())
                        .param("end", end.plusDays(1).atStartOfDay().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceName").value("Living room Lamp"))
                .andExpect(jsonPath("$[0].energyConsumption").value(12.5))
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllStatistics_shouldReturnAllStatistics_whenNoDateIsProvideRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUsageStatisticsResponseDTO deviceUsageStatisticsResponseDTO = getDeviceUsageStatisticsResponseDTO();
        when(deviceUsageStatisticsService.getAllStatistics(deviceId, null, null))
                .thenReturn(List.of(deviceUsageStatisticsResponseDTO));


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics", deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceName").value("Living room Lamp"))
                .andExpect(jsonPath("$[0].energyConsumption").value(12.5))
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetAllStatistics_shouldReturnAllStatistics_whenNoDateIsProvideRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        DeviceUsageStatisticsResponseDTO deviceUsageStatisticsResponseDTO = getDeviceUsageStatisticsResponseDTO();
        when(deviceUsageStatisticsService.getAllStatistics(deviceId, null, null))
                .thenReturn(List.of(deviceUsageStatisticsResponseDTO));


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics", deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceName").value("Living room Lamp"))
                .andExpect(jsonPath("$[0].energyConsumption").value(12.5))
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetAllStatistics_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        when(deviceUsageStatisticsService.getAllStatistics(deviceId, null, null))
                .thenThrow(new DeviceGroupNotFoundException("Device not found"));


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics", deviceId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetEnergyConsumption_shouldReturnConsumptionReport_whenGeneratingRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2025, 10, 10);
        LocalDate end = LocalDate.of(2025, 10, 15);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, start, end);
        when(deviceUsageStatisticsService.getEnergyConsumption(deviceId, start, end))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics/energy", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("start", start.toString())
                        .param("end", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.averageDailyConsumption").value(3.5))
                .andExpect(jsonPath("$.peakConsumption").value(2.3))
                .andExpect(jsonPath("$.minConsumption").value(6.9));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGetEnergyConsumption_shouldReturnConsumptionReport_whenGeneratingRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2025, 10, 10);
        LocalDate end = LocalDate.of(2025, 10, 15);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, start, end);
        when(deviceUsageStatisticsService.getEnergyConsumption(deviceId, start, end))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics/energy", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("start", start.toString())
                        .param("end", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.averageDailyConsumption").value(3.5))
                .andExpect(jsonPath("$.peakConsumption").value(2.3))
                .andExpect(jsonPath("$.minConsumption").value(6.9));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGetEnergyConsumption_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2025, 10, 10);
        LocalDate end = LocalDate.of(2025, 10, 15);
        when(deviceUsageStatisticsService.getEnergyConsumption(deviceId, start, end))
                .thenThrow(new DeviceNotFoundException("Device not found"));


        //When Then
        mockMvc.perform(get("/api/devices/{id}/statistics/energy", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("start", start.toString())
                        .param("end", end.toString()))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateDailyReport_shouldReturnDailyReport_whenGeneratingRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2025, 10, 10);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, date, date);


        when(deviceUsageStatisticsService.generateDailyReport(deviceId, date))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/usage/reports/daily/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.averageDailyConsumption").value(3.5))
                .andExpect(jsonPath("$.peakConsumption").value(2.3))
                .andExpect(jsonPath("$.minConsumption").value(6.9));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGenerateDailyReport_shouldReturnDailyReport_whenGeneratingRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2025, 10, 10);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, date, date);


        when(deviceUsageStatisticsService.generateDailyReport(deviceId, date))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/usage/reports/daily/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.averageDailyConsumption").value(3.5))
                .andExpect(jsonPath("$.peakConsumption").value(2.3))
                .andExpect(jsonPath("$.minConsumption").value(6.9));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateDailyReport_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2025, 10, 10);
        when(deviceUsageStatisticsService.generateDailyReport(deviceId, date))
                .thenThrow(new DeviceNotFoundException("Device not found"));


        //When Then
        mockMvc.perform(get("/api/usage/reports/daily/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("date", date.toString()))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateWeeklyReport_shouldReturnWeeklyReport_whenGeneratingRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2025, 10, 10);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, date, date.plusDays(6));
        when(deviceUsageStatisticsService.generateWeeklyReport(deviceId, date))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/usage/reports/weekly/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.endDate").value(date.plusDays(6).toString()))
                .andExpect(jsonPath("$.startDate").value(date.toString()));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGenerateWeeklyReport_shouldReturnWeeklyReport_whenGeneratingRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2025, 10, 10);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, date, date.plusDays(6));
        when(deviceUsageStatisticsService.generateWeeklyReport(deviceId, date))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/usage/reports/weekly/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.endDate").value(date.plusDays(6).toString()))
                .andExpect(jsonPath("$.startDate").value(date.toString()));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateWeeklyReport_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2025, 10, 10);
        when(deviceUsageStatisticsService.generateWeeklyReport(deviceId, date))
                .thenThrow(new DeviceNotFoundException("Device not found"));


        //When Then
        mockMvc.perform(get("/api/usage/reports/weekly/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("date", date.toString()))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateMonthlyReport_shouldReturnMonthlyReport_whenGeneratingRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        int month = 10;
        int year = 2025;
        LocalDate start = LocalDate.of(year, month, 1);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, start, start.withDayOfMonth(start.lengthOfMonth()));
        when(deviceUsageStatisticsService.generateMonthlyReport(deviceId, year, month))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/usage/reports/monthly/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.averageDailyConsumption").value(3.5))
                .andExpect(jsonPath("$.startDate").value(start.toString()));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGenerateMonthlyReport_shouldReturnMonthlyReport_whenGeneratingRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        int month = 10;
        int year = 2025;
        LocalDate start = LocalDate.of(year, month, 1);
        EnergyConsumptionReportDTO energyConsumptionReportDTO = getEnergyConsumptionReportDTO(deviceId, start, start.withDayOfMonth(start.lengthOfMonth()));
        when(deviceUsageStatisticsService.generateMonthlyReport(deviceId, year, month))
                .thenReturn(energyConsumptionReportDTO);


        //When Then
        mockMvc.perform(get("/api/usage/reports/monthly/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.targetName").value("Living room lamp"))
                .andExpect(jsonPath("$.totalEnergyConsumed").value(15.5))
                .andExpect(jsonPath("$.averageDailyConsumption").value(3.5))
                .andExpect(jsonPath("$.startDate").value(start.toString()));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateMonthlyReport_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        int month = 10;
        int year = 2025;
        when(deviceUsageStatisticsService.generateMonthlyReport(deviceId, year, month))
                .thenThrow(new DeviceNotFoundException("Device not found"));


        //When Then
        mockMvc.perform(get("/api/usage/reports/monthly/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("year", String.valueOf(year))
                        .param("month", String.valueOf(month)))
                .andExpect(status().isNotFound());
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateInactiveDevices_shouldReturnInactiveDevices_whenGeneratingRoleAdmin() throws Exception {
        //Given
        int threshold = 7;
        InactivityPatternDTO inactivityPatternDTO = new InactivityPatternDTO(
                UUID.randomUUID(),
                "Lamp",
                DeviceType.LIGHT,
                LocalDate.of(2025, 10, 10),
                10,
                OperationType.ON
        );
        when(deviceUsageStatisticsService.detectInactivity(threshold))
                .thenReturn(List.of(inactivityPatternDTO));


        //When Then
        mockMvc.perform(get("/api/usage/inactive-devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("threshold", String.valueOf(threshold)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceName").value("Lamp"))
                .andExpect(jsonPath("$[0].daysInactive").value(10))
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGenerateInactiveDevices_shouldReturnInactiveDevices_whenGeneratingRoleUser() throws Exception {
        //Given
        int threshold = 7;
        InactivityPatternDTO inactivityPatternDTO = new InactivityPatternDTO(
                UUID.randomUUID(),
                "Lamp",
                DeviceType.LIGHT,
                LocalDate.of(2025, 10, 10),
                10,
                OperationType.ON
        );
        when(deviceUsageStatisticsService.detectInactivity(threshold))
                .thenReturn(List.of(inactivityPatternDTO));


        //When Then
        mockMvc.perform(get("/api/usage/inactive-devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("threshold", String.valueOf(threshold)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].deviceName").value("Lamp"))
                .andExpect(jsonPath("$[0].daysInactive").value(10))
                .andExpect(jsonPath("$[0].deviceType").value("LIGHT"));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateComparativeReport_shouldReturnComparativeReport_whenGeneratingRoleAdmin() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate startCurrent = LocalDate.of(2025, 10, 1);
        LocalDate endCurrent = LocalDate.of(2025, 10, 7);
        LocalDate startPrevious = LocalDate.of(2025, 9, 24);
        LocalDate endPrevious = LocalDate.of(2025, 9, 30);
        ComparativeEnergyReportDTO comparativeEnergyReportDTO = new ComparativeEnergyReportDTO(
                deviceId,
                "Lamp",
                20,
                19,
                1,
                5
        );
        when(deviceUsageStatisticsService
                .getComparativeAnalyze(deviceId, startCurrent, endCurrent, startPrevious, endPrevious))
                .thenReturn(comparativeEnergyReportDTO);


        //When Then
        mockMvc.perform(get("/api/statistics/energy/comparative/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("startCurrent", startCurrent.toString())
                        .param("endCurrent", endCurrent.toString())
                        .param("startPrevious", startPrevious.toString())
                        .param("endPrevious", endPrevious.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPeriodTotal").value(20))
                .andExpect(jsonPath("$.previousPeriodTotal").value(19))
                .andExpect(jsonPath("$.difference").value(1))
                .andExpect(jsonPath("$.percentage").value(5));
    }


    @Test
    @WithMockUser(roles = "USER")
    void testGenerateComparativeReport_shouldReturnComparativeReport_whenGeneratingRoleUser() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate startCurrent = LocalDate.of(2025, 10, 1);
        LocalDate endCurrent = LocalDate.of(2025, 10, 7);
        LocalDate startPrevious = LocalDate.of(2025, 9, 24);
        LocalDate endPrevious = LocalDate.of(2025, 9, 30);
        ComparativeEnergyReportDTO comparativeEnergyReportDTO = new ComparativeEnergyReportDTO(
                deviceId,
                "Lamp",
                20,
                19,
                1,
                5
        );
        when(deviceUsageStatisticsService
                .getComparativeAnalyze(deviceId, startCurrent, endCurrent, startPrevious, endPrevious))
                .thenReturn(comparativeEnergyReportDTO);


        //When Then
        mockMvc.perform(get("/api/statistics/energy/comparative/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("startCurrent", startCurrent.toString())
                        .param("endCurrent", endCurrent.toString())
                        .param("startPrevious", startPrevious.toString())
                        .param("endPrevious", endPrevious.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPeriodTotal").value(20))
                .andExpect(jsonPath("$.previousPeriodTotal").value(19))
                .andExpect(jsonPath("$.difference").value(1))
                .andExpect(jsonPath("$.percentage").value(5));
    }


    @Test
    @WithMockUser(roles = "ADMIN")
    void testGenerateComparativeReport_shouldReturn404_whenDeviceNotFound() throws Exception {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate startCurrent = LocalDate.of(2025, 10, 1);
        LocalDate endCurrent = LocalDate.of(2025, 10, 7);
        LocalDate startPrevious = LocalDate.of(2025, 9, 24);
        LocalDate endPrevious = LocalDate.of(2025, 9, 30);
        when(deviceUsageStatisticsService
                .getComparativeAnalyze(deviceId, startCurrent, endCurrent, startPrevious, endPrevious))
                .thenThrow(new DeviceNotFoundException("Device not found"));


        //When Then
        mockMvc.perform(get("/api/statistics/energy/comparative/{id}", deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("startCurrent", startCurrent.toString())
                        .param("endCurrent", endCurrent.toString())
                        .param("startPrevious", startPrevious.toString())
                        .param("endPrevious", endPrevious.toString()))
                .andExpect(status().isNotFound());
    }


    private DeviceUsageEventDTO getDeviceUsageEventDTO(UUID deviceId) {
        return new DeviceUsageEventDTO(
                deviceId,
                LocalDateTime.now(),
                OperationType.ON,
                15.6,
                Duration.ofMinutes(120)
        );
    }


    private DeviceUsageStatisticsResponseDTO getDeviceUsageStatisticsResponseDTO() {
        return new DeviceUsageStatisticsResponseDTO(
                UUID.randomUUID(),
                "Living room Lamp",
                DeviceType.LIGHT,
                LocalDateTime.now(),
                12.5,
                OperationType.ON,
                Duration.ofMinutes(120)
        );
    }


    private EnergyConsumptionReportDTO getEnergyConsumptionReportDTO(UUID deviceId, LocalDate start, LocalDate end) {
        return new EnergyConsumptionReportDTO(
                deviceId,
                "Living room lamp",
                15.5,
                3.5,
                start,
                end,
                2.3,
                6.9
        );
    }
}


