import { httpClient, unwrapResponse } from '@/api/http';
import type {
  FeishuConfigStatus,
  FeishuContactSyncResult,
  FeishuMessageRecord,
  FeishuWikiSyncLog,
} from '@/types/api';

export function fetchFeishuConfigStatus() {
  return unwrapResponse<FeishuConfigStatus>(httpClient.get('/api/v1/org/feishu/config-status'));
}

export function syncFeishuContactFromOpenApi() {
  return unwrapResponse<FeishuContactSyncResult>(
    httpClient.post('/api/v1/org/feishu/sync-from-openapi', undefined, { timeout: 180000 }),
  );
}

export function fetchFeishuMessageRecords() {
  return unwrapResponse<FeishuMessageRecord[]>(httpClient.get('/api/v1/integration/feishu/message-record/list'));
}

export function fetchFeishuWikiSyncLogs() {
  return unwrapResponse<FeishuWikiSyncLog[]>(httpClient.get('/api/v1/feishu/wiki-sync-log/list'));
}
