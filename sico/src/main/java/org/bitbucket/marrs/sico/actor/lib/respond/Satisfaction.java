package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calulateAverage;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.NEGATIVE;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.POSITIVE;

import java.util.HashMap;
import java.util.Map;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

@SuppressWarnings("unused")
public final class Satisfaction extends TypedAtomicActor {

    private enum Action {
        POSITIVE, AVOID;// NEGATIVE, CHANGE;
    }

    private static final String USE_INTENTIONS_IN = "Use Intentions";
    private static final String ENGAGEMENT_IN = "Engagement";

    private static final String STATISFACTION_OUT = "Statisfaction";

    private final TypedIOPort useIntentionsInput;
    private final TypedIOPort engagementInput;
    private final TypedIOPort satisfactionOutput;

    public Satisfaction(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        useIntentionsInput = createRecordInputPort(this, USE_INTENTIONS_IN);
        engagementInput = createRecordInputPort(this, ENGAGEMENT_IN);

        satisfactionOutput = createRecordOutputPort(this, STATISFACTION_OUT);
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        RecordToken useIntentions = (RecordToken) useIntentionsInput.get(0);

        double avgRelevance = calulateAverage(useIntentions, POSITIVE);
        double avgIrrelevance = calulateAverage(useIntentions, NEGATIVE);

        Map<String, Token> satisfaction = new HashMap<>();
        satisfaction.put(Action.POSITIVE.name(), new DoubleToken(avgRelevance));
        satisfaction.put(Action.AVOID.name(), new DoubleToken(avgIrrelevance));

        satisfactionOutput.send(0, new RecordToken(satisfaction));
    }
}
