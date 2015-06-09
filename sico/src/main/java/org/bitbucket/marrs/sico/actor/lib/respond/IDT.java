package org.bitbucket.marrs.sico.actor.lib.respond;

import static java.util.stream.Collectors.averagingDouble;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedInputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import java.util.Collection;

import org.bitbucket.marrs.sico.actor.lib.base.RecordTransformation;
import org.bitbucket.marrs.sico.algo.respond.InvolvementDistanceTradeoff;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.NoTokenException;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.Token;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

/**
 * Calculates the Involvement-Distance Tradeoff from engagement.
 * <p>
 * Involvement-Distance Tradeoff describes the tradeoff between involvement and
 * distance, the indicative and counter-indicative components of engagement.
 */
public final class IDT extends RecordTransformation<FuzzyWeightToken, DoubleToken> {

    private static final String ENGAGEMENT_IN = "Engagement";
    private static final String IDT_OUT = "Tradeoff";
    private static final String IDT_OUT_TOTAL = "Tradeoff total";
    private static final String WEIGHT_IN = "weight";

    /**
     * Input port for tradeoff weight. The port is of type
     * {@link BaseType.DoubleType}.
     */
    public final TypedIOPort weight;

    public IDT(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name, BaseType.DOUBLE, FUZZY_WEIGHT);
        this.weight = createTypedInputPort(this, WEIGHT_IN, BaseType.DOUBLE);

        getInput().setDisplayName(ENGAGEMENT_IN);
        getOutput().setDisplayName(IDT_OUT);
        getOutputAggregate().setDisplayName(IDT_OUT_TOTAL);
    }

    @Override
    protected DoubleToken transformValue(FuzzyWeightToken input) throws NoTokenException, IllegalActionException {
        double involvement = input.getPositiveWeight();
        double distance = input.getNegativeWeight();
        double weightValue = ((DoubleToken) weight.get(0)).doubleValue();

        return new DoubleToken(new InvolvementDistanceTradeoff(weightValue).apply(involvement, distance));
    }

    @Override
    protected Token aggregateOutput(Collection<DoubleToken> outputs) {
        double average = outputs.parallelStream()
                .collect(averagingDouble(t -> ((DoubleToken) t).doubleValue()))
                .doubleValue();

        return new DoubleToken(average);
    }

    public TypedIOPort getEngagementInput() {
        return getInput();
    }

    public TypedIOPort getTradeoffOutput() {
        return getOutput();
    }

    public TypedIOPort getTradeoffOutputTotal() {
        return getOutputAggregate();
    }
}
