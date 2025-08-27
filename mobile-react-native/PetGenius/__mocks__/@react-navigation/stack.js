import React from 'react';

export const createStackNavigator = jest.fn(() => ({
  Navigator: ({ children }) => <>{children}</>,
  Screen: ({ children }) => <>{children}</>,
}));