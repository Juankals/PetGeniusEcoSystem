import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  Button,
  ActivityIndicator,
} from 'react-native';
import { useTranslation } from 'react-i18next';
import { USER_PROGRESS } from '../../data/trainingData'; // Dejamos el progreso del usuario como local
import { fetchContent } from '../../api/content';
import ProgressBar from '../../components/ProgressBar';
import Badge from '../../components/Badge';
import TrainingItem from '../../components/TrainingItem';

const TrainingScreen = () => {
  const { t, i18n } = useTranslation();
  const [content, setContent] = useState({ modules: [], isLoading: true });
  const { completedExercises, totalExercises, badges } = USER_PROGRESS;

  useEffect(() => {
    const loadContent = async () => {
      const data = await fetchContent();
      setContent({ modules: data.trainingModules, isLoading: false });
    };
    loadContent();
  }, []);

  if (content.isLoading) {
    return <ActivityIndicator style={{ flex: 1 }} size="large" />;
  }

  return (
    <ScrollView style={styles.container}>
      <View style={styles.headerContainer}>
        <Text style={styles.header}>{t('training.header')}</Text>
        <View style={styles.langSwitcher}>
          <Button title="ES" onPress={() => i18n.changeLanguage('es')} />
          <Button title="EN" onPress={() => i18n.changeLanguage('en')} />
        </View>
      </View>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>{t('training.progressTitle')}</Text>
        <Text style={styles.progressText}>
          {t('training.progressText', { completed: completedExercises, total: content.modules.length })}
        </Text>
        <ProgressBar current={completedExercises} total={content.modules.length} />
      </View>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>{t('training.badgesTitle')}</Text>
        <View style={styles.badgeContainer}>
          {badges.map((badge) => (
            <Badge key={badge.id} badge={badge} />
          ))}
        </View>
      </View>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>{t('training.challengeTitle')}</Text>
        <TrainingItem item={content.modules[2]} />
      </View>

      <View style={styles.section}>
        <Text style={styles.sectionTitle}>{t('training.exploreTitle')}</Text>
        {content.modules.map((item) => (
          <TrainingItem key={item.id} item={item} />
        ))}
      </View>
    </ScrollView>
  );
};

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F8F9FA' },
  headerContainer: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', padding: 20 },
  header: { fontSize: 28, fontWeight: 'bold', color: '#212529' },
  langSwitcher: { flexDirection: 'row' },
  section: { marginBottom: 20, paddingHorizontal: 20 },
  sectionTitle: { fontSize: 20, fontWeight: '600', color: '#495057', marginBottom: 15 },
  progressText: { textAlign: 'right', color: '#6C757D', marginBottom: 5 },
  badgeContainer: { flexDirection: 'row', flexWrap: 'wrap' },
});

export default TrainingScreen;
