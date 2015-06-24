package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.actor.lib.base.DomainPort;
import org.bitbucket.marrs.sico.actor.lib.encode.Encoding;
import org.bitbucket.marrs.sico.data.type.FuzzyWeightType;

import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.TypedIORelation;
import ptolemy.actor.lib.Discard;
import ptolemy.actor.lib.Expression;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class Similarity extends TypedCompositeActor {

    private static final String FEATURES_IN = "Features";
    private static final String SIMILARITY_OUT = "Similarity";
    private static final String SIMILARITY_TOTAL_OUT = "Similarity total";

    private static final String FEATURE_SINK = "featureSink";
    private static final String SELF_ENCODER_ACTOR = "Encoder Self";
    private static final String DISTANCE_ACTOR = "Similarity Distance";
    private static final String SELF_SOURCE = "Features self";
    private static final String WEIGHTS_SOURCE = "Weights";

    private static final String WEIGHTS_CONNECTION = "weightsConnection";

    /**
     * Input port for the features. The port is of type {@link BaseType#RECORD}.
     */
    public TypedIOPort featuresInput;

    /**
     * Input port for the feature values in the ethic domain. The port is of
     * type {@link BaseType#RECORD} with values of type {@link FuzzyWeightType}.
     */
    public TypedIOPort ethicsInput;

    /**
     * Input port for the feature values in the affordances domain. The port is
     * of type {@link BaseType#RECORD} with values of type {@link FuzzyWeightType}.
     */
    public TypedIOPort affordancesInput;

    /**
     * Input port for the feature values in the aesthetics domain. The port is
     * of type {@link BaseType#RECORD} with values of type {@link FuzzyWeightType}.
     */
    public TypedIOPort aestheticsInput;

    /**
     * Input port for the feature values in the epistemics domain. The port is
     * of type {@link BaseType#RECORD} with values of type {@link FuzzyWeightType}.
     */
    public TypedIOPort epistemicsInput;

    /**
     * Output port for the similarity values. The output is of type
     * {@link BaseType#RECORD} with values of type {@link FuzzyWeightType}. The
     * indicative values represents similarity, the counter-indicative values
     * represents dissimilarity.
     */
    public TypedIOPort similarityOutput;

    /**
     * Output port for the aggregate similarity value. The output is of type
     * {@link FuzzyWeightType}. The indicative value represents the total
     * similarity, the counter-indicative value represents total dissimilarity.
     */
    public TypedIOPort similarityOutputTotal;

    private final Expression selfSource;
    private final Expression weightsSource;

    public Similarity(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        featuresInput = createRecordInputPort(this, FEATURES_IN);

        ethicsInput = createRecordInputPort(this, DomainPort.ETHICS.inputName);
        affordancesInput = createRecordInputPort(this, DomainPort.AFFORDANCES.inputName);
        aestheticsInput = createRecordInputPort(this, DomainPort.AESTHETICS.inputName);
        epistemicsInput = createRecordInputPort(this, DomainPort.EPISTEMICS.inputName);

        similarityOutput = createRecordOutputPort(this, SIMILARITY_OUT);
        similarityOutputTotal = createTypedOutputPort(this, SIMILARITY_TOTAL_OUT, FUZZY_WEIGHT);

        Discard featureSink = new Discard(this, FEATURE_SINK);

        selfSource = new Expression(this, SELF_SOURCE);
        weightsSource = new Expression(this, WEIGHTS_SOURCE);

        Encoding selfEncoding = new Encoding(this, SELF_ENCODER_ACTOR);
        SimilarityDistance similarityDistance = new SimilarityDistance(this, DISTANCE_ACTOR);

        connect(featuresInput, featureSink.input);

        connect(selfSource.output, selfEncoding.featureInput);

        connect(selfEncoding.ethicsOutput, similarityDistance.ethicsInputSelf);
        connect(selfEncoding.affordancesOutput, similarityDistance.affordancesInputSelf);
        connect(selfEncoding.aestheticsOutput, similarityDistance.aestheticsInputSelf);
        connect(selfEncoding.epistemicsOutput, similarityDistance.epistemicsInputSelf);

        connect(ethicsInput, similarityDistance.ethicsInput);
        connect(affordancesInput, similarityDistance.affordancesInput);
        connect(aestheticsInput, similarityDistance.aestheticsInput);
        connect(epistemicsInput, similarityDistance.epistemicsInput);

        TypedIORelation weightsConn = new TypedIORelation(this, WEIGHTS_CONNECTION);
        weightsSource.output.link(weightsConn);
        similarityDistance.simmilarityWeightInput.link(weightsConn);
        similarityDistance.dissimmilarityWeightInput.link(weightsConn);

        connect(similarityDistance.getSimilarityOutput(), similarityOutput);
        connect(similarityDistance.getSimilarityOutputTotal(), similarityOutputTotal);
    }

    public Expression getSelfSource() {
        return selfSource;
    }

    public Expression getWeightsSource() {
        return weightsSource;
    }
}
