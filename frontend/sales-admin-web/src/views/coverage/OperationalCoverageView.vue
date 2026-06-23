<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';

type CoverageStatus = 'REAL_API' | 'PARTIAL_API' | 'EXPLICIT_MOCK' | 'PENDING_API';

const route = useRoute();

const title = computed(() => String(route.meta.title || '业务页面'));
const role = computed(() => String(route.meta.coverageRole || '销售管理'));
const domain = computed(() => String(route.meta.coverageDomain || '经营管理'));
const status = computed<CoverageStatus>(() => {
  const value = String(route.meta.coverageStatus || 'PENDING_API');
  return ['REAL_API', 'PARTIAL_API', 'EXPLICIT_MOCK', 'PENDING_API'].includes(value)
    ? (value as CoverageStatus)
    : 'PENDING_API';
});

const statusText: Record<CoverageStatus, string> = {
  REAL_API: '真实 API',
  PARTIAL_API: '部分 API',
  EXPLICIT_MOCK: '显式 Mock',
  PENDING_API: '待接入',
};

const statusType: Record<CoverageStatus, 'success' | 'warning' | 'info' | 'danger'> = {
  REAL_API: 'success',
  PARTIAL_API: 'warning',
  EXPLICIT_MOCK: 'info',
  PENDING_API: 'danger',
};

const rows = computed(() => [
  { label: '使用角色', value: role.value },
  { label: '业务域', value: domain.value },
  { label: '数据状态', value: statusText[status.value] },
]);
</script>

<template>
  <div class="page-shell">
    <section class="coverage-hero">
      <div>
        <p class="coverage-role">{{ role }}</p>
        <h1>{{ title }}</h1>
      </div>
      <el-tag :type="statusType[status]" size="large">{{ statusText[status] }}</el-tag>
    </section>

    <section class="content-panel">
      <div class="panel-grid">
        <div v-for="row in rows" :key="row.label" class="metric-tile">
          <span>{{ row.label }}</span>
          <strong>{{ row.value }}</strong>
        </div>
      </div>
    </section>

    <section class="content-panel">
      <el-table :data="rows" stripe>
        <el-table-column prop="label" label="项目" min-width="160" />
        <el-table-column prop="value" label="当前状态" min-width="240" />
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.coverage-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 128px;
  padding: 22px 24px;
  color: #ffffff;
  background:
    linear-gradient(120deg, rgb(36 17 106 / 92%), rgb(22 119 255 / 82%)),
    linear-gradient(0deg, #ffffff, #ffffff);
  border-radius: var(--xj-radius);
}

.coverage-role {
  margin: 0 0 10px;
  font-size: 13px;
  opacity: 0.78;
}

.coverage-hero h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
}

.panel-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.metric-tile {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-height: 86px;
  padding: 14px;
  background: #f8faff;
  border: 1px solid var(--xj-border);
  border-radius: 8px;
}

.metric-tile span {
  color: var(--xj-text-secondary);
  font-size: 13px;
}

.metric-tile strong {
  color: var(--xj-text-primary);
  font-size: 18px;
}
</style>
