export const createAnimatedComponent = (Component) => Component;
export const useSharedValue = (value) => ({ value });
export const useAnimatedStyle = (style) => style();
export const withTiming = (value) => value;
export const withSpring = (value) => value;
export const Easing = {
  linear: (t) => t,
  ease: (t) => t,
};
export const runOnJS = (fn) => fn;
export const runOnUI = (fn) => fn;
export const interpolate = (value, input, output) => value;
export const Extrapolate = { CLAMP: 'clamp' };
export const useAnimatedGestureHandler = (handlers) => handlers;
export const useAnimatedReaction = (prepare, react) => {};
export const useDerivedValue = (factory) => ({ value: factory() });
export const useAnimatedScrollHandler = (handler) => handler;
export const useAnimatedProps = (props) => props();
export const useAnimatedRef = () => ({ current: null });
export const useAnimatedSensor = (type, interval) => ({});
export const useFrameCallback = (callback) => {};
export const useWorkletCallback = (callback) => callback;
export const useScrollViewOffset = (ref) => ({ value: 0 });
export const useAnimatedKeyboard = () => ({ height: { value: 0 }, progress: { value: 0 } });
export const useAnimatedProps = (props) => props();
export const useAnimatedStyle = (style) => style();
export const useDerivedValue = (factory) => ({ value: factory() });
export const useSharedValue = (value) => ({ value });
export const withTiming = (value) => value;
export const withSpring = (value) => value;
export const Easing = {
  linear: (t) => t,
  ease: (t) => t,
};
export const runOnJS = (fn) => fn;
export const runOnUI = (fn) => fn;
export const interpolate = (value, input, output) => value;
export const Extrapolate = { CLAMP: 'clamp' };
export const useAnimatedGestureHandler = (handlers) => handlers;
export const useAnimatedReaction = (prepare, react) => {};
export const useDerivedValue = (factory) => ({ value: factory() });
export const useAnimatedScrollHandler = (handler) => handler;
export const useAnimatedProps = (props) => props();
export const useAnimatedRef = () => ({ current: null });
export const useAnimatedSensor = (type, interval) => ({});
export const useFrameCallback = (callback) => {};
export const useWorkletCallback = (callback) => callback;
export const useScrollViewOffset = (ref) => ({ value: 0 });
export const useAnimatedKeyboard = () => ({ height: { value: 0 }, progress: { value: 0 } });
