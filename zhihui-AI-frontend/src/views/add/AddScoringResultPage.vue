<template>
  <div id="addScoringResultPage">
    <div class="page-header">
      <a-button @click="goBack" class="back-btn">
        <template #icon><icon-left /></template>
        返回
      </a-button>
      <h2>设置评分</h2>
    </div>

    <div class="page-content">
      <div class="info-card">
        <div class="info-header">
          <icon-info-circle :size="20" />
          <span>评分设置说明</span>
        </div>
        <div class="info-content">
          <p><strong>测评类应用：</strong>根据用户选择的选项结果统计匹配评分结果</p>
          <p><strong>得分类应用：</strong>根据用户答题累计得分匹配评分结果</p>
        </div>
      </div>

      <div class="form-section">
        <div class="section-header">
          <h3>
            <icon-edit />
            {{ updateId ? '修改评分结果' : '添加评分结果' }}
          </h3>
          <a-button v-if="updateId" size="small" @click="resetForm">
            <template #icon><icon-refresh /></template>
            新增模式
          </a-button>
        </div>

        <a-form
          :model="form"
          layout="vertical"
          @submit="handleSubmit"
        >
          <a-row :gutter="24">
            <a-col :span="12">
              <a-form-item field="resultName" label="结果名称" required>
                <a-input v-model="form.resultName" placeholder="如：优秀、良好、及格" />
              </a-form-item>
            </a-col>
            <a-col :span="12">
              <a-form-item field="resultScoreRange" label="得分范围">
                <a-input-number
                  v-model="form.resultScoreRange"
                  placeholder="如：80 表示80分以上"
                  :min="0"
                  :max="100"
                />
                <template #extra>
                  <span class="field-tip">得分类应用使用，表示达到此分数显示该结果</span>
                </template>
              </a-form-item>
            </a-col>
          </a-row>

          <a-form-item field="resultDesc" label="结果描述">
            <a-textarea
              v-model="form.resultDesc"
              placeholder="请输入结果描述，如：你的表现非常出色！"
              :auto-size="{ minRows: 2, maxRows: 4 }"
            />
          </a-form-item>

          <a-form-item field="resultPicture" label="结果图标">
            <a-input v-model="form.resultPicture" placeholder="请输入结果图标地址">
              <template #prefix>
                <icon-image />
              </template>
            </a-input>
          </a-form-item>

          <a-form-item field="resultProp" label="结果集">
            <a-input-tag
              v-model="form.resultProp"
              placeholder="输入后按回车添加标签"
              allow-clear
            />
            <template #extra>
              <span class="field-tip">测评类应用使用，如：["热情", "热情"] 表示选了2个"热情"选项</span>
            </template>
          </a-form-item>

          <a-form-item>
            <a-space>
              <a-button type="primary" html-type="submit" size="large">
                <template #icon><icon-check /></template>
                {{ updateId ? '保存修改' : '添加结果' }}
              </a-button>
              <a-button v-if="updateId" size="large" status="danger" @click="resetForm">
                取消修改
              </a-button>
            </a-space>
          </a-form-item>
        </a-form>
      </div>

      <div class="table-section">
        <div class="section-header">
          <h3>
            <icon-list />
            已添加的评分结果
          </h3>
          <span class="result-count">共 {{ resultCount }} 个结果</span>
        </div>
        <ScoringResultTable :appId="appId" :doUpdate="doUpdate" ref="tableRef" @loaded="onTableLoaded" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { defineProps, ref, withDefaults } from "vue";
import API from "@/api";
import { useRouter } from "vue-router";
import ScoringResultTable from "@/views/add/components/ScoringResultTable.vue";
import {
  addScoringResultUsingPost,
  editScoringResultUsingPost,
} from "@/api/scoringResultController";
import message from "@arco-design/web-vue/es/message";

interface Props {
  appId: string;
}

const props = withDefaults(defineProps<Props>(), {
  appId: () => {
    return "";
  },
});

const router = useRouter();
const tableRef = ref();
const resultCount = ref(0);

const form = ref({
  resultDesc: "",
  resultName: "",
  resultPicture: "",
  resultProp: [],
  resultScoreRange: undefined,
} as API.ScoringResultAddRequest);

const updateId = ref<any>();

const doUpdate = (scoringResult: API.ScoringResultVO) => {
  updateId.value = scoringResult.id;
  form.value = {
    ...scoringResult,
    resultProp: scoringResult.resultProp ? JSON.parse(scoringResult.resultProp as any) : [],
  } as any;
};

const resetForm = () => {
  updateId.value = undefined;
  form.value = {
    resultDesc: "",
    resultName: "",
    resultPicture: "",
    resultProp: [],
    resultScoreRange: undefined,
  };
};

const onTableLoaded = (data: any) => {
  resultCount.value = data?.total || 0;
};

const goBack = () => {
  router.push(`/app/detail/${props.appId}`);
};

const handleSubmit = async () => {
  if (!props.appId) {
    return;
  }
  if (!form.value.resultName) {
    message.error("请输入结果名称");
    return;
  }
  
  let res: any;
  const submitData = {
    ...form.value,
    resultProp: form.value.resultProp ? JSON.stringify(form.value.resultProp) : undefined,
  };
  
  if (updateId.value) {
    res = await editScoringResultUsingPost({
      id: updateId.value as any,
      ...submitData,
    });
  } else {
    res = await addScoringResultUsingPost({
      appId: props.appId as any,
      ...submitData,
    });
  }
  
  if (res.data.code === 0) {
    message.success(updateId.value ? "修改成功" : "添加成功");
    resetForm();
    if (tableRef.value) {
      tableRef.value.loadData();
    }
  } else {
    message.error("操作失败，" + res.data.message);
  }
};
</script>

<style scoped>
#addScoringResultPage {
  padding: 24px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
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

.page-content {
  max-width: 1000px;
}

.info-card {
  background: linear-gradient(135deg, #e8f3ff 0%, #dbeafe 100%);
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 24px;
  border: 1px solid #d4e5f7;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #165dff;
  margin-bottom: 8px;
}

.info-content p {
  margin: 4px 0;
  font-size: 13px;
  color: #4e5969;
}

.form-section,
.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.section-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1d2129;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header h3 :deep(.arco-icon) {
  color: #165dff;
}

.result-count {
  font-size: 13px;
  color: #86909c;
}

.field-tip {
  font-size: 12px;
  color: #86909c;
}

:deep(.arco-form-item) {
  margin-bottom: 20px;
}

:deep(.arco-input-tag) {
  width: 100%;
}

:deep(.arco-input-number) {
  width: 100%;
}

/* 暗黑模式 */
.dark #addScoringResultPage {
  background: var(--bg-primary);
}

.dark .page-header h2 {
  color: var(--text-primary);
}

.dark .back-btn {
  color: var(--text-muted);
}

.dark .back-btn:hover {
  color: var(--primary);
}

.dark .info-card {
  background: linear-gradient(135deg, rgba(60, 126, 255, 0.15) 0%, rgba(60, 126, 255, 0.1) 100%);
  border-color: var(--primary);
}

.dark .info-header {
  color: var(--primary);
}

.dark .info-content p {
  color: var(--text-secondary);
}

.dark .form-section,
.dark .table-section {
  background: var(--bg-primary);
  box-shadow: var(--shadow-md);
}

.dark .section-header {
  border-bottom-color: var(--border-light);
}

.dark .section-header h3 {
  color: var(--text-primary);
}

.dark .section-header h3 :deep(.arco-icon) {
  color: var(--primary);
}

.dark .result-count {
  color: var(--text-muted);
}

.dark .field-tip {
  color: var(--text-muted);
}

.dark :deep(.arco-form-item-label) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input),
.dark :deep(.arco-input-number),
.dark :deep(.arco-textarea),
.dark :deep(.arco-input-tag) {
  background: var(--bg-tertiary) !important;
  border-color: var(--border) !important;
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input:hover),
.dark :deep(.arco-input-number:hover),
.dark :deep(.arco-textarea:hover),
.dark :deep(.arco-input-tag:hover) {
  border-color: var(--primary) !important;
}

.dark :deep(.arco-input:focus-within),
.dark :deep(.arco-input-number:focus-within),
.dark :deep(.arco-textarea:focus),
.dark :deep(.arco-input-tag:focus-within) {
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

.dark :deep(.arco-input-tag .arco-input-tag-input) {
  color: var(--text-primary) !important;
}

.dark :deep(.arco-input-tag .arco-tag) {
  background: var(--bg-secondary);
  border-color: var(--border);
  color: var(--text-primary);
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
