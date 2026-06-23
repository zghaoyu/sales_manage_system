<script setup lang="ts">
import { Aim, DataAnalysis, OfficeBuilding, Refresh, WarningFilled } from '@element-plus/icons-vue';
import { computed, onMounted, ref } from 'vue';

import { fetchDashboardOverview } from '@/api/dashboard';
import { getErrorMessage, getHttpStatus } from '@/api/http';
import AppState from '@/components/AppState.vue';
import MetricCard from '@/components/MetricCard.vue';
import type { DashboardOverview } from '@/types/api';

const loading = ref(false);
const errorMessage = ref('');
const errorStatus = ref<number>();
const today = new Date().toISOString().slice(0, 10);
const periodCode = ref(today.slice(0, 7));
const overview = ref<DashboardOverview>();

const overviewRows = computed(() => {
  if (!overview.value) {
    return [];
  }
  return [
    { name: '目标记录数', value: overview.value.targetCount, owner: '指标目标服务' },
    { name: '待审核计划', value: overview.value.pendingPlanCount, owner: '计划结果服务' },
    { name: '待审核结果', value: overview.value.pendingResultCount, owner: '计划结果服务' },
    { name: '评分记录数', value: overview.value.scoreCount, owner: '评价评分服务' },
    { name: '排行榜记录数', value: overview.value.rankingCount, owner: '看板分析服务' },
  ];
});

async function loadDashboard() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    overview.value = await fetchDashboardOverview(periodCode.value);
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '销售管理总控中心加载失败');
  } finally {
    loading.value = false;
  }
}

function formatNumber(value?: number) {
  return Number(value || 0).toLocaleString('zh-CN');
}

onMounted(() => {
  void loadDashboard();
});
</script>

<template>
  <div class="page-shell">
    <div class="dashboard-grid">
      <MetricCard title="总销售目标" :value="formatNumber(overview?.totalTargetValue)" :icon="Aim" />
      <MetricCard title="实际完成" :value="formatNumber(overview?.totalActualValue)" tone="success" :icon="DataAnalysis" />
      <MetricCard title="目标达成率" :value="overview?.targetAchievementRate || 0" suffix="%" tone="warning" :icon="OfficeBuilding" />
      <MetricCard title="待处理过程项" :value="(overview?.pendingPlanCount || 0) + (overview?.pendingResultCount || 0)" suffix="项" tone="danger" :icon="WarningFilled" />
    </div>

    <section class="content-panel">
      <div class="panel-heading">
        <div>
          <h2 class="section-title">集团经营总览</h2>
          <p class="section-subtitle">周期 {{ periodCode }}，按当前账号数据权限聚合目标、过程、评分和排行榜。</p>
        </div>
        <div class="toolbar-actions">
          <el-input v-model="periodCode" clearable placeholder="周期，如 2026-06" />
          <el-button :icon="Refresh" :loading="loading" @click="loadDashboard">刷新</el-button>
        </div>
      </div>
      <AppState
        v-if="errorMessage"
        :type="errorStatus === 403 ? 'forbidden' : 'error'"
        :description="errorMessage"
        @retry="loadDashboard"
      />
      <AppState v-else-if="!loading && overviewRows.length === 0" type="empty" title="暂无经营总览数据" />
      <el-table v-else v-loading="loading" :data="overviewRows" stripe>
        <el-table-column prop="name" label="指标" />
        <el-table-column prop="value" label="当前值" />
        <el-table-column prop="owner" label="来源服务" />
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.panel-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.toolbar-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.toolbar-actions .el-input {
  width: 180px;
}
</style>
