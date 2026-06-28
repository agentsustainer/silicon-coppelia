from __future__ import annotations

from typing import Optional, Self

import portion as I
from pydantic import BaseModel, Field, field_serializer, field_validator, model_validator

from .actors import Action, NamedEntity
from .polar import BidimensionalUnipolar, FeatureEncoded, VarWithAgreement
from .tversky import TverskyFeatureWeight, TverskySimilarityProfile, TverskySimilarityProfileSet



class FeatureBase(NamedEntity):
    """Feature with refactored agreement structure"""
    uid: str = Field(description="feature ID")
    interval: I.Interval = Field(default_factory=I.empty, description="feature range interval")

    possible_actions: list['Action'] = Field(default_factory=list, exclude=True)
    
    parent_feature: Optional[FeatureBase] = Field(default=None, description="Parent feature")
    
    @property
    def component_names(self) -> list[str]:
        return self.name.split("|")
    
    @property
    def possible_action_names(self) -> list[str]:
        return [i.name for i in self.possible_actions]

    @property
    def interval_length(self) -> float:
        return self.interval.upper - self.interval.lower if self.interval else 0
    
        
    def is_root(self) -> bool:
        """Check if this feature is a root (no parent)"""
        return self.parent_feature is None

    
    @field_validator('interval')
    @classmethod
    def validate_interval(cls, v):
        """Ensure interval is valid"""
        if v is None:
            return I.empty()
        return v

    @field_serializer('interval')
    def serialize_interval(self, interval: I.Interval, _info) -> str:
        """Converts the portion.Interval into a mathematical string for JSON serialization."""
        return str(interval)


    @classmethod
    def from_neo4j(cls, node) -> Self:
        """Create FeatureBase from a Neo4j node (geometry only; appraisals live in FeatureAppraised)."""
        props = node._properties
        min_val = props.get('minVal', '')
        max_val = props.get('maxVal', '')
        interval = (
            I.closed(min_val, max_val)
            if isinstance(min_val, (int, float)) and isinstance(max_val, (int, float))
            else I.empty()
        )
        uid = props.get('uid') or props.get('id') or props['name']
        return cls(
            uid=str(uid),
            name=props['name'],
            description=props.get('description', ''),
            interval=interval,
        )



class FeatureAppraised(BaseModel):
    """Feature with pre-processed appraised entities"""
    
    name: str = Field(default="", description="Optional label (e.g. self-appraisal hub)")
    feature_weight: float = Field(default=1.0, ge=0.0, le=1.0, description="Feature weight")
    appraisal_weights: FeatureEncoded[VarWithAgreement] = Field(default_factory=FeatureEncoded)
    similarity_weights: TverskyFeatureWeight = Field(default_factory=TverskyFeatureWeight)

    @property
    def perceived_weights(self) -> 'FeatureEncoded':
        return self.feature_weight * self.appraisal_weights

    

      
    
    def similarity_atomic_feature_profile(self, feature: 'FeatureBase', source_features: list['FeatureBase']) -> 'TverskySimilarityProfileSet':
        """
        The Composite Pattern: 
        If it has sub-features, it asks them for their profiles.
        If it is atomic, it just returns its own profile.
        """
  
        
        ######## To be coded: source_features dynamically acquired from neo4j ##########


        def similarity_feature_profile(feature: 'FeatureBase') -> 'TverskySimilarityProfile':
            """Projects the feature into the 1+8D mathematical set."""
            def make_interval(val: float) -> 'I.Interval':
                return I.closed(0.0, val)
        
            intervals = FeatureEncoded[I.Interval](
                ethics=BidimensionalUnipolar[I.Interval](
                    indicative=make_interval(self.appraisal_weights.ethics.indicative.value),
                    counterindicative=make_interval(self.appraisal_weights.ethics.counterindicative.value)),
                affordance=BidimensionalUnipolar[I.Interval](
                    indicative=make_interval(self.appraisal_weights.affordance.indicative.value),
                    counterindicative=make_interval(self.appraisal_weights.affordance.counterindicative.value)),
                aesthetics=BidimensionalUnipolar[I.Interval](
                    indicative=make_interval(self.appraisal_weights.aesthetics.indicative.value),
                    counterindicative=make_interval(self.appraisal_weights.aesthetics.counterindicative.value)),
                epistemics=BidimensionalUnipolar[I.Interval](
                indicative=make_interval(self.appraisal_weights.epistemics.indicative.value),
                    counterindicative=make_interval(self.appraisal_weights.epistemics.counterindicative.value))
            )
        
            orig_len = feature.interval_length if feature.interval else 1.0
            parent_uid = feature.parent_feature.uid if feature.parent_feature else None
        
            return TverskySimilarityProfile(
                feature_name=feature.name,
                feature_uid=feature.uid,
                parent_uid=parent_uid,
                interval=feature.interval,
                appraisals=intervals,
                ref_interval_length=feature.interval_length,
                weights=self.similarity_weights
            )
        
        primary_similarity_profile = similarity_feature_profile(feature)
        
        if len(feature.component_names) > 1:
            # Composite feature: Gather profiles of the atomic features
            profile_obj = TverskySimilarityProfileSet(
                profiles={feature.uid: similarity_feature_profile(feature).model_copy()
                          for feature in source_features
                          if feature.name in feature.component_names})
            # Clone the composite feature appraisal to the atomic and rescale weights
            for uid, profile in profile_obj.profiles.items():
                profile.appraisals = primary_similarity_profile.appraisals
                
                #### Add code of rescaling weights ######
                
                
            return profile_obj
        else:
            # It is an atomic feature, return itself
            return TverskySimilarityProfileSet(profiles={feature.uid: primary_similarity_profile})

    
    @model_validator(mode='after')
    def validate_range(self) -> Self:
        """Ensure valid range [0, 1]"""
        if not I.closed(0,1).contains(self.feature_weight):
                pass  # Could log warning
        return self
