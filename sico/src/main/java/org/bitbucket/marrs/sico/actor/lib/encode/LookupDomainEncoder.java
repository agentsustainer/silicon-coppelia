package org.bitbucket.marrs.sico.actor.lib.encode;

import static com.google.common.base.Preconditions.checkArgument;
import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calculateAverage;
import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.createStringParameter;

import java.util.Collection;
import java.util.List;

import org.bitbucket.marrs.sico.actor.lib.util.JsonFileLookup;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.data.DoubleToken;
import ptolemy.data.Token;
import ptolemy.data.expr.Parameter;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class LookupDomainEncoder extends DomainEncoder {

    private static final String LOOKUP_FILE = "lookupFile";

    private JsonFileLookup<List<Double>, ?> lookup;

    public Parameter fileNameParmeter;

    public LookupDomainEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
        fileNameParmeter = createStringParameter(this, LOOKUP_FILE);
        lookup = JsonFileLookup.create(fileNameParmeter, LookupDomainEncoder::createFuzzyWeightFromValue);
    }

    private static List<Double> createFuzzyWeightFromValue(List<Double> values) {
        checkArgument(values.size() == 2, "Invalid JSON: values must be arrays of two values");

        Double positive = values.get(0);
        Double negative = values.get(1);

        checkArgument(0.0 <= positive && positive <= 1.0, "Failed parsing input file: Domain values must be between 0.0 and 1.0, was %s", positive);
        checkArgument(0.0 <= negative && negative <= 1.0, "Failed parsing input file: Domain values must be between 0.0 and 1.0, was %s", negative);

        return values;
    }

    @Override
    protected Transformation<Token, FuzzyWeightToken> getTransformation() throws IllegalActionException {
        return (label, args) -> {
            if (!lookup.containsKey(label)) {
                return FuzzyWeightToken.NIL;
            }

            List<Double> values = lookup.get(label);
            double featureWeight = DoubleToken.convert(args.get(0)).doubleValue();

            return new FuzzyWeightToken(featureWeight * values.get(0), featureWeight * values.get(1));
        };
    }

    @Override
    protected Token aggregateOutput(Collection<FuzzyWeightToken> outputs) throws IllegalActionException {
        return calculateAverage(outputs);
    }
}
