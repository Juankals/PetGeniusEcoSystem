module.exports = {
  transform: {
    '^.+\\.(js|jsx|ts|tsx)$': 'babel-jest',
  },
  transformIgnorePatterns: [
    'node_modules/(?!(jest-)?react-native|@react-native|@react-native-community|@react-navigation|expo(nent)?|@expo(nent)?/.*|react-navigation|@unimodules/.*|unimodules|sentry-expo|native-base|react-native-svg)'
  ],
  moduleNameMapper: {
    "^react-native$": "<rootDir>/__mocks__/react-native.js",
    "^react-native/Libraries/(.*)": "<rootDir>/__mocks__/react-native/Libraries/$1",
    "^react-native-reanimated$": "<rootDir>/__mocks__/react-native-reanimated.js",
  },
  setupFilesAfterEnv: ["<rootDir>/jest.setup.js"],
};