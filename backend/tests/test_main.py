import pytest
from httpx import AsyncClient

# Mark all tests in this file as async
pytestmark = pytest.mark.asyncio


async def test_read_own_pets_empty(test_client: AsyncClient, test_user_token: str):
    """Test reading pets for a user who has none."""
    headers = {"Authorization": f"Bearer {test_user_token}"}
    response = await test_client.get("/api/pets/", headers=headers)
    assert response.status_code == 200
    assert response.json() == []


async def test_get_nonexistent_pet(test_client: AsyncClient, test_user_token: str):
    """Test fetching a pet that doesn't exist, which should be a 404."""
    headers = {"Authorization": f"Bearer {test_user_token}"}
    response = await test_client.get("/api/pets/9999", headers=headers)
    assert response.status_code == 404


async def test_create_and_update_pet(test_client: AsyncClient, test_user_token: str):
    """Test creating a pet and then updating it."""
    headers = {"Authorization": f"Bearer {test_user_token}"}
    
    # Create a pet
    pet_data = {"name": "Whiskers", "species": "Cat", "age": 2}
    create_response = await test_client.post("/api/pets/", json=pet_data, headers=headers)
    assert create_response.status_code == 200
    created_pet = create_response.json()
    created_pet_id = created_pet["id"]

    # Now, update it
    update_data = {"name": "Whiskers Jr.", "species": "Cat", "age": 3}
    update_response = await test_client.put(f"/api/pets/{created_pet_id}", json=update_data, headers=headers)
    assert update_response.status_code == 200
    data = update_response.json()
    assert data["name"] == "Whiskers Jr."
    assert data["age"] == 3
    assert data["id"] == created_pet_id


async def test_create_and_delete_pet(test_client: AsyncClient, test_user_token: str):
    """Test creating a pet and then deleting it."""
    headers = {"Authorization": f"Bearer {test_user_token}"}

    # Create a pet
    pet_data = {"name": "To-be-deleted", "species": "Hamster", "age": 1}
    create_response = await test_client.post("/api/pets/", json=pet_data, headers=headers)
    assert create_response.status_code == 200
    created_pet_id = create_response.json()["id"]

    # Delete it
    delete_response = await test_client.delete(f"/api/pets/{created_pet_id}", headers=headers)
    assert delete_response.status_code == 200

    # Verify it's gone
    get_response = await test_client.get(f"/api/pets/{created_pet_id}", headers=headers)
    assert get_response.status_code == 404


async def test_pet_access_permissions(test_client: AsyncClient):
    """Test that a user cannot access or modify another user's pets."""
    # 1. Create User A and their token
    user_a_data = {"email": "user_a@example.com", "password": "password_a"}
    await test_client.post("/api/users/", json=user_a_data)
    login_a_resp = await test_client.post("/api/token", data={"username": "user_a@example.com", "password": "password_a"})
    token_a = login_a_resp.json()["access_token"]
    headers_a = {"Authorization": f"Bearer {token_a}"}

    # 2. Create User B and their token
    user_b_data = {"email": "user_b@example.com", "password": "password_b"}
    await test_client.post("/api/users/", json=user_b_data)
    login_b_resp = await test_client.post("/api/token", data={"username": "user_b@example.com", "password": "password_b"})
    token_b = login_b_resp.json()["access_token"]
    headers_b = {"Authorization": f"Bearer {token_b}"}

    # 3. User A creates a pet
    pet_data = {"name": "User A's Pet", "species": "Dog", "age": 5}
    create_resp = await test_client.post("/api/pets/", json=pet_data, headers=headers_a)
    assert create_resp.status_code == 200
    pet_id = create_resp.json()["id"]

    # 4. Assert User B cannot access User A's pet
    # GET one
    get_resp = await test_client.get(f"/api/pets/{pet_id}", headers=headers_b)
    assert get_resp.status_code == 403 # Forbidden

    # GET all (User B should see an empty list)
    get_all_resp = await test_client.get("/api/pets/", headers=headers_b)
    assert get_all_resp.status_code == 200
    assert get_all_resp.json() == []

    # UPDATE
    update_data = {"name": "Evil User B was here", "species": "Dog", "age": 5}
    update_resp = await test_client.put(f"/api/pets/{pet_id}", json=update_data, headers=headers_b)
    assert update_resp.status_code == 403 # Forbidden

    # DELETE
    delete_resp = await test_client.delete(f"/api/pets/{pet_id}", headers=headers_b)
    assert delete_resp.status_code == 403 # Forbidden
