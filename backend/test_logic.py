from sqlalchemy.orm import Session
from database import SessionLocal, Base, engine
import crud
import schemas
import models

def test_database_logic():
    """
    Un script para verificar la lógica de la base de datos de forma aislada.
    Crea un usuario, razas, y una mascota con asociaciones de raza.
    Luego, recupera la mascota y verifica que los datos son correctos.
    """
    # Inicializar la base de datos
    Base.metadata.drop_all(bind=engine)
    Base.metadata.create_all(bind=engine)

    db: Session = SessionLocal()

    try:
        print("--- Iniciando prueba de lógica ---")

        # 1. Crear un usuario
        print("1. Creando usuario...")
        user_schema = schemas.UserCreate(email="test@example.com", password="password123")
        db_user = crud.create_user(db, user=user_schema)
        assert db_user.email == "test@example.com"
        print(f"   Usuario creado con ID: {db_user.id}")

        # 2. Crear razas
        print("2. Creando razas...")
        breed1_schema = schemas.BreedCreate(name="Labrador Retriever", species="Dog")
        breed2_schema = schemas.BreedCreate(name="Golden Retriever", species="Dog")
        db_breed1 = crud.create_breed(db, breed=breed1_schema)
        db_breed2 = crud.create_breed(db, breed=breed2_schema)
        assert db_breed1.name == "Labrador Retriever"
        assert db_breed2.name == "Golden Retriever"
        print(f"   Razas creadas con IDs: {db_breed1.id}, {db_breed2.id}")

        # 3. Crear una mascota con asociaciones de raza
        print("3. Creando mascota con razas...")
        pet_schema = schemas.PetCreate(
            name="Buddy",
            species="Dog",
            age=5,
            photo_url_frontal="http://example.com/buddy_frontal.jpg",
            photo_url_profile="http://example.com/buddy_profile.jpg",
            breeds=[
                schemas.PetBreedAssociationCreate(breed_id=db_breed1.id, percentage=75),
                schemas.PetBreedAssociationCreate(breed_id=db_breed2.id, percentage=25),
            ]
        )
        db_pet = crud.create_pet(db, pet=pet_schema, owner_id=db_user.id)
        assert db_pet.name == "Buddy"
        assert len(db_pet.breed_associations) == 2
        print(f"   Mascota creada con ID: {db_pet.id}")

        # 4. Recuperar y verificar la mascota
        print("4. Verificando la mascota creada...")
        retrieved_pet = crud.get_pet(db, pet_id=db_pet.id)
        assert retrieved_pet is not None
        assert retrieved_pet.name == "Buddy"
        assert retrieved_pet.owner_id == db_user.id
        assert len(retrieved_pet.breed_associations) == 2
        
        percentages = {assoc.breed.name: assoc.percentage for assoc in retrieved_pet.breed_associations}
        assert percentages["Labrador Retriever"] == 75
        assert percentages["Golden Retriever"] == 25
        
        print("   Verificación completada. Los datos son correctos.")
        print("\n--- ¡Prueba de lógica exitosa! ---")

    except Exception as e:
        print(f"\n--- ¡La prueba de lógica falló!---")
        print(f"Error: {e}")
    finally:
        db.close()

if __name__ == "__main__":
    test_database_logic()