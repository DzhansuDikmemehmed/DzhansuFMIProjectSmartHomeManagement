package org.fmi.SmartHomeDeviceManagementSystem.controllers;


import org.fmi.SmartHomeDeviceManagementSystem.services.RuleService;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleUpdateDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.UUID;


/**
 * REST controller for managing {@link org.fmi.SmartHomeDeviceManagementSystem.entities.Rule} entities.
 * <p>
 * Provides endpoints to create, update, delete, and retrieve automation rules,
 * as well as activate or deactivate a rule.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rules")
@Tag(name = "Rule")
@SecurityRequirement(name = "bearerAuth")
public class RuleController {

    private final RuleService ruleService;

    @Operation(
            summary = "Create a new rule",
            description = "Registers a new automation rule with its conditions, actions, and optional devices or device groups.",
            responses = {
                    @ApiResponse(
                            description = "Rule successfully created",
                            responseCode = "201"
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request body"
                    )
            }
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public RuleResponseDTO createRule(@Valid @RequestBody RuleCreateDTO ruleCreateDTO) {
        return ruleService.createRule(ruleCreateDTO);
    }

    @Operation(
            summary = "Get a rule by ID",
            description = "Fetches detailed information about a specific rule by its UUID.",
            responses = {
                    @ApiResponse(
                            description = "Rule retrieved successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Rule not found"
                    )
            }
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER')")
    public RuleResponseDTO getRuleById(@PathVariable UUID id) {
        return ruleService.getRuleById(id);
    }

    @Operation(
            summary = "Get all rules",
            description = "Retrieves a list of all registered automation rules.",
            responses = {
                    @ApiResponse(
                            description = "List of all rules",
                            responseCode = "200"
                    )
            }
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('USER')")
    public List<RuleResponseDTO> getAllRules() {
        return ruleService.getAllRules();
    }

    @Operation(
            summary = "Update an existing rule",
            description = "Replaces a rule's name, description, devices, device groups, conditions, and actions.",
            responses = {
                    @ApiResponse(
                            description = "Rule updated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Rule, device, or device group not found"
                    )
            }
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public RuleResponseDTO updateRule(@PathVariable UUID id,
                                      @Valid @RequestBody RuleUpdateDTO ruleUpdateDTO) {
        return ruleService.updateRule(id, ruleUpdateDTO);
    }


    @Operation(
            summary = "Delete a rule",
            description = "Deletes a rule by ID, along with its conditions and actions.",
            responses = {
                    @ApiResponse(
                            description = "Rule deleted successfully",
                            responseCode = "204"
                    ),
                    @ApiResponse(
                            description = "Rule not found",
                            responseCode = "404"
                    )
            }
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void deleteRule(@PathVariable UUID id) {
        ruleService.deleteRule(id);
    }

    @Operation(
            summary = "Activate a rule",
            description = "Marks the specified rule as active so it can be triggered.",
            responses = {
                    @ApiResponse(
                            description = "Rule activated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(responseCode = "404", description = "Rule not found")
            }
    )
    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void activateRule(@PathVariable UUID id) {
        ruleService.activateRule(id);
    }

    @Operation(
            summary = "Deactivate a rule",
            description = "Marks the specified rule as inactive so it will no longer be triggered.",
            responses = {
                    @ApiResponse(
                            description = "Rule deactivated successfully",
                            responseCode = "200"
                    ),
                    @ApiResponse(responseCode = "404", description = "Rule not found")
            }
    )
    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public void deactivateRule(@PathVariable UUID id) {
        ruleService.deactivateRule(id);
    }
}


