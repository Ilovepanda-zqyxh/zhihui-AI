<template>
  <div id="basicLayout">
    <div class="loading-bar" :class="{ 'loading': isLoading }"></div>
    <a-layout style="min-height: 100vh">
      <a-layout-header class="header">
        <GlobalHeader />
      </a-layout-header>
      <a-layout-content class="content">
        <router-view v-slot="{ Component, route }">
          <transition :name="transitionName" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" :key="route.fullPath" class="page-component" />
            </keep-alive>
          </transition>
        </router-view>
      </a-layout-content>
      <a-layout-footer class="footer">
        <div class="footer-content">
          <div class="footer-links">
            <a href="https://github.com/xuh" target="_blank" rel="noopener" class="footer-link">
              <icon-github />
            </a>
          </div>
          <div class="footer-text">
            <p>智慧答题 AI 答题应用平台</p>
            <p class="copyright">Copyright 2024 xuh. All rights reserved.</p>
          </div>
        </div>
      </a-layout-footer>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from "vue";
import { useRouter, useRoute } from "vue-router";
import GlobalHeader from "@/components/GlobalHeader.vue";

const router = useRouter();
const route = useRoute();
const isLoading = ref(false);
const cachedViews: string[] = [];
const transitionName = ref("fade-slide-right");

let loadingTimer: number | null = null;

const startLoading = () => {
  if (loadingTimer) clearTimeout(loadingTimer);
  isLoading.value = true;
};

const stopLoading = () => {
  loadingTimer = window.setTimeout(() => {
    isLoading.value = false;
  }, 100);
};

watch(
  () => route.path,
  (to, from) => {
    const toDepth = to.split("/").length;
    const fromDepth = from ? from.split("/").length : 0;
    transitionName.value = toDepth < fromDepth ? "fade-slide-left" : "fade-slide-right";
  }
);

onMounted(() => {
  router.beforeEach((to, from, next) => {
    startLoading();
    next();
  });

  router.afterEach(() => {
    stopLoading();
  });

  router.onError(() => {
    stopLoading();
  });
});

onUnmounted(() => {
  if (loadingTimer) clearTimeout(loadingTimer);
});
</script>

<style scoped>
#basicLayout {
  background: var(--bg-secondary);
}

.loading-bar {
  position: fixed;
  top: 0;
  left: 0;
  width: 0;
  height: 3px;
  background: linear-gradient(90deg, var(--primary), var(--primary-hover), var(--primary));
  z-index: 9999;
  transition: width 0.3s ease;
}

.loading-bar.loading {
  width: 100%;
  animation: loading 1.5s ease-in-out infinite;
}

@keyframes loading {
  0% {
    width: 0%;
    left: 0;
  }
  50% {
    width: 70%;
    left: 15%;
  }
  100% {
    width: 0%;
    left: 100%;
  }
}

#basicLayout .header {
  background: var(--bg-primary);
  border-bottom: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0 24px;
  animation: fadeInDown 0.5s ease;
}

#basicLayout .content {
  max-width: 1400px;
  width: 100%;
  box-sizing: border-box;
  margin: 0 auto;
  padding: 24px;
  min-height: calc(100vh - 64px - 120px);
}

.page-component {
  animation: fadeIn 0.3s ease;
}

#basicLayout .footer {
  background: var(--bg-primary);
  border-top: 1px solid var(--border-light);
  padding: 24px;
  animation: fadeInUp 0.5s ease;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.footer-links {
  display: flex;
  gap: 16px;
}

.footer-link {
  color: var(--text-muted);
  font-size: 20px;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: var(--radius-full);
  background: var(--bg-secondary);
}

.footer-link:hover {
  color: var(--primary);
  background: var(--primary-light);
  transform: translateY(-3px) rotate(360deg);
}

.footer-text {
  text-align: center;
}

.footer-text p {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
}

.footer-text .copyright {
  font-size: 12px;
  color: var(--text-muted);
  margin-top: 4px;
}

/* Page transition animations */
.fade-slide-right-enter-active,
.fade-slide-right-leave-active,
.fade-slide-left-enter-active,
.fade-slide-left-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-right-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.fade-slide-right-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-slide-left-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-slide-left-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  #basicLayout .content {
    padding: 16px;
  }
  
  #basicLayout .header {
    padding: 0 16px;
  }
}
</style>
