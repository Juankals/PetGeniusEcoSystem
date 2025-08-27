import { TRAINING_MODULES } from '../data/trainingData';
import { RECIPES } from '../data/nutritionData';

// Simula una llamada de red para obtener contenido que se actualizaría periódicamente
export const fetchContent = async () => {
  console.log("Fetching updated content from server...");
  await new Promise(resolve => setTimeout(resolve, 1500)); // Simular delay de red
  
  // En un caso real, esto sería una llamada a `fetch('https://api.petgenius.com/content')`
  return {
    trainingModules: TRAINING_MODULES,
    recipes: RECIPES,
  };
};
