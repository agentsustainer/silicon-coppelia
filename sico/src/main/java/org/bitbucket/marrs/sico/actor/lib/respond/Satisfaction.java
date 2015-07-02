package org.bitbucket.marrs.sico.actor.lib.respond;

import static java.util.Arrays.asList;
import static java.util.stream.Collectors.toList;
import static org.bitbucket.marrs.sico.actor.lib.util.DoubleWeightCalculator.calulateAverage;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedInputPort;

import java.util.Collection;
import java.util.List;

import org.bitbucket.marrs.sico.actor.lib.base.MultiRecordTransformation;
import org.bitbucket.marrs.sico.algo.respond.SatisfactionFunction;

import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.Token;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

/**
 * Calculates the satisfaction value for features.
 * <p>
 * Satisfaction is calculated as a weighted average of involvement-distance
 * tradeoff an use intentions for the feature. The weight is retrieved from an
 * external source.
 * <p>
 * The result is a double value between 0 and 1 for each feature from the input
 * record.
 */
public final class Satisfaction extends MultiRecordTransformation<DoubleToken> {

    private static final String USE_INTENTIONS_IN = "useIntentions";
    private static final String USE_INTENTIONS_IN_DISP = "Use intentions";
    private static final String TRADEOFF_IN = "tradeoff";
    private static final String TRADEOFF_IN_DISP = "Tradeoff";
    private static final String WEIGHT_IN = "weight";

    private static final String STATISFACTION_OUT_DISP = "Satisfaction";
    private static final String STATISFACTION_OUT_TOTAL_DISP = "Satisfaction total";

    /**
     * Input port for the use intentions. The input is a record with fuzzy
     * double weights, where the indicative value represents intention to use,
     * counter-indicative represents intention to not use a feature.
     */
    public final TypedIOPort useIntentions;

    /**
     * Input port for the involvement-distance values. The input is a record
     * with double values.
     */
    public final TypedIOPort tradeoff;

    /**
     * Input port for the weight used in the satisfaction calculation. The input
     * is of type double.
     */
    public final TypedIOPort weight;

    public Satisfaction(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name, asList(USE_INTENTIONS_IN, TRADEOFF_IN), BaseType.DOUBLE, BaseType.DOUBLE);

        this.useIntentions = getInput(0);
        this.useIntentions.setDisplayName(USE_INTENTIONS_IN_DISP);
        this.tradeoff = getInput(1);
        this.tradeoff.setDisplayName(TRADEOFF_IN_DISP);

        this.weight = createTypedInputPort(this, WEIGHT_IN, BaseType.DOUBLE);

        getOutput().setDisplayName(STATISFACTION_OUT_DISP);
        getOutputAggregate().setDisplayName(STATISFACTION_OUT_TOTAL_DISP);
    }

    @Override
    protected Transformation<Token, DoubleToken> getTransformation() throws IllegalActionException {
        DoubleToken weightToken = DoubleToken.convert(weight.get(0));
        SatisfactionFunction satisfaction = new SatisfactionFunction(weightToken.doubleValue());

        return (label, values) -> {
            List<Double> args = values.stream()
                    .map(t -> t.isNil() ? 0.0 : ((DoubleToken) t).doubleValue())
                    .collect(toList());

            return new DoubleToken(satisfaction.apply(args.get(0), args.get(1)));
        };
    }

    @Override
    protected Token aggregateOutput(Collection<DoubleToken> outputs) {
        return calulateAverage(outputs);
    }
}
