<template>
  <div id="appStatisticPage">
    <div class="page-header">
      <h1>应用数据统计</h1>
      <p>实时查看应用使用情况和答题结果分布</p>
    </div>

    <div class="stats-overview">
      <div v-for="i in 3" :key="i" class="overview-card">
        <div class="card-icon" :class="['', 'green', 'purple'][i - 1]">
          <icon-loading v-if="loading" :size="24" />
          <icon-apps v-else-if="i === 1" :size="24" />
          <icon-check-circle v-else-if="i === 2" :size="24" />
          <icon-trophy v-else :size="24" />
        </div>
        <div class="card-content">
          <div class="card-value">
            <span v-if="loading" class="skeleton skeleton-value"></span>
            <template v-else>
              <span v-if="i === 1">{{ appAnswerCountList.length }}</span>
              <span v-else-if="i === 2">{{ totalAnswerCount }}</span>
              <span v-else class="app-name-value">
                <a-tooltip v-if="topAppName" :content="`ID: ${topApp?.appId}`" position="bottom">
                  <span>{{ topAppName }}</span>
                </a-tooltip>
                <span v-else>-</span>
              </span>
            </template>
          </div>
          <div class="card-label">
            {{ ['活跃应用数', '总答题次数', '最热门应用'][i - 1] }}
          </div>
        </div>
      </div>
    </div>

    <div class="chart-section">
      <div class="section-header">
        <h2>
          <icon-bar-chart />
          热门应用统计
        </h2>
        <span class="section-desc">各应用答题次数排行</span>
      </div>
      <div class="chart-container">
        <div v-if="loading" class="skeleton-chart">
          <div v-for="i in 6" :key="i" class="skeleton-bar-item">
            <div class="skeleton-bar-label"></div>
            <div class="skeleton-bar-wrapper">
              <div class="skeleton-bar-fill" :style="{ width: Math.random() * 80 + 20 + '%' }"></div>
            </div>
            <div class="skeleton-bar-value"></div>
          </div>
        </div>
        <div v-else-if="barChartData.length > 0" class="bar-chart">
          <div 
            v-for="(item, index) in barChartData" 
            :key="index" 
            class="bar-item"
          >
            <div class="bar-label">{{ item.name }}</div>
            <div class="bar-wrapper">
              <div 
                class="bar-fill" 
                :style="{ width: getBarWidth(item.value) + '%' }"
              ></div>
            </div>
            <div class="bar-value">{{ item.value }}</div>
          </div>
        </div>
        <div v-else class="empty-state">
          <span>暂无数据</span>
        </div>
      </div>
    </div>

    <div class="chart-section">
      <div class="section-header">
        <h2>
          <icon-pie-chart />
          应用结果统计
        </h2>
        <span class="section-desc">查看各应用的答题结果分布</span>
      </div>
      <div class="search-bar">
        <a-input-search
          :style="{ width: '320px' }"
          placeholder="请输入应用ID"
          button-text="搜索"
          size="large"
          search-button
          @search="(value) => loadAppAnswerResultCountData(value)"
        />
      </div>
      <div class="chart-container pie-container">
        <div v-if="loadingPie" class="skeleton-pie">
          <div class="skeleton-legend">
            <div v-for="i in 5" :key="i" class="skeleton-legend-item">
              <div class="skeleton-legend-color"></div>
              <div class="skeleton-legend-text"></div>
              <div class="skeleton-legend-value"></div>
            </div>
          </div>
          <div class="skeleton-pie-chart"></div>
        </div>
        <div v-else-if="pieChartData.length > 0" class="pie-chart">
          <div class="pie-legend">
            <div 
              v-for="(item, index) in pieChartData" 
              :key="index" 
              class="legend-item"
            >
              <div class="legend-color" :style="{ backgroundColor: colors[index % colors.length] }"></div>
              <div class="legend-text">{{ item.name }}</div>
              <div class="legend-value">{{ item.value }}</div>
            </div>
          </div>
          <div class="pie-visual">
            <VueUiDonut :dataset="pieChartData" />
          </div>
        </div>
        <div v-else class="empty-state">
          <icon-search v-if="!searchedAppId" :size="32" />
          <span v-if="!searchedAppId">请输入应用ID搜索</span>
          <span v-if="searchedAppId && !loadingPie">暂无数据</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, onMounted, watch } from "vue";
import API from "@/api";
import message from "@arco-design/web-vue/es/message";
import {
  getAppAnswerCountUsingGet,
  getAppAnswerResultCountUsingGet,
} from "@/api/appStatisticController";
import { getAppVoByIdUsingGet } from "@/api/appController";
import { VueUiDonut } from "vue-data-ui";
import "vue-data-ui/style.css";

const colors = [
  "#6366f1", "#8b5cf6", "#a855f7", "#d946ef", "#ec4899",
  "#f43f5e", "#f97316", "#eab308", "#84cc16", "#22c55e"
];

const appAnswerCountList = ref<API.AppAnswerCountDTO[]>([]);
const appAnswerResultCountList = ref<API.AppAnswerResultCountDTO[]>([]);
const loading = ref(false);
const loadingPie = ref(false);
const searchedAppId = ref("");
const topAppName = ref("");
const appNameMap = ref<Map<string, string>>(new Map());

const totalAnswerCount = computed(() => {
  return appAnswerCountList.value.reduce((sum, item) => sum + (item.answerCount || 0), 0);
});

const topApp = computed(() => {
  if (appAnswerCountList.value.length === 0) return null;
  return appAnswerCountList.value.reduce((max, item) => 
    (item.answerCount || 0) > (max.answerCount || 0) ? item : max
  );
});

const shortId = (id: string | number | undefined) => {
  if (!id) return "-";
  const idStr = String(id);
  if (idStr.length <= 8) return idStr;
  return idStr.substring(0, 8) + "...";
};

const barChartData = computed(() => {
  return appAnswerCountList.value.map((item) => {
    const appId = String(item.appId);
    const name = appNameMap.value.get(appId) || shortId(item.appId);
    return {
      name,
      value: item.answerCount || 0,
    };
  });
});

const pieChartData = computed(() => {
  return appAnswerResultCountList.value.map((item) => ({
    name: item.resultName || "未知",
    value: item.resultCount || 0,
  }));
});

const getBarWidth = (value: number) => {
  const max = Math.max(...barChartData.value.map(d => d.value), 1);
  return (value / max) * 100;
};

const loadAppName = async (appId: string) => {
  if (appNameMap.value.has(appId)) return;
  try {
    const res = await getAppVoByIdUsingGet({ id: appId as any });
    if (res.data.code === 0 && res.data.data) {
      appNameMap.value.set(appId, res.data.data.appName || shortId(appId));
    }
  } catch (e) {
    // ignore
  }
};

const loadAppAnswerCountData = async () => {
  loading.value = true;
  try {
    const res = await getAppAnswerCountUsingGet();
    if (res.data.code === 0) {
      appAnswerCountList.value = res.data.data || [];
      appAnswerCountList.value.forEach(item => {
        if (item.appId) loadAppName(String(item.appId));
      });
    } else {
      message.error("获取数据失败，" + res.data.message);
    }
  } catch (e) {
    message.error("获取数据失败");
  } finally {
    loading.value = false;
  }
};

const loadAppAnswerResultCountData = async (appId: string) => {
  if (!appId) {
    message.warning("请输入应用ID");
    return;
  }
  searchedAppId.value = appId;
  loadingPie.value = true;
  try {
    const res = await getAppAnswerResultCountUsingGet({
      appId: appId as any,
    });
    if (res.data.code === 0) {
      appAnswerResultCountList.value = res.data.data || [];
      if (appAnswerResultCountList.value.length === 0) {
        message.info("该应用暂无答题结果数据");
      }
    } else {
      message.error("获取数据失败，" + res.data.message);
    }
  } catch (e) {
    message.error("获取数据失败");
  } finally {
    loadingPie.value = false;
  }
};

const loadTopAppName = async () => {
  if (topApp.value?.appId) {
    const appId = String(topApp.value.appId);
    if (!appNameMap.value.has(appId)) {
      try {
        const res = await getAppVoByIdUsingGet({ id: appId as any });
        if (res.data.code === 0 && res.data.data) {
          topAppName.value = res.data.data.appName || shortId(appId);
          appNameMap.value.set(appId, res.data.data.appName || shortId(appId));
        }
      } catch (e) {
        topAppName.value = shortId(appId);
      }
    } else {
      topAppName.value = appNameMap.value.get(appId) || shortId(appId);
    }
  }
};

onMounted(() => {
  loadAppAnswerCountData();
});

watch(topApp, () => {
  loadTopAppName();
}, { immediate: true });
</script>

<style scoped>
#appStatisticPage {
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8eb 100%);
  min-height: 100vh;
}

.page-header {
  margin-bottom: 32px;
  animation: fadeInDown 0.4s ease;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: #1d2129;
  margin-bottom: 8px;
}

.page-header p {
  color: #86909c;
  font-size: 14px;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.overview-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s, box-shadow 0.2s;
  animation: fadeInUp 0.4s ease;
}

.overview-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.card-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.card-icon.green {
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
}

.card-icon.purple {
  background: linear-gradient(135deg, #a855f7 0%, #9333ea 100%);
}

.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #1d2129;
}

.app-name-value {
  font-size: 20px;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.card-label {
  font-size: 14px;
  color: #86909c;
  margin-top: 4px;
}

.chart-section {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  animation: fadeInUp 0.5s ease;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 18px;
  font-weight: 600;
  color: #1d2129;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header h2 :deep(.arco-icon) {
  color: #6366f1;
}

.section-desc {
  font-size: 13px;
  color: #86909c;
}

.search-bar {
  margin-bottom: 20px;
}

.chart-container {
  min-height: 350px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pie-container {
  min-height: 400px;
}

.bar-chart {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 16px;
  animation: slideInRight 0.3s ease forwards;
  opacity: 0;
}

.bar-item:nth-child(1) { animation-delay: 0.1s; }
.bar-item:nth-child(2) { animation-delay: 0.15s; }
.bar-item:nth-child(3) { animation-delay: 0.2s; }
.bar-item:nth-child(4) { animation-delay: 0.25s; }
.bar-item:nth-child(5) { animation-delay: 0.3s; }
.bar-item:nth-child(6) { animation-delay: 0.35s; }

.bar-label {
  width: 120px;
  font-size: 14px;
  color: #4e5969;
  text-align: right;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.bar-wrapper {
  flex: 1;
  height: 24px;
  background: #f2f3f5;
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 4px;
  transition: width 0.5s ease;
}

.bar-value {
  width: 60px;
  font-size: 14px;
  font-weight: 600;
  color: #1d2129;
  text-align: left;
}

.pie-chart {
  width: 100%;
  display: flex;
  gap: 40px;
  align-items: flex-start;
}

.pie-legend {
  flex: 0 0 200px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

.legend-text {
  flex: 1;
  font-size: 14px;
  color: #4e5969;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.legend-value {
  font-size: 14px;
  font-weight: 600;
  color: #1d2129;
}

.pie-visual {
  flex: 1;
  min-width: 300px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: #86909c;
  padding: 60px 0;
}

.empty-state :deep(.arco-icon) {
  color: #c9cdd4;
}

.skeleton {
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
}

.skeleton-value {
  display: inline-block;
  width: 60px;
  height: 28px;
}

.skeleton-chart {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-bar-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.skeleton-bar-label {
  width: 120px;
  height: 16px;
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
}

.skeleton-bar-wrapper {
  flex: 1;
  height: 24px;
  background: #f2f3f5;
  border-radius: 4px;
  overflow: hidden;
}

.skeleton-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
}

.skeleton-bar-value {
  width: 60px;
  height: 16px;
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
}

.skeleton-pie {
  width: 100%;
  display: flex;
  gap: 40px;
  align-items: flex-start;
}

.skeleton-legend {
  flex: 0 0 200px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.skeleton-legend-color {
  width: 12px;
  height: 12px;
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 2px;
}

.skeleton-legend-text {
  flex: 1;
  height: 14px;
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
}

.skeleton-legend-value {
  width: 30px;
  height: 14px;
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 4px;
}

.skeleton-pie-chart {
  flex: 1;
  min-width: 300px;
  height: 300px;
  background: linear-gradient(90deg, #e5e6eb 25%, #f2f3f5 50%, #e5e6eb 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 50%;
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

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@media (max-width: 768px) {
  .stats-overview {
    grid-template-columns: 1fr;
  }
  
  .overview-card {
    padding: 16px;
  }
  
  .card-value {
    font-size: 24px;
  }
  
  .app-name-value {
    font-size: 18px;
    max-width: 150px;
  }
  
  .pie-chart,
  .skeleton-pie {
    flex-direction: column;
  }
  
  .pie-legend,
  .skeleton-legend {
    flex: none;
    width: 100%;
  }
}
</style>
