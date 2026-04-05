<template>
  <a-dropdown trigger="click" position="br" @visible-change="handleVisibleChange">
    <a-tooltip content="消息通知" position="bottom">
      <a-button type="text" class="notification-btn">
        <a-badge :count="unreadCount" :max-count="99" :dot="false" class="notification-badge">
          <div class="icon-wrapper">
            <icon-notification :style="{ fontSize: '20px' }" class="bell-icon" />
            <div v-if="unreadCount > 0" class="bell-ring"></div>
          </div>
        </a-badge>
      </a-button>
    </a-tooltip>
    <template #content>
      <div class="notification-panel">
        <div class="notification-header">
          <span class="title">消息通知</span>
          <a-button 
            type="text" 
            size="small" 
            @click="handleReadAll" 
            v-if="unreadCount > 0"
            class="read-all-btn"
          >
            <template #icon><icon-check /></template>
            全部已读
          </a-button>
        </div>
        <a-tabs v-model:active-key="activeTab" @change="handleTabChange" class="notification-tabs">
          <a-tab-pane key="all">
            <template #title>
              <span>全部</span>
            </template>
          </a-tab-pane>
          <a-tab-pane key="unread">
            <template #title>
              <span>未读</span>
              <a-badge v-if="unreadCount > 0" :count="unreadCount" :max-count="99" class="tab-badge" />
            </template>
          </a-tab-pane>
        </a-tabs>
        <a-spin :loading="loading" class="notification-spin">
          <TransitionGroup name="list" tag="div" class="notification-list" v-if="notificationList.length > 0">
            <div
              v-for="item in notificationList"
              :key="item.id"
              class="notification-item"
              :class="{ unread: item.isRead === 0 }"
              @click="handleItemClick(item)"
            >
              <div class="item-icon" :class="`type-${item.type}`">
                <icon-check-circle-fill v-if="item.type === 1" />
                <icon-info-circle v-else-if="item.type === 0" />
                <icon-heart v-else-if="item.type === 2" />
                <icon-message v-else-if="item.type === 3" />
                <icon-notification v-else />
              </div>
              <div class="item-content">
                <div class="item-title">{{ item.title }}</div>
                <div class="item-desc">{{ item.content }}</div>
                <div class="item-time">{{ formatTime(item.createTime) }}</div>
              </div>
              <a-button
                type="text"
                size="small"
                class="delete-btn"
                @click.stop="handleDelete(item.id)"
              >
                <icon-delete />
              </a-button>
            </div>
          </TransitionGroup>
          <a-empty v-else description="暂无通知" class="empty-state">
            <template #image>
              <icon-notification :style="{ fontSize: '48px', color: 'var(--text-disabled)' }" />
            </template>
          </a-empty>
        </a-spin>
      </div>
    </template>
  </a-dropdown>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { Message } from '@arco-design/web-vue';
import {
  getNotificationList,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  deleteNotification,
} from '@/api/notificationController';
import { dayjs } from '@arco-design/web-vue/es/_utils/date';

const unreadCount = ref(0);
const notificationList = ref<API.Notification[]>([]);
const activeTab = ref('all');
const loading = ref(false);

const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount();
    if (res.data.code === 0) {
      unreadCount.value = res.data.data || 0;
    }
  } catch (e) {
    console.error('获取未读数量失败', e);
  }
};

const loadNotifications = async () => {
  loading.value = true;
  try {
    const res = await getNotificationList({
      isRead: activeTab.value === 'unread' ? 0 : undefined,
      current: 1,
      pageSize: 20,
    });
    if (res.data.code === 0) {
      notificationList.value = res.data.data?.records || [];
    }
  } catch (e) {
    console.error('获取通知列表失败', e);
  } finally {
    loading.value = false;
  }
};

const handleVisibleChange = (visible: boolean) => {
  if (visible) {
    loadNotifications();
  }
};

const handleTabChange = () => {
  loadNotifications();
};

const handleItemClick = async (item: API.Notification) => {
  if (item.isRead === 0) {
    try {
      await markAsRead(item.id!);
      item.isRead = 1;
      unreadCount.value = Math.max(0, unreadCount.value - 1);
    } catch (e) {
      console.error('标记已读失败', e);
    }
  }
};

const handleReadAll = async () => {
  try {
    await markAllAsRead();
    notificationList.value.forEach((item) => {
      item.isRead = 1;
    });
    unreadCount.value = 0;
    Message.success('已全部标记为已读');
  } catch (e) {
    Message.error('操作失败');
  }
};

const handleDelete = async (id?: number) => {
  if (!id) return;
  try {
    await deleteNotification(id);
    notificationList.value = notificationList.value.filter((item) => item.id !== id);
    Message.success('删除成功');
  } catch (e) {
    Message.error('删除失败');
  }
};

const formatTime = (time?: string) => {
  if (!time) return '';
  return dayjs(time).format('MM-DD HH:mm');
};

onMounted(() => {
  loadUnreadCount();
});
</script>

<style scoped>
.notification-btn {
  color: var(--text-secondary);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.notification-btn:hover {
  color: var(--primary);
  background: var(--bg-secondary);
  transform: scale(1.05);
}

.notification-btn:active {
  transform: scale(0.95);
}

.icon-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.bell-icon {
  transition: transform 0.3s ease;
}

.notification-btn:hover .bell-icon {
  transform: rotate(15deg);
}

.bell-ring {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 8px;
  height: 8px;
  background: var(--danger);
  border-radius: 50%;
  animation: pulse-ring 1.5s ease-in-out infinite;
}

@keyframes pulse-ring {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.5);
    opacity: 0.5;
  }
}

.notification-badge :deep(.arco-badge-number) {
  font-size: 10px;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  padding: 0 4px;
  background: var(--danger);
  box-shadow: 0 2px 8px rgba(245, 63, 63, 0.4);
}

.notification-panel {
  width: 360px;
  max-height: 480px;
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid var(--border-light);
  background: var(--bg-primary);
}

.notification-header .title {
  font-weight: 600;
  font-size: 16px;
  color: var(--text-primary);
}

.read-all-btn {
  color: var(--primary);
  font-size: 12px;
}

.read-all-btn:hover {
  background: var(--primary-light);
}

.notification-tabs {
  padding: 0 16px;
  background: var(--bg-primary);
}

.notification-tabs :deep(.arco-tabs-nav) {
  margin-bottom: 0;
}

.tab-badge {
  margin-left: 4px;
}

.tab-badge :deep(.arco-badge-number) {
  font-size: 10px;
  min-width: 14px;
  height: 14px;
  line-height: 14px;
}

.notification-spin {
  width: 100%;
}

.notification-list {
  max-height: 320px;
  overflow-y: auto;
  padding: 8px 0;
}

.notification-list::-webkit-scrollbar {
  width: 4px;
}

.notification-list::-webkit-scrollbar-track {
  background: transparent;
}

.notification-list::-webkit-scrollbar-thumb {
  background: var(--border);
  border-radius: 2px;
}

.notification-list::-webkit-scrollbar-thumb:hover {
  background: var(--text-muted);
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  gap: 12px;
  position: relative;
  margin: 0 8px;
  border-radius: var(--radius-md);
}

.notification-item:hover {
  background: var(--bg-secondary);
  transform: translateX(4px);
}

.notification-item.unread {
  background: var(--primary-light);
}

.notification-item.unread::before {
  content: '';
  position: absolute;
  left: 4px;
  top: 50%;
  transform: translateY(-50%);
  width: 6px;
  height: 6px;
  background: var(--primary);
  border-radius: 50%;
  box-shadow: 0 0 8px var(--primary);
}

.item-icon {
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-secondary);
  border-radius: 50%;
  font-size: 18px;
  transition: all 0.2s ease;
}

.notification-item:hover .item-icon {
  transform: scale(1.1);
}

.item-icon.type-0 {
  color: var(--primary);
  background: var(--primary-light);
}

.item-icon.type-1 {
  color: var(--success);
  background: var(--success-light);
}

.item-icon.type-2 {
  color: #f5222d;
  background: var(--danger-light);
}

.item-icon.type-3 {
  color: var(--warning);
  background: var(--warning-light);
}

.item-content {
  flex: 1;
  min-width: 0;
}

.item-title {
  font-weight: 500;
  font-size: 14px;
  color: var(--text-primary);
  margin-bottom: 4px;
  line-height: 1.4;
}

.item-desc {
  font-size: 13px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.item-time {
  font-size: 11px;
  color: var(--text-muted);
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-time::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 4px;
  background: var(--text-muted);
  border-radius: 50%;
}

.delete-btn {
  opacity: 0;
  color: var(--text-muted);
  transition: all 0.2s ease;
}

.notification-item:hover .delete-btn {
  opacity: 1;
}

.delete-btn:hover {
  color: var(--danger);
  background: var(--danger-light);
}

.empty-state {
  padding: 40px 20px;
}

.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.list-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

.list-move {
  transition: transform 0.3s ease;
}
</style>
