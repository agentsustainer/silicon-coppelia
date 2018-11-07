package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.bitbucket.marrs.sico.actor.lib.base.MultiRecordTransformation;
import org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator;
import org.bitbucket.marrs.sico.algo.compare.RelevanceAlgo;
import org.bitbucket.marrs.sico.algo.util.FuzzyWeight;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;
import org.bitbucket.marrs.sico.selemca.entity.AssociationData;
import org.bitbucket.marrs.sico.selemca.entity.ConceptMeta;

import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import ptolemy.actor.TypedIOPort;
import ptolemy.data.RecordToken;
import ptolemy.data.StringToken;
import ptolemy.data.Token;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;
import ptolemy.kernel.util.Workspace;

public final class Relevance extends MultiRecordTransformation<FuzzyWeightToken> {
    private static final Gson GSON = new Gson();
    @SuppressWarnings("serial")
    private static final java.lang.reflect.Type ASSOCIATION_COLLECTION = new TypeToken<Collection<AssociationData>>(){/**/}.getType();

    public static final int MODEL_DIM = 7;

    private static final String FEATURES_IN = "features";
    private static final String FEATURES_IN_DISP = "Features";
    private static final String FEATURE_TO_ACTION_IN = "featureToActionInput";
    private static final String FEATURE_TO_ACTION_IN_DISP = "Feature - Actions";
    private static final String ACTION_IN = "actionInput";
    private static final String ACTION_IN_DISP = "Actions";
    private static final String ACTION_TO_GOAL_IN = "actionToGoalInput";
    private static final String ACTION_TO_GOAL_IN_DISP = "Action - Goals";
    private static final String GOAL_IN = "goalInput";
    private static final String GOAL_IN_DISP = "Goals";

    /**
     * Input port for feature - action associations. The port is of type
     * {@link BaseType#RECORD} where the keys are feature names and the values
     * are arrays of JSON strings that describe the associations of features
     * with actions. The JSON strings contain a JSON object describing the
     * feature in the property "concept1", a JSON object describing the action
     * in the property "concept2" and the truth value of the association in the
     * property "truthValue".
     */
    public TypedIOPort featuresInput;

    /**
     * Input port for feature - action associations. The port is of type
     * {@link BaseType#RECORD} where the keys are feature names and the values
     * are arrays of JSON strings that describe the associations of features
     * with actions. The JSON strings contain a JSON object describing the
     * feature in the property "concept1", a JSON object describing the action
     * in the property "concept2" and the truth value of the association in the
     * property "truthValue".
     */
    public TypedIOPort featureToActionInput;

    /**
     * Input port for data about the actions. The port is of type
     * {@link BaseType#RECORD} where the keys are action names and the values
     * are JSON strings that hold data about the actions. The JSON strings
     * contain a JSON object describing the action in the property "concept",
     * the name of the data in the property "relation" and a string
     * representation of the value of the data in the property "value".
     */
    public TypedIOPort actionInput;

    /**
     * Input port for action - goal associations. The port is of type
     * {@link BaseType#RECORD} where the keys are action names and the values
     * are arrays of JSON string tuples that describe the associations of
     * actions with the goals.
     * <p>
     * The first entry in the tuple is a JSON object that contains a JSON
     * object describing the action in the property "concept1", a JSON object
     * describing the goal in the property "concept2" and the truth value of
     * the association in the property "truthValue".
     * <p>
     * The second entry in the tuple is a JSON object that contains a JSON
     * object describing data related to the association. It contains a JSON
     * object describing the action in the property "concept1", a JSON object
     * describing the goal in the property "concept2", the name of the data in
     * the property "relation" and a string representation of the value of the
     * data in the property "value".
     */
    public TypedIOPort actionToGoalInput;

    /**
     * Input port for data about the goals. The port is of type
     * {@link BaseType#RECORD} where the keys are goal names and the values
     * are arrays of JSON strings that hold data about the goals. The JSON
     * strings contain a JSON object describing the goal in the property
     * "concept", the name of the data in the property "relation" and a string
     * representation of the value of the data in the property "value".
     */
    public TypedIOPort goalInput;

    public Relevance(Workspace workspace) throws IllegalActionException, NameDuplicationException {
        super(workspace, ImmutableList.of(FEATURES_IN), FUZZY_WEIGHT, FUZZY_WEIGHT);
        init();
    }

    public Relevance(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name, ImmutableList.of(FEATURES_IN), FUZZY_WEIGHT, FUZZY_WEIGHT);
        init();
    }

    private void init() throws IllegalActionException, NameDuplicationException {
        featuresInput = getInput(0);
        featuresInput.setDisplayName(FEATURES_IN_DISP);

        featureToActionInput = createRecordInputPort(this, FEATURE_TO_ACTION_IN);
        featureToActionInput.setDisplayName(FEATURE_TO_ACTION_IN_DISP);

        actionInput = createRecordInputPort(this, ACTION_IN);
        actionInput.setDisplayName(ACTION_IN_DISP);

        actionToGoalInput = createRecordInputPort(this, ACTION_TO_GOAL_IN);
        actionToGoalInput.setDisplayName(ACTION_TO_GOAL_IN_DISP);

        goalInput = createRecordInputPort(this, GOAL_IN);
        goalInput.setDisplayName(GOAL_IN_DISP);
    }

    @Override
    protected Transformation<Token, FuzzyWeightToken> getTransformation() throws IllegalActionException {
        RecordToken featureToActions = (RecordToken) featureToActionInput.get(0);
        Map<String, Collection<AssociationData>> featureActionAssociations = parse(featureToActions, ASSOCIATION_COLLECTION);

        RecordToken actions = (RecordToken) actionInput.get(0);
        Map<String, ConceptMeta> actionMeta = parse(actions, ConceptMeta.class);

        RecordToken actionsToGoals = (RecordToken) actionToGoalInput.get(0);
        Map<String, Collection<AssociationData>> actionGoalTransitions = parse(actionsToGoals, ASSOCIATION_COLLECTION);

        RecordToken goals = (RecordToken) goalInput.get(0);
        Map<String, ConceptMeta> goalMeta = parse(goals, ConceptMeta.class);

        RelevanceAlgo relevanceAlgo = new RelevanceAlgo(featureActionAssociations, actionMeta, actionGoalTransitions, goalMeta);

        return (feature, values) -> {
            FuzzyWeight relevance = relevanceAlgo.calculateRelevance(feature);

            return new FuzzyWeightToken(relevance.getPositiveWeight(), relevance.getNegativeWeight());
        };
    }

    @Override
    protected FuzzyWeightToken aggregateOutput(Collection<FuzzyWeightToken> outputs) throws IllegalActionException {
        return FuzzyWeightCalculator.calculateMax(outputs);
    }

    private <T> Map<String, T> parse(RecordToken record, Class<T> clazz) throws IllegalActionException {
        return parse(record, json -> GSON.fromJson(json, clazz));
    }

    private <T> Map<String, T> parse(RecordToken record, java.lang.reflect.Type type) throws IllegalActionException {
        return parse(record, json -> GSON.fromJson(json, type));
    }

    private <T> Map<String, T> parse(RecordToken record, Function<String, T> parse) throws IllegalActionException {
        Map<String, T> result = new HashMap<>();
        for (String label : record.labelSet()) {
            String json = StringToken.convert(record.get(label)).stringValue();
            result.put(label, parse.apply(json));
        }

        return result;
    }

    public static final class RelevanceContext {
        Map<String, Collection<AssociationData>> featureActionAssociations;
        Map<String, ConceptMeta> actionMeta;
        Map<String, Collection<AssociationData>> actionGoalTransitions;
        Map<String, ConceptMeta> goalMeta;

        public RelevanceContext(Map<String, Collection<AssociationData>> featureActionAssociations,
                Map<String, ConceptMeta> actionMeta,
                Map<String, Collection<AssociationData>> actionGoalTransitions,
                Map<String, ConceptMeta> goalMeta) {
            this.featureActionAssociations = featureActionAssociations;
            this.actionMeta = actionMeta;
            this.actionGoalTransitions = actionGoalTransitions;
            this.goalMeta = goalMeta;
        }
    }
}
