package org.bitbucket.marrs.sico.actor.lib.input;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bitbucket.marrs.sico.actor.lib.util.PortUtil;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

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
 * {@code AppraisalDataConnector} provides data necessary for the appraisal
 * process.
 * <p>
 * The data can be either retrieved from a file or from an epistemics engine.
 * <p>
 * If the data is retrieved from files, the following files must be present in
 * the data directory:
 * <ul>
 *      <li>actions.json</li>
 *      <li>action_meta.json</li>
 *      <li>action_goals.json</li>
 *      <li>action_goals_meta.json</li>
 *      <li>goal_meta.json</li>
 * </ul>
 */
public final class JsonInput extends TypedAtomicActor {

	private static final Type FEATURE_INFO_LIST = new TypeToken<List<FeatureInfo>>(){}.getType();
    /**
     * Input for the features. The type of the port is {@link BaseType#RECORD}
     * with values of type {@link BaseType#DOUBLE}.
     */
    public TypedIOPort rawInput;

    /**
     * Output port for feature - action associations. The output is of type
     * {@link BaseType#RECORD} where the keys are feature names and the values
     * are arrays of JSON strings that describe the associations of features
     * with actions. The JSON strings contain a JSON object describing the
     * feature in the property "concept1", a JSON object describing the action
     * in the property "concept2" and the truth value of the association in the
     * property "truthValue".
     */
    public TypedIOPort featuresOutput;

    /**
     * Output port for data about the actions. The output is of type
     * {@link BaseType#RECORD} where the keys are action names and the values
     * are JSON strings that hold data about the actions. The JSON strings
     * contain a JSON object describing the action in the property "concept",
     * the name of the data in the property "relation" and a string
     * representation of the value of the data in the property "value".
     */
    public TypedIOPort aestheticsOutput;
    public TypedIOPort ethicsOutput;
    public TypedIOPort epistemicsOutput;
    public TypedIOPort affordancesOutput;

    public JsonInput(Workspace workspace) throws IllegalActionException, NameDuplicationException {
        super(workspace);
        init();
    }

    public JsonInput(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
        init();
    }

    private void init() throws IllegalActionException, NameDuplicationException {
        this.rawInput = PortUtil.createTypedInputPort(this, "rawInput", BaseType.STRING);

        this.featuresOutput = createRecordOutputPort(this, "Features");
        this.aestheticsOutput = createRecordOutputPort(this, "Aesthetics");
        this.ethicsOutput = createRecordOutputPort(this, "Ethics");
        this.epistemicsOutput = createRecordOutputPort(this, "Epistemics");
        this.affordancesOutput = createRecordOutputPort(this, "Affordances");
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        try {
            String jsonInput = normalize(rawInput.get(0).toString());

            Map<String, Token> featureWeights = new HashMap<>();
            Map<String, Token> aestheticsWeights = new HashMap<>();
            Map<String, Token> ethicsWeights = new HashMap<>();
            Map<String, Token> epistemicsWeights = new HashMap<>();
            Map<String, Token> affordancesWeights = new HashMap<>();

            List<FeatureInfo> featureInfoList = new Gson().fromJson(jsonInput, FEATURE_INFO_LIST);
            for (FeatureInfo info : featureInfoList) {
                info.validate();

                featureWeights.put(info.getName(), info.getFeatureWeights());
                aestheticsWeights.put(info.getName(), info.getAestheticsWeights());
                ethicsWeights.put(info.getName(), info.getEthicsWeights());
                epistemicsWeights.put(info.getName(), info.getEpistemicsWeights());
                affordancesWeights.put(info.getName(), info.getAffordancesWeights());
            }

            featuresOutput.send(0, new RecordToken(featureWeights));
            aestheticsOutput.send(0, new RecordToken(aestheticsWeights));
            ethicsOutput.send(0, new RecordToken(ethicsWeights));
            epistemicsOutput.send(0, new RecordToken(epistemicsWeights));
            affordancesOutput.send(0, new RecordToken(affordancesWeights));
        } catch (Exception e) {
            throw new IllegalActionException(e.getMessage());
        }
    }

    private String normalize(String string) {
        String normalized = string.trim();
        if (normalized.startsWith("\"") || normalized.startsWith("'")) {
            normalized = normalized.substring(1);
        }
        if (normalized.endsWith("\"") || normalized.endsWith("'")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }

        return normalized;
    }
}
