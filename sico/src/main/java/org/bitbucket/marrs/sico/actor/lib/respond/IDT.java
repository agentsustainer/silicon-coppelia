package org.bitbucket.marrs.sico.actor.lib.respond;

import static java.util.stream.Collectors.averagingDouble;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;

import java.util.HashMap;
import java.util.Map;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class IDT extends TypedAtomicActor {

    private static final String ENGAGEMENT_IN = "Engagement";

    private static final String IDT_OUT = "Tradeoff";
    private static final String IDT_OUT_TOTAL = "Tradeoff total";

    private final TypedIOPort engagementInput;
    private final TypedIOPort tradeoffOutput;
    private final TypedIOPort tradeoffOutputTotal;

    public IDT(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        engagementInput = createRecordInputPort(this, ENGAGEMENT_IN);

        tradeoffOutput = createRecordOutputPort(this, IDT_OUT);
        tradeoffOutputTotal = createTypedOutputPort(this, IDT_OUT_TOTAL, BaseType.DOUBLE);
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        RecordToken engagement = (RecordToken) engagementInput.get(0);

        Map<String, Token> tradeoffMap = new HashMap<>();
        for (String label : engagement.labelSet()) {
            tradeoffMap.put(label, ((FuzzyWeightToken) engagement.get(label)).getPositiveWeightToken());
        }

        RecordToken tradeoff = new RecordToken(tradeoffMap);
        tradeoffOutput.send(0, tradeoff);

        double averageTradoff = tradeoffMap.values().stream()
                .collect(averagingDouble(t -> ((DoubleToken) t).doubleValue()))
                .doubleValue();
        tradeoffOutputTotal.send(0, new DoubleToken(averageTradoff));
    }

    public TypedIOPort getEngagementInput() {
        return engagementInput;
    }

    public TypedIOPort getTradeoffOutput() {
        return tradeoffOutput;
    }

    public TypedIOPort getTradeoffOutputTotal() {
        return tradeoffOutputTotal;
    }
}
