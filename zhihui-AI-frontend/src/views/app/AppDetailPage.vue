<template>
  <div id="appDetailPage">
    <a-spin :loading="loading" class="page-loading">
      <div class="app-header">
        <div class="app-cover">
          <img :src="data.appIcon" :alt="data.appName" class="cover-image" />
          <div class="cover-gradient"></div>
        </div>
        <div class="app-info">
          <div class="app-meta">
            <a-tag v-if="data.appType === 0" color="arcoblue" size="large">
              <template #icon><icon-check-circle /></template>
              测评类
            </a-tag>
            <a-tag v-else color="green" size="large">
              <template #icon><icon-star /></template>
              得分类
            </a-tag>
            <a-tag v-if="data.scoringStrategy === 0" color="orangered" size="large">
              AI 评分
            </a-tag>
            <a-tag v-else color="purple" size="large">
              自定义评分
            </a-tag>
          </div>
          <h1 class="app-title">{{ data.appName }}</h1>
          <p class="app-desc">{{ data.appDesc || '暂无描述' }}</p>
          <div class="app-author">
            <a-avatar :size="40" :image-url="data.user?.userAvatar" class="author-avatar">
              <icon-user v-if="!data.user?.userAvatar" />
            </a-avatar>
            <div class="author-info">
              <span class="author-name">{{ data.user?.userName ?? "无名" }}</span>
              <span class="create-time">
                <icon-clock-circle />
                {{ dayjs(data.createTime).format("YYYY-MM-DD HH:mm") }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div class="app-actions">
        <a-button type="primary" size="large" :href="`/answer/do/${id}`" class="action-btn primary-btn">
          <template #icon><icon-play-arrow /></template>
          开始答题
        </a-button>
        <a-button size="large" @click="doShare" class="action-btn">
          <template #icon><icon-share-alt /></template>
          分享应用
        </a-button>
        <template v-if="isMy">
          <a-divider direction="vertical" class="action-divider" />
          <a-button size="large" :href="`/add/question/${id}`" class="action-btn">
            <template #icon><icon-edit /></template>
            设置题目
          </a-button>
          <a-button size="large" :href="`/add/scoring_result/${id}`" class="action-btn">
            <template #icon><icon-trophy /></template>
            设置评分
          </a-button>
          <a-button size="large" :href="`/add/app/${id}`" class="action-btn">
            <template #icon><icon-settings /></template>
            修改应用
          </a-button>
        </template>
      </div>

      <div class="app-content">
        <a-card class="info-card" title="应用信息">
          <template #extra>
            <a-button type="text" size="small" @click="showMore = !showMore">
              {{ showMore ? '收起' : '展开' }}
              <icon-down v-if="!showMore" />
              <icon-up v-else />
            </a-button>
          </template>
          <a-descriptions :column="{ xs: 1, sm: 2, md: 3 }" bordered>
            <a-descriptions-item label="应用类型">
              {{ APP_TYPE_MAP[data.appType] }}
            </a-descriptions-item>
            <a-descriptions-item label="评分策略">
              {{ APP_SCORING_STRATEGY_MAP[data.scoringStrategy] }}
            </a-descriptions-item>
            <a-descriptions-item label="创建时间">
              {{ dayjs(data.createTime).format("YYYY-MM-DD HH:mm:ss") }}
            </a-descriptions-item>
            <a-descriptions-item v-if="showMore" label="应用ID">
              <a-typography-text copyable>{{ data.id }}</a-typography-text>
            </a-descriptions-item>
            <a-descriptions-item v-if="showMore" label="用户ID">
              <a-typography-text copyable>{{ data.userId }}</a-typography-text>
            </a-descriptions-item>
          </a-descriptions>
        </a-card>

        <a-card v-if="isMy" class="quick-actions-card" title="快捷操作">
          <div class="quick-actions">
            <div class="quick-action-item" @click="router.push(`/answer/do/${id}`)">
              <div class="action-icon play">
                <icon-play-arrow />
              </div>
              <span>预览答题</span>
            </div>
            <div class="quick-action-item" @click="router.push(`/add/question/${id}`)">
              <div class="action-icon edit">
                <icon-edit />
              </div>
              <span>编辑题目</span>
            </div>
            <div class="quick-action-item" @click="router.push(`/add/scoring_result/${id}`)">
              <div class="action-icon score">
                <icon-trophy />
              </div>
              <span>评分设置</span>
            </div>
            <div class="quick-action-item" @click="router.push(`/statistic/${id}`)">
              <div class="action-icon stats">
                <icon-bar-chart />
              </div>
              <span>数据统计</span>
            </div>
          </div>
        </a-card>
      </div>
    </a-spin>
    <ShareModal :link="shareLink" title="应用分享" ref="shareModalRef" />
  </div>
</template>

<script setup lang="ts">
import { computed, defineProps, ref, watchEffect, withDefaults } from "vue";
import API from "@/api";
import { getAppVoByIdUsingGet } from "@/api/appController";
import message from "@arco-design/web-vue/es/message";
import { useRouter } from "vue-router";
import { dayjs } from "@arco-design/web-vue/es/_utils/date";
import { useLoginUserStore } from "@/store/userStore";
import { APP_SCORING_STRATEGY_MAP, APP_TYPE_MAP } from "@/constant/app";
import ShareModal from "@/components/ShareModal.vue";
import {
  IconPlayArrow,
  IconShareAlt,
  IconEdit,
  IconTrophy,
  IconSettings,
  IconUser,
  IconClockCircle,
  IconCheckCircle,
  IconStar,
  IconBarChart,
  IconDown,
  IconUp,
} from "@arco-design/web-vue/es/icon";

interface Props {
  id: string;
}

const props = withDefaults(defineProps<Props>(), {
  id: () => {
    return "";
  },
});

const router = useRouter();
const data = ref<API.AppVO>({});
const loading = ref(true);
const showMore = ref(false);

const loginUserStore = useLoginUserStore();
let loginUserId = loginUserStore.loginUser?.id;

const isMy = computed(() => {
  return loginUserId && loginUserId === data.value.userId;
});

const loadData = async () => {
  if (!props.id) {
    return;
  }
  loading.value = true;
  try {
    const res = await getAppVoByIdUsingGet({
      id: props.id as any,
    });
    if (res.data.code === 0) {
      data.value = res.data.data as any;
    } else {
      message.error("获取数据失败，" + res.data.message);
    }
  } finally {
    loading.value = false;
  }
};

watchEffect(() => {
  loadData();
});

const shareModalRef = ref();
const shareLink = `${window.location.protocol}//${window.location.host}/app/detail/${props.id}`;

const doShare = (e: Event) => {
  if (shareModalRef.value) {
    shareModalRef.value.openModal();
  }
  e.stopPropagation();
};
</script>

<style scoped>
#appDetailPage {
  max-width: 1000px;
  margin: 0 auto;
}

.page-loading {
  width: 100%;
}

.app-header {
  position: relative;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  overflow: hidden;
  margin-bottom: 24px;
  box-shadow: var(--shadow-sm);
}

.app-cover {
  height: 200px;
  position: relative;
  overflow: hidden;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-gradient {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100px;
  background: linear-gradient(to top, var(--bg-primary), transparent);
}

.app-info {
  padding: 0 32px 32px;
  margin-top: -60px;
  position: relative;
}

.app-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.app-title {
  font-size: 32px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
  line-height: 1.3;
}

.app-desc {
  font-size: 16px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 20px;
  max-width: 700px;
}

.app-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-avatar {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  color: white;
}

.author-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.create-time {
  font-size: 13px;
  color: var(--text-muted);
  display: flex;
  align-items: center;
  gap: 4px;
}

.app-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  padding: 20px 24px;
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
  box-shadow: var(--shadow-sm);
}

.action-btn {
  font-weight: 500;
}

.primary-btn {
  min-width: 140px;
}

.action-divider {
  height: 24px;
  margin: 0 8px;
}

.app-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.info-card,
.quick-actions-card {
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: var(--shadow-sm);
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.quick-action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 20px;
  border-radius: var(--radius-lg);
  background: var(--bg-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.quick-action-item:hover {
  background: var(--bg-tertiary);
  transform: translateY(-2px);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.action-icon.play {
  background: var(--primary-light);
  color: var(--primary);
}

.action-icon.edit {
  background: var(--warning-light);
  color: var(--warning);
}

.action-icon.score {
  background: var(--success-light);
  color: var(--success);
}

.action-icon.stats {
  background: #f2e8ff;
  color: #722ed1;
}

.quick-action-item span {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
}

@media (max-width: 768px) {
  .app-cover {
    height: 150px;
  }

  .app-info {
    padding: 0 20px 24px;
  }

  .app-title {
    font-size: 24px;
  }

  .app-desc {
    font-size: 14px;
  }

  .app-actions {
    padding: 16px;
  }

  .quick-actions {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 暗黑模式 */
.dark #appDetailPage {
  background: var(--bg-primary);
}

.dark .app-header {
  background: var(--bg-secondary);
}

.dark .cover-gradient {
  background: linear-gradient(to bottom, transparent, var(--bg-secondary));
}

.dark .app-title {
  color: var(--text-primary);
}

.dark .app-desc {
  color: var(--text-secondary);
}

.dark .author-name {
  color: var(--text-primary);
}

.dark .create-time {
  color: var(--text-muted);
}

.dark .app-actions {
  background: var(--bg-primary);
}

.dark .action-btn {
  background: var(--bg-secondary);
  border-color: var(--border);
  color: var(--text-secondary);
}

.dark .action-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.dark .action-divider {
  border-color: var(--border);
}

.dark .info-card,
.dark .quick-actions-card {
  background: var(--bg-primary);
  box-shadow: var(--shadow-md);
}

.dark :deep(.arco-card-header) {
  border-color: var(--border-light);
}

.dark :deep(.arco-card-title) {
  color: var(--text-primary);
}

.dark :deep(.arco-descriptions-item-label) {
  color: var(--text-muted);
}

.dark :deep(.arco-descriptions-item-value) {
  color: var(--text-primary);
}

.dark :deep(.arco-descriptions-row:not(:last-child)) {
  border-color: var(--border-light);
}

.dark .quick-action-item {
  background: var(--bg-secondary);
}

.dark .quick-action-item:hover {
  background: var(--bg-tertiary);
}

.dark .quick-action-item span {
  color: var(--text-secondary);
}
</style>
