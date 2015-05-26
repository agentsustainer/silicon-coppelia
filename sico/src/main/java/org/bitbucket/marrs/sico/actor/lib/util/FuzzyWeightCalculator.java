package org.bitbucket.marrs.sico.actor.lib.util;

import static java.util.stream.Collectors.averagingDouble;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.NEGATIVE;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.POSITIVE;

import java.util.function.Function;
import java.util.function.ToDoubleFunction;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.kernel.util.IllegalActionException;

public final class FuzzyWeightCalculator {

    public static FuzzyWeightToken calulateAverage(RecordToken fuzzyWeightsRecord) throws IllegalActionException {
        double positiveAvg = calulateAverage(fuzzyWeightsRecord, POSITIVE);
        double negativeAvg = calulateAverage(fuzzyWeightsRecord, NEGATIVE);

        return new FuzzyWeightToken(positiveAvg, negativeAvg);
    }

    public static double calulateAverage(RecordToken fuzzyWeightsRecord, String field) {
        Function<String, RecordToken> getValue =
                label -> (RecordToken) fuzzyWeightsRecord.get(label);

        ToDoubleFunction<RecordToken> getFuzzyWeight =
                weights -> ((DoubleToken) weights.get(field)).doubleValue();

        return fuzzyWeightsRecord.labelSet().stream()
                .map(getValue)
                .collect(averagingDouble(getFuzzyWeight));
    }
}
