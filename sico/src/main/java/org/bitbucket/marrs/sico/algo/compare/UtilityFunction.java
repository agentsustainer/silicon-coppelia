package org.bitbucket.marrs.sico.algo.compare;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.mapping;
import static java.util.stream.Collectors.toMap;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.bitbucket.marrs.sico.algo.compare.ActionGoalTransition.ActionType;
import org.bitbucket.marrs.sico.algo.compare.UtilityResult.FeatureEntry;
import org.bitbucket.marrs.sico.algo.util.RecursiveMeanCollector;

public enum UtilityFunction {
    RECURSIVE_MEAN(RecursiveMeanCollector.INSTANCE),
    AVG(Collectors.averagingDouble(Double::doubleValue));

    private static final Function<Map.Entry<ActionType, Double>, Double> GET_VALUE = e -> e.getValue();

    private final Collector<Double, ?, Double> averagingCollector;

    private UtilityFunction(Collector<Double,?, Double> averagingCollector) {
        this.averagingCollector = averagingCollector;
    }

    public FeatureEntry calculate(List<ActionGoalTransition> transitions) {
        if (transitions.isEmpty()) {
            return null;
        }

        Map<ActionType, Double> utilitesByActionType = transitions.stream()
                .collect(groupingBy(ActionGoalTransition::getActionType)).entrySet().stream()
                .collect(toMap(Entry::getKey, this::calculateUtility));

        Map<String, Double> actionTendencies = utilitesByActionType.entrySet().stream()
                .collect(groupingBy(e -> e.getKey().getType(), mapping(GET_VALUE, averagingCollector)));

        Entry<ActionType, Double> maxUtilityAction = utilitesByActionType.entrySet().stream()
                .max((entry1, entry2) -> Double.compare(entry1.getValue(), entry2.getValue()))
                .get();

        return new UtilityResult.FeatureEntry(actionTendencies, maxUtilityAction.getKey().getName(), maxUtilityAction.getValue());
    }

    private double calculateUtility(Map.Entry<?, List<ActionGoalTransition>> transitionEntry) {
        return transitionEntry.getValue().stream()
                .map(this::calculateUtility)
                .collect(averagingCollector);
    }

    private double calculateUtility(ActionGoalTransition transition) {
        return transition.getGoalAmbition()
                * (transition.getTransitionWeight().getPositiveWeight()
                        - transition.getTransitionWeight().getNegativeWeight());
    }
}
