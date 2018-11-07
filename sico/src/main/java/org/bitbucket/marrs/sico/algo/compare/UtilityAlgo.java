package org.bitbucket.marrs.sico.algo.compare;

import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

import org.bitbucket.marrs.sico.selemca.entity.AssociationData;
import org.bitbucket.marrs.sico.selemca.entity.ConceptMeta;

public final class UtilityAlgo {
    private Map<String, Collection<AssociationData>> featureActionAssociationsInput;
    private Map<String, ConceptMeta> actionMetaInput;
    private Map<String, Collection<AssociationData>> actionGoalTransitionsInput;
    private Map<String, ConceptMeta> goalMetaInput;

    public UtilityAlgo(Map<String, Collection<AssociationData>> featureActionAssociationsInput,
            Map<String, ConceptMeta> actionMetaInput,
            Map<String, Collection<AssociationData>> actionGoalTransitionsInput,
            Map<String, ConceptMeta> goalMetaInput) {
        this.featureActionAssociationsInput = featureActionAssociationsInput;
        this.actionMetaInput = actionMetaInput;
        this.actionGoalTransitionsInput = actionGoalTransitionsInput;
        this.goalMetaInput = goalMetaInput;
    }

    public UtilityResult calcluateUtility(Set<String> features) {
        Map<String, UtilityResult.FeatureEntry> featureUtilities = new HashMap<>();
        List<ActionGoalTransition> allTransitions = new ArrayList<>();
        Set<String> maxActionNames = new HashSet<>();
        for (String featureName : features) {
            List<ActionGoalTransition> transitions = featureActionAssociationsInput.get(featureName).stream()
                    .flatMap(resolveTransitions(actionGoalTransitionsInput, actionMetaInput, goalMetaInput))
                    .collect(toList());
            if (transitions.isEmpty()) {
                continue;
            }

            allTransitions.addAll(transitions);

            UtilityResult.FeatureEntry utilityResult = UtilityFunction.AVG.calculate(transitions);
//            UtilityResult.FeatureEntry utilityResult = UtilityFunction.RECURSIVE_MEAN.calculate(transitions);
            featureUtilities.put(featureName, utilityResult);
            maxActionNames.add(utilityResult.getMaxUtilityAction());
        }

        return new UtilityResult(featureUtilities, allTransitions);
    }

    private Function<AssociationData, Stream<ActionGoalTransition>> resolveTransitions(
            Map<String, Collection<AssociationData>> actionGoalTransitions,
            Map<String, ConceptMeta> actionMeta,
            Map<String, ConceptMeta> goalMeta) {
        return association -> {
                String actionName = association.getAction(actionMeta.keySet()).getName();
                double truthValue = association.getAssociation().getTruthValue();

                return actionGoalTransitions.get(actionName).stream()
                        .map(transition -> new ActionGoalTransition(transition, actionMeta, goalMeta, truthValue));
        };
    }
}
