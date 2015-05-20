package org.bitbucket.marrs.sico.actor.lib.encode;

import ptolemy.actor.lib.Transformer;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

abstract class DomainEncoder extends Transformer {

    DomainEncoder(CompositeEntity container, String name)
                    throws NameDuplicationException, IllegalActionException {
        super(container, name);

        input.setTypeAtMost(BaseType.RECORD);

        output.setTypeEquals(BaseType.RECORD);
        output.setMultiport(true);
    }
}
