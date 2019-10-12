package org.bitbucket.marrs.sico.actor.lib.util;

import static java.util.Arrays.stream;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;

import org.bitbucket.marrs.sico.data.entity.Edge;

import java.util.Set;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;

import ptolemy.data.ArrayToken;
import ptolemy.data.DoubleToken;
import ptolemy.data.IntToken;
import ptolemy.data.RecordToken;
import ptolemy.data.StringToken;
import ptolemy.data.Token;
import ptolemy.kernel.util.IllegalActionException;

public abstract class RecordTokenConverter<T> {
    private static final Gson GSON = new Gson();

    private RecordTokenConverter() {
        //prevent further subtyping
    }

    public static RecordTokenConverter<String> STRING_MAP_CONVERTER =
        new RecordTokenConverter<String>() {
            @Override
            protected String convertToken(Token token) throws IllegalActionException {
                return StringToken.convert(token).stringValue();
            }

            @Override
            protected Token convertValue(String value) {
                return new StringToken(value);
            }
        };

    public static RecordTokenConverter<Integer> INT_MAP_CONVERTER =
            new RecordTokenConverter<Integer>() {
        @Override
        protected Integer convertToken(Token token) throws IllegalActionException {
            return IntToken.convert(token).intValue();
        }

        @Override
        protected Token convertValue(Integer value) {
            return new IntToken(value);
        }
    };

    public static RecordTokenConverter<Double> DOUBLE_MAP_CONVERTER =
        new RecordTokenConverter<Double>() {
            @Override
            protected Double convertToken(Token token) throws IllegalActionException {
                return DoubleToken.convert(token).doubleValue();
            }

            @Override
            protected Token convertValue(Double value) {
                return new DoubleToken(value);
            }
        };

    public Map<String, T> convert(Token record) throws IllegalActionException {
        try {
            return convert((RecordToken) record);
        } catch (Exception e) {
            throw new IllegalActionException("Cannot cast token to RecordToken: " + record.getType());
        }
    }

    public Map<String, T> convert(RecordToken record) throws IllegalActionException {
        Set<String> labelSet = record.labelSet();
        Builder<String, T> builder = ImmutableMap.builder();
        for (String label : labelSet) {
            builder.put(label, convertToken(record.get(label)));
        }

        return builder.build();
    }

    public RecordToken convert(Map<String, T> map) throws IllegalActionException {
        Map<String, Token> recordMap = map.entrySet().stream()
                .collect(toMap(Entry::getKey, e -> convertValue(e.getValue())));

        return new RecordToken(recordMap);
    }

    protected abstract T convertToken(Token token) throws IllegalActionException;

    protected abstract Token convertValue(T value);

    public static Map<String, Collection<Edge>> convertEdgeList(ArrayToken edges) throws IllegalActionException {
        return stream(edges.arrayValue())
                .map(RecordTokenConverter::convertToString)
                .map(json -> GSON.fromJson(json, Edge.class))
                .collect(groupingBy(Edge::getSource))
                .entrySet().stream()
                .collect(toMap(Entry::getKey, Entry::getValue));
    }

    private static String convertToString(Token token) {
        try {
            return StringToken.convert(token).stringValue();
        } catch (IllegalActionException e) {
            throw new RuntimeException("Could not convert token", e);
        }
    }
}
