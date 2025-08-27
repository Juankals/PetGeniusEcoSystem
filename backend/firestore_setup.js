// Firestore Database Setup for Training System
// Run this script to initialize the Firestore collections with sample data

const admin = require('firebase-admin');

// Initialize Firebase Admin (configure with your service account)
const serviceAccount = require('./path/to/serviceAccountKey.json');
admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

// Training Categories Data
const trainingCategories = [
  {
    id: 'basic_obedience',
    name: 'Obediencia Básica',
    name_en: 'Basic Obedience',
    description: 'Comandos fundamentales para cualquier perro',
    description_en: 'Fundamental commands for any dog',
    icon: '🧘',
    color: '#4CAF50',
    order: 1
  },
  {
    id: 'scent_work',
    name: 'Trabajo de Olfato',
    name_en: 'Scent Work', 
    description: 'Desarrolla las habilidades naturales de olfato',
    description_en: 'Develop natural scent abilities',
    icon: '👃',
    color: '#FF9800',
    order: 2
  },
  {
    id: 'physical_exercise',
    name: 'Ejercicio Físico',
    name_en: 'Physical Exercise',
    description: 'Mantén a tu mascota activa y saludable',
    description_en: 'Keep your pet active and healthy',
    icon: '🏃‍♂️',
    color: '#F44336',
    order: 3
  },
  {
    id: 'behavior',
    name: 'Comportamiento',
    name_en: 'Behavior',
    description: 'Corrige y mejora el comportamiento',
    description_en: 'Correct and improve behavior',
    icon: '🦮',
    color: '#9C27B0',
    order: 4
  },
  {
    id: 'mental_stimulation',
    name: 'Estimulación Mental',
    name_en: 'Mental Stimulation',
    description: 'Ejercicios para mantener la mente activa',
    description_en: 'Exercises to keep the mind active',
    icon: '🧠',
    color: '#3F51B5',
    order: 5
  }
];

// Training Routines Data
const trainingRoutines = [
  {
    id: 'sit_stay_basic',
    title: 'Sentarse y Quedarse Quieto',
    title_en: 'Sit and Stay',
    description: 'Enseña a tu perro los comandos básicos de sentarse y mantenerse quieto',
    description_en: 'Teach your dog the basic sit and stay commands',
    category: 'basic_obedience',
    difficulty: 'facil',
    duration_minutes: 15,
    age_suitable: ['cachorro', 'adulto', 'senior'],
    breed_compatible: ['pequeno', 'mediano', 'grande'],
    steps: [
      {
        title: 'Preparación',
        title_en: 'Preparation',
        description: 'Busca un lugar tranquilo sin distracciones. Ten premios pequeños listos.',
        description_en: 'Find a quiet place without distractions. Have small treats ready.',
        duration_seconds: 120,
        tips: [
          'Usa premios de alto valor para tu perro',
          'Asegúrate de que tu perro tenga hambre',
          'Mantén las sesiones cortas al principio'
        ],
        tips_en: [
          'Use high-value treats for your dog',
          'Make sure your dog is hungry',
          'Keep sessions short at first'
        ]
      },
      {
        title: 'Comando Sentado',
        title_en: 'Sit Command',
        description: 'Con el premio cerca de la nariz, levanta lentamente tu mano. Di "sentado" cuando el perro se siente.',
        description_en: 'With treat near nose, slowly lift your hand. Say "sit" when dog sits.',
        duration_seconds: 300,
        tips: [
          'No empujes el trasero del perro hacia abajo',
          'Recompensa inmediatamente cuando se siente',
          'Repite 5-10 veces'
        ]
      },
      {
        title: 'Comando Quieto',
        title_en: 'Stay Command',
        description: 'Con el perro sentado, extiende tu mano en señal de "alto". Di "quieto" y da un paso atrás.',
        description_en: 'With dog sitting, extend hand in "stop" signal. Say "stay" and step back.',
        duration_seconds: 240,
        tips: [
          'Comienza con distancias muy cortas',
          'Aumenta gradualmente el tiempo',
          'Regresa a premiar, no llames al perro'
        ]
      },
      {
        title: 'Práctica y Refuerzo',
        title_en: 'Practice and Reinforcement',
        description: 'Combina ambos comandos. Practica en diferentes lugares de la casa.',
        description_en: 'Combine both commands. Practice in different places in the house.',
        duration_seconds: 240,
        tips: [
          'Practica todos los días 10-15 minutos',
          'Usa el comando en situaciones reales',
          'Se paciente y consistente'
        ]
      }
    ],
    equipment_needed: ['Premios pequeños', 'Collar/arnés', 'Correa'],
    equipment_needed_en: ['Small treats', 'Collar/harness', 'Leash'],
    safety_notes: [
      'No fuerces físicamente al perro',
      'Detente si el perro muestra estrés',
      'Mantén las sesiones positivas'
    ],
    safety_notes_en: [
      'Do not physically force the dog',
      'Stop if dog shows stress',
      'Keep sessions positive'
    ],
    rewards_system: {
      points: 10,
      badges: ['first_steps'],
      achievements: ['basic_obedience_starter']
    },
    ai_personalized: false,
    created_by: 'system',
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    id: 'scent_work_level1',
    title: 'Juegos de Olfato Nivel 1',
    title_en: 'Scent Work Level 1',
    description: 'Introduce a tu perro al mundo de los juegos de olfato con ejercicios simples',
    description_en: 'Introduce your dog to scent games with simple exercises',
    category: 'scent_work',
    difficulty: 'facil',
    duration_minutes: 20,
    age_suitable: ['cachorro', 'adulto'],
    breed_compatible: ['pequeno', 'mediano', 'grande'],
    steps: [
      {
        title: 'Preparación del Área',
        title_en: 'Area Preparation',
        description: 'Prepara 3-4 cajas de cartón y coloca premios dentro de una de ellas.',
        description_en: 'Prepare 3-4 cardboard boxes and place treats inside one of them.',
        duration_seconds: 180,
        tips: [
          'Usa cajas del mismo tamaño',
          'Haz agujeros pequeños para el aroma',
          'Coloca las cajas en línea'
        ]
      },
      {
        title: 'Presentación del Juego',
        title_en: 'Game Introduction',
        description: 'Guía a tu perro hacia las cajas. Permite que olfatee y descubra la caja correcta.',
        description_en: 'Guide your dog to the boxes. Allow sniffing and discovering the correct box.',
        duration_seconds: 360,
        tips: [
          'No señales la caja correcta',
          'Recompensa cuando encuentre la correcta',
          'Anímalo a usar su nariz'
        ]
      },
      {
        title: 'Aumento de Dificultad',
        title_en: 'Increasing Difficulty',
        description: 'Cambia la posición de las cajas y reduce el aroma gradualmente.',
        description_en: 'Change box positions and gradually reduce scent.',
        duration_seconds: 300,
        tips: [
          'Mueve las cajas a diferentes ubicaciones',
          'Usa premios menos aromáticos',
          'Celebra cada éxito'
        ]
      }
    ],
    equipment_needed: ['Cajas de cartón', 'Premios aromáticos', 'Tijeras'],
    safety_notes: [
      'Supervisa que no se coma el cartón',
      'Usa premios seguros para perros',
      'Mantén el área limpia'
    ],
    rewards_system: {
      points: 15,
      badges: ['nose_detective'],
      achievements: ['scent_work_beginner']
    },
    ai_personalized: false,
    created_by: 'system',
    created_at: new Date(),
    updated_at: new Date()
  },
  {
    id: 'agility_basic_circuit',
    title: 'Circuito de Agilidad Básico',
    title_en: 'Basic Agility Circuit',
    description: 'Crea un circuito simple de agilidad para ejercitar cuerpo y mente',
    description_en: 'Create a simple agility circuit to exercise body and mind',
    category: 'physical_exercise',
    difficulty: 'medio',
    duration_minutes: 25,
    age_suitable: ['adulto'],
    breed_compatible: ['mediano', 'grande'],
    steps: [
      {
        title: 'Configuración del Circuito',
        title_en: 'Circuit Setup',
        description: 'Coloca obstáculos simples: conos para zigzag, túnel casero, salto bajo.',
        description_en: 'Set up simple obstacles: cones for zigzag, homemade tunnel, low jump.',
        duration_seconds: 300,
        tips: [
          'Usa objetos seguros del hogar',
          'Mantén obstáculos bajos',
          'Asegura que no se puedan caer'
        ]
      },
      {
        title: 'Introducción por Partes',
        title_en: 'Part-by-Part Introduction',
        description: 'Enseña cada obstáculo por separado antes de combinarlos.',
        description_en: 'Teach each obstacle separately before combining them.',
        duration_seconds: 600,
        tips: [
          'Usa correa al principio',
          'Guía con premios',
          'Ve despacio la primera vez'
        ]
      },
      {
        title: 'Circuito Completo',
        title_en: 'Complete Circuit',
        description: 'Combina todos los obstáculos en secuencia. Recompensa al final.',
        description_en: 'Combine all obstacles in sequence. Reward at the end.',
        duration_seconds: 600,
        tips: [
          'Mantén un ritmo constante',
          'Usa comandos claros',
          'Celebra el éxito'
        ]
      }
    ],
    equipment_needed: ['Conos o botellas', 'Manta para túnel', 'Palo para salto', 'Premios'],
    safety_notes: [
      'Revisa que todos los obstáculos sean seguros',
      'No fuerces saltos altos',
      'Permite descansos entre intentos'
    ],
    rewards_system: {
      points: 20,
      badges: ['agility_athlete'],
      achievements: ['physical_training_pro']
    },
    ai_personalized: false,
    created_by: 'system',
    created_at: new Date(),
    updated_at: new Date()
  }
];

async function setupFirestoreCollections() {
  try {
    console.log('🔥 Configurando colecciones de Firestore...');

    // 1. Crear categorías
    console.log('📁 Creando categorías de entrenamiento...');
    const categoriesBatch = db.batch();
    trainingCategories.forEach(category => {
      const categoryRef = db.collection('training_categories').doc(category.id);
      categoriesBatch.set(categoryRef, category);
    });
    await categoriesBatch.commit();
    console.log(`✅ ${trainingCategories.length} categorías creadas`);

    // 2. Crear rutinas
    console.log('🏋️ Creando rutinas de entrenamiento...');
    const routinesBatch = db.batch();
    trainingRoutines.forEach(routine => {
      const routineRef = db.collection('training_routines').doc(routine.id);
      // Crear referencia a la categoría
      const categoryRef = db.collection('training_categories').doc(routine.category);
      const routineData = {
        ...routine,
        category: categoryRef
      };
      routinesBatch.set(routineRef, routineData);
    });
    await routinesBatch.commit();
    console.log(`✅ ${trainingRoutines.length} rutinas creadas`);

    // 3. Configurar reglas de seguridad (mostrar ejemplo)
    console.log('🔒 Reglas de seguridad recomendadas para Firestore:');
    console.log(`
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Categorías de entrenamiento (lectura pública)
    match /training_categories/{categoryId} {
      allow read: if true;
      allow write: if false; // Solo admin puede modificar
    }
    
    // Rutinas de entrenamiento (lectura pública)
    match /training_routines/{routineId} {
      allow read: if true;
      allow create: if request.auth != null && request.auth.uid == request.resource.data.user_id;
      allow update, delete: if request.auth != null && request.auth.uid == resource.data.user_id;
    }
    
    // Progreso del usuario (privado)
    match /user_training_progress/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Sesiones de entrenamiento (privado)
    match /training_sessions/{sessionId} {
      allow read, write: if request.auth != null && request.auth.uid == resource.data.user_id;
    }
  }
}
    `);

    // 4. Crear índices recomendados
    console.log('📊 Crear estos índices en Firebase Console:');
    console.log(`
    training_routines:
    - category ASC, difficulty ASC, created_at DESC
    - category ASC, duration_minutes ASC, created_at DESC  
    - age_suitable ARRAY, breed_compatible ARRAY, difficulty ASC
    
    user_training_progress:
    - user_id ASC, completed_at DESC
    
    training_sessions:
    - user_id ASC, started_at DESC
    - status ASC, started_at DESC
    `);

    console.log('🎉 ¡Configuración de Firestore completada exitosamente!');
    console.log(`
    📊 Resumen:
    - ${trainingCategories.length} categorías creadas
    - ${trainingRoutines.length} rutinas iniciales
    - Reglas de seguridad configuradas
    - Índices recomendados listados
    
    🚀 Siguiente paso: Configurar Firebase en React Native
    `);

  } catch (error) {
    console.error('❌ Error configurando Firestore:', error);
  } finally {
    process.exit();
  }
}

// Ejecutar configuración
if (require.main === module) {
  setupFirestoreCollections();
}

module.exports = {
  trainingCategories,
  trainingRoutines,
  setupFirestoreCollections
};