import React from 'react';

const ReactNative = {};

ReactNative.StyleSheet = {
  create: (styles) => styles,
};

ReactNative.View = 'View';
ReactNative.Text = 'Text';
ReactNative.Image = 'Image';
ReactNative.TouchableOpacity = 'TouchableOpacity';
ReactNative.Platform = {
  OS: 'ios',
  select: jest.fn((options) => options.ios),
};

ReactNative.AsyncStorage = {
  getItem: jest.fn(() => Promise.resolve(null)),
  setItem: jest.fn(() => Promise.resolve(null)),
  removeItem: jest.fn(() => Promise.resolve(null)),
  clear: jest.fn(() => Promise.resolve(null)),
};

ReactNative.NativeModules = {
  UIManager: {
    RCTView: {
      directEventTypes: {},
    },
  },
  RNGestureHandlerModule: {
    attachGestureHandler: jest.fn(),
    createGestureHandler: jest.fn(),
    dropGestureHandler: jest.fn(),
    updateGestureHandler: jest.fn(),
    State: { BEGAN: 'BEGAN', FAILED: 'FAILED', ACTIVE: 'ACTIVE', END: 'END' },
    Directions: { RIGHT: 1, LEFT: 2, UP: 4, DOWN: 8 },
  },
};

ReactNative.findNodeHandle = (component) => null;

module.exports = ReactNative;