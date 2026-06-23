<script setup lang="ts">
import { Refresh, Switch } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { computed, onMounted, ref } from 'vue';

import { fetchFeishuConfigStatus, syncFeishuContactFromOpenApi } from '@/api/feishu';
import { getErrorMessage, getHttpStatus } from '@/api/http';
import { fetchDeptTree, fetchOrgRoles, fetchOrgUsers } from '@/api/system';
import AppState from '@/components/AppState.vue';
import { useAuthStore } from '@/stores/auth';
import type { DeptNode, FeishuConfigStatus, FeishuContactSyncResult, OrgRole, OrgUser } from '@/types/api';

const authStore = useAuthStore();
const statusLoading = ref(false);
const syncing = ref(false);
const configStatus = ref<FeishuConfigStatus>();
const result = ref<FeishuContactSyncResult>();
const depts = ref<DeptNode[]>([]);
const users = ref<OrgUser[]>([]);
const roles = ref<OrgRole[]>([]);
const errorMessage = ref('');
const errorStatus = ref<number>();

const flatDepts = computed(() => flattenDeptNodes(depts.value));
const userRoleSummary = computed(() => {
  return roles.value
    .map((role) => ({
      roleCode: role.roleCode,
      roleName: role.roleName,
      dataScope: dataScopeText(role.dataScope),
      userCount: users.value.filter((user) => user.roleCodes?.includes(role.roleCode)).length,
    }))
    .filter((item) => item.userCount > 0);
});

const canSync = computed(() => {
  return Boolean(
    configStatus.value?.appIdConfigured &&
      configStatus.value?.appSecretConfigured &&
      authStore.hasPermission('btn:org:feishu-sync'),
  );
});

function boolText(value?: boolean) {
  return value ? '已配置' : '未配置';
}

function dataScopeText(scope?: number) {
  const map: Record<number, string> = { 1: 'SELF', 2: 'OFFICE', 3: 'DIVISION', 4: 'ALL', 5: 'CUSTOM', 6: 'MARKETING' };
  return scope ? map[scope] || String(scope) : '-';
}

function deptTypeText(type?: number) {
  const map: Record<number, string> = { 1: '集团', 2: '事业部', 3: '办事处', 4: '小组' };
  return type ? map[type] || `类型${type}` : '-';
}

function flattenDeptNodes(nodes: DeptNode[]) {
  const rows: DeptNode[] = [];
  const walk = (items: DeptNode[]) => {
    items.forEach((item) => {
      rows.push(item);
      if (item.children?.length) {
        walk(item.children);
      }
    });
  };
  walk(nodes);
  return rows;
}

function subordinateText(userId?: number) {
  if (!userId) {
    return '-';
  }
  const rows = users.value.filter((item) => item.managerUserId === userId);
  return rows.length ? rows.map((item) => `${item.username}(${item.employeeNo})`).join('、') : '-';
}

async function loadConfigStatus() {
  statusLoading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    configStatus.value = await fetchFeishuConfigStatus();
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '配置状态查询失败');
  } finally {
    statusLoading.value = false;
  }
}

async function loadOrgSnapshot() {
  const [deptRows, userRows, roleRows] = await Promise.all([
    fetchDeptTree(),
    fetchOrgUsers(),
    fetchOrgRoles(),
  ]);
  depts.value = deptRows;
  users.value = userRows;
  roles.value = roleRows;
}

async function runSync() {
  syncing.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  result.value = undefined;
  try {
    result.value = await syncFeishuContactFromOpenApi();
    ElMessage.success('同步完成');
    await Promise.all([loadConfigStatus(), loadOrgSnapshot()]);
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '同步失败');
  } finally {
    syncing.value = false;
  }
}

onMounted(() => {
  void loadConfigStatus();
  void loadOrgSnapshot();
});
</script>

<template>
  <div class="page-shell">
    <section class="page-toolbar">
      <div>
        <h2 class="section-title">飞书通讯录同步联调</h2>
      </div>
      <div class="toolbar-actions">
        <el-button :icon="Refresh" :loading="statusLoading" @click="loadConfigStatus">刷新状态</el-button>
        <el-button type="primary" :icon="Switch" :loading="syncing" :disabled="statusLoading || !canSync" @click="runSync">
          同步通讯录
        </el-button>
      </div>
    </section>

    <section class="content-panel">
      <h3>配置状态</h3>
      <el-skeleton v-if="statusLoading && !configStatus" :rows="4" animated />
      <el-descriptions v-else :column="2" border>
        <el-descriptions-item label="模式">{{ configStatus?.mode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开放平台">{{ configStatus?.endpoint || '-' }}</el-descriptions-item>
        <el-descriptions-item label="App ID">
          <el-tag :type="configStatus?.appIdConfigured ? 'success' : 'danger'">
            {{ boolText(configStatus?.appIdConfigured) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="App Secret">
          <el-tag :type="configStatus?.appSecretConfigured ? 'success' : 'danger'">
            {{ boolText(configStatus?.appSecretConfigured) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-alert
        v-if="configStatus && !canSync"
        class="state-alert"
        type="warning"
        :title="configStatus.appIdConfigured && configStatus.appSecretConfigured ? '当前账号无飞书通讯录同步权限' : '缺少飞书应用凭证'"
        :closable="false"
        show-icon
      />
      <el-alert
        v-else
        class="state-alert"
        type="info"
        title="真实飞书通讯录同步会拉取部门和成员，当前规模通常需要 1-2 分钟，请等待同步结果返回。"
        :closable="false"
        show-icon
      />
    </section>

    <section v-if="errorMessage" class="content-panel">
      <AppState
        :type="errorStatus === 403 ? 'forbidden' : 'error'"
        :description="errorMessage"
        @retry="loadConfigStatus"
      />
    </section>

    <section class="content-panel">
      <h3>同步结果</h3>
      <AppState v-if="!result" type="empty" title="暂无本次同步结果" />
      <el-descriptions v-else :column="4" border>
        <el-descriptions-item label="模式">{{ result.mode }}</el-descriptions-item>
        <el-descriptions-item label="部门拉取">{{ result.departmentsFetched }}</el-descriptions-item>
        <el-descriptions-item label="用户拉取">{{ result.usersFetched }}</el-descriptions-item>
        <el-descriptions-item label="跳过用户">{{ result.skippedUsers }}</el-descriptions-item>
        <el-descriptions-item label="部门新增">{{ result.deptCreated }}</el-descriptions-item>
        <el-descriptions-item label="部门更新">{{ result.deptUpdated }}</el-descriptions-item>
        <el-descriptions-item label="用户新增">{{ result.userCreated }}</el-descriptions-item>
        <el-descriptions-item label="用户更新">{{ result.userUpdated }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="result?.failureReasons.length" class="failure-list">
        <h3>失败原因</h3>
        <el-table :data="result.failureReasons.map((reason, index) => ({ index: index + 1, reason }))" stripe>
          <el-table-column prop="index" label="#" width="80" />
          <el-table-column prop="reason" label="原因" min-width="360" show-overflow-tooltip />
        </el-table>
      </div>
    </section>

    <section class="content-panel">
      <h3>同步后的组织架构</h3>
      <el-table :data="flatDepts" stripe>
        <el-table-column prop="deptName" label="部门名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deptCode" label="部门编码" min-width="160" show-overflow-tooltip />
        <el-table-column label="层级类型" width="100">
          <template #default="{ row }">{{ deptTypeText(row.deptType) }}</template>
        </el-table-column>
        <el-table-column prop="parentId" label="上级部门ID" width="110" />
        <el-table-column prop="leaderUserId" label="负责人ID" width="100" />
        <el-table-column prop="feishuDeptId" label="飞书部门ID" min-width="200" show-overflow-tooltip />
        <el-table-column prop="hrDeptId" label="HR部门ID" min-width="160" show-overflow-tooltip />
      </el-table>
    </section>

    <section class="content-panel">
      <h3>同步后的人员与 employee_no 映射</h3>
      <el-table :data="users" stripe>
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="username" label="姓名" width="120" />
        <el-table-column prop="deptName" label="部门" min-width="160" show-overflow-tooltip />
        <el-table-column prop="divisionName" label="事业部" min-width="150" show-overflow-tooltip />
        <el-table-column prop="officeName" label="办事处" min-width="150" show-overflow-tooltip />
        <el-table-column prop="positionName" label="职务" min-width="140" show-overflow-tooltip />
        <el-table-column prop="jobTitle" label="职位" min-width="140" show-overflow-tooltip />
        <el-table-column prop="managerUsername" label="直属上级" min-width="130" show-overflow-tooltip />
        <el-table-column label="直属下级" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ subordinateText(row.id) }}</template>
        </el-table-column>
        <el-table-column prop="roleCodes" label="角色" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">{{ (row.roleCodes || []).join(', ') || '-' }}</template>
        </el-table-column>
        <el-table-column prop="feishuUserId" label="飞书UserId" min-width="190" show-overflow-tooltip />
        <el-table-column prop="feishuOpenId" label="飞书OpenId" min-width="190" show-overflow-tooltip />
        <el-table-column prop="feishuUnionId" label="飞书UnionId" min-width="190" show-overflow-tooltip />
        <el-table-column prop="hrUserId" label="HR用户ID" min-width="150" show-overflow-tooltip />
      </el-table>
    </section>

    <section class="content-panel">
      <h3>角色与数据权限分布</h3>
      <el-table :data="userRoleSummary" stripe>
        <el-table-column prop="roleName" label="角色名称" min-width="160" />
        <el-table-column prop="roleCode" label="角色编码" min-width="220" />
        <el-table-column prop="dataScope" label="数据权限" width="140" />
        <el-table-column prop="userCount" label="人员数量" width="120" />
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.toolbar-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.content-panel h3 {
  margin: 0 0 16px;
  font-size: 16px;
  font-weight: 700;
  color: #1f2a44;
}

.state-alert,
.failure-list {
  margin-top: 16px;
}

@media (max-width: 720px) {
  .toolbar-actions {
    width: 100%;
    justify-content: flex-start;
    flex-wrap: wrap;
  }
}
</style>
