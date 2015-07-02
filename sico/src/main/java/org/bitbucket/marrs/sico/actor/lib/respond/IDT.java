package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.DoubleWeightCalculator.calulateAverage;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedInputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import java.util.Collection;

import org.bitbucket.marrs.sico.actor.lib.base.MultiRecordTransformation;
import org.bitbucket.marrs.sico.algo.respond.IDTFunction;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;
import org.bitbucket.marrs.sico.data.type.FuzzyWeightType;

import ptolemy.actor.NoTokenException;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.Token;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

import com.google.common.collect.ImmutableList;

/**
 * Calculates the Involvement-Distance Tradeoff from engagement.
 * <p>
 * Involvement-Distance Tradeoff describes the tradeoff between the indicative
 * (involvement) and counter-indicative (distance) components of engagement.
 * <p>
 * The output value is a double value between 0 and 1.
 */
public final class IDT extends MultiRecordTransformation<DoubleToken> {

    private static final String ENGAGEMENT_IN = "engagement";
    private static final String ENGAGEMENT_IN_DISP = "Engagement";
    private static final String WEIGHT_IN = "weight";

    private static final String IDT_OUT = "Tradeoff";
    private static final String IDT_OUT_TOTAL = "Tradeoff total";

    /**
     * Input port for the engagement values of features. The port is of type
     * {@link BaseType#RECORD}. The values are of type {@link FuzzyWeightType}.
     */
    public final TypedIOPort engagement;

    /**
     * Input port for tradeoff weight. The port is of type
     * {@link BaseType.DoubleType}.
     */
    public final TypedIOPort weight;

    public IDT(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name, ImmutableList.of(ENGAGEMENT_IN), BaseType.DOUBLE, FUZZY_WEIGHT);

        this.weight = createTypedInputPort(this, WEIGHT_IN, BaseType.DOUBLE);

        engagement = getInput(0);
        engagement.setDisplayName(ENGAGEMENT_IN_DISP);

        getOutput().setDisplayName(IDT_OUT);
        getOutputAggregate().setDisplayName(IDT_OUT_TOTAL);
    }

    @Override
    protected Transformation<Token, DoubleToken> getTransformation() throws NoTokenException, IllegalActionException {
        DoubleToken weightToken = DoubleToken.convert(weight.get(0));
        IDTFunction idt = new IDTFunction(weightToken.doubleValue());

        return (label, args) -> {
            FuzzyWeightToken inputToken = FUZZY_WEIGHT.convert(args.get(0));
            double involvement = inputToken.getPositiveWeight();
            double distance = inputToken.getNegativeWeight();

            return new DoubleToken(idt.apply(involvement, distance));
        };
    }

    @Override
    protected Token aggregateOutput(Collection<DoubleToken> outputs) {
        return calulateAverage(outputs);
    }

    public TypedIOPort getEngagementInput() {
        return engagement;
    }

    public TypedIOPort getTradeoffOutput() {
        return getOutput();
    }

    public TypedIOPort getTradeoffOutputTotal() {
        return getOutputAggregate();
    }
}
