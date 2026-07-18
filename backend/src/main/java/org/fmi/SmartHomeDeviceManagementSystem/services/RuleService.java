package org.fmi.SmartHomeDeviceManagementSystem.services;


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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class RuleService {


    private final RuleRepository ruleRepository;


    private final DeviceRepository deviceRepository;


    private final DeviceGroupRepository deviceGroupRepository;


    private final RuleMapper ruleMapper;


    @Transactional
    public RuleResponseDTO createRule(RuleCreateDTO ruleCreateDTO) {
        Rule rule = ruleMapper.toRule(ruleCreateDTO);
        assignDevices(rule, ruleCreateDTO.deviceIds());
        assignDeviceGroups(rule, ruleCreateDTO.deviceGroupIds());
        assignActions(rule, ruleCreateDTO.actions());
        assignConditions(rule, ruleCreateDTO.conditions());
        Rule saved = ruleRepository.save(rule);
        return ruleMapper.toRuleResponse(saved);
    }


    @Transactional
    public RuleResponseDTO updateRule(UUID id, RuleUpdateDTO ruleUpdateDTO) {
        Rule rule = getRuleOrThrow(id);
        ruleMapper.toRuleUpdateDTO(ruleUpdateDTO, rule);
        rule.getDevices().clear();
        assignDevices(rule, ruleUpdateDTO.deviceIds());
        rule.getDeviceGroups().clear();
        assignDeviceGroups(rule, ruleUpdateDTO.deviceGroupIds());
        rule.getActions().clear();
        assignActions(rule, ruleUpdateDTO.actions());
        rule.getConditions().clear();
        assignConditions(rule, ruleUpdateDTO.conditions());
        Rule saved = ruleRepository.save(rule);
        return ruleMapper.toRuleResponse(saved);
    }


    @Transactional
    public void deleteRule(UUID id) {
        Rule rule = getRuleOrThrow(id);
        ruleRepository.delete(rule);
    }

    public List<RuleResponseDTO> getAllRules() {
        return ruleRepository.findAll()
                .stream()
                .map(ruleMapper::toRuleResponse)
                .toList();
    }

    public RuleResponseDTO getRuleById(UUID id) {
        return ruleMapper.toRuleResponse(getRuleOrThrow(id));
    }

    @Transactional
    public void activateRule(UUID id) {
        Rule rule = getRuleOrThrow(id);
        rule.setActive(true);
        ruleRepository.save(rule);
    }

    @Transactional
    public void deactivateRule(UUID id) {
        Rule rule = getRuleOrThrow(id);
        rule.setActive(false);
        ruleRepository.save(rule);
    }

    private Rule getRuleOrThrow(UUID id) {
        return ruleRepository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException("Rule not found"));
    }

    private void assignDevices(Rule rule, List<UUID> deviceIds) {
        if (deviceIds == null || deviceIds.isEmpty()) {
            return;
        }
        List<Device> devices = deviceIds.stream()
                .map(deviceId -> deviceRepository.findById(deviceId)
                        .orElseThrow(() -> new DeviceNotFoundException("Device not found")))
                .toList();
        rule.getDevices().addAll(devices);
    }

    private void assignDeviceGroups(Rule rule, List<UUID> deviceGroupIds) {
        if (deviceGroupIds == null || deviceGroupIds.isEmpty()) {
            return;
        }
        List<DeviceGroup> deviceGroups = deviceGroupIds.stream()
                .map(groupId -> deviceGroupRepository.findById(groupId)
                        .orElseThrow(() -> new DeviceGroupNotFoundException("Device group not found")))
                .toList();
        rule.getDeviceGroups().addAll(deviceGroups);
    }

    private void assignActions(Rule rule, List<ActionRequestDTO> actionRequestDTOs) {
        List<Action> actions = actionRequestDTOs.stream()
                .map(actionRequestDTO -> {
                    Action action = ruleMapper.toAction(actionRequestDTO);
                    action.setRule(rule);
                    return action;
                })
                .toList();
        rule.getActions().addAll(actions);
    }

    private void assignConditions(Rule rule, List<ConditionRequestDTO> conditionRequestDTOs) {
        List<Condition> conditions = conditionRequestDTOs.stream()
                .map(conditionRequestDTO -> {
                    Condition condition = ruleMapper.toCondition(conditionRequestDTO);
                    condition.setRule(rule);
                    return condition;
                })
                .toList();
        rule.getConditions().addAll(conditions);
    }
}
