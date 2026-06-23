<script setup lang="ts">
import { Check, Refresh, Star } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

import {
  createEvaluation,
  fetchMyEvaluations,
  fetchMyScores,
  fetchPointDetails,
  fetchPointSummary,
  submitScore,
} from '@/api/evaluation';
import { getErrorMessage, getHttpStatus } from '@/api/http';
import { fetchRanking, fetchTeamRanking, refreshRanking } from '@/api/ranking';
import AppState from '@/components/AppState.vue';
import { useAuthStore } from '@/stores/auth';
import type { Evaluation, PointDetail, PointSummary, Ranking, Score } from '@/types/api';

const authStore = useAuthStore();
const route = useRoute();
const loading = ref(false);
const submittingEvaluation = ref(false);
const submittingScore = ref(false);
const refreshingRanking = ref(false);
const evaluations = ref<Evaluation[]>([]);
const scores = ref<Score[]>([]);
const pointSummary = ref<PointSummary>({});
const pointDetails = ref<PointDetail[]>([]);
const rankings = ref<Ranking[]>([]);
const errorMessage = ref('');
const errorStatus = ref<number>();
const activeTab = ref('evaluations');
const today = new Date().toISOString().slice(0, 10);
const defaultPeriod = `${today.slice(0, 4)}-W${weekOfYear(new Date())}`;

const evaluationForm = reactive({
  resultId: undefined as number | undefined,
  planId: undefined as number | undefined,
  evaluatedUserId: undefined as number | undefined,
  evaluationDate: today,
  advantage: '',
  problem: '',
  suggestion: '',
  tomorrowRequirement: '',
  evaluationContent: '',
});

const scoreForm = reactive({
  userId: undefined as number | undefined,
  periodCode: defaultPeriod,
  planScore: 0,
  resultScore: 0,
  targetScore: 0,
  projectScore: 0,
  attitudeScore: 0,
  collaborationScore: 0,
  managerAdjustScore: 0,
  scoreComment: '',
});

const canCreateEvaluation = computed(() => authStore.hasPermission('btn:evaluation:create'));
const canSubmitScore = computed(() => authStore.hasPermission('btn:evaluation:score-submit'));
const canRefreshRanking = computed(() => authStore.hasPermission('btn:evaluation:ranking-refresh'));

const finalScore = computed(() => {
  const total =
    (Number(scoreForm.planScore) +
      Number(scoreForm.resultScore) +
      Number(scoreForm.targetScore) +
      Number(scoreForm.projectScore) +
      Number(scoreForm.attitudeScore) +
      Number(scoreForm.collaborationScore)) /
    6;
  return Number((total + Number(scoreForm.managerAdjustScore || 0)).toFixed(2));
});

async function loadAll() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    const [evaluationRows, scoreRows, summary, details, rankingRows] = await Promise.all([
      fetchMyEvaluations(),
      fetchMyScores(),
      fetchPointSummary(),
      fetchPointDetails(),
      fetchRanking(scoreForm.periodCode).catch(() => fetchTeamRanking(scoreForm.periodCode)),
    ]);
    evaluations.value = evaluationRows;
    scores.value = scoreRows;
    pointSummary.value = summary || {};
    pointDetails.value = details;
    rankings.value = rankingRows;
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '评价评分加载失败');
  } finally {
    loading.value = false;
  }
}

async function handleCreateEvaluation() {
  if (!evaluationForm.resultId || !evaluationForm.planId || !evaluationForm.evaluatedUserId) {
    ElMessage.warning('请填写结果ID、计划ID和被评价人ID');
    return;
  }
  submittingEvaluation.value = true;
  try {
    await createEvaluation({
      resultId: evaluationForm.resultId,
      planId: evaluationForm.planId,
      evaluatedUserId: evaluationForm.evaluatedUserId,
      evaluatorUserId: authStore.currentUser?.id || authStore.currentUser?.userId || 0,
      evaluationDate: evaluationForm.evaluationDate,
      advantage: evaluationForm.advantage,
      problem: evaluationForm.problem,
      suggestion: evaluationForm.suggestion,
      tomorrowRequirement: evaluationForm.tomorrowRequirement,
      evaluationContent: evaluationForm.evaluationContent,
      aiGenerated: 0,
    });
    ElMessage.success('评价已创建');
    await loadAll();
  } finally {
    submittingEvaluation.value = false;
  }
}

async function handleSubmitScore() {
  if (!scoreForm.userId || !scoreForm.periodCode.trim()) {
    ElMessage.warning('请填写被评分人ID和周期');
    return;
  }
  submittingScore.value = true;
  try {
    await submitScore({
      scorePeriod: 1,
      periodCode: scoreForm.periodCode.trim(),
      userId: scoreForm.userId,
      evaluatorUserId: authStore.currentUser?.id || authStore.currentUser?.userId || 0,
      planScore: scoreForm.planScore,
      resultScore: scoreForm.resultScore,
      targetScore: scoreForm.targetScore,
      projectScore: scoreForm.projectScore,
      attitudeScore: scoreForm.attitudeScore,
      collaborationScore: scoreForm.collaborationScore,
      totalScore: finalScore.value - Number(scoreForm.managerAdjustScore || 0),
      managerAdjustScore: scoreForm.managerAdjustScore,
      finalScore: finalScore.value,
      scoreComment: scoreForm.scoreComment,
    });
    ElMessage.success('评分已提交，积分已按后端规则生成');
    await handleRefreshRanking();
    await loadAll();
  } finally {
    submittingScore.value = false;
  }
}

async function handleRefreshRanking() {
  if (!scoreForm.periodCode.trim()) {
    ElMessage.warning('请填写排行榜周期');
    return;
  }
  refreshingRanking.value = true;
  try {
    const result = await refreshRanking(scoreForm.periodCode.trim());
    rankings.value = await fetchTeamRanking(scoreForm.periodCode.trim()).catch(() => fetchRanking(scoreForm.periodCode.trim()));
    ElMessage.success(`排行榜已刷新 ${result.refreshedCount} 条`);
  } finally {
    refreshingRanking.value = false;
  }
}

function weekOfYear(date: Date) {
  const firstDay = new Date(date.getFullYear(), 0, 1);
  const passedDays = Math.floor((date.getTime() - firstDay.getTime()) / 86400000);
  return String(Math.ceil((passedDays + firstDay.getDay() + 1) / 7)).padStart(2, '0');
}

function syncActiveTab(path: string) {
  if (path.includes('/scores')) {
    activeTab.value = 'scores';
    return;
  }
  if (path.includes('/points')) {
    activeTab.value = 'points';
    return;
  }
  if (path.includes('/ranking') || path === '/ranking') {
    activeTab.value = 'ranking';
    return;
  }
  activeTab.value = 'evaluations';
}

onMounted(() => {
  syncActiveTab(route.path);
  void loadAll();
});

watch(
  () => route.path,
  (path) => {
    syncActiveTab(path);
  },
);
</script>

<template>
  <div class="page-shell">
    <section class="page-toolbar">
      <div>
        <h2 class="section-title">评价评分</h2>
        <p class="section-subtitle">真实联调评价、评分、积分、排行榜刷新与查询。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
    </section>

    <section class="content-panel score-summary">
      <el-statistic title="当前积分" :value="pointSummary.totalPoints || 0" />
      <el-statistic title="获得积分" :value="pointSummary.earnedPoints || 0" />
      <el-statistic title="积分明细数" :value="pointSummary.detailCount || 0" />
      <el-statistic title="最终评分预览" :value="finalScore" suffix="分" />
    </section>

    <section v-if="errorMessage" class="content-panel">
      <AppState
        :type="errorStatus === 403 ? 'forbidden' : 'error'"
        :description="errorMessage"
        @retry="loadAll"
      />
    </section>

    <section class="content-panel form-grid">
      <el-form label-position="top">
        <h3>创建评价</h3>
        <div class="three-columns">
          <el-form-item label="结果ID">
            <el-input-number v-model="evaluationForm.resultId" :min="1" />
          </el-form-item>
          <el-form-item label="计划ID">
            <el-input-number v-model="evaluationForm.planId" :min="1" />
          </el-form-item>
          <el-form-item label="被评价人ID">
            <el-input-number v-model="evaluationForm.evaluatedUserId" :min="1" />
          </el-form-item>
        </div>
        <el-form-item label="评价日期">
          <el-date-picker v-model="evaluationForm.evaluationDate" value-format="YYYY-MM-DD" type="date" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="evaluationForm.evaluationContent" type="textarea" :rows="3" />
        </el-form-item>
        <div class="two-columns">
          <el-form-item label="优势">
            <el-input v-model="evaluationForm.advantage" />
          </el-form-item>
          <el-form-item label="问题">
            <el-input v-model="evaluationForm.problem" />
          </el-form-item>
          <el-form-item label="建议">
            <el-input v-model="evaluationForm.suggestion" />
          </el-form-item>
          <el-form-item label="明日要求">
            <el-input v-model="evaluationForm.tomorrowRequirement" />
          </el-form-item>
        </div>
        <el-button v-if="canCreateEvaluation" type="primary" :icon="Check" :loading="submittingEvaluation" @click="handleCreateEvaluation">
          提交评价
        </el-button>
        <el-alert v-else type="warning" title="当前账号无提交评价权限" :closable="false" show-icon />
      </el-form>

      <el-form label-position="top">
        <h3>提交评分并生成积分</h3>
        <div class="two-columns">
          <el-form-item label="被评分人ID">
            <el-input-number v-model="scoreForm.userId" :min="1" />
          </el-form-item>
          <el-form-item label="周期">
            <el-input v-model="scoreForm.periodCode" />
          </el-form-item>
          <el-form-item label="计划得分">
            <el-input-number v-model="scoreForm.planScore" :min="0" :max="100" />
          </el-form-item>
          <el-form-item label="结果得分">
            <el-input-number v-model="scoreForm.resultScore" :min="0" :max="100" />
          </el-form-item>
          <el-form-item label="目标得分">
            <el-input-number v-model="scoreForm.targetScore" :min="0" :max="100" />
          </el-form-item>
          <el-form-item label="项目得分">
            <el-input-number v-model="scoreForm.projectScore" :min="0" :max="100" />
          </el-form-item>
          <el-form-item label="态度得分">
            <el-input-number v-model="scoreForm.attitudeScore" :min="0" :max="100" />
          </el-form-item>
          <el-form-item label="协同得分">
            <el-input-number v-model="scoreForm.collaborationScore" :min="0" :max="100" />
          </el-form-item>
        </div>
        <el-form-item label="评分说明">
          <el-input v-model="scoreForm.scoreComment" type="textarea" :rows="3" />
        </el-form-item>
        <el-button v-if="canSubmitScore" type="primary" :icon="Star" :loading="submittingScore" @click="handleSubmitScore">
          提交评分
        </el-button>
        <el-button :loading="refreshingRanking" :disabled="!canRefreshRanking" @click="handleRefreshRanking">刷新排行榜</el-button>
      </el-form>
    </section>

    <section class="content-panel">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="我的评价" name="evaluations">
          <el-table v-loading="loading" :data="evaluations" empty-text="暂无评价" stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="resultId" label="结果ID" width="100" />
            <el-table-column prop="evaluatedUserId" label="被评价人" width="110" />
            <el-table-column prop="evaluationDate" label="日期" width="120" />
            <el-table-column prop="evaluationContent" label="评价内容" min-width="260" show-overflow-tooltip />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="我的评分" name="scores">
          <el-table v-loading="loading" :data="scores" empty-text="暂无评分" stripe>
            <el-table-column prop="periodCode" label="周期" width="130" />
            <el-table-column prop="userId" label="用户ID" width="100" />
            <el-table-column prop="planScore" label="计划" width="90" />
            <el-table-column prop="resultScore" label="结果" width="90" />
            <el-table-column prop="targetScore" label="目标" width="90" />
            <el-table-column prop="projectScore" label="项目" width="90" />
            <el-table-column prop="finalScore" label="最终分" width="100" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="积分明细" name="points">
          <el-table v-loading="loading" :data="pointDetails" empty-text="暂无积分明细" stripe>
            <el-table-column prop="pointNo" label="流水号" min-width="160" />
            <el-table-column prop="employeeNo" label="工号" width="120" />
            <el-table-column prop="pointPeriod" label="周期" width="130" />
            <el-table-column prop="pointDate" label="日期" width="120" />
            <el-table-column prop="pointValue" label="积分" width="100" />
            <el-table-column prop="reason" label="原因" min-width="180" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="排行榜" name="ranking">
          <el-table v-loading="loading || refreshingRanking" :data="rankings" empty-text="暂无排行榜" stripe>
            <el-table-column prop="rankNo" label="排名" width="90" />
            <el-table-column prop="scopeName" label="对象" min-width="180" />
            <el-table-column prop="periodCode" label="周期" width="130" />
            <el-table-column prop="scoreValue" label="积分" width="120" />
            <el-table-column prop="snapshotDate" label="快照日期" width="130" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>

<style scoped>
.score-summary {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18px;
}

.two-columns,
.three-columns {
  display: grid;
  gap: 12px;
}

.two-columns {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.three-columns {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

h3 {
  margin: 0 0 14px;
  font-size: 16px;
}
</style>
