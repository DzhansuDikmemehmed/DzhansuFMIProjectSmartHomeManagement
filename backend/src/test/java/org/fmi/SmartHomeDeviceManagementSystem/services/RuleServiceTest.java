package org.fmi.SmartHomeDeviceManagementSystem.services;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ActionType.TURN_OFF;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ConditionType.TIME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Action;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Condition;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Device;
import org.fmi.SmartHomeDeviceManagementSystem.entities.DeviceGroup;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Rule;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceGroupRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.DeviceRepository;
import org.fmi.SmartHomeDeviceManagementSystem.repositories.RuleRepository;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ActionRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.ConditionRequestDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleCreateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleResponseDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.dto.rules.RuleUpdateDTO;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.DeviceGroupNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.DeviceNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.exceptions.RuleNotFoundException;
import org.fmi.SmartHomeDeviceManagementSystem.services.mapper.RuleMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class RuleServiceTest {

    @Mock
    private RuleRepository ruleRepository;

    @Mock
    private DeviceRepository deviceRepository;

    @Mock
    private DeviceGroupRepository deviceGroupRepository;

    @Mock
    private RuleMapper ruleMapper;

    @InjectMocks
    private RuleService ruleService;

    @Test
    void testCreateRule_shouldCreateRule_whenValidData() {
        //Given
        RuleCreateDTO ruleCreateDTO = createRuleCreateDTO(List.of(), List.of());
        Rule mappedRule = createEmptyRule();
        Action action = new Action();
        Condition condition = new Condition();
        Rule saved = createEmptyRule();
        saved.setId(UUID.randomUUID());
        RuleResponseDTO ruleResponseDTO = new RuleResponseDTO(
                saved.getId(), "Turn off lights at night", null, true, List.of(), List.of(), List.of(), List.of()
        );
        when(ruleMapper.toRule(ruleCreateDTO)).thenReturn(mappedRule);
        when(ruleMapper.toAction(ruleCreateDTO.actions().get(0))).thenReturn(action);
        when(ruleMapper.toCondition(ruleCreateDTO.conditions().get(0))).thenReturn(condition);
        when(ruleRepository.save(mappedRule)).thenReturn(saved);
        when(ruleMapper.toRuleResponse(saved)).thenReturn(ruleResponseDTO);

        //When
        RuleResponseDTO result = ruleService.createRule(ruleCreateDTO);

        //Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(saved.getId());
        assertThat(mappedRule.getActions()).contains(action);
        assertThat(mappedRule.getConditions()).contains(condition);
        assertThat(action.getRule()).isEqualTo(mappedRule);
        assertThat(condition.getRule()).isEqualTo(mappedRule);

        verify(ruleRepository).save(mappedRule);
    }

    @Test
    void testCreateRule_shouldAssignDevicesAndGroups_whenProvided() {
        //Given
        UUID deviceId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        DeviceGroup deviceGroup = new DeviceGroup();
        deviceGroup.setId(groupId);
        RuleCreateDTO ruleCreateDTO = createRuleCreateDTO(List.of(deviceId), List.of(groupId));
        Rule mappedRule = createEmptyRule();
        Rule saved = createEmptyRule();
        saved.setId(UUID.randomUUID());
        when(ruleMapper.toRule(ruleCreateDTO)).thenReturn(mappedRule);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.of(deviceGroup));
        when(ruleMapper.toAction(any(ActionRequestDTO.class))).thenReturn(new Action());
        when(ruleMapper.toCondition(any(ConditionRequestDTO.class))).thenReturn(new Condition());
        when(ruleRepository.save(mappedRule)).thenReturn(saved);
        when(ruleMapper.toRuleResponse(saved)).thenReturn(
                new RuleResponseDTO(saved.getId(), null, null, true, List.of(), List.of(), List.of(), List.of())
        );

        //When
        RuleResponseDTO result = ruleService.createRule(ruleCreateDTO);

        //Then
        assertThat(mappedRule.getDevices()).contains(device);
        assertThat(mappedRule.getDeviceGroups()).contains(deviceGroup);
        assertThat(result).isNotNull();

        verify(deviceRepository).findById(deviceId);
        verify(deviceGroupRepository).findById(groupId);
    }

    @Test
    void testCreateRule_shouldThrowException_whenDeviceNotFound() {
        //Given
        UUID deviceId = UUID.randomUUID();
        RuleCreateDTO ruleCreateDTO = createRuleCreateDTO(List.of(deviceId), List.of());
        Rule mappedRule = createEmptyRule();
        when(ruleMapper.toRule(ruleCreateDTO)).thenReturn(mappedRule);
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.createRule(ruleCreateDTO))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testCreateRule_shouldThrowException_whenDeviceGroupNotFound() {
        //Given
        UUID groupId = UUID.randomUUID();
        RuleCreateDTO ruleCreateDTO = createRuleCreateDTO(List.of(), List.of(groupId));
        Rule mappedRule = createEmptyRule();
        when(ruleMapper.toRule(ruleCreateDTO)).thenReturn(mappedRule);
        when(deviceGroupRepository.findById(groupId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.createRule(ruleCreateDTO))
                .isInstanceOf(DeviceGroupNotFoundException.class)
                .hasMessage("Device group not found");
    }

    @Test
    void testUpdateRule_shouldUpdate_whenValidData() {
        //Given
        UUID ruleId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        Device device = new Device();
        device.setId(deviceId);
        RuleUpdateDTO ruleUpdateDTO = createRuleUpdateDTO(List.of(deviceId), List.of());
        Rule existingRule = createEmptyRule();
        existingRule.setId(ruleId);
        existingRule.getActions().add(new Action());
        existingRule.getConditions().add(new Condition());
        existingRule.getDevices().add(new Device());
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(existingRule));
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.of(device));
        when(ruleMapper.toAction(any(ActionRequestDTO.class))).thenReturn(new Action());
        when(ruleMapper.toCondition(any(ConditionRequestDTO.class))).thenReturn(new Condition());
        when(ruleRepository.save(existingRule)).thenReturn(existingRule);
        when(ruleMapper.toRuleResponse(existingRule)).thenReturn(
                new RuleResponseDTO(ruleId, "Updated rule", null, true, List.of(), List.of(), List.of(), List.of())
        );

        //When
        RuleResponseDTO result = ruleService.updateRule(ruleId, ruleUpdateDTO);

        //Then
        assertThat(existingRule.getDevices()).containsExactly(device);
        assertThat(existingRule.getActions()).hasSize(1);
        assertThat(existingRule.getConditions()).hasSize(1);
        assertThat(result).isNotNull();

        verify(ruleMapper).toRuleUpdateDTO(ruleUpdateDTO, existingRule);
        verify(ruleRepository).save(existingRule);
    }


    @Test
    void testUpdateRule_shouldThrowException_whenRuleNotFound() {
        //Given
        UUID ruleId = UUID.randomUUID();
        RuleUpdateDTO ruleUpdateDTO = createRuleUpdateDTO(List.of(), List.of());
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.updateRule(ruleId, ruleUpdateDTO))
                .isInstanceOf(RuleNotFoundException.class)
                .hasMessage("Rule not found");
    }

    @Test
    void testUpdateRule_shouldThrowException_whenDeviceNotFound() {
        //Given
        UUID ruleId = UUID.randomUUID();
        UUID deviceId = UUID.randomUUID();
        RuleUpdateDTO ruleUpdateDTO = createRuleUpdateDTO(List.of(deviceId), List.of());
        Rule existingRule = createEmptyRule();
        existingRule.setId(ruleId);
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(existingRule));
        when(deviceRepository.findById(deviceId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.updateRule(ruleId, ruleUpdateDTO))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessage("Device not found");
    }

    @Test
    void testDeleteRule_shouldDelete_whenExists() {
        //Given
        UUID ruleId = UUID.randomUUID();
        Rule rule = createEmptyRule();
        rule.setId(ruleId);
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(rule));

        //When
        ruleService.deleteRule(ruleId);

        //Then
        verify(ruleRepository).delete(rule);
    }

    @Test
    void testDeleteRule_shouldThrowException_whenNotFound() {
        //Given
        UUID ruleId = UUID.randomUUID();
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.deleteRule(ruleId))
                .isInstanceOf(RuleNotFoundException.class)
                .hasMessage("Rule not found");
    }

    @Test
    void testGetAllRules_shouldReturnAllRules_whenGetAll() {
        //Given
        Rule firstRule = createEmptyRule();
        firstRule.setId(UUID.randomUUID());
        Rule secondRule = createEmptyRule();
        secondRule.setId(UUID.randomUUID());
        RuleResponseDTO firstResponseDTO = new RuleResponseDTO(
                firstRule.getId(), "Rule one", null, true, List.of(), List.of(), List.of(), List.of()
        );
        RuleResponseDTO secondResponseDTO = new RuleResponseDTO(
                secondRule.getId(), "Rule two", null, true, List.of(), List.of(), List.of(), List.of()
        );
        when(ruleRepository.findAll()).thenReturn(List.of(firstRule, secondRule));
        when(ruleMapper.toRuleResponse(firstRule)).thenReturn(firstResponseDTO);
        when(ruleMapper.toRuleResponse(secondRule)).thenReturn(secondResponseDTO);

        //When
        List<RuleResponseDTO> result = ruleService.getAllRules();

        //Then
        assertThat(result).containsExactlyInAnyOrder(firstResponseDTO, secondResponseDTO);

        verify(ruleRepository).findAll();
    }

    @Test
    void testGetAllRules_shouldReturnEmptyList_whenNoRulesExist() {
        //Given
        when(ruleRepository.findAll()).thenReturn(List.of());

        //When
        List<RuleResponseDTO> result = ruleService.getAllRules();

        //Then
        assertThat(result).isEmpty();
        verify(ruleRepository).findAll();
    }

    @Test
    void testGetRuleById_shouldReturnRule_whenExists() {
        //Given
        UUID ruleId = UUID.randomUUID();
        Rule rule = createEmptyRule();
        rule.setId(ruleId);
        RuleResponseDTO ruleResponseDTO = new RuleResponseDTO(
                ruleId, "Rule one", null, true, List.of(), List.of(), List.of(), List.of()
        );
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(rule));
        when(ruleMapper.toRuleResponse(rule)).thenReturn(ruleResponseDTO);

        //When
        RuleResponseDTO result = ruleService.getRuleById(ruleId);

        //Then
        assertThat(result.id()).isEqualTo(ruleId);

        verify(ruleRepository).findById(ruleId);
    }


    @Test
    void testGetRuleById_shouldThrowException_whenNotExists() {
        //Given
        UUID ruleId = UUID.randomUUID();
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.getRuleById(ruleId))
                .isInstanceOf(RuleNotFoundException.class)
                .hasMessage("Rule not found");
    }

    @Test
    void testActivateRule_shouldActivateRule_whenExists() {
        //Given
        UUID ruleId = UUID.randomUUID();
        Rule rule = createEmptyRule();
        rule.setId(ruleId);
        rule.setActive(false);
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(rule));
        when(ruleRepository.save(rule)).thenReturn(rule);

        //When
        ruleService.activateRule(ruleId);

        //Then
        assertThat(rule.isActive()).isTrue();
        verify(ruleRepository).save(rule);
    }

    @Test
    void testActivateRule_shouldThrowException_whenNotFound() {
        //Given
        UUID ruleId = UUID.randomUUID();
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.activateRule(ruleId))
                .isInstanceOf(RuleNotFoundException.class)
                .hasMessage("Rule not found");
    }

    @Test
    void testDeactivateRule_shouldDeactivateRule_whenExists() {
        //Given
        UUID ruleId = UUID.randomUUID();
        Rule rule = createEmptyRule();
        rule.setId(ruleId);
        rule.setActive(true);
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.of(rule));
        when(ruleRepository.save(rule)).thenReturn(rule);

        //When
        ruleService.deactivateRule(ruleId);

        //Then
        assertThat(rule.isActive()).isFalse();
        verify(ruleRepository).save(rule);
    }

    @Test
    void testDeactivateRule_shouldThrowException_whenNotFound() {
        //Given
        UUID ruleId = UUID.randomUUID();
        when(ruleRepository.findById(ruleId)).thenReturn(Optional.empty());

        //When Then
        assertThatThrownBy(() -> ruleService.deactivateRule(ruleId))
                .isInstanceOf(RuleNotFoundException.class)
                .hasMessage("Rule not found");
    }

    private Rule createEmptyRule() {
        Rule rule = new Rule();
        rule.setDevices(new ArrayList<>());
        rule.setDeviceGroups(new ArrayList<>());
        rule.setActions(new ArrayList<>());
        rule.setConditions(new ArrayList<>());
        return rule;
    }

    private RuleCreateDTO createRuleCreateDTO(List<UUID> deviceIds, List<UUID> deviceGroupIds) {
        return new RuleCreateDTO(
                "Turn off lights at night",
                "Automatically turns off all living room lights every day after 23:00.",
                deviceIds,
                deviceGroupIds,
                List.of(new ConditionRequestDTO(TIME, "23:00")),
                List.of(new ActionRequestDTO(TURN_OFF, "Living Room Lamp"))
        );
    }

    private RuleUpdateDTO createRuleUpdateDTO(List<UUID> deviceIds, List<UUID> deviceGroupIds) {
        return new RuleUpdateDTO(
                "Updated rule",
                "Automatically turns off all living room lights every day after 23:00.",
                deviceIds,
                deviceGroupIds,
                List.of(new ConditionRequestDTO(TIME, "23:00")),
                List.of(new ActionRequestDTO(TURN_OFF, "Living Room Lamp"))
        );
    }
}
