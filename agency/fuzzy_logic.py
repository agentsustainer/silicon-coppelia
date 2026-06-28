from __future__ import annotations

from typing import Any, Union

import numpy as np
from pydantic import BaseModel, Field
from enum import Enum


class FuzzyOperatorType(str, Enum):
    MIN_MAX = "MinMax"
    PRODUCT = "Product"
    LUKASIEWICZ = "Lukasiewicz"
    FRANK = "Frank"

class FuzzyType(BaseModel):
    SIMILARITY: FuzzyOperatorType = Field(default=FuzzyOperatorType.MIN_MAX)
    AGREEMENT: FuzzyOperatorType = Field(default=FuzzyOperatorType.MIN_MAX)
    RELEVANCE: FuzzyOperatorType = Field(default=FuzzyOperatorType.MIN_MAX)
    VALENCE: FuzzyOperatorType = Field(default=FuzzyOperatorType.MIN_MAX)
    UTILITY: FuzzyOperatorType = Field(default=FuzzyOperatorType.MIN_MAX)
    ENGAGEMENT: FuzzyOperatorType = Field(default=FuzzyOperatorType.MIN_MAX)


def extract_fuzzy_val(item: Union[float, 'VarWithAgreement', Any]) -> float:
    """Intelligently extracts the float value for fuzzy math."""
    if isinstance(item, (float, int)):
        return np.clip(float(item), 0.0, 1.0)
    if hasattr(item, 'value'):  # Seamlessly catches VarWithAgreement
        return np.clip(float(item.value), 0.0, 1.0)
    raise TypeError(f"Cannot extract fuzzy float from {type(item)}")



class FuzzyEvaluator:
    """Namespace for generic fuzzy math."""
    
    @classmethod
    def f_and(cls, a: Any, b: Any,
              op_type: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX,
              agr_op: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX) -> float:
        if hasattr(a, 'aggregate_and') and hasattr(b, 'aggregate_and'):
            return a.aggregate_and(b, val_op=op_type, agr_op=agr_op)
        
        val_a, val_b = extract_fuzzy_val(a), extract_fuzzy_val(b)
        if op_type == FuzzyOperatorType.MIN_MAX: return min(val_a, val_b)
        if op_type == FuzzyOperatorType.PRODUCT: return val_a * val_b
        if op_type == FuzzyOperatorType.LUKASIEWICZ: return max(0.0, val_a + val_b - 1.0)
        raise ValueError(f"Unknown FuzzyOperatorType: {op_type}")

    @classmethod
    def f_or(cls, a: Any, b: Any,
             op_type: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX,
             agr_op: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX) -> float:
        if hasattr(a, 'aggregate_or') and hasattr(b, 'aggregate_or'):
            return a.aggregate_or(b, val_op=op_type, agr_op=agr_op)
        
        val_a, val_b = extract_fuzzy_val(a), extract_fuzzy_val(b)
        if op_type == FuzzyOperatorType.MIN_MAX: return max(val_a, val_b)
        if op_type == FuzzyOperatorType.PRODUCT: return val_a + val_b - (val_a * val_b)
        if op_type == FuzzyOperatorType.LUKASIEWICZ: return min(1.0, val_a + val_b)
        raise ValueError(f"Unknown FuzzyOperatorType: {op_type}")

    
# ==================== The Infix Operators ====================

class Infix:
    def __init__(self, function): self.function = function
    def __ror__(self, other): return Infix(lambda x, self=self, other=other: self.function(other, x))
    def __or__(self, other): return self.function(other)


    
class Op:
    """Dynamically builds Infix operators for a specific domain."""
    def __init__(self, op_type: 'FuzzyOperatorType', agr_op: 'FuzzyOperatorType'):
        self.fAND = Infix(lambda a, b:
                          FuzzyEvaluator.f_and(a, b, op_type=op_type, agr_op=agr_op))
        self.fOR  = Infix(lambda a, b:
                          FuzzyEvaluator.f_or(a, b, op_type=op_type, agr_op=agr_op))


        
class AgentOperators:
    """The agent's personal logic engine. Replaces the static 'Op' class."""
    def __init__(self, config: FuzzyType):
        self.Sim  = Op(config.SIMILARITY, config.AGREEMENT)
        self.Agr  = Op(config.AGREEMENT, config.AGREEMENT)
        self.Rel  = Op(config.RELEVANCE, config.AGREEMENT)
        self.Val  = Op(config.VALENCE, config.AGREEMENT)
        self.Util = Op(config.UTILITY, config.AGREEMENT)
        self.Eng = Op(config.ENGAGEMENT, config.AGREEMENT)
        self.Base = Op(FuzzyOperatorType.MIN_MAX, FuzzyOperatorType.MIN_MAX)
