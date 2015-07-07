package org.bitbucket.marrs.sico.actor.lib.util;

import static com.google.common.base.Preconditions.checkNotNull;
import static java.util.stream.Collectors.toMap;
import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.stringValue;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Function;

import ptolemy.data.expr.Parameter;

import com.google.common.base.Charsets;
import com.google.common.io.Files;
import com.google.gson.Gson;

public final class JsonFileLookup<T, A> {

    private static final Gson GSON = new Gson();

    private final Parameter fileNameParameter;
    private final Type valueType;
    private final Function<A, T> valueTransformation;

    private Map<String, T> lookupMap;

    private JsonFileLookup(Parameter fileNameParameter, Function<A, T> valueTransformation, Type valueType) {
        this.fileNameParameter = fileNameParameter;
        this.valueType = valueType;
        this.valueTransformation = valueTransformation;
    }

    public static <T, A> JsonFileLookup<T, A> create(Parameter fileNameParameter,
            Function<A, T> valueTransformation,
            Type conversionType) {
        Function<A, T> transformation = checkNotNull(valueTransformation, "valueTransformation must not be null");

        return new JsonFileLookup<>(fileNameParameter, transformation, conversionType);
    }

    public static <T> JsonFileLookup<T, T> create(Parameter fileNameParameter, Type type) {
        return new JsonFileLookup<>(fileNameParameter, null, type);
    }

    public Optional<T> get(String key) {
        return Optional.ofNullable(getLookupMap().get(key));
    }

    private Map<String, T> getLookupMap() {
        if (lookupMap == null) {
            cacheFromFile();
        }

        return lookupMap;
    }

    @SuppressWarnings("unchecked")
    private void cacheFromFile() {
        File lookupDataFile = new File(stringValue(fileNameParameter));

        String lookupJSON;
        try {
            lookupJSON = Files.toString(lookupDataFile, Charsets.UTF_8);
        } catch (IOException e) {
            throw new JsonFileException("Could not read file \"" + fileNameParameter + "\". Please specify a file containing JSON lookup data.", e);
        }

        Map<String, A> rawLookupMap = GSON.fromJson(lookupJSON, valueType);
        if (valueTransformation != null) {
            lookupMap = rawLookupMap.entrySet().stream()
                    .collect(toMap(Entry::getKey, this::transformValue));
        } else {
            // No value transformation implies A = T
            lookupMap = (Map<String, T>) rawLookupMap;
        }
    }

    private T transformValue(Entry<String, A> entry) {
        return valueTransformation.apply(entry.getValue());
    }

    public static class JsonFileException extends RuntimeException {

        public JsonFileException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}