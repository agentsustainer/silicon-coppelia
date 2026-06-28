"""Alice/Bob demo — kept separate so core models stay smaller."""

import numpy as np
import portion as I

from .actors import (
    Action,
    ActionBelief,
    ActionSatisfactionWeights,
    ActionTendency,
    Goal,
    GoalAmbition,
)
from .enums_dims import ActionTendencyLabel
from .appraisal import FeatureEncoded
from .features import FeatureAppraised, FeatureBase
from .fuzzy_logic import FuzzyType
from .matrices import NamedMatrix
from .parameters_character import AgentParameters, Character, FeatureSatisfactionWeights
from .polar import BidimensionalUnipolar, VarWithAgreement
from .tversky import TverskyCoefficients, TverskyFeatureWeight, TverskyParameters



def example_usage():
    """Demonstrate the refactored bidirectional API"""

    print("======================================")
    print("=========== Initialization ===========")
    print("======================================")
    
    print("\n=========== Alice's goals ===========")
    goal_date = Goal(
        uid="g_001",
        name="date",
        description="Date young beautiful men",
        utility_weight=1.0,
        ambition=GoalAmbition(
            indicative=VarWithAgreement(
                value=0.5, agree=1.0, disagree=0.0
            ),
            counterindicative=VarWithAgreement(
                value=0.0, agree=1.0, disagree=0.0
            )
        )
    )

    goal_cure = Goal(
        uid="g_002",
        name="cure",
        description="Cure men with a medical condition",
        utility_weight=1.0,
        ambition=GoalAmbition(
            indicative=VarWithAgreement(
                value=0.75, agree=1.0, disagree=0.0
            ),
            counterindicative=VarWithAgreement(
                value=0.0, agree=1.0, disagree=0.0
            )
        )
    )

    alice_goals = [goal_date, goal_cure]

    print("\n=========== Alice's action tendency's ===========")
    
    satisfaction_weights = ActionSatisfactionWeights(
        engagement=BidimensionalUnipolar[float](
            indicative=0.25, counterindicative=0.25
        ),
        use_intentions=BidimensionalUnipolar[float](
            indicative=0.25, counterindicative=0.25
        )
    )

    tendency_pos = ActionTendency(
        name=ActionTendencyLabel.POS_APPROACH,
        description="Positive approach tendency",
        satisfaction_weights=satisfaction_weights
    )

    tendency_neg = ActionTendency(
        name=ActionTendencyLabel.NEG_APPROACH,
        description="Negative approach tendency",
        satisfaction_weights=satisfaction_weights
    )

    tendency_avoid = ActionTendency(
        name=ActionTendencyLabel.AVOID,
        description="Avoid tendency",
        satisfaction_weights=satisfaction_weights
    )
    
    print("\n=========== Alice's Actions ===========")
    
    action_invite = Action(
        name="invite",
        description="Make a dating appointment",
        tendency=tendency_pos,
        beliefs={
            "date": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.75, agree=1.0, disagree=0.0
                ), 
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            ),
            "cure": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.5, agree=1.0, disagree=0.0
                )
            )
        }
    )

    action_refuse = Action(
        name="refuse",
        description="Disapproval",
        tendency=tendency_neg,
        beliefs={
            "date": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=1.0, agree=1.0, disagree=0.0
                )
            ),
            "cure": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.5, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            )
        }
    )

    action_skip = Action(
        name="skip",
        description="Postpone decision",
        tendency=tendency_avoid,
        beliefs={
            "date": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            ),
            "cure": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            )
        }
    )

    action_treat = Action(
        name="treat",
        description="Provide medical treatment",
        tendency=tendency_pos,
        beliefs={
            "date": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.5, agree=1.0, disagree=0.0
                )
            ),
            "cure": ActionBelief(
                indicative=VarWithAgreement(
                    value=1.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            )
        }
    )

    action_reject = Action(
        name="reject",
        description="Reject medical treatment",
        tendency=tendency_avoid,
        beliefs={
            "date": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.5, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            ),
            "cure": ActionBelief(
                indicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.25, agree=1.0, disagree=0.0
                )
            )
        }
    )

    alice_actions = [action_invite, action_refuse, action_skip, action_treat, action_reject]


    
    print("\n=== Testing Feature with Appraisal ===")

    ########## Parent features ##########

    similarity_weights = TverskyFeatureWeight(
        feature_similarity_weight=1.0,
        appraisal_similarity_weight=FeatureEncoded[float](
            ethics=BidimensionalUnipolar[float](
                indicative=1.0, counterindicative=1.0
            ),
            affordance=BidimensionalUnipolar[float](
                indicative=1.0, counterindicative=1.0
            ),
            aesthetics=BidimensionalUnipolar[float](
                indicative=1.0, counterindicative=1.0
            ),
            epistemics=BidimensionalUnipolar[float](
                indicative=1.0, counterindicative=1.0
            )
        )
    )
        

    feat_parent_gender = FeatureBase(
        uid="f_parent_gender",
        name="gender",
        description="The domain of gender identity",
        interval=I.empty(),  # Nominal categorical dimension
    )

    feat_parent_age = FeatureBase(
        uid="f_parent_age",
        name="age",
        description="The domain of chronological age",
        interval=I.closed(0, 100),  # The overarching continuous interval for all age categories
    )

    feat_parent_attractiveness = FeatureBase(
        uid="f_parent_attr",
        name="attractiveness",
        description="The domain of aesthetic physical appeal",
        interval=I.empty(),  # Ordinal/Nominal dimension
    )
    
    # Alice's looks appraisal weights (from Table 2, unweighted d_i)
    appraisal_alice_looks = FeatureAppraised(
        feature_weight=1.0, 
        appraisal_weights=FeatureEncoded[VarWithAgreement](
            ethics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=0.8, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            ),
            affordance=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=0.8, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.2, agree=1.0, disagree=0.0
                )
            ),
            aesthetics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=0.8, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            ),
            epistemics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=1.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            )
        ),
        similarity_weights=similarity_weights
    )

    # Bob's looks appraisal weights (from Table 2, unweighted d_i)
    appraisal_bob_looks = FeatureAppraised(
        feature_weight=0.5,
        appraisal_weights=FeatureEncoded[VarWithAgreement](
            ethics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=0.8, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.4, agree=1.0, disagree=0.0
                )
            ),
            affordance=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=0.8, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.4, agree=1.0, disagree=0.0
                )
            ),
            aesthetics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=1.0, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.0, agree=1.0, disagree=0.0
                )
            ),
            epistemics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(
                    value=0.8, agree=1.0, disagree=0.0
                ),
                counterindicative=VarWithAgreement(
                    value=0.2, agree=1.0, disagree=0.0
                )
            )
        ),
        similarity_weights=similarity_weights
    )

    appraisal_bob_mole_self = FeatureAppraised(
        feature_weight=1.0,
        appraisal_weights=FeatureEncoded[VarWithAgreement](
            ethics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(value=0.5, agree=1.0, disagree=0.0),
                counterindicative=VarWithAgreement(value=0.5, agree=1.0, disagree=0.0)),
            affordance=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(value=0.1, agree=1.0, disagree=0.0),
                counterindicative=VarWithAgreement(value=0.9, agree=1.0, disagree=0.0)), # Hinders him
            aesthetics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(value=0.1, agree=1.0, disagree=0.0),
                counterindicative=VarWithAgreement(value=0.9, agree=1.0, disagree=0.0)), # Highly ugly to him
            epistemics=BidimensionalUnipolar[VarWithAgreement](
                indicative=VarWithAgreement(value=1.0, agree=1.0, disagree=0.0), # He is certain it exists
                counterindicative=VarWithAgreement(value=0.0, agree=1.0, disagree=0.0))
        ),
        similarity_weights=similarity_weights
    )
                              
    bob_self_appraisals = {
        "f_001": appraisal_bob_looks,       # young|beautiful|man (Composite)
        "f_002": appraisal_bob_mole_self    # mole (Insecure)
    }


    feat_young_beautiful_man = FeatureBase(
        uid="f_001",
        name="young|beautiful|man",
        description="Bob's appearance",
        interval=I.empty(), # Categorical
        possible_actions=[action_invite, action_refuse, action_skip],
    )

    feat_mole = FeatureBase(
        uid="f_002",
        name="mole",
        description="Bob's medical condition",
        interval=I.empty(), # Categorical
        possible_actions=[action_treat, action_reject],
    )

    bob_features = [feat_young_beautiful_man, feat_mole]


    # Alice's single combined feature (f_1^A)
    feat_mature_attractive_woman = FeatureBase(
        uid="f_a001",
        name="mature|attractive|woman",
        description="Alice's combined self-representation",
        interval=I.empty(), # Can be mapped to specific age intervals if doing deep interval math
        possible_actions=[], # Alice does not target actions at herself in this specific simulation
    )

    alice_features = [feat_mature_attractive_woman]

    alice_self_appraisals = {
        "f_a001": appraisal_alice_looks,      # mature|attractive|woman (Composite)
    }

    ########## atomic features ###########
    
    feat_female = FeatureBase(
        uid="f_atomic_A1",
        name="female",
        description="Female gender identity",
        interval=I.empty(),  # Crisp nominal feature
        parent_feature=feat_parent_gender,
    )

    feat_mature = FeatureBase(
        uid="f_atomic_A2",
        name="mature",
        description="Age category",
        interval=I.closed(28, 55),  # Interval mapped from text
        parent_feature=feat_parent_age,
    )

    feat_attractive = FeatureBase(
        uid="f_atomic_A3",
        name="attractive",
        description="Aesthetic physical appeal",
        interval=I.empty(),  # Crisp nominal feature
        parent_feature=feat_parent_attractiveness,
    )

    feat_male = FeatureBase(
        uid="f_atomic_B1",
        name="male",
        description="Male gender identity",
        interval=I.empty(),  # Crisp nominal feature
        parent_feature=feat_parent_gender,
    )

    feat_young = FeatureBase(
        uid="f_atomic_B2",
        name="young",
        description="Age category",
        interval=I.closed(18, 33),  # Interval mapped from text
        parent_feature=feat_parent_age,
    )

    feat_beautiful = FeatureBase(
        uid="f_atomic_B3",
        name="beautiful",
        description="High aesthetic physical appeal",
        interval=I.empty(),  # Crisp nominal feature
        parent_feature=feat_parent_attractiveness,
    )

    atomic_source_features = [
        feat_female, 
        feat_mature, 
        feat_attractive, 
        feat_male, 
        feat_young, 
        feat_beautiful, 
        feat_mole,
        feat_parent_gender, 
        feat_parent_age, 
        feat_parent_attractiveness
    ]

    print("=== Use Intentions weight matrix ===")
    
    # 1. Use Intentions Matrix B_ui (Equation 66)
    ui_data = np.zeros((2, 10))
    ui_data[0, 0] = 1/3 # u(+)
    ui_data[1, 1] = 1/3 # u(-)
    ui_data[0, 2] = 1/3 # sim * u(+)
    ui_data[1, 5] = 1/3 # dis * u(-)

    ui_matrix = NamedMatrix(
        row_names=["indicative", "counterindicative"],
        col_names=["utilPos", "utilNeg",
                   "simUtilPos", "disUtilPos",
                   "simUtilNeg", "disUtilNeg",
                   "aestPosUtilPos", "aestNegUtilPos",
                   "aestPosUtilNeg", "aestNegUtilNeg"],
        data=ui_data
    )

    # 2. Engagement Matrix B_id (Equation 69)
    eng_data = np.zeros((2, 26))
    # Indicative mapping to Involvement
    eng_data[0, 0] = 1/5 # aest(+)
    eng_data[0, 2] = 1/5 # ep(+)
    eng_data[0, 4] = 1/5 # aff(+)
    eng_data[0, 6] = 1/5 # rel
    eng_data[0, 8] = 1/5 # val(+)
    # Counterindicative mapping to Distance
    eng_data[1, 1] = 1/5 # aest(-)
    eng_data[1, 3] = 1/5 # ep(-)
    eng_data[1, 5] = 1/5 # aff(-)
    eng_data[1, 7] = 1/5 # irr
    eng_data[1, 9] = 1/5 # val(-)

    eng_matrix = NamedMatrix(
    row_names=["indicative", "counterindicative"],
    col_names=[
            "aestPos", "aestNeg",
            "epPos", "epNeg",
            "affPos", "affNeg", 
            "rel", "irr",
            "valPos", "valNeg",
            "relAestPos", "relAestNeg", 
            "irrAestPos", "irrAestNeg",
            "relSim", "relDis",
            "irrSim", "irrDis",
            "valPosAestPos", "valPosAestNeg",
            "valNegAestPos", "valNegAestNeg",
            "valPosSim","valPosDis",
            "valNegSim", "valNegDis"
        ],
        data=eng_data
    )

    # 3. Agent Parameters
    alice_params = AgentParameters(
        fuzzy_operators=FuzzyType(
            SIMILARITY="MinMax", AGREEMENT="MinMax", RELEVANCE="MinMax",
            VALENCE="MinMax", UTILITY="MinMax", ENGAGEMENT="MinMax"
        ),
        ui_weight_matrix=ui_matrix,
        engagement_weight_matrix=eng_matrix,
        idt_weight=0.5, # \beta_{idt} = 0.5 from section 11.7
        feature_satisfaction_weights=FeatureSatisfactionWeights(idt=0.5, ui=0.5),
        similarity_measure_weights=TverskyParameters(
            tversky_coeff_similarity=TverskyCoefficients(self_other=1.0, other_self=1.0),
            tversky_coeff_dissimilarity=TverskyCoefficients(self_other=1.0, other_self=1.0)
        )
    )

    print("=======================================")
    print("=== Testing Silicon Coppelia Agency ===")
    print("=======================================")
    bob = Character(
        uid="c_001",
        name="Bob",
        description="The target agency with a mole",
        features=bob_features,
        #self_appraisals=bob_self_appraisals,
    )

    alice = Character.create(
        uid="c_002",
        name="Alice",
        description="The observing agency (plastic surgeon)",
        features=alice_features,
        self_appraisals=alice_self_appraisals,
        action_tendencies=[tendency_pos, tendency_neg, tendency_avoid],
        actions=alice_actions,
        goals=alice_goals,
        parameters=alice_params
    )

    # Trigger the evaluation pipeline
    alice.evaluate_character(bob, bob_self_appraisals, atomic_source_features)
    print(f"Bob: {alice.processes[0].feature_evals[0].feature_appraisal.appraisal_weights}")

    
    print("\n=== Testing Relevance (simple float version) ===")
    #feature.evaluate_relevance([goal])
    #print(f"Relevance: {feature.relevance}")

    print("\n=== Testing Valence (simple float version) ===")
    #feature.evaluate_valence([goal])
    #print(f"Valence: {feature.valence}")

    print("\n=== Testing Utilities (simple float version) ===")
    #feature.evaluate_utility([goal])
    #print(f"Utility: {feature.utility_resultant}")

    print("\n=== Testing UseIntentions (simple float version) ===")

    print("\n--- Evaluating Use Intentions ---")
    #feature.use_intentions = UseIntentions.evaluate(
    #    weight_matrix=ui_weights,
    #    feature=feature,
    #    similarity=similarity
    #)
    
    #print(f"Use intentions: {feature.use_intentions}")

    print("\n=== Testing Engagement (Matrix-Driven IDT Profile) ===")
    # 4. Evaluate Engagement
    print("\n--- Evaluating Engagement ---")
    #feature.engagement = Engagement.evaluate(
    #    weight_matrix=eng_weights,
    #    feature=feature,
    #    similarity=similarity,
    #    idt_weight=agent_idt_weight  # Passed dynamically via **kwargs
    #)
    
    # 5. Print Results
    #print(f"Engagement: {alice.processes[0].feature_evals[0].engagement}")
    
    print("\n=== JSON Serialization ===")
#    print(f"Goal JSON:\n{goal.model_dump_json(indent=2, exclude_none=True)}")
