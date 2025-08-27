# PetGenius V2 - Aplicación Android Nativa

## 📱 Descripción

PetGenius V2 es una reconstrucción completa del proyecto original, ahora implementado como una aplicación Android nativa usando **Kotlin**, **Jetpack Compose** y siguiendo el patrón arquitectónico **MVVM**.

### ✨ Funcionalidades Principales

- **🔐 Sistema de Autenticación**: Login en modo demo sin necesidad de backend
- **🏋️‍♂️ Módulo de Entrenamiento**: Ejercicios y progreso para entrenar mascotas
- **🍲 Módulo de Nutrición**: Recetas saludables filtradas por tipo de mascota
- **🧬 Identificador de Razas**: Análisis de imágenes para identificar razas (simulado)
- **🤖 Asistente Virtual**: Chat inteligente con respuestas contextuales
- **🛡️ Términos y Privacidad**: Pantalla de aceptación de términos

## 🏗️ Arquitectura

### Patrón MVVM (Model-View-ViewModel)
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   UI (Compose)  │────│   ViewModel     │────│   Repository    │
│                 │    │                 │    │                 │
│ - LoginScreen   │    │ - AuthViewModel │    │ - UserRepo      │
│ - MainScreen    │    │ - TrainingVM    │    │ - TrainingRepo  │
│ - TrainingScreen│    │ - NutritionVM   │    │ - NutritionRepo │
│ - ...           │    │ - ...           │    │ - ...           │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Tecnologías Utilizadas

- **Kotlin**: Lenguaje principal
- **Jetpack Compose**: UI moderna y declarativa
- **Hilt**: Inyección de dependencias
- **Navigation Compose**: Navegación entre pantallas
- **DataStore**: Persistencia de preferencias del usuario
- **StateFlow**: Manejo reactivo de estado
- **Material Design 3**: Diseño moderno y accesible

## 📂 Estructura del Proyecto

```
app/src/main/java/com/petgenius/v2/
├── data/
│   └── repository/          # Repositorios con datos estáticos
│       ├── UserRepository.kt
│       ├── TrainingRepository.kt
│       ├── NutritionRepository.kt
│       ├── BreedRepository.kt
│       └── AssistantRepository.kt
├── di/
│   └── AppModule.kt         # Configuración de Hilt
├── domain/
│   └── model/               # Modelos de datos
│       ├── User.kt
│       ├── TrainingModule.kt
│       ├── Recipe.kt
│       ├── BreedIdentification.kt
│       └── ChatMessage.kt
├── ui/
│   ├── components/          # Componentes reutilizables
│   ├── navigation/          # Configuración de navegación
│   ├── screens/             # Pantallas de la aplicación
│   ├── theme/               # Tema y estilos
│   ├── viewmodel/           # ViewModels
│   ├── MainActivity.kt
│   └── PetGeniusApp.kt
└── PetGeniusApplication.kt  # Clase Application
```

## 🚀 Instalación y Configuración

### Requisitos Previos

- **Android Studio** Hedgehog (2023.1.1) o superior
- **JDK 17** o superior
- **SDK de Android** nivel 34
- **Dispositivo/Emulador** con Android 7.0 (API 24) o superior

### Pasos de Instalación

1. **Clonar/Descargar el proyecto**
   ```bash
   # Si tienes git configurado
   cd V2
   ```

2. **Abrir en Android Studio**
   - Abrir Android Studio
   - Seleccionar "Open an Existing Project"
   - Navegar hasta la carpeta `V2`
   - Hacer clic en "OK"

3. **Sincronizar dependencias**
   - Android Studio debería sincronizar automáticamente
   - Si no, hacer clic en "Sync Now" cuando aparezca el banner

4. **Configurar emulador (opcional)**
   - Tools → AVD Manager
   - Crear un dispositivo virtual con API 24+

## ▶️ Ejecución de la Aplicación

### En Emulador
1. Seleccionar un dispositivo virtual desde el dropdown
2. Hacer clic en el botón "Run" (▶️) o usar `Ctrl+R`

### En Dispositivo Físico
1. Activar "Opciones de desarrollador" en el dispositivo
2. Activar "Depuración USB"
3. Conectar el dispositivo vía USB
4. Autorizar la conexión cuando aparezca el prompt
5. Seleccionar el dispositivo y hacer clic en "Run"

## 🧪 Funciones de la Aplicación

### Modo Demo
- **Sin backend**: Toda la funcionalidad trabaja con datos estáticos
- **Login automático**: Solo requiere un nombre de usuario
- **Datos simulados**: Recetas, ejercicios y respuestas del asistente

### Navegación
1. **Login** → Ingresa cualquier nombre de usuario
2. **Términos** → Acepta los términos y condiciones
3. **Dashboard** → Accede a todas las funcionalidades
4. **Funciones específicas** → Cada módulo tiene su propia pantalla

### Funcionalidades Detalladas

#### 🔐 Autenticación
- Login sin contraseña (modo demo)
- Persistencia de sesión con DataStore
- Manejo de términos y condiciones

#### 🏋️‍♂️ Entrenamiento
- Lista de módulos de entrenamiento
- Progreso visual con barra de progreso
- Sistema de medallas/badges
- Información detallada de cada ejercicio

#### 🍲 Nutrición
- Catálogo de recetas para mascotas
- Filtros por tipo de mascota (Perro, Gato, Ambos)
- Ingredientes e instrucciones detalladas
- Información nutricional

#### 🧬 Identificación de Razas
- Selección de imagen desde galería
- Simulación de análisis con IA
- Información detallada de razas
- Soporte para razas mestizas

#### 🤖 Asistente Virtual
- Chat inteligente con respuestas contextuales
- Reconocimiento de palabras clave
- Interfaz de chat moderna
- Scrolling automático

## 🔧 Personalización y Extensión

### Agregar Nuevos Datos
```kotlin
// En TrainingRepository.kt
private val trainingModules = listOf(
    TrainingModule(
        id = "nueva_id",
        title = "Nuevo Ejercicio",
        description = "Descripción del ejercicio",
        // ...
    )
)
```

### Agregar Nueva Pantalla
1. Crear el composable en `ui/screens/`
2. Crear el ViewModel correspondiente
3. Agregar la ruta en `PetGeniusNavigation.kt`
4. Implementar la navegación desde otras pantallas

### Conectar Backend Real
1. Crear interfaces de API en `data/api/`
2. Implementar servicios con Retrofit
3. Modificar repositorios para usar datos reales
4. Agregar manejo de errores de red

## 🧪 Testing

### Ejecutar Tests Unitarios
```bash
./gradlew test
```

### Ejecutar Tests de UI
```bash
./gradlew connectedAndroidTest
```

## 🛠️ Builds y Distribución

### Build de Debug
```bash
./gradlew assembleDebug
```

### Build de Release
```bash
./gradlew assembleRelease
```

### APK se genera en:
```
app/build/outputs/apk/debug/app-debug.apk
app/build/outputs/apk/release/app-release.apk
```

## 📚 Mejoras Futuras Sugeridas

### Funcionalidades
- [ ] Integración con APIs reales para identificación de razas
- [ ] Sistema de usuarios completo con registro
- [ ] Base de datos local con Room
- [ ] Notificaciones push para recordatorios
- [ ] Compartir recetas en redes sociales
- [ ] Calendario de entrenamientos
- [ ] Perfil de mascota personalizable

### Técnicas
- [ ] Tests unitarios completos
- [ ] Tests de integración
- [ ] CI/CD pipeline
- [ ] Modularización por features
- [ ] Dark mode
- [ ] Soporte para tablets
- [ ] Offline-first architecture

## 🐛 Troubleshooting

### Errores Comunes

**Error de compilación:**
- Verificar que Android SDK esté instalado
- Limpiar y reconstruir: Build → Clean Project → Rebuild Project

**App no instala:**
- Verificar permisos de desarrollador en el dispositivo
- Desinstalar versión anterior si existe

**Crashes al iniciar:**
- Verificar logs en Logcat
- Asegurar que el dispositivo tenga API 24+

## 👥 Contribución

Para contribuir al proyecto:
1. Seguir las convenciones de código de Kotlin
2. Usar nombres descriptivos para variables y funciones
3. Comentar código complejo
4. Mantener la arquitectura MVVM
5. Probar cambios antes de commit

## 📄 Licencia

Proyecto de demostración con fines educativos.

---

## 🔧 Comandos Útiles

```bash
# Limpiar proyecto
./gradlew clean

# Generar APK debug
./gradlew assembleDebug

# Instalar en dispositivo conectado
./gradlew installDebug

# Ver dependencias
./gradlew :app:dependencies

# Verificar código (lint)
./gradlew lint
```

---

**Desarrollado por:** Reconstrucción completa del proyecto original
**Versión:** 1.0.0
**Última actualización:** 2024

¡PetGenius V2 está listo para usar! 🐕🐱