global.__DEV__ = true;
process.env.EXPO_OS = 'ios';

global.fetch = jest.fn(() =>
  Promise.resolve({
    ok: true,
    json: () => Promise.resolve({}),
  })
);
