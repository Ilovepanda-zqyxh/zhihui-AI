<template>
  <a-modal
    v-model:visible="modalVisible"
    title="安全验证"
    @cancel="handleCancel"
    @ok="handleConfirm"
    :confirm-loading="loading"
    ok-text="确认"
    cancel-text="取消"
  >
    <div class="captcha-container">
      <p class="captcha-tip">请输入以下验证码完成操作：</p>
      <div class="captcha-code">{{ captchaCode }}</div>
      <a-input
        v-model="inputCaptcha"
        placeholder="请输入验证码"
        :max-length="6"
        size="large"
        class="captcha-input"
        @press-enter="handleConfirm"
      />
      <p class="captcha-expire">验证码5分钟内有效</p>
    </div>
  </a-modal>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { Message } from '@arco-design/web-vue';
import { generateCaptcha } from '@/api/captchaController';

interface Props {
  visible: boolean;
  operationType: string;
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  operationType: '',
});

const emit = defineEmits<{
  (e: 'update:visible', visible: boolean): void;
  (e: 'success', captcha: string): void;
  (e: 'cancel'): void;
}>();

const modalVisible = ref(false);
const captchaCode = ref('');
const inputCaptcha = ref('');
const loading = ref(false);

watch(
  () => props.visible,
  async (newVal) => {
    modalVisible.value = newVal;
    if (newVal) {
      inputCaptcha.value = '';
      await fetchCaptcha();
    }
  }
);

const fetchCaptcha = async () => {
  try {
    const res = await generateCaptcha(props.operationType);
    if (res?.data?.code === 0 && res.data.data) {
      captchaCode.value = res.data.data;
    } else {
      Message.error('获取验证码失败：' + (res?.data?.message || '未知错误'));
    }
  } catch (e: any) {
    Message.error('获取验证码失败：' + e.message);
  }
};

const handleCancel = () => {
  modalVisible.value = false;
  emit('update:visible', false);
  emit('cancel');
};

const handleConfirm = () => {
  if (!inputCaptcha.value) {
    Message.warning('请输入验证码');
    return;
  }
  if (inputCaptcha.value !== captchaCode.value) {
    Message.error('验证码错误');
    return;
  }
  emit('success', inputCaptcha.value);
  modalVisible.value = false;
  emit('update:visible', false);
};
</script>

<style scoped>
.captcha-container {
  text-align: center;
  padding: 20px 0;
}

.captcha-tip {
  font-size: 14px;
  color: #666;
  margin-bottom: 16px;
}

.captcha-code {
  font-size: 32px;
  font-weight: bold;
  letter-spacing: 8px;
  color: #1890ff;
  background: linear-gradient(135deg, #e6f7ff 0%, #bae7ff 100%);
  padding: 16px 32px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-family: 'Courier New', monospace;
}

.captcha-input {
  text-align: center;
  font-size: 20px;
  letter-spacing: 4px;
}

.captcha-expire {
  font-size: 12px;
  color: #999;
  margin-top: 12px;
}
</style>
