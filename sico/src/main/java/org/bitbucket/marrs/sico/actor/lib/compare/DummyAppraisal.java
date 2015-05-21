package org.bitbucket.marrs.sico.actor.lib.compare;

import static java.util.stream.Collectors.averagingDouble;

import java.util.function.Function;
import java.util.function.ToDoubleFunction;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;
import org.bitbucket.marrs.sico.data.type.FuzzyWeightType;

import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class DummyAppraisal extends Appraisal {

    private static final String OUT = "Dummy";
    private static final String OUT_TOTAL = "Dummy total";

    public DummyAppraisal(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
        setPortNameAppraisal(OUT);
        setPortNameTotal(OUT_TOTAL);
    }

    @Override
    public void fire() throws IllegalActionException {
        @SuppressWarnings("unused")
        RecordToken features = readFeaturesInput();
        RecordToken ethics = readEthicsInput();
        RecordToken affordances = readAffordancesInput();

        RecordToken result = (RecordToken) ethics.multiply(affordances);
        sendAppraisal(result);

        double positiveAverage = calulateAverage(result, FuzzyWeightType.POSITIVE);
        double negativeAverage = calulateAverage(result, FuzzyWeightType.NEGATIVE);
        sendTotal(new FuzzyWeightToken(positiveAverage, negativeAverage));
    }

    private double calulateAverage(RecordToken fuzzyWeightsRecord, String field) {
        Function<String, RecordToken> getValue =
                label -> (RecordToken) fuzzyWeightsRecord.get(label);

        ToDoubleFunction<RecordToken> getFuzzyWeight =
                weights -> ((DoubleToken) weights.get(field)).doubleValue();

        return fuzzyWeightsRecord.labelSet().stream()
                .map(getValue)
                .collect(averagingDouble(getFuzzyWeight));
    }
}