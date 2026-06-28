from __future__ import annotations

from typing import Any, Generic, Optional, Self, TypeVar, Union

import portion as I
import numpy as np
from pydantic import (
    AliasChoices,
    BaseModel,
    ConfigDict,
    Field,
    model_validator,
)

from .enums_dims import AppraisalDimension
from .fuzzy_logic import AgentOperators, FuzzyEvaluator, FuzzyOperatorType



T = TypeVar('T', bound=Union[float, 'VarWithAgreement', 'I.Interval'])


# ==================== Bidirectional Unipolar Base Class ====================

class MultidimensionalUnipolar(BaseModel, Generic[T]):
    """
    Base class for multidirectional unipolar dimensions with labeled poles.
    
    The generic type T can be:
    - float: For simple dimensions (e.g., Relevance)
    - VarWithAgreement: For dimensions with epistemic uncertainty (e.g., GoalAmbition, ActionBelief)
    - portion.Interval
    """
    model_config = ConfigDict(validate_assignment=True, arbitrary_types_allowed=True, extra='allow')
    

    @property
    def dimensions(self) -> list[str]:
        """Dynamically returns the names of all dimension keys."""
        # 1. Fetch statically defined fields (e.g., 'indicative' from subclasses)
        static_dims = list(self.model_fields.keys())
        # 2. Fetch dynamically injected runtime fields
        dynamic_dims = list(self.model_extra.keys()) if self.model_extra else []
        return static_dims + dynamic_dims
    
    @property
    def average(self) -> Optional[float]:
        """Calculates the average of the two poles if they are simple floats."""
        if isinstance(self.indicative, (float, int)) and isinstance(self.counterindicative, (float, int)):
            return float(np.average([self.indicative, self.counterindicative]))
        return None


    @property
    def abs_total(self) -> Optional[float]:
        """Calculates the average of the two poles if they are simple floats."""
        if isinstance(self.indicative, (float, int)) and isinstance(self.counterindicative, (float, int)):
            return abs(self.indicative) + abs(self.counterindicative)
        return None

    
    def aggregate_and(self, other: Self, val_op: 'FuzzyOperatorType', agr_op: 'FuzzyOperatorType') -> Self:
        new_indc = FuzzyEvaluator.f_and(self.indicative, other.indicative, val_op, agr_op)
        new_cindc = FuzzyEvaluator.f_and(self.counterindicative, other.counterindicative, val_op, agr_op)
        return self.__class__(indicative=new_indc, counterindicative=new_cindc)

    def aggregate_or(self, other: Self, val_op: 'FuzzyOperatorType', agr_op: 'FuzzyOperatorType') -> Self:
        new_indc = FuzzyEvaluator.f_or(self.indicative, other.indicative, val_op, agr_op)
        new_cindc = FuzzyEvaluator.f_or(self.counterindicative, other.counterindicative, val_op, agr_op)
        return self.__class__(indicative=new_indc, counterindicative=new_cindc)

    
    @model_validator(mode='before')
    @classmethod
    def pack_flat_kwargs(cls, data: Any) -> Any:
        """
        Catches flat arguments (like 'facilitate_agree') and packs them 
        into the nested dictionary structure Pydantic expects.
        """
        if not isinstance(data, dict):
            return data

        processed = data.copy()

        # Find all keys that look like 'prefix_agree' or 'prefix_disagree'
        for key in list(processed.keys()):
            if key.endswith('_agree') or key.endswith('_disagree'):
                # Extract the prefix (e.g., 'facilitate' from 'facilitate_agree')
                prefix, suffix = key.rsplit('_', 1)
                
                # Ensure the prefix exists as a dictionary so we can nest the agreement
                if prefix not in processed:
                    processed[prefix] = {}
                elif not isinstance(processed[prefix], dict):
                    processed[prefix] = {'value': processed[prefix]}
                
                if 'agreement' not in processed[prefix]:
                    processed[prefix]['agreement'] = {}
                
                # Move the flat value into the nested dictionary
                processed[prefix]['agreement'][suffix] = processed.pop(key)

        return processed

    
    @model_validator(mode='after')
    def validate_same_type(self) -> Self:
        """Ensure same indicative & counterindicative type"""
        if type(self.indicative) != type(self.counterindicative):
            pass  # Could log warning
        return self

    @model_validator(mode='after')
    def validate_range(self) -> Self:
        """Ensure valid range [0, 1]"""
        if type(self.indicative) == float and type(self.counterindicative) == float:
            if not(I.closed(0.0, 1.0).contains(self.indicative) and I.closed(0.0, 1.0).contains(self.counterindicative)):
                pass  # Could log warning
        return self

    
    @classmethod
    def create_dynamic(cls, dimensions: list[str], **kwargs) -> Self:
        """
        Explicit Factory: Allows you to formally mandate the strings
        required for instantiation to ensure safety when building dynamic vectors.
        """
        for d in dimensions:
            if d not in kwargs:
                raise ValueError(f"Missing required dynamic dimension: '{d}'")
        return cls(**kwargs)

#    @classmethod
#    def create(cls, 
#               indc_value: float = 1.0,
#               indc_agree: Optional[float] = None,
#               indc_disagree: Optional[float] = None,
#               cindc_value: float = 1.0,
#               cindc_agree: Optional[float] = None,
#               cindc_disagree: Optional[float] = None) -> Self:
#        """
#        Intelligent constructor that checks the subclass's generic type annotation 
#        and validates/builds the correct pole objects accordingly.
#        """
#        # 1. Retrieve the bound type of T for the current subclass
#        target_type = cls.model_fields['indicative'].annotation
#        
#        # 2. Count provided agreement args
#        agreement_args = [indc_agree, indc_disagree, cindc_agree, cindc_disagree]
#        provided_agreements = sum(1 for arg in agreement_args if arg is not None)
        
#        # 3. Handle Float subclasses
#        if target_type is float:
#            if provided_agreements > 0:
#                warnings.warn(
#                    f"{cls.__name__} expects 'float' poles. Expected 0 agreement arguments, "
#                    f"but got {provided_agreements}. Ignoring agreement values.",
#                    UserWarning
#                )
#            return cls(indicative=indc_value, counterindicative=cindc_value)
#            
#        # 4. Handle VarWithAgreement subclasses
#        elif target_type is VarWithAgreement:
#            if provided_agreements < 4:
#                warnings.warn(
#                    f"{cls.__name__} expects 'VarWithAgreement' poles. Expected 4 agreement arguments, "
#                    f"but got {provided_agreements}. Filling missing values with defaults (agree=1.0, disagree=0.0).",
#                    UserWarning
#                )
#            return cls(
#                indicative=VarWithAgreement.create(
#                    value=indc_value, 
#                    agree=1.0 if indc_agree is None else indc_agree, 
#                    disagree=0.0 if indc_disagree is None else indc_disagree
#                ),
#                counterindicative=VarWithAgreement.create(
#                    value=cindc_value, 
#                    agree=1.0 if cindc_agree is None else cindc_agree, 
#                    disagree=0.0 if cindc_disagree is None else cindc_disagree
#                )
#            )
#            
#        # 5. Fallback in case the generic base class is instantiated directly without a concrete type
#        else:
#            raise TypeError(f"Unsupported generic type bound for {cls.__name__}: {target_type}")
    


class BidimensionalUnipolar(MultidimensionalUnipolar[T]):
    indicative: T = Field(
        ...,
        description="Indicative pole of the bidirectional dimension"
    )
    counterindicative: T = Field(
        ...,
        description="Counterindicative pole of the bidirectional dimension"
    )


# ==================== Agreement (Agreement/Disagreement) ====================

class Agreement(BidimensionalUnipolar[float]):
    """
    Represents epistemic confidence with agreement (indicative) and disagreement (counterindicative).
    
    This is a specialized BidimensionalUnipolar where both poles are simple floats.
    """

    indicative: float = Field(
        default=1.0, ge=0.0, le=1.0,
        validation_alias=AliasChoices('agree', 'indicative')
    )
    counterindicative: float = Field(
        default=0.0, ge=0.0, le=1.0,
        validation_alias=AliasChoices('disagree', 'counterindicative')
    )
    
    ## Semantic aliases for clarity
    @property
    def agree(self) -> float:
        return self.indicative
    
    @property
    def disagree(self) -> float:
        return self.counterindicative

    def aggregate_and(self, other: Self,
                      val_op: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX,
                      agr_op: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX) -> Self:
        new_agree = FuzzyEvaluator.f_and(self.agree, other.agree, val_op, agr_op)
        new_disagree = FuzzyEvaluator.f_or(self.disagree, other.disagree, val_op, agr_op)
        return self.__class__(indicative=new_agree, counterindicative=new_disagree)

    def aggregate_or(self, other: Self,
                     val_op: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX,
                     agr_op: 'FuzzyOperatorType' = FuzzyOperatorType.MIN_MAX) -> Self:
        new_agree = FuzzyEvaluator.f_or(self.agree, other.agree, val_op, agr_op)
        new_disagree = FuzzyEvaluator.f_and(self.disagree, other.disagree, val_op, agr_op)
        return self.__class__(indicative=new_agree, counterindicative=new_disagree)
    
    def __repr__(self) -> str:
        return f"Agreement(agree={self.agree:.2f}, disagree={self.disagree:.2f})"


# ==================== Variable with Agreement ====================

class VarWithAgreement(BaseModel):
    """
    Represents a value with associated epistemic confidence (agreement/disagreement).
    
    This is the fundamental unit that combines a value with agreement tracking.
    """
    model_config = ConfigDict(validate_assignment=True)
    
    value: float = Field(default=1.0, ge=0.0, le=1.0, description="Variable value")
    agreement: Agreement = Field(
        default_factory=Agreement,
        description="Epistemic agreement (agreement/disagreement)"
    )
    
    # Convenience accessors for backward compatibility
    @property
    def agree(self) -> float:
        return self.agreement.agree
    
    @property
    def disagree(self) -> float:
        return self.agreement.disagree

    def aggregate_and(self, other: Self,
                      val_op: 'FuzzyOperatorType',
                      agr_op: 'FuzzyOperatorType') -> Self:
        new_val = FuzzyEvaluator.f_and(self.value, other.value, val_op, agr_op)
        new_agreement = self.agreement.aggregate_and(other.agreement, agr_op, agr_op)
        return self.__class__(value=new_val, agreement=new_agreement)

    def aggregate_or(self, other: Self,
                     val_op: 'FuzzyOperatorType',
                     agr_op: 'FuzzyOperatorType') -> Self:
        new_val = FuzzyEvaluator.f_or(self.value, other.value, val_op, agr_op)
        new_agreement = self.agreement.aggregate_or(other.agreement, agr_op, agr_op)
        return self.__class__(value=new_val, agreement=new_agreement)
    
    def __repr__(self) -> str:
        return f"VarWithAgreement(value={self.value:.2f}, agree={self.agree:.2f}, disagree={self.disagree:.2f})"



# ==================== Specialized Bidirectional Classes ====================

class GoalAmbition(BidimensionalUnipolar[VarWithAgreement]):
    """
    Represents goal ambition with desired (indicative) and undesired (counterindicative) poles.
    
    Used in Goal to track how much a goal is desired vs undesired, with epistemic confidence.
    """

    # Explicitly re-declare fields with concrete type
    indicative: VarWithAgreement = Field(
        default_factory=VarWithAgreement, 
        validation_alias=AliasChoices('desired', 'indicative')
    )
    counterindicative: VarWithAgreement = Field(
        default_factory=VarWithAgreement, 
        validation_alias=AliasChoices('undesired', 'counterindicative')
    )
    
    # Semantic aliases for clarity
    @property
    def desired(self) -> VarWithAgreement:
        return self.indicative
    
    @property
    def undesired(self) -> VarWithAgreement:
        return self.counterindicative

    # For relevance evaluation
    def important(self, op: 'AgentOperators') -> VarWithAgreement:
        return self.desired |op.Rel.fOR| self.undesired
    
    def __repr__(self) -> str:
        return f"GoalAmbition(desired={self.desired.value:.2f}, undesired={self.undesired.value:.2f})"


class ActionBelief(BidimensionalUnipolar[VarWithAgreement]):
    """
    Represents action belief with facilitate (indicative) and inhibit (counterindicative) poles.
    
    Used in Action to track how much an action facilitates vs inhibits a goal, with epistemic confidence.
    """

    indicative: VarWithAgreement = Field(
        default_factory=VarWithAgreement, 
        validation_alias=AliasChoices('facilitate', 'indicative')
    )
    counterindicative: VarWithAgreement = Field(
        default_factory=VarWithAgreement, 
        validation_alias=AliasChoices('inhibit', 'counterindicative')
    )
    
    # Semantic aliases for clarity
    @property
    def facilitate(self) -> VarWithAgreement:
        return self.indicative
    
    @property
    def inhibit(self) -> VarWithAgreement:
        return self.counterindicative

    # For relevance evaluation
    def affect(self, op: 'AgentOperators') -> VarWithAgreement:
        return self.facilitate |op.Rel.fOR| self.inhibit
    
    def __repr__(self) -> str:
        return f"ActionBelief(facilitate={self.facilitate.value:.2f}, inhibit={self.inhibit.value:.2f})"


class FeatureEncoded(BaseModel, Generic[T]):
    """Properties with agreement tracking"""
    model_config = ConfigDict(validate_assignment=True, arbitrary_types_allowed=True)
    
    ethics: BidimensionalUnipolar[T] = Field(
        default_factory=BidimensionalUnipolar,
        description="Ethics appraisal (Good vs Bad)"
    )
    
    affordance: BidimensionalUnipolar[T] = Field(
        default_factory=BidimensionalUnipolar,
        description="Affordance appraisal (Aid vs Obstacle)"
    )
    
    aesthetics: BidimensionalUnipolar[T] = Field(
        default_factory=BidimensionalUnipolar,
        description="Aesthetics appraisal (Beautiful vs Ugly)"
    )
    
    epistemics: BidimensionalUnipolar[T] = Field(
        default_factory=BidimensionalUnipolar,
        description="Epistemics appraisal (Realistic vs Unrealistic)"
    )

    def get_dimension(self, dimension: 'AppraisalDimension') -> BidimensionalUnipolar[VarWithAgreement]:
        """Dynamically fetch a dimension using the Enum."""
        return getattr(self, dimension.value)

    def __mul__(self, scalar: float) -> Self:
        """
        Allows multiplying the appraisal by a scalar: new_appraisal = appraisal * 0.5.
        Scales the 'value' of both poles, but leaves 'agreement' intact
        """
        if not isinstance(scalar, (int, float)):
            return NotImplemented

        obj_copy = self.model_copy(deep=True)
        for dim in (obj_copy.ethics, obj_copy.affordance, obj_copy.aesthetics, obj_copy.epistemics):
            dim.indicative.value *= scalar
            dim.counterindicative.value *= scalar
        return obj_copy

    def __rmul__(self, scalar: float) -> Self:
        """Allows reverse multiplication: 0.5 * appraisal"""
        return self.__mul__(scalar)
    
#    @classmethod
#    def create(cls, appraisals_dict: Optional[dict[Union[AppraisalDimension, str], Any]] = None) -> Self:
#        """
#        Create a FeatureEncoded from a nested dictionary.
#        Applies default values for any missing dimensions, poles, or epistemic values.
#        
#        Expected structure:
#        {
#            AppraisalDimension.ETHICS: {
#                'indicative': {'value': 1.0, 'agree': 1.0, 'disagree': 0.0},
#                'counterindicative': {'value': 1.0, 'agree': 1.0, 'disagree': 0.0}
#            }, ...
#        }
#        """
#        appraisals_dict = appraisals_dict or {}
#        
#        # Helper to cleanly parse a single pole's dictionary with defaults
#        def parse_pole(pole_data: dict) -> VarWithAgreement:
#            return VarWithAgreement(
#                value=pole_data.get('value', 1.0),
#                agree=pole_data.get('agree', 1.0),
#                disagree=pole_data.get('disagree', 0.0)
#            )
#
#        processed_dimensions = {}
#        
#        for dim in AppraisalDimension:
#            # Allow the user to pass either the Enum object or its string value as the key
#            dim_data = appraisals_dict.get(dim, appraisals_dict.get(dim.value, {}))
#            
#            # Build the bidirectional variable, explicitly passing the typed VarWithAgreement objects
#            processed_dimensions[dim.value] = BidimensionalUnipolar(
#                indicative=parse_pole(dim_data.get('indicative', {})),
#                counterindicative=parse_pole(dim_data.get('counterindicative', {}))
#            )
#        return cls(**processed_dimensions)

    
    @classmethod
    def from_neo4j(cls, props: dict) -> Self:
        """
        Builds the complete FeatureEncoded object directly from a Neo4j properties dictionary.
        """
        # Helper function to extract a single dimension's 6 values
        def parse_dim(prefix: str) -> BidimensionalUnipolar[VarWithAgreement]:
            # e.g., if prefix is 'eth', looks for 'ethPos', 'agreeEthPos', etc.
            cap_prefix = prefix.capitalize() if len(prefix) > 3 else prefix

            return BidimensionalUnipolar(
                indicative=VarWithAgreement(
                    value=props.get(f'{prefix}Pos', 1.0),
                    agreement=Agreement(
                        agree=props.get(f'agree{cap_prefix}Pos', 1.0),
                        disagree=props.get(f'disagree{cap_prefix}Pos', 0.0),
                    ),
                ),
                counterindicative=VarWithAgreement(
                    value=props.get(f'{prefix}Neg', 1.0),
                    agreement=Agreement(
                        agree=props.get(f'agree{cap_prefix}Neg', 1.0),
                        disagree=props.get(f'disagree{cap_prefix}Neg', 0.0),
                    ),
                ),
            )

        return cls(
            ethics=parse_dim('eth'),
            affordance=parse_dim('aff'),
            aesthetics=parse_dim('aest'),
            epistemics=parse_dim('ep'),
        )
