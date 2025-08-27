from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base
from sqlalchemy.orm import Session

# 1. Definimos la URL de la base de datos
DATABASE_URL = "sqlite:///./petgenius.db"

# 2. Creamos el motor de la base de datos
engine = create_engine(DATABASE_URL, echo=True, connect_args={"check_same_thread": False})

# 3. Creamos una clase para las sesiones (las conversaciones con la BD)
SessionLocal = sessionmaker(
    autocommit=False,
    autoflush=False,
    bind=engine
)

# 4. Creamos una Base para nuestros modelos de tabla (la plantilla)
Base = declarative_base()

# 5. Dependency to get the DB session in each request
def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()