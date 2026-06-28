"""Silicon Coppelia agency model (split from monolithic main)."""

from .enums_dims import AppraisalDimension, ActionTendencyLabel, DimBase, DimPole
from .fuzzy_logic import (
    AgentOperators,
    FuzzyEvaluator,
    FuzzyOperatorType,
    FuzzyType,
    Infix,
    Op,
    extract_fuzzy_val,
)
from .matrices import DimensionMapper, NamedMatrix
from .polar import (
    ActionBelief,
    Agreement,
    BidimensionalUnipolar,
    FeatureEncoded,
    GoalAmbition,
    MultidimensionalUnipolar,
    VarWithAgreement,
)
from .actors import (
    Action,
    ActionSatisfactionWeights,
    ActionTendency,
    ActionUtilityProfile,
    Goal,
    NamedEntity,
    Utility,
)
from .appraisal import Relevance, RelevanceProfile, Valence
from .tversky import (
    Similarity,
    TverskyCoefficients,
    TverskyFeatureWeight,
    TverskyParameters,
    TverskySimilarityProfile,
    TverskySimilarityProfileSet,
    interval_length,
)
from .profiles import Engagement, MatrixDrivenProfile, UseIntentions
from .features import FeatureAppraised, FeatureBase
from .evaluation import ActionSatisfaction, FeatureEvaluation
from .parameters_character import AgentParameters, Character, FeatureSatisfactionWeights, Process
from .example import example_usage

__all__ = [
    "AgentOperators",
    "AgentParameters",
    "Agreement",
    "Action",
    "ActionBelief",
    "ActionSatisfaction",
    "ActionSatisfactionWeights",
    "ActionTendency",
    "ActionTendencyLabel",
    "ActionUtilityProfile",
    "AppraisalDimension",
    "BidimensionalUnipolar",
    "Character",
    "DimBase",
    "DimPole",
    "DimensionMapper",
    "Engagement",
    "FeatureAppraised",
    "FeatureBase",
    "FeatureEncoded",
    "FeatureEvaluation",
    "FeatureSatisfactionWeights",
    "FuzzyEvaluator",
    "FuzzyOperatorType",
    "FuzzyType",
    "Goal",
    "GoalAmbition",
    "Infix",
    "MatrixDrivenProfile",
    "MultidimensionalUnipolar",
    "NamedEntity",
    "NamedMatrix",
    "Op",
    "Process",
    "Relevance",
    "RelevanceProfile",
    "Similarity",
    "TverskyCoefficients",
    "TverskyFeatureWeight",
    "TverskyParameters",
    "TverskySimilarityProfile",
    "TverskySimilarityProfileSet",
    "UseIntentions",
    "Utility",
    "Valence",
    "VarWithAgreement",
    "extract_fuzzy_val",
    "example_usage",
    "interval_length",
]

