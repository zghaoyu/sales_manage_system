import { httpClient, unwrapResponse } from '@/api/http';
import type { PageResult, Ranking, RankingRefreshResult } from '@/types/api';

export async function fetchRanking(periodCode: string, rankingType = 'POINT') {
  const page = await unwrapResponse<PageResult<Ranking>>(
    httpClient.get('/api/v1/ranking/snapshot/list', {
      params: { periodCode, rankingType, scopeType: 1, pageNo: 1, pageSize: 20 },
    }),
  );
  return page.records || [];
}

export async function fetchTeamRanking(periodCode: string, rankingType = 'POINT') {
  const page = await unwrapResponse<PageResult<Ranking>>(
    httpClient.get('/api/v1/office-manager/team-ranking', {
      params: { periodCode, rankingType, pageNo: 1, pageSize: 20 },
    }),
  );
  return page.records || [];
}

export function refreshRanking(periodCode: string, rankingType = 'POINT') {
  return unwrapResponse<RankingRefreshResult>(
    httpClient.post('/api/v1/ranking/snapshot/refresh', null, {
      params: { periodCode, rankingType },
    }),
  );
}
