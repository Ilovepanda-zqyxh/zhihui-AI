<template>
  <div class="theme-toggle-wrapper">
    <a-tooltip :content="themeStore.theme === 'dark' ? '切换到亮色模式' : '切换到暗黑模式'" position="bottom">
      <a-button type="text" class="theme-toggle-btn" @click="toggleTheme">
        <template #icon>
          <div class="icon-container">
            <Transition name="icon-switch" mode="out-in">
              <icon-sun-fill v-if="themeStore.theme === 'dark'" key="sun" class="theme-icon sun-icon" />
              <icon-moon-fill v-else key="moon" class="theme-icon moon-icon" />
            </Transition>
          </div>
        </template>
      </a-button>
    </a-tooltip>
  </div>
</template>

<script setup lang="ts">
import { useThemeStore } from '@/store/themeStore';

const themeStore = useThemeStore();
const toggleTheme = () => {
  themeStore.toggleTheme();
};
</script>

<style scoped>
.theme-toggle-wrapper {
  display: flex;
  align-items: center;
}

.theme-toggle-btn {
  color: var(--text-secondary);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.theme-toggle-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: radial-gradient(circle, var(--primary-light) 0%, transparent 70%);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  transition: all 0.4s ease;
}

.theme-toggle-btn:hover::before {
  width: 150%;
  height: 150%;
}

.theme-toggle-btn:hover {
  color: var(--primary);
  transform: rotate(15deg);
}

.theme-toggle-btn:active {
  transform: rotate(15deg) scale(0.95);
}

.icon-container {
  position: relative;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.theme-icon {
  font-size: 20px;
  position: absolute;
}

.sun-icon {
  color: #faad14;
  filter: drop-shadow(0 0 8px rgba(250, 173, 20, 0.5));
}

.moon-icon {
  color: #722ed1;
  filter: drop-shadow(0 0 8px rgba(114, 46, 209, 0.5));
}

.icon-switch-enter-active {
  animation: iconEnter 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.icon-switch-leave-active {
  animation: iconLeave 0.3s cubic-bezier(0.4, 0, 1, 1);
}

@keyframes iconEnter {
  0% {
    opacity: 0;
    transform: rotate(-90deg) scale(0.5);
  }
  100% {
    opacity: 1;
    transform: rotate(0deg) scale(1);
  }
}

@keyframes iconLeave {
  0% {
    opacity: 1;
    transform: rotate(0deg) scale(1);
  }
  100% {
    opacity: 0;
    transform: rotate(90deg) scale(0.5);
  }
}

:deep(.arco-btn-text) {
  background: transparent;
}
</style>
