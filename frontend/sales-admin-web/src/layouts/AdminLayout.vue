<script setup lang="ts">
import {
  Aim,
  ArrowDown,
  Connection,
  DataAnalysis,
  Document,
  HomeFilled,
  List,
  Medal,
  Menu as MenuIcon,
  Operation,
  Setting,
  Star,
  SwitchButton,
  Trophy,
} from '@element-plus/icons-vue';
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAuthStore } from '@/stores/auth';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();

const activeMenu = computed(() => route.path);
const pageTitle = computed(() => String(route.meta.title || '销售管理后台'));
const iconMap = {
  Aim,
  Connection,
  DataAnalysis,
  Document,
  HomeFilled,
  List,
  Medal,
  Operation,
  Setting,
  Star,
  Trophy,
};

function resolveIcon(icon: string) {
  return iconMap[icon as keyof typeof iconMap] || DataAnalysis;
}

/**
 * 退出当前 PC Web 后台会话，并回到登录页。
 *
 * @returns void
 */
async function handleLogout() {
  await authStore.logout();
  await router.replace({ name: 'login' });
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside width="236px" class="admin-layout__aside">
      <div class="brand">
        <div class="brand__mark">XJ</div>
        <div>
          <strong>销售过程管理</strong>
          <span>Sales Excellence</span>
        </div>
      </div>

      <el-menu :default-active="activeMenu" router class="side-menu">
        <template v-for="item in authStore.authorizedMenus" :key="item.code">
          <el-sub-menu v-if="item.children?.length" :index="item.path">
            <template #title>
              <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="child.path">
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path">
            <el-icon><component :is="resolveIcon(item.icon)" /></el-icon>
            <span>{{ item.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="topbar__title">
          <el-icon><MenuIcon /></el-icon>
          <span>{{ pageTitle }}</span>
        </div>
        <el-dropdown trigger="click">
          <button class="user-button" type="button">
            <span>{{ authStore.currentUser?.username || '未命名用户' }}</span>
            <small>{{ authStore.currentUser?.roleCodes?.[0] || '角色未加载' }}</small>
            <el-icon><ArrowDown /></el-icon>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item :icon="SwitchButton" @click="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="main-content">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout {
  height: 100vh;
  min-height: 100vh;
  overflow: hidden;
  background: var(--xj-page-bg);
}

.admin-layout__aside {
  position: sticky;
  top: 0;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(180deg, #24116a 0%, #4b0fbf 100%);
}

.brand {
  display: flex;
  gap: 12px;
  align-items: center;
  height: 72px;
  padding: 0 20px;
  color: #ffffff;
}

.brand__mark {
  display: grid;
  width: 38px;
  height: 38px;
  place-items: center;
  font-weight: 800;
  color: var(--xj-primary-dark);
  background: #ffffff;
  border-radius: 10px;
}

.brand strong,
.brand span {
  display: block;
}

.brand span {
  margin-top: 3px;
  font-size: 12px;
  opacity: 0.76;
}

.side-menu {
  height: calc(100vh - 72px);
  overflow-y: auto;
  border-right: 0;
  background: transparent;
}

.side-menu :deep(.el-menu) {
  background: transparent;
}

.side-menu :deep(.el-menu-item),
.side-menu :deep(.el-sub-menu__title) {
  color: #ffffff;
}

.side-menu :deep(.el-menu-item.is-active),
.side-menu :deep(.el-menu-item:hover),
.side-menu :deep(.el-sub-menu__title:hover) {
  color: #ffffff;
  background: rgb(255 255 255 / 15%);
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  background: #ffffff;
  border-bottom: 1px solid var(--xj-border);
}

.topbar__title {
  display: flex;
  gap: 10px;
  align-items: center;
  font-size: 18px;
  font-weight: 700;
}

.user-button {
  display: flex;
  gap: 8px;
  align-items: center;
  height: 40px;
  padding: 0 12px;
  color: var(--xj-text-primary);
  cursor: pointer;
  background: #ffffff;
  border: 1px solid var(--xj-border);
  border-radius: 10px;
}

.user-button small {
  color: var(--xj-text-secondary);
}

.main-content {
  height: calc(100vh - 64px);
  overflow-y: auto;
  padding: 20px;
}
</style>
