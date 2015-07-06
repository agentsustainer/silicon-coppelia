package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.lib.Const;
import ptolemy.actor.lib.Discard;
import ptolemy.data.DoubleMatrixToken;
import ptolemy.data.RecordToken;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public class AppraisalDataConnector extends TypedCompositeActor {

    /**
     * Input for the features. The type of the port is {@link BaseType#RECORD}
     * with values of type {@link BaseType#DOUBLE}.
     */
    public TypedIOPort featureInput;

    /**
     * Output port for feature - action associations. The output is of type
     * {@link BaseType#RECORD} where the keys are feature names and the values
     * are arrays of JSON strings that describe the associations of features
     * with actions. The JSON strings contain a JSON object describing the
     * feature in the property "concept1", a JSON object describing the action
     * in the property "concept2" and the truth value of the association in the
     * property "truthValue".
     */
    public TypedIOPort featureToActionOutput;

    /**
     * Output port for data about the actions. The output is of type
     * {@link BaseType#RECORD} where the keys are action names and the values
     * are JSON strings that hold data about the actions. The JSON strings
     * contain a JSON object describing the action in the property "concept",
     * the name of the data in the property "relation" and a string
     * representation of the value of the data in the property "value".
     */
    public TypedIOPort actionOutput;

    /**
     * Output port for action - goal associations. The output is of type
     * {@link BaseType#RECORD} where the keys are action names and the values
     * are arrays of JSON string tuples that describe the associations of
     * actions with the goals.
     * <p>
     * The first entry in the tuple is a JSON object that contains a JSON
     * object describing the action in the property "concept1", a JSON object
     * describing the goal in the property "concept2" and the truth value of
     * the association in the property "truthValue".
     * <p>
     * The second entry in the tuple is a JSON object that contains a JSON
     * object describing data related to the association. It contains a JSON
     * object describing the action in the property "concept1", a JSON object
     * describing the goal in the property "concept2", the name of the data in
     * the property "relation" and a string representation of the value of the
     * data in the property "value".
     */
    public TypedIOPort actionToGoalOutput;

    /**
     * Output port for data about the goals. The output is of type
     * {@link BaseType#RECORD} where the keys are goal names and the values
     * are arrays of JSON strings that hold data about the goals. The JSON
     * strings contain a JSON object describing the goal in the property
     * "concept", the name of the data in the property "relation" and a string
     * representation of the value of the data in the property "value".
     */
    public TypedIOPort goalOutput;

    /**
     * Output port for the mapping of the row indexes of the weight matrix
     * provided on the {@link #relevanceWeightMatrixOutput} port to the parameter names
     * in the linear model. The port is of type {@link BaseType#RECORD} where
     * the keys represent the parameter names and the values are the row indices
     * in the weight matrix.
     */
    public TypedIOPort relevanceRowMappingOutput;

    /**
     * Output port for the weight matrix of the linear model. The port is of
     * type {@link BaseType#DOUBLE_MATRIX}. The parameter mapping for the row
     * indices of the matrix is provided separately on the
     * {@link #relevanceRowMappingOutput} port.
     */
    public TypedIOPort relevanceWeightMatrixOutput;

    public AppraisalDataConnector(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        featureInput = createRecordInputPort(this, "featureInput");

        featureToActionOutput = createRecordOutputPort(this, "featureToActionOutput");
        actionOutput = createRecordOutputPort(this, "actionOutput");
        actionToGoalOutput = createRecordOutputPort(this, "actionToGoalOutput");
        goalOutput = createRecordOutputPort(this, "goalOutput");

        relevanceRowMappingOutput = createRecordOutputPort(this, "relevanceRowMappingOutput");
        relevanceWeightMatrixOutput = createTypedOutputPort(this, "relevanceWeightMatrixOutput", BaseType.DOUBLE_MATRIX);

        Discard discard = new Discard(this, "disc1");
        connect(featureInput, discard.input);

        Const empty1 = new Const(this, "empty1");
        empty1.value.setToken(new RecordToken());
        connect(empty1.output, featureToActionOutput);

        Const empty2 = new Const(this, "empty2");
        empty2.value.setToken(new RecordToken());
        connect(empty2.output, actionOutput);

        Const empty3 = new Const(this, "empty3");
        empty3.value.setToken(new RecordToken());
        connect(empty3.output, actionToGoalOutput);

        Const empty4 = new Const(this, "empty4");
        empty4.value.setToken(new RecordToken());
        connect(empty4.output, goalOutput);

        Const empty5 = new Const(this, "empty5");
        empty5.value.setExpression("{\"good\" = 1, \"bad\" = 1, \"positive\" = 1, \"negative\" = 1, \"change\" = 1, \"avoid\" = 1, \"nil\" = 1}");
        connect(empty5.output, relevanceRowMappingOutput);

        Const empty6 = new Const(this, "empty6");
        empty6.value.setToken(new DoubleMatrixToken(new double[2*Relevance.MODEL_DIM], Relevance.MODEL_DIM, 2));
        connect(empty6.output, relevanceWeightMatrixOutput);
    }
}
