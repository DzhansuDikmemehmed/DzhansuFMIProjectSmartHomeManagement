package org.fmi.SmartHomeDeviceManagementSystem.services;

import static java.time.temporal.ChronoUnit.DAYS;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceStatistics;
import org.fmi.SmartHomeDeviceManagementSystem.entities.enums.OperationType;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceUsageStatisticsRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.*;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.DeviceNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.DeviceUsageStatisticsMapper;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class responsible for managing and analyzing device usage statistics.
 * <p>
 * Provides functionality for recording usage data, generating energy consumption reports
 * (daily, weekly, monthly, and custom date ranges), detecting device inactivity patterns,
 * and performing comparative energy analyses between time periods.
 * </p>
 */
@Service
@AllArgsConstructor
public class DeviceUsageStatisticsService {

    private static final int ZERO = 0;

    private static final int ONE_HUNDRED = 100;

    private static final int DEFAULT_INACTIVITY_OFFSET = 1;

    private final DeviceRepository deviceRepository;

    private final DeviceUsageStatisticsMapper deviceUsageStatisticsMapper;

    private final DeviceUsageStatisticsRepository deviceUsageStatisticsRepository;

    public void recordDeviceUsageStatistics(@Valid DeviceUsageEventDTO eventDTO) {
        Device device = deviceRepository.findById(eventDTO.deviceId())
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));
        DeviceStatistics deviceStatistics = deviceUsageStatisticsMapper.toDeviceStatistics(eventDTO, device);
        deviceUsageStatisticsRepository.save(deviceStatistics);
    }

    public EnergyConsumptionReportDTO generateDailyReport(UUID deviceId, LocalDate localDate) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found."));
        List<DeviceStatistics> byDeviceAndTimestampBetween = deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device,
                        localDate.atStartOfDay(),
                        localDate.plusDays(1).atStartOfDay());
        return buildEnergyReport(deviceId, device.getName(), localDate, localDate, byDeviceAndTimestampBetween);
    }

    public EnergyConsumptionReportDTO generateWeeklyReport(UUID deviceId, LocalDate startOfWeek) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found."));
        LocalDate endDate = startOfWeek.plusDays(7);
        List<DeviceStatistics> byDeviceAndTimestampBetween = deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device, startOfWeek.atStartOfDay(), endDate.atStartOfDay());
        return buildEnergyReport(deviceId, device.getName(), startOfWeek, endDate, byDeviceAndTimestampBetween);
    }

    public EnergyConsumptionReportDTO generateMonthlyReport(UUID deviceId, int year, int month) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found."));
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
        List<DeviceStatistics> byDeviceAndTimestampBetween = deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device, start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        return buildEnergyReport(deviceId, device.getName(), start, end, byDeviceAndTimestampBetween);
    }

    public EnergyConsumptionReportDTO getEnergyConsumption(UUID deviceId, LocalDate startDate, LocalDate endDate) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found."));
        List<DeviceStatistics> byDeviceAndTimestampBetween = deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device, startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        return buildEnergyReport(deviceId, device.getName(), startDate, endDate, byDeviceAndTimestampBetween);
    }

    public List<InactivityPatternDTO> detectInactivity(int inactivityThresholdDays) {
        LocalDate today = LocalDate.now();
        List<Device> allDevices = deviceRepository.findAll();
        return allDevices
                .stream()
                .map(device -> {
                    return getInactivityPatternDTO(inactivityThresholdDays, device, today);
                })
                .filter(dto -> dto.daysInactive() > inactivityThresholdDays)
                .toList();
    }

    public List<DeviceUsageStatisticsResponseDTO> getAllStatistics(UUID deviceId, LocalDateTime start, LocalDateTime end) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));
        List<DeviceStatistics> statistics = getDeviceStatistics(start, end, device);
        return statistics
                .stream()
                .map(deviceUsageStatisticsMapper::toResponse)
                .toList();
    }

    public ComparativeEnergyReportDTO getComparativeAnalyze(UUID deviceId,
                                                            LocalDate startCurrent, LocalDate endCurrent,
                                                            LocalDate startPrevious, LocalDate endPrevious) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found"));
        double currentTotal = getTotalEnergyConsumption(startCurrent, endCurrent, device);
        double previousTotal = getTotalEnergyConsumption(startPrevious, endPrevious, device);
        double difference = currentTotal - previousTotal;
        double percentage = previousTotal != ZERO ? (difference / previousTotal) * ONE_HUNDRED : ZERO;
        return new ComparativeEnergyReportDTO(
                deviceId,
                device.getName(),
                currentTotal,
                previousTotal,
                difference,
                percentage
        );
    }

    /**
     * Builds an {@link InactivityPatternDTO} for a given device, based on its latest usage statistics
     * and an inactivity threshold. This method determines how many days a device has been inactive
     * and captures relevant metadata such as the last operation performed and the date of last activity.
     */
    private InactivityPatternDTO getInactivityPatternDTO(int inactivityThresholdDays, Device device, LocalDate today) {
        DeviceStatistics lastDeviceStatistics = deviceUsageStatisticsRepository
                .findTopByDeviceOrderByTimestampDesc(device).orElse(null);
        LocalDate lastActiveDate = getLastActiveDate(lastDeviceStatistics);
        long daysInactive = getDaysInactive(inactivityThresholdDays, today, lastActiveDate);
        OperationType lastOperation = getOperationType(lastDeviceStatistics);
        return new InactivityPatternDTO(
                device.getId(),
                device.getName(),
                device.getDeviceType(),
                lastActiveDate,
                daysInactive,
                lastOperation
        );
    }

    private OperationType getOperationType(DeviceStatistics lastDeviceStatistics) {
        return lastDeviceStatistics != null
                ? lastDeviceStatistics.getOperationType()
                : OperationType.OFF;
    }

    private long getDaysInactive(int inactivityThresholdDays, LocalDate today, LocalDate lastActiveDate) {
        return lastActiveDate != null ? DAYS.between(lastActiveDate, today) : inactivityThresholdDays + DEFAULT_INACTIVITY_OFFSET;
    }

    private LocalDate getLastActiveDate(DeviceStatistics lastDeviceStatistics) {
        return lastDeviceStatistics != null &&
                lastDeviceStatistics.getOperationType() == OperationType.ON ?
                lastDeviceStatistics.getTimestamp().toLocalDate() : null;
    }

    private List<DeviceStatistics> getDeviceStatistics(LocalDateTime start, LocalDateTime end, Device device) {
        List<DeviceStatistics> statistics;
        if (start != null && end != null) {
            statistics = deviceUsageStatisticsRepository.findByDeviceAndTimestampBetween(device, start, end);
        } else {
            statistics = deviceUsageStatisticsRepository.findAll();
        }
        return statistics;
    }

    private double getTotalEnergyConsumption(LocalDate start, LocalDate end, Device device) {
        return deviceUsageStatisticsRepository
                .findByDeviceAndTimestampBetween(device,
                        start.atStartOfDay(),
                        end.plusDays(1).atStartOfDay())
                .stream()
                .mapToDouble(ds -> ds.getEnergyConsumption() != null ? ds.getEnergyConsumption() : null)
                .sum();
    }

    private EnergyConsumptionReportDTO buildEnergyReport(UUID targetId, String targetName, LocalDate start, LocalDate end,
                                                         List<DeviceStatistics> stats) {
        DoubleSummaryStatistics statistics = stats
                .stream()
                .collect(Collectors.summarizingDouble(ds -> ds.getEnergyConsumption() != null ?
                        ds.getEnergyConsumption() : 0));
        double totalEnergy = statistics.getSum();
        double averageEnergy = statistics.getAverage();
        double peakConsumption = statistics.getMax();
        double minConsumption = statistics.getMin();
        return new EnergyConsumptionReportDTO(
                targetId,
                targetName,
                totalEnergy,
                averageEnergy,
                start,
                end,
                peakConsumption,
                minConsumption
        );
    }
}
