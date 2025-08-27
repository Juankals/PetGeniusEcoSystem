export const launchImageLibraryAsync = jest.fn(() => Promise.resolve({ cancelled: true }));
export const requestMediaLibraryPermissionsAsync = jest.fn(() => Promise.resolve({ status: 'granted' }));
export const MediaTypeOptions = {
  All: 'All',
  Images: 'Images',
  Videos: 'Videos',
};
