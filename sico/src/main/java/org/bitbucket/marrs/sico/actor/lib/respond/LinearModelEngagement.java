package org.bitbucket.marrs.sico.actor.lib.respond;

import static org.bitbucket.marrs.sico.actor.lib.base.DomainPort.AESTHETICS;
import static org.bitbucket.marrs.sico.actor.lib.base.DomainPort.AFFORDANCES;
import static org.bitbucket.marrs.sico.actor.lib.base.DomainPort.EPISTEMICS;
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

public final class LinearModelEngagement extends LinearModel {

    public static final int MODEL_DIM = 26;

    private static final String RELEVANCE_IN = "relevanceInput";
    private static final String RELEVANCE_IN_DISP = "Relevance";
    private static final String VALENCE_IN = "valenceInput";
    private static final String VALENCE_IN_DISP = "Valence";
    private static final String SIMILARITY_IN = "similarityInput";
    private static final String SIMILARITY_IN_DISP = "Similarity";

    private static final List<String> INPUTS = ImmutableList.of(
            DomainPort.AFFORDANCES.inputName,
            DomainPort.AESTHETICS.inputName,
            DomainPort.EPISTEMICS.inputName,
            RELEVANCE_IN,
            VALENCE_IN,
            SIMILARITY_IN);

    private static final String AID = "aid";
    private static final String OBSTACLE = "obstacle";
    private static final String BEAUTYFUL = "beautiful";
    private static final String UGLY = "ugly";
    private static final String REALISTIC = "realistic";
    private static final String UNREALISTIC = "unrealistic";
    private static final String RELEVANT = "relevant";
    private static final String IRRELEVANT = "irrelevant";
    private static final String VALENCE_POS = "valence_pos";
    private static final String VALENCE_NEG = "valence_neg";
    private static final String SIM_VAL_POS = "sim_val_pos";
    private static final String SIM_VAL_NEG = "sim_val_neg";
    private static final String DIS_VAL_POS = "dis_val_pos";
    private static final String DIS_VAL_NEG = "dis_val_neg";
    private static final String SIM_REL = "sim_rel";
    private static final String SIM_IRR = "sim_irr";
    private static final String DIS_REL = "dis_rel";
    private static final String DIS_IRR = "dis_irr";
    private static final String BEA_VAL_POS = "bea_val_pos";
    private static final String BEA_VAL_NEG = "bea_val_neg";
    private static final String UGL_VAL_POS = "ugl_val_pos";
    private static final String UGL_VAL_NEG = "ugl_val_neg";
    private static final String BEA_REL = "bea_rel";
    private static final String BEA_IRR = "bea_irr";
    private static final String UGL_REL = "ugl_rel";
    private static final String UGL_IRR = "ugl_irr";

    private static final String POSTFIX = "_id";

    public Parameter aidParam;
    public Parameter obstacleParam;
    public Parameter beautifulParam;
    public Parameter uglyParam;
    public Parameter realisticParam;
    public Parameter unrealisticParam;
    public Parameter relevantParam;
    public Parameter irrelevantParam;
    public Parameter valencePosParam;
    public Parameter valenceNegParam;
    public Parameter simValPosParam;
    public Parameter simValNegParam;
    public Parameter disValPosParam;
    public Parameter disValNegParam;
    public Parameter simRelParam;
    public Parameter simIrrParam;
    public Parameter disRelParam;
    public Parameter disIrrParam;
    public Parameter beaValPosParam;
    public Parameter beaValNegParam;
    public Parameter uglValPosParam;
    public Parameter uglValNegParam;
    public Parameter beaRelParam;
    public Parameter beaIrrParam;
    public Parameter uglRelParam;
    public Parameter uglIrrParam;

    /**
     * Input port for the encoded values of the features in the aesthetics domain.
     * The input port is of type {@link BaseType#RECORD} with values of type
     * {@link FuzzyWeightType} containing the encoded weights of the ethics
     * domains.
     */
    public TypedIOPort affordancesInput;
    public TypedIOPort aestheticsInput;
    public TypedIOPort epistemicsInput;
    public TypedIOPort relevanceInput;
    public TypedIOPort valenceInput;
    public TypedIOPort similarityInput;

    public LinearModelEngagement(Workspace workspace) throws IllegalActionException, NameDuplicationException {
        super(workspace, INPUTS, FUZZY_WEIGHT, MODEL_DIM);
        init();
    }

    public LinearModelEngagement(CompositeEntity container, String name) throws IllegalActionException, NameDuplicationException {
        super(container, name, INPUTS, FUZZY_WEIGHT, MODEL_DIM);
        init();
    }

    private void init() throws IllegalActionException, NameDuplicationException {
        this.aidParam = createStringParameter(this, AID + POSTFIX, AID);
        this.obstacleParam = createStringParameter(this, OBSTACLE + POSTFIX, OBSTACLE);
        this.beautifulParam = createStringParameter(this, BEAUTYFUL + POSTFIX, BEAUTYFUL);
        this.uglyParam = createStringParameter(this, UGLY + POSTFIX, UGLY);
        this.realisticParam = createStringParameter(this, REALISTIC + POSTFIX, REALISTIC);
        this.unrealisticParam = createStringParameter(this, UNREALISTIC + POSTFIX, UNREALISTIC);
        this.relevantParam = createStringParameter(this, RELEVANT + POSTFIX, RELEVANT);
        this.irrelevantParam = createStringParameter(this, IRRELEVANT + POSTFIX, IRRELEVANT);
        this.valencePosParam = createStringParameter(this, VALENCE_POS + POSTFIX, VALENCE_POS);
        this.valenceNegParam = createStringParameter(this, VALENCE_NEG + POSTFIX, VALENCE_NEG);

        this.simValPosParam = createStringParameter(this, SIM_VAL_POS + POSTFIX, SIM_VAL_POS);
        this.simValNegParam = createStringParameter(this, SIM_VAL_NEG + POSTFIX, SIM_VAL_NEG);
        this.disValPosParam = createStringParameter(this, DIS_VAL_POS + POSTFIX, DIS_VAL_POS);
        this.disValNegParam = createStringParameter(this, DIS_VAL_NEG + POSTFIX, DIS_VAL_NEG);
        this.simRelParam = createStringParameter(this, SIM_REL + POSTFIX, SIM_REL);
        this.simIrrParam = createStringParameter(this, SIM_IRR + POSTFIX, SIM_IRR);
        this.disRelParam = createStringParameter(this, DIS_REL + POSTFIX, DIS_REL);
        this.disIrrParam = createStringParameter(this, DIS_IRR + POSTFIX, DIS_IRR);

        this.beaValPosParam = createStringParameter(this, BEA_VAL_POS + POSTFIX, BEA_VAL_POS);
        this.beaValNegParam = createStringParameter(this, BEA_VAL_NEG + POSTFIX, BEA_VAL_NEG);
        this.uglValPosParam = createStringParameter(this, UGL_VAL_POS + POSTFIX, UGL_VAL_POS);
        this.uglValNegParam = createStringParameter(this, UGL_VAL_NEG + POSTFIX, UGL_VAL_NEG);
        this.beaRelParam = createStringParameter(this, BEA_REL + POSTFIX, BEA_REL);
        this.beaIrrParam = createStringParameter(this, BEA_IRR + POSTFIX, BEA_IRR);
        this.uglRelParam = createStringParameter(this, UGL_REL + POSTFIX, UGL_REL);
        this.uglIrrParam = createStringParameter(this, UGL_IRR + POSTFIX, UGL_IRR);

        this.affordancesInput = getInput(0);
        this.affordancesInput.setDisplayName(AFFORDANCES.inputDisplayName);

        this.aestheticsInput = getInput(1);
        this.aestheticsInput.setDisplayName(AESTHETICS.inputDisplayName);

        this.epistemicsInput = getInput(2);
        this.epistemicsInput.setDisplayName(EPISTEMICS.inputDisplayName);

        this.relevanceInput = getInput(3);
        this.relevanceInput.setDisplayName(RELEVANCE_IN_DISP);

        this.valenceInput = getInput(4);
        this.valenceInput.setDisplayName(VALENCE_IN_DISP);

        this.similarityInput = getInput(5);
        this.similarityInput.setDisplayName(SIMILARITY_IN_DISP);
    }

    @Override
    protected double[] parseArgumentsOrdered(List<Token> args, Map<String, Integer> rowMapping) throws IllegalActionException {
        double[] orderedArguments = new double[MODEL_DIM];

        FuzzyWeightToken affordancesToken = FUZZY_WEIGHT.convert(args.get(0));
        FuzzyWeightToken aestheticsToken = FUZZY_WEIGHT.convert(args.get(1));
        FuzzyWeightToken epistemicsToken = FUZZY_WEIGHT.convert(args.get(2));
        FuzzyWeightToken relevanceToken = FUZZY_WEIGHT.convert(args.get(3));
        FuzzyWeightToken valenceToken = FUZZY_WEIGHT.convert(args.get(4));
        FuzzyWeightToken similarityToken = FUZZY_WEIGHT.convert(args.get(5));

        double aid = affordancesToken.getPositiveWeight();
        double obstacle = affordancesToken.getNegativeWeight();
        double beautiful = aestheticsToken.getPositiveWeight();
        double ugly = aestheticsToken.getNegativeWeight();
        double realistic = epistemicsToken.getPositiveWeight();
        double unrealistic = epistemicsToken.getNegativeWeight();
        double relevant = relevanceToken.getPositiveWeight();
        double irrelevant = relevanceToken.getNegativeWeight();
        double valencePos = valenceToken.getPositiveWeight();
        double valenceNeg = valenceToken.getNegativeWeight();
        double similarity = similarityToken.getPositiveWeight();
        double dissimilarity = similarityToken.getNegativeWeight();

        orderedArguments[rowMapping.get(stringValue(aidParam))] = aid;
        orderedArguments[rowMapping.get(stringValue(obstacleParam))] = obstacle;
        orderedArguments[rowMapping.get(stringValue(beautifulParam))] = beautiful;
        orderedArguments[rowMapping.get(stringValue(uglyParam))] = ugly;
        orderedArguments[rowMapping.get(stringValue(realisticParam))] = realistic;
        orderedArguments[rowMapping.get(stringValue(unrealisticParam))] = unrealistic;
        orderedArguments[rowMapping.get(stringValue(relevantParam))] = relevant;
        orderedArguments[rowMapping.get(stringValue(irrelevantParam))] = irrelevant;
        orderedArguments[rowMapping.get(stringValue(valencePosParam))] = valencePos;
        orderedArguments[rowMapping.get(stringValue(valenceNegParam))] = valenceNeg;

        orderedArguments[rowMapping.get(stringValue(simValPosParam))] = similarity * valencePos;
        orderedArguments[rowMapping.get(stringValue(simValNegParam))] = similarity * valenceNeg;
        orderedArguments[rowMapping.get(stringValue(disValPosParam))] = dissimilarity * valencePos;
        orderedArguments[rowMapping.get(stringValue(disValNegParam))] = dissimilarity * valenceNeg;
        orderedArguments[rowMapping.get(stringValue(simRelParam))] = similarity * relevant;
        orderedArguments[rowMapping.get(stringValue(simIrrParam))] = similarity * irrelevant;
        orderedArguments[rowMapping.get(stringValue(disRelParam))] = dissimilarity * relevant;
        orderedArguments[rowMapping.get(stringValue(disIrrParam))] = dissimilarity * irrelevant;

        orderedArguments[rowMapping.get(stringValue(beaValPosParam))] = beautiful * valencePos;
        orderedArguments[rowMapping.get(stringValue(beaValNegParam))] = beautiful * valenceNeg;
        orderedArguments[rowMapping.get(stringValue(uglValPosParam))] = ugly * valencePos;
        orderedArguments[rowMapping.get(stringValue(uglValNegParam))] = ugly * valenceNeg;
        orderedArguments[rowMapping.get(stringValue(beaRelParam))] = beautiful * relevant;
        orderedArguments[rowMapping.get(stringValue(beaIrrParam))] = beautiful * irrelevant;
        orderedArguments[rowMapping.get(stringValue(uglRelParam))] = ugly * relevant;
        orderedArguments[rowMapping.get(stringValue(uglIrrParam))] = ugly * irrelevant;

        return orderedArguments;
    }
}
