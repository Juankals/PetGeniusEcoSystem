from sqlalchemy import Boolean, Column, ForeignKey, Integer, String, DateTime
from sqlalchemy.orm import relationship
from datetime import datetime
from database import Base

class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    email = Column(String, unique=True, index=True)
    hashed_password = Column(String)

    pets = relationship("Pet", back_populates="owner")
    terms_acceptances = relationship("TermsAcceptance", back_populates="owner")

class PetBreedAssociation(Base):
    __tablename__ = 'pet_breed_association'
    pet_id = Column(ForeignKey('pets.id'), primary_key=True)
    breed_id = Column(ForeignKey('breeds.id'), primary_key=True)
    percentage = Column(Integer, nullable=False)

    pet = relationship("Pet", back_populates="breed_associations")
    breed = relationship("Breed")

class Pet(Base):
    __tablename__ = "pets"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String, index=True)
    species = Column(String)
    age = Column(Integer)
    photo_url_frontal = Column(String, nullable=True)
    photo_url_profile = Column(String, nullable=True)
    owner_id = Column(Integer, ForeignKey("users.id"))

    owner = relationship("User", back_populates="pets")

class TermsAcceptance(Base):
    __tablename__ = "terms_acceptances"

    id = Column(Integer, primary_key=True, index=True)
    owner_id = Column(Integer, ForeignKey("users.id"))
    document_name = Column(String, index=True)
    accepted_at = Column(DateTime, default=datetime.utcnow)
    ip_address = Column(String)

    owner = relationship("User", back_populates="terms_acceptances")
    breed_associations = relationship("PetBreedAssociation", back_populates="pet")

class Breed(Base):
    __tablename__ = "breeds"

    id = Column(Integer, primary_key=True, index=True)
    name = Column(String, unique=True, index=True)
    species = Column(String, index=True) # e.g., 'Dog', 'Cat'
