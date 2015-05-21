package org.bitbucket.marrs.sico.actor.lib.respond;

import static java.util.stream.Collectors.averagingDouble;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.NEGATIVE;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.POSITIVE;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

@SuppressWarnings("unused")
public final class DummyUseIntentions extends TypedAtomicActor {

    private enum Action {
        POSITIVE, NEGATIVE, CHANGE, AVOID;
    }

    private static final String FEATURES_IN = "Features";
    private static final String ETHICS_IN = "Ethics";
    private static final String AFFORDANCES_IN = "Affordances";
    private static final String SIMILARITY_IN = "Similarity";
    private static final String RELEVANCE_IN = "Relevance";
    private static final String VALENCE_IN = "Valence";

    private static final String USE_INTENTIONS_OUT = "Use Intentions";
    private static final String USE_INTENTIONS_OUT_TOTAL = "Use Intentions total";

    private final TypedIOPort featuresInput;
    private final TypedIOPort ethicsInput;
    private final TypedIOPort affordancesInput;
    private final TypedIOPort relevanceInput;
    private final TypedIOPort valenceInput;
    private final TypedIOPort similarityInput;
    private final TypedIOPort useIntentionsOutput;
    private final TypedIOPort useIntentionsOutputTotal;

    public DummyUseIntentions(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        featuresInput = createRecordInputPort(this, FEATURES_IN);

        ethicsInput = createRecordInputPort(this, ETHICS_IN);
        affordancesInput = createRecordInputPort(this, AFFORDANCES_IN);

        relevanceInput = createRecordInputPort(this, RELEVANCE_IN);
        valenceInput = createRecordInputPort(this, VALENCE_IN);

        similarityInput = createRecordInputPort(this, SIMILARITY_IN);

        useIntentionsOutput = createRecordOutputPort(this, USE_INTENTIONS_OUT);
        useIntentionsOutputTotal = createTypedOutputPort(this, USE_INTENTIONS_OUT_TOTAL, FUZZY_WEIGHT);
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        RecordToken relevance = (RecordToken) relevanceInput.get(0);

        double avgRelevance = calulateAverage(relevance, POSITIVE);
        double avgIrrelevance = calulateAverage(relevance, NEGATIVE);

        Map<String, Token> useIntentions = new HashMap<>();
        useIntentions.put(Action.POSITIVE.name(), new FuzzyWeightToken(avgRelevance, avgIrrelevance));
        useIntentions.put(Action.NEGATIVE.name(), new FuzzyWeightToken(avgIrrelevance, avgRelevance));
        useIntentions.put(Action.CHANGE.name(), new FuzzyWeightToken(0.0, 0.0));
        useIntentions.put(Action.AVOID.name(), new FuzzyWeightToken(0.0, 0.0));

        RecordToken useIntentionsRecord = new RecordToken(useIntentions);
        useIntentionsOutput.send(0, useIntentionsRecord);
        useIntentionsOutputTotal.send(0, calulateAverage(useIntentionsRecord));
    }

    private FuzzyWeightToken calulateAverage(RecordToken fuzzyWeightsRecord) throws IllegalActionException {
        double positiveAvg = calulateAverage(fuzzyWeightsRecord, POSITIVE);
        double negativeAvg = calulateAverage(fuzzyWeightsRecord, NEGATIVE);

        return new FuzzyWeightToken(positiveAvg, negativeAvg);
    }

    private double calulateAverage(RecordToken fuzzyWeightsRecord, String field) {
        Function<String, RecordToken> getValue =
                label -> (RecordToken) fuzzyWeightsRecord.get(label);

        ToDoubleFunction<RecordToken> getFuzzyWeight =
                weights -> ((DoubleToken) weights.get(field)).doubleValue();

        return fuzzyWeightsRecord.labelSet().stream()
                .map(getValue)
                .collect(averagingDouble(getFuzzyWeight));
    }
}
