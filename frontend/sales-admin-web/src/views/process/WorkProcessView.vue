<script setup lang="ts">
import { Check, Close, Plus, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { computed, onMounted, reactive, ref } from 'vue';

import {
  approveWorkPlan,
  auditWorkResult,
  fetchMyWorkPlans,
  fetchMyWorkResults,
  fetchPendingPlans,
  fetchPendingResults,
  saveWorkPlan,
  saveWorkResult,
} from '@/api/process';
import { getErrorMessage, getHttpStatus } from '@/api/http';
import AppState from '@/components/AppState.vue';
import { useAuthStore } from '@/stores/auth';
import type { WorkPlan, WorkResult } from '@/types/api';

const authStore = useAuthStore();
const loading = ref(false);
const submittingPlan = ref(false);
const submittingResult = ref(false);
const myPlans = ref<WorkPlan[]>([]);
const pendingPlans = ref<WorkPlan[]>([]);
const myResults = ref<WorkResult[]>([]);
const pendingResults = ref<WorkResult[]>([]);
const errorMessage = ref('');
const errorStatus = ref<number>();
const today = new Date().toISOString().slice(0, 10);

const planForm = reactive({
  planDate: today,
  workType: '客户拜访',
  planContent: '',
});
const resultForm = reactive({
  planId: undefined as number | undefined,
  resultDate: today,
  actualContent: '',
});

const currentUserId = computed(() => authStore.currentUser?.id || authStore.currentUser?.userId || 0);
const currentEmployeeNo = computed(() => authStore.currentUser?.employeeNo || '');
const canSavePlan = computed(() => authStore.hasPermission('btn:work-plan:create'));
const canApprovePlan = computed(() => authStore.hasPermission('btn:work-plan:approve'));
const canSaveResult = computed(() => authStore.hasPermission('btn:work-result:create'));
const canAuditResult = computed(() => authStore.hasPermission('btn:work-result:audit'));

async function loadAll() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    const [plans, planApprovals, results, resultApprovals] = await Promise.all([
      fetchMyWorkPlans(),
      fetchPendingPlans(),
      fetchMyWorkResults(),
      fetchPendingResults(),
    ]);
    myPlans.value = plans;
    pendingPlans.value = planApprovals;
    myResults.value = results;
    pendingResults.value = resultApprovals;
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '工作过程加载失败');
  } finally {
    loading.value = false;
  }
}

async function submitPlan() {
  if (!planForm.planContent.trim()) {
    ElMessage.warning('请填写计划内容');
    return;
  }
  submittingPlan.value = true;
  try {
    await saveWorkPlan({
      planNo: `WP${Date.now()}`,
      userId: currentUserId.value,
      employeeNo: currentEmployeeNo.value,
      divisionId: authStore.currentUser?.divisionId || 0,
      officeId: authStore.currentUser?.officeId || 0,
      planDate: planForm.planDate,
      workType: planForm.workType,
      planContent: planForm.planContent.trim(),
      planStatus: 1,
    });
    planForm.planContent = '';
    ElMessage.success('计划已提交');
    await loadAll();
  } finally {
    submittingPlan.value = false;
  }
}

async function submitResult() {
  if (!resultForm.planId) {
    ElMessage.warning('请选择已审核计划');
    return;
  }
  if (!resultForm.actualContent.trim()) {
    ElMessage.warning('请填写工作结果');
    return;
  }
  submittingResult.value = true;
  try {
    await saveWorkResult({
      resultNo: `WR${Date.now()}`,
      planId: resultForm.planId,
      userId: currentUserId.value,
      employeeNo: currentEmployeeNo.value,
      divisionId: authStore.currentUser?.divisionId || 0,
      officeId: authStore.currentUser?.officeId || 0,
      resultDate: resultForm.resultDate,
      actualContent: resultForm.actualContent.trim(),
      completionStatus: 1,
      auditStatus: 0,
    });
    resultForm.actualContent = '';
    ElMessage.success('结果已提交');
    await loadAll();
  } finally {
    submittingResult.value = false;
  }
}

async function approvePlan(row: WorkPlan, approveResult: number) {
  const rejectReason =
    approveResult === 2
      ? await ElMessageBox.prompt('请输入驳回原因', '驳回计划', {
          inputPattern: /.+/,
          inputErrorMessage: '驳回原因不能为空',
        }).then((result) => result.value)
      : undefined;
  await approveWorkPlan(row.id, approveResult, rejectReason);
  ElMessage.success(approveResult === 1 ? '计划已通过' : '计划已驳回');
  await loadAll();
}

async function auditResult(row: WorkResult, auditResult: number) {
  const auditRemark =
    auditResult === 2
      ? await ElMessageBox.prompt('请输入驳回原因', '驳回结果', {
          inputPattern: /.+/,
          inputErrorMessage: '驳回原因不能为空',
        }).then((result) => result.value)
      : '结果审核通过';
  await auditWorkResult(row.id, auditResult, auditRemark);
  ElMessage.success(auditResult === 1 ? '结果已通过' : '结果已驳回');
  await loadAll();
}

function planStatusText(status?: string) {
  return (
    {
      DRAFT: '草稿',
      PENDING: '待审核',
      APPROVED: '已通过',
      REJECTED: '已驳回',
      CHANGED: '已变更',
      CANCELLED: '已取消',
    }[status || ''] || status || '-'
  );
}

function auditStatusText(status?: string) {
  return (
    {
      PENDING: '待审核',
      APPROVED: '已通过',
      REJECTED: '已驳回',
      ABNORMAL: '异常',
    }[status || ''] || status || '-'
  );
}

onMounted(() => {
  void loadAll();
});
</script>

<template>
  <div class="page-shell">
    <section class="page-toolbar">
      <div>
        <h2 class="section-title">工作过程</h2>
        <p class="section-subtitle">真实联调工作计划提交、计划审核、结果提交、结果审核。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
    </section>

    <section v-if="errorMessage" class="content-panel">
      <AppState
        :type="errorStatus === 403 ? 'forbidden' : 'error'"
        :description="errorMessage"
        @retry="loadAll"
      />
    </section>

    <section class="content-panel process-grid">
      <el-form label-position="top" class="inline-form">
        <h3>提交计划</h3>
        <el-form-item label="计划日期">
          <el-date-picker v-model="planForm.planDate" value-format="YYYY-MM-DD" type="date" />
        </el-form-item>
        <el-form-item label="工作类型">
          <el-select v-model="planForm.workType">
            <el-option label="客户拜访" value="客户拜访" />
            <el-option label="经销商开发" value="经销商开发" />
            <el-option label="终端开发" value="终端开发" />
            <el-option label="活动执行" value="活动执行" />
          </el-select>
        </el-form-item>
        <el-form-item label="计划内容">
          <el-input v-model="planForm.planContent" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
        <el-button v-if="canSavePlan" type="primary" :icon="Plus" :loading="submittingPlan" @click="submitPlan">提交计划</el-button>
        <el-alert v-else type="warning" title="当前账号无提交计划权限" :closable="false" show-icon />
      </el-form>

      <el-form label-position="top" class="inline-form">
        <h3>提交结果</h3>
        <el-form-item label="关联已通过计划">
          <el-select v-model="resultForm.planId" filterable placeholder="选择计划 ID">
            <el-option
              v-for="plan in myPlans.filter((item) => item.planStatus === 'APPROVED')"
              :key="plan.id"
              :label="`${plan.id} · ${plan.planDate} · ${plan.planContent}`"
              :value="plan.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="结果日期">
          <el-date-picker v-model="resultForm.resultDate" value-format="YYYY-MM-DD" type="date" />
        </el-form-item>
        <el-form-item label="实际工作内容">
          <el-input v-model="resultForm.actualContent" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
        <el-button v-if="canSaveResult" type="primary" :icon="Plus" :loading="submittingResult" @click="submitResult">提交结果</el-button>
        <el-alert v-else type="warning" title="当前账号无提交结果权限" :closable="false" show-icon />
      </el-form>
    </section>

    <section class="content-panel">
      <h3>待审核计划</h3>
      <AppState v-if="!loading && pendingPlans.length === 0" type="empty" title="暂无待审核计划" />
      <el-table v-else v-loading="loading" :data="pendingPlans" empty-text="暂无待审核计划" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="planDate" label="计划日期" width="120" />
        <el-table-column prop="workType" label="类型" width="120" />
        <el-table-column prop="planContent" label="计划内容" min-width="260" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" :icon="Check" :disabled="!canApprovePlan" @click="approvePlan(row, 1)">通过</el-button>
            <el-button size="small" type="danger" :icon="Close" :disabled="!canApprovePlan" @click="approvePlan(row, 2)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="content-panel">
      <h3>待审核结果</h3>
      <AppState v-if="!loading && pendingResults.length === 0" type="empty" title="暂无待审核结果" />
      <el-table v-else v-loading="loading" :data="pendingResults" empty-text="暂无待审核结果" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="planId" label="计划ID" width="90" />
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="resultDate" label="结果日期" width="120" />
        <el-table-column prop="resultContent" label="结果内容" min-width="260" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" :icon="Check" :disabled="!canAuditResult" @click="auditResult(row, 1)">通过</el-button>
            <el-button size="small" type="danger" :icon="Close" :disabled="!canAuditResult" @click="auditResult(row, 2)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="content-panel">
      <h3>我的计划与结果</h3>
      <el-tabs>
        <el-tab-pane label="我的计划">
          <el-table v-loading="loading" :data="myPlans" empty-text="暂无计划" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="planDate" label="日期" width="120" />
            <el-table-column prop="workType" label="类型" width="120" />
            <el-table-column prop="planContent" label="内容" min-width="260" show-overflow-tooltip />
            <el-table-column label="状态" width="120">
              <template #default="{ row }">{{ planStatusText(row.planStatus) }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="我的结果">
          <el-table v-loading="loading" :data="myResults" empty-text="暂无结果" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="planId" label="计划ID" width="90" />
            <el-table-column prop="resultDate" label="日期" width="120" />
            <el-table-column prop="resultContent" label="内容" min-width="260" show-overflow-tooltip />
            <el-table-column label="状态" width="120">
              <template #default="{ row }">{{ auditStatusText(row.auditStatus) }}</template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<style scoped>
.process-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.inline-form {
  min-width: 0;
}

.inline-form h3,
.content-panel h3 {
  margin: 0 0 14px;
  font-size: 16px;
}
</style>
