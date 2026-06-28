from __future__ import annotations

import operator
from typing import Optional

from pydantic import BaseModel, Field

from .actors import Action, Goal, NamedEntity, Utility
from .appraisal import Relevance, RelevanceProfile, Valence
from .features import FeatureAppraised, FeatureBase
from .matrices import NamedMatrix
from .profiles import Engagement, UseIntentions
from .tversky import Similarity



class ActionSatisfaction(NamedEntity):
    value: float = Field(description="8D inner product satisfaction score")


    
class FeatureEvaluation(BaseModel):
    """Observing agency's subjective evaluation of a single feature belonging to another agency."""
    
    target_feature: FeatureBase = Field(
        default_factory=FeatureBase,
        description="The name of Bob's feature being evaluated")
    
    possible_actions: list['Action'] = Field(default_factory=list)

    feature_appraisal: FeatureAppraised = Field(default_factory=FeatureAppraised)
    
    relevance: Optional[RelevanceProfile] = Field(default=None)
    valence: Optional[Valence] = Field(default=None)
    utility_resultant: Optional[Utility] = Field(default=None)
    use_intentions: Optional[UseIntentions] = Field(default=None)
    engagement: Optional[Engagement] = Field(default=None)

    feature_satisfaction: Optional[float] = Field(default=None)
    action_satisfactions: list[ActionSatisfaction] = Field(default_factory=list)
    max_satisfaction_action: Optional[str] = Field(default=None, description="Name of the best action")

   
    def evaluate_relevance(self, goals: list['Goal'], params: 'AgentParameters') -> None:
        rel_from_goals = Relevance.from_goals(self.possible_actions, goals, params.op)
        rel_from_appraisal = Relevance.from_appraisal(self.feature_appraisal.appraisal_weights, params.op)
        rel_resultant = rel_from_goals |params.op.Rel.fOR| rel_from_appraisal
        self.relevance = RelevanceProfile(
            from_goals=rel_from_goals,
            from_appraisal=rel_from_appraisal,
            resultant=rel_resultant
        )

        
    def evaluate_valence(self, goals: list['Goal'], params: 'AgentParameters') -> None:
        self.valence = Valence.from_goals(self.feature_appraisal.perceived_weights, self.possible_actions, goals, params.op)

        
    def evaluate_utility(self, goals: list['Goal'], params: 'AgentParameters') -> None:
        for action in self.possible_actions:
            action.evaluate_action_utilities(goals, params.op)
        self.utility_resultant = Utility.from_actions(self.possible_actions, goals, params.op)

        
    def evaluate_use_intentions(self, weight_matrix: 'NamedMatrix', similarity: 'Similarity') -> None:
        """Evaluates and stores the full UseIntention profile."""
        self.use_intentions = UseIntentions.evaluate(weight_matrix=weight_matrix,
                                                     feature=self,
                                                     similarity=similarity)

        
    def evaluate_engagement(self, weight_matrix: 'NamedMatrix', similarity: 'Similarity', params: 'AgentParameters') -> None:
        """Evaluates and stores the full UseIntention profile."""
        engagement = Engagement.evaluate(weight_matrix=weight_matrix,
                                         feature=self,
                                         similarity=similarity)
        weight = params.idt_weight
        inv = engagement.involvement
        dist = engagement.distance
        engagement.idt = (weight * (inv |params.op.Eng.fOR| dist)) + \
            ((1.0 - weight) * engagement.value.average)
        self.engagement = engagement

        
    def evaluate_feature_satisfaction(self, params: 'AgentParameters') -> None:
        """Evaluates both Feature Satisfaction and Action Satisfactions."""
        
        # 1. Feature Satisfaction (IDT & UI Average)
        weights = params.feature_satisfaction_weights
        ui_avg = self.use_intentions.value.average or 0.0 # Fallback to 0.0 if None
        
        self.feature_satisfaction = (weights.idt * self.engagement.idt) + (weights.ui * ui_avg)
        

    def evaluate_action_satisfaction(self, params: 'AgentParameters') -> None:
        # Action Satisfactions (The piecewise 8D mapped inner product)s
        def apply_weight(w: float, x: float) -> tuple:
            """Translates the signed parameter into the 8D affirmative/negated logic."""
            return (max(w, 0.0) * x) + (max(-w, 0.0) * (1.0 - x))

        for action in self.possible_actions:
            aw = action.tendency.satisfaction_weights
            
            # Execute the 8D inner product
            val = sum(
                apply_weight(w, operator.attrgetter(f"{param_name}.value.{attr_name}")(self))
                for param_name, param in aw  # e.g., 'engagement', BidimensionalUnipolar(...)
                for attr_name, w in param    # e.g., 'indicative', 0.25
            )
            
            self.action_satisfactions.append(ActionSatisfaction(
                name=action.name, value=val))
            
        self.max_satisfaction_action = max(self.action_satisfactions, key=operator.attrgetter("value")).name
        

    def evaluate_feature(self, goals: list['Goal'], similarity: 'Similarity', params: 'AgentParameters') -> None:
        """Master orchestrator for the Feature's cognitive pipeline."""
        # 1. Base Appraisals
        self.evaluate_relevance(goals, params)
        self.evaluate_valence(goals, params)
        self.evaluate_utility(goals, params)
        
        # 2. Matrix Appraisals (Dependent on Step 1)
        self.evaluate_use_intentions(
            weight_matrix=params.ui_weight_matrix, similarity=similarity
        )
        self.evaluate_engagement(
            weight_matrix=params.engagement_weight_matrix, similarity=similarity, params=params
        )
        self.evaluate_feature_satisfaction(params)
