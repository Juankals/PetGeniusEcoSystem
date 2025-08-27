import React from 'react';
import { View, StyleSheet } from 'react-native';

const ProgressBar = ({ current, total }) => {
  const progress = total > 0 ? (current / total) * 100 : 0;
  return (
    <View style={styles.progressContainer}>
      <View style={[styles.progressBar, { width: `${progress}%` }]} />
    </View>
  );
};

const styles = StyleSheet.create({
  progressContainer: { height: 10, backgroundColor: '#E9ECEF', borderRadius: 5, overflow: 'hidden' },
  progressBar: { height: '100%', backgroundColor: '#4CAF50', borderRadius: 5 },
});

export default ProgressBar;
