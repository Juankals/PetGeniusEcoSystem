import React, { useState } from 'react';
import { View, Text, Button, StyleSheet, Modal, Pressable } from 'react-native';
import { useNavigation } from '@react-navigation/native';

// Un componente Checkbox simple
const Checkbox = ({ value, onValueChange }) => (
  <Pressable onPress={() => onValueChange(!value)} style={styles.checkboxBase}>
    {value && <View style={styles.checkboxChecked} />}
  </Pressable>
);

const AcceptanceModal = ({ visible, onAccept }) => {
  const [isChecked, setIsChecked] = useState(false);
  const navigation = useNavigation();

  const handleAccept = () => {
    if (isChecked) {
      onAccept();
    }
  };

  const openDocument = (documentName, documentTitle) => {
    navigation.navigate('Legal', { documentName, documentTitle });
  };

  return (
    <Modal visible={visible} transparent={true} animationType="slide">
      <View style={styles.modalContainer}>
        <View style={styles.modalContent}>
          <Text style={styles.title}>Antes de continuar</Text>
          <Text style={styles.description}>
            Para usar PetGenius, debes aceptar nuestros Términos de Servicio y nuestra Política de Privacidad.
          </Text>
          
          <View style={styles.checkboxContainer}>
            <Checkbox value={isChecked} onValueChange={setIsChecked} />
            <View style={{flex: 1}}> 
              <Text style={styles.label}>
                He leído y acepto los {' '}
                <Text style={styles.link} onPress={() => openDocument('terms_of_service', 'Términos de Servicio')}>Términos de Servicio</Text>
                {' y la '}
                <Text style={styles.link} onPress={() => openDocument('privacy_policy', 'Política de Privacidad')}>Política de Privacidad</Text>.
              </Text>
            </View>
          </View>

          <Button title="Continuar" onPress={handleAccept} disabled={!isChecked} />
        </View>
      </View>
    </Modal>
  );
};

const styles = StyleSheet.create({
  modalContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: 'rgba(0, 0, 0, 0.5)',
  },
  modalContent: {
    backgroundColor: 'white',
    padding: 20,
    borderRadius: 10,
    width: '90%',
    alignItems: 'center',
  },
  title: {
    fontSize: 20,
    fontWeight: 'bold',
    marginBottom: 10,
  },
  description: {
    fontSize: 16,
    textAlign: 'center',
    marginBottom: 20,
  },
  checkboxContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    marginBottom: 20,
    width: '100%',
  },
  checkboxBase: {
    width: 24,
    height: 24,
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 2,
    borderColor: '#007BFF',
    borderRadius: 4,
    marginRight: 10,
  },
  checkboxChecked: {
    width: 14,
    height: 14,
    backgroundColor: '#007BFF',
  },
  label: {
    fontSize: 14,
  },
  link: {
    color: '#007BFF',
    textDecorationLine: 'underline',
  },
});

export default AcceptanceModal;
