from __future__ import annotations

from typing import Any, Callable, Optional, Self

import numpy as np
import re
from pydantic import BaseModel, ConfigDict, Field, field_serializer, model_validator

from .enums_dims import DimBase, DimPole
from .fuzzy_logic import extract_fuzzy_val


    
class DimensionMapper:
    """Parses dynamic Neo4j dimension strings into live object values."""
    
    # 1. Dynamically build the Regex from the Enums!
    # This automatically creates r'(util|val|aest|...)(pos|neg)?'
    _bases = '|'.join(e.value for e in DimBase)
    _poles = '|'.join(e.value for e in DimPole)
    PATTERN = re.compile(rf'({_bases})({_poles})?', re.IGNORECASE)

    # 2. Map the Enum directly to a lambda function that fetches the data.
    # No more if/elif blocks!
    BASE_RESOLVERS: dict[DimBase, Callable[['FeatureEvaluation', 'Similarity'], Any]] = {
        DimBase.UTILITY: lambda f, s: getattr(f, 'utility_resultant', None),
        DimBase.VALENCE: lambda f, s: getattr(f, 'valence', None),
        DimBase.AESTHETICS: lambda f, s: f.perceived_weights.aesthetics,
        DimBase.EPISTEMICS: lambda f, s: f.perceived_weights.epistemics,
        DimBase.AFFORDANCE: lambda f, s: f.perceived_weights.affordance,
        DimBase.ETHICS: lambda f, s: f.perceived_weights.ethics,
        
        # Safe traversal for Relevance (returns float directly)
        DimBase.RELEVANCE: lambda f, s: f.relevance.resultant.relevant if getattr(f, 'relevance', None) else None,
        DimBase.IRRELEVANCE: lambda f, s: f.relevance.resultant.irrelevant if getattr(f, 'relevance', None) else None,
        
        # Similarity directly from the Similarity object
        DimBase.SIMILAR: lambda f, s: s.similar,
        DimBase.DISSIMILAR: lambda f, s: s.dissimilar,
    }
    
    @classmethod
    def resolve_term(cls, dim_string: str, feature: 'FeatureEvaluation', similarity: 'Similarity') -> float:
        matches = cls.PATTERN.findall(dim_string)
        if not matches:
            return 0.0
            
        values_to_aggregate = []
        
        for base_str, pole_str in matches:
            try:
                # Convert string back to Enum to look it up in the dictionary
                base_enum = DimBase(base_str.lower())
                pole_enum = DimPole(pole_str.lower()) if pole_str else None
                
                # Execute the lambda function to get the base object or float
                obj = cls.BASE_RESOLVERS[base_enum](feature, similarity)
                
                if obj is None:
                    return 0.0

                # Determine the final value based on the pole
                if pole_enum == DimPole.POS:
                    val = getattr(obj, 'indicative', obj)
                elif pole_enum == DimPole.NEG:
                    val = getattr(obj, 'counterindicative', obj)
                else:
                    val = obj  # Fallback for rel, irr, sim, dis
                    
                values_to_aggregate.append(extract_fuzzy_val(val))
                
            except (ValueError, AttributeError):
                # ValueError: string wasn't in the Enum (should be caught by Regex anyway)
                # AttributeError: object hasn't been evaluated yet
                return 0.0
                
        return float(np.prod(values_to_aggregate)) if values_to_aggregate else 0.0

    @classmethod
    def build_state_vector(cls, col_order: list[str], feature: 'FeatureEvaluation', similarity: 'Similarity') -> np.ndarray:
        vec = [cls.resolve_term(dim, feature, similarity) for dim in col_order]
        return np.array(vec)


    
class NamedMatrix(BaseModel):
    """A Pydantic wrapper for a NumPy matrix that tracks dimension names."""
    model_config = ConfigDict(arbitrary_types_allowed=True)
    
    row_names: list[str]
    col_names: list[str]
    data: np.ndarray
    
    @model_validator(mode='after')
    def validate_shape(self) -> Self:
        """Ensures the NumPy array shape perfectly matches the name lists."""
        expected_shape = (len(self.row_names), len(self.col_names))
        if self.data.shape != expected_shape:
            raise ValueError(f"Shape mismatch! Expected {expected_shape}, got {self.data.shape}")
        return self

    @field_serializer('data')
    def serialize_ndarray(self, data: np.ndarray, _info) -> list:
        """Converts the NumPy array to a nested Python list for JSON serialization."""
        return data.tolist()

    def __matmul__(self, other: 'NamedMatrix') -> 'NamedMatrix':
        """
        Overloads the '@' operator! 
        Validates that the inner dimensions match by name and order before multiplying.
        """
        if self.col_names != other.row_names:
            raise ValueError(
                f"Matrix alignment error! \n"
                f"Left Cols: {self.col_names}\n"
                f"Right Rows: {other.row_names}"
            )
            
        # Perform standard linear algebra
        result_data = self.data @ other.data
        
        # Return a new NamedMatrix with the outer dimensions
        return NamedMatrix(
            row_names=self.row_names, 
            col_names=other.col_names, 
            data=result_data
        )

    @classmethod
    def build_weight_matrix(cls, dim_info: dict, relationships: list[dict]) -> 'NamedMatrix':
        """Builds the 2 x N Neo4j weight matrix."""
        col_order = dim_info['colOrder']
        row_order = dim_info['rowOrder'] # ['indicative', 'counter-indicative']
        
        matrix = np.zeros((len(row_order), len(col_order)))
        row_map = {name: idx for idx, name in enumerate(row_order)}
        col_map = {name: idx for idx, name in enumerate(col_order)}
        
        for rel in relationships:
            r_idx, c_idx = row_map.get(rel['row']), col_map.get(rel['col'])
            if r_idx is not None and c_idx is not None:
                matrix[r_idx, c_idx] = rel['value']
                
        return cls(row_names=row_order, col_names=col_order, data=matrix)

    @classmethod
    def build_state_vector(cls, row_order: list[str], feature: 'FeatureEvaluation', similarity: 'Similarity') -> 'NamedMatrix':
        """
        Builds the N x 1 state vector.
        Notice that row_order here corresponds to the col_order of the weight matrix!
        """
        # Fetch the 1D list of floats using your mapper
        vec_1d = DimensionMapper.build_state_vector(row_order, feature, similarity)
        
        # Reshape into a 2D column vector: N rows, 1 column
        vec_2d = vec_1d.reshape(-1, 1) 
        
        return cls(
            row_names=row_order, 
            col_names=["state"], # The dummy element
            data=vec_2d
        )