package org.bitbucket.marrs.sico.actor.lib.encode;

import static org.bitbucket.marrs.sico.actor.lib.util.FuzzyWeightCalculator.calculateAverage;

import java.util.Collection;

import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.data.DoubleToken;
import ptolemy.data.Token;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public class DummyDomainEncoder extends DomainEncoder {

    enum Domain {
        ETHICS, AFFORDANCES, AESTHETICS, EPISTEMICS;

        boolean active(String featureName) {
            try {
                char activationCode = featureName.charAt(ordinal());
                if (activationCode == '0') {
                    return false;
                } else if (activationCode == '1') {
                    return true;
                } else {
                    throw new Exception();
                }
            } catch (Exception e) {
                System.err.println("Activation for domain not set, name should start with domain activation code!");
                return false;
            }
        }
    }

    public DummyDomainEncoder(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);
    }

    @Override
    protected Transformation<Token, FuzzyWeightToken> getTransformation() throws IllegalActionException {
        return (label, args) -> {
            Domain domain = Domain.valueOf(getDisplayName().toUpperCase());
            if (!domain.active(label)) {
                return FuzzyWeightToken.NIL;
            }

            DoubleToken positive = DoubleToken.convert(args.get(0));
            DoubleToken negative = DoubleToken.convert(DoubleToken.ONE.subtract(positive));

            return new FuzzyWeightToken(positive, negative);
        };
    }

    @Override
    protected Token aggregateOutput(Collection<FuzzyWeightToken> outputs) throws IllegalActionException {
        return calculateAverage(outputs);
    }
}
