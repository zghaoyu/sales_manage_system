import { httpClient, unwrapResponse } from '@/api/http';
import type { Evaluation, PointDetail, PointSummary, Score } from '@/types/api';

export interface EvaluationCreatePayload {
  resultId: number;
  planId: number;
  evaluatedUserId: number;
  evaluatorUserId: number;
  evaluationDate: string;
  advantage: string;
  problem: string;
  suggestion: string;
  tomorrowRequirement: string;
  evaluationContent: string;
  aiGenerated: number;
}

export interface ScoreSubmitPayload {
  scorePeriod: number;
  periodCode: string;
  userId: number;
  evaluatorUserId: number;
  planScore: number;
  resultScore: number;
  targetScore: number;
  projectScore: number;
  attitudeScore: number;
  collaborationScore: number;
  totalScore: number;
  managerAdjustScore: number;
  finalScore: number;
  scoreComment: string;
}

export function fetchMyEvaluations() {
  return unwrapResponse<Evaluation[]>(httpClient.get('/api/v1/evaluation/my-list'));
}

export function createEvaluation(payload: EvaluationCreatePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/evaluation/create', payload));
}

export function fetchMyScores() {
  return unwrapResponse<Score[]>(httpClient.get('/api/v1/score/my'));
}

export function submitScore(payload: ScoreSubmitPayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/score/submit', payload));
}

export function fetchPointSummary() {
  return unwrapResponse<PointSummary>(httpClient.get('/api/v1/points/my-summary'));
}

export function fetchPointDetails() {
  return unwrapResponse<PointDetail[]>(httpClient.get('/api/v1/points/my-detail'));
}
