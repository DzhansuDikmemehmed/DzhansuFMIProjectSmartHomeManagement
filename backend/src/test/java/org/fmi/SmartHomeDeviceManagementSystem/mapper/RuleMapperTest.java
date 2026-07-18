package org.fmi.SmartHomeDeviceManagementSystem.mapper;


import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ActionType.TURN_OFF;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ConditionType.TIME;
import static org.assertj.core.api.Assertions.assertThat;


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
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.RuleMapper;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.RuleMapperImpl;
import org.junit.jupiter.api.Test;


import java.util.List;
import java.util.UUID;


public class RuleMapperTest {

    private final RuleMapper ruleMapper = new RuleMapperImpl();

    @Test
    void testToRule_shouldMapToRule_whenGivenRuleCreateDTO() {
        //Given
        RuleCreateDTO ruleCreateDTO = new RuleCreateDTO(
                "Turn off lights at night",
                "Automatically turns off all living room lights every day after 23:00.",
                List.of(),
                List.of(),
                List.of(new ConditionRequestDTO(TIME, "23:00")),
                List.of(new ActionRequestDTO(TURN_OFF, "Living Room Lamp"))
        );

        //When
        Rule rule = ruleMapper.toRule(ruleCreateDTO);

        //Then
        assertThat(rule).isNotNull();
        assertThat(rule.getName()).isEqualTo(ruleCreateDTO.name());
        assertThat(rule.getDescription()).isEqualTo(ruleCreateDTO.description());
        assertThat(rule.isActive()).isTrue();
        assertThat(rule.getActions()).isEmpty();
        assertThat(rule.getConditions()).isEmpty();
        assertThat(rule.getDevices()).isEmpty();
        assertThat(rule.getDeviceGroups()).isEmpty();
    }

    @Test
    void testToRuleResponse_shouldMapToResponse_whenGivenRule() {
        //Given
        Device device = new Device();
        device.setName("Living Room Lamp");
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setName("Living Room Lights");
        Action action = new Action();
        action.setId(UUID.randomUUID());
        action.setActionType(TURN_OFF);
        action.setTarget("Living Room Lamp");
        Condition condition = new Condition();
        condition.setId(UUID.randomUUID());
        condition.setConditionType(TIME);
        condition.setParameter("23:00");
        Rule rule = new Rule();
        rule.setId(UUID.randomUUID());
        rule.setName("Turn off lights at night");
        rule.setDescription("Automatically turns off all living room lights every day after 23:00.");
        rule.setActive(true);
        rule.setDevices(List.of(device));
        rule.setDeviceGroups(List.of(deviceGroup));
        rule.setActions(List.of(action));
        rule.setConditions(List.of(condition));

        //When
        RuleResponseDTO ruleResponseDTO = ruleMapper.toRuleResponse(rule);

        //Then
        assertThat(ruleResponseDTO.id()).isEqualTo(rule.getId());
        assertThat(ruleResponseDTO.name()).isEqualTo(rule.getName());
        assertThat(ruleResponseDTO.isActive()).isTrue();
        assertThat(ruleResponseDTO.deviceNames()).containsExactly("Living Room Lamp");
        assertThat(ruleResponseDTO.deviceGroupNames()).containsExactly("Living Room Lights");
        assertThat(ruleResponseDTO.actions()).hasSize(1);
        assertThat(ruleResponseDTO.actions().get(0).actionType()).isEqualTo(TURN_OFF);
        assertThat(ruleResponseDTO.conditions()).hasSize(1);
        assertThat(ruleResponseDTO.conditions().get(0).conditionType()).isEqualTo(TIME);
    }

    @Test
    void testToRuleResponse_shouldMapEmptyNames_whenNoDevicesOrGroups() {
        //Given
        Rule rule = new Rule();
        rule.setId(UUID.randomUUID());
        rule.setName("Empty rule");

        //When
        RuleResponseDTO ruleResponseDTO = ruleMapper.toRuleResponse(rule);

        //Then
        assertThat(ruleResponseDTO.deviceNames()).isEmpty();
        assertThat(ruleResponseDTO.deviceGroupNames()).isEmpty();
        assertThat(ruleResponseDTO.actions()).isEmpty();
        assertThat(ruleResponseDTO.conditions()).isEmpty();
    }

    @Test
    void testToAction_shouldMapToAction_whenGivenActionRequestDTO() {
        //Given
        ActionRequestDTO actionRequestDTO = new ActionRequestDTO(TURN_OFF, "Living Room Lamp");

        //When
        Action action = ruleMapper.toAction(actionRequestDTO);

        //Then
        assertThat(action.getActionType()).isEqualTo(TURN_OFF);
        assertThat(action.getTarget()).isEqualTo("Living Room Lamp");
        assertThat(action.getRule()).isNull();
    }

    @Test
    void testToCondition_shouldMapToCondition_whenGivenConditionRequestDTO() {
        //Given
        ConditionRequestDTO conditionRequestDTO = new ConditionRequestDTO(TIME, "23:00");

        //When
        Condition condition = ruleMapper.toCondition(conditionRequestDTO);

        //Then
        assertThat(condition.getConditionType()).isEqualTo(TIME);
        assertThat(condition.getParameter()).isEqualTo("23:00");
        assertThat(condition.getRule()).isNull();
    }

    @Test
    void testToRuleUpdateDTO_shouldUpdateNameAndDescription_whenMapping() {
        //Given
        RuleUpdateDTO ruleUpdateDTO = new RuleUpdateDTO(
                "Updated rule name",
                "Updated description that is long enough to satisfy validation rules.",
                List.of(),
                List.of(),
                List.of(new ConditionRequestDTO(TIME, "23:00")),
                List.of(new ActionRequestDTO(TURN_OFF, "Living Room Lamp"))
        );
        Rule rule = new Rule();
        rule.setName("Old rule name");
        rule.setDescription("Old description that is also long enough for validation.");
        rule.setActive(true);
        Action existingAction = new Action();
        rule.setActions(List.of(existingAction));

        //When
        ruleMapper.toRuleUpdateDTO(ruleUpdateDTO, rule);

        //Then
        assertThat(rule.getName()).isEqualTo("Updated rule name");
        assertThat(rule.getDescription()).isEqualTo(ruleUpdateDTO.description());
        assertThat(rule.isActive()).isTrue();
        assertThat(rule.getActions()).containsExactly(existingAction);
    }
}
