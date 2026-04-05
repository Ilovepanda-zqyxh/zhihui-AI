<template>
  <div id="adminUserPage">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <icon-user-group class="title-icon" />
          用户管理
        </h1>
        <p class="page-desc">管理平台上的所有用户</p>
      </div>
      <div class="header-stats">
        <div class="stat-card">
          <div class="stat-value">{{ total }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
    </div>

    <a-card class="search-card">
      <a-form
        :model="formSearchParams"
        layout="inline"
        @submit="doSearch"
        class="search-form"
      >
        <a-form-item field="userName" label="用户名">
          <a-input
            allow-clear
            v-model="formSearchParams.userName"
            placeholder="请输入用户名"
            style="width: 200px"
          />
        </a-form-item>
        <a-form-item field="userRole" label="用户角色">
          <a-select
            v-model="formSearchParams.userRole"
            placeholder="全部角色"
            allow-clear
            style="width: 150px"
          >
            <a-option value="user">普通用户</a-option>
            <a-option value="admin">管理员</a-option>
          </a-select>
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" html-type="submit">
              <template #icon><icon-search /></template>
              搜索
            </a-button>
            <a-button @click="resetSearch">
              <template #icon><icon-refresh /></template>
              重置
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>

    <a-card class="table-card">
      <a-table
        :columns="columns"
        :data="dataList"
        :pagination="{
          showTotal: true,
          pageSize: searchParams.pageSize,
          current: searchParams.current,
          total,
          showPageSize: true,
        }"
        :bordered="false"
        :stripe="true"
        @page-change="onPageChange"
        @page-size-change="onPageSizeChange"
      >
        <template #userAvatar="{ record }">
          <a-avatar :size="48" :image-url="record.userAvatar" class="user-avatar">
            <icon-user v-if="!record.userAvatar" />
          </a-avatar>
        </template>
        <template #userInfo="{ record }">
          <div class="user-info-cell">
            <span class="user-name">{{ record.userName || '未设置昵称' }}</span>
            <span class="user-account">@{{ record.userAccount }}</span>
          </div>
        </template>
        <template #id="{ record }">
          <a-tooltip :content="String(record.id)">
            <span class="id-cell">{{ formatId(record.id) }}</span>
          </a-tooltip>
        </template>
        <template #userProfile="{ record }">
          <a-tooltip :content="record.userProfile" v-if="record.userProfile">
            <span class="profile-text">{{ record.userProfile }}</span>
          </a-tooltip>
          <span v-else class="empty-text">-</span>
        </template>
        <template #userRole="{ record }">
          <a-tag :color="record.userRole === 'admin' ? 'purple' : 'arcoblue'" size="small">
            {{ record.userRole === 'admin' ? '管理员' : '普通用户' }}
          </a-tag>
        </template>
        <template #createTime="{ record }">
          <span class="time-text">{{ dayjs(record.createTime).format("YYYY-MM-DD HH:mm") }}</span>
        </template>
        <template #updateTime="{ record }">
          <span class="time-text">{{ dayjs(record.updateTime).format("YYYY-MM-DD HH:mm") }}</span>
        </template>
        <template #optional="{ record }">
          <a-space>
            <a-popconfirm
              content="确定要删除此用户吗？"
              @ok="doDelete(record)"
            >
              <a-button size="small" status="danger">
                <template #icon><icon-delete /></template>
                删除
              </a-button>
            </a-popconfirm>
          </a-space>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, watchEffect } from "vue";
import {
  deleteUserUsingPost,
  listUserByPageUsingPost,
} from "@/api/userController";
import API from "@/api";
import message from "@arco-design/web-vue/es/message";
import { dayjs } from "@arco-design/web-vue/es/_utils/date";
import { formatId } from "@/utils/format";
import {
  IconUserGroup,
  IconSearch,
  IconRefresh,
  IconDelete,
  IconUser,
} from "@arco-design/web-vue/es/icon";

const formSearchParams = ref<API.UserQueryRequest>({});

const initSearchParams = {
  current: 1,
  pageSize: 10,
  sortOrder: "descend" as const,
  sortField: "createTime",
};

const searchParams = ref<API.UserQueryRequest>({
  ...initSearchParams,
});
const dataList = ref<API.User[]>([]);
const total = ref<number>(0);

const loadData = async () => {
  const res = await listUserByPageUsingPost(searchParams.value);
  if (res.data.code === 0) {
    dataList.value = res.data.data?.records || [];
    total.value = res.data.data?.total || 0;
  } else {
    message.error("获取数据失败，" + res.data.message);
  }
};

const doSearch = () => {
  searchParams.value = {
    ...initSearchParams,
    ...formSearchParams.value,
  };
};

const resetSearch = () => {
  formSearchParams.value = {};
  searchParams.value = { ...initSearchParams };
};

const onPageChange = (page: number) => {
  searchParams.value = {
    ...searchParams.value,
    current: page,
  };
};

const onPageSizeChange = (pageSize: number) => {
  searchParams.value = {
    ...searchParams.value,
    pageSize,
    current: 1,
  };
};

const doDelete = async (record: API.User) => {
  if (!record.id) return;
  const res = await deleteUserUsingPost({ id: record.id });
  if (res.data.code === 0) {
    message.success("删除成功");
    loadData();
  } else {
    message.error("删除失败，" + res.data.message);
  }
};

watchEffect(() => {
  loadData();
});

const columns = [
  { title: "ID", dataIndex: "id", slotName: "id", width: 100 },
  { title: "头像", dataIndex: "userAvatar", slotName: "userAvatar", width: 80 },
  { title: "用户信息", dataIndex: "userInfo", slotName: "userInfo", width: 180 },
  { title: "简介", dataIndex: "userProfile", slotName: "userProfile", width: 200, ellipsis: true },
  { title: "角色", dataIndex: "userRole", slotName: "userRole", width: 100 },
  { title: "创建时间", dataIndex: "createTime", slotName: "createTime", width: 140 },
  { title: "更新时间", dataIndex: "updateTime", slotName: "updateTime", width: 140 },
  { title: "操作", slotName: "optional", width: 100, fixed: "right" },
];
</script>

<style scoped>
#adminUserPage {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: 24px;
  box-shadow: var(--shadow-sm);
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.title-icon {
  color: var(--primary);
}

.page-desc {
  font-size: 14px;
  color: var(--text-secondary);
}

.header-stats {
  display: flex;
  gap: 16px;
}

.stat-card {
  background: linear-gradient(135deg, var(--primary-light) 0%, #e6f4ff 100%);
  border-radius: var(--radius-lg);
  padding: 16px 24px;
  text-align: center;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary);
}

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.search-card,
.table-card {
  border-radius: var(--radius-xl);
  border: none;
  box-shadow: var(--shadow-sm);
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.user-avatar {
  border-radius: var(--radius-full);
}

.user-info-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-weight: 500;
  color: var(--text-primary);
}

.user-account {
  font-size: 12px;
  color: var(--text-muted);
}

.profile-text {
  font-size: 13px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 180px;
}

.id-cell {
  font-family: monospace;
  font-size: 12px;
  color: var(--text-muted);
  cursor: pointer;
}

.time-text {
  font-size: 12px;
  color: var(--text-secondary);
}

.empty-text {
  color: var(--text-disabled);
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
  }

  .header-stats {
    width: 100%;
  }

  .stat-card {
    flex: 1;
  }
}

/* 暗黑模式 */
.dark #adminUserPage {
  background: var(--bg-primary);
}

.dark .page-title {
  color: var(--text-primary);
}

.dark .page-desc {
  color: var(--text-muted);
}

.dark .stat-card {
  background: var(--bg-secondary);
  border-color: var(--border);
}

.dark .stat-value {
  color: var(--primary);
}

.dark .stat-label {
  color: var(--text-muted);
}

.dark .search-card,
.dark .table-card {
  background: var(--bg-primary);
  box-shadow: var(--shadow-md);
}

.dark :deep(.arco-card-header) {
  border-color: var(--border-light);
}

.dark :deep(.arco-form-item-label) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input),
.dark :deep(.arco-select .arco-select-view) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input:hover),
.dark :deep(.arco-select .arco-select-view:hover) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-input:focus-within),
.dark :deep(.arco-select.arco-select-focused .arco-select-view) {
  border-color: var(--primary) !important;
  box-shadow: 0 0 0 3px rgba(60, 126, 255, 0.2) !important;
}

.dark :deep(.arco-input::placeholder) {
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

.dark .user-name {
  color: var(--text-primary);
}

.dark .user-account {
  color: var(--text-muted);
}

.dark .profile-text {
  color: var(--text-secondary);
}

.dark .id-cell {
  color: var(--text-muted);
}

.dark .time-text {
  color: var(--text-secondary);
}

.dark :deep(.arco-table) {
  background: transparent;
}

.dark :deep(.arco-table-th) {
  background: var(--bg-secondary);
  color: var(--text-primary);
}

.dark :deep(.arco-table-td) {
  border-color: var(--border-light);
  color: var(--text-primary);
}

.dark :deep(.arco-table-tr:hover .arco-table-td) {
  background: var(--bg-secondary);
}
</style>
