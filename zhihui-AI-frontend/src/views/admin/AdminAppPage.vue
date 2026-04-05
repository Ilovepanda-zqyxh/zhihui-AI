<template>
  <div id="adminAppPage">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <icon-apps class="title-icon" />
          应用管理
        </h1>
        <p class="page-desc">管理和审核平台上的所有应用</p>
      </div>
      <div class="header-stats">
        <div class="stat-card">
          <div class="stat-value">{{ total }}</div>
          <div class="stat-label">总应用数</div>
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
        <a-form-item field="appName" label="应用名称">
          <a-input
            v-model="formSearchParams.appName"
            placeholder="请输入应用名称"
            allow-clear
            style="width: 200px"
          />
        </a-form-item>
        <a-form-item field="reviewStatus" label="审核状态">
          <a-select
            v-model="formSearchParams.reviewStatus"
            placeholder="全部状态"
            allow-clear
            style="width: 150px"
          >
            <a-option :value="0">待审核</a-option>
            <a-option :value="1">已通过</a-option>
            <a-option :value="2">已拒绝</a-option>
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
      <template #title>
        <div class="table-header">
          <span>应用列表</span>
          <div class="batch-actions" v-if="selectedKeys.length > 0">
            <span class="selected-count">已选择 {{ selectedKeys.length }} 项</span>
            <a-space>
              <a-button
                type="primary"
                status="success"
                size="small"
                @click="handleBatchReview(REVIEW_STATUS_ENUM.PASS)"
              >
                <template #icon><icon-check /></template>
                批量通过
              </a-button>
              <a-button
                status="warning"
                size="small"
                @click="showBatchRejectModal"
              >
                <template #icon><icon-close /></template>
                批量拒绝
              </a-button>
              <a-button
                status="danger"
                size="small"
                @click="showBatchDeleteCaptcha"
              >
                <template #icon><icon-delete /></template>
                批量删除
              </a-button>
            </a-space>
          </div>
        </div>
      </template>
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
        :row-selection="rowSelection"
        v-model:selectedKeys="selectedKeys"
        @page-change="onPageChange"
        @page-size-change="onPageSizeChange"
      >
        <template #appIcon="{ record }">
          <a-image
            :src="record.appIcon"
            :width="48"
            :height="48"
            fit="cover"
            class="app-icon"
          />
        </template>
        <template #appName="{ record }">
          <div class="app-name-cell">
            <span class="name-text">{{ record.appName }}</span>
            <a-tooltip :content="record.appDesc" v-if="record.appDesc">
              <span class="desc-text">{{ record.appDesc }}</span>
            </a-tooltip>
          </div>
        </template>
        <template #id="{ record }">
          <a-tooltip :content="String(record.id)">
            <span class="id-cell">{{ formatId(record.id) }}</span>
          </a-tooltip>
        </template>
        <template #userId="{ record }">
          <a-tooltip :content="String(record.userId)">
            <span class="id-cell">{{ formatId(record.userId) }}</span>
          </a-tooltip>
        </template>
        <template #reviewerId="{ record }">
          <a-tooltip :content="String(record.reviewerId)" v-if="record.reviewerId">
            <span class="id-cell">{{ formatId(record.reviewerId) }}</span>
          </a-tooltip>
          <span v-else class="empty-text">-</span>
        </template>
        <template #appType="{ record }">
          <a-tag :color="record.appType === 0 ? 'arcoblue' : 'green'" size="small">
            {{ APP_TYPE_MAP[record.appType] }}
          </a-tag>
        </template>
        <template #scoringStrategy="{ record }">
          <a-tag :color="record.scoringStrategy === 0 ? 'orangered' : 'purple'" size="small">
            {{ APP_SCORING_STRATEGY_MAP[record.scoringStrategy] }}
          </a-tag>
        </template>
        <template #reviewStatus="{ record }">
          <a-tag :color="getReviewStatusColor(record.reviewStatus)" size="small">
            {{ REVIEW_STATUS_MAP[record.reviewStatus] }}
          </a-tag>
        </template>
        <template #reviewTime="{ record }">
          <span v-if="record.reviewTime" class="time-text">
            {{ dayjs(record.reviewTime).format("YYYY-MM-DD HH:mm") }}
          </span>
          <span v-else class="empty-text">-</span>
        </template>
        <template #createTime="{ record }">
          <span class="time-text">{{ dayjs(record.createTime).format("YYYY-MM-DD HH:mm") }}</span>
        </template>
        <template #optional="{ record }">
          <a-space>
            <a-button
              v-if="record.reviewStatus !== REVIEW_STATUS_ENUM.PASS"
              type="primary"
              size="small"
              status="success"
              @click="doReview(record, REVIEW_STATUS_ENUM.PASS, '审核通过')"
            >
              <template #icon><icon-check /></template>
              通过
            </a-button>
            <a-button
              v-if="record.reviewStatus !== REVIEW_STATUS_ENUM.REJECT"
              size="small"
              status="warning"
              @click="showRejectModal(record)"
            >
              <template #icon><icon-close /></template>
              拒绝
            </a-button>
            <a-popconfirm
              content="确定要删除此应用吗？"
              @ok="showDeleteCaptcha(record)"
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

    <a-modal
      v-model:visible="rejectModalVisible"
      title="拒绝原因"
      @ok="confirmReject"
      @cancel="rejectModalVisible = false"
    >
      <a-form :model="rejectForm" layout="vertical">
        <a-form-item label="拒绝原因">
          <a-textarea
            v-model="rejectForm.reviewMessage"
            placeholder="请输入拒绝原因"
            :max-length="200"
            show-word-limit
          />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-modal
      v-model:visible="batchRejectModalVisible"
      title="批量拒绝"
      @ok="confirmBatchReject"
      @cancel="batchRejectModalVisible = false"
    >
      <a-form :model="batchRejectForm" layout="vertical">
        <a-form-item label="拒绝原因">
          <a-textarea
            v-model="batchRejectForm.reviewMessage"
            placeholder="请输入拒绝原因"
            :max-length="200"
            show-word-limit
          />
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
import { ref, watchEffect, reactive, computed } from "vue";
import {
  deleteAppUsingPost,
  doAppReviewUsingPost,
  listAppByPageUsingPost,
  batchReviewAppUsingPost,
  batchDeleteAppUsingPost,
} from "@/api/appController";
import API from "@/api";
import message from "@arco-design/web-vue/es/message";
import { dayjs } from "@arco-design/web-vue/es/_utils/date";
import {
  APP_SCORING_STRATEGY_MAP,
  APP_TYPE_MAP,
  REVIEW_STATUS_ENUM,
  REVIEW_STATUS_MAP,
} from "@/constant/app";
import { formatId } from "@/utils/format";
import {
  IconApps,
  IconSearch,
  IconRefresh,
  IconCheck,
  IconClose,
  IconDelete,
} from "@arco-design/web-vue/es/icon";
import CaptchaModal from "@/components/CaptchaModal.vue";

const formSearchParams = ref<API.AppQueryRequest>({});

const initSearchParams = {
  current: 1,
  pageSize: 10,
  sortOrder: "descend" as const,
  sortField: "createTime",
};

const searchParams = ref<API.AppQueryRequest>({
  ...initSearchParams,
});
const dataList = ref<API.App[]>([]);
const total = ref<number>(0);

const selectedKeys = ref<number[]>([]);

const rowSelection = reactive({
  type: "checkbox",
  showCheckedAll: true,
});

const rejectModalVisible = ref(false);
const rejectForm = reactive({
  reviewMessage: "",
});
const currentRecord = ref<API.App | null>(null);

const batchRejectModalVisible = ref(false);
const batchRejectForm = reactive({
  reviewMessage: "",
});

const captchaModalVisible = ref(false);
const captchaOperationType = ref("DELETE_APP");
const pendingDeleteRecord = ref<API.App | null>(null);
const isBatchDelete = ref(false);

const getReviewStatusColor = (status: number) => {
  switch (status) {
    case 0:
      return "gold";
    case 1:
      return "green";
    case 2:
      return "red";
    default:
      return "gray";
  }
};

const loadData = async () => {
  const res = await listAppByPageUsingPost(searchParams.value);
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

const doDelete = async (record: API.App, captcha: string) => {
  if (!record.id) return;
  const res = await deleteAppUsingPost({ id: record.id, captcha });
  if (res.data.code === 0) {
    message.success("删除成功");
    loadData();
  } else {
    message.error("删除失败，" + res.data.message);
  }
};

const showDeleteCaptcha = (record: API.App) => {
  pendingDeleteRecord.value = record;
  isBatchDelete.value = false;
  captchaOperationType.value = "DELETE_APP";
  captchaModalVisible.value = true;
};

const handleCaptchaSuccess = async (captcha: string) => {
  captchaModalVisible.value = false;
  if (isBatchDelete.value) {
    await doBatchDelete(captcha);
  } else if (pendingDeleteRecord.value) {
    await doDelete(pendingDeleteRecord.value, captcha);
    pendingDeleteRecord.value = null;
  }
};

const showRejectModal = (record: API.App) => {
  currentRecord.value = record;
  rejectForm.reviewMessage = "";
  rejectModalVisible.value = true;
};

const confirmReject = async () => {
  if (!currentRecord.value?.id) return;
  const res = await doAppReviewUsingPost({
    id: currentRecord.value.id,
    reviewStatus: REVIEW_STATUS_ENUM.REJECT,
    reviewMessage: rejectForm.reviewMessage || "不符合上架要求",
  });
  if (res.data.code === 0) {
    message.success("已拒绝");
    rejectModalVisible.value = false;
    loadData();
  } else {
    message.error("操作失败，" + res.data.message);
  }
};

const doReview = async (
  record: API.App,
  reviewStatus: number,
  reviewMessage?: string
) => {
  if (!record.id) return;
  const res = await doAppReviewUsingPost({
    id: record.id,
    reviewStatus,
    reviewMessage,
  });
  if (res.data.code === 0) {
    message.success("审核成功");
    loadData();
  } else {
    message.error("审核失败，" + res.data.message);
  }
};

const handleBatchReview = async (reviewStatus: number) => {
  if (selectedKeys.value.length === 0) {
    message.warning("请选择要审核的应用");
    return;
  }
  const res = await batchReviewAppUsingPost({
    ids: selectedKeys.value,
    reviewStatus,
    reviewMessage: reviewStatus === REVIEW_STATUS_ENUM.PASS ? "审核通过" : undefined,
  });
  if (res.data.code === 0) {
    message.success("批量审核成功");
    selectedKeys.value = [];
    loadData();
  } else {
    message.error("批量审核失败，" + res.data.message);
  }
};

const showBatchRejectModal = () => {
  if (selectedKeys.value.length === 0) {
    message.warning("请选择要拒绝的应用");
    return;
  }
  batchRejectForm.reviewMessage = "";
  batchRejectModalVisible.value = true;
};

const confirmBatchReject = async () => {
  const res = await batchReviewAppUsingPost({
    ids: selectedKeys.value,
    reviewStatus: REVIEW_STATUS_ENUM.REJECT,
    reviewMessage: batchRejectForm.reviewMessage || "不符合上架要求",
  });
  if (res.data.code === 0) {
    message.success("批量拒绝成功");
    batchRejectModalVisible.value = false;
    selectedKeys.value = [];
    loadData();
  } else {
    message.error("批量拒绝失败，" + res.data.message);
  }
};

const showBatchDeleteCaptcha = () => {
  if (selectedKeys.value.length === 0) {
    message.warning("请选择要删除的应用");
    return;
  }
  isBatchDelete.value = true;
  captchaOperationType.value = "DELETE_APP";
  captchaModalVisible.value = true;
};

const doBatchDelete = async (captcha: string) => {
  const res = await batchDeleteAppUsingPost({
    ids: selectedKeys.value,
    captcha,
  });
  if (res.data.code === 0) {
    message.success("批量删除成功");
    selectedKeys.value = [];
    loadData();
  } else {
    message.error("批量删除失败，" + res.data.message);
  }
};

watchEffect(() => {
  loadData();
});

const columns = [
  { title: "ID", dataIndex: "id", slotName: "id", width: 100 },
  { title: "应用信息", dataIndex: "appName", slotName: "appName", width: 200 },
  { title: "图标", dataIndex: "appIcon", slotName: "appIcon", width: 80 },
  { title: "类型", dataIndex: "appType", slotName: "appType", width: 100 },
  { title: "评分策略", dataIndex: "scoringStrategy", slotName: "scoringStrategy", width: 100 },
  { title: "审核状态", dataIndex: "reviewStatus", slotName: "reviewStatus", width: 100 },
  { title: "审核信息", dataIndex: "reviewMessage", width: 150, ellipsis: true, tooltip: true },
  { title: "审核时间", dataIndex: "reviewTime", slotName: "reviewTime", width: 140 },
  { title: "用户ID", dataIndex: "userId", slotName: "userId", width: 100 },
  { title: "创建时间", dataIndex: "createTime", slotName: "createTime", width: 140 },
  { title: "操作", slotName: "optional", width: 200, fixed: "right" },
];
</script>

<style scoped>
#adminAppPage {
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

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.batch-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.selected-count {
  font-size: 14px;
  color: var(--text-secondary);
}

.app-icon {
  border-radius: var(--radius-md);
}

.app-name-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.name-text {
  font-weight: 500;
  color: var(--text-primary);
}

.desc-text {
  font-size: 12px;
  color: var(--text-muted);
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

  .table-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
}

/* 暗黑模式 */
.dark #adminAppPage {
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
  color: var(--text-primary);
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

.dark .selected-count {
  color: var(--text-muted);
}

.dark .name-text {
  color: var(--text-primary);
}

.dark .desc-text {
  color: var(--text-muted);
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

.dark :deep(.arco-textarea) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-textarea:hover) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-textarea:focus) {
  border-color: var(--primary) !important;
  box-shadow: 0 0 0 3px rgba(60, 126, 255, 0.2) !important;
}

.dark :deep(.arco-textarea::placeholder) {
  color: var(--text-muted) !important;
}
</style>
