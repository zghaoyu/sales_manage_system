<script setup lang="ts">
import { Refresh } from '@element-plus/icons-vue';
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

import { fetchFeishuMessageRecords } from '@/api/feishu';
import { getErrorMessage, getHttpStatus } from '@/api/http';
import { fetchPendingPlans, fetchPendingResults } from '@/api/process';
import { fetchOrgUsers } from '@/api/system';
import { fetchMonthlyTargets } from '@/api/target';
import { fetchMarketingDashboard, type MarketingDashboard } from '@/api/divisionDirector';
import AppState from '@/components/AppState.vue';
import type { MonthlyTarget, OrgUser, WorkPlan, WorkResult } from '@/types/api';

const route = useRoute();
const loading = ref(false);
const errorMessage = ref('');
const errorStatus = ref<number>();
const targets = ref<MonthlyTarget[]>([]);
const pendingPlans = ref<WorkPlan[]>([]);
const pendingResults = ref<WorkResult[]>([]);
const users = ref<OrgUser[]>([]);
const messages = ref<unknown[]>([]);
const dashboard = ref<MarketingDashboard | null>(null);

const today = new Date().toISOString().slice(0, 10);
const periodCode = ref(`${today.slice(0, 4)}-W${weekOfYear(new Date())}`);
const routeName = computed(() => String(route.name || ''));
const title = computed(() => String(route.meta.title || '营销管理部'));
const isMessageRoute = computed(() => routeName.value.includes('messages'));
const isExplicitMockRoute = computed(() => String(route.meta.coverageStatus || '') === 'EXPLICIT_MOCK');
const isPendingBackendRoute = computed(() => String(route.meta.coverageStatus || '') === 'PENDING_API');

const targetTotal = computed(() => targets.value.reduce((sum, item) => sum + Number(item.targetValue || 0), 0));
const actualTotal = computed(() => targets.value.reduce((sum, item) => sum + Number(item.actualValue || 0), 0));
const achievementRate = computed(() => {
  if (dashboard.value) {
    return Number(dashboard.value.avgTargetRate || 0);
  }
  return targetTotal.value > 0 ? Number(((actualTotal.value / targetTotal.value) * 100).toFixed(2)) : 0;
});
const metricTargetCount = computed(() => dashboard.value?.targetCount ?? targets.value.length);
const metricProcessCount = computed(() => dashboard.value?.processCount ?? (pendingPlans.value.length + pendingResults.value.length));
const metricPendingPlanCount = computed(() => dashboard.value?.pendingPlanCount ?? pendingPlans.value.length);
const metricPendingResultCount = computed(() => dashboard.value?.pendingResultCount ?? pendingResults.value.length);

async function loadData() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    const [dashboardData, targetRows, planRows, resultRows, userRows, messageRows] = await Promise.all([
      fetchMarketingDashboard().catch((): MarketingDashboard | null => null),
      fetchMonthlyTargets({ periodCode: periodCode.value, pageNo: 1, pageSize: 100 }).catch((): MonthlyTarget[] => []),
      fetchPendingPlans().catch((): WorkPlan[] => []),
      fetchPendingResults().catch((): WorkResult[] => []),
      fetchOrgUsers().catch((): OrgUser[] => []),
      isMessageRoute.value ? fetchFeishuMessageRecords().catch((): unknown[] => []) : Promise.resolve([]),
    ]);
    dashboard.value = dashboardData;
    targets.value = targetRows;
    pendingPlans.value = planRows;
    pendingResults.value = resultRows;
    users.value = userRows;
    messages.value = messageRows;
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '营销管理部页面加载失败');
  } finally {
    loading.value = false;
  }
}

function weekOfYear(date: Date) {
  const firstDay = new Date(date.getFullYear(), 0, 1);
  const passedDays = Math.floor((date.getTime() - firstDay.getTime()) / 86400000);
  return String(Math.ceil((passedDays + firstDay.getDay() + 1) / 7)).padStart(2, '0');
}

onMounted(() => {
  void loadData();
});

watch(
  () => route.fullPath,
  () => {
    void loadData();
  },
);
</script>

<template>
  <div class="page-shell">
    <section class="page-toolbar">
      <div>
        <h2 class="section-title">{{ title }}</h2>
        <p class="section-subtitle">营销管理部 PC 页面已接入真实目标、过程、组织和飞书消息接口。</p>
      </div>
      <div class="toolbar-actions">
        <el-input v-model="periodCode" class="period-input" placeholder="周期，如 2026-W25" />
        <el-button :icon="Refresh" :loading="loading" @click="loadData">刷新</el-button>
      </div>
    </section>

    <section v-if="errorMessage" class="content-panel">
      <AppState :type="errorStatus === 403 ? 'forbidden' : 'error'" :description="errorMessage" @retry="loadData" />
    </section>

    <section class="content-panel metric-grid">
      <el-statistic title="月度目标数" :value="metricTargetCount" />
      <el-statistic title="目标达成率" :value="achievementRate" suffix="%" />
      <el-statistic title="过程记录" :value="metricProcessCount" />
      <el-statistic title="待审计划" :value="metricPendingPlanCount" />
      <el-statistic title="待审结果" :value="metricPendingResultCount" />
      <el-statistic title="组织用户" :value="users.length" />
      <el-statistic title="消息记录" :value="messages.length" />
    </section>

    <section v-if="isPendingBackendRoute || isExplicitMockRoute" class="content-panel">
      <el-alert
        :type="isExplicitMockRoute ? 'warning' : 'info'"
        :title="isExplicitMockRoute ? '该路由当前为显式 Mock/待真实能力联调' : '该业务域后端专用接口待补齐'"
        description="页面不会展示无标识假数据；下方仅展示当前已接入的真实主链路数据。"
        show-icon
        :closable="false"
      />
    </section>

    <section v-if="isMessageRoute" class="content-panel">
      <h3>飞书消息记录</h3>
      <AppState v-if="!loading && messages.length === 0" type="empty" title="暂无消息审计记录" />
      <el-table v-else v-loading="loading" :data="messages" stripe>
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="sendStatus" label="状态" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
    </section>

    <template v-else>
      <section class="content-panel">
        <h3>目标监督</h3>
        <AppState v-if="!loading && targets.length === 0" type="empty" title="暂无目标数据" />
        <el-table v-else v-loading="loading" :data="targets" stripe>
          <el-table-column prop="periodCode" label="周期" width="120" />
          <el-table-column prop="ownerName" label="负责人" width="140" />
          <el-table-column prop="indicatorName" label="指标" min-width="180" />
          <el-table-column prop="targetValue" label="目标" width="120" />
          <el-table-column prop="actualValue" label="完成" width="120" />
          <el-table-column prop="achievementRate" label="达成率" width="120" />
          <el-table-column prop="auditStatus" label="状态" width="120" />
        </el-table>
      </section>

      <section class="content-panel two-panels">
        <div>
          <h3>待审计划</h3>
          <AppState v-if="!loading && pendingPlans.length === 0" type="empty" title="暂无待审计划" />
          <el-table v-else v-loading="loading" :data="pendingPlans" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="employeeNo" label="工号" width="120" />
            <el-table-column prop="planDate" label="日期" width="120" />
            <el-table-column prop="planContent" label="内容" min-width="220" show-overflow-tooltip />
          </el-table>
        </div>
        <div>
          <h3>待审结果</h3>
          <AppState v-if="!loading && pendingResults.length === 0" type="empty" title="暂无待审结果" />
          <el-table v-else v-loading="loading" :data="pendingResults" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="employeeNo" label="工号" width="120" />
            <el-table-column prop="resultDate" label="日期" width="120" />
            <el-table-column prop="resultContent" label="内容" min-width="220" show-overflow-tooltip />
          </el-table>
        </div>
      </section>
    </template>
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

.two-panels {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

@media (max-width: 1180px) {
  .metric-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .two-panels {
    grid-template-columns: 1fr;
  }
}
</style>
