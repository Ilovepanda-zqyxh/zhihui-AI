<template>
  <a-row id="globalHeader" align="center" :wrap="false">
    <a-col flex="auto">
      <a-menu
        mode="horizontal"
        :selected-keys="selectedKeys"
        @menu-item-click="doMenuClick"
        class="nav-menu"
      >
        <a-menu-item
          key="0"
          :style="{ padding: 0, marginRight: '24px' }"
          disabled
        >
          <div class="titleBar" @click="router.push('/')">
            <div class="logo-wrapper">
              <img class="logo" src="../assets/Logo.png" />
              <div class="logo-glow"></div>
            </div>
            <div class="title">
              <span class="title-main">智慧 AI</span>
              <span class="title-sub">答题应用平台</span>
            </div>
          </div>
        </a-menu-item>
        <a-menu-item 
          v-for="(item, index) in visibleRoutes" 
          :key="item.path" 
          class="nav-item"
          :style="{ animationDelay: `${index * 100}ms` }"
        >
          <component :is="item.meta?.icon" v-if="item.meta?.icon" class="nav-icon" />
          <span>{{ item.name }}</span>
          <div class="nav-indicator"></div>
        </a-menu-item>
      </a-menu>
    </a-col>
    <a-col flex="auto" style="display: flex; justify-content: flex-end; align-items: center; gap: 8px;">
      <ThemeToggle />
      <NotificationBell v-if="loginUserStore.loginUser.id" />
      <div v-if="loginUserStore.loginUser.id" class="user-section">
        <a-dropdown trigger="hover" position="br">
          <div class="user-info">
            <div class="avatar-wrapper">
              <img
                v-if="loginUserStore.loginUser.userAvatar"
                :src="loginUserStore.loginUser.userAvatar"
                alt="用户头像"
                class="user-avatar-img"
              />
              <div v-else ref="headerAvatarAnimation" class="header-avatar-animation"></div>
              <div class="avatar-ring"></div>
            </div>
            <div class="user-details">
              <span class="user-name">{{ loginUserStore.loginUser.userName ?? "无名" }}</span>
              <span class="user-role">{{ getUserRole() }}</span>
            </div>
            <icon-down class="dropdown-icon" />
          </div>
          <template #content>
            <a-doption @click="goToProfile" class="dropdown-item">
              <template #icon><icon-user /></template>
              个人信息
            </a-doption>
            <a-doption @click="router.push('/answer/my')" class="dropdown-item">
              <template #icon><icon-file /></template>
              我的回答
            </a-doption>
            <a-divider style="margin: 4px 0" />
            <div class="ai-quota-info">
              <div class="quota-header">
                <icon-robot />
                <span>AI 调用额度</span>
              </div>
              <div class="quota-status">
                <template v-if="loginUserStore.loginUser.hasApiKey">
                  <a-tag color="green" size="small">
                    <template #icon><icon-check-circle-fill /></template>
                    使用个人Key
                  </a-tag>
                </template>
                <template v-else>
                  <span class="quota-count">{{ loginUserStore.loginUser.remainQuota || 0 }} 次</span>
                  <a-button 
                    type="text" 
                    size="mini" 
                    @click="goToProfile"
                    class="quota-config-btn"
                  >
                    配置Key
                  </a-button>
                </template>
              </div>
            </div>
            <a-divider style="margin: 4px 0" />
            <a-doption @click="handleLogout" class="logout-option dropdown-item">
              <template #icon><icon-export /></template>
              退出登录
            </a-doption>
          </template>
        </a-dropdown>
      </div>
      <div v-else class="auth-buttons">
        <a-button type="text" href="/user/login" class="login-btn hover-scale">
          登录
        </a-button>
        <a-button type="primary" href="/user/register" class="register-btn hover-lift">
          注册
        </a-button>
      </div>
    </a-col>
  </a-row>
</template>

<script setup lang="ts">
import { routes } from "@/router/routes";
import { useRouter } from "vue-router";
import { computed, ref, watch, nextTick, onMounted } from "vue";
import { useLoginUserStore } from "@/store/userStore";
import checkAccess from "@/access/checkAccess";
import { userLogoutUsingPost } from "@/api/userController";
import { Message } from "@arco-design/web-vue";
import lottie from "lottie-web";
import profileAnimationData from "@/assets/User Profile Minimal.json";
import NotificationBell from "./NotificationBell.vue";
import ThemeToggle from "./ThemeToggle.vue";

const loginUserStore = useLoginUserStore();
const headerAvatarAnimation = ref<HTMLElement | null>(null);

const router = useRouter();
const selectedKeys = ref(["/"]);

router.afterEach((to, from, failure) => {
  selectedKeys.value = [to.path];
});

const visibleRoutes = computed(() => {
  return routes.filter((item) => {
    if (item.meta?.hideInMenu) {
      return false;
    }
    if (!checkAccess(loginUserStore.loginUser, item.meta?.access as string)) {
      return false;
    }
    return true;
  });
});

const getUserRole = () => {
  const user = loginUserStore.loginUser;
  if (user.userRole === 'admin') return '管理员';
  return '用户';
};

const doMenuClick = (key: string) => {
  router.push({
    path: key,
  });
};

const goToProfile = () => {
  router.push("/user/profile");
};

const handleLogout = async () => {
  const res = await userLogoutUsingPost();
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({} as API.LoginUserVO);
    Message.success("退出登录成功");
    router.push("/user/register");
  } else {
    Message.error("退出登录失败：" + res.data.message);
  }
};

const initHeaderAvatarAnimation = () => {
  if (headerAvatarAnimation.value && !loginUserStore.loginUser.userAvatar) {
    nextTick(() => {
      lottie.loadAnimation({
        container: headerAvatarAnimation.value!,
        renderer: "svg",
        loop: true,
        autoplay: true,
        animationData: profileAnimationData,
      });
    });
  }
};

watch(() => loginUserStore.loginUser.userAvatar, () => {
  if (!loginUserStore.loginUser.userAvatar) {
    nextTick(() => {
      initHeaderAvatarAnimation();
    });
  }
});

onMounted(() => {
  if (!loginUserStore.loginUser.userAvatar) {
    initHeaderAvatarAnimation();
  }
});
</script>

<style scoped>
#globalHeader {
  height: 64px;
}

.nav-menu {
  background: transparent;
  border: none;
}

.titleBar {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  position: relative;
}

.titleBar:hover {
  background: var(--bg-secondary);
  transform: scale(1.02);
}

.titleBar:active {
  transform: scale(0.98);
}

.logo-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo {
  height: 40px;
  width: auto;
  position: relative;
  z-index: 1;
  transition: transform var(--transition-fast);
}

.titleBar:hover .logo {
  transform: rotate(-5deg) scale(1.1);
}

.logo-glow {
  position: absolute;
  width: 50px;
  height: 50px;
  background: radial-gradient(circle, rgba(22, 93, 255, 0.3) 0%, transparent 70%);
  border-radius: 50%;
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.titleBar:hover .logo-glow {
  opacity: 1;
  animation: pulse 1.5s ease-in-out infinite;
}

.title {
  display: flex;
  flex-direction: column;
  margin-left: 12px;
  line-height: 1.2;
}

.title-main {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.title-sub {
  font-size: 12px;
  color: var(--text-muted);
}

.nav-item {
  font-weight: 500;
  position: relative;
  opacity: 0;
  animation: fadeInDown 0.5s ease forwards;
}

.nav-item::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  width: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--primary), var(--primary-hover));
  transition: all var(--transition-fast);
  transform: translateX(-50%);
  border-radius: 1px;
}

.nav-item:hover::after,
.nav-item.arco-menu-selected::after {
  width: 80%;
}

.nav-icon {
  margin-right: 6px;
  transition: transform var(--transition-fast);
}

.nav-item:hover .nav-icon {
  transform: scale(1.2);
}

.nav-indicator {
  position: absolute;
  bottom: -2px;
  left: 50%;
  transform: translateX(-50%) scale(0);
  width: 6px;
  height: 6px;
  background: var(--primary);
  border-radius: 50%;
  transition: transform var(--transition-bounce);
}

.nav-item.arco-menu-selected .nav-indicator {
  transform: translateX(-50%) scale(1);
}

.user-section {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: var(--radius-lg);
  transition: all var(--transition-fast);
  border: 1px solid transparent;
  position: relative;
  overflow: hidden;
}

.user-info::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(22, 93, 255, 0.05), transparent);
  transition: left 0.5s ease;
}

.user-info:hover::before {
  left: 100%;
}

.user-info:hover {
  background: var(--bg-secondary);
  border-color: var(--border);
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

.avatar-wrapper {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  background: linear-gradient(135deg, var(--primary-light) 0%, var(--bg-secondary) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
}

.user-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-fast);
}

.user-info:hover .user-avatar-img {
  transform: scale(1.1);
}

.avatar-ring {
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  border: 2px solid transparent;
  border-radius: 50%;
  transition: all var(--transition-fast);
}

.user-info:hover .avatar-ring {
  border-color: var(--primary);
  animation: pulse 1s ease-in-out infinite;
}

.header-avatar-animation {
  width: 100%;
  height: 100%;
}

.user-details {
  display: flex;
  flex-direction: column;
  margin-left: 10px;
  line-height: 1.3;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-role {
  font-size: 11px;
  color: var(--text-muted);
}

.dropdown-icon {
  margin-left: 8px;
  color: var(--text-muted);
  font-size: 12px;
  transition: transform var(--transition-fast);
}

.user-info:hover .dropdown-icon {
  transform: rotate(180deg);
}

.dropdown-item {
  transition: all var(--transition-fast);
}

.dropdown-item:hover {
  transform: translateX(4px);
}

.logout-option {
  color: var(--danger) !important;
}

.ai-quota-info {
  padding: 8px 12px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  border-radius: 6px;
  margin: 4px 8px;
}

.quota-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 6px;
}

.quota-status {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.quota-count {
  font-size: 14px;
  font-weight: 600;
  color: var(--primary);
}

.quota-config-btn {
  font-size: 12px;
  color: var(--primary);
  padding: 0 4px;
}

.auth-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}

.login-btn {
  color: var(--text-secondary);
  font-weight: 500;
  transition: all var(--transition-fast);
}

.login-btn:hover {
  color: var(--primary);
  transform: translateY(-2px);
}

.register-btn {
  font-weight: 500;
  position: relative;
  overflow: hidden;
}

.register-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.register-btn:hover::before {
  left: 100%;
}

@media (max-width: 768px) {
  .title-sub {
    display: none;
  }
  
  .user-details {
    display: none;
  }
  
  .dropdown-icon {
    display: none;
  }
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.05);
  }
}
</style>
