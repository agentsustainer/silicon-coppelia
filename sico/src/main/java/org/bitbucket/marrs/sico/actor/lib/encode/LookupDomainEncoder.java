package org.bitbucket.marrs.sico.actor.lib.encode;

import static com.google.common.base.Preconditions.checkArgument;
import static java.util.stream.Collectors.toMap;
import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calculateAverage;
import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.createStringParameter;
import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.stringValue;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.data.DoubleToken;
import ptolemy.data.Token;
import ptolemy.data.expr.Parameter;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

import com.google.common.base.Charsets;
import com.google.common.io.Files;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

public final class LookupDomainEncoder extends DomainEncoder {

    private static final Gson GSON = new Gson();
    private static final Type STRING_MAP = new TypeToken<Map<String, Double[]>>() {/**/}.getType();

    private static final String LOOKUP_FILE = "lookupFile";

    private Map<String, Double[]> lookupMap;

    public Parameter fileNameParmeter;

    public LookupDomainEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
        fileNameParmeter = createStringParameter(this, LOOKUP_FILE);
    }

    @Override
    public void initialize() throws IllegalActionException {
        super.initialize();
        if (lookupMap != null) {
            return;
        }

        File lookupDataFile = new File(stringValue(fileNameParmeter));

        String lookupJSON;
        try {
            lookupJSON = Files.toString(lookupDataFile, Charsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalActionException(this, e, "Could not read file \"" + stringValue(fileNameParmeter) + "\". Please specify a file containing JSON lookup data.");
        }

        Map<String, Double[]> rawLookupMap = GSON.fromJson(lookupJSON, STRING_MAP);
        lookupMap = rawLookupMap.entrySet().stream()
                .collect(toMap(Entry::getKey, this::createFuzzyWeightFromValue));
    }

    private Double[] createFuzzyWeightFromValue(Map.Entry<String, Double[]> rawEntry) {
        Double[] values = rawEntry.getValue();
        checkArgument(values.length == 2, "Invalid JSON: values must be arrays of two values");

        Double positive = values[0];
        Double negative = values[1];

        checkArgument(0.0 <= positive && positive <= 1.0, "Failed parsing input file: Domain values must be between 0.0 and 1.0, was %s", positive);
        checkArgument(0.0 <= negative && negative <= 1.0, "Failed parsing input file: Domain values must be between 0.0 and 1.0, was %s", negative);

        return values;
    }

    @Override
    protected Transformation<Token, FuzzyWeightToken> getTransformation() throws IllegalActionException {
        return (label, args) -> {
            if (!lookupMap.containsKey(label)) {
                return FuzzyWeightToken.NIL;
            }

            Double[] values = lookupMap.get(label);
            double featureWeight = DoubleToken.convert(args.get(0)).doubleValue();

            return new FuzzyWeightToken(featureWeight * values[0], featureWeight * values[1]);
        };
    }

    @Override
    protected Token aggregateOutput(Collection<FuzzyWeightToken> outputs) throws IllegalActionException {
        return calculateAverage(outputs);
    }
}
