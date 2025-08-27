import pytest
from httpx import AsyncClient

# Mark all tests in this file as async
pytestmark = pytest.mark.asyncio


async def test_create_user(test_client: AsyncClient):
    """Test user creation."""
    user_data = {"email": "test@example.com", "password": "s3cr3t"}
    response = await test_client.post("/api/users/", json=user_data)
    assert response.status_code == 200
    data = response.json()
    assert data["email"] == user_data["email"]
    assert "id" in data
    assert "hashed_password" not in data  # Ensure password is not returned

async def test_create_duplicate_user(test_client: AsyncClient):
    """Test that creating a user with a duplicate email fails."""
    user_data = {"email": "duplicate@example.com", "password": "s3cr3t"}
    # Create the user for the first time
    response1 = await test_client.post("/api/users/", json=user_data)
    assert response1.status_code == 200

    # Try to create it again
    response2 = await test_client.post("/api/users/", json=user_data)
    assert response2.status_code == 400
    assert response2.json()["detail"] == "Email already registered"

async def test_read_user(test_client: AsyncClient):
    """Test reading a single user."""
    user_data = {"email": "fetchme@example.com", "password": "s3cr3t"}
    create_response = await test_client.post("/api/users/", json=user_data)
    user_id = create_response.json()["id"]

    read_response = await test_client.get(f"/api/users/{user_id}")
    assert read_response.status_code == 200
    data = read_response.json()
    assert data["id"] == user_id
    assert data["email"] == user_data["email"]

async def test_read_users(test_client: AsyncClient, test_user_token: str):
    """Test reading multiple users (requires auth)."""
    # This endpoint now requires authentication. We create a user via fixture,
    # and we can create another one here.
    await test_client.post("/api/users/", json={"email": "user2@example.com", "password": "pw2"})

    headers = {"Authorization": f"Bearer {test_user_token}"}
    response = await test_client.get("/api/users/", headers=headers)
    assert response.status_code == 200
    data = response.json()
    # The response should contain the user from the fixture and the one created here
    assert len(data) >= 2


async def test_read_users_me(test_client: AsyncClient, test_user_token: str):
    """Test the /api/users/me endpoint."""
    headers = {"Authorization": f"Bearer {test_user_token}"}
    response = await test_client.get("/api/users/me", headers=headers)
    assert response.status_code == 200
    data = response.json()
    assert data["email"] == "test@example.com"


async def test_create_pet(test_client: AsyncClient, test_user_token: str):
    """Test creating a pet for the authenticated user."""
    headers = {"Authorization": f"Bearer {test_user_token}"}
    pet_data = {"name": "Fido", "species": "Dog", "age": 3}
    response = await test_client.post("/api/pets/", json=pet_data, headers=headers)
    assert response.status_code == 200
    data = response.json()
    assert data["name"] == "Fido"

    # Check the pet was correctly assigned to the user
    me_response = await test_client.get("/api/users/me", headers=headers)
    user_data = me_response.json()
    assert data["owner_id"] == user_data["id"]


async def test_update_user_me(test_client: AsyncClient, test_user_token: str):
    """Test updating the current user's profile (email)."""
    headers = {"Authorization": f"Bearer {test_user_token}"}
    update_data = {"email": "newemail@example.com"}
    
    response = await test_client.put("/api/users/me", json=update_data, headers=headers)
    assert response.status_code == 200
    data = response.json()
    assert data["email"] == "newemail@example.com"

    # The old token is now invalid. Log in again to get a new one.
    login_data = {"username": "newemail@example.com", "password": "testpassword"}
    login_response = await test_client.post("/api/token", data=login_data)
    assert login_response.status_code == 200
    new_token = login_response.json()["access_token"]
    new_headers = {"Authorization": f"Bearer {new_token}"}

    # Verify the change is persisted by fetching the user again with the new token
    me_response = await test_client.get("/api/users/me", headers=new_headers)
    assert me_response.status_code == 200
    assert me_response.json()["email"] == "newemail@example.com"


async def test_update_user_me_duplicate_email(test_client: AsyncClient, test_user_token: str):
    """Test that updating a user's email to one that is already taken fails."""
    # Create a second user
    await test_client.post("/api/users/", json={"email": "existing@example.com", "password": "pw2"})

    # Try to update the first user (from the fixture) to the second user's email
    headers = {"Authorization": f"Bearer {test_user_token}"}
    update_data = {"email": "existing@example.com"}
    response = await test_client.put("/api/users/me", json=update_data, headers=headers)
    assert response.status_code == 400
    assert response.json()["detail"] == "Email already registered"
