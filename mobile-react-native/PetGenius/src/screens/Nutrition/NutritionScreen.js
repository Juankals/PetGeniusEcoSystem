import React from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  Image,
} from 'react-native';
import { RECIPES } from '../../data/nutritionData';

import { useTranslation } from 'react-i18next';

const RecipeCard = ({ recipe }) => (
  <View style={styles.card}>
    <Text style={styles.cardImage}>{recipe.image}</Text>
    <View style={styles.cardContent}>
      <Text style={styles.cardTitle}>{recipe.title}</Text>
      <Text style={styles.cardSubtitle}>Para: {recipe.petType} | Tiempo: {recipe.prepTime}</Text>
      
      <Text style={styles.contentHeader}>Ingredientes:</Text>
      {recipe.ingredients.map((item, index) => (
        <Text key={index} style={styles.listItem}>• {item}</Text>
      ))}

      <Text style={styles.contentHeader}>Instrucciones:</Text>
      {recipe.instructions.map((item, index) => (
        <Text key={index} style={styles.listItem}>{index + 1}. {item}</Text>
      ))}
    </View>
  </View>
);

const NutritionScreen = () => {
  const { t } = useTranslation();
  return (
    <ScrollView style={styles.container}>
      <Text style={styles.header}>{t('nutrition.header')}</Text>
      <View style={styles.listContainer}>
        {RECIPES.map((recipe) => (
          <RecipeCard key={recipe.id} recipe={recipe} />
        ))}
      </View>
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F8F9FA' },
  header: { fontSize: 28, fontWeight: 'bold', color: '#212529', padding: 20, paddingBottom: 10 },
  listContainer: { paddingHorizontal: 20, paddingBottom: 20 },
  card: {
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    overflow: 'hidden',
    marginBottom: 20,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  cardImage: {
    fontSize: 80,
    textAlign: 'center',
    padding: 20,
    backgroundColor: '#E9ECEF',
  },
  cardContent: { padding: 20 },
  cardTitle: { fontSize: 22, fontWeight: 'bold', color: '#343A40', marginBottom: 5 },
  cardSubtitle: { color: '#6C757D', marginBottom: 15 },
  contentHeader: { fontSize: 16, fontWeight: 'bold', color: '#495057', marginTop: 10, marginBottom: 5 },
  listItem: { fontSize: 14, color: '#495057', marginBottom: 3, lineHeight: 20 },
});

export default NutritionScreen;
