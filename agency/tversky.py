from __future__ import annotations

from functools import reduce
import operator
from typing import Optional, Self

import numpy as np
import portion as I
from pydantic import AliasChoices, BaseModel, ConfigDict, Field

from .enums_dims import AppraisalDimension
from .polar import BidimensionalUnipolar, FeatureEncoded



class TverskyCoefficients(BidimensionalUnipolar[float]):
    """
    Specialized bidimensional class for Tversky set differences.
    Maps indicative to self_other (A minus B) and counterindicative to other_self (B minus A).
    """
    
    indicative: float = Field(
        default=1.0, 
        validation_alias=AliasChoices('indicative', 'self_other', 'alpha'),
        serialization_alias='self_other'
    )
    counterindicative: float = Field(
        default=1.0, 
        validation_alias=AliasChoices('counterindicative', 'other_self', 'beta'),
        serialization_alias='other_self'
    )
    
    @property
    def self_other(self) -> float:
        return self.indicative

    @property
    def other_self(self) -> float:
        return self.counterindicative


    
class TverskyFeatureWeight(BaseModel):
    """Weights and parameters for the Tversky set similarity measure."""
    feature_similarity_weight: float = Field(default=1.0)
    appraisal_similarity_weight: FeatureEncoded[float] = Field(default_factory=FeatureEncoded)

    

class TverskyParameters(BaseModel):    
    # The 4 parameters for the Tversky Index
    tversky_coeff_similarity: TverskyCoefficients = Field(
        default_factory=lambda: TverskyCoefficients(self_other=1.0, other_self=1.0))
    tversky_coeff_dissimilarity: TverskyCoefficients = Field(
        default_factory=lambda: TverskyCoefficients(self_other=1.0, other_self=1.0))

def interval_length(interval: 'I.Interval') -> float:
    return float(interval.upper - interval.lower) if not interval.empty else 0.0
  
    
class TverskySimilarityProfile(BaseModel):
    # Match sc_260319.py: allow portion types; ignore unknown kwargs (e.g. legacy parent_id) like older Pydantic.
    model_config = ConfigDict(arbitrary_types_allowed=True, extra="ignore")
    
    feature_name: str = Field()
    feature_uid: str = Field()
    parent_uid: Optional[str] = None
    interval: Optional[I.Interval] = Field(default=None)
    appraisals: FeatureEncoded[I.Interval] = Field(default_factory=FeatureEncoded[I.Interval])
    weights: TverskyFeatureWeight = Field(default_factory=TverskyFeatureWeight)
    ref_interval_length: Optional[float] = Field(default=None)
    
    @classmethod
    def _apply_op(cls, a: Self, b: Self, op_func) -> Optional[Self]:
        """Helper to apply dimension-wise set operations using portion's & and - operators."""
        
        # Dimension 1: Feature equivalence (same atomic / composite uid)
        is_equiv = False
        new_interval = None
        
        if a.feature_uid == b.feature_uid:
            is_equiv = True
            new_interval = op_func(a.interval, b.interval) if a.interval and b.interval else None

        if not is_equiv:
            return None # Disjoint in Dimension 1

        # Dimensions 2-9: Appraisal Intervals
        def run_op(inv_a: I.Interval, inv_b: I.Interval) -> I.Interval:
            return op_func(inv_a, inv_b)
            
        new_appraisals = FeatureEncoded[I.Interval](
            ethics=BidimensionalUnipolar[I.Interval](
                indicative=run_op(a.appraisals.ethics.indicative, b.appraisals.ethics.indicative),
                counterindicative=run_op(a.appraisals.ethics.counterindicative, b.appraisals.ethics.counterindicative)
            ),
            affordance=BidimensionalUnipolar[I.Interval](
                indicative=run_op(a.appraisals.affordance.indicative, b.appraisals.affordance.indicative),
                counterindicative=run_op(a.appraisals.affordance.counterindicative, b.appraisals.affordance.counterindicative)
            ),
            aesthetics=BidimensionalUnipolar[I.Interval](
                indicative=run_op(a.appraisals.aesthetics.indicative, b.appraisals.aesthetics.indicative),
                counterindicative=run_op(a.appraisals.aesthetics.counterindicative, b.appraisals.aesthetics.counterindicative)
            ),
            epistemics=BidimensionalUnipolar[I.Interval](
                indicative=run_op(a.appraisals.epistemics.indicative, b.appraisals.epistemics.indicative),
                counterindicative=run_op(a.appraisals.epistemics.counterindicative, b.appraisals.epistemics.counterindicative)
            )
        )
        
        return cls(
            feature_name=f"{a.feature_name}_op_{b.feature_name}",
            feature_uid=a.feature_uid,
            parent_id=a.parent_uid,
            interval=new_interval,
            appraisals=new_appraisals,
            ref_interval_length=a.ref_interval_length,
            weights=a.weights
        )

    
    def intersect(self, other: Self) -> Optional[Self]:
        # Pass the portion intersection operator (&)
        return self._apply_op(self, other, operator.and_)

    def union(self, other: Self) -> Optional[Self]:
        # Pass the portion intersection operator (&)
        return self._apply_op(self, other, operator.or_)

    
    def relative_complement(self, other: Self) -> Optional[Self]:
        # Pass the portion subtraction operator (-)
        return self._apply_op(self, other, operator.sub)

    

class TverskySimilarityProfileSet(BaseModel):
    """Manages the flattened union of atomic features for an agent."""
    profiles: dict[str, 'TverskySimilarityProfile'] = Field(default_factory=dict)
    
    @classmethod
    def from_features(cls, feature_evals: list['FeatureEvaluation'], source_features: list['FeatureBase']) -> Self:
        """Flattens composite features and extracts profiles."""
        
        ### Source features to be coded (from neo4j)

        if not feature_evals:
            return cls(profiles={}) 

        return reduce(operator.or_, (fe.feature_appraisal.similarity_atomic_feature_profile(fe.target_feature, source_features) for fe in feature_evals))


    def __and__(self, other: Self) -> Self:
        """Executes A ∩ B: Returns a new set containing the intersected profiles."""
        def create_generator():
            for p_a in self.profiles.values():
                match_b = other.profiles.get(p_a.feature_uid)
                if match_b:
                    intersected = p_a.intersect(match_b)
                    yield intersected.feature_uid, intersected if intersected else None
                    
        return self.__class__(profiles=dict(create_generator()))


    def __or__(self, other: Self) -> Self:
        """Executes A ∪ B: Returns a new set containing the union profiles."""
        def create_generator():
            for p_a in self.profiles.values():
                match_b = other.profiles.get(p_a.feature_uid)
                if match_b:
                    union = p_a.union(match_b)
                    yield union.feature_uid, union if union else None
                else:
                    # Disjoint: the entire profile remains
                    yield p_a.feature_uid, p_a
                    
        return self.__class__(profiles=dict(create_generator()))

    
    def __sub__(self, other: Self) -> Self:
        """Relative complement (A minus B): returns a new set of profiles."""
        def create_generator():
            for p_a in self.profiles.values():
                match_b = other.profiles.get(p_a.feature_uid)
                if match_b:
                    a_minus_b = p_a.relative_complement(match_b)
                    yield a_minus_b.feature_uid, a_minus_b if a_minus_b else None
                else:
                    # Disjoint: the entire profile remains
                    yield p_a.feature_uid, p_a
                
        return self.__class__(profiles=dict(create_generator()))


    def append(self, profile: 'TverskySimilarityProfile') -> None:
        self.profiles[profile.feature_uid] = profile

    @property
    def membership(self) -> float:
        """Calculates the total measure μ(S) across all features in the set."""
        total_membership = 0.0
        
        for p in self.profiles.values():
            # μ_Ω (Dimension 1) ?
            if not p.interval: 
                # Crisp feature match (no interval defined)
                ratio = 1.0
            elif not p.interval.empty:
                ratio = interval_length(p.interval) / p.ref_interval_length if p.ref_interval_length > 0 else 0.0
            else: 
                # Empty interval match
                ratio = 0.0

            feature_membership = p.weights.feature_similarity_weight * ratio
            
            # Σ μ_D (Dimensions 2-9)
            appraisal_membership = np.dot(
                np.array([operator.attrgetter(f"{dim.value}.{pole}")(p.weights.appraisal_similarity_weight) for dim in AppraisalDimension for pole in ("indicative", "counterindicative")]),
                np.array([interval_length(operator.attrgetter(f"{dim.value}.{pole}")(p.appraisals)) for dim in AppraisalDimension for pole in ("indicative", "counterindicative")])
            )
            total_membership += (feature_membership * appraisal_membership)
        return total_membership


    
class Similarity(BidimensionalUnipolar[float]):
    indicative: float = Field(
        default=0.0, 
        validation_alias=AliasChoices('similar', 'indicative')
    )
    counterindicative: float = Field(
        default=0.0, 
        validation_alias=AliasChoices('dissimilar', 'counterindicative')
    )

    @property
    def similar(self) -> float:
        return self.indicative

    @property
    def dissimilar(self) -> float:
        return self.counterindicative


    @classmethod
    def evaluate_tversky(cls, observer: 'Character', target: 'Character', params: 'TverskyParameters', source_features: list['FeatureBase']) -> Self:
        """Executes the 1+8D Tversky similarity comparison and returns the data object."""
        
        target_feature_evals = next(process.feature_evals for process in observer.processes if process.target_agency == target)
        
        set_A = TverskySimilarityProfileSet.from_features(observer.self_evals, source_features)
        set_B = TverskySimilarityProfileSet.from_features(target_feature_evals, source_features)
        
        intersect_profiles = set_A & set_B
        a_minus_b_profiles = set_A - set_B
        b_minus_a_profiles = set_B - set_A
        
        mbs_intersect = intersect_profiles.membership
        mbs_a_minus_b = a_minus_b_profiles.membership
        mbs_b_minus_a = b_minus_a_profiles.membership
        
        sim_coeff = params.tversky_coeff_similarity
        dis_coeff = params.tversky_coeff_dissimilarity

        # Apply Tversky Index
        denom_sim = mbs_intersect + (sim_coeff.self_other * mbs_a_minus_b) + (sim_coeff.other_self * mbs_b_minus_a)
        sim_val = (mbs_intersect / denom_sim) if denom_sim > 0 else 0.0
        
        denom_dis = mbs_intersect + (dis_coeff.self_other * mbs_a_minus_b) + (dis_coeff.other_self * mbs_b_minus_a)
        dis_numerator = (dis_coeff.self_other * mbs_a_minus_b) + (dis_coeff.other_self * mbs_b_minus_a)
        dis_val = (dis_numerator / denom_dis) if denom_dis > 0 else 0.0
        
