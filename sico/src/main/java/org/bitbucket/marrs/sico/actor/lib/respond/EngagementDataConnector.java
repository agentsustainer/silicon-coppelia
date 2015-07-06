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

public class EngagementDataConnector extends TypedCompositeActor {

    /**
     * Output port for the mapping of the row indexes of the weight matrix
     * provided on the {@link #weightMatrixOutput} port to the parameter names
     * in the linear model. The port is of type {@link BaseType#RECORD} where
     * the keys represent the parameter names and the values are the row indices
     * in the weight matrix.
     */
    public TypedIOPort rowMappingOutput;

    /**
     * Output port for the weight matrix of the linear model. The port is of
     * type {@link BaseType#DOUBLE_MATRIX}. The parameter mapping for the row
     * indices of the matrix is provided separately on the
     * {@link #rowMappingOutput} port.
     */
    public TypedIOPort weightMatrixOutput;

    public EngagementDataConnector(CompositeEntity container) throws IllegalActionException, NameDuplicationException {
        this(container, "EngagementDataConnector");
    }

    public EngagementDataConnector(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        weightMatrixOutput = createTypedOutputPort(this, "relevanceWeightMatrixOutput", BaseType.DOUBLE_MATRIX);
        rowMappingOutput = createRecordOutputPort(this, "relevanceRowMappingOutput");

        Const empty1 = new Const(this, "empty5");
        empty1.value.setExpression("{"
            + "\"aid\" = 1,"
            + "\"obstacle\" = 1,"
            + "\"beautiful\" = 1,"
            + "\"ugly\" = 1,"
            + "\"realistic\" = 1,"
            + "\"unrealistic\" = 1,"
            + "\"relevant\" = 1,"
            + "\"irrelevant\" = 1,"
            + "\"valence_pos\" = 1,"
            + "\"valence_neg\" = 1,"
            + "\"sim_val_pos\" = 1,"
            + "\"sim_val_neg\" = 1,"
            + "\"dis_val_pos\" = 1,"
            + "\"dis_val_neg\" = 1,"
            + "\"sim_rel\" = 1,"
            + "\"sim_irr\" = 1,"
            + "\"dis_rel\" = 1,"
            + "\"dis_irr\" = 1,"
            + "\"bea_val_pos\" = 1,"
            + "\"bea_val_neg\" = 1,"
            + "\"ugl_val_pos\" = 1,"
            + "\"ugl_val_neg\" = 1,"
            + "\"bea_rel\" = 1,"
            + "\"bea_irr\" = 1,"
            + "\"ugl_rel\" = 1,"
            + "\"ugl_irr\" = 1 }");
        connect(empty1.output, rowMappingOutput);

        Const empty2 = new Const(this, "empty6");
        empty2.value.setToken(new DoubleMatrixToken(new double[2 * MODEL_DIM], MODEL_DIM, 2));
        connect(empty2.output, weightMatrixOutput);
    }
}
