import React from 'react';
import { createStackNavigator } from '@react-navigation/stack';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { useTranslation } from 'react-i18next';
import { Text } from 'react-native';

// Screens
import TrainingScreen from '../screens/Training/TrainingScreen';
import NutritionScreen from '../screens/Nutrition/NutritionScreen';
import BreedIDScreen from '../screens/BreedID/BreedIDScreen';
import AssistantScreen from '../screens/Assistant/AssistantScreen';
import LegalScreen from '../screens/LegalScreen'; // Importar la nueva pantalla

const Tab = createBottomTabNavigator();
const Stack = createStackNavigator();

// Tab Navigator (el que ya tenías)
const MainTabNavigator = () => {
  const { t } = useTranslation();
  return (
    <Tab.Navigator
      screenOptions={({ route }) => ({
        tabBarIcon: ({ focused, color, size }) => {
          let iconName;
          if (route.name === t('navigation.training')) {
            iconName = '🏋️‍♂️';
          } else if (route.name === t('navigation.nutrition')) {
            iconName = '🍲';
          } else if (route.name === t('navigation.breedID')) {
            iconName = '🧬';
          } else if (route.name === t('navigation.assistant')) {
            iconName = '🤖';
          }
          return <Text style={{ fontSize: size }}>{iconName}</Text>;
        },
        tabBarActiveTintColor: '#007BFF',
        tabBarInactiveTintColor: 'gray',
        headerShown: false,
      })}
    >
      <Tab.Screen name={t('navigation.training')} component={TrainingScreen} />
      <Tab.Screen name={t('navigation.nutrition')} component={NutritionScreen} />
      <Tab.Screen name={t('navigation.breedID')} component={BreedIDScreen} />
      <Tab.Screen name={t('navigation.assistant')} component={AssistantScreen} />
    </Tab.Navigator>
  );
};

// Stack Navigator (el nuevo navegador principal)
const AppNavigator = () => {
  return (
    <Stack.Navigator>
      <Stack.Screen 
        name="MainTabs" 
        component={MainTabNavigator} 
        options={{ headerShown: false }} 
      />
      <Stack.Screen 
        name="Legal"
        component={LegalScreen} 
        options={({ route }) => ({ title: route.params.documentTitle || 'Legal' })} // Título dinámico
      />
    </Stack.Navigator>
  );
};

export default AppNavigator;