package org.bitbucket.marrs.sico.algo.compare;

import java.util.List;
import java.util.Map;

import org.bitbucket.marrs.sico.algo.compare.ValenceFunction.ValenceResult;
import org.bitbucket.marrs.sico.algo.util.FuzzyWeight;

import ptolemy.kernel.util.IllegalActionException;

public final class ValenceAlgo {
    private final Map<String, List<ActionGoalTransition>> transitions;
    private final Map<String, String> maxUtilityActions;

    public ValenceAlgo(Map<String, List<ActionGoalTransition>> transitions, Map<String, String> maxUtilityActions) {
        this.transitions = transitions;
        this.maxUtilityActions = maxUtilityActions;
    }

    public FuzzyWeight calculateValence(String feature, FuzzyWeight affordances) throws IllegalActionException {
        if (!maxUtilityActions.containsKey(feature)) {
            return FuzzyWeight.ZERO;
        }

        String action = maxUtilityActions.get(feature);
        if (!transitions.containsKey(action)) {
            throw new IllegalActionException("No transitions defined for action " + action);
        }

        List<ActionGoalTransition> featureTransitions = transitions.get(action);

        ValenceResult valenceResult = ValenceFunction.INSTANCE
                .calculate(affordances.getPositiveWeight(), affordances.getNegativeWeight(), featureTransitions);

        return new FuzzyWeight(valenceResult.getPositive(), valenceResult.getNegative());
    }
}
