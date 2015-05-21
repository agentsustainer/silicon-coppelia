package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.data.StringToken;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class AffectiveDecision extends TypedAtomicActor {

    private static final String SATISFACTION_IN = "Statisfaction";
    private static final String ACTION_OUT = "Action";

    private final TypedIOPort satisfactionInput;
    private final TypedIOPort actionOutput;

    public AffectiveDecision(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        satisfactionInput = createRecordInputPort(this, SATISFACTION_IN);
        actionOutput = createTypedOutputPort(this, ACTION_OUT, BaseType.STRING);
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        RecordToken satisfactions = (RecordToken) satisfactionInput.get(0);

        String preferedAction = "";
        double currentMax = -1.0;
        for (String label : satisfactions.labelSet()) {
            double satisfaction = ((DoubleToken) satisfactions.get(label)).doubleValue();
            if (satisfaction > currentMax) {
                currentMax = satisfaction;
                preferedAction = label;
            }
        }

        actionOutput.send(0, new StringToken(preferedAction));
    }
}
