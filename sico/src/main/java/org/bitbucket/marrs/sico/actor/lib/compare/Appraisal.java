package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.NoTokenException;
import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.RecordToken;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

abstract class Appraisal extends TypedAtomicActor {

    private static final String AFFORDANCES_INPUT = "affordances";
    private static final String FEATURES_INPUT = "features";
    private static final String ETHICS_INPUT = "ethics";

    private final TypedIOPort features;
    private final TypedIOPort ethics;
    private final TypedIOPort affordances;

    private final TypedIOPort output;
    private final TypedIOPort outputTotal;

    Appraisal(CompositeEntity container, String name)
                    throws NameDuplicationException, IllegalActionException {
        super(container, name);

        features = createRecordInputPort(this, FEATURES_INPUT);
        ethics = createRecordInputPort(this, ETHICS_INPUT);
        affordances = createRecordInputPort(this, AFFORDANCES_INPUT);

        output = createRecordOutputPort(this, "output");
        outputTotal = createTypedOutputPort(this, "outputTotal", FUZZY_WEIGHT);
    }

    protected final void setPortNameAppraisal(String name)
                    throws IllegalActionException, NameDuplicationException {
        output.setName(name);
    }

    protected final void setPortNameTotal(String name)
                    throws IllegalActionException, NameDuplicationException {
        outputTotal.setName(name);
    }

    protected final RecordToken readFeaturesInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) features.get(0);
    }

    protected final RecordToken readEthicsInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) ethics.get(0);
    }

    protected final RecordToken readAffordancesInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) affordances.get(0);
    }

    protected final void sendAppraisal(RecordToken outputToken) throws IllegalActionException {
        output.send(0, outputToken);
    }

    protected final void sendTotal(FuzzyWeightToken outputTotalToken) throws IllegalActionException {
        outputTotal.send(0, outputTotalToken);
    }
}
