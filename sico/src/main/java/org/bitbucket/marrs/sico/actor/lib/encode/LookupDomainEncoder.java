package org.bitbucket.marrs.sico.actor.lib.encode;

import static com.google.common.base.Preconditions.checkArgument;
import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calculateAverage;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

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

    private Map<String, FuzzyWeightToken> lookupMap;

    public Parameter parameter;

    public LookupDomainEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
        parameter = new Parameter(this, LOOKUP_FILE);
        parameter.setStringMode(true);
    }

    @Override
    public void initialize() throws IllegalActionException {
        super.initialize();
        if (lookupMap != null) {
            return;
        }

        String fileParameter = parameter.getValueAsString();
        if (fileParameter == null || fileParameter.isEmpty()) {
            throw new IllegalActionException(this, "Parameter " + LOOKUP_FILE + " for the lookup file name is not set.");
        }

        File fileLocation = new File(fileParameter);

        String lookupJSON;
        try {
            lookupJSON = Files.toString(fileLocation, Charsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalActionException(this, e, "Could not read file \"" + fileParameter + "\". Please specify a file containing JSON lookup data.");
        }

        Map<String, Double[]> rawLookupMap = GSON.fromJson(lookupJSON, STRING_MAP);
        lookupMap = rawLookupMap.entrySet().stream()
                .collect(Collectors.toMap(Entry::getKey, this::createFuzzyWeightFromValue));
    }

    private FuzzyWeightToken createFuzzyWeightFromValue(Map.Entry<String, Double[]> rawEntry) {
        Double[] values = rawEntry.getValue();
        checkArgument(values.length == 2, "Invalid JSON: values must be arrays of two values");

        try {
            return new FuzzyWeightToken(values[0], values[1]);
        } catch (IllegalActionException e) {
            throw new RuntimeException("Failed parsing input file", e);
        }
    }

    @Override
    protected Transformation<Token, FuzzyWeightToken> getTransformation() throws IllegalActionException {
        return (label, args) -> {
            return lookupMap.keySet().contains(label) ?
                    FUZZY_WEIGHT.convert(lookupMap.get(label)) : FuzzyWeightToken.NIL;
        };
    }

    @Override
    protected Token aggregateOutput(Collection<FuzzyWeightToken> outputs) throws IllegalActionException {
        return calculateAverage(outputs);
    }
}
