package org.bitbucket.marrs.sico.actor.lib.input;

import static org.apache.commons.text.StringEscapeUtils.unescapeJson;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bitbucket.marrs.sico.actor.lib.util.PortUtil;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;
import ptolemy.kernel.util.Workspace;

/**
 * Reads encoded feature weights from JSON data.
 */
public final class JsonEncoder extends TypedAtomicActor {
    private static final Gson GSON = new Gson();

    public TypedIOPort rawInput;

    public TypedIOPort featuresOutput;
    public TypedIOPort weightParametersOutput;
    public TypedIOPort beliefsOutput;

    public JsonEncoder(Workspace workspace) throws IllegalActionException, NameDuplicationException {
        super(workspace);
        init();
    }

    public JsonEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
        init();
    }

    private void init() throws IllegalActionException, NameDuplicationException {
        this.rawInput = PortUtil.createTypedInputPort(this, "rawInput", BaseType.STRING);

        this.featuresOutput = createRecordOutputPort(this, "features");
        this.featuresOutput.setDisplayName("Features");
        this.weightParametersOutput = createRecordOutputPort(this, "weightParameters");
        this.weightParametersOutput.setDisplayName("Weight Parameters");
        this.beliefsOutput = createRecordOutputPort(this, "beliefs");
        this.beliefsOutput.setDisplayName("Beliefs");
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        String jsonInput = normalize(rawInput.get(0).toString());
        try {
            Input input = GSON.fromJson(jsonInput, Input.class);

            featuresOutput.send(0, createDomainEncodings(input.getFeatures()));
            beliefsOutput.send(0, createBeliefRecords(input.getBeliefs()));
            weightParametersOutput.send(0, createWeightParameterRecords(input.getWeightParameters()));
        } catch (JsonSyntaxException | IllegalActionException e) {
            throw new IllegalActionException(this, e, "Error parsing JSON: " + jsonInput);
        }
    }

    private RecordToken createDomainEncodings(List<Feature> features) throws IllegalActionException {
        Map<String, Token> featureWeights = new HashMap<>();
        Map<String, Token> aestheticsWeights = new HashMap<>();
        Map<String, Token> ethicsWeights = new HashMap<>();
        Map<String, Token> epistemicsWeights = new HashMap<>();
        Map<String, Token> affordancesWeights = new HashMap<>();

        for (Feature feature : features) {
            featureWeights.put(feature.getName(), feature.getFeatureWeights());
            aestheticsWeights.put(feature.getName(), feature.getAestheticsWeights());
            ethicsWeights.put(feature.getName(), feature.getEthicsWeights());
            epistemicsWeights.put(feature.getName(), feature.getEpistemicsWeights());
            affordancesWeights.put(feature.getName(), feature.getAffordancesWeights());
        }

        Map<String, Token> domainEncodings = new HashMap<>();
        domainEncodings.put("features", new RecordToken(featureWeights));
        domainEncodings.put("aesthetics", new RecordToken(aestheticsWeights));
        domainEncodings.put("ethics", new RecordToken(ethicsWeights));
        domainEncodings.put("epistemics", new RecordToken(epistemicsWeights));
        domainEncodings.put("affordances", new RecordToken(affordancesWeights));

        return new RecordToken(domainEncodings);
    }

    private RecordToken createBeliefRecords(Beliefs beliefInfo) throws IllegalActionException {
        Map<String, Token> beliefs = new HashMap<>();
        beliefs.put("actionTypes", beliefInfo.getActionTypes());
        beliefs.put("featureToActions", beliefInfo.getFeatureToActions());
        beliefs.put("actionToGoals", beliefInfo.getActionToGoals());
        beliefs.put("goalAmbitions", beliefInfo.getGoalAmbitions());
        beliefs.put("affordances", createDomainEncodings(beliefInfo.getFeaturesSelf()));

        return new RecordToken(beliefs);
    }

    private RecordToken createWeightParameterRecords(WeightParameters weightParameterInfo) throws IllegalActionException {
        Map<String, Token> weightParameters = new HashMap<>();
        weightParameters.put("similarityWeight", weightParameterInfo.getSimilarityWeight());
        weightParameters.put("dissimilarityWeight", weightParameterInfo.getDissimilarityWeight());
        weightParameters.put("idtWeight", weightParameterInfo.getIdtWeight());
        weightParameters.put("satisfactionWeight", weightParameterInfo.getSatisfactionWeight());
        weightParameters.put("engagementWeightMatrix", weightParameterInfo.getEngagementWeightMatrix());
        weightParameters.put("engagementRowMapping", weightParameterInfo.getEngagementRowMapping());
        weightParameters.put("useIntentionsWeightMatrix", weightParameterInfo.getUseIntentionsWeightMatrix());
        weightParameters.put("useIntentionsRowMapping", weightParameterInfo.getUseIntentionsRowMapping());
        weightParameters.put("decisionWeightMatrix", weightParameterInfo.getDecisionWeightMatrix());
        weightParameters.put("decisionRowMapping", weightParameterInfo.getDecisionRowMapping());

        return new RecordToken(weightParameters);
    }

    private String normalize(String string) {
        String normalized = unescapeJson(string);
        if (normalized.startsWith("\"") && normalized.endsWith("\"")) {
        	normalized = normalized.substring(1, normalized.length() - 1);
        }
        
		return normalized;
    }
}
