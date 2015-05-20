package org.bitbucket.marrs.sico.actor.lib.compare;

import static java.util.stream.Collectors.summingDouble;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;

import java.util.function.ToDoubleFunction;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class SimilarityDistance extends TypedAtomicActor {

    private static final String FEATURES_IN = "Features";
    private static final String SELF_IN = "Features self";
    private static final String OUT = "Output";
    private static final String OUT_TOTAL = "Output total";

    private final TypedIOPort otherInput;
    private final TypedIOPort selfInput;
    private final TypedIOPort output;
    private final TypedIOPort outputTotal;

    public SimilarityDistance(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);

        otherInput = createRecordInputPort(this, FEATURES_IN);
        selfInput = createRecordInputPort(this, SELF_IN);

        output = createRecordOutputPort(this, OUT);
        outputTotal = createTypedOutputPort(this, OUT_TOTAL, BaseType.DOUBLE);
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        RecordToken featuresOther = (RecordToken) otherInput.get(0);
        RecordToken featuresSelf= (RecordToken) selfInput.get(0);

        if (featuresSelf.length() != featuresOther.length()) {
            output.send(0, RecordToken.NIL);
            outputTotal.send(0, DoubleToken.NIL);
            return;
        }

        RecordToken squareDifference = (RecordToken) featuresOther.subtract(featuresSelf).pow(2);

        ToDoubleFunction<String> getValue = label -> ((DoubleToken) squareDifference.get(label)).doubleValue();
        double totalSquareDifference = squareDifference.labelSet().stream()
                .collect(summingDouble(getValue));

        output.send(0, squareDifference);
        outputTotal.send(0, new DoubleToken(totalSquareDifference));
    }

    public TypedIOPort getOtherInput() {
        return otherInput;
    }

    public TypedIOPort getSelfInput() {
        return selfInput;
    }

    public TypedIOPort getOutput() {
        return output;
    }

    public TypedIOPort getOutputTotal() {
        return outputTotal;
    }
}
