import React, { useState, useEffect } from 'react';
import { View, Text, ScrollView, ActivityIndicator, StyleSheet } from 'react-native';
import { getLegalDocument } from '../api/client';

const LegalScreen = ({ route }) => {
  const { documentName } = route.params;
  const [content, setContent] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchDocument = async () => {
      try {
        const docContent = await getLegalDocument(documentName);
        setContent(docContent);
      } catch (e) {
        setError('Failed to load document. Please try again later.');
      } finally {
        setLoading(false);
      }
    };

    fetchDocument();
  }, [documentName]);

  if (loading) {
    return <ActivityIndicator size="large" style={styles.centered} />;
  }

  if (error) {
    return <Text style={styles.error}>{error}</Text>;
  }

  return (
    <ScrollView style={styles.container}>
      <Text>{content}</Text>
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: {
    padding: 16,
  },
  centered: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  error: {
    textAlign: 'center',
    marginTop: 20,
    color: 'red',
  },
});

export default LegalScreen;
