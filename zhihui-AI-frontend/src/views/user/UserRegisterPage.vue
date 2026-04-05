<template>
  <div id="userRegisterPage">
    <div class="register-wrapper">
      <div class="register-left">
        <div class="brand-section">
          <img src="@/assets/Logo.png" alt="Logo" class="brand-logo" />
          <h1 class="brand-title">智慧 AI 答题平台</h1>
          <p class="brand-desc">加入我们，开启智能答题新体验</p>
        </div>
        <div class="animation-section">
          <div ref="registerAnimationContainer" class="lottie-animation"></div>
        </div>
        <div class="features">
          <div class="feature-item">
            <icon-check-circle class="feature-icon" />
            <span>免费注册</span>
          </div>
          <div class="feature-item">
            <icon-check-circle class="feature-icon" />
            <span>创建应用</span>
          </div>
          <div class="feature-item">
            <icon-check-circle class="feature-icon" />
            <span>数据分析</span>
          </div>
        </div>
      </div>

      <div class="register-right">
        <div class="form-container">
          <div class="form-header">
            <h2 class="form-title">创建账号</h2>
            <p class="form-subtitle">填写以下信息完成注册</p>
          </div>

          <a-form
            :model="form"
            layout="vertical"
            @submit="handleSubmit"
            class="register-form"
          >
            <a-form-item field="userAccount" hide-label>
              <a-input
                v-model="form.userAccount"
                placeholder="请输入账号"
                size="large"
                allow-clear
              >
                <template #prefix>
                  <icon-user />
                </template>
              </a-input>
            </a-form-item>

            <a-form-item field="userPassword" hide-label>
              <a-input-password
                v-model="form.userPassword"
                placeholder="请输入密码（至少8位）"
                size="large"
                allow-clear
              >
                <template #prefix>
                  <icon-lock />
                </template>
              </a-input-password>
            </a-form-item>

            <a-form-item field="checkPassword" hide-label>
              <a-input-password
                v-model="form.checkPassword"
                placeholder="请确认密码"
                size="large"
                allow-clear
              >
                <template #prefix>
                  <icon-safe />
                </template>
              </a-input-password>
            </a-form-item>

            <a-form-item>
              <a-button
                type="primary"
                html-type="submit"
                long
                size="large"
                :loading="loading"
                class="submit-btn"
              >
                注册
              </a-button>
            </a-form-item>

            <div class="form-footer">
              <span class="footer-text">已有账号？</span>
              <a-link href="/user/login" class="footer-link">立即登录</a-link>
            </div>
          </a-form>

          <a-divider class="divider">
            <span class="divider-text">或使用以下方式注册</span>
          </a-divider>

          <div class="social-login">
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
import { userRegisterUsingPost } from "@/api/userController";
import message from "@arco-design/web-vue/es/message";
import { useRouter } from "vue-router";
import lottie from "lottie-web";
import signUpAnimationData from "@/assets/SignUp.json";
import { IconUser, IconLock, IconSafe, IconCheckCircle, IconGithub, IconWechat, IconQq } from "@arco-design/web-vue/es/icon";

const router = useRouter();
const registerAnimationContainer = ref<HTMLElement | null>(null);
const loading = ref(false);

const form = reactive({
  userAccount: "",
  userPassword: "",
  checkPassword: "",
} as API.UserRegisterRequest);

const handleSubmit = async () => {
  loading.value = true;
  try {
    const res = await userRegisterUsingPost(form);
    if (res.data.code === 0) {
      message.success("注册成功");
      router.push({
        path: "/user/login",
        replace: true,
      });
    } else {
      message.error("注册失败，" + res.data.message);
    }
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  if (registerAnimationContainer.value) {
    lottie.loadAnimation({
      container: registerAnimationContainer.value,
      renderer: "svg",
      loop: true,
      autoplay: true,
      animationData: signUpAnimationData,
    });
  }
});
</script>

<style scoped>
#userRegisterPage {
  min-height: 100vh;
  display: flex;
  background: linear-gradient(135deg, #f0f5ff 0%, #e6f4ff 100%);
}

.register-wrapper {
  display: flex;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  min-height: 100vh;
}

.register-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 40px;
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  color: white;
}

.brand-section {
  margin-bottom: 24px;
}

.brand-logo {
  height: 60px;
  margin-bottom: 16px;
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
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  opacity: 0.9;
}

.feature-icon {
  font-size: 18px;
}

.register-right {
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

.register-form {
  margin-bottom: 24px;
}

.submit-btn {
  font-weight: 500;
  margin-top: 8px;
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
}

@media (max-width: 900px) {
  .register-wrapper {
    flex-direction: column;
  }

  .register-left {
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

  .register-right {
    padding: 24px;
  }
}

/* 暗黑模式 */
.dark .register-left {
  background: linear-gradient(135deg, var(--primary-dark) 0%, #0a1a3a 100%);
}

.dark .register-right {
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
