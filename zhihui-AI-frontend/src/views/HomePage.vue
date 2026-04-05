<template>
  <div id="homePage">
    <div class="hero-section">
      <div class="hero-bg-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
      <div class="hero-content">
        <h1 class="hero-title animate-fadeInDown">
          <span class="gradient-text">探索 AI 答题世界</span>
        </h1>
        <p class="hero-desc animate-fadeInUp delay-200">
          发现有趣的答题应用，测试你的知识，获取专属分析报告
        </p>
        <div class="searchBar animate-fadeInUp delay-300">
          <a-input-search
            v-model="searchText"
            :style="{ width: '100%', maxWidth: '480px' }"
            placeholder="搜索应用名称或描述..."
            button-text="搜索"
            size="large"
            search-button
            @search="handleSearch"
            @press-enter="handleSearch"
          >
            <template #prefix>
              <icon-search />
            </template>
          </a-input-search>
        </div>
        <div class="quick-tags animate-fadeInUp delay-400">
          <span class="tag-label">热门分类：</span>
          <a-tag
            v-for="(tag, index) in quickTags"
            :key="tag"
            color="arcoblue"
            bordered
            class="quick-tag"
            :style="{ animationDelay: `${500 + index * 100}ms` }"
            @click="searchText = tag; handleSearch()"
          >
            {{ tag }}
          </a-tag>
        </div>
      </div>
    </div>

    <div class="content-section animate-fadeInUp delay-500">
      <div class="section-header">
        <div class="section-title">
          <icon-apps class="section-icon animate-pulse" />
          <span>全部应用</span>
          <a-tag color="gray" size="small">{{ total }} 个应用</a-tag>
        </div>
        <div class="section-actions">
          <a-select
            v-model="sortField"
            :style="{ width: '140px' }"
            placeholder="排序方式"
            @change="handleSortChange"
          >
            <a-option value="createTime">最新发布</a-option>
            <a-option value="id">最多使用</a-option>
          </a-select>
        </div>
      </div>

      <a-spin :loading="loading" tip="加载中..." class="loading-spin">
        <TransitionGroup
          name="list"
          tag="div"
          class="app-list"
        >
          <div
            v-for="(item, index) in dataList"
            :key="item.id"
            class="app-item"
            :style="{ animationDelay: `${index * 50}ms` }"
          >
            <AppCard :app="item" />
          </div>
        </TransitionGroup>

        <div v-if="dataList.length === 0 && !loading" class="empty-state">
          <icon-empty class="empty-icon animate-bounce" />
          <p class="empty-title">暂无应用</p>
          <p class="empty-desc">快去创建一个应用吧~</p>
          <a-button type="primary" href="/add/app" class="hover-lift">
            <template #icon><icon-plus /></template>
            创建应用
          </a-button>
        </div>

        <div v-if="total > searchParams.pageSize" class="pagination-wrapper">
          <a-pagination
            :current="searchParams.current"
            :page-size="searchParams.pageSize"
            :total="total"
            show-total
            show-jumper
            @change="onPageChange"
          />
        </div>
      </a-spin>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watchEffect } from "vue";
import AppCard from "@/components/AppCard.vue";
import API from "@/api";
import { listAppVoByPageUsingPost } from "@/api/appController";
import message from "@arco-design/web-vue/es/message";
import { REVIEW_STATUS_ENUM } from "@/constant/app";
import { IconSearch, IconApps, IconPlus, IconEmpty } from "@arco-design/web-vue/es/icon";

const initSearchParams = {
  current: 1,
  pageSize: 12,
  sortOrder: "descend" as const,
  sortField: "createTime",
};

const searchParams = ref<API.AppQueryRequest>({
  ...initSearchParams,
});

const searchText = ref("");
const sortField = ref("createTime");
const dataList = ref<API.AppVO[]>([]);
const total = ref<number>(0);
const loading = ref(false);

const quickTags = ["性格测试", "能力测评", "知识问答", "趣味测试"];

const loadData = async () => {
  loading.value = true;
  try {
    const params = {
      reviewStatus: REVIEW_STATUS_ENUM.PASS,
      ...searchParams.value,
    };
    if (searchText.value) {
      params.appName = searchText.value;
    }
    const res = await listAppVoByPageUsingPost(params);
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

const handleSearch = () => {
  searchParams.value = {
    ...searchParams.value,
    current: 1,
  };
  loadData();
};

const handleSortChange = () => {
  searchParams.value = {
    ...searchParams.value,
    sortField: sortField.value,
    current: 1,
  };
  loadData();
};

const onPageChange = (page: number) => {
  searchParams.value = {
    ...searchParams.value,
    current: page,
  };
  loadData();
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

watchEffect(() => {
  loadData();
});
</script>

<style scoped>
#homePage {
  min-height: calc(100vh - 200px);
}

.hero-section {
  background: linear-gradient(135deg, #f0f5ff 0%, #e6f4ff 50%, #f0f5ff 100%);
  border-radius: var(--radius-xl);
  padding: 48px 32px;
  margin-bottom: 32px;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.hero-bg-shapes {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.3;
}

.shape-1 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, var(--primary) 0%, #6aa0ff 100%);
  top: -50px;
  left: -50px;
  animation: float 6s ease-in-out infinite;
}

.shape-2 {
  width: 150px;
  height: 150px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  bottom: -30px;
  right: -30px;
  animation: float 8s ease-in-out infinite reverse;
  animation-delay: 1s;
}

.shape-3 {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #23d5ab 0%, #23a6d5 100%);
  top: 50%;
  right: 20%;
  animation: float 7s ease-in-out infinite;
  animation-delay: 2s;
}

.hero-content {
  max-width: 640px;
  margin: 0 auto;
  position: relative;
  z-index: 1;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 12px;
  line-height: 1.3;
}

.gradient-text {
  background: linear-gradient(135deg, var(--primary) 0%, #6aa0ff 50%, var(--primary-dark) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  background-size: 200% 200%;
  animation: gradientMove 3s ease infinite;
}

.hero-desc {
  font-size: 16px;
  color: var(--text-secondary);
  margin-bottom: 28px;
  line-height: 1.6;
}

.searchBar {
  margin-bottom: 20px;
}

.searchBar :deep(.arco-input-search) {
  transition: all var(--transition-normal);
}

.searchBar :deep(.arco-input-search:focus-within) {
  transform: scale(1.02);
  box-shadow: 0 8px 30px rgba(22, 93, 255, 0.15);
}

.quick-tags {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px;
}

.tag-label {
  font-size: 13px;
  color: var(--text-muted);
}

.quick-tag {
  cursor: pointer;
  transition: all var(--transition-fast);
  opacity: 0;
  animation: fadeInUp 0.5s ease forwards;
}

.quick-tag:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 4px 12px rgba(22, 93, 255, 0.2);
}

.content-section {
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: 24px;
  box-shadow: var(--shadow-sm);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
}

.section-icon {
  font-size: 20px;
  color: var(--primary);
}

.section-actions {
  display: flex;
  gap: 12px;
}

.loading-spin {
  width: 100%;
  min-height: 200px;
}

.app-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  min-height: 200px;
}

.app-item {
  opacity: 0;
  animation: fadeInUp 0.5s ease forwards;
}

.list-enter-active,
.list-leave-active {
  transition: all 0.5s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateY(30px);
}

.list-leave-to {
  opacity: 0;
  transform: scale(0.9);
}

.list-move {
  transition: transform 0.5s ease;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 24px;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  color: var(--text-disabled);
  margin-bottom: 16px;
}

.empty-title {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: var(--text-muted);
  margin-bottom: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--border-light);
}

.pagination-wrapper :deep(.arco-pagination-item) {
  transition: all var(--transition-fast);
}

.pagination-wrapper :deep(.arco-pagination-item:hover) {
  transform: translateY(-2px);
}

@media (max-width: 768px) {
  .hero-section {
    padding: 32px 20px;
    margin-bottom: 20px;
  }

  .hero-title {
    font-size: 28px;
  }

  .hero-desc {
    font-size: 14px;
  }

  .content-section {
    padding: 16px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .quick-tags {
    flex-direction: column;
  }

  .app-list {
    grid-template-columns: 1fr;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(5deg);
  }
}

@keyframes gradientMove {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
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

/* 暗黑模式 */
.dark #homePage {
  background: var(--bg-primary);
}

.dark .hero-section {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.dark .hero-title {
  color: var(--text-primary);
}

.dark .hero-desc {
  color: var(--text-secondary);
}

.dark :deep(.arco-input-search .arco-input) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input-search .arco-input:hover) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-input-search .arco-input:focus-within) {
  border-color: var(--primary) !important;
  box-shadow: 0 0 0 3px rgba(60, 126, 255, 0.2) !important;
}

.dark :deep(.arco-input-search .arco-input::placeholder) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-input-search .arco-input-prefix) {
  color: var(--text-muted) !important;
}

.dark .tag-label {
  color: var(--text-muted);
}

.dark .section-title {
  color: var(--text-primary);
}

.dark :deep(.arco-select .arco-select-view) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-select .arco-select-view:hover) {
  border-color: var(--primary) !important;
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

.dark .empty-title {
  color: var(--text-primary);
}

.dark .empty-desc {
  color: var(--text-muted);
}

.dark .pagination-wrapper {
  border-top-color: var(--border-light);
}
</style>
