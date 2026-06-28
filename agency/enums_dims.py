from __future__ import annotations

from enum import Enum


class AppraisalDimension(str, Enum):
    ETHICS = "ethics"
    AFFORDANCE = "affordance"
    AESTHETICS = "aesthetics"
    EPISTEMICS = "epistemics"

class ActionTendencyLabel(str, Enum):
    POS_APPROACH = "positive approach"
    NEG_APPROACH = "negative appraoch"
    CHANGE = "change"
    AVOID = "avoid"

class DimBase(str, Enum):
    """Base prefixes for string parsing."""
    UTILITY = "util"
    VALENCE = "val"
    AESTHETICS = "aest"
    EPISTEMICS = "ep"
    AFFORDANCE = "aff"
    ETHICS = "eth"
    RELEVANCE = "rel"
    IRRELEVANCE = "irr"
    SIMILAR = "sim"
    DISSIMILAR = "dis"


    
class DimPole(str, Enum):
    """Pole suffixes for string parsing."""
    POS = "pos"
    NEG = "neg"
