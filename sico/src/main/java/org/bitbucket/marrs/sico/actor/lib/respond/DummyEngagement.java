package org.bitbucket.marrs.sico.actor.lib.respond;

import static java.util.stream.Collectors.averagingDouble;
import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calculateAverage;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.NEGATIVE;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.POSITIVE;

import java.util.function.Function;
import java.util.function.ToDoubleFunction;

import org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

@SuppressWarnings("unused")
public final class DummyEngagement extends TypedAtomicActor {

    private static final String FEATURES_IN = "Features";
    private static final String AFFORDANCES_IN = "Affordances";
    private static final String AESTHETICS_IN = "Aesthetics";
    private static final String EPISTEMICS_IN = "Epistemics";
    private static final String RELEVANCE_IN = "Relevance";
    private static final String VALENCE_IN = "Valence";
    private static final String SIMILARITY_IN = "Similarity";

    private static final String ENGAGEMENT_OUT = "Engagement";
    private static final String ENGAGEMENT_OUT_TOTAL = "Engagement total";

    private final TypedIOPort featuresInput;
    private final TypedIOPort aestheticsInput;
    private final TypedIOPort epistemicsInput;
    private final TypedIOPort affordancesInput;
    private final TypedIOPort relevanceInput;
    private final TypedIOPort valenceInput;
    private final TypedIOPort similarityInput;
    private final TypedIOPort engagementOutput;
    private final TypedIOPort engagementOutputTotal;

    public DummyEngagement(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        featuresInput = createRecordInputPort(this, FEATURES_IN);

        aestheticsInput = createRecordInputPort(this, AESTHETICS_IN);
        epistemicsInput = createRecordInputPort(this, EPISTEMICS_IN);
        affordancesInput = createRecordInputPort(this, AFFORDANCES_IN);

        relevanceInput = createRecordInputPort(this, RELEVANCE_IN);
        valenceInput = createRecordInputPort(this, VALENCE_IN);

        similarityInput = createRecordInputPort(this, SIMILARITY_IN);

        engagementOutput = createRecordOutputPort(this, ENGAGEMENT_OUT);
        engagementOutputTotal = createTypedOutputPort(this, ENGAGEMENT_OUT_TOTAL, FUZZY_WEIGHT);
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        RecordToken aesthetics = (RecordToken) aestheticsInput.get(0);

        engagementOutput.send(0, aesthetics);
        engagementOutputTotal.send(0, calculateAverage(aesthetics));
    }

    public TypedIOPort getFeaturesInput() {
        return featuresInput;
    }

    public TypedIOPort getAestheticsInput() {
        return aestheticsInput;
    }

    public TypedIOPort getEpistemicsInput() {
        return epistemicsInput;
    }

    public TypedIOPort getAffordancesInput() {
        return affordancesInput;
    }

    public TypedIOPort getRelevanceInput() {
        return relevanceInput;
    }

    public TypedIOPort getValenceInput() {
        return valenceInput;
    }

    public TypedIOPort getSimilarityInput() {
        return similarityInput;
    }

    public TypedIOPort getEngagementOutput() {
        return engagementOutput;
    }

    public TypedIOPort getEngagementOutputTotal() {
        return engagementOutputTotal;
    }
}
