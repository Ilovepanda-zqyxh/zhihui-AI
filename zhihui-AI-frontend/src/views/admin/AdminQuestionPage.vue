<template>
  <a-form
    :model="formSearchParams"
    :style="{ marginBottom: '20px' }"
    layout="inline"
    @submit="doSearch"
  >
    <a-form-item field="appId" label="应用 id">
      <a-input
        v-model="formSearchParams.appId"
        placeholder="请输入应用 id"
        allow-clear
      />
    </a-form-item>
    <a-form-item field="userId" label="用户 id">
      <a-input
        v-model="formSearchParams.userId"
        placeholder="请输入用户 id"
        allow-clear
      />
    </a-form-item>
    <a-form-item>
      <a-button type="primary" html-type="submit" style="width: 100px">
        搜索
      </a-button>
    </a-form-item>
  </a-form>
  <a-table
    :columns="columns"
    :data="dataList"
    :pagination="{
      showTotal: true,
      pageSize: searchParams.pageSize,
      current: searchParams.current,
      total,
    }"
    @page-change="onPageChange"
  >
    <template #questionContent="{ record }">
      <div
        v-for="question in JSON.parse(record.questionContent)"
        :key="question.title"
      >
        {{ question }}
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
    <template #createTime="{ record }">
      {{ dayjs(record.createTime).format("YYYY-MM-DD HH:mm:ss") }}
    </template>
    <template #updateTime="{ record }">
      {{ dayjs(record.updateTime).format("YYYY-MM-DD HH:mm:ss") }}
    </template>
    <template #optional="{ record }">
      <a-space>
        <a-button status="danger" @click="doDelete(record)">删除</a-button>
      </a-space>
    </template>
  </a-table>
</template>

<script setup lang="ts">
import { ref, watchEffect } from "vue";
import {
  deleteQuestionUsingPost,
  listQuestionByPageUsingPost,
} from "@/api/questionController";
import API from "@/api";
import message from "@arco-design/web-vue/es/message";
import { dayjs } from "@arco-design/web-vue/es/_utils/date";
import { formatId } from "@/utils/format";

const formSearchParams = ref<API.QuestionQueryRequest>({});

// 初始化搜索条件（不应该被修改）
const initSearchParams = {
  current: 1,
  pageSize: 10,
};

const searchParams = ref<API.QuestionQueryRequest>({
  ...initSearchParams,
});
const dataList = ref<API.Question[]>([]);
const total = ref<number>(0);

/**
 * 加载数据
 */
const loadData = async () => {
  const res = await listQuestionByPageUsingPost(searchParams.value);
  if (res.data.code === 0) {
    dataList.value = res.data.data?.records || [];
    total.value = res.data.data?.total || 0;
  } else {
    message.error("获取数据失败，" + res.data.message);
  }
};

/**
 * 执行搜索
 */
const doSearch = () => {
  searchParams.value = {
    ...initSearchParams,
    ...formSearchParams.value,
  };
};

/**
 * 当分页变化时，改变搜索条件，触发数据加载
 * @param page
 */
const onPageChange = (page: number) => {
  searchParams.value = {
    ...searchParams.value,
    current: page,
  };
};

/**
 * 删除
 * @param record
 */
const doDelete = async (record: API.Question) => {
  if (!record.id) {
    return;
  }

  const res = await deleteQuestionUsingPost({
    id: record.id,
  });
  if (res.data.code === 0) {
    loadData();
  } else {
    message.error("删除失败，" + res.data.message);
  }
};

/**
 * 监听 searchParams 变量，改变时触发数据的重新加载
 */
watchEffect(() => {
  loadData();
});

// 表格列配置
const columns = [
  {
    title: "id",
    dataIndex: "id",
    slotName: "id",
  },
  {
    title: "题目内容",
    dataIndex: "questionContent",
    slotName: "questionContent",
  },
  {
    title: "应用 id",
    dataIndex: "appId",
    slotName: "appId",
  },
  {
    title: "用户 id",
    dataIndex: "userId",
    slotName: "userId",
  },
  {
    title: "创建时间",
    dataIndex: "createTime",
    slotName: "createTime",
  },
  {
    title: "更新时间",
    dataIndex: "updateTime",
    slotName: "updateTime",
  },
  {
    title: "操作",
    slotName: "optional",
  },
];
</script>

<style scoped>
.id-cell {
  font-family: monospace;
  font-size: 12px;
  color: #86909c;
  cursor: pointer;
}

/* 暗黑模式 */
.dark #adminQuestionPage {
  background: var(--bg-primary);
}

.dark .id-cell {
  color: var(--text-muted);
}

.dark :deep(.arco-card) {
  background: var(--bg-primary);
  box-shadow: var(--shadow-md);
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
