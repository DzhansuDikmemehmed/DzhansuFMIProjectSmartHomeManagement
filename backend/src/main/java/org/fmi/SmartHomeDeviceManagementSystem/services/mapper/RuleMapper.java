package org.fmi.SmartHomeDeviceManagementSystem.services.mapper;


import org.fmi.SmartHomeDeviceManagementSystem.entities.Action;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Condition;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Rule;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ActionRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ActionResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ConditionRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ConditionResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleUpdateDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;


import java.util.List;


/**
 * Mapper interface for converting between {@link Rule} entities and
 * Rule-related DTOs in the Smart Home Device Management System.
 * <p>
 * This mapper uses MapStruct to automatically generate the implementation
 * for mapping fields between dto-s.
 * </p>
 */
@Mapper(componentModel = "spring")
public interface RuleMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "devices", ignore = true)
    @Mapping(target = "deviceGroups", ignore = true)
    @Mapping(target = "actions", ignore = true)
    @Mapping(target = "conditions", ignore = true)
    Rule toRule(RuleCreateDTO ruleCreateDTO);

    @Mapping(target = "isActive", expression = "java(rule.isActive())")
    @Mapping(target = "deviceNames", source = "devices", qualifiedByName = "mapDevicesToNames")
    @Mapping(target = "deviceGroupNames", source = "deviceGroups", qualifiedByName = "mapGroupsToNames")
    RuleResponseDTO toRuleResponse(Rule rule);

    List<ActionResponseDTO> toActionResponseList(List<Action> actions);

    List<ConditionResponseDTO> toConditionResponseList(List<Condition> conditions);

    Action toAction(ActionRequestDTO actionRequestDTO);

    Condition toCondition(ConditionRequestDTO conditionRequestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "devices", ignore = true)
    @Mapping(target = "deviceGroups", ignore = true)
    @Mapping(target = "actions", ignore = true)
    @Mapping(target = "conditions", ignore = true)
    void toRuleUpdateDTO(RuleUpdateDTO ruleUpdateDTO, @MappingTarget Rule rule);

    @Named("mapDevicesToNames")
    default List<String> mapDevicesToNames(List<Device> devices) {
        if (devices == null) {
            return List.of();
        }
        return devices
                .stream()
                .filter(d -> d != null && d.getName() != null)
                .map(Device::getName)
                .toList();
    }

    @Named("mapGroupsToNames")
    default List<String> mapGroupsToNames(List<DeviceGroup> deviceGroups) {
        if (deviceGroups == null) {
            return List.of();
        }
        return deviceGroups
                .stream()
                .filter(g -> g != null && g.getName() != null)
                .map(DeviceGroup::getName)
                .toList();
    }
}
