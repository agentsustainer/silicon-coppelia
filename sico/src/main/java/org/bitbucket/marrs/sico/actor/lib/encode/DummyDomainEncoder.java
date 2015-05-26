package org.bitbucket.marrs.sico.actor.lib.encode;

import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calulateAverage;

import java.util.HashMap;
import java.util.Map;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.data.DoubleToken;
import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public class DummyDomainEncoder extends DomainEncoder {

    enum Domain {
        ETHICS, AFFORDANCES, AESTHETICS, EPISTEMICS;

        boolean active(String featureName) {
            try {
                return featureName.charAt(ordinal()) != '0';
            } catch (Exception e) {
                System.err.println("Activation for domain not set");
                return true;
            }
        }
    }

    public DummyDomainEncoder(CompositeEntity container, String name)
                    throws NameDuplicationException, IllegalActionException {
        super(container, name);
    }

    @Override
    public void fire() throws IllegalActionException {
        Domain domain = Domain.valueOf(getDisplayName().toUpperCase());

        RecordToken outputToken = readDomainInput(domain);
        sendOutput(outputToken);
        sendOutputTotal(calulateAverage(outputToken));
    }

    private RecordToken readDomainInput(Domain domain) throws IllegalActionException {
        RecordToken record = readInput();
        Map<String, Token> outputTokens = new HashMap<>();
        for (String label : record.labelSet()) {
            if (!domain.active(label)) {
                continue;
            }

            DoubleToken positive = DoubleToken.convert(record.get(label));
            DoubleToken negative = DoubleToken.convert(DoubleToken.ONE.subtract(positive));

            outputTokens.put(label, new FuzzyWeightToken(positive, negative));
        }

        return new RecordToken(outputTokens);
    }
}
