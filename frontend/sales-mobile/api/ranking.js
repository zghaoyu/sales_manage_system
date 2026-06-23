import { request } from '../utils/request'

export function refreshRanking(periodCode, rankingType = 'POINT') {
  const query = `periodCode=${encodeURIComponent(periodCode)}&rankingType=${encodeURIComponent(rankingType)}`
  return request({
    url: `/api/v1/ranking/snapshot/refresh?${query}`,
    method: 'POST'
  })
}

export function fetchRanking(periodCode, rankingType = 'POINT') {
  return request({
    url: '/api/v1/ranking/snapshot/list',
    data: { periodCode, rankingType, scopeType: 1, pageNo: 1, pageSize: 20 }
  })
}

export function fetchTeamRanking(periodCode, rankingType = 'POINT') {
  return request({
    url: '/api/v1/office-manager/team-ranking',
    data: { periodCode, rankingType, pageNo: 1, pageSize: 20 }
  })
}
