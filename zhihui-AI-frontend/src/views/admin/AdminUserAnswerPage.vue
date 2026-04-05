<template>
  <div id="adminUserAnswerPage">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">
          <icon-file-text class="title-icon" />
          答题记录管理
        </h1>
        <p class="page-desc">管理平台上的所有答题记录</p>
      </div>
      <div class="header-stats">
        <div class="stat-card">
          <div class="stat-value">
            <span v-if="!loading">{{ total }}</span>
            <span v-else class="skeleton skeleton-number"></span>
          </div>
          <div class="stat-label">总记录数</div>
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
        <a-form-item field="appId" label="应用ID">
          <a-input
            v-model="formSearchParams.appId"
            placeholder="请输入应用ID"
            allow-clear
            style="width: 180px"
          />
        </a-form-item>
        <a-form-item field="appType" label="应用类型">
          <a-select
            v-model="formSearchParams.appType"
            placeholder="全部类型"
            allow-clear
            style="width: 130px"
          >
            <a-option :value="0">测评类</a-option>
            <a-option :value="1">得分类</a-option>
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
        <template #resultInfo="{ record }">
          <div class="result-info-cell">
            <span class="result-name">{{ record.resultName || '未命名结果' }}</span>
            <a-tooltip :content="record.resultDesc" v-if="record.resultDesc">
              <span class="result-desc">{{ record.resultDesc }}</span>
            </a-tooltip>
          </div>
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
        <template #resultId="{ record }">
          <a-tooltip :content="String(record.resultId)" v-if="record.resultId">
            <span class="id-cell">{{ formatId(record.resultId) }}</span>
          </a-tooltip>
          <span v-else class="empty-text">-</span>
        </template>
        <template #resultScore="{ record }">
          <a-tag v-if="record.resultScore !== undefined" :color="getScoreColor(record.resultScore)" size="small">
            {{ record.resultScore }} 分
          </a-tag>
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
        <template #choices="{ record }">
          <a-tooltip :content="record.choices" v-if="record.choices">
            <span class="choices-text">{{ truncateChoices(record.choices) }}</span>
          </a-tooltip>
          <span v-else class="empty-text">-</span>
        </template>
        <template #createTime="{ record }">
          <span class="time-text">{{ dayjs(record.createTime).format("YYYY-MM-DD HH:mm") }}</span>
        </template>
        <template #optional="{ record }">
          <a-space>
            <a-popconfirm
              content="确定要删除此记录吗？"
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
  deleteUserAnswerUsingPost,
  listUserAnswerByPageUsingPost,
} from "@/api/userAnswerController";
import API from "@/api";
import message from "@arco-design/web-vue/es/message";
import { dayjs } from "@arco-design/web-vue/es/_utils/date";
import { APP_SCORING_STRATEGY_MAP, APP_TYPE_MAP } from "@/constant/app";
import { formatId } from "@/utils/format";
import {
  IconFileText,
  IconSearch,
  IconRefresh,
  IconDelete,
} from "@arco-design/web-vue/es/icon";

const formSearchParams = ref<API.UserAnswerQueryRequest>({});
const loading = ref(false);

const initSearchParams = {
  current: 1,
  pageSize: 10,
  sortOrder: "descend" as const,
  sortField: "createTime",
};

const searchParams = ref<API.UserAnswerQueryRequest>({
  ...initSearchParams,
});
const dataList = ref<API.UserAnswer[]>([]);
const total = ref<number>(0);

const getScoreColor = (score: number) => {
  if (score >= 80) return "green";
  if (score >= 60) return "arcoblue";
  if (score >= 40) return "orange";
  return "red";
};

const truncateChoices = (choices: string) => {
  if (!choices) return "-";
  return choices.length > 30 ? choices.substring(0, 30) + "..." : choices;
};

const getSkeletonWidth = (index: number) => {
  const widths = ["80px", "150px", "60px", "60px", "120px", "80px", "80px", "80px", "80px", "100px", "80px"];
  return widths[index - 1] || "100px";
};

const loadData = async () => {
  loading.value = true;
  try {
    const res = await listUserAnswerByPageUsingPost(searchParams.value);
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

const doDelete = async (record: API.UserAnswer) => {
  if (!record.id) return;
  const res = await deleteUserAnswerUsingPost({ id: record.id });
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
  { title: "结果信息", dataIndex: "resultInfo", slotName: "resultInfo", width: 200 },
  { title: "图片", dataIndex: "resultPicture", slotName: "resultPicture", width: 80 },
  { title: "得分", dataIndex: "resultScore", slotName: "resultScore", width: 80 },
  { title: "选项", dataIndex: "choices", slotName: "choices", width: 150 },
  { title: "应用ID", dataIndex: "appId", slotName: "appId", width: 100 },
  { title: "类型", dataIndex: "appType", slotName: "appType", width: 80 },
  { title: "评分策略", dataIndex: "scoringStrategy", slotName: "scoringStrategy", width: 100 },
  { title: "用户ID", dataIndex: "userId", slotName: "userId", width: 100 },
  { title: "创建时间", dataIndex: "createTime", slotName: "createTime", width: 140 },
  { title: "操作", slotName: "optional", width: 100, fixed: "right" },
];
</script>

<style scoped>
#adminUserAnswerPage {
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

.result-info-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.result-name {
  font-weight: 500;
  color: var(--text-primary);
}

.result-desc {
  font-size: 12px;
  color: var(--text-muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 180px;
}

.choices-text {
  font-size: 12px;
  color: var(--text-secondary);
  font-family: monospace;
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
