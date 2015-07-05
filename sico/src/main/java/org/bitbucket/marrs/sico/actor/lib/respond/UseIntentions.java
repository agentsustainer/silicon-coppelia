package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.base.DomainPort.AFFORDANCES;
import static org.bitbucket.marrs.sico.actor.lib.base.DomainPort.ETHICS;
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
    private static final String FEATURES_IN = "featuresInput";
    private static final String FEATURES_IN_DISP = "Features";
    private static final String SIMILARITY_IN = "similarityInput";
    private static final String SIMILARITY_IN_DISP = "Similarity";
    private static final String RELEVANCE_IN = "relevanceInput";
    private static final String RELEVANCE_IN_DISP = "Relevance";
    private static final String VALENCE_IN = "valenceInput";
    private static final String VALENCE_IN_DISP = "Valence";

    private static final String USE_INTENTIONS_OUT = "useIntentionsOutput";
    private static final String USE_INTENTIONS_OUT_DISP = "Use Intentions";
    private static final String USE_INTENTIONS_OUT_TOTAL = "useIntentionsOutputTotal";
    private static final String USE_INTENTIONS_OUT_TOTAL_DISP = "Use Intentions total";

    private static final String USE_INTENTIONS_ACTOR = "useIntentions";
    private static final String USE_INTENTIONS_ACTOR_DISP = "Use intentions";

    public TypedIOPort featuresInput;
    public TypedIOPort ethicsInput;
    public TypedIOPort affordancesInput;
    public TypedIOPort relevanceInput;
    public TypedIOPort valenceInput;
    public TypedIOPort similarityInput;
    public TypedIOPort useIntentionsOutput;
    public TypedIOPort useIntentionsOutputTotal;

    public DummyUseIntentions useIntentions;

    public UseIntentions(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        featuresInput = createRecordInputPort(this, FEATURES_IN);
        featuresInput.setDisplayName(FEATURES_IN_DISP);

        ethicsInput = createRecordInputPort(this, ETHICS.inputName);
        ethicsInput.setDisplayName(ETHICS.inputDisplayName);
        affordancesInput = createRecordInputPort(this, AFFORDANCES.inputName);
        affordancesInput.setDisplayName(AFFORDANCES.inputDisplayName);

        relevanceInput = createRecordInputPort(this, RELEVANCE_IN);
        relevanceInput.setDisplayName(RELEVANCE_IN_DISP);
        valenceInput = createRecordInputPort(this, VALENCE_IN);
        valenceInput.setDisplayName(VALENCE_IN_DISP);

        similarityInput = createRecordInputPort(this, SIMILARITY_IN);
        similarityInput.setDisplayName(SIMILARITY_IN_DISP);

        useIntentionsOutput = createRecordOutputPort(this, USE_INTENTIONS_OUT);
        useIntentionsOutput.setDisplayName(USE_INTENTIONS_OUT_DISP);
        useIntentionsOutputTotal = createTypedOutputPort(this, USE_INTENTIONS_OUT_TOTAL, FUZZY_WEIGHT);
        useIntentionsOutputTotal.setDisplayName(USE_INTENTIONS_OUT_TOTAL_DISP);

        useIntentions = new DummyUseIntentions(this, USE_INTENTIONS_ACTOR);
        useIntentions.setDisplayName(USE_INTENTIONS_ACTOR_DISP);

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
