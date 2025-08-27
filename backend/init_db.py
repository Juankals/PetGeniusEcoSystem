from database import Base, engine
from models import User, Pet, Breed, PetBreedAssociation, TermsAcceptance

def main():
    print("Creando tablas en la base de datos...")
    # Borramos y creamos las tablas para empezar de cero
    Base.metadata.drop_all(bind=engine)
    Base.metadata.create_all(bind=engine)
    print("Tablas creadas con éxito.")

if __name__ == "__main__":
    main()
