package org.bitbucket.marrs.sico.actor.lib.encode;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.actor.lib.base.DomainPort;
import org.bitbucket.marrs.sico.actor.lib.input.JsonFileEncoder;
import org.bitbucket.marrs.sico.data.type.FuzzyWeightType;

import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.lib.Discard;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;
import ptolemy.kernel.util.Workspace;

/**
 * Actor for the encoding of the features in the appraisal domains.
 * <p>
 * The actor creates an encoding of the input features in the appraisal domains
 * "Ethics", "Affordances", "Aesthetics", "Epistemics". For each domain an
 * indicative and a counter-indicative weight is created.
 */
public final class Encoding extends TypedCompositeActor {

    private static final String FEATURES_IN = "featuresInput";
    private static final String FEATURES_IN_DISP = "Features";
    private static final String FEATURE_SINK = "featureSink";
    private static final String FEATURE_SINK_DISP = "Discard";

    /**
     * Input for the features. The input expects a {@link BaseType#RECORD} with
     * named features.
     */
    public TypedIOPort featuresInput;

    /**
     * Output for the encoded ethics values for of features. The output is of
     * type {@link BaseType#RECORD}, where the values are of type
     * {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute good/bad.
     */
    public TypedIOPort ethicsOutput;

    /**
     * Output for the aggregate ethics value over all features. The output is
     * of {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute good/bad.
     */
    public TypedIOPort ethicsOutputTotal;

    /**
     * Output for the encoded affordances values of the features. The output is of
     * type {@link BaseType#RECORD}, where the values are of type
     * {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute aid/obstacle.
     */
    public TypedIOPort affordancesOutput;

    /**
     * Output for the aggregate affordances value over all features. The output is
     * of {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute aid/obstacle.
     */
    public TypedIOPort affordancesOutputTotal;

    /**
     * Output for the encoded aesthetics values of the features. The output is of
     * type {@link BaseType#RECORD}, where the values are of type
     * {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute beautiful/ugly.
     */
    public TypedIOPort aestheticsOutput;

    /**
     * Output for the aggregate aestheticsvalue over all features. The output is
     * of {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute beautiful/ugly.
     */
    public TypedIOPort aestheticsOutputTotal;

    /**
     * Output for the encoded epistemics values of the features. The output is of
     * type {@link BaseType#RECORD}, where the values are of type
     * {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute realistic/unrealistic.
     */
    public TypedIOPort epistemicsOutput;

    /**
     * Output for the epistemics value over all features. The output is
     * of {@link FuzzyWeightType}. The indicative/counter-indicative value of an
     * output value is associated with the attribute realistic/unrealistic.
     */
    public TypedIOPort epistemicsOutputTotal;

    public JsonFileEncoder jsonFileEncoder;
    public Discard featureSink;

    public Encoding(Workspace workspace) throws IllegalActionException, NameDuplicationException {
        super(workspace);
        init();
    }

    public Encoding(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
        init();
    }

    private void init() throws IllegalActionException, NameDuplicationException {
        this.featuresInput = createRecordInputPort(this, FEATURES_IN);
        this.featuresInput.setDisplayName(FEATURES_IN_DISP);

        this.featureSink = new Discard(this, FEATURE_SINK);
        this.featureSink.setDisplayName(FEATURE_SINK_DISP);

        this.ethicsOutput = createRecordOutputPort(this, DomainPort.ETHICS.outputName);
        this.ethicsOutput.setDisplayName(DomainPort.ETHICS.outputDisplayName);
        this.ethicsOutputTotal = createTypedOutputPort(this, DomainPort.ETHICS.outputNameTotal, FUZZY_WEIGHT);
        this.ethicsOutputTotal.setDisplayName(DomainPort.ETHICS.outputDisplayNameTotal);

        this.affordancesOutput = createRecordOutputPort(this, DomainPort.AFFORDANCES.outputName);
        this.affordancesOutput.setDisplayName(DomainPort.AFFORDANCES.outputDisplayName);
        this.affordancesOutputTotal = createTypedOutputPort(this, DomainPort.AFFORDANCES.outputNameTotal, FUZZY_WEIGHT);
        this.affordancesOutputTotal.setDisplayName(DomainPort.AFFORDANCES.outputDisplayNameTotal);

        this.aestheticsOutput = createRecordOutputPort(this, DomainPort.AESTHETICS.outputName);
        this.aestheticsOutput.setDisplayName(DomainPort.AESTHETICS.outputDisplayName);
        this.aestheticsOutputTotal = createTypedOutputPort(this, DomainPort.AESTHETICS.outputNameTotal, FUZZY_WEIGHT);
        this.aestheticsOutputTotal.setDisplayName(DomainPort.AESTHETICS.outputDisplayNameTotal);

        this.epistemicsOutput = createRecordOutputPort(this, DomainPort.EPISTEMICS.outputName);
        this.epistemicsOutput.setDisplayName(DomainPort.EPISTEMICS.outputDisplayName);
        this.epistemicsOutputTotal = createTypedOutputPort(this, DomainPort.EPISTEMICS.outputNameTotal, FUZZY_WEIGHT);
        this.epistemicsOutputTotal.setDisplayName(DomainPort.EPISTEMICS.outputDisplayNameTotal);

        this.jsonFileEncoder = new JsonFileEncoder(this, "jsonFileEncoder");

        connect(this.featuresInput, this.featureSink.input);

        connect(ethicsOutput, jsonFileEncoder.ethicsOutput);
        connect(affordancesOutput, jsonFileEncoder.affordancesOutput);
        connect(aestheticsOutput, jsonFileEncoder.aestheticsOutput);
        connect(epistemicsOutput, jsonFileEncoder.epistemicsOutput);
    }
}
