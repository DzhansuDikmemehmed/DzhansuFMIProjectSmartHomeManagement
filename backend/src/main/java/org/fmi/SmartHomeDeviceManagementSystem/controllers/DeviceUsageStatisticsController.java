package org.fmi.SmartHomeDeviceManagementSystem.controllers;

import org.fmi.SmartHomeDeviceManagementSystem.services.DeviceUsageStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.deviceStatistics.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * REST controller for managing and analyzing device usage statistics in the smart home system.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "Device usage statistics")
@SecurityRequirement(name = "bearerAuth")
public class DeviceUsageStatisticsController {

    private final DeviceUsageStatisticsService deviceUsageStatisticsService;

    @Operation(
            description = "Records a usage event for a specific device.",
            summary = "Record a device usage event",
            responses = {
                    @ApiResponse(
                            description = "Usage event recorded successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @PostMapping("/devices/{id}/usage")
    @PreAuthorize("hasAnyRole('USER')")
    public void recordDeviceUsageEvent(@PathVariable UUID id,
                                       @Valid @RequestBody DeviceUsageEventDTO deviceUsageEventDTO) {
        deviceUsageStatisticsService.recordDeviceUsageStatistics(deviceUsageEventDTO);
    }

    @Operation(
            description = "Retrieves all usage statistics for a specific device. Optionally filtered by start and end datetime.",
            summary = "Get all device usage statistics",
            responses = {
                    @ApiResponse(
                            description = "List of device usage statistics",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @GetMapping("/devices/{id}/statistics")
    @PreAuthorize("hasAnyRole('USER')")
    public List<DeviceUsageStatisticsResponseDTO> getAllStatistics(
            @PathVariable UUID id,
            @RequestParam(required = false) LocalDateTime start,
            @RequestParam(required = false) LocalDateTime end
    ) {
        return deviceUsageStatisticsService.getAllStatistics(id, start, end);
    }

    @Operation(
            description = "Returns the total energy consumption of a device for a specified period.",
            summary = "Get device energy consumption data",
            responses = {
                    @ApiResponse(
                            description = "Energy consumption report",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @GetMapping("/devices/{id}/statistics/energy")
    @PreAuthorize("hasAnyRole('USER')")
    public EnergyConsumptionReportDTO getEnergyConsumptionData(
            @PathVariable UUID id,
            @RequestParam LocalDate start,
            @RequestParam LocalDate end

    ) {
        return deviceUsageStatisticsService.getEnergyConsumption(id, start, end);
    }

   @Operation(
            description = "Generates a daily energy consumption report for a specific device.",
            summary = "Generate daily energy report",
            responses = {
                    @ApiResponse(
                            description = "Daily report generated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @GetMapping("/usage/reports/daily/{id}")
    @PreAuthorize("hasAnyRole('USER')")
   public EnergyConsumptionReportDTO generateDailyReport(
            @PathVariable UUID id,
            @RequestParam LocalDate date
    ) {
       return deviceUsageStatisticsService.generateDailyReport(id, date);
    }

    @Operation(
            description = "Generates a weekly energy consumption report for a specific device.",
            summary = "Generate weekly energy report",
            responses = {
                    @ApiResponse(
                            description = "Weekly report generated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @GetMapping("/usage/reports/weekly/{id}")
    @PreAuthorize("hasAnyRole('USER')")
    public EnergyConsumptionReportDTO generateWeeklyReport(
            @PathVariable UUID id,
            @RequestParam LocalDate date
    ) {
       return deviceUsageStatisticsService.generateWeeklyReport(id, date);
    }

    @Operation(
            description = "Generates a monthly energy consumption report for a specific device.",
            summary = "Generate monthly energy report",
            responses = {
                    @ApiResponse(
                            description = "Monthly report generated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @GetMapping("/usage/reports/monthly/{id}")
    @PreAuthorize("hasAnyRole('USER')")
    public EnergyConsumptionReportDTO generateMonthlyReport(
            @PathVariable UUID id,
            @RequestParam int year,
            @RequestParam int month

    ) {
       return deviceUsageStatisticsService.generateMonthlyReport(id, year, month);
    }

    @Operation(
            description = "Detects devices that have been inactive longer than a specified threshold in days.",
            summary = "Get inactive devices",
            responses = {
                    @ApiResponse(
                            description = "List of inactive devices",
                            responseCode = "200"
                    )
            }
    )
    @GetMapping("/usage/inactive-devices")
    @PreAuthorize("hasAnyRole('USER')")
    public List<InactivityPatternDTO> generateInactiveDevices(
            @RequestParam int threshold
    ) {
        return deviceUsageStatisticsService.detectInactivity(threshold);
    }

    @Operation(
            description = "Generates a comparative energy consumption report for a device between two periods.",
            summary = "Generate comparative energy report",
            responses = {
                    @ApiResponse(
                            description = "Comparative energy report",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            description = "Device not found",
                            responseCode = "404"
                    )
            }
    )
    @GetMapping("/statistics/energy/comparative/{id}")
    @PreAuthorize("hasAnyRole('USER')")
    public ComparativeEnergyReportDTO generateComparativeReport(
            @PathVariable UUID id,
            @RequestParam LocalDate startCurrent,
            @RequestParam LocalDate endCurrent,
            @RequestParam LocalDate startPrevious,
            @RequestParam LocalDate endPrevious
    ) {
        return deviceUsageStatisticsService.getComparativeAnalyze(id, startCurrent, endCurrent, startPrevious, endPrevious);
    }
}
