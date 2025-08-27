export const NativeModule = new Proxy(
  {},
  {
    get(target, prop) {
      if (prop === '__esModule') {
        return false;
      }
      return jest.fn();
    },
  }
);
export const requireNativeModule = (moduleName) => NativeModule;
export const Platform = {
  OS: 'ios',
  select: jest.fn((options) => options.ios),
};
export const CodedError = class CodedError extends Error {};