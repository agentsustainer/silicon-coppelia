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
 * Reads encoded feature weights from JSON data.
 */
public final class JsonEncoder extends TypedAtomicActor {
    private static final Gson GSON = new Gson();
    private static final Type FEATURE_INFO_LIST = new TypeToken<List<FeatureInfo>>(){}.getType();

    public TypedIOPort rawInput;

    public TypedIOPort featuresOutput;
    public TypedIOPort aestheticsOutput;
    public TypedIOPort ethicsOutput;
    public TypedIOPort epistemicsOutput;
    public TypedIOPort affordancesOutput;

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

        this.featuresOutput = createRecordOutputPort(this, "Features");
        this.aestheticsOutput = createRecordOutputPort(this, "Aesthetics");
        this.ethicsOutput = createRecordOutputPort(this, "Ethics");
        this.epistemicsOutput = createRecordOutputPort(this, "Epistemics");
        this.affordancesOutput = createRecordOutputPort(this, "Affordances");
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        String jsonInput = null;
        try {
            jsonInput = normalize(rawInput.get(0).toString());

            Map<String, Token> featureWeights = new HashMap<>();
            Map<String, Token> aestheticsWeights = new HashMap<>();
            Map<String, Token> ethicsWeights = new HashMap<>();
            Map<String, Token> epistemicsWeights = new HashMap<>();
            Map<String, Token> affordancesWeights = new HashMap<>();

            Map<String, Token> beliefs = new HashMap<>();
            Map<String, Token> weightParameters = new HashMap<>();

            List<FeatureInfo> featureInfoList = GSON.fromJson(jsonInput, FEATURE_INFO_LIST);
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
            throw new IllegalActionException(this, e, "Error parsing JSON: " + jsonInput);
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
