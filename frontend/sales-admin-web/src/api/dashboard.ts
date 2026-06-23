import { fetchMyScores } from '@/api/evaluation';
import { fetchPendingPlans, fetchPendingResults } from '@/api/process';
import { fetchRanking } from '@/api/ranking';
import { fetchMonthlyTargets } from '@/api/target';
import type { DashboardOverview, MonthlyTarget, Ranking } from '@/types/api';

function numberValue(value?: number) {
  return Number(value || 0);
}

function sumTargets(rows: MonthlyTarget[], field: 'targetValue' | 'actualValue') {
  return rows.reduce((total, row) => total + numberValue(row[field]), 0);
}

export async function fetchDashboardOverview(periodCode: string): Promise<DashboardOverview> {
  const [targets, pendingPlans, pendingResults, scores, rankings] = await Promise.all([
    fetchMonthlyTargets({ periodCode, pageNo: 1, pageSize: 200 }),
    fetchPendingPlans(),
    fetchPendingResults(),
    fetchMyScores(),
    fetchRanking(periodCode).catch((): Ranking[] => []),
  ]);
  const totalTargetValue = sumTargets(targets, 'targetValue');
  const totalActualValue = sumTargets(targets, 'actualValue');
  const targetAchievementRate = totalTargetValue > 0 ? Number(((totalActualValue / totalTargetValue) * 100).toFixed(2)) : 0;
  return {
    totalTargetValue,
    totalActualValue,
    targetAchievementRate,
    targetCount: targets.length,
    pendingPlanCount: pendingPlans.length,
    pendingResultCount: pendingResults.length,
    scoreCount: scores.length,
    rankingCount: rankings.length,
  };
}
