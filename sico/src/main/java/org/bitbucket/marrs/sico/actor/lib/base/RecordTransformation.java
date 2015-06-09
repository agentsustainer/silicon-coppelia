package org.bitbucket.marrs.sico.actor.lib.base;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.actor.TypedIOPort.RunTimeTypeCheckException;
import ptolemy.data.RecordToken;
import ptolemy.data.Token;
import ptolemy.data.type.BaseType;
import ptolemy.data.type.RecordType;
import ptolemy.data.type.Type;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

/**
This is an abstract base class for actors that transform an input stream of
records into an output stream of records. It provides an input port, an output port
and an aggregate output port. For each entry in the input record a transformation
is applied to the value of the entry. All records are processed independently.
Subclasses can specify the value transformation and the aggregate function that
is used to create the aggregate output.
*/
public class RecordTransformation<T extends Token, U extends Token> extends TypedAtomicActor {

    private static final String IN_DEFAULT = "input";
    private static final String OUT_DEFAULT = "output";
    private static final String AGGREGATE_OUT_DEFAULT = "outputAggregate";

    /**
     *  The input port.  The input must be of {@link RecordType}. The type of
     *  the values in record entries is checked at runtime.
     */
    public final TypedIOPort input;


    /**
     * The output port. The type of the output is {@link RecordType} and the
     * type of the values in record entries is specified by subclasses.
     */
    public final TypedIOPort output;

    /**
     * The aggregate output port. The type of the output is {@link RecordType}
     * and the type of the values in record entries is specified by subclasses.
     * It provides an aggregate output over all values in the output record.
     */
    public final TypedIOPort outputAggregate;

    private final Type valueType;
    private final Type outputAggregateType;

    /**
     * Default constructor. Used by the documentation system.
     *
     * @param container the container
     * @param name the name of this actor
     * @throws IllegalActionException if the actor cannot be contained
     *  by the proposed container
     * @throws NameDuplicationException if the container already has an
     *  actor with this name
     */
    public RecordTransformation(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        this(container, name, BaseType.DOUBLE, BaseType.DOUBLE);
    }

    /** Construct an actor with the given container name, port names and types.
     *
     * @param container the container
     * @param name the name of this actor
     *
     * @param aggregateOutputType the type of the aggregate output port
     * @param valueType the type of the values in the records in the input port
     *
     * @throws IllegalActionException if the actor cannot be contained
     *  by the proposed container
     * @throws NameDuplicationException if the container already has an
     *  actor with this name
     */
    public RecordTransformation(CompositeEntity container,
            String name,
            Type aggregateOutputType,
            Type valueType) throws IllegalActionException, NameDuplicationException {
        super(container, name);
        this.input = createRecordInputPort(this, IN_DEFAULT);
        this.output = createRecordOutputPort(this, OUT_DEFAULT);
        this.outputAggregate = createTypedOutputPort(this, AGGREGATE_OUT_DEFAULT, aggregateOutputType);
        this.outputAggregateType = aggregateOutputType;
        this.valueType = valueType;
    }

    @Override
    public void fire() throws IllegalActionException {
        super.fire();

        RecordToken inputRecord = (RecordToken) input.get(0);

        Map<String, U> transformedMap = applyValueTransformation(inputRecord);

        output.send(0, asRecordToken(transformedMap));
        outputAggregate.send(0, checkedAggregateOutput(transformedMap.values()));
    }

    /**
     * Defines a custom transformation for the values in the input records.
     * <p>
     * The type of the value is guaranteed to be the value type specified in
     * the constructor.
     *
     * @param input the value token of a record. The type of the value in the
     *  input token is the value type specified in the constructor
     *
     * @return a token with the transformed value
     */
    protected U transformValue(T input) throws IllegalActionException {
        // This class is not abstract in order to support the documentation system.
        throw new UnsupportedOperationException("Override with custom implementation");
    }

    /**
     * Defines a custom aggregation function over the values in the output record.
     * <p>
     * The type of the aggregate value must be the type specified in the
     * constructor. An example is the average or the sum of of all values in the
     * output record.
     *
     * @param outputs the values of the output record.
     *
     * @return a token with the aggregate value. The type of the aggregate
     *  value must be the type specified in the constructor.
     */
    protected Token aggregateOutput(Collection<U> outputs) throws IllegalActionException {
        // This class is not abstract in order to support the documentation system.
        throw new UnsupportedOperationException("Override with custom implementation");
    }

    private Token checkedAggregateOutput(Collection<U> outputs) throws IllegalActionException {
        Token aggregateOutputToken = aggregateOutput(outputs);
        if (!outputAggregateType.isCompatible(aggregateOutputToken.getType())) {
            throw new RunTimeTypeCheckException(outputAggregate, aggregateOutputToken);
        }

        return aggregateOutputToken;
    }

    private Map<String, U> applyValueTransformation(RecordToken inputRecord) throws IllegalActionException {
        Map<String, U> transformed = new HashMap<>();
        for (String label : inputRecord.labelSet()) {
            T value = getCecked(inputRecord, label);
            transformed.put(label, transformValue(value));
        }

        return transformed;
    }

    @SuppressWarnings("unchecked")
    private Token asRecordToken(Map<String, U> transformedMap) throws IllegalActionException {
        return new RecordToken((Map<String, Token>) transformedMap);
    }

    @SuppressWarnings("unchecked")
    private T getCecked(RecordToken inputRecord, String label) throws RunTimeTypeCheckException {
        Token inputValue = inputRecord.get(label);
        if (!valueType.isCompatible(inputValue.getType())) {
            throw new TypedIOPort.RunTimeTypeCheckException(input, inputValue);
        }

        return (T) inputValue;
    }

    protected final TypedIOPort getInput() {
        return input;
    }

    protected final TypedIOPort getOutput() {
        return output;
    }

    protected final TypedIOPort getOutputAggregate() {
        return outputAggregate;
    }
}

