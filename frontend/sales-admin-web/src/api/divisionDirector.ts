import { httpClient, unwrapResponse } from '@/api/http';

export interface DivisionDirectorDashboard {
  divisionId: number;
  targetCount: number;
  processCount: number;
  pendingPlanCount: number;
  pendingResultCount: number;
  avgTargetRate: number;
}

export interface DivisionOfficeRanking {
  officeId: number;
  officeName: string;
  targetCount: number;
  achievementRate: number;
  pendingPlanCount: number;
  pendingResultCount: number;
}

export interface MarketingDashboard {
  targetCount: number;
  processCount: number;
  pendingPlanCount: number;
  pendingResultCount: number;
  avgTargetRate: number;
  dataScope: string;
  divisionId: number;
  officeId: number;
}

export function fetchDivisionDirectorDashboard() {
  return unwrapResponse<DivisionDirectorDashboard>(httpClient.get('/api/v1/division-director/h5-dashboard'));
}

export function fetchDivisionOfficeRanking() {
  return unwrapResponse<DivisionOfficeRanking[]>(httpClient.get('/api/v1/division-director/office-ranking'));
}

export function fetchMarketingDashboard() {
  return unwrapResponse<MarketingDashboard>(httpClient.get('/api/v1/marketing/dashboard'));
}
