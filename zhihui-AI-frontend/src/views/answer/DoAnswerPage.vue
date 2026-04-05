<template>
  <div id="doAnswerPage">
    <div class="quiz-container">
      <div class="quiz-header">
        <div class="quiz-info">
          <h1 class="quiz-title">{{ app.appName }}</h1>
          <p class="quiz-desc">{{ app.appDesc }}</p>
        </div>
        <div class="quiz-progress">
          <div class="progress-info">
            <span class="progress-current">第 {{ current }} 题</span>
            <span class="progress-total">共 {{ questionContent.length }} 题</span>
          </div>
          <a-progress
            :percent="progressPercent"
            :stroke-width="8"
            :show-text="false"
            status="normal"
          />
        </div>
      </div>

      <div class="question-card">
        <div class="question-header">
          <div class="question-number">
            <span class="number-badge">{{ current }}</span>
          </div>
          <h2 class="question-title">{{ currentQuestion?.title }}</h2>
        </div>

        <div class="question-options">
          <div
            v-for="option in questionOptions"
            :key="option.value"
            class="option-item"
            :class="{ 'selected': currentAnswer === option.value }"
            @click="selectOption(option.value)"
          >
            <div class="option-key">{{ option.value }}</div>
            <div class="option-content">{{ option.label.substring(3) }}</div>
            <div class="option-check" v-if="currentAnswer === option.value">
              <icon-check />
            </div>
          </div>
        </div>

        <div class="question-actions">
          <a-button
            v-if="current > 1"
            size="large"
            @click="current -= 1"
            class="action-btn prev-btn"
          >
            <template #icon><icon-left /></template>
            上一题
          </a-button>
          <div v-else class="action-placeholder"></div>

          <a-button
            v-if="current < questionContent.length"
            type="primary"
            size="large"
            :disabled="!currentAnswer"
            @click="current += 1"
            class="action-btn next-btn"
          >
            下一题
            <template #icon><icon-right /></template>
          </a-button>
          <a-button
            v-else
            type="primary"
            size="large"
            :loading="submitting"
            :disabled="!currentAnswer"
            @click="doSubmit"
            class="action-btn submit-btn"
          >
            <template #icon><icon-check-circle /></template>
            {{ submitting ? "评分中..." : "提交答案" }}
          </a-button>
        </div>
      </div>

      <div class="question-nav">
        <div class="nav-title">答题卡</div>
        <div class="nav-grid">
          <div
            v-for="(q, index) in questionContent"
            :key="index"
            class="nav-item"
            :class="{
              'current': index + 1 === current,
              'answered': answerList[index],
              'unanswered': !answerList[index]
            }"
            @click="goToQuestion(index + 1)"
          >
            {{ index + 1 }}
          </div>
        </div>
        <div class="nav-legend">
          <span class="legend-item">
            <span class="legend-dot answered"></span>
            已答
          </span>
          <span class="legend-item">
            <span class="legend-dot unanswered"></span>
            未答
          </span>
          <span class="legend-item">
            <span class="legend-dot current"></span>
            当前
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  computed,
  defineProps,
  reactive,
  ref,
  watchEffect,
  withDefaults,
} from "vue";
import API from "@/api";
import { useRouter } from "vue-router";
import { listQuestionVoByPageUsingPost } from "@/api/questionController";
import message from "@arco-design/web-vue/es/message";
import { getAppVoByIdUsingGet } from "@/api/appController";
import {
  addUserAnswerUsingPost,
  generateUserAnswerIdUsingGet,
} from "@/api/userAnswerController";
import { IconLeft, IconRight, IconCheck, IconCheckCircle } from "@arco-design/web-vue/es/icon";

interface Props {
  appId: string;
}

const props = withDefaults(defineProps<Props>(), {
  appId: () => {
    return "";
  },
});

const router = useRouter();

const app = ref<API.AppVO>({});
const questionContent = ref<API.QuestionContentDTO[]>([]);
const current = ref(1);
const currentQuestion = ref<API.QuestionContentDTO>({});
const questionOptions = computed(() => {
  return currentQuestion.value?.options
    ? currentQuestion.value.options.map((option) => {
        return {
          label: `${option.key}. ${option.value}`,
          value: option.key,
        };
      })
    : [];
});
const currentAnswer = ref<string>();
const answerList = reactive<string[]>([]);
const submitting = ref(false);
const id = ref<number>();

const progressPercent = computed(() => {
  return Math.round((current.value / questionContent.value.length) * 100);
});

const generateId = async () => {
  const res = await generateUserAnswerIdUsingGet();
  if (res.data.code === 0) {
    id.value = res.data.data as any;
  } else {
    message.error("获取唯一 id 失败，" + res.data.message);
  }
};

watchEffect(() => {
  generateId();
});

const loadData = async () => {
  if (!props.appId) {
    return;
  }
  let res: any = await getAppVoByIdUsingGet({
    id: props.appId as any,
  });
  if (res.data.code === 0) {
    app.value = res.data.data as any;
  } else {
    message.error("获取应用失败，" + res.data.message);
  }
  res = await listQuestionVoByPageUsingPost({
    appId: props.appId as any,
    current: 1,
    pageSize: 1,
    sortField: "createTime",
    sortOrder: "descend",
  });
  if (res.data.code === 0 && res.data.data?.records) {
    questionContent.value = res.data.data.records[0].questionContent;
  } else {
    message.error("获取题目失败，" + res.data.message);
  }
};

watchEffect(() => {
  loadData();
});

watchEffect(() => {
  currentQuestion.value = questionContent.value[current.value - 1];
  currentAnswer.value = answerList[current.value - 1];
});

const selectOption = (value: string) => {
  currentAnswer.value = value;
  answerList[current.value - 1] = value;
};

const goToQuestion = (index: number) => {
  current.value = index;
};

const doSubmit = async () => {
  if (!props.appId || !answerList) {
    return;
  }
  submitting.value = true;
  try {
    const res = await addUserAnswerUsingPost({
      appId: props.appId as any,
      choices: answerList,
      id: id.value as any,
    });
    if (res.data.code === 0 && res.data.data) {
      router.push(`/answer/result/${res.data.data}`);
    } else {
      message.error("提交答案失败，" + res.data.message);
    }
  } finally {
    submitting.value = false;
  }
};
</script>

<style scoped>
#doAnswerPage {
  min-height: calc(100vh - 200px);
}

.quiz-container {
  max-width: 900px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 1fr 280px;
  gap: 24px;
}

.quiz-header {
  grid-column: 1 / -1;
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: 24px;
  box-shadow: var(--shadow-sm);
}

.quiz-info {
  margin-bottom: 20px;
}

.quiz-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.quiz-desc {
  font-size: 14px;
  color: var(--text-secondary);
}

.quiz-progress {
  display: flex;
  align-items: center;
  gap: 16px;
}

.progress-info {
  display: flex;
  flex-direction: column;
  min-width: 80px;
}

.progress-current {
  font-size: 14px;
  font-weight: 600;
  color: var(--primary);
}

.progress-total {
  font-size: 12px;
  color: var(--text-muted);
}

.question-card {
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: 32px;
  box-shadow: var(--shadow-sm);
}

.question-header {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 28px;
}

.number-badge {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, var(--primary) 0%, var(--primary-dark) 100%);
  color: white;
  border-radius: var(--radius-md);
  font-size: 16px;
  font-weight: 600;
}

.question-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.5;
  flex: 1;
}

.question-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 32px;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 2px solid transparent;
}

.option-item:hover {
  background: var(--bg-tertiary);
  transform: translateX(4px);
}

.option-item.selected {
  background: var(--primary-light);
  border-color: var(--primary);
}

.option-key {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: var(--bg-primary);
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  flex-shrink: 0;
  transition: all var(--transition-fast);
}

.option-item.selected .option-key {
  background: var(--primary);
  color: white;
}

.option-content {
  flex: 1;
  font-size: 15px;
  color: var(--text-primary);
  line-height: 1.5;
}

.option-check {
  width: 24px;
  height: 24px;
  background: var(--primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
}

.question-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24px;
  border-top: 1px solid var(--border-light);
}

.action-placeholder {
  width: 120px;
}

.action-btn {
  min-width: 120px;
  font-weight: 500;
}

.question-nav {
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: 20px;
  box-shadow: var(--shadow-sm);
  height: fit-content;
  position: sticky;
  top: 88px;
}

.nav-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 8px;
  margin-bottom: 16px;
}

.nav-item {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.nav-item.unanswered {
  background: var(--bg-secondary);
  color: var(--text-muted);
}

.nav-item.answered {
  background: var(--success-light);
  color: var(--success);
}

.nav-item.current {
  background: var(--primary);
  color: white;
  box-shadow: 0 2px 8px rgba(22, 93, 255, 0.3);
}

.nav-item:hover {
  transform: scale(1.1);
}

.nav-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--text-muted);
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 3px;
}

.legend-dot.answered {
  background: var(--success-light);
  border: 1px solid var(--success);
}

.legend-dot.unanswered {
  background: var(--bg-secondary);
  border: 1px solid var(--border);
}

.legend-dot.current {
  background: var(--primary);
}

@media (max-width: 900px) {
  .quiz-container {
    grid-template-columns: 1fr;
  }

  .question-nav {
    position: static;
    order: -1;
  }

  .nav-grid {
    grid-template-columns: repeat(8, 1fr);
  }
}

@media (max-width: 600px) {
  .quiz-header {
    padding: 16px;
  }

  .question-card {
    padding: 20px;
  }

  .question-title {
    font-size: 18px;
  }

  .option-item {
    padding: 12px 16px;
  }

  .nav-grid {
    grid-template-columns: repeat(6, 1fr);
  }
}
</style>
