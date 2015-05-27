package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.ComponentRelation;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class Engagement extends TypedCompositeActor {

    private static final String FEATURES_IN = "Features";
    private static final String AFFORDANCES_IN = "Affordances";
    private static final String AESTHETICS_IN = "Aesthetics";
    private static final String EPISTEMICS_IN = "Epistemics";
    private static final String RELEVANCE_IN = "Relevance";
    private static final String VALENCE_IN = "Valence";
    private static final String SIMILARITY_IN = "Similarity";

    private static final String ENGAGEMENT_OUT = "Engagement";
    private static final String ENGAGEMENT_OUT_TOTAL = "Engagement total";

    private static final String TRADEOFF_OUT = "Tradeoff";
    private static final String TRADEOFF_OUT_TOTAL = "Tradeoff total";

    private static final String ENGAGEMENT_ACTOR = "Engagement";
    private static final String IDT_ACTOR = "Tradeoff";

    public Engagement(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        TypedIOPort featuresInput = createRecordInputPort(this, FEATURES_IN);

        TypedIOPort aestheticsInput = createRecordInputPort(this, AESTHETICS_IN);
        TypedIOPort epistemicsInput = createRecordInputPort(this, EPISTEMICS_IN);
        TypedIOPort affordancesInput = createRecordInputPort(this, AFFORDANCES_IN);

        TypedIOPort relevanceInput = createRecordInputPort(this, RELEVANCE_IN);
        TypedIOPort valenceInput = createRecordInputPort(this, VALENCE_IN);

        TypedIOPort similarityInput = createRecordInputPort(this, SIMILARITY_IN);

        TypedIOPort engagementOutput = createRecordOutputPort(this, ENGAGEMENT_OUT);
        TypedIOPort engagementOutputTotal = createTypedOutputPort(this, ENGAGEMENT_OUT_TOTAL, FUZZY_WEIGHT);

        TypedIOPort tradeoffOutput = createRecordOutputPort(this, TRADEOFF_OUT);
        TypedIOPort tradeoffOutputTotal = createTypedOutputPort(this, TRADEOFF_OUT_TOTAL, BaseType.DOUBLE);

        DummyEngagement engagement = new DummyEngagement(this, ENGAGEMENT_ACTOR);
        IDT tradeoff = new IDT(this, IDT_ACTOR);

        connect(featuresInput, engagement.getFeaturesInput());
        connect(affordancesInput, engagement.getAffordancesInput());
        connect(aestheticsInput, engagement.getAestheticsInput());
        connect(epistemicsInput, engagement.getEpistemicsInput());
        connect(relevanceInput, engagement.getRelevanceInput());
        connect(valenceInput, engagement.getValenceInput());
        connect(similarityInput, engagement.getSimilarityInput());

        ComponentRelation connect = connect(engagement.getEngagementOutput(), tradeoff.getEngagementInput());
        engagementOutput.link(connect);

        connect(engagement.getEngagementOutputTotal(), engagementOutputTotal);
        connect(tradeoff.getTradeoffOutput(), tradeoffOutput);
        connect(tradeoff.getTradeoffOutputTotal(), tradeoffOutputTotal);
    }
}
