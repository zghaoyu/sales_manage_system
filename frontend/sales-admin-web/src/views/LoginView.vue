<script setup lang="ts">
import { Lock, Message, Phone, UserFilled } from '@element-plus/icons-vue';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { computed, onMounted, reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { sendSmsCode } from '@/api/auth';
import { useAuthStore } from '@/stores/auth';

interface LoginForm {
  mobile: string;
  code: string;
}

interface LocalDebugAccount {
  label: string;
  role: string;
  mobile: string;
  note: string;
}

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const formRef = ref<FormInstance>();
const loading = ref(false);
const sendingCode = ref(false);
const feishuLoading = ref(false);
const feishuMessage = ref('');

const localDebugAccounts: LocalDebugAccount[] = [
  {
    label: '系统管理员',
    role: 'ROLE_ADMIN',
    mobile: '13800000001',
    note: '默认账号，可进入系统后台',
  },
  {
    label: '营销管理部',
    role: 'ROLE_SALES_MANAGEMENT',
    mobile: '13800000003',
    note: '营销管理 PC 联调',
  },
  {
    label: '销售主任',
    role: 'ROLE_SALES_DIRECTOR',
    mobile: '13800000006',
    note: '一线端接口联调，系统后台会受限',
  },
];

const form = reactive<LoginForm>({
  mobile: localDebugAccounts[0].mobile,
  code: '123456',
});

const permissionReason = computed(() => route.query.reason === 'permission');

const rules: FormRules<LoginForm> = {
  mobile: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
};

function selectLocalAccount(account: LocalDebugAccount) {
  form.mobile = account.mobile;
  form.code = '123456';
}

/**
 * 请求短信验证码。当前后端骨架固定返回开发验证码，页面保留真实按钮流程。
 *
 * @returns void
 */
async function handleSendCode() {
  if (!form.mobile) {
    ElMessage.warning('请先输入手机号');
    return;
  }
  sendingCode.value = true;
  try {
    await sendSmsCode(form.mobile);
    ElMessage.success('验证码已发送，开发环境默认 123456');
  } finally {
    sendingCode.value = false;
  }
}

/**
 * 提交登录表单，成功后进入原目标路由或总控驾驶舱。
 *
 * @returns void
 */
async function handleLogin() {
  await formRef.value?.validate();
  loading.value = true;
  try {
    await authStore.loginWithSms(form.mobile, form.code);
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard';
    await router.replace(redirect);
  } finally {
    loading.value = false;
  }
}

async function handleFeishuCodeLogin(code: string) {
  feishuLoading.value = true;
  feishuMessage.value = '检测到飞书授权 code，正在登录管理后台。';
  try {
    await authStore.loginWithFeishuCode(code);
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard';
    await router.replace(redirect);
  } catch (error) {
    feishuMessage.value = error instanceof Error ? error.message : '飞书登录失败';
    ElMessage.error(feishuMessage.value);
  } finally {
    feishuLoading.value = false;
  }
}

onMounted(() => {
  const code = typeof route.query.code === 'string' ? route.query.code : '';
  if (code) {
    void handleFeishuCodeLogin(code);
  }
});
</script>

<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="login-panel__intro">
        <span class="login-panel__eyebrow">XJ-SPM</span>
        <h1>仙津销售过程管理平台</h1>
        <p>营销管理部 PC Web 后台</p>
      </div>

      <el-alert
        v-if="permissionReason"
        class="login-alert"
        type="warning"
        show-icon
        :closable="false"
        title="当前账号无法加载后台权限，请切换系统管理员或营销管理部账号后重试。"
      />

      <el-alert
        v-if="feishuMessage"
        class="login-alert"
        type="info"
        show-icon
        :closable="false"
        :title="feishuMessage"
      />

      <div class="debug-accounts">
        <button
          v-for="account in localDebugAccounts"
          :key="account.mobile"
          class="debug-account"
          :class="{ 'debug-account--active': form.mobile === account.mobile }"
          type="button"
          @click="selectLocalAccount(account)"
        >
          <el-icon><UserFilled /></el-icon>
          <span>
            <strong>{{ account.label }}</strong>
            <small>{{ account.mobile }} / 123456</small>
            <em>{{ account.role }} · {{ account.note }}</em>
          </span>
        </button>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="login-form" @submit.prevent="handleLogin">
        <el-form-item prop="mobile">
          <el-input v-model="form.mobile" size="large" placeholder="手机号">
            <template #prefix>
              <el-icon><Phone /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="code">
          <el-input v-model="form.code" size="large" placeholder="验证码">
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
            <template #append>
              <el-button :loading="sendingCode" @click="handleSendCode">
                <el-icon><Message /></el-icon>
                获取验证码
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-button type="primary" size="large" class="login-form__submit" :loading="loading" @click="handleLogin">
          登录管理后台
        </el-button>
        <el-button size="large" class="login-form__submit feishu-button" :loading="feishuLoading" disabled>
          飞书工作台免登请从飞书应用进入
        </el-button>
      </el-form>
    </section>
  </main>
</template>

<style scoped>
.login-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 32px;
  background:
    linear-gradient(135deg, rgb(22 119 255 / 9%), rgb(123 44 255 / 12%)),
    var(--xj-page-bg);
}

.login-panel {
  width: 420px;
  padding: 32px;
  background: #ffffff;
  border: 1px solid var(--xj-border);
  border-radius: var(--xj-radius);
  box-shadow: 0 20px 52px rgb(75 60 255 / 14%);
}

.login-panel__intro {
  margin-bottom: 28px;
}

.login-panel__eyebrow {
  color: var(--xj-primary);
  font-size: 13px;
  font-weight: 800;
}

.login-panel h1 {
  margin: 10px 0 8px;
  font-size: 26px;
  letter-spacing: 0;
}

.login-panel p {
  margin: 0;
  color: var(--xj-text-secondary);
}

.login-alert {
  margin-bottom: 16px;
}

.debug-accounts {
  display: grid;
  gap: 10px;
  margin-bottom: 20px;
}

.debug-account {
  display: grid;
  grid-template-columns: 24px minmax(0, 1fr);
  gap: 10px;
  width: 100%;
  padding: 12px;
  text-align: left;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid var(--xj-border);
  border-radius: 8px;
}

.debug-account:hover,
.debug-account--active {
  border-color: var(--xj-primary);
  box-shadow: 0 0 0 2px rgb(22 119 255 / 12%);
}

.debug-account .el-icon {
  margin-top: 2px;
  color: var(--xj-primary);
}

.debug-account strong,
.debug-account small,
.debug-account em {
  display: block;
}

.debug-account strong {
  color: var(--xj-text-primary);
  font-size: 14px;
}

.debug-account small {
  margin-top: 2px;
  color: var(--xj-text-secondary);
  font-size: 12px;
}

.debug-account em {
  margin-top: 4px;
  color: var(--xj-text-secondary);
  font-size: 12px;
  font-style: normal;
}

.login-form__submit {
  width: 100%;
}
</style>
