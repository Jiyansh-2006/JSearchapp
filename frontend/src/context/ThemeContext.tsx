import React, { createContext, useContext, useEffect, useState } from 'react';

type Theme = 'light' | 'dark' | 'system';

interface ThemeContextType {
  theme: Theme;
  setTheme: (theme: Theme) => void;
  isDark: boolean;
}

const ThemeContext = createContext<ThemeContextType | undefined>(undefined);

export const ThemeProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [theme, setThemeState] = useState<Theme>(() => {
    try {
      const saved = localStorage.getItem('jsearch_theme');
      return saved === 'light' || saved === 'dark' || saved === 'system'
        ? saved
        : 'dark';
    } catch {
      return 'dark';
    }
  });

  const [isDark, setIsDark] = useState<boolean>(true);

  useEffect(() => {
    const root = document.documentElement;
    const colorScheme = window.matchMedia('(prefers-color-scheme: dark)');
    const applyTheme = () => {
      const computedDark =
        theme === 'system' ? colorScheme.matches : theme === 'dark';
      setIsDark(computedDark);
      root.classList.toggle('dark', computedDark);
      root.style.colorScheme = computedDark ? 'dark' : 'light';
      document
        .querySelector('meta[name="theme-color"]')
        ?.setAttribute('content', computedDark ? '#0a0a0c' : '#f8fafc');
    };

    applyTheme();
    colorScheme.addEventListener('change', applyTheme);

    try {
      localStorage.setItem('jsearch_theme', theme);
    } catch {
      // ignore
    }

    return () => colorScheme.removeEventListener('change', applyTheme);
  }, [theme]);

  const setTheme = (newTheme: Theme) => {
    setThemeState(newTheme);
  };

  return (
    <ThemeContext.Provider value={{ theme, setTheme, isDark }}>
      {children}
    </ThemeContext.Provider>
  );
};

export const useTheme = () => {
  const context = useContext(ThemeContext);
  if (!context) {
    throw new Error('useTheme must be used within a ThemeProvider');
  }
  return context;
};
