import { useState, useEffect, useRef } from "react";

export function useDebounceCheck<T>(
  value: T | null,
  checkFn: (value: T) => Promise<boolean>,
  delay = 500
): { checking: boolean; exists: boolean } {
  const [checking, setChecking] = useState(false);
  const [exists, setExists] = useState(false);
  const checkFnRef = useRef(checkFn);
  checkFnRef.current = checkFn;

  useEffect(() => {
    const isEmpty = value === null || value === 0 || value === "";
    if (isEmpty) {
      setExists(false);
      setChecking(false);
      return;
    }

    setChecking(true);

    const timer = setTimeout(async () => {
      try {
        const result = await checkFnRef.current(value);
        setExists(result);
      } catch {
        setExists(false);
      } finally {
        setChecking(false);
      }
    }, delay);

    return () => {
      clearTimeout(timer);
    };
  }, [value, delay]);

  return { checking, exists };
}
