import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import es from './locales/es/translation.json';
import en from './locales/en/translation.json';

i18n
  .use(initReactI18next) // Pasa i18n a react-i18next
  .init({
    compatibilityJSON: 'v3', // Para compatibilidad con React Native
    resources: {
      en: {
        translation: en,
      },
      es: {
        translation: es,
      },
    },
    lng: 'es', // Idioma por defecto
    fallbackLng: 'en', // Idioma de respaldo
    interpolation: {
      escapeValue: false, // No es necesario para React
    },
  });

export default i18n;
