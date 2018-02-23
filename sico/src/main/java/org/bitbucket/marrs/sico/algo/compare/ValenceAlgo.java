package org.bitbucket.marrs.sico.algo.compare;

import java.util.List;
import java.util.Map;

import org.bitbucket.marrs.sico.algo.compare.ValenceFunction.ValenceResult;
import org.bitbucket.marrs.sico.algo.util.FuzzyWeight;

public final class ValenceAlgo {
    private final Map<String, List<ActionGoalTransition>> transitions;
    private final Map<String, String> maxUtilityActions;

    public ValenceAlgo(Map<String, List<ActionGoalTransition>> transitions, Map<String, String> maxUtilityActions) {
        this.transitions = transitions;
        this.maxUtilityActions = maxUtilityActions;
    }

    public FuzzyWeight calculateValence(String feature, FuzzyWeight affordances) {
        if (!maxUtilityActions.containsKey(feature)) {
            return FuzzyWeight.ZERO;
        }

        List<ActionGoalTransition> featureTransitions = transitions.get(feature);

        ValenceResult valenceResult = ValenceFunction.INSTANCE
                .calculate(affordances.getPositiveWeight(), affordances.getNegativeWeight(), featureTransitions);

        return new FuzzyWeight(valenceResult.getPositive(), valenceResult.getNegative());
    }
}
