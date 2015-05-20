package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.TypedIORelation;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class AppraisalContainer extends TypedCompositeActor {

    private static final String FEATURES_IN = "Features";
    private static final String ETHICS_IN = "Ethics";
    private static final String AFFORDANCES_IN = "Affordances";

    private static final String VALENCE_OUT_TOTAL = "Valence total";
    private static final String VALENCE_OUT = "Valence";
    private static final String RELEVANCE_OUT = "Relevance";
    private static final String RELEVANCE_OUT_TOTAL = "Relevance total";

    private static final String RELEVANCE_ACTOR = "Relevance";
    private static final String VALENCE_ACTOR = "Valence";

    private static final String FEATURES_IN_CONNECTION = "Features input connection";
    private static final String ETHICS_IN_CONNECTION = "Ethics input connection";
    private static final String AFFORDANCES_IN_CONNECTION = "Affordances input connection";
    private static final String VALENCE_OUT_CONNECTION = "Valence connection";
    private static final String VALENCE_OUT_TOTAL_CONNECTION = "Total valence connection";
    private static final String RELEVANCE_OUT_CONNECTION = "Relevance connection";
    private static final String RELEVANCE_OUT_TOTAL_CONNECTION = "Total relevance connection";

    public AppraisalContainer(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);
        init();
    }

    private void init() throws IllegalActionException, NameDuplicationException {
        TypedIOPort featuresInput = createRecordInputPort(this, FEATURES_IN);
        TypedIOPort ethicsInput = createRecordInputPort(this, ETHICS_IN);
        TypedIOPort affordancesInput = createRecordInputPort(this, AFFORDANCES_IN);

        TypedIOPort valenceOutput = createRecordOutputPort(this, VALENCE_OUT);
        TypedIOPort valenceOutputTotal = createRecordOutputPort(this, VALENCE_OUT_TOTAL);

        TypedIOPort relevanceOutput = createRecordOutputPort(this, RELEVANCE_OUT);
        TypedIOPort relevanceOutputTotal = createRecordOutputPort(this, RELEVANCE_OUT_TOTAL);

        DummyAppraisal relevance = new DummyAppraisal(this, RELEVANCE_ACTOR);
        DummyAppraisal valence = new DummyAppraisal(this, VALENCE_ACTOR);

        TypedIORelation featuresInputConn = new TypedIORelation(this, FEATURES_IN_CONNECTION);
        TypedIORelation ethicsInputConn = new TypedIORelation(this, ETHICS_IN_CONNECTION);
        TypedIORelation affordancesInputConn = new TypedIORelation(this, AFFORDANCES_IN_CONNECTION);

        TypedIORelation valenceConn = new TypedIORelation(this, VALENCE_OUT_CONNECTION);
        TypedIORelation totalValenceConn = new TypedIORelation(this, VALENCE_OUT_TOTAL_CONNECTION);

        TypedIORelation relevanceConn = new TypedIORelation(this, RELEVANCE_OUT_CONNECTION);
        TypedIORelation totalRelevanceConn = new TypedIORelation(this, RELEVANCE_OUT_TOTAL_CONNECTION);

        featuresInput.link(featuresInputConn);
        ethicsInput.link(ethicsInputConn);
        affordancesInput.link(affordancesInputConn);
        connectInputs(relevance, featuresInputConn, ethicsInputConn, affordancesInputConn);
        connectInputs(valence, featuresInputConn, ethicsInputConn, affordancesInputConn);

        valence.getOutput().link(valenceConn);
        valenceOutput.link(valenceConn);

        valence.getOutputTotal().link(totalValenceConn);
        valenceOutputTotal.link(totalValenceConn);

        relevance.getOutput().link(relevanceConn);
        relevanceOutput.link(relevanceConn);

        relevance.getOutputTotal().link(totalRelevanceConn);
        relevanceOutputTotal.link(totalRelevanceConn);
    }

    private void connectInputs(Appraisal appraisalActor,
            TypedIORelation featuresInputConn,
            TypedIORelation ethicsInputConn,
            TypedIORelation affordancesInputConn) throws IllegalActionException {
        appraisalActor.getFeaturesInput().link(featuresInputConn);
        appraisalActor.getEthicsInput().link(ethicsInputConn);
        appraisalActor.getAffordancesInput().link(affordancesInputConn);
    }
}
