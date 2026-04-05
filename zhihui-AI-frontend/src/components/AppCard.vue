<template>
  <div class="app-card-wrapper">
    <a-card class="appCard hover-lift" @click="doCardClick">
      <template #cover>
        <div class="card-cover">
          <img
            :alt="app.appName"
            :src="app.appIcon"
            class="cover-image"
          />
          <div class="cover-overlay">
            <div class="overlay-content">
              <icon-eye class="overlay-icon" />
              <span class="view-btn">查看详情</span>
            </div>
          </div>
          <div class="card-badge">
            <a-tag v-if="app.appType === 0" color="arcoblue" size="small">
              <template #icon><icon-apps /></template>
              测评
            </a-tag>
            <a-tag v-else color="green" size="small">
              <template #icon><icon-trophy /></template>
              得分
            </a-tag>
          </div>
        </div>
      </template>
      <template #actions>
        <span class="icon-hover" @click="doShare">
          <icon-share-internal />
        </span>
      </template>
      <a-card-meta>
        <template #title>
          <div class="card-title">
            <span class="title-text">{{ app.appName }}</span>
          </div>
        </template>
        <template #description>
          <p class="card-desc">{{ app.appDesc || '暂无描述' }}</p>
        </template>
        <template #avatar>
          <div class="card-author">
            <a-avatar
              :size="28"
              :image-url="app.user?.userAvatar"
              class="author-avatar"
            >
              <icon-user v-if="!app.user?.userAvatar" />
            </a-avatar>
            <div class="author-info">
              <span class="author-name">{{ app.user?.userName ?? "无名" }}</span>
              <span class="app-time">{{ formatTime(app.createTime) }}</span>
            </div>
          </div>
        </template>
      </a-card-meta>
    </a-card>
    <ShareModal :link="shareLink" title="应用分享" ref="shareModalRef" />
  </div>
</template>

<script setup lang="ts">
import { IconShareInternal, IconUser, IconEye, IconApps, IconTrophy } from "@arco-design/web-vue/es/icon";
import API from "@/api";
import { defineProps, ref, withDefaults } from "vue";
import { useRouter } from "vue-router";
import ShareModal from "@/components/ShareModal.vue";

interface Props {
  app: API.AppVO;
}

const props = withDefaults(defineProps<Props>(), {
  app: () => {
    return {};
  },
});

const router = useRouter();
const doCardClick = () => {
  router.push(`/app/detail/${props.app.id}`);
};

const shareModalRef = ref();

const shareLink = `${window.location.protocol}//${window.location.host}/app/detail/${props.app.id}`;

const doShare = (e: Event) => {
  if (shareModalRef.value) {
    shareModalRef.value.openModal();
  }
  e.stopPropagation();
};

const formatTime = (time: string | undefined) => {
  if (!time) return '';
  const date = new Date(time);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const days = Math.floor(diff / (1000 * 60 * 60 * 24));
  if (days === 0) return '今天';
  if (days === 1) return '昨天';
  if (days < 7) return `${days}天前`;
  if (days < 30) return `${Math.floor(days / 7)}周周`;
  return `${Math.floor(days / 30)}个月前`;
};
</script>

<style scoped>
.app-card-wrapper {
  height: 100%;
}

.appCard {
  cursor: pointer;
  height: 100%;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  overflow: hidden;
  transition: all var(--transition-normal);
  position: relative;
}

.appCard::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: var(--radius-lg);
  padding: 1px;
  background: linear-gradient(135deg, transparent 0%, transparent 100%);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  opacity: 0;
  transition: opacity var(--transition-fast);
  pointer-events: none;
  z-index: 1;
}

.appCard:hover::before {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-hover) 100%);
  opacity: 1;
}

.appCard:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(22, 93, 255, 0.15);
  border-color: transparent;
}

.card-cover {
  height: 180px;
  overflow: hidden;
  position: relative;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-tertiary) 100%);
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.appCard:hover .cover-image {
  transform: scale(1.1);
}

.cover-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, transparent 0%, rgba(0, 0, 0, 0.6) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all var(--transition-normal);
}

.appCard:hover .cover-overlay {
  opacity: 1;
}

.overlay-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  transform: translateY(20px);
  opacity: 0;
  transition: all var(--transition-normal);
}

.appCard:hover .overlay-content {
  transform: translateY(0);
  opacity: 1;
}

.overlay-icon {
  font-size: 24px;
  color: white;
  animation: bounce 1s ease infinite;
}

.view-btn {
  color: white;
  font-size: 14px;
  font-weight: 500;
  padding: 8px 20px;
  border: 2px solid white;
  border-radius: var(--radius-full);
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(4px);
  transition: all var(--transition-fast);
}

.view-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: scale(1.05);
}

.card-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 2;
}

.card-badge :deep(.arco-tag) {
  backdrop-filter: blur(4px);
  animation: fadeInDown 0.5s ease;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title-text {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color var(--transition-fast);
}

.appCard:hover .title-text {
  color: var(--primary);
}

.card-desc {
  font-size: 13px;
  color: var(--text-muted);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin: 0;
  min-height: 40px;
}

.card-author {
  display: flex;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid var(--border-light);
  margin-top: 12px;
}

.author-avatar {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  color: white;
  flex-shrink: 0;
  transition: transform var(--transition-fast);
}

.appCard:hover .author-avatar {
  transform: scale(1.1) rotate(-5deg);
}

.author-info {
  display: flex;
  flex-direction: column;
  margin-left: 10px;
  line-height: 1.3;
}

.author-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-secondary);
}

.app-time {
  font-size: 11px;
  color: var(--text-muted);
}

.icon-hover {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  color: var(--text-muted);
}

.icon-hover:hover {
  background: var(--primary-light);
  color: var(--primary);
  transform: scale(1.1) rotate(15deg);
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

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-5px);
  }
  60% {
    transform: translateY(-3px);
  }
}
</style>
