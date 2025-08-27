
import sys
import os

# Add project root to the path
sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), '..')))

import asyncio
import pytest
import pytest_asyncio
from typing import Generator

from sqlalchemy.ext.asyncio import create_async_engine, AsyncSession
from sqlalchemy.orm import sessionmaker

from main import app, get_db
from database import Base

# --- CONFIGURACIÓN DE LA BASE DE DATOS DE PRUEBA ---
# Usamos una base de datos SQLite en memoria para los tests
TEST_DATABASE_URL = "sqlite+aiosqlite:///:memory:"

engine = create_async_engine(TEST_DATABASE_URL, echo=True)
TestingSessionLocal = sessionmaker(
    autocommit=False,
    autoflush=False,
    bind=engine,
    class_=AsyncSession
)

# --- FIXTURES DE PYTEST ---

@pytest.fixture(scope="session")
def event_loop(request) -> Generator:
    """Crea una instancia del event loop para toda la sesión de tests."""
    loop = asyncio.get_event_loop_policy().new_event_loop()
    yield loop
    loop.close()

@pytest_asyncio.fixture(scope="function")
async def db_session() -> AsyncSession:
    """
    Fixture para crear y limpiar la base de datos para cada test.
    """
    async with engine.begin() as conn:
        # Creamos todas las tablas
        await conn.run_sync(Base.metadata.create_all)

    async with TestingSessionLocal() as session:
        yield session

    async with engine.begin() as conn:
        # Eliminamos todas las tablas
        await conn.run_sync(Base.metadata.drop_all)


@pytest_asyncio.fixture(scope="function")
async def test_client(db_session: AsyncSession):
    """
    Fixture que crea un cliente de test y sobrescribe la dependencia get_db.
    """
    
    async def override_get_db():
        yield db_session

    app.dependency_overrides[get_db] = override_get_db
    
    from httpx import AsyncClient
    async with AsyncClient(app=app, base_url="http://test") as client:
        yield client

@pytest_asyncio.fixture(scope="function")
async def test_user_token(test_client: "AsyncClient"):
    """
    Fixture that creates a user, logs them in, and returns the auth token.
    """
    user_data = {"email": "test@example.com", "password": "testpassword"}
    await test_client.post("/api/users/", json=user_data)
    
    login_data = {"username": user_data["email"], "password": user_data["password"]}
    response = await test_client.post("/api/token", data=login_data)
    return response.json()["access_token"]
