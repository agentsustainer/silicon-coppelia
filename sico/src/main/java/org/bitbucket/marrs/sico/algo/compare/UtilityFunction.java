package org.bitbucket.marrs.sico.algo.compare;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toMap;
import static org.bitbucket.marrs.sico.algo.util.RecursiveMeanCollector.RECURSIVE_MEAN;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

import org.bitbucket.marrs.sico.algo.compare.ActionGoalTransition.ActionType;
import org.bitbucket.marrs.sico.algo.compare.UtilityResult.FeatureEntry;

public enum UtilityFunction {
    INSTANCE;

    private static final Function<Map.Entry<ActionType, Double>, Double> GET_VALUE = e -> e.getValue();

    public FeatureEntry calculate(List<ActionGoalTransition> transitions) {
        if (transitions.isEmpty()) {
            return null;
        }

        Map<ActionType, Double> utilitesByAction = transitions.stream()
                .collect(groupingBy(ActionGoalTransition::getActionType)).entrySet().stream()
                .collect(toMap(Entry::getKey, this::calculateUtility));

        Map<String, Double> actionTendencies = utilitesByAction.entrySet().stream()
                .collect(groupingBy(e -> e.getKey().getType(), mapping(GET_VALUE, RECURSIVE_MEAN)));

        Entry<ActionType, Double> maxUtilityAction = utilitesByAction.entrySet().stream()
                .max((entry1, entry2) -> Double.compare(entry1.getValue(), entry2.getValue()))
                .get();

        return new UtilityResult.FeatureEntry(actionTendencies, maxUtilityAction.getKey().getName(), maxUtilityAction.getValue());
    }

    private double calculateUtility(Map.Entry<?, List<ActionGoalTransition>> transitionEntry) {
        return transitionEntry.getValue().stream()
                .map(this::calculateUtility)
                .collect(RECURSIVE_MEAN);
    }

    private double calculateUtility(ActionGoalTransition transition) {
        return transition.getGoalAmbition()
                * (transition.getTransitionWeight().getPositiveWeight()
                        - transition.getTransitionWeight().getNegativeWeight());
    }
}
