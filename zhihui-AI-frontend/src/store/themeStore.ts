import { defineStore } from 'pinia';
import { ref, watch } from 'vue';

export type ThemeMode = 'light' | 'dark';

export const useThemeStore = defineStore('theme', () => {
  const theme = ref<ThemeMode>((localStorage.getItem('theme') as ThemeMode) || 'light');

  const setTheme = (newTheme: ThemeMode) => {
    theme.value = newTheme
    localStorage.setItem('theme', newTheme);
    applyTheme(newTheme);
  };

  const toggleTheme = () => {
    const newTheme = theme.value === 'light' ? 'dark' : 'light';

    if (!document.startViewTransition) {
      document.documentElement.style.transition = 'background-color 0.3s ease, color 0.3s ease';
      document.body.style.transition = 'background-color 0.3s ease, color 0.3s ease';
      setTheme(newTheme);
      return;
    }

    const transition = document.startViewTransition(() => {
      applyTheme(newTheme);
      theme.value = newTheme;
      localStorage.setItem('theme', newTheme);
    });

    transition.ready.then(() => {
      const centerX = window.innerWidth - 40;
      const centerY = 40;
      const radius = Math.hypot(
        Math.max(centerX, window.innerWidth - centerX),
        Math.max(centerY, window.innerHeight - centerY)
      );

      const isDarkToLight = theme.value === 'light';

      document.documentElement.animate(
        {
          clipPath: isDarkToLight
            ? [
              `circle(${radius}px at ${centerX}px ${centerY}px)`,
              `circle(0px at ${centerX}px ${centerY}px)`,
            ]
            : [
              `circle(0px at ${centerX}px ${centerY}px)`,
              `circle(${radius}px at ${centerX}px ${centerY}px)`,
            ],
        },
        {
          duration: 500,
          easing: 'ease-in-out',
          pseudoElement: isDarkToLight
            ? '::view-transition-old(root)'
            : '::view-transition-new(root)',
        }
      );
    });
  };

  const applyTheme = (themeMode: ThemeMode) => {
    if (themeMode === 'dark') {
      document.body.setAttribute('arco-theme', 'dark');
      document.documentElement.classList.add('dark');
      document.documentElement.setAttribute('data-theme', 'dark');
    } else {
      document.body.removeAttribute('arco-theme');
      document.documentElement.classList.remove('dark');
      document.documentElement.setAttribute('data-theme', 'light');
    }
  };

  watch(theme, (newTheme) => {
    applyTheme(newTheme);
  }, { immediate: true });

  return { theme, setTheme, toggleTheme };
});

declare global {
  interface Document {
    startViewTransition?: (callback: () => void) => ViewTransition;
  }

  interface ViewTransition {
    ready: Promise<void>;
    finished: Promise<void>;
    updateCallbackDone: Promise<void>;
    skipTransition: () => void;
  }
}
