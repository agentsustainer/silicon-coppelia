package org.bitbucket.marrs.sico.actor.lib.encode;

import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.actor.lib.base.MultiRecordTransformation;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.NoRoomException;
import ptolemy.actor.NoTokenException;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.RecordToken;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

import com.google.common.collect.ImmutableList;

public abstract class DomainEncoder extends MultiRecordTransformation<FuzzyWeightToken> {

    private static final String FEATURES_IN = "Features";

    public TypedIOPort featureInput;

    DomainEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name, ImmutableList.of(FEATURES_IN), FUZZY_WEIGHT, BaseType.DOUBLE);

        featureInput = getInput(0);
        featureInput.setTypeAtMost(BaseType.RECORD);
    }

    protected RecordToken readInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) featureInput.get(0);
    }

    protected void sendOutput(RecordToken token) throws NoRoomException, IllegalActionException {
        output.send(0, token);
    }

    public TypedIOPort getFeatureInput() {
        return featureInput;
    }
}
