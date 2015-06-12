package org.bitbucket.marrs.sico.actor.lib.respond;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;
import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calulateAverage;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import java.util.Map;
import java.util.function.Function;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

@SuppressWarnings("unused")
public final class DummyUseIntentions extends TypedAtomicActor {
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

        Function<String, Token> toPositiveRel = l -> ((FuzzyWeightToken) relevance.get(l)).getPositiveWeightToken();
        Map<String, Token> useIntentions = relevance.labelSet().stream()
                .collect(toMap(identity(), toPositiveRel));

        useIntentionsOutput.send(0, new RecordToken(useIntentions));
        useIntentionsOutputTotal.send(0, calulateAverage(relevance));
    }
}
