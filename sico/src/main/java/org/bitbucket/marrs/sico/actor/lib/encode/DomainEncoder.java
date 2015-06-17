package org.bitbucket.marrs.sico.actor.lib.encode;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.NoRoomException;
import ptolemy.actor.NoTokenException;
import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.RecordToken;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public abstract class DomainEncoder extends TypedAtomicActor {

    private static final String FEATURES_IN = "Features";
    private static final String OUT = "Output";
    private static final String OUT_TOTAL = "Output total";

    public TypedIOPort featureInput;
    public TypedIOPort output;
    public TypedIOPort outputTotal;

    DomainEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);

        featureInput = createRecordInputPort(this, FEATURES_IN);
        featureInput.setTypeAtMost(BaseType.RECORD);

        output = createRecordOutputPort(this, OUT);
        output.setTypeEquals(BaseType.RECORD);
        outputTotal = createRecordOutputPort(this, OUT_TOTAL);
        outputTotal.setTypeEquals(FUZZY_WEIGHT);
    }

    protected RecordToken readInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) featureInput.get(0);
    }

    protected void sendOutput(RecordToken token) throws NoRoomException, IllegalActionException {
        output.send(0, token);
    }

    protected void sendOutputTotal(FuzzyWeightToken token) throws NoRoomException, IllegalActionException {
        outputTotal.send(0, token);
    }

    public TypedIOPort getFeatureInput() {
        return featureInput;
    }

    public TypedIOPort getOutput() {
        return output;
    }

    public TypedIOPort getOutputTotal() {
        return outputTotal;
    }
}
