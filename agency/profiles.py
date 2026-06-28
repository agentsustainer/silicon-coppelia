from __future__ import annotations

from typing import Optional, Self

from pydantic import BaseModel, ConfigDict, Field

from .matrices import NamedMatrix
from .polar import BidimensionalUnipolar



class MatrixDrivenProfile(BaseModel):
    """
    A comprehensive profile that tracks the full linear algebra lifecycle:
    Weights Matrix @ State Vector = Bidimensional Value.
    """
    model_config = ConfigDict(arbitrary_types_allowed=True)
    
    col_order: list[str] = Field(description="The dimension order of the state vector")
    row_order: list[str] = Field(description="The output poles (indicative/counterindicative)")
    
    weight_matrix: NamedMatrix = Field(description="The Agent's configured 2xN weights")
    state_vector: NamedMatrix = Field(description="The Feature's evaluated Nx1 state")

    value: BidimensionalUnipolar[float] = Field(description="The resulting 2x1 evaluated dimension")

    
    @classmethod
    def evaluate(cls, 
                 weight_matrix: 'NamedMatrix', 
                 feature: 'FeatureEvaluation', 
                 similarity: 'Similarity',
                 **kwargs) -> Self:
        """Constructs the profile by evaluating the state and performing the matrix product."""
        
        # 1. Build State Vector dynamically using the mapper
        state_vector = NamedMatrix.build_state_vector(
            row_order=weight_matrix.col_names, 
            feature=feature, 
            similarity=similarity
        )
        
        # 2. Calculate Matrix Product safely via the overloaded '@' operator
        result_matrix = weight_matrix @ state_vector
        
        # 3. Extract the final Bidimensional Unipolar result
        result_value = BidimensionalUnipolar[float](
            indicative=float(result_matrix.data[0, 0]),
            counterindicative=float(result_matrix.data[1, 0])
        )
        
        # 4. Construct the wrapper
        return cls(
            col_order=weight_matrix.col_names,
            row_order=weight_matrix.row_names,
            weight_matrix=weight_matrix,
            state_vector=state_vector,
            value=result_value,
            **kwargs
        )


    
class UseIntentions(MatrixDrivenProfile):
    """
    Represents the agent's intention to use or avoid a feature.
    Evaluated via [2x10 UseIntention Weights] @ [10x1 Feature State Vector].
    """
    
    # Semantic aliases for clean access in your main script
    @property
    def pos(self) -> float:
        return self.value.indicative
        
    @property
    def neg(self) -> float:
        return self.value.counterindicative

    
    def __repr__(self) -> str:
        return f"UseIntention(pos={self.pos:.4f}, neg={self.neg:.4f})"


class Engagement(MatrixDrivenProfile):
    """
    Represents the agent's cognitive engagement with a feature.
    Evaluated via [2x26 Engagement Weights] @ [26x1 Feature State Vector].
    """
    
    @property
    def involvement(self) -> float:
        return self.value.indicative
        
    @property
    def distance(self) -> float:
        return self.value.counterindicative

    idt: Optional[float] = Field(default=None)


    def __repr__(self) -> str:
        idt_s = f"{self.idt:.4f}" if self.idt is not None else "None"
        return f"Engagement(involvement={self.involvement:.4f}, distance={self.distance:.4f}, idt={idt_s})"
    
    
