import React, { useState, useEffect } from 'react';
import { NavigationContainer } from '@react-navigation/native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import AppNavigator from './src/navigation/AppNavigator';
import AcceptanceModal from './src/screens/AcceptanceModal';
import LoginScreen from './src/screens/LoginScreen';
import { acceptTerms } from './src/api/client';
import './src/i18n';

const AUTH_TOKEN_KEY = 'auth_token';
const TERMS_ACCEPTED_KEY = 'terms_accepted';

const App = () => {
  const [authToken, setAuthToken] = useState(null);
  const [termsAccepted, setTermsAccepted] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const bootstrapApp = async () => {
      try {
        const token = await AsyncStorage.getItem(AUTH_TOKEN_KEY);
        if (token) {
          setAuthToken(token);
          const terms = await AsyncStorage.getItem(TERMS_ACCEPTED_KEY);
          if (terms) {
            setTermsAccepted(true);
          }
        }
      } catch (e) {
        console.error('Failed to load app state.', e);
      }
      setLoading(false);
    };

    bootstrapApp();
  }, []);

  const handleLoginSuccess = async () => {
    const token = await AsyncStorage.getItem(AUTH_TOKEN_KEY);
    setAuthToken(token);
  };

  const handleAccept = async () => {
    try {
      await acceptTerms('terms_of_service', authToken);
      await acceptTerms('privacy_policy', authToken);

      await AsyncStorage.setItem(TERMS_ACCEPTED_KEY, 'true');
      setTermsAccepted(true);
    } catch (error) {
      console.error('Failed to accept terms:', error);
    }
  };

  if (loading) {
    return null; // O un splash screen
  }

  if (!authToken) {
    return <LoginScreen onLoginSuccess={handleLoginSuccess} />;
  }

  return (
    <NavigationContainer>
      <AppNavigator />
      {!termsAccepted && <AcceptanceModal visible={!termsAccepted} onAccept={handleAccept} />}
    </NavigationContainer>
  );
};

export default App;