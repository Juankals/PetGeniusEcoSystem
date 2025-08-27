from pydantic import BaseModel
from typing import List, Optional
from datetime import datetime

# ===================================================================
# SCHEMAS for BREED ASSOCIATION
# ===================================================================

class BreedBase(BaseModel):
    name: str
    species: str

class BreedCreate(BreedBase):
    pass

class Breed(BreedBase):
    id: int

    class Config:
        from_attributes = True

class PetBreedAssociationBase(BaseModel):
    breed_id: int
    percentage: int

class PetBreedAssociationCreate(PetBreedAssociationBase):
    pass

class PetBreedAssociation(PetBreedAssociationBase):
    breed: Breed

    class Config:
        from_attributes = True


# ===================================================================
# SCHEMAS for PETS
# ===================================================================

from pydantic import BaseModel
from typing import List, Optional

class PetBase(BaseModel):
    name: str
    species: str
    age: Optional[int] = None
    owner: str

class PetCreate(PetBase):
    pass

class Pet(PetBase):
    id: int

    class Config:
        orm_mode = True

class AssistantQuery(BaseModel):
    prompt: str

class AssistantResponse(BaseModel):
    text: str

# New schema for detailed breed information
class BreedDetail(BaseModel):
    id: int
    name: str
    species: str
    description: Optional[str] = None
    temperament: Optional[str] = None
    size: Optional[str] = None
    lifespan: Optional[str] = None
    health_issues: Optional[str] = None
    grooming_needs: Optional[str] = None
    exercise_needs: Optional[str] = None

    class Config:
        orm_mode = True

# Updated BreedIdentificationResponse
class BreedIdentificationResponse(BaseModel):
    is_mixed: bool
    identified_breeds: List[BreedDetail] = [] # For pure or suggested mixed
    message: str # General message or mixed breed specific message
    confidence: Optional[float] = None # Confidence for primary identification

# New schema for mixed breed info request
class MixedBreedInfoRequest(BaseModel):
    breed_names: List[str]
    species: str # e.g., 'Dog', 'Cat'

# New schema for mixed breed info response
class MixedBreedInfoResponse(BaseModel):
    combined_info: str
    positive_message: str


# ===================================================================
# SCHEMAS for USERS
# ===================================================================

class UserBase(BaseModel):
    email: str

class UserCreate(UserBase):
    password: str

class UserUpdate(UserBase):
    email: Optional[str] = None
    password: Optional[str] = None

class User(UserBase):
    id: int
    pets: List[Pet] = []

    class Config:
        from_attributes = True

# ===================================================================
# SCHEMAS for TOKENS
# ===================================================================

class Token(BaseModel):
    access_token: str
    token_type: str

class TokenData(BaseModel):
    email: Optional[str] = None

# ===================================================================
# SCHEMAS for TERMS ACCEPTANCE
# ===================================================================

class TermsAcceptanceBase(BaseModel):
    document_name: str

class TermsAcceptanceCreate(TermsAcceptanceBase):
    pass

class TermsAcceptance(TermsAcceptanceBase):
    id: int
    owner_id: int
    accepted_at: datetime
    ip_address: str

    class Config:
        from_attributes = True

# ===================================================================
# SCHEMAS for ASSISTANT
# ===================================================================

class AssistantQuery(BaseModel):
    query: str

class AssistantResponse(BaseModel):
    response: str
