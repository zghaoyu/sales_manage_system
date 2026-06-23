<script setup lang="ts">
import type { Component } from 'vue';

/**
 * 指标卡片属性。用于 PC 后台首页和目标页的高频数字展示。
 */
interface MetricCardProps {
  title: string;
  value: string | number;
  suffix?: string;
  tone?: 'primary' | 'success' | 'warning' | 'danger';
  icon?: Component;
}

withDefaults(defineProps<MetricCardProps>(), {
  suffix: '',
  tone: 'primary',
  icon: undefined,
});
</script>

<template>
  <div class="metric-card" :class="`metric-card--${tone}`">
    <div class="metric-card__header">
      <span>{{ title }}</span>
      <el-icon v-if="icon" class="metric-card__icon">
        <component :is="icon" />
      </el-icon>
    </div>
    <div class="metric-card__value">
      {{ value }}
      <span v-if="suffix">{{ suffix }}</span>
    </div>
  </div>
</template>

<style scoped>
.metric-card {
  min-height: 118px;
  padding: 18px;
  background: #ffffff;
  border: 1px solid var(--xj-border);
  border-radius: var(--xj-radius);
  box-shadow: 0 4px 16px rgb(75 60 255 / 6%);
}

.metric-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: var(--xj-text-secondary);
  font-size: 14px;
}

.metric-card__icon {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  color: #ffffff;
  background: linear-gradient(135deg, var(--xj-tech), var(--xj-primary));
}

.metric-card__value {
  margin-top: 18px;
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.metric-card__value span {
  margin-left: 4px;
  font-size: 14px;
  color: var(--xj-text-secondary);
}

.metric-card--success .metric-card__icon {
  background: var(--xj-success);
}

.metric-card--warning .metric-card__icon {
  background: var(--xj-warning);
}

.metric-card--danger .metric-card__icon {
  background: var(--xj-danger);
}
</style>
