<script setup lang="ts">
import { Refresh } from '@element-plus/icons-vue';
import { onMounted, ref } from 'vue';

import { getErrorMessage, getHttpStatus } from '@/api/http';
import { fetchApprovalFlowConfigs, fetchMyDoneApprovalTasks, fetchMyPendingApprovalTasks } from '@/api/workflow';
import AppState from '@/components/AppState.vue';
import type { ApprovalFlowConfig, ApprovalTask } from '@/types/api';

const loading = ref(false);
const errorMessage = ref('');
const errorStatus = ref<number>();
const flowConfigs = ref<ApprovalFlowConfig[]>([]);
const pendingTasks = ref<ApprovalTask[]>([]);
const doneTasks = ref<ApprovalTask[]>([]);

async function loadWorkflow() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    const [configs, pending, done] = await Promise.all([
      fetchApprovalFlowConfigs(),
      fetchMyPendingApprovalTasks(),
      fetchMyDoneApprovalTasks(),
    ]);
    flowConfigs.value = configs;
    pendingTasks.value = pending;
    doneTasks.value = done;
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '审批中心加载失败');
  } finally {
    loading.value = false;
  }
}

function approvalStatusText(status?: number) {
  const map: Record<number, string> = { 0: '待审', 1: '通过', 2: '驳回', 3: '转交', 4: '跳过' };
  return status === undefined || status === null ? '-' : map[status] || String(status);
}

function flowStatusText(status?: number) {
  const map: Record<number, string> = { 0: '禁用', 1: '启用' };
  return status === undefined || status === null ? '-' : map[status] || String(status);
}

onMounted(() => {
  void loadWorkflow();
});
</script>

<template>
  <div class="page-shell">
    <section class="page-toolbar">
      <div>
        <h2 class="section-title">审批中心</h2>
        <p class="section-subtitle">读取通用审批流配置、当前账号待办和已办审批任务。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadWorkflow">刷新</el-button>
    </section>

    <section class="content-panel">
      <AppState
        v-if="errorMessage"
        :type="errorStatus === 403 ? 'forbidden' : 'error'"
        :description="errorMessage"
        @retry="loadWorkflow"
      />
      <el-tabs v-else>
        <el-tab-pane label="待办审批">
          <AppState v-if="!loading && pendingTasks.length === 0" type="empty" title="暂无待办审批" />
          <el-table v-else v-loading="loading" :data="pendingTasks" stripe>
            <el-table-column prop="instanceNo" label="实例编号" min-width="160" />
            <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
            <el-table-column prop="bizType" label="业务类型" width="140" />
            <el-table-column prop="nodeName" label="节点" width="140" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ approvalStatusText(row.approveStatus) }}</template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" min-width="180" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="已办审批">
          <AppState v-if="!loading && doneTasks.length === 0" type="empty" title="暂无已办审批" />
          <el-table v-else v-loading="loading" :data="doneTasks" stripe>
            <el-table-column prop="instanceNo" label="实例编号" min-width="160" />
            <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
            <el-table-column prop="bizType" label="业务类型" width="140" />
            <el-table-column prop="approveComment" label="审批意见" min-width="200" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ approvalStatusText(row.approveStatus) }}</template>
            </el-table-column>
            <el-table-column prop="approveTime" label="审批时间" min-width="180" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="审批流配置">
          <AppState v-if="!loading && flowConfigs.length === 0" type="empty" title="暂无审批流配置" />
          <el-table v-else v-loading="loading" :data="flowConfigs" stripe>
            <el-table-column prop="flowCode" label="流程编码" min-width="180" />
            <el-table-column prop="flowName" label="流程名称" min-width="180" />
            <el-table-column prop="bizType" label="业务类型" width="140" />
            <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">{{ flowStatusText(row.flowStatus) }}</template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" min-width="180" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </section>
  </div>
</template>
