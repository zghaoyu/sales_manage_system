import { request } from '../utils/request'

export function fetchMyEvaluations() {
  return request({
    url: '/api/v1/evaluation/my-list'
  })
}

export function createEvaluation(payload) {
  return request({
    url: '/api/v1/evaluation/create',
    method: 'POST',
    data: payload
  })
}

export function fetchMyScores() {
  return request({
    url: '/api/v1/score/my'
  })
}

export function submitScore(payload) {
  return request({
    url: '/api/v1/score/submit',
    method: 'POST',
    data: payload
  })
}

export function fetchPointSummary() {
  return request({
    url: '/api/v1/points/my-summary'
  })
}

export function fetchPointDetails() {
  return request({
    url: '/api/v1/points/my-detail'
  })
}
