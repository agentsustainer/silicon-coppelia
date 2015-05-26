package org.bitbucket.marrs.sico.data.type;

import ptolemy.data.type.BaseType;
import ptolemy.data.type.RecordType;
import ptolemy.data.type.Type;

public class FuzzyWeightType extends RecordType {

    public static final String POSITIVE = "indicative";
    public static final String NEGATIVE = "counter-indicative";

    public static final String[] LABELS = new String[] { POSITIVE, NEGATIVE };
    public static final Type[] TYPES = { BaseType.DOUBLE, BaseType.DOUBLE };

    public static final FuzzyWeightType FUZZY_WEIGHT = new FuzzyWeightType();

    private FuzzyWeightType() {
        super(LABELS, TYPES);
    }
}
