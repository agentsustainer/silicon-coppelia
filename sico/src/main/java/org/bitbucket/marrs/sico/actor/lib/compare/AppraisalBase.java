package org.bitbucket.marrs.sico.actor.lib.compare;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordOutputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import org.bitbucket.marrs.sico.actor.lib.base.DomainPort;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;

import ptolemy.actor.NoTokenException;
import ptolemy.actor.TypedAtomicActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.RecordToken;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

abstract class AppraisalBase extends TypedAtomicActor {

    private static final String FEATURES_INPUT = "featuresInput";
    private static final String FEATURES_INPUT_DISP = "Features";

    private static final String OUT_TOTAL = "Output total";
    private static final String OUT = "Output";

    public TypedIOPort featuresInput;
    public TypedIOPort ethicsInput;
    public TypedIOPort affordancesInput;

    public TypedIOPort output;
    public TypedIOPort outputTotal;

    AppraisalBase(CompositeEntity container, String name) throws NameDuplicationException, IllegalActionException {
        super(container, name);

        this.featuresInput = createRecordInputPort(this, FEATURES_INPUT);
        this.featuresInput.setDisplayName(FEATURES_INPUT_DISP);
        this.ethicsInput = createRecordInputPort(this, DomainPort.ETHICS.inputName);
        this.ethicsInput.setDisplayName(DomainPort.ETHICS.inputDisplayName);
        this.affordancesInput = createRecordInputPort(this, DomainPort.AFFORDANCES.inputName);
        this.affordancesInput.setDisplayName(DomainPort.AFFORDANCES.inputDisplayName);

        this.output = createRecordOutputPort(this, OUT);
        this.outputTotal = createTypedOutputPort(this, OUT_TOTAL, FUZZY_WEIGHT);
    }

    public TypedIOPort getFeaturesInput() {
        return featuresInput;
    }

    public TypedIOPort getEthicsInput() {
        return ethicsInput;
    }

    public TypedIOPort getAffordancesInput() {
        return affordancesInput;
    }

    public TypedIOPort getOutput() {
        return output;
    }

    public TypedIOPort getOutputTotal() {
        return outputTotal;
    }

    protected final void setPortNameAppraisal(String name) throws IllegalActionException, NameDuplicationException {
        output.setName(name);
    }

    protected final void setPortNameTotal(String name) throws IllegalActionException, NameDuplicationException {
        outputTotal.setName(name);
    }

    protected final RecordToken readFeaturesInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) featuresInput.get(0);
    }

    protected final RecordToken readEthicsInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) ethicsInput.get(0);
    }

    protected final RecordToken readAffordancesInput() throws NoTokenException, IllegalActionException {
        return (RecordToken) affordancesInput.get(0);
    }

    protected final void sendAppraisal(RecordToken outputToken) throws IllegalActionException {
        output.send(0, outputToken);
    }

    protected final void sendTotal(FuzzyWeightToken outputTotalToken) throws IllegalActionException {
        outputTotal.send(0, outputTotalToken);
    }
}
