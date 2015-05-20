package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.TypedIORelation;
import ptolemy.actor.lib.Expression;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public class Similarity extends TypedCompositeActor {

    private static final String FEATURES_IN = "Features";
    private static final String SELF_IN = "Features self";
    private static final String SIMILARITY_OUT = "Similarity";
    private static final String SIMILARITY_TOTAL_OUT = "Similarity total";

    private static final String DISTANCE_ACTOR = "Similarity Distance";

    private static final String FEATURES_IN_CONNECTION = "Features input connection";
    private static final String OUT_CONNECTION = "Output connection";
    private static final String OUT_TOTAL_CONNECTION = "Output total connection";

    public Similarity(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        TypedIOPort featuresInput = createRecordInputPort(this, FEATURES_IN);

        TypedIOPort similarityOutput = createRecordOutputPort(this, SIMILARITY_OUT);
        TypedIOPort similarityOutputTotal = createTypedOutputPort(this, SIMILARITY_TOTAL_OUT, BaseType.DOUBLE);

        Expression selfSource = new Expression(this, SELF_IN);
        SimilarityDistance similarityDistance = new SimilarityDistance(this, DISTANCE_ACTOR);

        TypedIORelation featuresInputConn = new TypedIORelation(this, FEATURES_IN_CONNECTION);
        TypedIORelation outputConn = new TypedIORelation(this, OUT_CONNECTION);
        TypedIORelation outputTotalConn = new TypedIORelation(this, OUT_TOTAL_CONNECTION);

        featuresInput.link(featuresInputConn);
        similarityDistance.getOtherInput().link(featuresInputConn);

        connect(selfSource.output, similarityDistance.getSelfInput());

        similarityDistance.getOutput().link(outputConn);
        similarityOutput.link(outputConn);

        similarityDistance.getOutputTotal().link(outputTotalConn);
        similarityOutputTotal.link(outputTotalConn);
    }
}
