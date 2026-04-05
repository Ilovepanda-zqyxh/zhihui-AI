<template>
  <div id="userLoginPage">
    <div class="login-wrapper">
      <div class="login-left">
        <div class="bg-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
          <div class="shape shape-3"></div>
        </div>
        <div class="brand-section animate-fadeInDown">
          <img src="@/assets/Logo.png" alt="Logo" class="brand-logo" />
          <h1 class="brand-title">智慧 AI 答题平台</h1>
          <p class="brand-desc">探索知识，发现自我，开启智能答题之旅</p>
        </div>
        <div class="animation-section animate-fadeIn delay-300">
          <div ref="loginAnimationContainer" class="lottie-animation"></div>
        </div>
        <div class="features">
          <div class="feature-item animate-fadeInUp" style="animation-delay: 400ms">
            <icon-check-circle class="feature-icon" />
            <span>海量题库</span>
          </div>
          <div class="feature-item animate-fadeInUp" style="animation-delay: 500ms">
            <icon-check-circle class="feature-icon" />
            <span>AI 智能评分</span>
          </div>
          <div class="feature-item animate-fadeInUp" style="animation-delay: 600ms">
            <icon-check-circle class="feature-icon" />
            <span>个性化分析</span>
          </div>
        </div>
      </div>

      <div class="login-right">
        <div class="form-container animate-scaleIn">
          <div class="form-header">
            <h2 class="form-title">欢迎回来</h2>
            <p class="form-subtitle">请登录您的账号继续探索</p>
          </div>

          <a-form
            :model="form"
            layout="vertical"
            @submit="handleSubmit"
            class="login-form"
          >
            <a-form-item field="userAccount" hide-label class="form-item-animated" style="animation-delay: 100ms">
              <a-input
                v-model="form.userAccount"
                placeholder="请输入账号"
                size="large"
                allow-clear
              >
                <template #prefix>
                  <icon-user class="input-icon" />
                </template>
              </a-input>
            </a-form-item>

            <a-form-item field="userPassword" hide-label class="form-item-animated" style="animation-delay: 200ms">
              <a-input-password
                v-model="form.userPassword"
                placeholder="请输入密码"
                size="large"
                allow-clear
              >
                <template #prefix>
                  <icon-lock class="input-icon" />
                </template>
              </a-input-password>
            </a-form-item>

            <a-form-item class="form-item-animated" style="animation-delay: 300ms">
              <a-button
                type="primary"
                html-type="submit"
                long
                size="large"
                :loading="loading"
                class="submit-btn"
              >
                <template #icon v-if="!loading">
                  <icon-right />
                </template>
                登录
              </a-button>
            </a-form-item>

            <div class="form-footer form-item-animated" style="animation-delay: 400ms">
              <span class="footer-text">还没有账号？</span>
              <a-link href="/user/register" class="footer-link">立即注册</a-link>
            </div>
          </a-form>

          <a-divider class="divider form-item-animated" style="animation-delay: 500ms">
            <span class="divider-text">其他登录方式</span>
          </a-divider>

          <div class="social-login form-item-animated" style="animation-delay: 600ms">
            <a-button class="social-btn" shape="circle" size="large">
              <icon-github />
            </a-button>
            <a-button class="social-btn" shape="circle" size="large">
              <icon-wechat />
            </a-button>
            <a-button class="social-btn" shape="circle" size="large">
              <icon-qq />
            </a-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted, ref } from "vue";
import API from "@/api";
import { userLoginUsingPost } from "@/api/userController";
import { useLoginUserStore } from "@/store/userStore";
import message from "@arco-design/web-vue/es/message";
import { useRouter } from "vue-router";
import lottie from "lottie-web";
import loginAnimationData from "@/assets/Login.json";
import { IconUser, IconLock, IconCheckCircle, IconGithub, IconWechat, IconQq, IconRight } from "@arco-design/web-vue/es/icon";

const loginUserStore = useLoginUserStore();
const router = useRouter();
const loginAnimationContainer = ref<HTMLElement | null>(null);
const loading = ref(false);

const form = reactive({
  userAccount: "",
  userPassword: "",
} as API.UserLoginRequest);

const handleSubmit = async () => {
  loading.value = true;
  try {
    const res = await userLoginUsingPost(form);
    if (res.data.code === 0) {
      await loginUserStore.fetchLoginUser();
      message.success("登录成功");
      router.push({
        path: "/",
        replace: true,
      });
    } else {
      message.error("登录失败，" + res.data.message);
    }
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  if (loginAnimationContainer.value) {
    lottie.loadAnimation({
      container: loginAnimationContainer.value,
      renderer: "svg",
      loop: true,
      autoplay: true,
      animationData: loginAnimationData,
    });
  }
});
</script>

<style scoped>
#userLoginPage {
  min-height: 100vh;
  display: flex;
  background: linear-gradient(135deg, #f0f5ff 0%, #e6f4ff 100%);
  overflow: hidden;
}

.login-wrapper {
  display: flex;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  min-height: 100vh;
}

.login-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 40px;
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  color: white;
  position: relative;
  overflow: hidden;
}

.bg-shapes {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.shape-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
  animation: float 8s ease-in-out infinite;
}

.shape-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  right: -50px;
  animation: float 6s ease-in-out infinite reverse;
  animation-delay: 1s;
}

.shape-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  right: 10%;
  animation: float 7s ease-in-out infinite;
  animation-delay: 2s;
}

.brand-section {
  margin-bottom: 24px;
  position: relative;
  z-index: 1;
}

.brand-logo {
  height: 60px;
  margin-bottom: 16px;
  transition: transform var(--transition-normal);
}

.brand-logo:hover {
  transform: scale(1.05) rotate(-5deg);
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  color: white;
}

.brand-desc {
  font-size: 16px;
  opacity: 0.9;
  line-height: 1.6;
}

.animation-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 24px 0;
  position: relative;
  z-index: 1;
}

.lottie-animation {
  width: 100%;
  max-width: 360px;
  height: auto;
}

.features {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
  position: relative;
  z-index: 1;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  opacity: 0.9;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: var(--radius-full);
  backdrop-filter: blur(4px);
  transition: all var(--transition-fast);
}

.feature-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

.feature-icon {
  font-size: 18px;
}

.login-right {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: var(--bg-primary);
}

.form-container {
  width: 100%;
  max-width: 400px;
}

.form-header {
  text-align: center;
  margin-bottom: 32px;
}

.form-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.form-subtitle {
  font-size: 14px;
  color: var(--text-secondary);
}

.login-form {
  margin-bottom: 24px;
}

.form-item-animated {
  opacity: 0;
  animation: fadeInUp 0.5s ease forwards;
}

.input-icon {
  transition: all var(--transition-fast);
}

:deep(.arco-input:focus-within) .input-icon,
:deep(.arco-input-password:focus-within) .input-icon {
  color: var(--primary);
  transform: scale(1.1);
}

.submit-btn {
  font-weight: 500;
  margin-top: 8px;
  position: relative;
  overflow: hidden;
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.submit-btn:hover::before {
  left: 100%;
}

.form-footer {
  text-align: center;
}

.footer-text {
  font-size: 14px;
  color: var(--text-muted);
}

.footer-link {
  font-size: 14px;
  font-weight: 500;
  transition: all var(--transition-fast);
}

.footer-link:hover {
  transform: translateX(4px);
}

.divider {
  margin: 24px 0;
}

.divider-text {
  font-size: 12px;
  color: var(--text-muted);
  padding: 0 16px;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.social-btn {
  background: var(--bg-secondary);
  border: 1px solid var(--border);
  color: var(--text-secondary);
  transition: all var(--transition-fast);
}

.social-btn:hover {
  background: var(--primary-light);
  border-color: var(--primary);
  color: var(--primary);
  transform: translateY(-4px) rotate(10deg);
}

@media (max-width: 900px) {
  .login-wrapper {
    flex-direction: column;
  }

  .login-left {
    padding: 24px;
    min-height: auto;
  }

  .brand-logo {
    height: 48px;
  }

  .brand-title {
    font-size: 24px;
  }

  .animation-section {
    display: none;
  }

  .features {
    justify-content: center;
  }

  .login-right {
    padding: 24px;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(5deg);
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

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.animate-fadeInDown {
  animation: fadeInDown 0.6s ease forwards;
}

.animate-fadeInUp {
  opacity: 0;
  animation: fadeInUp 0.5s ease forwards;
}

.animate-fadeIn {
  opacity: 0;
  animation: fadeIn 0.5s ease forwards;
}

.animate-scaleIn {
  animation: scaleIn 0.5s ease forwards;
}

.delay-300 {
  animation-delay: 300ms;
}

/* 暗黑模式 */
.dark .login-left {
  background: linear-gradient(135deg, var(--primary-dark) 0%, #0a1a3a 100%);
}

.dark .login-right {
  background: var(--bg-primary);
}

.dark .form-title {
  color: var(--text-primary);
}

.dark .form-subtitle {
  color: var(--text-secondary);
}

.dark :deep(.arco-input),
.dark :deep(.arco-input-password .arco-input) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input:hover),
.dark :deep(.arco-input-password:hover .arco-input) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-input:focus-within),
.dark :deep(.arco-input-password:focus-within .arco-input) {
  border-color: var(--primary) !important;
  box-shadow: 0 0 0 3px rgba(60, 126, 255, 0.2) !important;
}

.dark :deep(.arco-input::placeholder) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-input-prefix) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-input-password-eye-icon) {
  color: var(--text-muted) !important;
}

.dark .footer-text {
  color: var(--text-muted);
}

.dark .divider-text {
  color: var(--text-muted);
}

.dark .social-btn {
  background: var(--bg-secondary);
  border-color: var(--border);
  color: var(--text-secondary);
}

.dark .social-btn:hover {
  background: var(--primary-light);
  border-color: var(--primary);
  color: var(--primary);
}
</style>
