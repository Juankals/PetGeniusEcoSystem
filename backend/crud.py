from sqlalchemy.orm import Session, selectinload
from passlib.context import CryptContext
from typing import Optional

import models
import schemas

# --- Password Hashing Setup ---
pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")

# ===================================================================
# CRUD for USERS
# ===================================================================

def get_user(db: Session, user_id: int):
    return db.query(models.User).options(selectinload(models.User.pets)).filter(models.User.id == user_id).first()

def get_user_by_email(db: Session, email: str):
    return db.query(models.User).options(selectinload(models.User.pets)).filter(models.User.email == email).first()

def get_users(db: Session, skip: int = 0, limit: int = 100):
    return db.query(models.User).options(selectinload(models.User.pets)).offset(skip).limit(limit).all()

def create_user(db: Session, user: schemas.UserCreate):
    hashed_password = pwd_context.hash(user.password)
    db_user = models.User(email=user.email, hashed_password=hashed_password)
    db.add(db_user)
    db.commit()
    db.refresh(db_user)
    return db_user

def authenticate_user(db: Session, email: str, password: str) -> models.User | None:
    user = get_user_by_email(db, email=email)
    if not user or not pwd_context.verify(password, user.hashed_password):
        return None
    return user

def update_user(db: Session, user: models.User, user_update: schemas.UserUpdate) -> models.User:
    update_data = user_update.model_dump(exclude_unset=True)
    if "password" in update_data:
        user.hashed_password = pwd_context.hash(update_data["password"])
    if "email" in update_data:
        user.email = update_data["email"]
    db.add(user)
    db.commit()
    db.refresh(user)
    return user

# ===================================================================
# CRUD for PETS
# ===================================================================

def get_pet(db: Session, pet_id: int):
    return db.query(models.Pet).options(
        selectinload(models.Pet.breed_associations).selectinload(models.PetBreedAssociation.breed)
    ).filter(models.Pet.id == pet_id).first()

def get_pets(db: Session, skip: int = 0, limit: int = 100):
    return db.query(models.Pet).options(
        selectinload(models.Pet.breed_associations).selectinload(models.PetBreedAssociation.breed)
    ).offset(skip).limit(limit).all()

def get_pets_by_owner(db: Session, owner_id: int, skip: int = 0, limit: int = 100):
    return db.query(models.Pet).options(
        selectinload(models.Pet.breed_associations).selectinload(models.PetBreedAssociation.breed)
    ).filter(models.Pet.owner_id == owner_id).offset(skip).limit(limit).all()

def create_pet(db: Session, pet: schemas.PetCreate, owner_id: int):
    pet_data = pet.model_dump()
    breed_associations_data = pet_data.pop('breeds', [])
    db_pet = models.Pet(**pet_data, owner_id=owner_id)
    
    for assoc_data in breed_associations_data:
        db_assoc = models.PetBreedAssociation(
            breed_id=assoc_data['breed_id'],
            percentage=assoc_data['percentage']
        )
        db_pet.breed_associations.append(db_assoc)
        
    db.add(db_pet)
    db.commit()
    db.refresh(db_pet)
    return db_pet

def create_terms_acceptance(db: Session, user_id: int, document_name: str, ip_address: str):
    db_terms_acceptance = models.TermsAcceptance(
        owner_id=user_id,
        document_name=document_name,
        ip_address=ip_address
    )
    db.add(db_terms_acceptance)
    db.commit()
    db.refresh(db_terms_acceptance)
    return db_terms_acceptance

def update_pet(db: Session, pet_id: int, pet_update: schemas.PetCreate):
    db_pet = get_pet(db, pet_id=pet_id)
    if not db_pet:
        return None

    update_data = pet_update.model_dump(exclude_unset=True)
    breed_associations_data = update_data.pop('breeds', None)

    for key, value in update_data.items():
        setattr(db_pet, key, value)

    if breed_associations_data is not None:
        for assoc in db_pet.breed_associations:
            db.delete(assoc)
        db.commit()

        for assoc_data in breed_associations_data:
            db_assoc = models.PetBreedAssociation(
                pet_id=db_pet.id,
                breed_id=assoc_data['breed_id'],
                percentage=assoc_data['percentage']
            )
            db.add(db_assoc)
        db.commit()

    db.refresh(db_pet)
    return db_pet

def delete_pet(db: Session, pet_id: int):
    db_pet = get_pet(db, pet_id=pet_id)
    if db_pet:
        db.delete(db_pet)
        db.commit()
    return db_pet

# ===================================================================
# CRUD for BREEDS
# ===================================================================

def get_breed(db: Session, breed_id: int):
    return db.query(models.Breed).filter(models.Breed.id == breed_id).first()

def get_breed_by_name(db: Session, name: str, species: str):
    return db.query(models.Breed).filter(models.Breed.name == name, models.Breed.species == species).first()

def get_breeds(db: Session, species: Optional[str] = None, skip: int = 0, limit: int = 100):
    query = db.query(models.Breed)
    if species:
        query = query.filter(models.Breed.species == species)
    return query.offset(skip).limit(limit).all()

def create_breed(db: Session, breed: schemas.BreedCreate):
    db_breed = models.Breed(**breed.model_dump())
    db.add(db_breed)
    db.commit()
    db.refresh(db_breed)
    return db_breed
