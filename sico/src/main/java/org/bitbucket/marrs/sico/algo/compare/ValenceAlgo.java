package org.bitbucket.marrs.sico.algo.compare;

import static java.util.stream.Collectors.toList;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.bitbucket.marrs.sico.algo.compare.ValenceFunction.ValenceResult;
import org.bitbucket.marrs.sico.algo.util.FuzzyWeight;
import org.bitbucket.marrs.sico.selemca.entity.AssociationData;
import org.bitbucket.marrs.sico.selemca.entity.ConceptMeta;

import ptolemy.kernel.util.IllegalActionException;

public final class ValenceAlgo {
    private final Map<String, Collection<AssociationData>> featureActionAssociations;
    private final Map<String, ConceptMeta> actionMeta;
    private final Map<String, Collection<AssociationData>> actionGoalTransitions;
    private final Map<String, ConceptMeta> goalMeta;

    public ValenceAlgo(Map<String, Collection<AssociationData>> featureActionAssociations,
            Map<String, ConceptMeta> actionMeta,
            Map<String, Collection<AssociationData>> actionGoalTransitions,
            Map<String, ConceptMeta> goalMeta) {
        this.featureActionAssociations = featureActionAssociations;
        this.actionMeta = actionMeta;
        this.actionGoalTransitions = actionGoalTransitions;
        this.goalMeta = goalMeta;
    }

    public FuzzyWeight calculateValence(String feature, FuzzyWeight affordances) throws IllegalActionException {
        List<ActionGoalTransition> transitions = featureActionAssociations.get(feature).stream()
                .flatMap(association -> resolveTransitions(association))
                .collect(toList());

        if (transitions.isEmpty()) {
            return FuzzyWeight.ZERO;
        }

        ValenceResult valenceResult = ValenceFunction.INSTANCE
                .calculate(affordances.getPositiveWeight(), affordances.getNegativeWeight(), transitions);

        return new FuzzyWeight(valenceResult.getPositive(), valenceResult.getNegative());
    }

    private Stream<ActionGoalTransition> resolveTransitions(AssociationData association) {
        String actionName = association.getAction(actionMeta.keySet()).getName();
        double truthValue = association.getAssociation().getTruthValue();

        return actionGoalTransitions.get(actionName).stream()
                .map(transition -> new ActionGoalTransition(transition, actionMeta, goalMeta, truthValue));
    }
}
