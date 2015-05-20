package org.bitbucket.marrs.sico.actor.lib.compare;

import static java.util.stream.Collectors.averagingDouble;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;
import org.bitbucket.marrs.sico.data.type.FuzzyWeightType;

import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public class DummyAppraisal extends Appraisal {
    public DummyAppraisal(CompositeEntity container, String name)
                    throws NameDuplicationException, IllegalActionException {
        super(container, name);
        setPortNameAppraisal("Dummy");
        setPortNameTotal("Dummy total");
    }

    @Override
    public void fire() throws IllegalActionException {
        @SuppressWarnings("unused")
        RecordToken features = readFeaturesInput();
        RecordToken ethics = readEthicsInput();
        RecordToken affordances = readAffordancesInput();

        RecordToken result = (RecordToken) ethics.multiply(affordances);

        sendAppraisal(result);

        double positiveAverage = result.labelSet().stream()
                .map(label -> (RecordToken) result.get(label))
                .collect(averagingDouble(x -> ((DoubleToken) x.get(FuzzyWeightType.POSITIVE)).doubleValue()));

        double negativeAverage = result.labelSet().stream()
                .map(label -> (RecordToken) result.get(label))
                .collect(averagingDouble(x -> ((DoubleToken) x.get(FuzzyWeightType.NEGATIVE)).doubleValue()));

        sendTotal(new FuzzyWeightToken(positiveAverage, negativeAverage));
    }
}