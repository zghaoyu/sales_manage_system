<script setup lang="ts">
import { WarningFilled } from '@element-plus/icons-vue';

interface AppStateProps {
  type: 'empty' | 'error' | 'forbidden';
  title?: string;
  description?: string;
  retryText?: string;
}

const props = withDefaults(defineProps<AppStateProps>(), {
  title: '',
  description: '',
  retryText: '重试',
});

const emit = defineEmits<{
  retry: [];
}>();

function defaultTitle() {
  if (props.type === 'forbidden') {
    return '403 权限不足';
  }
  if (props.type === 'error') {
    return '数据加载失败';
  }
  return '暂无数据';
}
</script>

<template>
  <div class="app-state" :class="`app-state--${type}`">
    <el-icon v-if="type !== 'empty'" class="app-state__icon"><WarningFilled /></el-icon>
    <el-empty v-if="type === 'empty'" :description="title || defaultTitle()" />
    <template v-else>
      <strong>{{ title || defaultTitle() }}</strong>
      <p v-if="description">{{ description }}</p>
      <el-button v-if="type === 'error'" size="small" @click="emit('retry')">{{ retryText }}</el-button>
    </template>
  </div>
</template>

<style scoped>
.app-state {
  display: grid;
  min-height: 160px;
  place-items: center;
  padding: 18px;
  text-align: center;
}

.app-state__icon {
  margin-bottom: 10px;
  color: var(--xj-danger);
  font-size: 28px;
}

.app-state strong {
  display: block;
  color: var(--xj-text-primary);
  font-size: 16px;
}

.app-state p {
  max-width: 560px;
  margin: 8px 0 14px;
  color: var(--xj-text-secondary);
  line-height: 1.6;
}

.app-state--forbidden .app-state__icon {
  color: var(--xj-warning);
}
</style>
