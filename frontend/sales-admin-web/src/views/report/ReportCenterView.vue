<script setup lang="ts">
import { Refresh, Select } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

import { fetchMyDailyReports, fetchMyWeeklyReports, saveDailyReport } from '@/api/process';
import { getErrorMessage, getHttpStatus } from '@/api/http';
import AppState from '@/components/AppState.vue';
import { useAuthStore } from '@/stores/auth';
import type { DailyReport, WeeklyReport } from '@/types/api';

const route = useRoute();
const authStore = useAuthStore();
const loading = ref(false);
const savingDaily = ref(false);
const dailyRows = ref<DailyReport[]>([]);
const weeklyRows = ref<WeeklyReport[]>([]);
const errorMessage = ref('');
const errorStatus = ref<number>();
const today = new Date().toISOString().slice(0, 10);

const activeTab = computed(() => (route.path.includes('/weekly') ? 'weekly' : 'daily'));
const pageTitle = computed(() => (activeTab.value === 'weekly' ? '周报' : '日报'));
const canSaveDaily = computed(() => authStore.hasPermission('btn:daily-report:save'));
const currentUserId = computed(() => authStore.currentUser?.id || authStore.currentUser?.userId || 0);
const currentEmployeeNo = computed(() => authStore.currentUser?.employeeNo || '');

const dailyForm = reactive({
  reportDate: today,
  workSummary: '',
});

async function loadReports() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    if (activeTab.value === 'weekly') {
      weeklyRows.value = await fetchMyWeeklyReports();
    } else {
      dailyRows.value = await fetchMyDailyReports();
    }
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, `${pageTitle.value}加载失败`);
  } finally {
    loading.value = false;
  }
}

async function handleSaveDaily() {
  if (!dailyForm.workSummary.trim()) {
    ElMessage.warning('请填写日报内容');
    return;
  }
  savingDaily.value = true;
  try {
    await saveDailyReport({
      reportNo: `DR${Date.now()}`,
      userId: currentUserId.value,
      employeeNo: currentEmployeeNo.value,
      divisionId: authStore.currentUser?.divisionId || 0,
      officeId: authStore.currentUser?.officeId || 0,
      reportDate: dailyForm.reportDate,
      workSummary: dailyForm.workSummary.trim(),
      reportStatus: 1,
    });
    dailyForm.workSummary = '';
    ElMessage.success('日报已保存');
    await loadReports();
  } finally {
    savingDaily.value = false;
  }
}

function reportStatusText(status?: string) {
  return (
    {
      DRAFT: '草稿',
      PENDING: '待审核',
      APPROVED: '已通过',
      REJECTED: '已驳回',
      SUPPLEMENT: '补交',
      SUBMITTED: '已提交',
      COMMENTED: '已点评',
    }[status || ''] || status || '-'
  );
}

watch(
  () => route.path,
  () => {
    void loadReports();
  },
);

onMounted(() => {
  void loadReports();
});
</script>

<template>
  <div class="page-shell">
    <section class="page-toolbar">
      <div>
        <h2 class="section-title">{{ pageTitle }}</h2>
        <p class="section-subtitle">按当前账号数据权限读取过程服务中的结构化报告。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadReports">刷新</el-button>
    </section>

    <section v-if="activeTab === 'daily' && canSaveDaily" class="content-panel">
      <el-form label-position="top" class="daily-form">
        <el-form-item label="日报日期">
          <el-date-picker v-model="dailyForm.reportDate" value-format="YYYY-MM-DD" type="date" />
        </el-form-item>
        <el-form-item label="日报内容">
          <el-input v-model="dailyForm.workSummary" type="textarea" :rows="3" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-button type="primary" :icon="Select" :loading="savingDaily" @click="handleSaveDaily">保存日报</el-button>
      </el-form>
    </section>

    <section class="content-panel">
      <AppState
        v-if="errorMessage"
        :type="errorStatus === 403 ? 'forbidden' : 'error'"
        :description="errorMessage"
        @retry="loadReports"
      />

      <template v-else-if="activeTab === 'daily'">
        <AppState v-if="!loading && dailyRows.length === 0" type="empty" title="暂无日报" />
        <el-table v-else v-loading="loading" :data="dailyRows" stripe>
          <el-table-column prop="reportNo" label="日报编号" min-width="160" />
          <el-table-column prop="reportDate" label="日期" width="130" />
          <el-table-column prop="summary" label="工作总结" min-width="260" show-overflow-tooltip />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">{{ reportStatusText(row.reportStatus) }}</template>
          </el-table-column>
        </el-table>
      </template>

      <template v-else>
        <AppState v-if="!loading && weeklyRows.length === 0" type="empty" title="暂无周报" />
        <el-table v-else v-loading="loading" :data="weeklyRows" stripe>
          <el-table-column prop="reportNo" label="周报编号" min-width="160" />
          <el-table-column prop="periodCode" label="周期" width="130" />
          <el-table-column prop="weekStartDate" label="开始日期" width="130" />
          <el-table-column prop="weekEndDate" label="结束日期" width="130" />
          <el-table-column prop="workSummary" label="本周总结" min-width="260" show-overflow-tooltip />
          <el-table-column label="状态" width="120">
            <template #default="{ row }">{{ reportStatusText(row.reportStatus) }}</template>
          </el-table-column>
        </el-table>
      </template>
    </section>
  </div>
</template>

<style scoped>
.daily-form {
  max-width: 720px;
}
</style>
