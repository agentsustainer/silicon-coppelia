from __future__ import annotations

from typing import Optional, Self

import portion as I
import numpy as np
from functools import reduce
from pydantic import AliasChoices, BaseModel, ConfigDict, Field, model_validator

from .polar import ActionBelief, BidimensionalUnipolar, GoalAmbition, VarWithAgreement
from .fuzzy_logic import AgentOperators, FuzzyOperatorType



class NamedEntity(BaseModel):
    """Shared metadata for graph entities."""
    model_config = ConfigDict(validate_assignment=True, arbitrary_types_allowed=True)
    
    uid: Optional[str] = Field(default=None, description="Optional stable graph id")
    name: str = Field(..., min_length=1)
    description: str = Field(default="")
    
    @classmethod
    def extract_base_props(cls, node) -> dict:
        """Helper to safely extract common base properties."""
        props = node._properties
        return {
            "name": props['name'],
            "description": props.get('description', '')
        }

    

    
# ==================== Goal System ====================

class Goal(NamedEntity):
    """Goal with agreement-tracked ambition - uses GoalAmbition bidirectional structure"""
    
    # Goal measures
    ambition: GoalAmbition = Field(
        default_factory=GoalAmbition,
        description="Goal ambition (desired vs undesired)"
    )

    utility_weight: float = Field(default=1.0, ge=0.0)
    
    # Convenience aliases
    @property
    def desired(self) -> VarWithAgreement:
        return self.ambition.desired
    
    @property
    def undesired(self) -> VarWithAgreement:
        return self.ambition.undesired

    def important(self, op: 'AgentOperators') -> VarWithAgreement:
        return self.ambition.important(op)
    
    @classmethod
    def from_neo4j(cls, node) -> Self:
        props = node._properties
        ambition = GoalAmbition(
                desired=props.get('desired', 0.0),
                desired_agree=props.get('agreeDesired', 1.0),
                desired_disagree=props.get('disagreeDesired', 0.0),
                undesired=props.get('undesired', 0.0),
                undesired_agree=props.get('agreeUndesired', 0.0),
                undesired_disagree=props.get('disagreeUndesired', 0.0)
        )
        return cls(**cls.extract_base_props(node), ambition=ambition)


# ==================== Utility ====================

class Utility(BidimensionalUnipolar[float]):
    indicative: float = Field(
        default=0.0, 
        validation_alias=AliasChoices('pos', 'indicative')
    )
    counterindicative: float = Field(
        default=0.0, 
        validation_alias=AliasChoices('neg', 'counterindicative')
    )

    @classmethod
    def per_action_per_goal(cls, action: 'Action', goal: 'Goal', op: 'AgentOperators') -> Self:
        """
        Calculates Expected Utility (EU) for a specific action against a specific goal.
        EU.pos = (Belief.ind * Goal.ind) fOR (Belief.cind * Goal.cind)
        EU.neg = (Belief.ind * Goal.cind) fOR (Belief.cind * Goal.ind)
        """
        # Guard clause in case the action doesn't map to this goal
        b = action.beliefs.get(goal.name)
        if not b:
            return cls(indicative=0.0, counterindicative=0.0)
            
        g = goal.ambition
        
        indc = (b.facilitate.value * g.desired.value) \
            |op.Util.fOR| (b.inhibit.value * g.undesired.value)
        
        cindc = (b.facilitate.value * g.undesired.value) \
            |op.Util.fOR| (b.inhibit.value * g.desired.value)
        
        return cls(indicative=indc, counterindicative=cindc)

    @classmethod
    def from_actions(cls, actions: list['Action'], goals: list['Goal'], op: 'AgentOperators') -> Self:
        combined: Self = reduce(
            lambda a, b: a |op.Util.fOR| b,
            (action.utilities.general_utility for action in actions)
        )
        return cls(**combined.model_dump())

    def __repr__(self) -> str:
        return f"Utility(pos={self.indicative:.2f}, neg={self.counterindicative:.2f})"

class ActionUtilityProfile(BaseModel):
    """Wraps expected utilities (per goal) and the aggregated general utility."""
    
    expected_utilities: dict[str, Utility] = Field(default_factory=dict)
    general_utility: Utility = Field(default_factory=lambda: Utility(indicative=0.0, counterindicative=0.0))

            
    
    
# ==================== Action System ====================

class ActionSatisfactionWeights(BaseModel):
    """The signed 4D parameters mapping to the 8D state vector."""
    engagement: BidimensionalUnipolar[float] = Field(default_factory=lambda: BidimensionalUnipolar(indicative=0.25, counterindicative=0.25))
    use_intentions: BidimensionalUnipolar[float] = Field(default_factory=lambda: BidimensionalUnipolar(indicative=0.25, counterindicative=0.25))


    @model_validator(mode='after')
    def validate_range(self) -> Self:
        """Overriding the BidimensionalUnipolar validator for range [-1, 1]"""
        atomic_items = (x for _, x in (vars(param).items() for _, param in vars(self).items()))

        if all(type(item) == float for item in atomic_items):
            if not(all(I.closed(-1.0, 1.0).contains(item) for item in atomic_items)):
                pass  # Could log warning
        return self
    

class ActionTendency(NamedEntity):
    satisfaction_weights: ActionSatisfactionWeights = Field(default_factory=ActionSatisfactionWeights)

    
    @model_validator(mode='after')
    def validate_weights_sum(self) -> Self:
        total = sum(param.abs_total for _, param in vars(self.satisfaction_weights).items())
        if total > 1.00:
            raise ValueError(f"Weights sum must be less than 1.0, got {total:.4f}")
        return self



    
    @classmethod
    def from_neo4j(cls, node) -> Self:
        props = node._properties
        return cls(
            name=props['name'],
            description=props.get('description', ''),
            action_satisfaction_weights = ActionSatisfactionWeights(
                engagament=BidimensionalUnipolar(props.get('satWeightInv', 0.25),
                                                 props.get('satWeightDist', 0.25)),
                use_intentions=BidimensionalUnipolar(props.get('satWeightUtilPos', 0.25),
                                                     props.get('satWeightUtilNeg', 0.25))
                )
            )

    
    
class Action(NamedEntity):
    """Action effect with agreement tracking - uses ActionBelief bidirectional structure"""

    # Action measures
    beliefs: dict[str, ActionBelief] = Field(
        default_factory=dict,
        description="list of belief about action's effect on each goal (facilitate vs inhibit)"
    )

    tendency: ActionTendency = Field(
        default_factory=ActionTendency,
        description="Action tendency")

    utilities: Optional[ActionUtilityProfile] = Field(default=None)

    
    def evaluate_action_utilities(self, goals: list['Goal'], op: 'AgentOperators') -> None:
        expected = dict((goal.name, Utility.per_action_per_goal(self, goal, op)) for goal in goals)
        weights = np.array([goal.utility_weight for goal in goals])
        (indc, cindc) = (np.average(np.array([getattr(expected[goal.name], x) for goal in goals]),
            weights=weights) for x in ("indicative", "counterindicative"))
        general = Utility(indicative=indc, counterindicative=cindc)
        self.utilities = ActionUtilityProfile(expected_utilities=expected, general_utility=general)
    
    # Convenience aliases
    #@property
    #def facilitate(self) -> dict[str, VarWithAgreement]:
    #    return map(lambda j: j.facilitate, self.belief)
    
    #@property
    #def inhibit(self) -> dict[str, VarWithAgreement]:
    #    return map(lambda j: j.inhibit, self.belief)

    
    @classmethod
    def from_neo4j_relationship(cls, relationship) -> Self:
        """Create from Neo4j HAS_EFFECT relationship"""
        belief = ActionBelief(
            indicative=VarWithAgreement(
                value=relationship.get('facilitate', 0.0),
                agree=relationship.get('agreeFacilitate', 1.0),
                disagree=relationship.get('disagreeFacilitate', 0.0)
            ),
            counterindicative=VarWithAgreement(
                value=relationship.get('inhibit', 0.0),
                agree=relationship.get('agreeInhibit', 1.0),
                disagree=relationship.get('disagreeInhibit', 0.0)
            )
        )
        return cls(belief=belief)

    
    @classmethod
    def from_neo4j(cls, node) -> Self:
        return cls(**cls.extract_base_props(node))
