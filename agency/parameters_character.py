from __future__ import annotations

import operator
from typing import Optional, Self

from pydantic import BaseModel, ConfigDict, Field

from .actors import Action, ActionTendency, Goal, NamedEntity
from .evaluation import FeatureEvaluation
from .features import FeatureAppraised, FeatureBase
from .fuzzy_logic import AgentOperators, FuzzyType
from .matrices import NamedMatrix
from .tversky import Similarity, TverskyParameters



class FeatureSatisfactionWeights(BaseModel):
    """How the Agent weighs IDT vs UI when picking a feature to focus on."""
    idt: float = Field(default=0.5, ge=0.0, le=1.0)
    ui: float = Field(default=0.5, ge=0.0, le=1.0)

    



    
class AgentParameters(BaseModel):
    """The permanent configuration/traits of the Agent."""
    model_config = ConfigDict(arbitrary_types_allowed=True)

    fuzzy_operators: FuzzyType = Field(default_factory=FuzzyType)

    similarity_measure_weights: TverskyParameters = Field(default_factory=TverskyParameters)
        
    ui_weight_matrix: NamedMatrix = Field(default_factory=NamedMatrix)

    engagement_weight_matrix: NamedMatrix = Field(default_factory=NamedMatrix)
    idt_weight: float = Field(default=0.5, ge=0.0, le=1.0,
                              description="Involvement-distance trade-off weight")
    
    feature_satisfaction_weights: FeatureSatisfactionWeights = Field(default_factory=FeatureSatisfactionWeights)



    @property
    def op(self) -> AgentOperators:
        """Exposes the dynamic Infix operators for this specific agent."""
        return AgentOperators(self.fuzzy_operators)
    

class Character(NamedEntity):
    features: list[FeatureBase] = Field(default_factory=list)
    action_tendencies: Optional[list[ActionTendency]] = Field(default=None)
    actions: Optional[list[Action]] = Field(default=None)
    goals: Optional[list[Goal]] = Field(default=None)

    parameters: Optional[AgentParameters] = Field(default=None)
    processes: list[Process] = Field(default_factory=list)
    self_evals: list[FeatureEvaluation] = Field(default_factory=list)

    
    @classmethod
    def create(cls, 
               name: str, 
               features: list['FeatureBase'], 
               self_appraisals: dict[str, 'FeatureAppraised'], 
               **kwargs) -> Self:
        """
        Factory method to instantiate a Character and automatically bind FeatureBase & FeatureAppraised.
        """
        self_evaluations = []
        
        actions = kwargs.get('actions', [])
        
        for feat in features:
            # Get the subjective lens for this feature (or a default if missing)
            appraisal = self_appraisals.get(feat.uid) or FeatureAppraised(name=f"appraisal_for_{feat.name}")
            
            # Bind them together into the Evaluation container!
            eval_obj = FeatureEvaluation(
                target_feature=feat,
                feature_appraisal=appraisal,
                possible_actions=actions  # Agent applies its capabilities to itself
            )
            self_evaluations.append(eval_obj)
            
        # 3. Instantiate and return the Character with the pre-built evaluations
        return cls(
            name=name,
            features=features,
            self_evals=self_evaluations,
            **kwargs
        )

    
    def evaluate_character(
        self, 
        target: 'Character', 
        target_appraisals: dict['str', 'FeatureAppraised'], 
        source_features: list['FeatureBase']
    ) -> None:
        #similarity = Similarity(similar=0.8, dissimilar=0.2) # to be coded
        # TODO: observed and to observe; extension for recursive evaluation.
        process = Process(target_agency=target)
        self.processes.append(process)
        process.evaluate_all(self, self.actions, self.goals, self.parameters, target_appraisals, source_features)

            
class Process(BaseModel):
    """Observing agency's overarching psychological model of another agency."""
    
    target_agency: Character = Field(description="Agency to be observed")
    similarity: Optional[Similarity] = Field(default=None) 
    feature_evals: list['FeatureEvaluation'] = Field(default_factory=list)

    @property
    def max_satisfaction_feature(self) -> str:
        return max(self.feature_evals, key=operator.attrgetter("feature_satisfaction")).target_feature.name

    @property
    def max_satisfaction_eval(self) -> FeatureEvaluation:
        return next(eval for eval in self.feature_evals if eval.target_feature.name==self.max_satisfaction_feature)
    
    @property
    def max_satisfaction_action(self) -> str:
        return self.max_satisfaction_eval.max_satisfaction_action

    
    def evaluate_similarity(self, observer: 'Character', target: 'Character', source_features: list['FeatureBase']) -> None:
        self.similarity = Similarity.evaluate_tversky(observer, target, observer.parameters.similarity_measure_weights, source_features)
        
      
    def evaluate_feature(self, feature_eval: 'FeatureEvaluation', possible_actions: list['Action'], goals: list['Goal'], params: 'AgentParameters') -> None:
        feature_eval.evaluate_feature(goals, self.similarity, params)

        
    def evaluate_satisfaction(self, params: 'AgentParameters') -> None:
        """Finds the feature yielding the highest Feature Satisfaction."""
        self.max_satisfaction_eval.evaluate_action_satisfaction(params)


    def evaluate_all(
        self, 
        observer: 'Character', 
        possible_actions: list['Action'], 
        goals: list['Goal'], 
        params: 'AgentParameters', 
        appraisals: dict[str, 'FeatureAppraised'], 
        source_features: list['FeatureBase']
    ) -> None:
        self.feature_evals = [
            FeatureEvaluation(
                target_feature=feature, 
                possible_actions=possible_actions, 
                feature_appraisal=appraisals[feature.uid]
            ) for feature in self.target_agency.features
        ]   # possible_actions to be further coded to extract from neo4j
        
                                        
        self.evaluate_similarity(observer, self.target_agency, source_features)
        for feature_eval in self.feature_evals:
            self.evaluate_feature(feature_eval, possible_actions, goals, params)
        self.evaluate_satisfaction(params)
            
        
