import React, { useState } from 'react';
import { View, Text, Button, Image, StyleSheet, ActivityIndicator, Alert, TextInput, ScrollView } from 'react-native';
import * as ImagePicker from 'expo-image-picker';

// Reemplaza 'YOUR_LOCAL_IP' con la dirección IP de la máquina donde corre el backend.
const API_URL = 'http://192.168.0.104:8000'; 

const BreedIDScreen = () => {
  const [selectedImage, setSelectedImage] = useState(null);
  const [identificationResult, setIdentificationResult] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isMixedConfirmationNeeded, setIsMixedConfirmationNeeded] = useState(false);
  const [mixedBreedInput, setMixedBreedInput] = useState('');
  const [mixedBreedInfo, setMixedBreedInfo] = useState(null);

  const pickImage = async () => {
    let result = await ImagePicker.launchImageLibraryAsync({
      mediaTypes: ImagePicker.MediaTypeOptions.Images,
      allowsEditing: true,
      aspect: [4, 3],
      quality: 0.5,
    });

    if (!result.canceled) {
      setSelectedImage(result.assets[0].uri);
      setIdentificationResult(null);
      setIsMixedConfirmationNeeded(false);
      setMixedBreedInput('');
      setMixedBreedInfo(null);
    }
  };

  const uploadImageForIdentification = async () => {
    if (!selectedImage) {
      Alert.alert("Error", "Por favor, selecciona una imagen primero.");
      return;
    }

    setIsLoading(true);
    setIdentificationResult(null);
    setIsMixedConfirmationNeeded(false);
    setMixedBreedInfo(null);

    try {
      const formData = new FormData();
      const filename = selectedImage.split('/').pop();
      const match = /\.(\w+)$/.exec(filename);
      const type = match ? `image/${match[1]}` : `image`;

      formData.append('file', { uri: selectedImage, name: filename, type });

      const response = await fetch(`${API_URL}/api/breed_identifier/upload`, {
        method: 'POST',
        body: formData,
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.detail || 'Error en la respuesta del servidor');
      }

      const data = await response.json();
      setIdentificationResult(data);

      if (data.is_mixed) {
        setIsMixedConfirmationNeeded(true);
      }

    } catch (error) {
      console.error("Error al subir imagen para identificación:", error);
      Alert.alert("Error", `No se pudo identificar la raza: ${error.message}. Inténtalo de nuevo.`);
    } finally {
      setIsLoading(false);
    }
  };

  const getMixedBreedDetails = async () => {
    if (mixedBreedInput.trim().length === 0) {
      Alert.alert("Error", "Por favor, introduce al menos una raza.");
      return;
    }

    setIsLoading(true);
    try {
      const breedNames = mixedBreedInput.split(',').map(name => name.trim()).filter(name => name.length > 0);
      if (breedNames.length === 0) {
        Alert.alert("Error", "Por favor, introduce razas válidas separadas por comas.");
        return;
      }

      // Asumiendo que la especie es 'Dog' por ahora, se podría hacer dinámico
      const response = await fetch(`${API_URL}/api/breed_identifier/mixed_info`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ breed_names: breedNames, species: 'Dog' }), // TODO: Hacer la especie dinámica
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.detail || 'Error al obtener información de razas mestizas');
      }

      const data = await response.json();
      setMixedBreedInfo(data);
      setIsMixedConfirmationNeeded(false); // Ya no se necesita confirmación

    } catch (error) {
      console.error("Error al obtener detalles de mestizo:", error);
      Alert.alert("Error", `No se pudo obtener información de las razas: ${error.message}.`);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <ScrollView contentContainerStyle={styles.container}>
      <Text style={styles.title}>Identificador de Razas</Text>
      <Button title="Seleccionar Imagen" onPress={pickImage} />
      {selectedImage && (
        <Image source={{ uri: selectedImage }} style={styles.imagePreview} />
      )}
      <Button 
        title="Identificar Raza" 
        onPress={uploadImageForIdentification} 
        disabled={!selectedImage || isLoading}
      />
      {isLoading && <ActivityIndicator style={styles.loadingIndicator} size="large" color="#0000ff" />}

      {identificationResult && !isMixedConfirmationNeeded && !mixedBreedInfo && (
        <View style={styles.resultContainer}>
          <Text style={styles.resultText}>Raza Identificada: {identificationResult.identified_breeds[0]?.name || 'Desconocida'}</Text>
          {identificationResult.confidence !== undefined && (
            <Text style={styles.resultText}>Confianza: {(identificationResult.confidence * 100).toFixed(2)}%</Text>
          )}
          {identificationResult.message && (
            <Text style={styles.messageText}>{identificationResult.message}</Text>
          )}
          {identificationResult.identified_breeds.length > 0 && (
            <View style={styles.breedDetailsContainer}>
              {identificationResult.identified_breeds.map((breed, index) => (
                <View key={index} style={styles.detailItem}>
                  <Text style={styles.detailTitle}>{breed.name}</Text>
                  {breed.description && <Text style={styles.detailText}>Descripción: {breed.description}</Text>}
                  {breed.temperament && <Text style={styles.detailText}>Temperamento: {breed.temperament}</Text>}
                  {breed.size && <Text style={styles.detailText}>Tamaño: {breed.size}</Text>}
                  {breed.lifespan && <Text style={styles.detailText}>Esperanza de vida: {breed.lifespan}</Text>}
                  {breed.health_issues && <Text style={styles.detailText}>Problemas de salud: {breed.health_issues}</Text>}
                  {breed.grooming_needs && <Text style={styles.detailText}>Aseo: {breed.grooming_needs}</Text>}
                  {breed.exercise_needs && <Text style={styles.detailText}>Ejercicio: {breed.exercise_needs}</Text>}
                </View>
              ))}
            </View>
          )}
        </View>
      )}

      {isMixedConfirmationNeeded && !mixedBreedInfo && (
        <View style={styles.mixedConfirmationContainer}>
          <Text style={styles.mixedConfirmationText}>{identificationResult?.message || "¿Tu mascota es mestiza? Por favor, introduce las razas que crees que están involucradas (separadas por comas):"}</Text>
          <TextInput
            style={styles.mixedBreedInput}
            placeholder="Ej: Labrador, Pastor Alemán"
            value={mixedBreedInput}
            onChangeText={setMixedBreedInput}
          />
          <Button title="Obtener Información de Mestizo" onPress={getMixedBreedDetails} disabled={isLoading} />
        </View>
      )}

      {mixedBreedInfo && (
        <View style={styles.resultContainer}>
          <Text style={styles.resultText}>Información Combinada de Razas Mestizas:</Text>
          <Text style={styles.combinedInfoText}>{mixedBreedInfo.combined_info}</Text>
          <Text style={styles.positiveMessageText}>{mixedBreedInfo.positive_message}</Text>
        </View>
      )}
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: {
    flexGrow: 1,
    alignItems: 'center',
    justifyContent: 'flex-start',
    padding: 20,
    backgroundColor: '#f0f0f0',
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    marginBottom: 20,
  },
  imagePreview: {
    width: 200,
    height: 200,
    resizeMode: 'contain',
    marginVertical: 20,
    borderWidth: 1,
    borderColor: '#ccc',
  },
  loadingIndicator: {
    marginVertical: 20,
  },
  resultContainer: {
    marginTop: 30,
    padding: 15,
    borderWidth: 1,
    borderColor: '#ddd',
    borderRadius: 10,
    backgroundColor: '#fff',
    alignItems: 'flex-start',
    width: '100%',
  },
  resultText: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 10,
  },
  messageText: {
    fontSize: 16,
    fontStyle: 'italic',
    marginBottom: 10,
  },
  breedDetailsContainer: {
    width: '100%',
    marginTop: 10,
  },
  detailItem: {
    marginBottom: 15,
    padding: 10,
    backgroundColor: '#f9f9f9',
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#eee',
  },
  detailTitle: {
    fontSize: 17,
    fontWeight: 'bold',
    marginBottom: 5,
  },
  detailText: {
    fontSize: 15,
    marginBottom: 3,
  },
  mixedConfirmationContainer: {
    marginTop: 30,
    padding: 15,
    borderWidth: 1,
    borderColor: '#ddd',
    borderRadius: 10,
    backgroundColor: '#fff',
    width: '100%',
  },
  mixedConfirmationText: {
    fontSize: 16,
    marginBottom: 10,
    textAlign: 'center',
  },
  mixedBreedInput: {
    borderWidth: 1,
    borderColor: '#ccc',
    borderRadius: 8,
    padding: 10,
    marginBottom: 10,
    width: '100%',
  },
  combinedInfoText: {
    fontSize: 16,
    marginBottom: 15,
  },
  positiveMessageText: {
    fontSize: 16,
    fontStyle: 'italic',
    color: '#28a745',
    textAlign: 'center',
  },
});

export default BreedIDScreen;
