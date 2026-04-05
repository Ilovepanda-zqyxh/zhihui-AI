<template>
  <div id="addAppPage" class="add-app-page">
    <div class="page-header">
      <h2>{{ id ? '编辑应用' : '创建应用' }}</h2>
      <p class="subtitle">{{ id ? '修改您的应用信息' : '创建一个新的应用' }}</p>
    </div>

    <div class="form-container">
      <a-form
        :model="form"
        layout="vertical"
        @submit="handleSubmit"
        class="app-form"
      >
        <div class="form-main">
          <div class="icon-section">
            <div class="icon-upload-area">
              <div class="upload-label">应用图标</div>
              <a-upload
                :fileList="iconFile ? [iconFile] : []"
                :show-file-list="false"
                :custom-request="customIconRequest"
                class="icon-uploader"
                accept="image/*"
              >
                <template #upload-button>
                  <div class="icon-upload-wrapper">
                    <img
                      v-if="form.appIcon"
                      :src="form.appIcon"
                      alt="应用图标"
                      class="icon-preview"
                    />
                    <div v-else class="icon-placeholder">
                      <icon-image />
                      <span>上传图标</span>
                    </div>
                    <div class="icon-upload-mask">
                      <icon-camera />
                      <span>更换图标</span>
                    </div>
                  </div>
                </template>
              </a-upload>
              <div class="upload-tips">
                <p>支持 JPG、PNG、GIF 格式</p>
                <p>建议尺寸 200x200 像素</p>
              </div>
            </div>

            <div class="url-input-section">
              <div class="section-title">或直接输入图标地址</div>
              <a-input
                v-model="form.appIcon"
                placeholder="请输入图标URL地址"
                allow-clear
              >
                <template #prefix>
                  <icon-link />
                </template>
              </a-input>
            </div>
          </div>

          <div class="form-section">
            <a-form-item field="appName" label="应用名称" required>
              <a-input
                v-model="form.appName"
                placeholder="请输入应用名称"
                :max-length="50"
                show-word-limit
              />
            </a-form-item>

            <a-form-item field="appDesc" label="应用描述">
              <a-textarea
                v-model="form.appDesc"
                placeholder="请输入应用描述"
                :auto-size="{ minRows: 3, maxRows: 6 }"
                :max-length="200"
                show-word-limit
              />
            </a-form-item>

            <div class="form-row">
              <a-form-item field="appType" label="应用类型" class="form-col">
                <a-select
                  v-model="form.appType"
                  placeholder="请选择应用类型"
                >
                  <a-option
                    v-for="(value, key) of APP_TYPE_MAP"
                    :key="key"
                    :value="Number(key)"
                    :label="value"
                  />
                </a-select>
              </a-form-item>

              <a-form-item field="scoringStrategy" label="评分策略" class="form-col">
                <a-select
                  v-model="form.scoringStrategy"
                  placeholder="请选择评分策略"
                >
                  <a-option
                    v-for="(value, key) of APP_SCORING_STRATEGY_MAP"
                    :key="key"
                    :value="Number(key)"
                    :label="value"
                  />
                </a-select>
              </a-form-item>
            </div>

            <a-form-item field="privateResult" label="隐私保护">
              <a-switch
                v-model="form.privateResult"
                :checked-value="1"
                :unchecked-value="0"
              />
              <span class="switch-label">
                {{ form.privateResult === 1 ? '开启' : '关闭' }}
              </span>
              <template #extra>
                <span class="field-tip">开启后，用户的回答结果仅本人可见，保护用户隐私</span>
              </template>
            </a-form-item>
          </div>
        </div>

        <div class="form-actions">
          <a-button @click="handleCancel" size="large">
            取消
          </a-button>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            :loading="submitting"
          >
            {{ id ? '保存修改' : '创建应用' }}
          </a-button>
        </div>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watchEffect, withDefaults } from "vue";
import API from "@/api";
import message from "@arco-design/web-vue/es/message";
import { useRouter } from "vue-router";
import {
  addAppUsingPost,
  editAppUsingPost,
  getAppVoByIdUsingGet,
} from "@/api/appController";
import { uploadFileUsingPost } from "@/api/fileController";
import { APP_SCORING_STRATEGY_MAP, APP_TYPE_MAP } from "@/constant/app";
import { Message } from "@arco-design/web-vue";

interface Props {
  id: string;
}

const props = withDefaults(defineProps<Props>(), {
  id: () => "",
});

const router = useRouter();
const submitting = ref(false);
const iconFile = ref();

const form = ref({
  appDesc: "",
  appIcon: "",
  appName: "",
  appType: 0,
  scoringStrategy: 0,
  privateResult: 0,
} as API.AppAddRequest);

const oldApp = ref<API.AppVO>();

const loadData = async () => {
  if (!props.id) {
    return;
  }
  const res = await getAppVoByIdUsingGet({
    id: props.id as any,
  });
  if (res.data.code === 0 && res.data.data) {
    oldApp.value = res.data.data;
    form.value = res.data.data;
    if (form.value.appIcon) {
      iconFile.value = {
        url: form.value.appIcon,
        percent: 100,
        status: "done",
      };
    }
  } else {
    message.error("获取数据失败，" + res.data.message);
  }
};

watchEffect(() => {
  loadData();
});

const customIconRequest = async (option: any) => {
  const { onError, onSuccess, fileItem } = option;

  const res: any = await uploadFileUsingPost(
    { biz: "app_icon" },
    {},
    fileItem.file
  );
  if (res.data.code === 0 && res.data.data) {
    const url = res.data.data;
    iconFile.value = {
      name: fileItem.name,
      file: fileItem.file,
      url,
    };
    form.value.appIcon = url;
    onSuccess();
    Message.success("图标上传成功");
  } else {
    Message.error("上传失败，" + res.data.message || "");
    onError(new Error(res.data.message));
  }
};

const handleCancel = () => {
  router.back();
};

const handleSubmit = async () => {
  if (!form.value.appName) {
    message.error("请输入应用名称");
    return;
  }

  submitting.value = true;
  let res: any;

  try {
    if (props.id) {
      res = await editAppUsingPost({
        id: props.id as any,
        ...form.value,
      });
    } else {
      res = await addAppUsingPost(form.value);
    }

    if (res.data.code === 0) {
      message.success("操作成功，即将跳转到应用详情页");
      setTimeout(() => {
        router.push(`/app/detail/${props.id || res.data.data}`);
      }, 1500);
    } else {
      message.error("操作失败，" + res.data.message);
    }
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
.add-app-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px;
}

.page-header {
  margin-bottom: 30px;
  text-align: center;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 600;
  color: #1d2129;
}

.subtitle {
  margin: 0;
  font-size: 14px;
  color: #86909c;
}

.form-container {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 30px;
}

.app-form {
  width: 100%;
}

.form-main {
  display: flex;
  gap: 40px;
  margin-bottom: 30px;
}

.icon-section {
  flex: 0 0 280px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.icon-upload-area {
  background: #f7f8fa;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
}

.upload-label {
  font-size: 14px;
  font-weight: 500;
  color: #1d2129;
  margin-bottom: 15px;
}

.icon-uploader {
  display: flex;
  justify-content: center;
}

.icon-upload-wrapper {
  width: 140px;
  height: 140px;
  border-radius: 16px;
  overflow: hidden;
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  border: 2px dashed #c9cdd4;
  transition: all 0.3s;
}

.icon-upload-wrapper:hover {
  border-color: #165dff;
}

.icon-upload-wrapper:hover .icon-upload-mask {
  opacity: 1;
}

.icon-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.icon-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #86909c;
  gap: 8px;
}

.icon-placeholder .arco-icon {
  font-size: 36px;
}

.icon-placeholder span {
  font-size: 12px;
}

.icon-upload-mask {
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
  gap: 5px;
}

.icon-upload-mask span {
  font-size: 12px;
}

.upload-tips {
  margin-top: 15px;
}

.upload-tips p {
  margin: 0;
  font-size: 12px;
  color: #86909c;
  line-height: 1.8;
}

.url-input-section {
  background: #f7f8fa;
  border-radius: 12px;
  padding: 15px;
}

.section-title {
  font-size: 12px;
  color: #86909c;
  margin-bottom: 10px;
}

.form-section {
  flex: 1;
}

.form-row {
  display: flex;
  gap: 20px;
}

.form-col {
  flex: 1;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.form-actions .arco-btn {
  min-width: 120px;
}

.switch-label {
  margin-left: 12px;
  font-size: 14px;
  color: #4e5969;
}

.field-tip {
  font-size: 12px;
  color: #86909c;
}

@media (max-width: 768px) {
  .form-main {
    flex-direction: column;
  }

  .icon-section {
    flex: none;
  }

  .form-row {
    flex-direction: column;
    gap: 0;
  }
}

/* 暗黑模式 */
.dark .page-header h2 {
  color: var(--text-primary);
}

.dark .subtitle {
  color: var(--text-muted);
}

.dark .form-container {
  background: var(--bg-primary);
  box-shadow: var(--shadow-md);
}

.dark .icon-upload-area,
.dark .url-input-section {
  background: var(--bg-secondary);
}

.dark .upload-label {
  color: var(--text-primary);
}

.dark .icon-upload-wrapper {
  background-color: var(--bg-tertiary);
  border-color: var(--border);
}

.dark .icon-upload-wrapper:hover {
  border-color: var(--primary);
}

.dark .icon-placeholder {
  color: var(--text-muted);
}

.dark .icon-upload-mask {
  background-color: rgba(0, 0, 0, 0.7);
}

.dark .upload-tips p {
  color: var(--text-muted);
}

.dark .section-title {
  color: var(--text-muted);
}

.dark :deep(.arco-form-item-label) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input),
.dark :deep(.arco-textarea),
.dark :deep(.arco-select .arco-select-view) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input:hover),
.dark :deep(.arco-textarea:hover),
.dark :deep(.arco-select .arco-select-view:hover) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-input:focus-within),
.dark :deep(.arco-textarea:focus),
.dark :deep(.arco-select.arco-select-focused .arco-select-view) {
  border-color: var(--primary) !important;
  box-shadow: 0 0 0 3px rgba(60, 126, 255, 0.2) !important;
}

.dark :deep(.arco-input::placeholder),
.dark :deep(.arco-textarea::placeholder) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-input-prefix) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-select .arco-select-view-value-text),
.dark :deep(.arco-select .arco-select-view-value) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-select .arco-select-view-suffix .arco-select-view-icon) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-select-dropdown) {
  background: var(--bg-primary) !important;
  border: 1px solid var(--border-light) !important;
}

.dark :deep(.arco-select-option) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-select-option:hover) {
  background: var(--bg-secondary) !important;
}

.dark :deep(.arco-select-option-selected) {
  background: var(--primary-light) !important;
  color: var(--primary) !important;
}

.dark .switch-label {
  color: var(--text-secondary);
}

.dark .field-tip {
  color: var(--text-muted);
}

.dark .form-actions {
  border-top-color: var(--border-light);
}
</style>
