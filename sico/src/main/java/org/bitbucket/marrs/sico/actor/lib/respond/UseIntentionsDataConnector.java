package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.respond.LinearModelEngagement.MODEL_DIM;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.lib.Const;
import ptolemy.data.DoubleMatrixToken;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

class UseIntentionsDataConnector extends TypedCompositeActor {

    /**
     * Output port for the mapping of the row indexes of the weight matrix
     * provided on the {{@link #weightMatrixInput} port to the parameter names
     * in the linear model. The port is of type {@link BaseType#Record} where
     * the keys represent the parameter names and the values are the row indices
     * in the weight matrix.
     */
    public TypedIOPort rowMappingOutput;

    /**
     * Output port for the weight matrix of the linear model. The port is of
     * type {@link BaseType#DOUBLE_MATRIX}. The parameter mapping for the row
     * indices of the matrix is provided separately on the
     * {@link #rowMappingInput} port.
     */
    public TypedIOPort weightMatrixOutput;

    public UseIntentionsDataConnector(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        rowMappingOutput = createRecordOutputPort(this, "relevanceRowMappingOutput");
        weightMatrixOutput = createTypedOutputPort(this, "relevanceWeightMatrixOutput", BaseType.DOUBLE_MATRIX);

        Const empty1 = new Const(this, "empty5");
        empty1.value.setExpression("{"
            + "\"good\" = 1,"
            + "\"bad\" = 1,"
            + "\"positive\" = 1,"
            + "\"negative\" = 1,"
            + "\"change\" = 1,"
            + "\"avoid\" = 1,"
            + "\"nil\" = 1}");
        connect(empty1.output, rowMappingOutput);

        Const empty2 = new Const(this, "empty6");
        empty2.value.setToken(new DoubleMatrixToken(new double[2 * MODEL_DIM], MODEL_DIM, 2));
        connect(empty2.output, weightMatrixOutput);
    }
}
