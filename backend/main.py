from typing import List, Optional
from datetime import timedelta

from fastapi import Depends, FastAPI, HTTPException, status, Request
from fastapi.security import OAuth2PasswordRequestForm
from sqlalchemy.orm import Session

import crud
import models
import schemas
import security
from database import SessionLocal, engine, get_db
import google.generativeai as genai

# --- AI Configuration ---
# IMPORTANT: In a real application, this MUST be loaded from a secure environment variable.
GOOGLE_API_KEY = "YOUR_GOOGLE_API_KEY_HERE" 
genai.configure(api_key=GOOGLE_API_KEY)
model = genai.GenerativeModel('gemini-pro')
# ----------------------

app = FastAPI()

# ===================================================================
# ENDPOINT for AUTHENTICATION
# ===================================================================

@app.post("/api/token", response_model=schemas.Token)
def login_for_access_token(
    form_data: OAuth2PasswordRequestForm = Depends(), 
    db: Session = Depends(get_db)
):
    user = crud.authenticate_user(
        db, email=form_data.username, password=form_data.password
    )
    if not user:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Incorrect username or password",
            headers={"WWW-Authenticate": "Bearer"},
        )
    access_token_expires = timedelta(minutes=security.ACCESS_TOKEN_EXPIRE_MINUTES)
    access_token = security.create_access_token(
        data={"sub": user.email}, expires_delta=access_token_expires
    )
    return {"access_token": access_token, "token_type": "bearer"}

# ===================================================================
# ENDPOINTS for USERS
# ===================================================================

@app.post("/api/users/", response_model=schemas.User)
def create_user(user: schemas.UserCreate, db: Session = Depends(get_db)):
    db_user = crud.get_user_by_email(db, email=user.email)
    if db_user:
        raise HTTPException(status_code=400, detail="Email already registered")
    return crud.create_user(db=db, user=user)


@app.get("/api/users/me", response_model=schemas.User)
def read_users_me(current_user: models.User = Depends(security.get_current_active_user)):
    return current_user


@app.put("/api/users/me", response_model=schemas.User)
def update_user_me(
    user_update: schemas.UserUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user),
):
    if user_update.email:
        db_user = crud.get_user_by_email(db, email=user_update.email)
        if db_user and db_user.id != current_user.id:
            raise HTTPException(status_code=400, detail="Email already registered")
    
    return crud.update_user(db=db, user=current_user, user_update=user_update)


@app.get("/api/users/", response_model=List[schemas.User])
def read_users(
    skip: int = 0, 
    limit: int = 100, 
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user)
):
    users = crud.get_users(db, skip=skip, limit=limit)
    return users


@app.get("/api/users/{user_id}", response_model=schemas.User)
def read_user(user_id: int, db: Session = Depends(get_db)):
    db_user = crud.get_user(db, user_id=user_id)
    if db_user is None:
        raise HTTPException(status_code=404, detail="User not found")
    return db_user

# ===================================================================
# ENDPOINTS for BREEDS
# ===================================================================

@app.post("/api/breeds/", response_model=schemas.Breed)
def create_breed(
    breed: schemas.BreedCreate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user)
):
    db_breed = crud.get_breed_by_name(db, name=breed.name, species=breed.species)
    if db_breed:
        raise HTTPException(status_code=400, detail="Breed already exists")
    return crud.create_breed(db=db, breed=breed)


@app.get("/api/breeds/", response_model=List[schemas.Breed])
def read_breeds(
    species: Optional[str] = None,
    skip: int = 0,
    limit: int = 100,
    db: Session = Depends(get_db)
):
    breeds = crud.get_breeds(db, species=species, skip=skip, limit=limit)
    return breeds


@app.get("/api/breeds/{breed_id}", response_model=schemas.Breed)
def read_breed(
    breed_id: int,
    db: Session = Depends(get_db)
):
    db_breed = crud.get_breed(db, breed_id=breed_id)
    if db_breed is None:
        raise HTTPException(status_code=404, detail="Breed not found")
    return db_breed

# ===================================================================
# ENDPOINTS for PETS
# ===================================================================

from fastapi import FastAPI, Depends, HTTPException
from sqlalchemy.orm import Session
import crud, models, schemas
from database import SessionLocal, engine
from typing import List
import google.generativeai as genai
from fastapi import UploadFile, File
from io import BytesIO

# TODO: Cargar la API Key de forma segura desde variables de entorno
API_KEY = "AIzaSyAuaJg82NXHrEz6U4JTq6Gldn6VH3w8mgA"

genai.configure(api_key=API_KEY)
model = genai.GenerativeModel('gemini-pro')
vision_model = genai.GenerativeModel('gemini-pro-vision')

models.Base.metadata.create_all(bind=engine)

app = FastAPI()

# Dependency
def get_db():
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()

@app.post("/pets/", response_model=schemas.Pet)
def create_pet(pet: schemas.PetCreate, db: Session = Depends(get_db)):
    return crud.create_pet(db=db, pet=pet)

@app.get("/pets/", response_model=List[schemas.Pet])
def read_pets(skip: int = 0, limit: int = 100, db: Session = Depends(get_db)):
    pets = crud.get_pets(db, skip=skip, limit=limit)
    return pets

@app.get("/pets/{pet_id}", response_model=schemas.Pet)
def read_pet(pet_id: int, db: Session = Depends(get_db)):
    db_pet = crud.get_pet(db, pet_id=pet_id)
    if db_pet is None:
        raise HTTPException(status_code=404, detail="Pet not found")
    return db_pet

@app.post("/api/assistant/query", response_model=schemas.AssistantResponse)
async def assistant_query(query: schemas.AssistantQuery):
    safety_prompt = (
        "Tu rol es ser un asistente de IA para la aplicación de mascotas PetGenius. "
        "Actúa como un experto en mascotas, con un tono siempre positivo, amigable y servicial. "
        "Tu especialidad es únicamente el cuidado de las mascotas. Si el usuario pregunta sobre cualquier otro tema, "
        "responde amablemente: 'Mi especialidad es el mundo de las mascotas y no puedo ayudarte con otros temas. ¿Hay algo sobre tu compañero peludo en lo que pueda ayudarte?'\n\n"
        "REGLA DE SEGURIDAD CRÍTICA: Nunca debes dar consejos médicos, diagnósticos o tratar de resolver problemas de salud. "
        "Si la pregunta del usuario parece estar relacionada con la salud, enfermedad o bienestar físico de la mascota, "
        "debes declinar responder directamente y en su lugar, recomendar la visita a un veterinario.\n\n"
        "CONCLUSIÓN OBLIGATORIA: Incluso si la pregunta es general, SIEMPRE debes terminar tu respuesta con la siguiente frase exacta, sin modificaciones: "
        "'Recuerda, esta es una consulta de IA. Para cualquier problema de salud, consulta a un veterinario profesional.'"
    )
    
    full_prompt = f"{safety_prompt}\n\nPregunta del usuario: {query.prompt}"

    try:
        response = await model.generate_content_async(full_prompt)
        
        final_text = response.text
        vet_recommendation = "Recuerda, esta es una consulta de IA. Para cualquier problema de salud, consulta a un veterinario profesional."
        
        # Asegurarse de que la recomendación final siempre esté presente
        if vet_recommendation not in final_text:
            final_text += f"\n\n{vet_recommendation}"
            
        return schemas.AssistantResponse(text=final_text)
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Error al contactar con el servicio de IA: {str(e)}")

@app.post("/api/breed_identifier/upload", response_model=schemas.BreedIdentificationResponse)
async def upload_image_for_breed_identification(file: UploadFile = File(...), db: Session = Depends(get_db)):
    try:
        image_data = await file.read()
        image_parts = [
            {
                "mime_type": file.content_type,
                "data": image_data
            },
        ]
        
        # Prompt para el modelo de visión
        vision_prompt = (
            "Identify the breed(s) of the pet in this image. "
            "If it's a purebred, state the breed name and a confidence score (0.0-1.0). "
            "Example: 'Golden Retriever, 0.95'. "
            "If it's a mixed breed, list the most prominent breeds you can identify and a general confidence score for the mix. "
            "Example: 'Labrador, German Shepherd Mix, 0.80'. "
            "If you cannot identify, respond with 'Unknown, 0.0'. "
            "If multiple breeds are suggested for a mix, separate them with commas."
        )
        
        response = await vision_model.generate_content_async([vision_prompt, image_parts[0]])
        response_text = response.text.strip()

        # Parse the response
        parts = [p.strip() for p in response_text.split(',')]
        
        breed_name_or_mix = parts[0]
        confidence = float(parts[-1]) if parts[-1].replace('.', '', 1).isdigit() else 0.0

        identified_breeds_details = []
        is_mixed = False
        message = ""

        if "mix" in breed_name_or_mix.lower() or confidence < 0.7: # Threshold for mixed or uncertain
            is_mixed = True
            suggested_breed_names = [b.strip() for b in parts[0].replace("mix", "").replace("Mix", "").split(',') if b.strip()]
            
            if not suggested_breed_names:
                message = "No estoy seguro de la raza. ¿Podrías indicarme si es mestizo y qué razas crees que están involucradas?"
            else:
                message = f"Parece ser un mestizo. He identificado posibles razas como: {', '.join(suggested_breed_names)}. ¿Puedes confirmar qué razas crees que están involucradas?"
                for name in suggested_breed_names:
                    # Assuming species is 'Dog' for now, will need to refine this
                    breed_detail = crud.get_breed_by_name(db, name=name, species="Dog") # TODO: Determine species dynamically
                    if breed_detail:
                        identified_breeds_details.append(schemas.BreedDetail.model_validate(breed_detail))

        else: # Purebred or high confidence single breed
            breed_detail = crud.get_breed_by_name(db, name=breed_name_or_mix, species="Dog") # TODO: Determine species dynamically
            if breed_detail:
                identified_breeds_details.append(schemas.BreedDetail.model_validate(breed_detail))
                message = f"He identificado a tu mascota como un {breed_name_or_mix}."
            else:
                message = f"He identificado a tu mascota como un {breed_name_or_mix}, pero no tengo información detallada sobre esa raza en mi base de datos. Confianza: {(confidence * 100):.2f}%. "
                is_mixed = True # Treat as mixed if no detailed info found for purebred

        return schemas.BreedIdentificationResponse(
            is_mixed=is_mixed,
            identified_breeds=identified_breeds_details,
            message=message,
            confidence=confidence
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Error processing image for breed identification: {str(e)}")

@app.post("/api/breed_identifier/mixed_info", response_model=schemas.MixedBreedInfoResponse)
async def get_mixed_breed_info(request: schemas.MixedBreedInfoRequest, db: Session = Depends(get_db)):
    combined_description = []
    combined_temperament = []
    combined_size = []
    combined_lifespan = []
    combined_health_issues = []
    combined_grooming_needs = []
    combined_exercise_needs = []

    for breed_name in request.breed_names:
        breed_detail = crud.get_breed_by_name(db, name=breed_name, species=request.species) # Use species from request
        if breed_detail:
            if breed_detail.description: combined_description.append(breed_detail.description)
            if breed_detail.temperament: combined_temperament.append(breed_detail.temperament)
            if breed_detail.size: combined_size.append(breed_detail.size)
            if breed_detail.lifespan: combined_lifespan.append(breed_detail.lifespan)
            if breed_detail.health_issues: combined_health_issues.append(breed_detail.health_issues)
            if breed_detail.grooming_needs: combined_grooming_needs.append(breed_detail.grooming_needs)
            if breed_detail.exercise_needs: combined_exercise_needs.append(breed_detail.exercise_needs)

    combined_info_text = ""
    if combined_description: combined_info_text += "Descripción: " + ". ".join(combined_description) + ".\n"
    if combined_temperament: combined_info_text += "Temperamento: " + ", ".join(list(set(combined_temperament))) + ".\n"
    if combined_size: combined_info_text += "Tamaño: " + ", ".join(list(set(combined_size))) + ".\n"
    if combined_lifespan: combined_info_text += "Esperanza de vida: " + ", ".join(list(set(combined_lifespan))) + ".\n"
    if combined_health_issues: combined_info_text += "Problemas de salud comunes: " + ", ".join(list(set(combined_health_issues))) + ".\n"
    if combined_grooming_needs: combined_info_text += "Necesidades de aseo: " + ", ".join(list(set(combined_grooming_needs))) + ".\n"
    if combined_exercise_needs: combined_info_text += "Necesidades de ejercicio: " + ", ".join(list(set(combined_exercise_needs))) + ".\n"

    positive_message = (
        "¡Qué maravilla! Los perros mestizos son verdaderamente especiales. "
        "A menudo, gozan de una mayor diversidad genética, lo que puede traducirse en una salud más robusta y una menor predisposición a ciertas enfermedades hereditarias que afectan a las razas puras. "
        "Su combinación única de rasgos los hace individuos fascinantes y resilientes. "
        "¡Son la prueba viviente de que la diversidad es una fortaleza!"
    )

    return schemas.MixedBreedInfoResponse(
        combined_info=combined_info_text.strip(),
        positive_message=positive_message
    )

@app.post("/api/breed_identifier/upload", response_model=schemas.BreedIdentificationResponse)
async def upload_image_for_breed_identification(file: UploadFile = File(...)):
    try:
        image_data = await file.read()
        image_parts = [
            {
                "mime_type": file.content_type,
                "data": image_data
            },
        ]
        
        prompt_parts = [
            "Identify the breed of the pet in this image. If it's a mixed breed, try to identify the most prominent breeds. Respond with only the breed name(s) and a confidence score (0.0-1.0). Example: 'Golden Retriever, 0.95' or 'Labrador Mix, 0.80'. If you cannot identify, respond with 'Unknown, 0.0'.",
            image_parts[0],
        ]
        
        response = await vision_model.generate_content_async(prompt_parts)
        
        # Parse the response (this is a basic parsing, will be improved later)
        # Expecting format like "Breed Name, Confidence"
        response_text = response.text.strip()
        parts = response_text.split(',')
        
        breed_name = parts[0].strip() if len(parts) > 0 else "Unknown"
        confidence = float(parts[1].strip()) if len(parts) > 1 and parts[1].strip().replace('.', '', 1).isdigit() else 0.0
        
        return schemas.BreedIdentificationResponse(breed_name=breed_name, confidence=confidence)
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Error processing image for breed identification: {str(e)}")



@app.get("/api/pets/", response_model=List[schemas.Pet])
def read_own_pets(
    skip: int = 0, 
    limit: int = 100, 
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user)
):
    pets = crud.get_pets_by_owner(db, owner_id=current_user.id, skip=skip, limit=limit)
    return pets


@app.get("/api/pets/{pet_id}", response_model=schemas.Pet)
def read_pet(
    pet_id: int, 
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user)
):
    db_pet = crud.get_pet(db, pet_id=pet_id)
    if db_pet is None:
        raise HTTPException(status_code=404, detail="Pet not found")
    if db_pet.owner_id != current_user.id:
        raise HTTPException(status_code=403, detail="Not enough permissions")
    return db_pet


@app.put("/api/pets/{pet_id}", response_model=schemas.Pet)
def update_pet(
    pet_id: int, 
    pet: schemas.PetCreate, 
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user)
):
    db_pet = crud.get_pet(db, pet_id=pet_id)
    if db_pet is None:
        raise HTTPException(status_code=404, detail="Pet not found")
    if db_pet.owner_id != current_user.id:
        raise HTTPException(status_code=403, detail="Not enough permissions")
    return crud.update_pet(db, pet_id=pet_id, pet_update=pet)


@app.delete("/api/pets/{pet_id}", response_model=schemas.Pet)
def delete_pet(
    pet_id: int, 
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user)
):
    db_pet = crud.get_pet(db, pet_id=pet_id)
    if db_pet is None:
        raise HTTPException(status_code=404, detail="Pet not found")
    if db_pet.owner_id != current_user.id:
        raise HTTPException(status_code=403, detail="Not enough permissions")
    return crud.delete_pet(db, pet_id=pet_id)

# ===================================================================
# ENDPOINTS for LEGAL
# ===================================================================

@app.get("/api/legal/{document_name}")
def get_legal_document(document_name: str):
    file_path = f"{document_name.upper()}.md"
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        return {"content": content}
    except FileNotFoundError:
        raise HTTPException(status_code=404, detail="Document not found")

@app.post("/api/legal/accept-terms", response_model=schemas.TermsAcceptance)
def accept_terms(
    terms_acceptance: schemas.TermsAcceptanceCreate,
    request: Request,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_active_user),
):
    return crud.create_terms_acceptance(
        db=db, 
        user_id=current_user.id, 
        document_name=terms_acceptance.document_name, 
        ip_address=request.client.host
    )

# ===================================================================
# ENDPOINT for AI ASSISTANT
# ===================================================================

@app.post("/api/assistant/query", response_model=schemas.AssistantResponse)
def query_assistant(
    query: schemas.AssistantQuery,
    current_user: models.User = Depends(security.get_current_active_user)
):
    prompt = f"Eres un asistente experto en mascotas. Un usuario te pregunta: {query.query}. Proporciona una respuesta útil y segura para una mascota."
    try:
        response = model.generate_content(prompt)
        return {"response": response.text}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Error al contactar al servicio de IA: {e}")
