package org.bitbucket.marrs.sico.actor.lib.connect;

import static org.bitbucket.marrs.sico.actor.lib.respond.LinearModelEngagement.MODEL_DIM;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;

import java.util.Arrays;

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

        weightMatrixOutput = createTypedOutputPort(this, "weightMatrixOutput", BaseType.DOUBLE_MATRIX);
        rowMappingOutput = createRecordOutputPort(this, "rowMappingOutput");

        Const empty1 = new Const(this, "empty5");
        empty1.value.setExpression("{"
            + "\"aid\" = 1,"
            + "\"obstacle\" = 2,"
            + "\"beautiful\" = 3,"
            + "\"ugly\" = 4,"
            + "\"realistic\" = 5,"
            + "\"unrealistic\" = 6,"
            + "\"relevant\" = 7,"
            + "\"irrelevant\" = 8,"
            + "\"valence_pos\" = 9,"
            + "\"valence_neg\" = 10,"
            + "\"sim_val_pos\" = 11,"
            + "\"sim_val_neg\" = 12,"
            + "\"dis_val_pos\" = 13,"
            + "\"dis_val_neg\" = 14,"
            + "\"sim_rel\" = 15,"
            + "\"sim_irr\" = 16,"
            + "\"dis_rel\" = 17,"
            + "\"dis_irr\" = 18,"
            + "\"bea_val_pos\" = 19,"
            + "\"bea_val_neg\" = 20,"
            + "\"ugl_val_pos\" = 21,"
            + "\"ugl_val_neg\" = 22,"
            + "\"bea_rel\" = 23,"
            + "\"bea_irr\" = 24,"
            + "\"ugl_rel\" = 25,"
            + "\"ugl_irr\" = 0 }");
        connect(empty1.output, rowMappingOutput);

        Const empty2 = new Const(this, "empty6");
        double[] matrixValues = new double[2 * MODEL_DIM];
        Arrays.fill(matrixValues, 1.0 / MODEL_DIM);
        empty2.value.setToken(new DoubleMatrixToken(matrixValues, MODEL_DIM, 2));
        connect(empty2.output, weightMatrixOutput);
    }
}
