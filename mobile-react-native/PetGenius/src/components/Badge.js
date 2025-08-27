import React from 'react';
import { View, Text, StyleSheet } from 'react-native';

const Badge = ({ badge }) => (
  <View style={styles.badge}>
    <Text style={styles.badgeIcon}>{badge.icon}</Text>
    <Text style={styles.badgeName}>{badge.name}</Text>
  </View>
);

const styles = StyleSheet.create({
  badge: { alignItems: 'center', marginRight: 20, marginBottom: 10 },
  badgeIcon: { fontSize: 40 },
  badgeName: { color: '#6C757D', marginTop: 5 },
});

export default Badge;
