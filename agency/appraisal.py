from __future__ import annotations

from functools import reduce
from itertools import product
from typing import Optional, Self

import numpy as np
from pydantic import AliasChoices, BaseModel, Field

from .actors import Action, Goal
from .polar import BidimensionalUnipolar, FeatureEncoded
from .fuzzy_logic import AgentOperators


# ==================== Relevance ====================
    
class Relevance(BidimensionalUnipolar[float]):

    indicative: float = Field(
        default_factory=float, 
        validation_alias=AliasChoices('relevant', 'indicative')
    )
    counterindicative: float = Field(
        default_factory=float, 
        validation_alias=AliasChoices('irrelevant', 'counterindicative')
    )
    
    # Semantic aliases for clarity
    @property
    def relevant(self) -> float:
        return self.indicative
    
    @property
    def irrelevant(self) -> float:
        return self.counterindicative

    
    @classmethod
    def per_action_per_goal(cls, action: 'Action', goal: 'Goal', op: 'AgentOperators') -> Self:
        affect = action.beliefs[goal.name].affect(op)
        important = goal.important(op)
        base = affect.value |op.Rel.fAND| important.value
        rel = base |op.Rel.fAND| (affect.agree |op.Agr.fAND| important.agree)
        irr = (1.0 - base) |op.Rel.fOR| (affect.disagree |op.Agr.fOR| important.disagree)
        return cls(relevant=rel, irrelevant=irr)

    
    @classmethod
    def per_goal(cls, actions: list['Action'], goal: 'Goal', op: 'AgentOperators') -> Self:
        combined = reduce(
            lambda a, b: a |op.Rel.fOR| b,
            (cls.per_action_per_goal(action, goal, op) for action in actions)
        )
        return cls(relevant=combined.relevant, irrelevant=combined.irrelevant)

    
    @classmethod
    def from_goals(cls, actions: list['Action'], goals: list['Goal'], op: 'AgentOperators') -> Self:
        combined = reduce(
            lambda a, b: a |op.Rel.fOR| b,
            (cls.per_goal(actions, goal, op) for goal in goals)
        )
        return cls(relevant=combined.relevant, irrelevant=combined.irrelevant)

    
    @classmethod
    def from_appraisal(cls, weights: 'FeatureEncoded', op: 'AgentOperators') -> Self:
        dims = (weights.ethics, weights.affordance, weights.aesthetics, weights.epistemics)
        combined = reduce(
            lambda a, b: a |op.Rel.fOR| b,
            (cls(
                relevant=(rel_val := dim.indicative.value
                          |op.Rel.fOR| dim.counterindicative.value),
                irrelevant=1 - rel_val,
            ) for dim in dims),
        )
        return cls(relevant=combined.relevant, irrelevant=combined.irrelevant)

    
    def __repr__(self) -> str:
        return f"Relevance(relevant={self.relevant:.2f}, irrelevant={self.irrelevant:.2f})"

    

class RelevanceProfile(BaseModel):
    """Encapsulates relevances for a Feature."""

    from_goals: Relevance = Field(default_factory=Relevance)
    from_appraisal: Relevance = Field(default_factory=Relevance)
    resultant: Relevance = Field(default_factory=Relevance)


# ==================== Valence ====================
    
class Valence(BidimensionalUnipolar[float]):

    indicative: float = Field(
        default_factory=float, 
        validation_alias=AliasChoices('pos', 'indicative')
    )
    counterindicative: float = Field(
        default_factory=float, 
        validation_alias=AliasChoices('neg', 'counterindicative')
    )
    
    # Semantic aliases for clarity
    @property
    def pos(self) -> float:
        return self.indicative
    
    @property
    def neg(self) -> float:
        return self.counterindicative

    
    @classmethod
    def per_action_per_goal(cls, appraisal: 'FeatureEncoded', action: 'Action', goal: 'Goal', op: 'AgentOperators') -> Self:
        """
        Calculates Valence by generating a 5-dimensional combination of 
        ethics, affordance, belief, goal, and agreement poles.
        """
        poles = [('indicative', 1), ('counterindicative', -1)]
        
        pos_combined = []
        neg_combined = []

        # Iterate through all 32 combinations (2^5)
        for i, j, k, l, x in product(poles, repeat=5):
            i_name, _ = i
            j_name, _ = j
            k_name, k_sign = k
            l_name, l_sign = l
            x_name, x_sign = x
            
            # --- 1. FETCH THE VARIABLES ---
            eth_var = getattr(appraisal.ethics, i_name)
            aff_var = getattr(appraisal.affordance, j_name)
            bel_var = getattr(action.beliefs[goal.name], k_name)
            gol_var = getattr(goal.ambition, l_name)
            
            # --- 2. VALUE AGGREGATION ---
            val_agg = (eth_var.value |op.Val.fAND| 
                       aff_var.value |op.Val.fAND| 
                       bel_var.value |op.Val.fAND| 
                       gol_var.value)
            
            # --- 3. AGREEMENT AGGREGATION ---
            e_agr = getattr(eth_var.agreement, x_name)
            a_agr = getattr(aff_var.agreement, x_name)
            b_agr = getattr(bel_var.agreement, x_name)
            g_agr = getattr(gol_var.agreement, x_name)
            
            if x_sign == 1: 
                # Indicative (Agree) uses AND logic
                agr_agg = e_agr |op.Agr.fAND| a_agr |op.Agr.fAND| b_agr |op.Agr.fAND| g_agr
            else:           
                # Counterindicative (Disagree) uses OR logic
                agr_agg = e_agr |op.Agr.fOR| a_agr |op.Agr.fOR| b_agr |op.Agr.fOR| g_agr
                
            # --- 4. SIGN & COMBINED ---
            sign = k_sign * l_sign * x_sign
            combined = val_agg |op.Val.fAND| agr_agg
            
            if sign == 1:
                pos_combined.append(combined)
            else:
                neg_combined.append(combined)

        # --- 5. FINAL REDUCTION ---
        # Reduce lists using Valence OR. 0.0 is safe here because the lists are guaranteed to have 16 items each.
        valence_pos = reduce(lambda a, b: a |op.Val.fOR| b, pos_combined)
        valence_neg = reduce(lambda a, b: a |op.Val.fOR| b, neg_combined)
        return cls(pos=valence_pos, neg=valence_neg)

    
    @classmethod
    def per_goal(cls, appraisal: 'FeatureEncoded', actions: list['Action'], goal: 'Goal', op: 'AgentOperators') -> Self:
        combined = reduce(
            lambda a, b: a |op.Val.fOR| b,
            (cls.per_action_per_goal(appraisal, action, goal, op) for action in actions)
        )
        return cls(pos=combined.pos, neg=combined.neg)

    
    @classmethod
    def from_goals(cls, appraisal: 'FeatureEncoded', actions: list['Action'], goals: list['Goal'], op: 'AgentOperators') -> Self:
        combined = reduce(
            lambda a, b: a |op.Val.fOR| b,
            (cls.per_goal(appraisal, actions, goal, op) for goal in goals)
        )
        return cls(pos=combined.pos, neg=combined.neg)

    
    def __repr__(self) -> str:
        return f"Valence(positive={self.pos:.2f}, negative={self.neg:.2f})"
