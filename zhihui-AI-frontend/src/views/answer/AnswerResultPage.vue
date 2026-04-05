<template>
  <div id="answerResultPage">
    <div class="result-container">
      <div class="result-header">
        <div class="result-icon-wrapper">
          <div class="result-icon" :class="scoreLevel">
            <icon-trophy v-if="data.resultScore >= 80" :size="32" />
            <icon-star v-else-if="data.resultScore >= 60" :size="32" />
            <icon-check-circle v-else :size="32" />
          </div>
        </div>
        <h1 class="result-title">{{ data.resultName || '测评结果' }}</h1>
        <div class="result-score" v-if="data.resultScore !== undefined">
          <span class="score-value">{{ data.resultScore }}</span>
          <span class="score-unit">分</span>
        </div>
        <div class="result-level">
          <a-tag :color="getScoreColor(data.resultScore)" size="large">
            {{ getScoreLevel(data.resultScore) }}
          </a-tag>
        </div>
      </div>

      <a-card class="result-card">
        <div class="result-content">
          <div class="result-main">
            <div class="result-section">
              <div class="section-header">
                <icon-file-text class="section-icon" />
                <span class="section-title">结果描述</span>
              </div>
              <div class="section-content desc-content">
                {{ data.resultDesc || '暂无描述' }}
              </div>
            </div>

            <div class="result-stats">
              <div class="stat-item">
                <div class="stat-icon app-type">
                  <icon-apps />
                </div>
                <div class="stat-info">
                  <div class="stat-label">应用类型</div>
                  <div class="stat-value">{{ APP_TYPE_MAP[data.appType] || '未知' }}</div>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon scoring">
                  <icon-trophy />
                </div>
                <div class="stat-info">
                  <div class="stat-label">评分策略</div>
                  <div class="stat-value">{{ APP_SCORING_STRATEGY_MAP[data.scoringStrategy] || '未知' }}</div>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon questions">
                  <icon-list />
                </div>
                <div class="stat-info">
                  <div class="stat-label">答题数量</div>
                  <div class="stat-value">{{ data.choices?.length || 0 }} 题</div>
                </div>
              </div>
            </div>

            <div class="result-section">
              <div class="section-header">
                <icon-user class="section-icon" />
                <span class="section-title">答题人信息</span>
              </div>
              <div class="user-info">
                <a-avatar :size="44" :image-url="data.user?.userAvatar" class="user-avatar">
                  <icon-user />
                </a-avatar>
                <div class="user-details">
                  <div class="user-name">{{ data.user?.userName ?? "匿名用户" }}</div>
                  <div class="answer-time">
                    <icon-clock-circle />
                    {{ dayjs(data.createTime).format("YYYY-MM-DD HH:mm:ss") }}
                  </div>
                </div>
              </div>
            </div>

            <div class="result-section">
              <div class="section-header">
                <icon-check-square class="section-icon" />
                <span class="section-title">我的答案</span>
              </div>
              <div class="choices-list">
                <div v-for="(choice, index) in parsedChoices" :key="index" class="choice-item">
                  <span class="choice-index">{{ index + 1 }}</span>
                  <span class="choice-text">{{ choice }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="result-sidebar" v-if="data.resultPicture">
            <div class="result-image-wrapper">
              <a-image width="100%" :src="data.resultPicture" class="result-image" />
            </div>
          </div>
        </div>
      </a-card>

      <div class="result-actions">
        <a-button type="primary" size="large" :href="`/answer/do/${data.appId}`">
          <template #icon><icon-redo /></template>
          重新答题
        </a-button>
        <a-button size="large" @click="shareResult">
          <template #icon><icon-share-alt /></template>
          分享结果
        </a-button>
        <a-button size="large" href="/">
          <template #icon><icon-home /></template>
          返回首页
        </a-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { defineProps, ref, watchEffect, withDefaults, computed } from "vue";
import API from "@/api";
import { getUserAnswerVoByIdUsingGet } from "@/api/userAnswerController";
import message from "@arco-design/web-vue/es/message";
import { dayjs } from "@arco-design/web-vue/es/_utils/date";
import { APP_SCORING_STRATEGY_MAP, APP_TYPE_MAP } from "../../constant/app";
import { Message } from "@arco-design/web-vue";
import {
  IconTrophy,
  IconStar,
  IconCheckCircle,
  IconFileText,
  IconUser,
  IconList,
  IconApps,
  IconCheckSquare,
  IconClockCircle,
  IconRedo,
  IconShareAlt,
  IconHome,
} from "@arco-design/web-vue/es/icon";

interface Props {
  id: string;
}

const props = withDefaults(defineProps<Props>(), {
  id: () => "",
});

const data = ref<API.UserAnswerVO>({});

const scoreLevel = computed(() => {
  const score = data.value.resultScore;
  if (score === undefined) return 'default';
  if (score >= 80) return 'excellent';
  if (score >= 60) return 'good';
  return 'pass';
});

const parsedChoices = computed(() => {
  const choices = data.value.choices;
  if (!choices) return [];
  if (Array.isArray(choices)) return choices;
  if (typeof choices === "string") {
    try {
      const parsed = JSON.parse(choices);
      return Array.isArray(parsed) ? parsed : [parsed];
    } catch {
      return choices.split(",");
    }
  }
  return [];
});

const getScoreColor = (score: number | undefined) => {
  if (score === undefined) return "gray";
  if (score >= 90) return "red";
  if (score >= 80) return "orangered";
  if (score >= 70) return "orange";
  if (score >= 60) return "gold";
  return "gray";
};

const getScoreLevel = (score: number | undefined) => {
  if (score === undefined) return '已完成';
  if (score >= 90) return '优秀';
  if (score >= 80) return '良好';
  if (score >= 70) return '中等';
  if (score >= 60) return '及格';
  return '待提高';
};

const loadData = async () => {
  if (!props.id) return;
  const res = await getUserAnswerVoByIdUsingGet({ id: props.id as any });
  if (res.data.code === 0) {
    data.value = res.data.data as any;
  } else {
    message.error("获取数据失败，" + res.data.message);
  }
};

const shareResult = () => {
  const url = window.location.href;
  navigator.clipboard.writeText(url).then(() => {
    Message.success("链接已复制到剪贴板");
  });
};

watchEffect(() => {
  loadData();
});
</script>

<style scoped>
#answerResultPage {
  min-height: calc(100vh - 200px);
}

.result-container {
  max-width: 900px;
  margin: 0 auto;
}

.result-header {
  text-align: center;
  padding: 40px 20px 32px;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  margin-bottom: 24px;
  box-shadow: var(--shadow-sm);
}

.result-icon-wrapper {
  margin-bottom: 16px;
}

.result-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 72px;
  height: 72px;
  border-radius: 50%;
  color: white;
}

.result-icon.excellent {
  background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);
  box-shadow: 0 8px 24px rgba(255, 215, 0, 0.4);
}

.result-icon.good {
  background: linear-gradient(135deg, #c0c0c0 0%, #a8a8a8 100%);
  box-shadow: 0 8px 24px rgba(192, 192, 192, 0.4);
}

.result-icon.pass {
  background: linear-gradient(135deg, #cd7f32 0%, #b87333 100%);
  box-shadow: 0 8px 24px rgba(205, 127, 50, 0.4);
}

.result-icon.default {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  box-shadow: 0 8px 24px rgba(22, 93, 255, 0.3);
}

.result-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.result-score {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 4px;
  margin-bottom: 12px;
}

.score-value {
  font-size: 48px;
  font-weight: 700;
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.score-unit {
  font-size: 18px;
  color: var(--text-secondary);
}

.result-level {
  display: flex;
  justify-content: center;
}

.result-card {
  border-radius: var(--radius-xl);
  border: none;
  box-shadow: var(--shadow-sm);
  margin-bottom: 24px;
}

.result-content {
  display: flex;
  gap: 32px;
}

.result-main {
  flex: 1;
}

.result-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.result-image-wrapper {
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

.result-image {
  border-radius: var(--radius-lg);
}

.result-section {
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--border-light);
}

.result-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.section-icon {
  font-size: 18px;
  color: var(--primary);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.section-content {
  color: var(--text-secondary);
  line-height: 1.8;
}

.desc-content {
  background: var(--bg-secondary);
  padding: 16px 20px;
  border-radius: var(--radius-lg);
  font-size: 15px;
}

.result-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.stat-icon.app-type {
  background: var(--primary-light);
  color: var(--primary);
}

.stat-icon.scoring {
  background: var(--success-light);
  color: var(--success);
}

.stat-icon.questions {
  background: var(--warning-light);
  color: var(--warning);
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
}

.user-avatar {
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  color: white;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.answer-time {
  font-size: 13px;
  color: var(--text-muted);
  display: flex;
  align-items: center;
  gap: 4px;
}

.choices-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.choice-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: var(--primary-light);
  border-radius: var(--radius-lg);
  border: 1px solid var(--primary);
}

.choice-index {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  background: var(--primary);
  color: white;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 600;
}

.choice-text {
  color: var(--text-primary);
  font-size: 14px;
  font-weight: 500;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .result-content {
    flex-direction: column;
  }

  .result-sidebar {
    width: 100%;
    order: -1;
  }

  .result-stats {
    grid-template-columns: 1fr;
  }

  .result-title {
    font-size: 24px;
  }

  .score-value {
    font-size: 40px;
  }
}
</style>
