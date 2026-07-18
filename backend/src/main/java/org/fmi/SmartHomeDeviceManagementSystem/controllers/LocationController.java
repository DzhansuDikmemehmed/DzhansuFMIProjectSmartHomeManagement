package org.fmi.SmartHomeDeviceManagementSystem.controllers;

import org.fmi.SmartHomeDeviceManagementSystem.services.LocationService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.location.LocationDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/locations")
@Tag(name = "Locations")
@SecurityRequirement(name = "bearerAuth")
public class LocationController {

    private final LocationService locationService;
    @Operation(
            summary = "Get all locations",
            description = "Returns a list of all available locations that devices can be assigned to.",
            responses = {
                    @ApiResponse(
                            description = "List of locations successfully retrieved.",
                            responseCode = "200"
                    )
            }
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('USER')")
    public List<LocationDTO> getAllLocations(){
        return locationService.getAllLocations();
    }
}
