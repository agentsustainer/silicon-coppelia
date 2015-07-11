package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.createStringParameter;
import static org.bitbucket.marrs.sico.actor.lib.util.ParameterUtil.stringValue;
import static org.bitbucket.marrs.sico.data.type.FuzzyWeightType.FUZZY_WEIGHT;

import java.util.List;
import java.util.Map;

import org.bitbucket.marrs.sico.actor.lib.base.DomainPort;
import org.bitbucket.marrs.sico.actor.lib.base.LinearModel;
import org.bitbucket.marrs.sico.data.token.FuzzyWeightToken;
import org.bitbucket.marrs.sico.data.type.FuzzyWeightType;

import ptolemy.actor.TypedIOPort;
import ptolemy.data.Token;
import ptolemy.data.expr.Parameter;
import ptolemy.data.type.BaseType;
import ptolemy.kernel.CompositeEntity;
import ptolemy.kernel.util.IllegalActionException;
import ptolemy.kernel.util.NameDuplicationException;
import ptolemy.kernel.util.Workspace;

import com.google.common.collect.ImmutableList;

public final class LinearModelUseIntentions extends LinearModel {

    public static final int MODEL_DIM = 10;

    private static final String RELEVANCE_IN = "rrelevanceInput";
    private static final String RELEVANCE_IN_DISP = "Relevance";
    private static final String VALENCE_IN = "valenceInput";
    private static final String VALENCE_IN_DISP = "Valence";
    private static final String SIMILARITY_IN = "similarityInput";
    private static final String SIMILARITY_IN_DISP = "Similarity";

    private static final List<String> INPUTS = ImmutableList.of(
            RELEVANCE_IN,
            VALENCE_IN,
            DomainPort.AESTHETICS.inputName,
            SIMILARITY_IN);

    private static final String UI_POS = "ui_pos";
    private static final String UI_NEG = "ui_neg";
    private static final String SIM_UI_POS = "sim_ui_pos";
    private static final String SIM_UI_NEG = "sim_ui_neg";
    private static final String DIS_UI_POS = "dis_ui_pos";
    private static final String DIS_UI_NEG = "dis_ui_neg";
    private static final String BEA_UI_POS = "bea_ui_pos";
    private static final String BEA_UI_NEG = "bea_ui_neg";
    private static final String UGL_UI_POS = "ugl_ui_pos";
    private static final String UGL_UI_NEG = "ugl_ui_neg";

    private static final String POSTFIX = "_id";

    public Parameter uiPosParam;
    public Parameter uiNegParam;
    public Parameter simUiPosParam;
    public Parameter simUiNegParam;
    public Parameter disUiPosParam;
    public Parameter disUiNegParam;
    public Parameter beaUiPosParam;
    public Parameter beaUiNegParam;
    public Parameter uglUiPosParam;
    public Parameter uglUiNegParam;

    public TypedIOPort relevanceInput;

    public TypedIOPort valenceInput;

    /**
     * Input port for the encoded values of the features in the aesthetics domain.
     * The input port is of type {@link BaseType#RECORD} with values of type
     * {@link FuzzyWeightType} containing the encoded weights of the ethics
     * domains.
     */
    public TypedIOPort aestheticsInput;

    public TypedIOPort similarityInput;

    public LinearModelUseIntentions(Workspace workspace) throws IllegalActionException, NameDuplicationException {
        super(workspace, INPUTS, FUZZY_WEIGHT, MODEL_DIM);
        init();
    }

    public LinearModelUseIntentions(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name, INPUTS, FUZZY_WEIGHT, MODEL_DIM);
        init();
    }

    private void init() throws IllegalActionException, NameDuplicationException {
        this.uiPosParam = createStringParameter(this, UI_POS + POSTFIX, UI_POS);
        this.uiNegParam = createStringParameter(this, UI_NEG + POSTFIX, UI_NEG);
        this.simUiPosParam = createStringParameter(this, SIM_UI_POS + POSTFIX, SIM_UI_POS);
        this.simUiNegParam = createStringParameter(this, SIM_UI_NEG + POSTFIX, SIM_UI_NEG);
        this.disUiPosParam = createStringParameter(this, DIS_UI_POS + POSTFIX, DIS_UI_POS);
        this.disUiNegParam = createStringParameter(this, DIS_UI_NEG + POSTFIX, DIS_UI_NEG);
        this.beaUiPosParam = createStringParameter(this, BEA_UI_POS + POSTFIX, BEA_UI_POS);
        this.beaUiNegParam = createStringParameter(this, BEA_UI_NEG + POSTFIX, BEA_UI_NEG);
        this.uglUiPosParam = createStringParameter(this, UGL_UI_POS + POSTFIX, UGL_UI_POS);
        this.uglUiNegParam = createStringParameter(this, UGL_UI_NEG + POSTFIX, UGL_UI_NEG);

        this.relevanceInput = getInput(0);
        this.relevanceInput.setDisplayName(RELEVANCE_IN_DISP);

        this.valenceInput = getInput(1);
        this.valenceInput.setDisplayName(VALENCE_IN_DISP);

        this.aestheticsInput = getInput(2);
        this.aestheticsInput.setDisplayName(DomainPort.AESTHETICS.inputDisplayName);

        this.similarityInput = getInput(3);
        this.similarityInput.setDisplayName(SIMILARITY_IN_DISP);
    }

    @Override
    protected double[] parseArgumentsOrdered(List<Token> args, Map<String, Integer> rowMapping) throws IllegalActionException {
        double[] orderedArguments = new double[MODEL_DIM];

        FuzzyWeightToken relevanceToken = FUZZY_WEIGHT.convert(args.get(0));
        FuzzyWeightToken valenceToken = FUZZY_WEIGHT.convert(args.get(1));
        FuzzyWeightToken similarityToken = FUZZY_WEIGHT.convert(args.get(3));
        FuzzyWeightToken aestheticsToken = FUZZY_WEIGHT.convert(args.get(2));

        double useIntentionsPos = relevanceToken.getPositiveWeight() * valenceToken.getPositiveWeight();
        double useIntentionsNeg = relevanceToken.getNegativeWeight() * valenceToken.getNegativeWeight();
        double beatuiful = aestheticsToken.getPositiveWeight();
        double ugly = aestheticsToken.getNegativeWeight();
        double similar = similarityToken.getPositiveWeight();
        double dissimilar = similarityToken.getNegativeWeight();

        orderedArguments[rowMapping.get(stringValue(uiPosParam))] = useIntentionsPos;
        orderedArguments[rowMapping.get(stringValue(uiNegParam))] = useIntentionsNeg;

        orderedArguments[rowMapping.get(stringValue(simUiPosParam))] = useIntentionsPos * similar;
        orderedArguments[rowMapping.get(stringValue(simUiNegParam))] = useIntentionsNeg * similar;
        orderedArguments[rowMapping.get(stringValue(disUiPosParam))] = useIntentionsPos * dissimilar;
        orderedArguments[rowMapping.get(stringValue(disUiNegParam))] = useIntentionsNeg * dissimilar;

        orderedArguments[rowMapping.get(stringValue(beaUiPosParam))] = useIntentionsPos * beatuiful;
        orderedArguments[rowMapping.get(stringValue(beaUiNegParam))] = useIntentionsNeg * beatuiful;
        orderedArguments[rowMapping.get(stringValue(uglUiPosParam))] = useIntentionsPos * ugly;
        orderedArguments[rowMapping.get(stringValue(uglUiNegParam))] = useIntentionsNeg * ugly;

        return orderedArguments;
    }
}
