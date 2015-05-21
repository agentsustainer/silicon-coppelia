package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;

import java.util.HashMap;
import java.util.Map;

import org.bitbucket.marrs.sico.actor.lib.util.PortUtil;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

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

            Map<String, Token> satisfactions = new HashMap<>();
            for (String label : useIntentions.labelSet()) {
                DoubleToken satisfaction = new DoubleToken(((FuzzyWeightToken) useIntentions.get(label)).getPositiveValue());
                satisfactions.put(label, satisfaction);
            }

            satisfactionOutput.send(0, new RecordToken(satisfactions));
        }
}
