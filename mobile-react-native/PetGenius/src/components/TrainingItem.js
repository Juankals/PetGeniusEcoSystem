import React from 'react';
import { View, Text, StyleSheet, TouchableOpacity } from 'react-native';

const TrainingItem = ({ item }) => (
  <TouchableOpacity style={styles.trainingItem}>
    <Text style={styles.itemIcon}>{item.icon}</Text>
    <View style={styles.itemTextContainer}>
      <Text style={styles.itemTitle}>{item.title}</Text>
      <Text style={styles.itemCategory}>{item.category}</Text>
    </View>
    <Text style={styles.itemDuration}>{item.duration}</Text>
  </TouchableOpacity>
);

const styles = StyleSheet.create({
  trainingItem: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#FFFFFF',
    padding: 15,
    borderRadius: 10,
    marginBottom: 10,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
    elevation: 2,
  },
  itemIcon: { fontSize: 24, marginRight: 15 },
  itemTextContainer: { flex: 1 },
  itemTitle: { fontSize: 16, fontWeight: 'bold', color: '#343A40' },
  itemCategory: { color: '#6C757D' },
  itemDuration: { color: '#ADB5BD' },
});

export default TrainingItem;
