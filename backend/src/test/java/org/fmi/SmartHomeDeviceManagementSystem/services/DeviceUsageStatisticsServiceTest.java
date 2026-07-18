package org.fmi.SmartHomeDeviceManagementSystem.services;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType.LIGHT;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.DeviceType;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceUsageStatisticsRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.*;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.DeviceNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceUsageStatisticsMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class DeviceUsageStatisticsServiceTest {

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private DeviceUsageStatisticsRepository deviceUsageStatisticsRepository;

    @Mock
    private DeviceUsageStatisticsMapper deviceUsageStatisticsMapper;

    @InjectMocks
    private DeviceUsageStatisticsService deviceUsageStatisticsService;

    @Test
    void testRecordDeviceUsageStatistics_shouldSaveStatistics_whenDeviceExists() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        DeviceUsageEventDTO eventDTO = new DeviceUsageEventDTO(
                deviceId,
                LocalDateTime.now(),
                OperationType.ON,
                3.75,
                Duration.ofMinutes(45)
        );
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsMapper.toDeviceStatistics(eventDTO, device)).thenReturn(deviceStatistics);

        //When
        deviceUsageStatisticsService.recordDeviceUsageStatistics(eventDTO);

        //Then
        verify(deviceRepository).findById(deviceId);
        verify(deviceUsageStatisticsMapper).toDeviceStatistics(eventDTO, device);
        verify(deviceUsageStatisticsRepository).save(deviceStatistics);
    }

    @Test
    void testRecordDeviceUsageStatistics_shouldThrowException_whenDeviceNotExists() {
        //Given
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());
        DeviceUsageEventDTO eventDTO = new DeviceUsageEventDTO(
                deviceId,
                LocalDateTime.now(),
                OperationType.ON,
                3.75,
                Duration.ofMinutes(45)
        );

        //When Then
        assertThatThrownBy(() -> deviceUsageStatisticsService.recordDeviceUsageStatistics(eventDTO))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testGenerateDailyReport_shouldReturnCorrectEnergyStatistics_whenGenerating() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        LocalDate start = LocalDate.of(2025, 10, 10);
        List<DeviceStatistics> statistics = List.of(
                createDeviceStatisticsWithEnergyConsumption(2.3),
                createDeviceStatisticsWithEnergyConsumption(1.3),
                createDeviceStatisticsWithEnergyConsumption(4.3)
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device,
                        start.atStartOfDay(),
                        start.plusDays(1).atStartOfDay())).thenReturn(statistics);

        //When
        EnergyConsumptionReportDTO energyConsumptionReportDTO = deviceUsageStatisticsService.generateDailyReport(deviceId, start);

        //Then
        assertThat(energyConsumptionReportDTO.minConsumption()).isEqualTo(1.3);
        assertThat(energyConsumptionReportDTO.peakConsumption()).isEqualTo(4.3);
        assertThat(Math.round(energyConsumptionReportDTO.averageDailyConsumption())).isEqualTo(3);
        assertThat(energyConsumptionReportDTO.startDate()).isEqualTo(start);
    }

    @Test
    void testGenerateDailyReport_shouldThrowException_whenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2025, 11, 5);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceUsageStatisticsService.generateDailyReport(deviceId, start))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found.");
    }

    @Test
    void testGenerateWeeklyReport_shouldReturnCorrectEnergyStatistics_whenGenerating() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        LocalDate start = LocalDate.of(2025, 11, 6);
        List<DeviceStatistics> deviceStatistics = List.of(
                createDeviceStatisticsWithEnergyConsumption(12.5),
                createDeviceStatisticsWithEnergyConsumption(17.5)
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository.findByDeviceAndTimestampBetween(
                device,
                start.atStartOfDay(),
                start.plusDays(7).atStartOfDay())).thenReturn(deviceStatistics);

        //When
        EnergyConsumptionReportDTO energyConsumptionReportDTO = deviceUsageStatisticsService.generateWeeklyReport(deviceId, start);

        //Then
        assertThat(energyConsumptionReportDTO.peakConsumption()).isEqualTo(17.5);
        assertThat(energyConsumptionReportDTO.minConsumption()).isEqualTo(12.5);
        assertThat(energyConsumptionReportDTO.startDate()).isEqualTo(start);
        assertThat(energyConsumptionReportDTO.endDate()).isEqualTo(start.plusDays(7));
    }

    @Test
    void testGenerateWeeklyReport_shouldThrowException_whenDeviceNotExists() {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate start = LocalDate.of(2025, 10, 10);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceUsageStatisticsService.generateWeeklyReport(deviceId, start))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found.");
    }

    @Test
    void testGenerateMonthlyReport_shouldReturnCorrectEnergyStatistics_whenGenerating() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        List<DeviceStatistics> deviceStatistics = List.of(
                createDeviceStatisticsWithEnergyConsumption(12.5),
                createDeviceStatisticsWithEnergyConsumption(20.5)
        );
        LocalDate start = LocalDate.of(2025, 10, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository.findByDeviceAndTimestampBetween(device, start.atStartOfDay(),
                end.plusDays(1).atStartOfDay()))
                .thenReturn(deviceStatistics);

        //When
        EnergyConsumptionReportDTO energyConsumptionReportDTO =
                deviceUsageStatisticsService.generateMonthlyReport(deviceId, 2025, 10);

        //Then
        assertThat(energyConsumptionReportDTO.endDate()).isEqualTo(end);
        assertThat(energyConsumptionReportDTO.minConsumption()).isEqualTo(12.5);
        assertThat(energyConsumptionReportDTO.peakConsumption()).isEqualTo(20.5);
        assertThat(energyConsumptionReportDTO.startDate()).isEqualTo(start);
    }

    @Test
    void testGenerateMonthlyReport_shouldThrowException_whenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceUsageStatisticsService.generateMonthlyReport(deviceId, 2025, 10))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found.");
    }

    @Test
    void testGetEnergyConsumption_shouldReturnEnergyConsumption_whenGenerating() {
        //Given
        LocalDate startDate = LocalDate.of(2025, 10, 1);
        LocalDate endDate = LocalDate.of(2025, 10, 6);
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        List<DeviceStatistics> statistics = List.of(
                createDeviceStatisticsWithEnergyConsumption(12.5),
                createDeviceStatisticsWithEnergyConsumption(13.5)
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository.findByDeviceAndTimestampBetween(device,
                startDate.atStartOfDay(),
                endDate.plusDays(1).atStartOfDay()))
                .thenReturn(statistics);

        //When
        EnergyConsumptionReportDTO energyConsumption = deviceUsageStatisticsService
                .getEnergyConsumption(deviceId, startDate, endDate);

        //Then
        assertThat(energyConsumption.startDate()).isEqualTo(startDate);
        assertThat(energyConsumption.peakConsumption()).isEqualTo(13.5);
        assertThat(energyConsumption.minConsumption()).isEqualTo(12.5);
        assertThat(energyConsumption.endDate()).isEqualTo(endDate);
    }

    @Test
    void testGetEnergyConsumption_shouldThrowException_whenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate startDate = LocalDate.of(2025, 10, 1);
        LocalDate endDate = LocalDate.of(2025, 10, 6);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceUsageStatisticsService.getEnergyConsumption(deviceId, startDate, endDate))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found.");
    }

    @Test
    void testGetAllStatistics_shouldReturnAllStatistics_whenDatesAreProvided() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        LocalDateTime start = LocalDateTime.of(2025, 10, 26, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 10, 28, 0, 0);
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setDevice(device);
        deviceStatistics.setRuntime(Duration.ofMinutes(120));
        deviceStatistics.setEnergyConsumption(20.5);
        deviceStatistics.setTimestamp(LocalDateTime.now());
        deviceStatistics.setOperationType(OperationType.ON);
        DeviceUsageStatisticsResponseDTO deviceUsageStatisticsResponseDTO = new DeviceUsageStatisticsResponseDTO(
                UUID.randomUUID(),
                device.getName(),
                device.getDeviceType(),
                deviceStatistics.getTimestamp(),
                deviceStatistics.getEnergyConsumption(),
                deviceStatistics.getOperationType(),
                deviceStatistics.getRuntime()
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository.findByDeviceAndTimestampBetween(device, start, end))
                .thenReturn(List.of(deviceStatistics));
        when(deviceUsageStatisticsMapper.toResponse(deviceStatistics)).thenReturn(deviceUsageStatisticsResponseDTO);

        //When
        List<DeviceUsageStatisticsResponseDTO> allStatistics = deviceUsageStatisticsService.getAllStatistics(deviceId, start, end);

        //Then
        assertThat(allStatistics.getFirst().energyConsumption()).isEqualTo(20.5);
        assertThat(allStatistics).contains(deviceUsageStatisticsResponseDTO);

        verify(deviceUsageStatisticsMapper).toResponse(deviceStatistics);
        verify(deviceUsageStatisticsRepository).findByDeviceAndTimestampBetween(device, start, end);
    }

    @Test
    void testGetAllStatistics_shouldReturnAllStatistics_whenNoDatesAreProvided() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setDevice(device);
        deviceStatistics.setId(UUID.randomUUID());
        DeviceUsageStatisticsResponseDTO deviceUsageStatisticsResponseDTO = new DeviceUsageStatisticsResponseDTO(
                deviceStatistics.getId(),
                device.getName(),
                device.getDeviceType(),
                LocalDateTime.now(),
                3.2,
                OperationType.ON,
                Duration.ofMinutes(30)
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository.findAll()).thenReturn(List.of(deviceStatistics));
        when(deviceUsageStatisticsMapper.toResponse(deviceStatistics)).thenReturn(deviceUsageStatisticsResponseDTO);

        //When
        List<DeviceUsageStatisticsResponseDTO> allStatistics = deviceUsageStatisticsService
                .getAllStatistics(deviceId, null, null);

        //Then
        assertThat(allStatistics.getFirst()).isEqualTo(deviceUsageStatisticsResponseDTO);
        assertThat(allStatistics.getFirst().energyConsumption()).isEqualTo(3.2);

        verify(deviceUsageStatisticsMapper).toResponse(deviceStatistics);
        verify(deviceUsageStatisticsRepository).findAll();
    }

    @Test
    void testGetAllStatistics_shouldThrowException_whenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.of(2025, 10, 26, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 10, 28, 0, 0);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> deviceUsageStatisticsService.getAllStatistics(deviceId, start, end))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testGetComparativeAnalyze_shouldReturnAnalyze_whenGenerating() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        LocalDate startCurrent = LocalDate.of(2025, 10, 1);
        LocalDate endCurrent = LocalDate.of(2025, 10, 7);
        LocalDate startPrevious = LocalDate.of(2025, 9, 24);
        LocalDate endPrevious = LocalDate.of(2025, 9, 30);
        List<DeviceStatistics> currentStatistics = List.of(
                createDeviceStatisticsWithEnergyConsumption(12.5),
                createDeviceStatisticsWithEnergyConsumption(25.5)
        );
        List<DeviceStatistics> previousStatistics = List.of(
                createDeviceStatisticsWithEnergyConsumption(14.6)
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository.findByDeviceAndTimestampBetween(device,
                startCurrent.atStartOfDay(),
                endCurrent.plusDays(1).atStartOfDay())).thenReturn(currentStatistics);
        when(deviceUsageStatisticsRepository.findByDeviceAndTimestampBetween(device,
                startPrevious.atStartOfDay(), endPrevious.plusDays(1).atStartOfDay()))
                .thenReturn(previousStatistics);

        //When
        ComparativeEnergyReportDTO comparativeAnalyze = deviceUsageStatisticsService
                .getComparativeAnalyze(deviceId, startCurrent, endCurrent, startPrevious, endPrevious);

        //Then
        assertThat(comparativeAnalyze.currentPeriodTotal()).isEqualTo(38.0);
        assertThat(comparativeAnalyze.previousPeriodTotal()).isEqualTo(14.6);
        assertThat(comparativeAnalyze.difference()).isEqualTo(23.4);
        assertThat(Math.round(comparativeAnalyze.percentage())).isEqualTo(160);
    }

    @Test
    void testGetComparativeAnalyze_shouldReturnAnalyze_whenZeroPreviousConsumption() {
        //Given
        UUID deviceId = UUID.randomUUID();
        Device device = getDevice(deviceId);
        LocalDate startCurrent = LocalDate.of(2025, 10, 1);
        LocalDate endCurrent = LocalDate.of(2025, 10, 7);
        LocalDate startPrevious = LocalDate.of(2025, 9, 24);
        LocalDate endPrevious = LocalDate.of(2025, 9, 30);
        List<DeviceStatistics> currentStatistics = List.of(
                createDeviceStatisticsWithEnergyConsumption(15.7)
        );
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device, startCurrent.atStartOfDay(), endCurrent.plusDays(1).atStartOfDay()))
                .thenReturn(currentStatistics);
        when(deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device, startPrevious.atStartOfDay(),
                        endPrevious.plusDays(1).atStartOfDay()))
                .thenReturn(List.of());

        //When
        ComparativeEnergyReportDTO comparativeAnalyze = deviceUsageStatisticsService.getComparativeAnalyze(deviceId, startCurrent, endCurrent,
                startPrevious, endPrevious);

        //Then
        assertThat(comparativeAnalyze.previousPeriodTotal()).isEqualTo(0);
        assertThat(comparativeAnalyze.difference()).isEqualTo(15.7);
        assertThat(comparativeAnalyze.percentage()).isEqualTo(0);
    }

    @Test
    void testGetComparativeAnalyze_ShouldThrow_WhenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        LocalDate startCurrent = LocalDate.of(2025, 10, 1);
        LocalDate endCurrent = LocalDate.of(2025, 10, 7);

        //When Then
        assertThatThrownBy(() -> deviceUsageStatisticsService.getComparativeAnalyze(
                deviceId, startCurrent, endCurrent, startCurrent.minusDays(7), endCurrent.minusDays(8)
        ))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testDetectInactivity_shouldReturnOnlyDevicesThatExceededThreshold_whenGenerating() {
        //Given
        int threshold = 7;
        UUID lampId = UUID.randomUUID();
        UUID lockId = UUID.randomUUID();
        Device lamp = createDevice(lampId, "Living Room Lamp", LIGHT);
        Device lock = createDevice(lockId, "Living Room Lock", DeviceType.LOCK);
        DeviceStatistics resent = createDeviceStatistics(lamp, 2, OperationType.ON);
        DeviceStatistics old = createDeviceStatistics(lock, 10, OperationType.ON);
        when(deviceRepository.findAll()).thenReturn(List.of(lamp, lock));
        when(deviceUsageStatisticsRepository.findTopByDeviceOrderByTimestampDesc(lamp))
                .thenReturn(Optional.of(resent));
        when(deviceUsageStatisticsRepository.findTopByDeviceOrderByTimestampDesc(lock))
                .thenReturn(Optional.of(old));

        //When
        List<InactivityPatternDTO> inactivityPatternDTOS = deviceUsageStatisticsService.detectInactivity(threshold);

        //Then
        assertThat(inactivityPatternDTOS).hasSize(1);
        assertThat(inactivityPatternDTOS.getFirst().deviceName()).isEqualTo("Living Room Lock");
        assertThat(inactivityPatternDTOS.getFirst().daysInactive()).isGreaterThan(threshold);

        verify(deviceRepository).findAll();
        verify(deviceUsageStatisticsRepository).findTopByDeviceOrderByTimestampDesc(lamp);
    }

    @Test
    void testDetectInactivity_shouldReturnEmptyList_whenAllDevicesActive(){
        //Given
        int threshold = 7;
        Device lamp = createDevice(UUID.randomUUID(), "Living Room Lamp", LIGHT);
        Device lock = createDevice(UUID.randomUUID(), "Living Room Lock", DeviceType.LOCK);
        when(deviceRepository.findAll()).thenReturn(List.of(lamp, lock));
        when(deviceUsageStatisticsRepository.findTopByDeviceOrderByTimestampDesc(lamp))
                .thenReturn(Optional.of(createDeviceStatistics(lamp, 3, OperationType.ON)));
        when(deviceUsageStatisticsRepository.findTopByDeviceOrderByTimestampDesc(lock))
                .thenReturn(Optional.of(createDeviceStatistics(lock, 3, OperationType.ON)));

        //When
        List<InactivityPatternDTO> inactivityPatternDTOS = deviceUsageStatisticsService.detectInactivity(threshold);

        //Then
        assertThat(inactivityPatternDTOS).isEmpty();

        verify(deviceRepository).findAll();
    }

    @Test
    void testDetectInactivity_shouldMarkDeviceInactive_whenNoStatistics(){
        //Given
        int threshold = 7;
        Device lamp = createDevice(UUID.randomUUID(), "Living Room Lamp", LIGHT);
        when(deviceRepository.findAll()).thenReturn(List.of(lamp));
        when(deviceUsageStatisticsRepository.findTopByDeviceOrderByTimestampDesc(lamp))
                .thenReturn(Optional.empty());

        //When
        List<InactivityPatternDTO> inactivityPatternDTOS = deviceUsageStatisticsService.detectInactivity(threshold);

        //Then
        assertThat(inactivityPatternDTOS).hasSize(1);
        assertThat(inactivityPatternDTOS.getFirst().deviceName()).isEqualTo("Living Room Lamp");
        assertThat(inactivityPatternDTOS.getFirst().deviceType()).isEqualTo(LIGHT);
    }

    private Device createDevice(UUID deviceId, String name, DeviceType deviceType) {
        Device device = getDevice(deviceId);
        device.setName(name);
        device.setDeviceType(deviceType);
        return device;
    }

    private DeviceStatistics createDeviceStatisticsWithEnergyConsumption(double energyConsumption) {
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setEnergyConsumption(energyConsumption);
        return deviceStatistics;
    }

    private DeviceStatistics createDeviceStatistics(Device device, int daysAgo, OperationType operationType){
        DeviceStatistics deviceStatistics = new DeviceStatistics();
        deviceStatistics.setDevice(device);
        deviceStatistics.setTimestamp(LocalDateTime.now().minusDays(daysAgo));
        deviceStatistics.setOperationType(operationType);
        return deviceStatistics;
    }

    private Device getDevice(UUID deviceId) {
        Device device = new Device();
        device.setId(deviceId);
        return device;
    }
}
