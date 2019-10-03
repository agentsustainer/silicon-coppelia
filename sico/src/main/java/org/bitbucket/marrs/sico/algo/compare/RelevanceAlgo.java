package org.bitbucket.marrs.sico.algo.compare;

import static java.util.stream.Collectors.toList;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.bitbucket.marrs.sico.algo.util.FuzzyWeight;
import org.bitbucket.marrs.sico.selemca.entity.Edge;

public final class RelevanceAlgo {
    private final Map<String, Collection<Edge>> featureActionAssociations;
    private final Map<String, String> actionTypes;
    private final Map<String, Collection<Edge>> actionGoalTransitions;
    private final Map<String, Double> goalAmbitions;

    public RelevanceAlgo(Map<String, Collection<Edge>> featureActionAssociations,
            Map<String, String> actionTypes,
            Map<String, Collection<Edge>> actionGoalTransitions,
            Map<String, Double> goalAmbitions) {
        this.featureActionAssociations = featureActionAssociations;
        this.actionTypes = actionTypes;
        this.actionGoalTransitions = actionGoalTransitions;
        this.goalAmbitions = goalAmbitions;
    }

    public FuzzyWeight calculateRelevance(String feature) {
        List<ActionGoalTransition> transitions = featureActionAssociations.get(feature).stream()
                .flatMap(association -> resolveTransitions(association))
                .collect(toList());

        if (transitions.isEmpty()) {
            return FuzzyWeight.ZERO;
        }

        double relevance = RelevanceFunction.INSTANCE.calculate(transitions);
        double irrelevance = IrrelevanceFunction.INSTANCE.calculate(transitions);

        return new FuzzyWeight(relevance, irrelevance);
    }

    private Stream<ActionGoalTransition> resolveTransitions(Edge association) {
        String actionName = association.getNode(actionTypes.keySet());
        double truthValue = association.getTruthValue();

        return actionGoalTransitions.get(actionName).stream()
                .map(transition -> new ActionGoalTransition(transition, actionTypes, goalAmbitions, truthValue));
    }
}
