package org.bitbucket.marrs.sico.actor.lib.encode;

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
    public DummyDomainEncoder(CompositeEntity container, String name)
                    throws NameDuplicationException, IllegalActionException {
        super(container, name);
    }

    @Override
    public void fire() throws IllegalActionException {
        RecordToken outputToken = readInputValues();
        send(outputToken);
    }

    private RecordToken readInputValues() throws IllegalActionException {
        RecordToken record = (RecordToken) input.get(0);
        Map<String, Token> outputTokens = new HashMap<>();
        for (String label : record.labelSet()) {
            DoubleToken value = DoubleToken.convert(record.get(label));
            outputTokens.put(label, new FuzzyWeightToken(value, value));
        }
        return new RecordToken(outputTokens);
    }

    private void send(RecordToken outputToken) throws IllegalActionException {
        for (int channel = 0; channel < output.getWidth(); channel++) {
            output.send(channel, outputToken);
        }
    }
}
