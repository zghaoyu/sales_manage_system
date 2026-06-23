<script setup lang="ts">
import { useRouter } from 'vue-router';

import AppState from '@/components/AppState.vue';
import { useAuthStore } from '@/stores/auth';

const authStore = useAuthStore();
const router = useRouter();

async function handleLogout() {
  await authStore.logout();
  await router.replace({ name: 'login' });
}
</script>

<template>
  <main class="forbidden-page">
    <AppState
      type="forbidden"
      title="当前账号无 PC 后台菜单权限"
      description="请使用系统管理员、营销管理部或已授权 PC 后台菜单的管理账号登录。销售主任等一线角色请从移动端工作台进入。"
    />
    <el-button type="primary" @click="handleLogout">退出登录</el-button>
  </main>
</template>

<style scoped>
.forbidden-page {
  display: grid;
  min-height: 100vh;
  place-items: center;
  padding: 24px;
  background: var(--xj-page-bg);
}

.forbidden-page :deep(.el-button) {
  margin-top: 16px;
}
</style>
