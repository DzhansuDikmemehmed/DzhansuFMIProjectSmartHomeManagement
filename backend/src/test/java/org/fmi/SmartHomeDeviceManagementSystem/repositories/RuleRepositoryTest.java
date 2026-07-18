package org.fmi.SmartHomeDeviceManagementSystem.repositories;

import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ActionType.TURN_OFF;
import static org.fmi.SmartHomeDeviceManagementSystem.entities.enums.ConditionType.TIME;
import static org.assertj.core.api.Assertions.assertThat;

import org.fmi.SmartHomeDeviceManagementSystem.entities.Action;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Condition;
import org.fmi.SmartHomeDeviceManagementSystem.entities.Rule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@DataJpaTest
public class RuleRepositoryTest {

    @Autowired
    private RuleRepository ruleRepository;

    Rule rule;

    @BeforeEach
    void setUp() {
        //Given
        rule = createRule();
        ruleRepository.save(rule);
    }

    @Test
    void testSaveRule_shouldPersistActionsAndConditions_whenSavingRule() {
        //When
        Optional<Rule> found = ruleRepository.findById(rule.getId());

        //Then
        assertThat(found).isPresent();
        assertThat(found.get().getActions()).hasSize(1);
        assertThat(found.get().getConditions()).hasSize(1);
        assertThat(found.get().getActions().getFirst().getActionType()).isEqualTo(TURN_OFF);
        assertThat(found.get().getConditions().getFirst().getConditionType()).isEqualTo(TIME);
    }

    @Test
    void testDeleteRule_shouldRemoveRuleFromRepository_whenDeleting() {
        //Given
        UUID ruleId = rule.getId();

        //When
        ruleRepository.deleteById(ruleId);

        //Then
        assertThat(ruleRepository.findById(ruleId)).isEmpty();
    }

    @Test
    void testUpdateRule_shouldRemoveOrphanedActions_whenActionsListCleared() {
        //Given
        Rule found = ruleRepository.findById(rule.getId()).orElseThrow();
        found.getActions().clear();
        ruleRepository.save(found);

        //When
        Rule reloaded = ruleRepository.findById(rule.getId()).orElseThrow();

        //Then
        assertThat(reloaded.getActions()).isEmpty();
    }

    @Test
    void testFindAll_shouldReturnAllRules_whenMultipleRulesExist() {
        //Given
        Rule secondRule = createSecondRule();
        ruleRepository.save(secondRule);

        //When
        List<Rule> allRules = ruleRepository.findAll();

        //Then
        assertThat(allRules).hasSize(2);
    }

    private Rule createRule() {
        Rule rule = new Rule();
        rule.setName("Turn off lights at night");
        rule.setDescription("Automatically turns off all living room lights every day after 23:00.");
        rule.setActive(true);

        Action action = new Action();
        action.setActionType(TURN_OFF);
        action.setTarget("Living Room Lamp");
        action.setRule(rule);

        Condition condition = new Condition();
        condition.setConditionType(TIME);
        condition.setParameter("23:00");
        condition.setRule(rule);

        rule.setActions(new ArrayList<>(List.of(action)));
        rule.setConditions(new ArrayList<>(List.of(condition)));
        return rule;
    }

    private Rule createSecondRule() {
        Rule rule = new Rule();
        rule.setName("Turn on porch light at dusk");
        rule.setDescription("Automatically turns on the porch light when it gets dark outside.");
        rule.setActive(true);
        return rule;
    }
}
