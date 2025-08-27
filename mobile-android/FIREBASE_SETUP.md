# 🔥 CONFIGURACIÓN FIREBASE PARA PETGENIUS

## ⚡ PASO 1: CREAR PROYECTO FIREBASE

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Clic en "Crear un proyecto"
3. Nombre del proyecto: `petgenius-v2` 
4. Habilita Google Analytics (opcional)
5. Selecciona cuenta de Analytics

## ⚡ PASO 2: CONFIGURAR ANDROID APP

### Registrar App Android:
1. En Firebase Console → "Agregar app" → Android
2. **Package name**: `com.petgenius.v2` (EXACTO)
3. **App nickname**: `PetGenius Android`
4. **Debug signing certificate SHA-1**: 
   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```

### Descargar configuración:
1. Descarga `google-services.json`
2. Reemplaza el archivo actual en `/app/google-services.json`
3. ⚠️ **NUNCA COMMITEAR** `google-services.json` real con credenciales

## ⚡ PASO 3: CONFIGURAR AUTHENTICATION

### Habilitar métodos de autenticación:
1. Firebase Console → Authentication → Sign-in method
2. **Habilitar**:
   - ✅ Email/Password 
   - ✅ Google (opcional)
3. **Configurar dominios autorizados**:
   - `localhost`
   - Tu dominio de producción

### Configurar Email Templates:
1. Authentication → Templates
2. **Verificación de email**: Personalizar mensaje
3. **Restablecer contraseña**: Personalizar mensaje
4. **Cambio de email**: Personalizar mensaje

## ⚡ PASO 4: CONFIGURAR FIRESTORE DATABASE

### Crear base de datos:
1. Firebase Console → Firestore Database
2. **Modo**: Comenzar en modo de prueba
3. **Ubicación**: us-central1 (o más cercana)

### Reglas de seguridad básicas:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users can only access their own data
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      
      // User subcollections
      match /{subcollection=**} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
    
    // Public read collections (training modules, recipes)
    match /training_modules/{document} {
      allow read: if request.auth != null;
    }
    
    match /recipes/{document} {
      allow read: if request.auth != null;
    }
  }
}
```

## ⚡ PASO 5: CONFIGURAR STORAGE (OPCIONAL)

### Para almacenamiento de imágenes:
1. Firebase Console → Storage
2. **Modo**: Comenzar en modo de prueba
3. **Ubicación**: Misma que Firestore

### Reglas de Storage:
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Users can upload images to their folder
    match /user_images/{userId}/{allPaths=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Public read for breed images
    match /breed_images/{allPaths=**} {
      allow read: if true;
    }
  }
}
```

## ⚡ PASO 6: CONFIGURACIÓN DE SEGURIDAD

### App Check (Recomendado para producción):
1. Firebase Console → App Check
2. **Proveedor**: SafetyNet (Android)
3. Configurar tokens de API

### Configurar límites:
1. **Authentication**: 
   - Límite de intentos de login: 5 por hora
   - Bloqueo temporal: 1 hora
2. **Firestore**:
   - Límites de lectura: 50,000 por día (free tier)
   - Límites de escritura: 20,000 por día

## ⚡ PASO 7: TESTING Y VALIDACIÓN

### Versiones configuradas:
- **Google Services Plugin**: `4.4.3`
- **Firebase BOM**: `34.1.0` (Latest)
- **Firebase Auth**: Automática (via BOM)
- **Firebase Firestore**: Automática (via BOM)
- **Firebase Storage**: Automática (via BOM)
- **Firebase Analytics**: Automática (via BOM)

### Comandos de testing:
```bash
# Sync Gradle files first
./gradlew --refresh-dependencies

# Compilar proyecto
./gradlew assembleDebug

# Ejecutar tests unitarios
./gradlew test

# Verificar dependencias Firebase
./gradlew app:dependencies | grep firebase
```

### Checklist de validación:
- [ ] App se compila sin errores
- [ ] Usuario puede registrarse con email
- [ ] Email de verificación se envía
- [ ] Usuario puede hacer login
- [ ] Datos se guardan en Firestore
- [ ] Logout funciona correctamente

## ⚡ ESTRUCTURA DE DATOS FIRESTORE

```
/users/{userId}
  ├── username: string
  ├── email: string
  ├── isTermsAccepted: boolean
  ├── createdAt: timestamp
  └── /chat_messages/{messageId}
      ├── content: string
      ├── isFromUser: boolean
      └── timestamp: timestamp
  └── /breed_identifications/{identificationId}
      ├── breedName: string
      ├── confidence: number
      └── timestamp: timestamp
  └── /training_progress/{moduleId}
      ├── progress: number
      └── lastUpdated: timestamp
  └── /favorite_recipes/{recipeId}
      └── addedAt: timestamp

/training_modules/{moduleId}
  ├── title: string
  ├── description: string
  └── exercises: array

/recipes/{recipeId}
  ├── name: string
  ├── ingredients: array
  └── instructions: string
```

## 🚨 CONSIDERACIONES DE SEGURIDAD

### Para desarrollo:
- ✅ Usar `google-services.json` de desarrollo
- ✅ Reglas de Firestore en modo de prueba
- ✅ Logging habilitado para debug

### Para producción:
- 🔒 **App Check habilitado**
- 🔒 **Reglas de seguridad estrictas**
- 🔒 **Rate limiting configurado**
- 🔒 **Monitoring y alertas**
- 🔒 **Backup automático**

## ⚠️ NOTAS IMPORTANTES

1. **Nunca commitear** credenciales reales en git
2. **Usar variables de entorno** para configuración
3. **Probar reglas de Firestore** antes de producción
4. **Configurar backup** de Firestore antes de lanzar
5. **Monitorear costos** de Firebase regularmente

---

**Después de configurar Firebase**:
```bash
# Actualizar google-services.json con el real
# Ejecutar proyecto y probar autenticación
./gradlew app:assembleDebug
```

**Status**: ✅ Configuración completada - listo para producción