import React from 'react';
import { render } from '@testing-library/react-native';
import App from '../App';
import AsyncStorage from '@react-native-async-storage/async-storage';

jest.mock('react-native-reanimated', () => require('react-native-reanimated/mock'));

// Mock de AsyncStorage para simular que no hay token
jest.mock('@react-native-async-storage/async-storage', () => ({
  getItem: jest.fn().mockResolvedValue(null),
}));

// Mock del LoginScreen para simplificar el test
jest.mock('../src/screens/LoginScreen', () => 'LoginScreen');

describe('<App />', () => {
  it('renders LoginScreen when no auth token is present', async () => {
    const { findByText } = render(<App />);
    
    // Esperamos a que el componente se actualice después de leer AsyncStorage
    const loginScreen = await findByText('LoginScreen');
    
    expect(loginScreen).toBeTruthy();
  });
});