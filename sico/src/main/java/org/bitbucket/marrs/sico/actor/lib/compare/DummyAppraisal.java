package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calulateAverage;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;
import org.bitbucket.marrs.sico.data.type.FuzzyWeightType;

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
    @SuppressWarnings("unused")
    public void fire() throws IllegalActionException {
        RecordToken features = readFeaturesInput();
        RecordToken ethics = readEthicsInput();
        RecordToken affordances = readAffordancesInput();

        RecordToken result = affordances;
        sendAppraisal(result);

        double positiveAverage = calulateAverage(result, FuzzyWeightType.POSITIVE);
        double negativeAverage = calulateAverage(result, FuzzyWeightType.NEGATIVE);
        sendTotal(new FuzzyWeightToken(positiveAverage, negativeAverage));
    }
}