<template>
  <div id="adminScoringResultPage">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <icon-trophy class="title-icon" />
          评分管理
        </h1>
        <p class="page-desc">管理应用评分结果配置</p>
      </div>
      <div class="header-stats">
        <div class="stat-card">
          <div class="stat-value">
            <span v-if="!loading">{{ total }}</span>
            <span v-else class="skeleton skeleton-number"></span>
          </div>
          <div class="stat-label">总结果数</div>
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
        <a-form-item field="resultName" label="结果名称">
          <a-input
            v-model="formSearchParams.resultName"
            placeholder="请输入结果名称"
            allow-clear
            style="width: 180px"
          />
        </a-form-item>
        <a-form-item field="resultDesc" label="结果描述">
          <a-input
            v-model="formSearchParams.resultDesc"
            placeholder="请输入结果描述"
            allow-clear
            style="width: 180px"
          />
        </a-form-item>
        <a-form-item field="appId" label="应用ID">
          <a-input
            v-model="formSearchParams.appId"
            placeholder="请输入应用ID"
            allow-clear
            style="width: 150px"
          />
        </a-form-item>
        <a-form-item field="userId" label="用户ID">
          <a-input
            v-model="formSearchParams.userId"
            placeholder="请输入用户ID"
            allow-clear
            style="width: 150px"
          />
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
      <div v-if="loading" class="skeleton-table">
        <div class="skeleton-header">
          <div v-for="i in 11" :key="i" class="skeleton-cell skeleton-header-cell"></div>
        </div>
        <div v-for="row in 5" :key="row" class="skeleton-row">
          <div v-for="i in 11" :key="i" class="skeleton-cell" :style="{ width: getSkeletonWidth(i) }"></div>
        </div>
      </div>
      <a-table
        v-else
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
        <template #resultPicture="{ record }">
          <a-image
            :src="record.resultPicture"
            :width="48"
            :height="48"
            fit="cover"
            class="result-image"
          />
        </template>
        <template #id="{ record }">
          <a-tooltip :content="String(record.id)">
            <span class="id-cell">{{ formatId(record.id) }}</span>
          </a-tooltip>
        </template>
        <template #appId="{ record }">
          <a-tooltip :content="String(record.appId)">
            <span class="id-cell">{{ formatId(record.appId) }}</span>
          </a-tooltip>
        </template>
        <template #userId="{ record }">
          <a-tooltip :content="String(record.userId)">
            <span class="id-cell">{{ formatId(record.userId) }}</span>
          </a-tooltip>
        </template>
        <template #resultProp="{ record }">
          <a-tag v-if="record.resultProp" color="purple" size="small">
            {{ truncateText(record.resultProp, 20) }}
          </a-tag>
          <span v-else class="empty-text">-</span>
        </template>
        <template #resultScoreRange="{ record }">
          <span class="score-range">{{ record.resultScoreRange || '-' }}</span>
        </template>
        <template #createTime="{ record }">
          <span class="time-text">{{ dayjs(record.createTime).format("YYYY-MM-DD HH:mm") }}</span>
        </template>
        <template #updateTime="{ record }">
          <span class="time-text">{{ dayjs(record.updateTime).format("YYYY-MM-DD HH:mm") }}</span>
        </template>
        <template #optional="{ record }">
          <a-popconfirm content="确定要删除此结果吗？" @ok="doDelete(record)">
            <a-button size="small" status="danger">
              <template #icon><icon-delete /></template>
              删除
            </a-button>
          </a-popconfirm>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, watchEffect } from "vue";
import {
  deleteScoringResultUsingPost,
  listScoringResultByPageUsingPost,
} from "@/api/scoringResultController";
import API from "@/api";
import message from "@arco-design/web-vue/es/message";
import { dayjs } from "@arco-design/web-vue/es/_utils/date";
import { formatId } from "@/utils/format";
import {
  IconTrophy,
  IconSearch,
  IconRefresh,
  IconDelete,
} from "@arco-design/web-vue/es/icon";

const formSearchParams = ref<API.ScoringResultQueryRequest>({});
const loading = ref(false);

const initSearchParams = {
  current: 1,
  pageSize: 10,
};

const searchParams = ref<API.ScoringResultQueryRequest>({
  ...initSearchParams,
});
const dataList = ref<API.ScoringResult[]>([]);
const total = ref<number>(0);

const truncateText = (text: string, maxLen: number) => {
  if (!text) return "-";
  return text.length > maxLen ? text.substring(0, maxLen) + "..." : text;
};

const getSkeletonWidth = (index: number) => {
  const widths = ["80px", "100px", "150px", "60px", "100px", "80px", "100px", "100px", "120px", "120px", "80px"];
  return widths[index - 1] || "100px";
};

const loadData = async () => {
  loading.value = true;
  try {
    const res = await listScoringResultByPageUsingPost(searchParams.value);
    if (res.data.code === 0) {
      dataList.value = res.data.data?.records || [];
      total.value = res.data.data?.total || 0;
    } else {
      message.error("获取数据失败，" + res.data.message);
    }
  } finally {
    loading.value = false;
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

const doDelete = async (record: API.ScoringResult) => {
  if (!record.id) return;
  const res = await deleteScoringResultUsingPost({ id: record.id });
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
  { title: "名称", dataIndex: "resultName", width: 120 },
  { title: "描述", dataIndex: "resultDesc", width: 180 },
  { title: "图片", dataIndex: "resultPicture", slotName: "resultPicture", width: 80 },
  { title: "结果属性", dataIndex: "resultProp", slotName: "resultProp", width: 120 },
  { title: "评分范围", dataIndex: "resultScoreRange", slotName: "resultScoreRange", width: 100 },
  { title: "应用ID", dataIndex: "appId", slotName: "appId", width: 100 },
  { title: "用户ID", dataIndex: "userId", slotName: "userId", width: 100 },
  { title: "创建时间", dataIndex: "createTime", slotName: "createTime", width: 140 },
  { title: "更新时间", dataIndex: "updateTime", slotName: "updateTime", width: 140 },
  { title: "操作", slotName: "optional", width: 100, fixed: "right" },
];
</script>

<style scoped>
#adminScoringResultPage {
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
  animation: fadeInDown 0.4s ease;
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
  animation: fadeInUp 0.4s ease;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.result-image {
  border-radius: var(--radius-md);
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

.score-range {
  font-family: monospace;
  font-size: 12px;
  color: var(--text-secondary);
}

.empty-text {
  color: var(--text-disabled);
}

.skeleton-table {
  padding: 16px 0;
}

.skeleton-header {
  display: flex;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-light);
  margin-bottom: 12px;
}

.skeleton-header-cell {
  height: 16px;
  background: var(--bg-secondary);
  border-radius: var(--radius-sm);
  flex: 1;
  min-width: 60px;
}

.skeleton-row {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-bottom: 1px solid var(--border-light);
  animation: pulse 1.5s ease-in-out infinite;
}

.skeleton-row:nth-child(odd) {
  animation-delay: 0.1s;
}

.skeleton-cell {
  height: 20px;
  background: linear-gradient(90deg, var(--bg-tertiary) 25%, var(--bg-secondary) 50%, var(--bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: var(--radius-sm);
  flex: 1;
  min-width: 60px;
}

.skeleton-number {
  display: inline-block;
  width: 40px;
  height: 28px;
  background: linear-gradient(90deg, var(--bg-tertiary) 25%, var(--bg-secondary) 50%, var(--bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: var(--radius-sm);
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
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

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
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
</style>
