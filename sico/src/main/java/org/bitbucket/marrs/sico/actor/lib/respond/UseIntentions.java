package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class UseIntentions extends TypedCompositeActor {
    private static final String FEATURES_IN = "Features";
    private static final String ETHICS_IN = "Ethics";
    private static final String AFFORDANCES_IN = "Affordances";
    private static final String SIMILARITY_IN = "Similarity";
    private static final String RELEVANCE_IN = "Relevance";
    private static final String VALENCE_IN = "Valence";

    private static final String USE_INTENTIONS_OUT = "Use Intentions";
    private static final String USE_INTENTIONS_OUT_TOTAL = "Use Intentions total";

    private static final String USE_INTENTIONS_ACTOR = "Use intentions";

    public TypedIOPort featuresInput;
    public TypedIOPort ethicsInput;
    public TypedIOPort affordancesInput;
    public TypedIOPort relevanceInput;
    public TypedIOPort valenceInput;
    public TypedIOPort similarityInput;
    public TypedIOPort useIntentionsOutput;
    public TypedIOPort useIntentionsOutputTotal;

    public UseIntentions(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        featuresInput = createRecordInputPort(this, FEATURES_IN);

        ethicsInput = createRecordInputPort(this, ETHICS_IN);
        affordancesInput = createRecordInputPort(this, AFFORDANCES_IN);

        relevanceInput = createRecordInputPort(this, RELEVANCE_IN);
        valenceInput = createRecordInputPort(this, VALENCE_IN);

        similarityInput = createRecordInputPort(this, SIMILARITY_IN);

        useIntentionsOutput = createRecordOutputPort(this, USE_INTENTIONS_OUT);
        useIntentionsOutputTotal = createTypedOutputPort(this, USE_INTENTIONS_OUT_TOTAL, FUZZY_WEIGHT);

        DummyUseIntentions useIntentions = new DummyUseIntentions(this, USE_INTENTIONS_ACTOR);
        connect(featuresInput, useIntentions.featuresInput);
        connect(ethicsInput, useIntentions.ethicsInput);
        connect(affordancesInput, useIntentions.affordancesInput);
        connect(relevanceInput, useIntentions.relevanceInput);
        connect(valenceInput, useIntentions.valenceInput);
        connect(similarityInput, useIntentions.similarityInput);
        connect(useIntentionsOutput, useIntentions.useIntentionsOutput);
        connect(useIntentionsOutputTotal, useIntentions.useIntentionsOutputTotal);
    }
}
