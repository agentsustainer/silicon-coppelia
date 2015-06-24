package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createRecordInputPort;
import static org.bitbucket.marrs.sico.actor.lib.util.PortUtil.createTypedOutputPort;
import ptolemy.actor.TypedCompositeActor;
import ptolemy.actor.TypedIOPort;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;

public final class AffectiveDecisionContainer extends TypedCompositeActor {

    private static final String USE_INTENTIONS_IN = "useIntentionsInput";
    private static final String USE_INTENTIONS_IN_DISP = "Use intentions";
    private static final String TRADEOFF_IN = "tradeoffInput";
    private static final String TRADEOFF_IN_DISP = "Tradeoff";

    private static final String ACTION_OUT = "actionOutput";
    private static final String ACTION_OUT_DISP = "Action";

    private static final String SATISFACTION_ACTOR = "Satisfaction";
    private static final String DECISION_ACTOR = "Decision";

    /**
     * Input port for the use intentions. The input is a record with fuzzy
     * double weights, where the indicative value represents intention to use,
     * counter-indicative represents intention to not use a feature.
     */
    public TypedIOPort useIntentionsInput;

    /**
     * Input port for the involvement-distance values. The input is a record
     * with double values.
     */
    public TypedIOPort tradeoffInput;

    /**
     * Output port for selected action. The output is of type
     * {@link BaseType#STRING}.
     */
    public TypedIOPort actionOutput;

    public Satisfaction satisfaction;

    public AffectiveDecision decision;

    public AffectiveDecisionContainer(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name);

        useIntentionsInput = createRecordInputPort(this, USE_INTENTIONS_IN);
        useIntentionsInput.setDisplayName(USE_INTENTIONS_IN_DISP);
        tradeoffInput = createRecordInputPort(this, TRADEOFF_IN);
        tradeoffInput.setDisplayName(TRADEOFF_IN_DISP);

        actionOutput = createTypedOutputPort(this, ACTION_OUT, BaseType.STRING);
        actionOutput.setDisplayName(ACTION_OUT_DISP);

        satisfaction = new Satisfaction(this, SATISFACTION_ACTOR);
        decision = new AffectiveDecision(this, DECISION_ACTOR);

        connect(useIntentionsInput, satisfaction.useIntentions);
        connect(tradeoffInput, satisfaction.tradeoff);

        connect(satisfaction.output, decision.satisfactionInput);

        connect(actionOutput, decision.actionOutput);
    }
}
