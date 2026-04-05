<template>
  <div id="userProfilePage" class="profile-page">
    <div class="page-background">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
      <div class="bg-shape bg-shape-3"></div>
    </div>
    
    <div class="page-header">
      <a-button @click="goBack" class="back-btn">
        <template #icon><icon-left /></template>
        返回首页
      </a-button>
      <h1 class="page-title">个人中心</h1>
    </div>

    <div class="page-content">
      <div class="left-section">
        <div class="animation-card">
          <div ref="pageAnimationContainer" class="page-animation"></div>
        </div>
        
        <div class="stats-card">
          <div class="stat-item">
            <div class="stat-icon">
              <icon-user />
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ userInfo.userRole === 'admin' ? '管理员' : '普通用户' }}</span>
              <span class="stat-label">用户角色</span>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">
              <icon-calendar />
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ formatDate(userInfo.createTime) }}</span>
              <span class="stat-label">注册时间</span>
            </div>
          </div>
          <div class="stat-item ai-quota-item">
            <div class="stat-icon" :class="{ 'has-key': userInfo.hasApiKey }">
              <icon-robot />
            </div>
            <div class="stat-info">
              <span class="stat-value">
                <template v-if="userInfo.hasApiKey">
                  <icon-check-circle-fill style="color: #52c41a; margin-right: 4px;" />
                  已配置
                </template>
                <template v-else>
                  {{ userInfo.remainQuota || 0 }} 次
                </template>
              </span>
              <span class="stat-label">AI 调用额度</span>
            </div>
          </div>
        </div>
      </div>

      <div class="right-section">
        <div class="profile-card">
          <div class="card-header">
            <div class="header-decoration"></div>
            <span>基本信息</span>
          </div>
          
          <a-spin :loading="loading" style="width: 100%;">
            <div class="profile-content">
              <div class="avatar-section">
                <a-upload
                  :fileList="file ? [file] : []"
                  :show-file-list="false"
                  :custom-request="customRequest"
                  class="avatar-uploader"
                >
                  <template #upload-button>
                    <div class="avatar-wrapper">
                      <div class="avatar-ring"></div>
                      <img
                        v-if="userInfo.userAvatar"
                        :src="userInfo.userAvatar"
                        alt="用户头像"
                        class="user-avatar-img"
                      />
                      <div v-else ref="avatarAnimationContainer" class="avatar-animation"></div>
                      <div class="avatar-upload-mask">
                        <icon-camera />
                        <span>更换头像</span>
                      </div>
                    </div>
                  </template>
                </a-upload>
                <div class="user-basic-info">
                  <h2 class="user-name">{{ userInfo.userName || '未知用户' }}</h2>
                  <p class="user-account">@{{ userInfo.userAccount || '-' }}</p>
                  <a-tag :color="userInfo.userRole === 'admin' ? 'arc-red' : 'arc-blue'" size="large" class="role-tag">
                    <template #icon><icon-crown v-if="userInfo.userRole === 'admin'" /></template>
                    {{ userInfo.userRole === 'admin' ? '管理员' : '普通用户' }}
                  </a-tag>
                </div>
              </div>

              <div class="info-section">
                <div class="info-item">
                  <div class="info-icon"><icon-idcard /></div>
                  <div class="info-content">
                    <span class="info-label">账号</span>
                    <span class="info-value">{{ userInfo.userAccount || '-' }}</span>
                  </div>
                </div>
                
                <div class="info-item">
                  <div class="info-icon"><icon-user /></div>
                  <div class="info-content">
                    <span class="info-label">昵称</span>
                    <span class="info-value">{{ userInfo.userName || '-' }}</span>
                  </div>
                </div>
                
                <div class="info-item full-width">
                  <div class="info-icon"><icon-file-text /></div>
                  <div class="info-content">
                    <span class="info-label">个人简介</span>
                    <span class="info-value bio">{{ userInfo.userProfile || '暂无简介，点击编辑添加个人简介~' }}</span>
                  </div>
                </div>
              </div>

              <div class="action-buttons">
                <a-button type="primary" size="large" @click="showEditModal" class="edit-btn">
                  <template #icon><icon-edit /></template>
                  编辑资料
                </a-button>
              </div>
            </div>
          </a-spin>
        </div>

        <div class="api-key-card">
          <div class="card-header">
            <div class="header-decoration"></div>
            <span>AI 配置</span>
          </div>
          <div class="api-key-content">
            <div class="api-key-info">
              <div class="api-key-icon">
                <icon-key />
              </div>
              <div class="api-key-text">
                <h3>智谱AI API Key</h3>
                <p>配置您自己的API Key后，AI生成题目将使用您的配额，不消耗系统额度</p>
              </div>
            </div>
            <div class="api-key-status">
              <template v-if="userInfo.hasApiKey">
                <a-tag color="green" size="large">
                  <template #icon><icon-check-circle-fill /></template>
                  已配置
                </a-tag>
              </template>
              <template v-else>
                <a-tag color="orange" size="large">
                  <template #icon><icon-exclamation-circle-fill /></template>
                  未配置
                </a-tag>
              </template>
            </div>
            <div class="api-key-form">
              <a-input-password
                v-model="apiKeyForm.apiKey"
                :placeholder="userInfo.hasApiKey ? '已配置API Key，输入新的Key可更新' : '请输入您的智谱AI API Key'"
                :default-value="userInfo.hasApiKey ? '••••••••••••••••' : ''"
                allow-clear
              />
              <a-button type="primary" @click="saveApiKey" :loading="apiKeyLoading">
                <template #icon><icon-save /></template>
                {{ userInfo.hasApiKey ? '更新' : '保存' }}
              </a-button>
            </div>
            <div class="api-key-tips">
              <a-alert type="info" banner>
                <template #title>获取API Key</template>
                前往 <a href="https://open.bigmodel.cn/" target="_blank">智谱AI开放平台</a> 注册并获取API Key
              </a-alert>
            </div>
          </div>
        </div>

        <div class="password-card">
          <div class="card-header">
            <div class="header-decoration"></div>
            <span>安全设置</span>
          </div>
          <div class="password-content">
            <div class="password-info">
              <div class="password-icon">
                <icon-lock />
              </div>
              <div class="password-text">
                <h3>修改密码</h3>
                <p>定期修改密码可以提高账户安全性</p>
              </div>
            </div>
            <a-button type="primary" @click="showPasswordModal" class="change-password-btn">
              <template #icon><icon-edit /></template>
              修改密码
            </a-button>
          </div>
        </div>
      </div>
    </div>

    <a-modal
      v-model:visible="editModalVisible"
      title="编辑个人信息"
      @ok="handleEditSubmit"
      @cancel="editModalVisible = false"
      :confirm-loading="submitLoading"
      width="500px"
      class="edit-modal"
    >
      <a-form :model="editForm" layout="vertical">
        <a-form-item label="头像" field="userAvatar">
          <a-upload
            :fileList="editFile ? [editFile] : []"
            :show-file-list="false"
            :custom-request="editCustomRequest"
            class="edit-avatar-uploader"
          >
            <template #upload-button>
              <div class="edit-avatar-wrapper">
                <img
                  v-if="editForm.userAvatar"
                  :src="editForm.userAvatar"
                  alt="用户头像"
                  class="edit-avatar-img"
                />
                <div v-else class="edit-avatar-placeholder">
                  <icon-plus />
                  <span>上传头像</span>
                </div>
                <div class="edit-avatar-mask">
                  <icon-edit />
                </div>
              </div>
            </template>
          </a-upload>
        </a-form-item>
        <a-form-item label="用户昵称" field="userName">
          <a-input v-model="editForm.userName" placeholder="请输入用户昵称" />
        </a-form-item>
        <a-form-item label="个人简介" field="userProfile">
          <a-textarea
            v-model="editForm.userProfile"
            placeholder="请输入个人简介"
            :auto-size="{ minRows: 3, maxRows: 6 }"
          />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:visible="passwordModalVisible"
      title="修改密码"
      @ok="handlePasswordSubmit"
      @cancel="passwordModalVisible = false"
      :confirm-loading="passwordLoading"
      width="450px"
      class="password-modal"
    >
      <a-form :model="passwordForm" layout="vertical">
        <a-form-item label="原密码" field="oldPassword">
          <a-input-password v-model="passwordForm.oldPassword" placeholder="请输入原密码" />
        </a-form-item>
        <a-form-item label="新密码" field="newPassword">
          <a-input-password v-model="passwordForm.newPassword" placeholder="请输入新密码（至少8位）" />
        </a-form-item>
        <a-form-item label="确认新密码" field="checkPassword">
          <a-input-password v-model="passwordForm.checkPassword" placeholder="请再次输入新密码" />
        </a-form-item>
      </a-form>
    </a-modal>

    <CaptchaModal
      v-model:visible="captchaModalVisible"
      :operation-type="captchaOperationType"
      @success="handleCaptchaSuccess"
      @cancel="captchaModalVisible = false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, nextTick } from "vue";
import { useRouter } from "vue-router";
import { useLoginUserStore } from "@/store/userStore";
import { getLoginUserUsingGet, updateMyUserUsingPost, updatePasswordUsingPost } from "@/api/userController";
import { uploadFileUsingPost } from "@/api/fileController";
import { Message } from "@arco-design/web-vue";
import CaptchaModal from "@/components/CaptchaModal.vue";
import lottie from "lottie-web";
import pageAnimationData from "@/assets/Joining puzzle pieces.json";
import avatarAnimationData from "@/assets/User Profile Minimal.json";

const router = useRouter();
const loginUserStore = useLoginUserStore();
const loading = ref(false);
const submitLoading = ref(false);
const editModalVisible = ref(false);
const pageAnimationContainer = ref<HTMLElement | null>(null);
const avatarAnimationContainer = ref<HTMLElement | null>(null);

const userInfo = ref<API.LoginUserVO>({});
const editForm = ref({
  userName: "",
  userProfile: "",
  userAvatar: "",
});

const apiKeyForm = ref({
  apiKey: "",
});
const apiKeyLoading = ref(false);

const passwordModalVisible = ref(false);
const passwordLoading = ref(false);
const passwordForm = ref({
  oldPassword: "",
  newPassword: "",
  checkPassword: "",
});

const captchaModalVisible = ref(false);
const captchaOperationType = ref("CHANGE_PASSWORD");
const pendingCaptcha = ref("");

const file = ref();
const editFile = ref();

const goBack = () => {
  router.push("/");
};

const formatDate = (dateStr: string | undefined) => {
  if (!dateStr) return '-';
  const date = new Date(dateStr);
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
};

const initPageAnimation = () => {
  if (pageAnimationContainer.value) {
    nextTick(() => {
      lottie.loadAnimation({
        container: pageAnimationContainer.value!,
        renderer: "svg",
        loop: true,
        autoplay: true,
        animationData: pageAnimationData,
      });
    });
  }
};

const initAvatarAnimation = () => {
  if (avatarAnimationContainer.value && !userInfo.value.userAvatar) {
    nextTick(() => {
      lottie.loadAnimation({
        container: avatarAnimationContainer.value!,
        renderer: "svg",
        loop: true,
        autoplay: true,
        animationData: avatarAnimationData,
      });
    });
  }
};

const fetchUserInfo = async () => {
  loading.value = true;
  try {
    const res = await getLoginUserUsingGet();
    if (res.data.code === 0 && res.data.data) {
      userInfo.value = res.data.data;
      if (userInfo.value.userAvatar) {
        file.value = {
          url: userInfo.value.userAvatar,
          percent: 100,
          status: "done",
        };
      }
      if (!userInfo.value.userAvatar) {
        nextTick(() => {
          initAvatarAnimation();
        });
      }
    } else {
      Message.error("获取用户信息失败：" + res.data.message);
    }
  } catch (error) {
    Message.error("获取用户信息失败");
  } finally {
    loading.value = false;
  }
};

const customRequest = async (option: any) => {
  const { onError, onSuccess, fileItem } = option;

  const res: any = await uploadFileUsingPost(
    { biz: "user_avatar" },
    {},
    fileItem.file
  );
  if (res.data.code === 0 && res.data.data) {
    const url = res.data.data;
    file.value = {
      name: fileItem.name,
      file: fileItem.file,
      url,
    };
    await updateAvatar(url);
    onSuccess();
  } else {
    Message.error("上传失败，" + res.data.message || "");
    onError(new Error(res.data.message));
  }
};

const updateAvatar = async (avatarUrl: string) => {
  const res = await updateMyUserUsingPost({ userAvatar: avatarUrl });
  if (res.data.code === 0) {
    Message.success("头像更新成功");
    await fetchUserInfo();
    loginUserStore.fetchLoginUser();
  } else {
    Message.error("头像更新失败：" + res.data.message);
  }
};

const editCustomRequest = async (option: any) => {
  const { onError, onSuccess, fileItem } = option;

  const res: any = await uploadFileUsingPost(
    { biz: "user_avatar" },
    {},
    fileItem.file
  );
  if (res.data.code === 0 && res.data.data) {
    const url = res.data.data;
    editFile.value = {
      name: fileItem.name,
      file: fileItem.file,
      url,
    };
    editForm.value.userAvatar = url;
    onSuccess();
  } else {
    Message.error("上传失败，" + res.data.message || "");
    onError(new Error(res.data.message));
  }
};

const showEditModal = () => {
  editForm.value = {
    userName: userInfo.value.userName || "",
    userProfile: userInfo.value.userProfile || "",
    userAvatar: userInfo.value.userAvatar || "",
  };
  if (userInfo.value.userAvatar) {
    editFile.value = {
      url: userInfo.value.userAvatar,
      percent: 100,
      status: "done",
    };
  } else {
    editFile.value = undefined;
  }
  editModalVisible.value = true;
};

const handleEditSubmit = async () => {
  submitLoading.value = true;
  try {
    const res = await updateMyUserUsingPost(editForm.value);
    if (res.data.code === 0) {
      Message.success("更新成功");
      editModalVisible.value = false;
      await fetchUserInfo();
      loginUserStore.fetchLoginUser();
    } else {
      Message.error("更新失败：" + res.data.message);
    }
  } catch (error) {
    Message.error("更新失败");
  } finally {
    submitLoading.value = false;
  }
};

const saveApiKey = async () => {
  if (!apiKeyForm.value.apiKey) {
    Message.warning("请输入API Key");
    return;
  }
  apiKeyLoading.value = true;
  try {
    const res = await updateMyUserUsingPost({ apiKey: apiKeyForm.value.apiKey });
    if (res.data.code === 0) {
      Message.success("API Key保存成功");
      apiKeyForm.value.apiKey = "";
      await fetchUserInfo();
      loginUserStore.fetchLoginUser();
    } else {
      Message.error("保存失败：" + res.data.message);
    }
  } catch (error) {
    Message.error("保存失败");
  } finally {
    apiKeyLoading.value = false;
  }
};

const showPasswordModal = () => {
  passwordForm.value = {
    oldPassword: "",
    newPassword: "",
    checkPassword: "",
  };
  passwordModalVisible.value = true;
};

const handlePasswordSubmit = async () => {
  if (!passwordForm.value.oldPassword) {
    Message.warning("请输入原密码");
    return;
  }
  if (!passwordForm.value.newPassword || passwordForm.value.newPassword.length < 8) {
    Message.warning("新密码长度不能小于8位");
    return;
  }
  if (passwordForm.value.newPassword !== passwordForm.value.checkPassword) {
    Message.warning("两次输入的新密码不一致");
    return;
  }
  captchaOperationType.value = "CHANGE_PASSWORD";
  captchaModalVisible.value = true;
};

const handleCaptchaSuccess = async (captcha: string) => {
  captchaModalVisible.value = false;
  passwordLoading.value = true;
  try {
    const res = await updatePasswordUsingPost({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword,
      checkPassword: passwordForm.value.checkPassword,
      captcha: captcha,
    });
    if (res.data.code === 0) {
      Message.success("密码修改成功");
      passwordModalVisible.value = false;
    } else {
      Message.error("密码修改失败：" + res.data.message);
    }
  } catch (error) {
    Message.error("密码修改失败");
  } finally {
    passwordLoading.value = false;
  }
};

watch(() => userInfo.value.userAvatar, (newAvatar) => {
  if (!newAvatar) {
    nextTick(() => {
      initAvatarAnimation();
    });
  }
});

onMounted(() => {
  initPageAnimation();
  fetchUserInfo();
});
</script>

<style scoped>
.profile-page {
  min-height: calc(100vh - 64px);
  padding: 30px 40px;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.page-background {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  pointer-events: none;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
}

.bg-shape-1 {
  width: 400px;
  height: 400px;
  background: #fff;
  top: -100px;
  right: -100px;
  animation: float 8s ease-in-out infinite;
}

.bg-shape-2 {
  width: 300px;
  height: 300px;
  background: #fff;
  bottom: -50px;
  left: -50px;
  animation: float 10s ease-in-out infinite reverse;
}

.bg-shape-3 {
  width: 200px;
  height: 200px;
  background: #fff;
  top: 50%;
  left: 50%;
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(10deg);
  }
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  position: relative;
  z-index: 1;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: #fff;
  backdrop-filter: blur(10px);
  transition: all 0.3s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.page-title {
  margin: 0 0 0 20px;
  font-size: 28px;
  font-weight: 600;
  color: #fff;
}

.page-content {
  display: flex;
  gap: 30px;
  max-width: 1400px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

.left-section {
  flex: 0 0 380px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.animation-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
}

.page-animation {
  width: 100%;
  height: auto;
}

.stats-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  border-radius: 12px;
  transition: transform 0.3s;
}

.stat-item:hover {
  transform: translateX(5px);
}

.stat-icon {
  width: 45px;
  height: 45px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.ai-quota-item .stat-icon.has-key {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
}

.right-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.profile-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.card-header {
  padding: 20px 30px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8ecf1 100%);
  font-size: 18px;
  font-weight: 600;
  color: #333;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid #eee;
}

.header-decoration {
  width: 4px;
  height: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.profile-content {
  padding: 30px;
}

.avatar-section {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 30px;
  border-bottom: 1px solid #f0f0f0;
}

.avatar-uploader {
  margin-right: 30px;
}

.avatar-wrapper {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  transition: all 0.3s;
}

.avatar-ring {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border-radius: 50%;
  border: 3px solid transparent;
  background: linear-gradient(135deg, #667eea, #764ba2) border-box;
  -webkit-mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
  mask: linear-gradient(#fff 0 0) padding-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  animation: rotate 3s linear infinite;
}

@keyframes rotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.avatar-wrapper:hover .avatar-upload-mask {
  opacity: 1;
}

.user-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-animation {
  width: 100%;
  height: 100%;
}

.avatar-upload-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
  font-size: 14px;
  gap: 5px;
}

.avatar-upload-mask span {
  font-size: 12px;
}

.user-basic-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-name {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #333;
}

.user-account {
  margin: 0;
  font-size: 14px;
  color: #999;
}

.role-tag {
  margin-top: 5px;
}

.info-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 30px;
}

.info-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  border-radius: 12px;
  transition: all 0.3s;
}

.info-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
}

.info-item.full-width {
  grid-column: span 2;
}

.info-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  flex-shrink: 0;
}

.info-content {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.info-label {
  font-size: 12px;
  color: #999;
}

.info-value {
  font-size: 15px;
  color: #333;
  font-weight: 500;
  word-break: break-all;
}

.info-value.bio {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.action-buttons {
  display: flex;
  justify-content: center;
}

.edit-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  padding: 0 40px;
  height: 44px;
  font-size: 15px;
  transition: all 0.3s;
}

.edit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
}

.api-key-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.api-key-content {
  padding: 30px;
}

.api-key-info {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.api-key-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
}

.api-key-text h3 {
  margin: 0 0 5px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.api-key-text p {
  margin: 0;
  font-size: 13px;
  color: #999;
}

.api-key-status {
  margin-bottom: 20px;
}

.api-key-form {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.api-key-form .arco-input-password {
  flex: 1;
}

.api-key-tips {
  margin-top: 10px;
}

.api-key-tips a {
  color: #667eea;
  font-weight: 500;
}

.password-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.password-content {
  padding: 30px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.password-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.password-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
}

.password-text h3 {
  margin: 0 0 5px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.password-text p {
  margin: 0;
  font-size: 13px;
  color: #999;
}

.change-password-btn {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  border: none;
}

.change-password-btn:hover {
  background: linear-gradient(135deg, #ee5a5a 0%, #dd4a4a 100%);
}

.edit-avatar-uploader {
  display: flex;
  justify-content: center;
}

.edit-avatar-wrapper {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  border: 2px dashed #ddd;
  transition: all 0.3s;
}

.edit-avatar-wrapper:hover {
  border-color: #667eea;
}

.edit-avatar-wrapper:hover .edit-avatar-mask {
  opacity: 1;
}

.edit-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.edit-avatar-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  gap: 8px;
}

.edit-avatar-placeholder span {
  font-size: 12px;
}

.edit-avatar-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
  font-size: 20px;
}

@media (max-width: 1200px) {
  .page-content {
    flex-direction: column;
  }

  .left-section {
    flex: none;
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
  }

  .animation-card {
    flex: 1;
    min-width: 300px;
  }

  .stats-card {
    flex: 1;
    min-width: 300px;
  }
}

@media (max-width: 768px) {
  .profile-page {
    padding: 20px;
  }

  .page-title {
    font-size: 22px;
  }

  .left-section {
    flex-direction: column;
  }

  .animation-card,
  .stats-card {
    min-width: 100%;
  }

  .avatar-section {
    flex-direction: column;
    text-align: center;
  }

  .avatar-uploader {
    margin-right: 0;
    margin-bottom: 20px;
  }

  .info-section {
    grid-template-columns: 1fr;
  }

  .info-item.full-width {
    grid-column: span 1;
  }
}

/* 暗黑模式 */
.dark .profile-page {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.dark .bg-shape {
  background: var(--primary);
}

.dark .back-btn {
  background: rgba(255, 255, 255, 0.1);
  color: var(--text-primary);
}

.dark .back-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.dark .page-title {
  color: var(--text-primary);
}

.dark .animation-card,
.dark .stats-card,
.dark .profile-card,
.dark .api-key-card,
.dark .password-card {
  background: var(--bg-primary);
  box-shadow: var(--shadow-md);
}

.dark .card-header span {
  color: var(--text-primary);
}

.dark .stat-value {
  color: var(--text-primary);
}

.dark .stat-label {
  color: var(--text-muted);
}

.dark .stat-icon {
  background: var(--bg-secondary);
  color: var(--primary);
}

.dark .user-name {
  color: var(--text-primary);
}

.dark .user-account {
  color: var(--text-muted);
}

.dark .info-label {
  color: var(--text-muted);
}

.dark .info-value {
  color: var(--text-primary);
}

.dark .info-value.bio {
  color: var(--text-secondary);
}

.dark .info-icon {
  background: var(--bg-secondary);
  color: var(--primary);
}

.dark .edit-btn {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
}

.dark .api-key-icon {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
}

.dark .api-key-text h3 {
  color: var(--text-primary);
}

.dark .api-key-text p {
  color: var(--text-muted);
}

.dark .password-text h3 {
  color: var(--text-primary);
}

.dark .password-text p {
  color: var(--text-muted);
}

.dark .password-icon {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
}

.dark :deep(.arco-input),
.dark :deep(.arco-input-password .arco-input),
.dark :deep(.arco-textarea) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input:hover),
.dark :deep(.arco-input-password:hover .arco-input),
.dark :deep(.arco-textarea:hover) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-input:focus-within),
.dark :deep(.arco-input-password:focus-within .arco-input),
.dark :deep(.arco-textarea:focus) {
  border-color: var(--primary) !important;
  box-shadow: 0 0 0 3px rgba(60, 126, 255, 0.2) !important;
}

.dark :deep(.arco-input::placeholder),
.dark :deep(.arco-textarea::placeholder) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-input-prefix),
.dark :deep(.arco-input-password-eye-icon) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-modal) {
  background: var(--bg-primary) !important;
}

.dark :deep(.arco-modal-header) {
  border-color: var(--border-light);
}

.dark :deep(.arco-modal-title) {
  color: var(--text-primary);
}

.dark :deep(.arco-modal-body) {
  background: var(--bg-primary) !important;
}

.dark :deep(.arco-form-item-label) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-alert) {
  background: var(--bg-secondary);
}

.dark :deep(.arco-alert-info) {
  background: var(--primary-light);
  border-color: var(--primary);
}

.dark :deep(.arco-alert-title) {
  color: var(--text-primary);
}

.dark :deep(.arco-alert-content) {
  color: var(--text-secondary);
}

.dark .avatar-upload-mask {
  background: rgba(0, 0, 0, 0.6);
}

.dark .edit-avatar-mask {
  background: rgba(0, 0, 0, 0.6);
}

.dark .card-header {
  background: var(--bg-secondary);
  border-bottom-color: var(--border-light);
}

.dark .stat-item {
  background: var(--bg-secondary);
}

.dark .stat-item:hover {
  background: var(--bg-tertiary);
}

.dark .info-item {
  background: var(--bg-secondary);
}

.dark .info-item:hover {
  background: var(--bg-tertiary);
}

.dark .avatar-wrapper {
  background-color: var(--bg-secondary);
}

.dark .edit-avatar-wrapper {
  background-color: var(--bg-secondary);
  border-color: var(--border);
}

.dark .edit-avatar-wrapper:hover {
  border-color: var(--primary);
}

.dark .edit-avatar-placeholder {
  color: var(--text-muted);
}

.dark .api-key-form :deep(.arco-input-wrapper) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
}

.dark .api-key-form :deep(.arco-input) {
  background: transparent !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-tag) {
  background: var(--bg-secondary);
  border-color: var(--border);
}

.dark :deep(.arco-tag-green) {
  background: var(--success-light);
  border-color: var(--success);
  color: var(--success);
}

.dark :deep(.arco-tag-orange) {
  background: var(--warning-light);
  border-color: var(--warning);
  color: var(--warning);
}

.dark .change-password-btn {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
}
</style>
