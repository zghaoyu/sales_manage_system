<script setup lang="ts">
import { Refresh } from '@element-plus/icons-vue';
import { computed, onMounted, ref } from 'vue';

import {
  fetchDivisionDirectorDashboard,
  fetchDivisionOfficeRanking,
  type DivisionDirectorDashboard,
  type DivisionOfficeRanking,
} from '@/api/divisionDirector';
import { getErrorMessage, getHttpStatus } from '@/api/http';
import AppState from '@/components/AppState.vue';

const loading = ref(false);
const errorMessage = ref('');
const errorStatus = ref<number>();
const dashboard = ref<DivisionDirectorDashboard>({
  divisionId: 0,
  targetCount: 0,
  processCount: 0,
  pendingPlanCount: 0,
  pendingResultCount: 0,
  avgTargetRate: 0,
});
const officeRanking = ref<DivisionOfficeRanking[]>([]);

const avgRate = computed(() => Number(dashboard.value.avgTargetRate || 0).toFixed(2));

async function loadData() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    const [summary, offices] = await Promise.all([
      fetchDivisionDirectorDashboard(),
      fetchDivisionOfficeRanking(),
    ]);
    dashboard.value = summary;
    officeRanking.value = offices;
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '事业部总监数据加载失败');
  } finally {
    loading.value = false;
  }
}

onMounted(() => {
  void loadData();
});
</script>

<template>
  <div class="page-shell">
    <section class="page-toolbar">
      <div>
        <h2 class="section-title">事业部总监驾驶舱</h2>
        <p class="section-subtitle">按当前 JWT 数据权限读取事业部总览和办事处目标明细。</p>
      </div>
      <div class="toolbar-actions">
        <el-button :icon="Refresh" :loading="loading" @click="loadData">刷新</el-button>
      </div>
    </section>

    <section v-if="errorMessage" class="content-panel">
      <AppState :type="errorStatus === 403 ? 'forbidden' : 'error'" :description="errorMessage" @retry="loadData" />
    </section>

    <section class="content-panel metric-grid">
      <el-statistic title="事业部ID" :value="dashboard.divisionId" />
      <el-statistic title="目标数" :value="dashboard.targetCount" />
      <el-statistic title="过程记录" :value="dashboard.processCount" />
      <el-statistic title="待审计划" :value="dashboard.pendingPlanCount" />
      <el-statistic title="待审结果" :value="dashboard.pendingResultCount" />
      <el-statistic title="平均达成率" :value="Number(avgRate)" suffix="%" />
    </section>

    <section class="content-panel">
      <h3>办事处目标达成明细</h3>
      <AppState v-if="!loading && officeRanking.length === 0" type="empty" title="暂无办事处目标明细" />
      <el-table v-else v-loading="loading" :data="officeRanking" stripe>
        <el-table-column prop="officeName" label="办事处" min-width="180" />
        <el-table-column prop="targetCount" label="目标数" width="120" />
        <el-table-column prop="achievementRate" label="达成率" width="120" />
        <el-table-column prop="pendingPlanCount" label="待审计划" width="120" />
        <el-table-column prop="pendingResultCount" label="待审结果" width="120" />
      </el-table>
    </section>

    <section class="content-panel">
      <el-alert
        type="info"
        title="目标、过程和下级数据均按事业部权限读取"
        description="本阶段总监端只读为主，目标调整审批确认将接入工作流任务。"
        show-icon
        :closable="false"
      />
    </section>
  </div>
</template>

<style scoped>
.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.period-input {
  width: 160px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 12px;
}

.metric-grid :deep(.el-statistic) {
  min-height: 86px;
  padding: 14px;
  background: #f8faff;
  border: 1px solid var(--xj-border);
  border-radius: 8px;
}

@media (max-width: 1180px) {
  .metric-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}
</style>
