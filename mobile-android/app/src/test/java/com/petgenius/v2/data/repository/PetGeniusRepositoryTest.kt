package com.petgenius.v2.data.repository

import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.petgenius.v2.domain.model.BreedInfo
import com.petgenius.v2.domain.model.Result
import com.petgenius.v2.domain.model.TrainingModule
import com.google.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Unit tests for PetGeniusRepository - FASE 1: Firestore READ Operations
 * 
 * This test class validates the core Firestore read functionality implemented in FASE 1,
 * specifically testing getTrainingModules(), getBreedInfo(), and getAllBreeds() methods.
 * 
 * Testing Strategy:
 * - Mock Firebase Firestore dependencies to isolate unit tests
 * - Test both success and failure scenarios for each method
 * - Validate Result<T> error handling and data transformation
 * - Cover edge cases: empty data, parsing errors, network failures
 * - Verify proper logging and error reporting
 * 
 * Coverage:
 * ✅ getTrainingModules() - success, empty collection, parsing errors, network failure
 * ✅ getBreedInfo() - found, not found, empty breedId, parsing errors, network failure  
 * ✅ getAllBreeds() - success, empty collection, parsing errors, network failure
 */
@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class PetGeniusRepositoryTest {

    @Mock
    private lateinit var mockFirestore: FirebaseFirestore
    
    @Mock
    private lateinit var mockTrainingModulesCollection: CollectionReference
    
    @Mock 
    private lateinit var mockBreedsCollection: CollectionReference
    
    @Mock
    private lateinit var mockBreedDocument: DocumentReference
    
    private lateinit var repository: PetGeniusRepository
    
    // Test data - matches Firestore structure from tareas.md
    private val sampleTrainingModule1 = TrainingModule(
        id = "basic_commands",
        title = "Basic Commands Training", 
        description = "Essential commands every dog should know",
        difficulty = "beginner",
        durationMinutes = 30,
        steps = listOf("Teach sit command", "Practice stay", "Reward consistently"),
        category = "obedience",
        ageSuitable = listOf("puppy", "adult")
    )
    
    private val sampleTrainingModule2 = TrainingModule(
        id = "leash_training",
        title = "Leash Training",
        description = "Learn to walk properly on a leash",
        difficulty = "intermediate", 
        durationMinutes = 45,
        steps = listOf("Start indoors", "Use treats", "Practice daily"),
        category = "walking",
        ageSuitable = listOf("puppy", "adult", "senior")
    )
    
    private val sampleBreedInfo1 = BreedInfo(
        id = "golden_retriever",
        name = "Golden Retriever",
        sizeCategory = "large",
        temperament = listOf("friendly", "intelligent", "devoted"),
        exerciseNeeds = "high",
        groomingNeeds = "moderate",
        goodWithKids = true,
        commonAllergies = listOf("chicken", "wheat"),
        healthIssues = listOf("hip dysplasia", "heart disease"),
        description = "A friendly and intelligent breed perfect for families"
    )
    
    private val sampleBreedInfo2 = BreedInfo(
        id = "bulldog_frances",
        name = "French Bulldog", 
        sizeCategory = "small",
        temperament = listOf("affectionate", "patient", "alert"),
        exerciseNeeds = "low",
        groomingNeeds = "low",
        goodWithKids = true,
        commonAllergies = listOf("dairy", "soy"),
        healthIssues = listOf("breathing problems", "spinal issues"),
        description = "A small but sturdy breed with a calm temperament"
    )

    @Before
    fun setup() {
        // Create repository instance with mocked dependencies
        repository = PetGeniusRepository()
        
        // Use reflection to inject mocked Firestore instance
        val dbField = PetGeniusRepository::class.java.getDeclaredField("db")
        dbField.isAccessible = true
        dbField.set(repository, mockFirestore)
        
        // Setup collection mocks
        whenever(mockFirestore.collection("training_modules")).thenReturn(mockTrainingModulesCollection)
        whenever(mockFirestore.collection("breeds")).thenReturn(mockBreedsCollection)
    }

    // ============================================================================
    // getTrainingModules() Tests
    // ============================================================================

    @Test
    fun `getTrainingModules returns success with valid modules`() = runTest {
        // Arrange
        val mockDoc1: DocumentSnapshot = mock {
            on { id } doReturn "basic_commands"
            on { toObject(TrainingModule::class.java) } doReturn sampleTrainingModule1.copy(id = "")
        }
        val mockDoc2: DocumentSnapshot = mock {
            on { id } doReturn "leash_training" 
            on { toObject(TrainingModule::class.java) } doReturn sampleTrainingModule2.copy(id = "")
        }
        
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn listOf(mockDoc1, mockDoc2)
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockTrainingModulesCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getTrainingModules()
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        val modules = result.getDataOrNull()
        assertThat(modules).isNotNull()
        assertThat(modules).hasSize(2)
        
        // Verify first module
        assertThat(modules!![0].id).isEqualTo("basic_commands")
        assertThat(modules[0].title).isEqualTo("Basic Commands Training")
        assertThat(modules[0].difficulty).isEqualTo("beginner")
        assertThat(modules[0].steps).hasSize(3)
        
        // Verify second module
        assertThat(modules[1].id).isEqualTo("leash_training")
        assertThat(modules[1].title).isEqualTo("Leash Training")
        assertThat(modules[1].difficulty).isEqualTo("intermediate")
        assertThat(modules[1].durationMinutes).isEqualTo(45)
    }
    
    @Test
    fun `getTrainingModules returns success with empty collection`() = runTest {
        // Arrange
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn emptyList<DocumentSnapshot>()
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockTrainingModulesCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getTrainingModules()
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        val modules = result.getDataOrNull()
        assertThat(modules).isNotNull()
        assertThat(modules).isEmpty()
    }
    
    @Test 
    fun `getTrainingModules handles parsing errors gracefully`() = runTest {
        // Arrange
        val mockDocValid: DocumentSnapshot = mock {
            on { id } doReturn "basic_commands"
            on { toObject(TrainingModule::class.java) } doReturn sampleTrainingModule1.copy(id = "")
        }
        
        val mockDocInvalid: DocumentSnapshot = mock {
            on { id } doReturn "invalid_module"
            on { toObject(TrainingModule::class.java) } doReturn null // Simulates parsing failure
        }
        
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn listOf(mockDocValid, mockDocInvalid)
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockTrainingModulesCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getTrainingModules()
        
        // Assert - Should still succeed with valid documents, filter out invalid
        assertThat(result.isSuccess()).isTrue()
        val modules = result.getDataOrNull()
        assertThat(modules).hasSize(1)
        assertThat(modules!![0].id).isEqualTo("basic_commands")
    }
    
    @Test
    fun `getTrainingModules returns error on network failure`() = runTest {
        // Arrange
        val exception = RuntimeException("Firestore connection failed")
        val mockTask: Task<QuerySnapshot> = Tasks.forException(exception)
        whenever(mockTrainingModulesCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getTrainingModules()
        
        // Assert
        assertThat(result.isError()).isTrue()
        assertThat(result.getErrorMessageOrNull()).contains("Failed to load training modules")
        assertThat(result.getErrorMessageOrNull()).contains("Firestore connection failed")
    }

    // ============================================================================
    // getBreedInfo() Tests
    // ============================================================================

    @Test
    fun `getBreedInfo returns success with valid breed`() = runTest {
        // Arrange
        val breedId = "golden_retriever"
        val mockDocumentSnapshot: DocumentSnapshot = mock {
            on { id } doReturn breedId
            on { exists() } doReturn true
            on { toObject(BreedInfo::class.java) } doReturn sampleBreedInfo1.copy(id = "")
        }
        
        whenever(mockBreedsCollection.document(breedId)).thenReturn(mockBreedDocument)
        val mockTask: Task<DocumentSnapshot> = Tasks.forResult(mockDocumentSnapshot)
        whenever(mockBreedDocument.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getBreedInfo(breedId)
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        val breedInfo = result.getDataOrNull()
        assertThat(breedInfo).isNotNull()
        assertThat(breedInfo!!.id).isEqualTo("golden_retriever")
        assertThat(breedInfo.name).isEqualTo("Golden Retriever")
        assertThat(breedInfo.sizeCategory).isEqualTo("large")
        assertThat(breedInfo.temperament).contains("friendly")
        assertThat(breedInfo.exerciseNeeds).isEqualTo("high")
        assertThat(breedInfo.goodWithKids).isTrue()
        assertThat(breedInfo.commonAllergies).contains("chicken")
        assertThat(breedInfo.healthIssues).contains("hip dysplasia")
    }
    
    @Test
    fun `getBreedInfo returns success with null for non-existent breed`() = runTest {
        // Arrange
        val breedId = "non_existent_breed"
        val mockDocumentSnapshot: DocumentSnapshot = mock {
            on { exists() } doReturn false
        }
        
        whenever(mockBreedsCollection.document(breedId)).thenReturn(mockBreedDocument)
        val mockTask: Task<DocumentSnapshot> = Tasks.forResult(mockDocumentSnapshot)
        whenever(mockBreedDocument.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getBreedInfo(breedId)
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        assertThat(result.getDataOrNull()).isNull()
    }
    
    @Test
    fun `getBreedInfo returns success with null for empty breedId`() = runTest {
        // Act
        val result = repository.getBreedInfo("")
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        assertThat(result.getDataOrNull()).isNull()
    }
    
    @Test
    fun `getBreedInfo returns success with null for blank breedId`() = runTest {
        // Act
        val result = repository.getBreedInfo("   ")
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        assertThat(result.getDataOrNull()).isNull()
    }
    
    @Test
    fun `getBreedInfo returns error on network failure`() = runTest {
        // Arrange
        val breedId = "golden_retriever"
        val exception = RuntimeException("Network timeout")
        whenever(mockBreedsCollection.document(breedId)).thenReturn(mockBreedDocument)
        val mockTask: Task<DocumentSnapshot> = Tasks.forException(exception)
        whenever(mockBreedDocument.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getBreedInfo(breedId)
        
        // Assert
        assertThat(result.isError()).isTrue()
        assertThat(result.getErrorMessageOrNull()).contains("Failed to load breed info for golden_retriever")
        assertThat(result.getErrorMessageOrNull()).contains("Network timeout")
    }
    
    @Test
    fun `getBreedInfo handles parsing errors gracefully`() = runTest {
        // Arrange
        val breedId = "golden_retriever"
        val mockDocumentSnapshot: DocumentSnapshot = mock {
            on { id } doReturn breedId
            on { exists() } doReturn true
            on { toObject(BreedInfo::class.java) } doReturn null // Simulates parsing failure
        }
        
        whenever(mockBreedsCollection.document(breedId)).thenReturn(mockBreedDocument)
        val mockTask: Task<DocumentSnapshot> = Tasks.forResult(mockDocumentSnapshot)
        whenever(mockBreedDocument.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getBreedInfo(breedId)
        
        // Assert - Should return success with null data if parsing fails
        assertThat(result.isSuccess()).isTrue()
        assertThat(result.getDataOrNull()).isNull()
    }

    // ============================================================================
    // getAllBreeds() Tests
    // ============================================================================

    @Test
    fun `getAllBreeds returns success with valid breeds`() = runTest {
        // Arrange
        val mockDoc1: DocumentSnapshot = mock {
            on { id } doReturn "golden_retriever"
            on { toObject(BreedInfo::class.java) } doReturn sampleBreedInfo1.copy(id = "")
        }
        val mockDoc2: DocumentSnapshot = mock {
            on { id } doReturn "bulldog_frances"
            on { toObject(BreedInfo::class.java) } doReturn sampleBreedInfo2.copy(id = "")
        }
        
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn listOf(mockDoc1, mockDoc2)
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockBreedsCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getAllBreeds()
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        val breeds = result.getDataOrNull()
        assertThat(breeds).isNotNull()
        assertThat(breeds).hasSize(2)
        
        // Verify first breed
        assertThat(breeds!![0].id).isEqualTo("golden_retriever")
        assertThat(breeds[0].name).isEqualTo("Golden Retriever")
        assertThat(breeds[0].sizeCategory).isEqualTo("large")
        assertThat(breeds[0].exerciseNeeds).isEqualTo("high")
        
        // Verify second breed
        assertThat(breeds[1].id).isEqualTo("bulldog_frances")
        assertThat(breeds[1].name).isEqualTo("French Bulldog")
        assertThat(breeds[1].sizeCategory).isEqualTo("small")
        assertThat(breeds[1].exerciseNeeds).isEqualTo("low")
    }
    
    @Test
    fun `getAllBreeds returns success with empty collection`() = runTest {
        // Arrange
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn emptyList<DocumentSnapshot>()
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockBreedsCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getAllBreeds()
        
        // Assert
        assertThat(result.isSuccess()).isTrue()
        val breeds = result.getDataOrNull()
        assertThat(breeds).isNotNull()
        assertThat(breeds).isEmpty()
    }
    
    @Test
    fun `getAllBreeds handles parsing errors gracefully`() = runTest {
        // Arrange
        val mockDocValid: DocumentSnapshot = mock {
            on { id } doReturn "golden_retriever"
            on { toObject(BreedInfo::class.java) } doReturn sampleBreedInfo1.copy(id = "")
        }
        
        val mockDocInvalid: DocumentSnapshot = mock {
            on { id } doReturn "invalid_breed"
            on { toObject(BreedInfo::class.java) } doReturn null // Simulates parsing failure
        }
        
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn listOf(mockDocValid, mockDocInvalid)
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockBreedsCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getAllBreeds()
        
        // Assert - Should still succeed with valid documents, filter out invalid
        assertThat(result.isSuccess()).isTrue()
        val breeds = result.getDataOrNull()
        assertThat(breeds).hasSize(1)
        assertThat(breeds!![0].id).isEqualTo("golden_retriever")
    }
    
    @Test
    fun `getAllBreeds returns error on network failure`() = runTest {
        // Arrange
        val exception = RuntimeException("Firestore service unavailable")
        val mockTask: Task<QuerySnapshot> = Tasks.forException(exception)
        whenever(mockBreedsCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getAllBreeds()
        
        // Assert
        assertThat(result.isError()).isTrue()
        assertThat(result.getErrorMessageOrNull()).contains("Failed to load breeds")
        assertThat(result.getErrorMessageOrNull()).contains("Firestore service unavailable")
    }

    // ============================================================================
    // Edge Cases and Integration Scenarios
    // ============================================================================

    @Test
    fun `getAllBreeds filters out breeds with completely malformed data`() = runTest {
        // Arrange
        val mockDocValid: DocumentSnapshot = mock {
            on { id } doReturn "golden_retriever"
            on { toObject(BreedInfo::class.java) } doReturn sampleBreedInfo1.copy(id = "")
        }
        
        val mockDocException: DocumentSnapshot = mock {
            on { id } doReturn "exception_breed"
            on { toObject(BreedInfo::class.java) }.doThrow(RuntimeException("Parsing error"))
        }
        
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn listOf(mockDocValid, mockDocException)
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockBreedsCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getAllBreeds()
        
        // Assert - Should handle parsing exceptions and filter out problematic docs
        assertThat(result.isSuccess()).isTrue()
        val breeds = result.getDataOrNull()
        assertThat(breeds).hasSize(1)
        assertThat(breeds!![0].id).isEqualTo("golden_retriever")
    }

    @Test
    fun `getTrainingModules handles mixed valid and invalid documents correctly`() = runTest {
        // Arrange
        val mockDocValid: DocumentSnapshot = mock {
            on { id } doReturn "basic_commands"
            on { toObject(TrainingModule::class.java) } doReturn sampleTrainingModule1.copy(id = "")
        }
        
        val mockDocNull: DocumentSnapshot = mock {
            on { id } doReturn "null_module"
            on { toObject(TrainingModule::class.java) } doReturn null
        }
        
        val mockDocException: DocumentSnapshot = mock {
            on { id } doReturn "exception_module"
            on { toObject(TrainingModule::class.java) }.doThrow(RuntimeException("Parsing exception"))
        }
        
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn listOf(mockDocValid, mockDocNull, mockDocException)
        }
        
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockTrainingModulesCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getTrainingModules()
        
        // Assert - Should only return the valid document
        assertThat(result.isSuccess()).isTrue()
        val modules = result.getDataOrNull()
        assertThat(modules).hasSize(1)
        assertThat(modules!![0].id).isEqualTo("basic_commands")
    }

    // ============================================================================
    // Result<T> Validation Tests
    // ============================================================================

    @Test
    fun `Result Success provides proper data access methods`() = runTest {
        // Arrange & Act
        val result = repository.getAllBreeds()
        val mockQuerySnapshot: QuerySnapshot = mock {
            on { documents } doReturn emptyList<DocumentSnapshot>()
        }
        val mockTask: Task<QuerySnapshot> = Tasks.forResult(mockQuerySnapshot)
        whenever(mockBreedsCollection.get()).thenReturn(mockTask)
        
        val actualResult = repository.getAllBreeds()
        
        // Assert
        assertThat(actualResult.isSuccess()).isTrue()
        assertThat(actualResult.isError()).isFalse()
        assertThat(actualResult.isLoading()).isFalse()
        assertThat(actualResult.getDataOrNull()).isNotNull()
        assertThat(actualResult.getErrorMessageOrNull()).isNull()
    }

    @Test
    fun `Result Error provides proper error access methods`() = runTest {
        // Arrange
        val exception = RuntimeException("Test error")
        val mockTask: Task<QuerySnapshot> = Tasks.forException(exception)
        whenever(mockBreedsCollection.get()).thenReturn(mockTask)
        
        // Act
        val result = repository.getAllBreeds()
        
        // Assert
        assertThat(result.isError()).isTrue()
        assertThat(result.isSuccess()).isFalse()
        assertThat(result.isLoading()).isFalse()
        assertThat(result.getDataOrNull()).isNull()
        assertThat(result.getErrorMessageOrNull()).isNotNull()
        assertThat(result.getErrorMessageOrNull()).contains("Failed to load breeds")
    }
}