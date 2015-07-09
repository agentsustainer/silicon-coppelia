package org.bitbucket.marrs.sico.actor.lib.connect;

import static com.google.common.base.Preconditions.checkState;
import static org.bitbucket.marrs.sico.actor.lib.util.ConceptMetaUtil.find;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;

import java.util.List;

import org.bitbucket.marrs.sico.selemca.entity.ConceptMeta;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.DoubleToken;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

import com.google.gson.Gson;

public abstract class WeightDataConnector extends TypedAtomicActor {

    private static final Gson GSON = new Gson();

    /**
     * Output port for the weight. The port is of type {@link BaseType#DOUBLE}.
     */
    public TypedIOPort weightOutput;

    private String weightRelation;

    public WeightDataConnector(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        weightOutput = createTypedOutputPort(this, "weightMatrixOutput", BaseType.DOUBLE);
    }

    @Override
    public void fire() throws IllegalActionException {
        checkState(weightRelation != null, "Weight relationmust be set");

        super.fire();

        List<ConceptMeta> selfMeta = querySelf();

        ConceptMeta weightMeta = find(weightRelation, selfMeta);
        Double weightValue = GSON.fromJson(weightMeta.getValue(), Double.class);

        weightOutput.send(0, new DoubleToken(weightValue));
    }

    protected abstract List<ConceptMeta> querySelf() throws IllegalActionException;

    public void setWeightRelation(String weightRelation) {
        this.weightRelation = weightRelation;
    }
}
