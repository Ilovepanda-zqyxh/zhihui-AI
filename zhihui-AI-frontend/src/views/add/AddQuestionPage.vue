<template>
  <div id="addQuestionPage">
    <div class="page-header">
      <a-button @click="goBack" class="back-btn">
        <template #icon><icon-left /></template>
        返回
      </a-button>
      <h2>设置题目</h2>
    </div>
    <a-form
      :model="questionContent"
      :style="{ width: '100%', maxWidth: '800px' }"
      label-align="left"
      auto-label-width
      @submit="handleSubmit"
    >
      <a-form-item label="应用 id">
        {{ appId }}
      </a-form-item>
      <a-form-item label="题目列表" :content-flex="false" :merge-props="false">
        <a-space size="medium">
          <a-button type="primary" @click="addQuestion(questionContent.length)">
            <template #icon><icon-plus /></template>
            添加题目
          </a-button>
          <AiGenerateQuestionDrawer
            :appId="appId"
            :onSuccess="onAiGenerateSuccess"
            :onSSESuccess="onAiGenerateSuccessSSE"
            :onSSEClose="onSSEClose"
            :onSSEStart="onSSEStart"
          />
        </a-space>
        <div v-if="questionContent.length === 0" class="empty-state">
          <icon-file-question :size="48" />
          <p>暂无题目，请添加题目</p>
        </div>
        <a-collapse :default-active-key="[]" expand-icon-position="right">
          <a-collapse-item
            v-for="(question, index) in questionContent"
            :key="index"
            :header="getQuestionHeader(question, index)"
          >
            <template #extra>
              <a-space @click.stop>
                <a-button size="small" type="text" @click="addQuestion(index + 1)">
                  <template #icon><icon-plus /></template>
                </a-button>
                <a-button size="small" type="text" status="danger" @click="deleteQuestion(index)">
                  <template #icon><icon-delete /></template>
                </a-button>
              </a-space>
            </template>
            <div class="question-content">
              <a-form-item :label="`题目标题`">
                <a-input v-model="question.title" placeholder="请输入标题" />
              </a-form-item>
              <div class="options-header">
                <h4>选项列表</h4>
                <a-button size="small" @click="addQuestionOption(question, question.options?.length || 0)">
                  <template #icon><icon-plus /></template>
                  添加选项
                </a-button>
              </div>
              <div v-if="!question.options || question.options.length === 0" class="empty-options">
                <icon-list :size="24" />
                <span>暂无选项</span>
              </div>
              <div
                v-for="(option, optionIndex) in question.options"
                :key="optionIndex"
                class="option-item"
              >
                <div class="option-header">
                  <span class="option-index">选项 {{ optionIndex + 1 }}</span>
                  <a-space>
                    <a-button size="mini" type="text" @click="addQuestionOption(question, optionIndex + 1)">
                      <template #icon><icon-plus /></template>
                    </a-button>
                    <a-button size="mini" type="text" status="danger" @click="deleteQuestionOption(question, optionIndex as any)">
                      <template #icon><icon-delete /></template>
                    </a-button>
                  </a-space>
                </div>
                <div class="option-fields">
                  <a-form-item label="Key">
                    <a-input v-model="option.key" placeholder="选项标识" />
                  </a-form-item>
                  <a-form-item label="值">
                    <a-input v-model="option.value" placeholder="选项内容" />
                  </a-form-item>
                  <a-form-item label="结果">
                    <a-input v-model="option.result" placeholder="选项结果" />
                  </a-form-item>
                  <a-form-item label="得分">
                    <a-input-number v-model="option.score" placeholder="得分" :min="0" />
                  </a-form-item>
                </div>
              </div>
            </div>
          </a-collapse-item>
        </a-collapse>
      </a-form-item>
      <a-form-item>
        <a-space>
          <a-button type="primary" html-type="submit" size="large">
            <template #icon><icon-check /></template>
            保存题目
          </a-button>
          <a-button size="large" @click="goBack">
            取消
          </a-button>
        </a-space>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { defineProps, ref, watchEffect, withDefaults } from "vue";
import API from "@/api";
import { useRouter } from "vue-router";
import {
  addQuestionUsingPost,
  editQuestionUsingPost,
  listQuestionVoByPageUsingPost,
} from "@/api/questionController";
import message from "@arco-design/web-vue/es/message";
import AiGenerateQuestionDrawer from "@/views/add/components/AiGenerateQuestionDrawer.vue";

interface Props {
  appId: string;
}

const props = withDefaults(defineProps<Props>(), {
  appId: () => {
    return "";
  },
});

const router = useRouter();

const questionContent = ref<API.QuestionContentDTO[]>([]);

const getQuestionHeader = (question: API.QuestionContentDTO, index: number) => {
  const title = question.title || "未命名题目";
  const optionCount = question.options?.length || 0;
  return `题目 ${index + 1}: ${title} (${optionCount} 个选项)`;
};

const addQuestion = (index: number) => {
  questionContent.value.splice(index, 0, {
    title: "",
    options: [],
  });
};

const deleteQuestion = (index: number) => {
  questionContent.value.splice(index, 1);
};

const addQuestionOption = (question: API.QuestionContentDTO, index: number) => {
  if (!question.options) {
    question.options = [];
  }
  question.options.splice(index, 0, {
    key: "",
    value: "",
  });
};

const deleteQuestionOption = (
  question: API.QuestionContentDTO,
  index: number
) => {
  if (!question.options) {
    question.options = [];
  }
  question.options.splice(index, 1);
};

const oldQuestion = ref<API.QuestionVO>();

const loadData = async () => {
  if (!props.appId) {
    return;
  }
  const res = await listQuestionVoByPageUsingPost({
    appId: props.appId as any,
    current: 1,
    pageSize: 1,
    sortField: "createTime",
    sortOrder: "descend",
  });
  if (res.data.code === 0 && res.data.data?.records) {
    oldQuestion.value = res.data.data?.records[0];
    if (oldQuestion.value) {
      questionContent.value = oldQuestion.value.questionContent ?? [];
    }
  } else {
    message.error("获取数据失败，" + res.data.message);
  }
};

watchEffect(() => {
  loadData();
});

const goBack = () => {
  router.push(`/app/detail/${props.appId}`);
};

const handleSubmit = async () => {
  if (!props.appId || !questionContent.value) {
    return;
  }
  let res: any;
  if (oldQuestion.value?.id) {
    res = await editQuestionUsingPost({
      id: oldQuestion.value.id,
      questionContent: questionContent.value,
    });
  } else {
    res = await addQuestionUsingPost({
      appId: props.appId as any,
      questionContent: questionContent.value,
    });
  }
  if (res.data.code === 0) {
    message.success("操作成功");
    goBack();
  } else {
    message.error("操作失败，" + res.data.message);
  }
};

const onAiGenerateSuccess = (result: API.QuestionContentDTO[]) => {
  message.success(`AI 生成题目成功，生成 ${result.length} 道题目`);
  questionContent.value = [...questionContent.value, ...result];
};

const onAiGenerateSuccessSSE = (result: API.QuestionContentDTO) => {
  questionContent.value = [...questionContent.value, result];
};

const onSSEStart = (event: any) => {
  message.success("开始生成");
};

const onSSEClose = (event: any) => {
  message.success("生成完毕");
};
</script>

<style scoped>
#addQuestionPage {
  padding: 24px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.back-btn {
  color: #86909c;
}

.back-btn:hover {
  color: #165dff;
}

:deep(.arco-collapse) {
  margin-top: 16px;
  border: none;
  background: transparent;
}

:deep(.arco-collapse-item) {
  margin-bottom: 12px;
  border: 1px solid #e5e6eb;
  border-radius: 8px;
  overflow: hidden;
}

:deep(.arco-collapse-item-header) {
  background: #f7f8fa;
  padding: 12px 16px;
  font-weight: 500;
}

:deep(.arco-collapse-item-content) {
  padding: 16px;
  background: #fff;
}

.question-content {
  padding: 8px 0;
}

.options-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 16px 0 12px;
  padding-top: 16px;
  border-top: 1px dashed #e5e6eb;
}

.options-header h4 {
  margin: 0;
  font-size: 14px;
  color: #1d2129;
}

.empty-options {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: #f7f8fa;
  border-radius: 8px;
  color: #86909c;
  font-size: 13px;
}

.option-item {
  background: #f7f8fa;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
}

.option-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.option-index {
  font-size: 13px;
  font-weight: 500;
  color: #1d2129;
}

.option-fields {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.option-fields :deep(.arco-form-item) {
  margin-bottom: 0;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px;
  color: #86909c;
  background: #f7f8fa;
  border-radius: 8px;
  margin-top: 16px;
}

.empty-state p {
  margin: 12px 0 0;
  font-size: 14px;
}

@media (max-width: 768px) {
  .option-fields {
    grid-template-columns: 1fr;
  }
}

/* 暗黑模式 */
.dark #addQuestionPage {
  background: var(--bg-primary);
}

.dark .page-header h2 {
  color: var(--text-primary);
}

.dark .back-btn {
  color: var(--text-secondary);
}

.dark :deep(.arco-form-item-label) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-collapse) {
  border-color: var(--border);
}

.dark :deep(.arco-collapse-item) {
  border-color: var(--border);
}

.dark :deep(.arco-collapse-item-header) {
  background: var(--bg-secondary);
  color: var(--text-primary);
}

.dark :deep(.arco-collapse-item-content) {
  background: var(--bg-primary);
}

.dark :deep(.arco-input),
.dark :deep(.arco-input-number),
.dark :deep(.arco-textarea) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input:hover),
.dark :deep(.arco-input-number:hover),
.dark :deep(.arco-textarea:hover) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-input:focus-within),
.dark :deep(.arco-input-number:focus-within),
.dark :deep(.arco-textarea:focus) {
  border-color: var(--primary) !important;
  box-shadow: 0 0 0 3px rgba(60, 126, 255, 0.2) !important;
}

.dark :deep(.arco-input::placeholder),
.dark :deep(.arco-textarea::placeholder) {
  color: var(--text-muted) !important;
}

.dark :deep(.arco-input-number .arco-input-inner-wrapper) {
  background: var(--bg-tertiary) !important;
}

.dark .options-header {
  border-top-color: var(--border);
}

.dark .options-header h4 {
  color: var(--text-primary);
}

.dark .empty-options {
  background: var(--bg-secondary);
  color: var(--text-muted);
}

.dark .option-item {
  background: var(--bg-secondary);
}

.dark .option-index {
  color: var(--text-primary);
}

.dark .empty-state {
  background: var(--bg-secondary);
  color: var(--text-muted);
}
</style>
