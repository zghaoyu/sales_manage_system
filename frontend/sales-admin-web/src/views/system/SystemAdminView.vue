<script setup lang="ts">
import { Delete, Edit, Plus, Refresh } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

import { getErrorMessage, getHttpStatus } from '@/api/http';
import {
  assignRoleApis,
  assignRoleButtons,
  assignRoleMenus,
  assignUserRoles,
  createPersonalDataScope,
  createRoleDataScope,
  deleteApiPermission,
  deleteButton,
  deleteConfig,
  deleteDictItem,
  deleteMenu,
  deleteRole,
  deletePersonalDataScope,
  deleteRoleDataScope,
  fetchApiPermissions,
  fetchButtons,
  fetchConfigs,
  fetchDictItems,
  fetchMenuTree,
  fetchOrgRoles,
  fetchPersonalDataScopes,
  fetchRoleApis,
  fetchRoleButtons,
  fetchRoleDataScopes,
  fetchRoleMenus,
  fetchSyncTask,
  fetchSystemOrgTree,
  fetchSystemOrgUsers,
  fetchUserDataScope,
  saveApiPermission,
  saveButton,
  saveConfig,
  saveDictItem,
  saveMenu,
  saveRole,
  syncFeishuOrgAsync,
  type ApiPermissionSavePayload,
  type ButtonSavePayload,
  type ConfigSavePayload,
  type DataScopeConfigPayload,
  type DictItemSavePayload,
  type MenuSavePayload,
  type RoleSavePayload,
  updatePersonalDataScope,
  updateRoleDataScope,
} from '@/api/system';
import AppState from '@/components/AppState.vue';
import { useAuthStore } from '@/stores/auth';
import type { ApiPermission, ButtonPermission, DataScopeConfig, DeptNode, DictItem, OrgRole, OrgUser, SyncTask, SysConfig, SystemMenu } from '@/types/api';

type DrawerType = 'menu' | 'api' | 'config' | 'dict' | 'button';

const route = useRoute();
const authStore = useAuthStore();
const loading = ref(false);
const drawerVisible = ref(false);
const drawerType = ref<DrawerType>('menu');
const roleAuthVisible = ref(false);
const roleAuthLoading = ref(false);
const roleAuthSaving = ref(false);
const roleAuthTab = ref('menus');
const userScopeVisible = ref(false);
const userScopeLoading = ref(false);
const userScopeSaving = ref(false);
const userRoleVisible = ref(false);
const userRoleSaving = ref(false);
const roleEditVisible = ref(false);
const roleSaving = ref(false);
const selectedRole = ref<OrgRole>();
const selectedUser = ref<OrgUser>();
const menuTreeRef = ref();
const activeTab = ref('menu');
const menus = ref<SystemMenu[]>([]);
const apis = ref<ApiPermission[]>([]);
const configs = ref<SysConfig[]>([]);
const dictItems = ref<DictItem[]>([]);
const depts = ref<DeptNode[]>([]);
const allDepts = ref<DeptNode[]>([]);
const users = ref<OrgUser[]>([]);
const roles = ref<OrgRole[]>([]);
const apiKeyword = ref('');
const dictCode = ref('');
const userKeyword = ref('');
const selectedDeptId = ref<number>();
const selectedDeptName = ref('全部部门');
const orgUserPage = ref(1);
const orgUserPageSize = ref(10);
const userPage = ref(1);
const userPageSize = ref(10);
const rolePage = ref(1);
const rolePageSize = ref(10);
const errorMessage = ref('');
const errorStatus = ref<number>();
const roleMenuIds = ref<number[]>([]);
const roleApiIds = ref<number[]>([]);
const userScopeSubordinateIds = ref<number[]>([]);
const selectedUserRoleIds = ref<number[]>([]);
const roleScopeRows = ref<DataScopeConfig[]>([]);
const userScopeRows = ref<DataScopeConfig[]>([]);
const editingRoleScopeId = ref<number>();
const editingUserScopeId = ref<number>();
const syncTask = ref<SyncTask>();
const syncPollingTimer = ref<number>();
const buttons = ref<ButtonPermission[]>([]);
const buttonMenuTree = ref<SystemMenu[]>([]);
const selectedButtonMenuId = ref<number>();
const selectedButtonMenuName = ref('全部菜单');
const roleButtonIds = ref<number[]>([]);
const roleButtonSaving = ref(false);

const canReadRoleMenus = computed(() => authStore.hasPermission('api:system:role-menus'));
const canReadRoleApis = computed(() => authStore.hasPermission('api:system:role-apis'));
const canManageRoles = computed(() => authStore.hasPermission('api:system:role-save')
  || authStore.hasPermission('api:system:role-delete'));
const canManageRoleDataScope = computed(() => authStore.hasPermission('api:system:data-scope-role-create')
  || authStore.hasPermission('api:system:data-scope-role-update')
  || authStore.hasPermission('api:system:data-scope-role-delete')
  || authStore.hasPermission('api:system:role-assign-data-scope'));
const canManageUserDataScope = computed(() => authStore.hasPermission('api:system:data-scope-user-create')
  || authStore.hasPermission('api:system:data-scope-user-update')
  || authStore.hasPermission('api:system:data-scope-user-delete')
  || authStore.hasPermission('api:system:assign-user-data-scope'));
const roleAuthAllowed = computed(() => canReadRoleMenus.value
  || canReadRoleApis.value
  || canManageRoleDataScope.value);
const orgSyncing = computed(() => ['PENDING', 'RUNNING'].includes(syncTask.value?.taskStatus || ''));
const deptTreeProps = {
  label: 'deptName',
  children: 'children',
  isLeaf: (data: DeptNode) => !data.childCount,
};
const scopeTypeOptions = [
  { label: '本人数据', value: 'SELF' },
  { label: '本人及下级数据', value: 'SELF_AND_SUBORDINATE' },
  { label: '本部门数据', value: 'DEPT' },
  { label: '本部门及下级部门数据', value: 'DEPT_AND_CHILDREN' },
  { label: '指定部门及下级数据', value: 'CUSTOM_DEPT' },
  { label: '指定用户数据', value: 'CUSTOM_USER' },
  { label: '全部数据', value: 'ALL' },
];

const flatDepts = computed(() => flattenDeptNodes(allDepts.value.length ? allDepts.value : depts.value));
const flatMenus = computed(() => flattenMenuNodes(buttonMenuTree.value));
const filteredButtons = computed(() => {
  if (!selectedButtonMenuId.value) {
    return buttons.value;
  }
  return buttons.value.filter((item) => item.parentId === selectedButtonMenuId.value);
});
const orgUsers = computed(() => users.value);
const pagedOrgUsers = computed(() => paginate(orgUsers.value, orgUserPage.value, orgUserPageSize.value));
const pagedUsers = computed(() => paginate(users.value, userPage.value, userPageSize.value));
const pagedRoles = computed(() => paginate(roles.value, rolePage.value, rolePageSize.value));
const subordinateMap = computed(() => {
  const map = new Map<number, OrgUser[]>();
  users.value.forEach((user) => {
    if (!user.managerUserId) {
      return;
    }
    const rows = map.get(user.managerUserId) || [];
    rows.push(user);
    map.set(user.managerUserId, rows);
  });
  return map;
});

const menuForm = reactive<MenuSavePayload>({
  parentId: 0,
  menuCode: '',
  menuName: '',
  menuType: 2,
  path: '',
  component: '',
  icon: '',
  permissionCode: '',
  sortNo: 0,
  visible: 1,
  menuStatus: 1,
});

const apiForm = reactive<ApiPermissionSavePayload>({
  apiCode: '',
  apiName: '',
  httpMethod: 'GET',
  apiPath: '',
  permissionCode: '',
  apiStatus: 1,
});

const configForm = reactive<ConfigSavePayload>({
  configKey: '',
  configValue: '',
  configDesc: '',
  configStatus: 1,
});

const dictForm = reactive<DictItemSavePayload>({
  dictCode: '',
  itemCode: '',
  itemName: '',
  sortNo: 0,
  itemStatus: 1,
});

const buttonForm = reactive<ButtonSavePayload>({
  parentId: 0,
  menuCode: '',
  menuName: '',
  permissionCode: '',
  sortNo: 0,
  menuStatus: 1,
});

const roleForm = reactive<RoleSavePayload>({
  roleCode: '',
  roleName: '',
  roleType: 3,
  dataScope: 1,
  roleStatus: 1,
  remark: '',
});

const roleScopeForm = reactive<DataScopeConfigPayload>({
  scopeType: 'SELF',
  includeChildren: true,
  enabled: true,
});

const userScopeForm = reactive<DataScopeConfigPayload>({
  scopeType: 'CUSTOM_DEPT',
  includeChildren: true,
  enabled: true,
  remark: '',
});

async function loadAll() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    const [menuRows, apiRows, configRows, dictRows, buttonRows] = await Promise.all([
      fetchMenuTree(),
      fetchApiPermissions(apiKeyword.value),
      fetchConfigs(),
      fetchDictItems(dictCode.value),
      authStore.hasPermission('api:system:button-list') ? fetchButtons() : Promise.resolve([]),
    ]);
    menus.value = menuRows;
    buttonMenuTree.value = menuRows;
    apis.value = apiRows;
    configs.value = configRows;
    dictItems.value = dictRows;
    buttons.value = buttonRows;
    const [deptRows, userRows, roleRows] = await Promise.all([
      fetchSystemOrgTree(),
      fetchSystemOrgUsers({ keyword: userKeyword.value, deptId: selectedDeptId.value }),
      fetchOrgRoles(),
    ]);
    allDepts.value = deptRows;
    depts.value = deptRows;
    users.value = userRows;
    roles.value = roleRows;
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '系统管理加载失败');
  } finally {
    loading.value = false;
  }
}

async function loadUsers() {
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    users.value = await fetchSystemOrgUsers({ keyword: userKeyword.value, deptId: selectedDeptId.value });
    orgUserPage.value = 1;
    userPage.value = 1;
  } catch (error) {
    errorStatus.value = getHttpStatus(error);
    errorMessage.value = getErrorMessage(error, '人员加载失败');
  } finally {
    loading.value = false;
  }
}

function syncActiveTab(path: string) {
  if (path.endsWith('/org')) {
    activeTab.value = 'org';
    return;
  }
  if (path.endsWith('/users')) {
    activeTab.value = 'users';
    return;
  }
  if (path.endsWith('/roles')) {
    activeTab.value = 'roles';
    return;
  }
  activeTab.value = 'menu';
}

function deptTypeText(type?: number) {
  const map: Record<number, string> = { 1: '集团', 2: '事业部', 3: '办事处', 4: '小组' };
  return type ? map[type] || `类型${type}` : '-';
}

function statusText(status?: number) {
  const map: Record<number, string> = { 0: '禁用', 1: '启用', 2: '离职' };
  return status === undefined || status === null ? '-' : map[status] || String(status);
}

function dataScopeText(scope?: number) {
  const map: Record<number, string> = { 1: 'SELF', 2: 'OFFICE', 3: 'DIVISION', 4: 'ALL', 5: 'CUSTOM', 6: 'MARKETING' };
  return scope ? map[scope] || String(scope) : '-';
}

function scopeTypeText(scope?: string) {
  return scopeTypeOptions.find((item) => item.value === scope)?.label || scope || '-';
}

function scopeTargetText(row: DataScopeConfig) {
  if (row.scopeType === 'CUSTOM_DEPT' || row.scopeType === 'DEPT' || row.scopeType === 'DEPT_AND_CHILDREN') {
    return row.deptName || (row.deptId ? `部门ID ${row.deptId}` : '-');
  }
  if (row.scopeType === 'CUSTOM_USER') {
    return row.targetUsername || (row.targetUserId ? `用户ID ${row.targetUserId}` : '-');
  }
  return '-';
}

function syncStatusText(status?: string) {
  const map: Record<string, string> = {
    PENDING: '等待中',
    RUNNING: '同步中',
    SUCCESS: '成功',
    FAILED: '失败',
  };
  return status ? map[status] || status : '-';
}

function menuTypeText(type?: number) {
  const map: Record<number, string> = { 1: '目录', 2: '菜单', 3: '按钮' };
  return type ? map[type] || String(type) : '-';
}

function userDataScopeText(user: OrgUser) {
  if (user.roleCodes?.includes('ROLE_ADMIN')) {
    return 'ALL';
  }
  if (user.roleCodes?.includes('ROLE_MARKETING_MANAGER') || user.roleCodes?.includes('ROLE_SALES_MANAGEMENT')) {
    return 'MARKETING';
  }
  if (user.roleCodes?.includes('ROLE_DIVISION_DIRECTOR')) {
    return 'DIVISION';
  }
  if (user.roleCodes?.includes('ROLE_OFFICE_MANAGER')) {
    return 'OFFICE';
  }
  return subordinateMap.value.get(user.id)?.length ? 'CUSTOM 上级默认下级' : 'SELF';
}

function subordinateText(userId?: number) {
  if (!userId) {
    return '-';
  }
  const rows = subordinateMap.value.get(userId) || [];
  return rows.length ? rows.map((item) => item.username).join('、') : '-';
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

function flattenMenuNodes(nodes: SystemMenu[]) {
  const rows: SystemMenu[] = [];
  const walk = (items: SystemMenu[]) => {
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

async function selectButtonMenu(node?: SystemMenu) {
  selectedButtonMenuId.value = node?.id;
  selectedButtonMenuName.value = node ? node.menuName : '全部菜单';
}

function paginate<T>(rows: T[], page: number, pageSize: number) {
  const start = (page - 1) * pageSize;
  return rows.slice(start, start + pageSize);
}

async function selectDept(node?: DeptNode) {
  selectedDeptId.value = node?.id;
  selectedDeptName.value = node ? node.deptName : '全部部门';
  await loadUsers();
}

function openDrawer(type: DrawerType, row?: SystemMenu | ApiPermission | SysConfig | DictItem) {
  drawerType.value = type;
  drawerVisible.value = true;
  if (type === 'menu') {
    Object.assign(menuForm, {
      id: (row as SystemMenu | undefined)?.id,
      parentId: (row as SystemMenu | undefined)?.parentId || 0,
      menuCode: (row as SystemMenu | undefined)?.menuCode || '',
      menuName: (row as SystemMenu | undefined)?.menuName || '',
      menuType: (row as SystemMenu | undefined)?.menuType || 2,
      path: (row as SystemMenu | undefined)?.path || '',
      component: (row as SystemMenu | undefined)?.component || '',
      icon: (row as SystemMenu | undefined)?.icon || '',
      permissionCode: (row as SystemMenu | undefined)?.permissionCode || '',
      sortNo: (row as SystemMenu | undefined)?.sortNo || 0,
      visible: (row as SystemMenu | undefined)?.visible ?? 1,
      menuStatus: (row as SystemMenu | undefined)?.menuStatus ?? 1,
    });
  }
  if (type === 'api') {
    Object.assign(apiForm, {
      id: (row as ApiPermission | undefined)?.id,
      apiCode: (row as ApiPermission | undefined)?.apiCode || '',
      apiName: (row as ApiPermission | undefined)?.apiName || '',
      httpMethod: (row as ApiPermission | undefined)?.httpMethod || 'GET',
      apiPath: (row as ApiPermission | undefined)?.apiPath || '',
      permissionCode: (row as ApiPermission | undefined)?.permissionCode || '',
      apiStatus: (row as ApiPermission | undefined)?.apiStatus ?? 1,
    });
  }
  if (type === 'config') {
    Object.assign(configForm, {
      id: (row as SysConfig | undefined)?.id,
      configKey: (row as SysConfig | undefined)?.configKey || '',
      configValue: (row as SysConfig | undefined)?.configValue || '',
      configDesc: (row as SysConfig | undefined)?.configDesc || '',
      configStatus: (row as SysConfig | undefined)?.configStatus ?? 1,
    });
  }
  if (type === 'dict') {
    Object.assign(dictForm, {
      id: (row as DictItem | undefined)?.id,
      dictCode: (row as DictItem | undefined)?.dictCode || '',
      itemCode: (row as DictItem | undefined)?.itemCode || '',
      itemName: (row as DictItem | undefined)?.itemName || '',
      sortNo: (row as DictItem | undefined)?.sortNo || 0,
      itemStatus: (row as DictItem | undefined)?.itemStatus ?? 1,
    });
  }
  if (type === 'button') {
    Object.assign(buttonForm, {
      id: (row as ButtonPermission | undefined)?.id,
      parentId: (row as ButtonPermission | undefined)?.parentId || selectedButtonMenuId.value || 0,
      menuCode: (row as ButtonPermission | undefined)?.menuCode || '',
      menuName: (row as ButtonPermission | undefined)?.menuName || '',
      permissionCode: (row as ButtonPermission | undefined)?.permissionCode || '',
      sortNo: (row as ButtonPermission | undefined)?.sortNo || 0,
      menuStatus: (row as ButtonPermission | undefined)?.menuStatus ?? 1,
    });
  }
}

async function submitDrawer() {
  if (drawerType.value === 'menu') {
    await saveMenu(menuForm);
  }
  if (drawerType.value === 'api') {
    await saveApiPermission(apiForm);
  }
  if (drawerType.value === 'config') {
    await saveConfig(configForm);
  }
  if (drawerType.value === 'dict') {
    await saveDictItem(dictForm);
  }
  if (drawerType.value === 'button') {
    await saveButton(buttonForm);
  }
  ElMessage.success('保存成功');
  drawerVisible.value = false;
  await loadAll();
}

async function confirmDelete(type: DrawerType, id?: number) {
  if (!id) {
    ElMessage.warning('缺少记录 ID');
    return;
  }
  await ElMessageBox.confirm('确认删除该记录？', '删除确认', { type: 'warning' });
  if (type === 'menu') {
    await deleteMenu(id);
  }
  if (type === 'api') {
    await deleteApiPermission(id);
  }
  if (type === 'config') {
    await deleteConfig(id);
  }
  if (type === 'dict') {
    await deleteDictItem(id);
  }
  if (type === 'button') {
    await deleteButton(id);
  }
  ElMessage.success('删除成功');
  await loadAll();
}

function openRoleEdit(row?: OrgRole) {
  Object.assign(roleForm, {
    id: row?.id,
    roleCode: row?.roleCode || '',
    roleName: row?.roleName || '',
    roleType: row?.roleType ?? 3,
    dataScope: row?.dataScope ?? 1,
    roleStatus: row?.roleStatus ?? 1,
    remark: row?.remark || '',
  });
  roleEditVisible.value = true;
}

async function submitRole() {
  if (!roleForm.roleCode || !roleForm.roleName) {
    ElMessage.warning('请填写角色编码和角色名称');
    return;
  }
  roleSaving.value = true;
  try {
    await saveRole(roleForm);
    ElMessage.success('角色已保存');
    roleEditVisible.value = false;
    await loadAll();
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '角色保存失败'));
  } finally {
    roleSaving.value = false;
  }
}

async function confirmDeleteRole(row: OrgRole) {
  await ElMessageBox.confirm(`确认删除角色 ${row.roleName}？`, '删除确认', { type: 'warning' });
  await deleteRole(row.id);
  ElMessage.success('角色已删除');
  await loadAll();
}

async function openRoleAuth(row: OrgRole) {
  selectedRole.value = row;
  roleAuthTab.value = 'menus';
  roleAuthVisible.value = true;
  roleAuthLoading.value = true;
  roleMenuIds.value = [];
  roleApiIds.value = [];
  roleButtonIds.value = [];
  roleScopeRows.value = [];
  resetRoleScopeForm();
  try {
    const [menuAuth, apiAuth, scopeRows, buttonAuth] = await Promise.all([
      canReadRoleMenus.value ? fetchRoleMenus(row.id) : Promise.resolve({ roleId: row.id, ids: [] }),
      canReadRoleApis.value ? fetchRoleApis(row.id) : Promise.resolve({ roleId: row.id, ids: [] }),
      authStore.hasPermission('api:system:data-scope-role-get') ? fetchRoleDataScopes(row.id) : Promise.resolve([]),
      authStore.hasPermission('api:system:role-buttons') ? fetchRoleButtons(row.id) : Promise.resolve({ roleId: row.id, ids: [] }),
    ]);
    roleMenuIds.value = menuAuth.ids || [];
    roleApiIds.value = apiAuth.ids || [];
    roleButtonIds.value = buttonAuth.ids || [];
    roleScopeRows.value = scopeRows;
    await nextTick();
    menuTreeRef.value?.setCheckedKeys(roleMenuIds.value);
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '角色授权加载失败'));
  } finally {
    roleAuthLoading.value = false;
  }
}

function syncCheckedMenuIds() {
  const checked = menuTreeRef.value?.getCheckedKeys?.() || [];
  const halfChecked = menuTreeRef.value?.getHalfCheckedKeys?.() || [];
  roleMenuIds.value = Array.from(new Set([...checked, ...halfChecked].map(Number))).filter((id) => id > 0);
}

async function saveRoleMenus() {
  if (!selectedRole.value) {
    return;
  }
  syncCheckedMenuIds();
  roleAuthSaving.value = true;
  try {
    await assignRoleMenus({ roleId: selectedRole.value.id, menuIds: roleMenuIds.value });
    ElMessage.success('菜单授权已保存');
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '菜单授权保存失败'));
  } finally {
    roleAuthSaving.value = false;
  }
}

async function saveRoleApis() {
  if (!selectedRole.value) {
    return;
  }
  roleAuthSaving.value = true;
  try {
    await assignRoleApis({ roleId: selectedRole.value.id, apiIds: roleApiIds.value });
    ElMessage.success('接口授权已保存');
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '接口授权保存失败'));
  } finally {
    roleAuthSaving.value = false;
  }
}

async function saveRoleButtons() {
  if (!selectedRole.value) {
    return;
  }
  roleButtonSaving.value = true;
  try {
    await assignRoleButtons({ roleId: selectedRole.value.id, buttonIds: roleButtonIds.value });
    ElMessage.success('按钮授权已保存');
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '按钮授权保存失败'));
  } finally {
    roleButtonSaving.value = false;
  }
}

function toggleRoleButton(id: number, checked: boolean) {
  const set = new Set(roleButtonIds.value);
  if (checked) {
    set.add(id);
  } else {
    set.delete(id);
  }
  roleButtonIds.value = Array.from(set);
}

function menuNameOf(menuId?: number) {
  if (!menuId) {
    return '-';
  }
  return flatMenus.value.find((item) => item.id === menuId)?.menuName || `菜单ID ${menuId}`;
}

interface DefaultButtonConfig {
  menuCode: string;
  menuName: string;
  permissionCode: string;
  parentMenuCode: string;
  sortNo: number;
}

const defaultButtonConfigs: DefaultButtonConfig[] = [
  // 工作计划
  { menuCode: 'WORK_PLAN_CREATE', menuName: '新增计划', permissionCode: 'btn:work-plan:create', parentMenuCode: 'PC_PROCESS_PLANS', sortNo: 1 },
  { menuCode: 'WORK_PLAN_UPDATE', menuName: '编辑计划', permissionCode: 'btn:work-plan:update', parentMenuCode: 'PC_PROCESS_PLANS', sortNo: 2 },
  { menuCode: 'WORK_PLAN_DELETE', menuName: '删除计划', permissionCode: 'btn:work-plan:delete', parentMenuCode: 'PC_PROCESS_PLANS', sortNo: 3 },
  { menuCode: 'WORK_PLAN_APPROVE', menuName: '审核计划', permissionCode: 'btn:work-plan:approve', parentMenuCode: 'PC_PROCESS_PLANS', sortNo: 4 },
  // 工作结果
  { menuCode: 'WORK_RESULT_CREATE', menuName: '新增结果', permissionCode: 'btn:work-result:create', parentMenuCode: 'PC_PROCESS_RESULTS', sortNo: 1 },
  { menuCode: 'WORK_RESULT_UPDATE', menuName: '编辑结果', permissionCode: 'btn:work-result:update', parentMenuCode: 'PC_PROCESS_RESULTS', sortNo: 2 },
  { menuCode: 'WORK_RESULT_DELETE', menuName: '删除结果', permissionCode: 'btn:work-result:delete', parentMenuCode: 'PC_PROCESS_RESULTS', sortNo: 3 },
  { menuCode: 'WORK_RESULT_AUDIT', menuName: '审核结果', permissionCode: 'btn:work-result:audit', parentMenuCode: 'PC_PROCESS_RESULTS', sortNo: 4 },
  // 日报
  { menuCode: 'DAILY_REPORT_SAVE', menuName: '保存日报', permissionCode: 'btn:daily-report:save', parentMenuCode: 'PC_REPORT_DAILY', sortNo: 1 },
  // 评价
  { menuCode: 'EVALUATION_CREATE', menuName: '创建评价', permissionCode: 'btn:evaluation:create', parentMenuCode: 'PC_EVALUATION_LIST', sortNo: 1 },
  // 评分
  { menuCode: 'SCORE_SUBMIT', menuName: '提交评分', permissionCode: 'btn:score:submit', parentMenuCode: 'PC_SCORE_LIST', sortNo: 1 },
  // 排行
  { menuCode: 'RANKING_REFRESH', menuName: '刷新排行', permissionCode: 'btn:ranking:refresh', parentMenuCode: 'PC_RANKING', sortNo: 1 },
  // 指标
  { menuCode: 'INDICATOR_CREATE', menuName: '新增指标', permissionCode: 'btn:indicator:create', parentMenuCode: 'PC_TARGET_INDICATORS', sortNo: 1 },
  // 月度目标
  { menuCode: 'TARGET_MONTHLY_IMPORT', menuName: '导入目标', permissionCode: 'btn:target-monthly:import', parentMenuCode: 'PC_TARGET_MONTHLY', sortNo: 1 },
  // 飞书
  { menuCode: 'FEISHU_SYNC', menuName: '飞书同步', permissionCode: 'btn:feishu:sync', parentMenuCode: 'PC_FEISHU_CONTACT_SYNC', sortNo: 1 },
  // 系统管理 - 菜单
  { menuCode: 'SYSTEM_MENU_SAVE', menuName: '新增菜单', permissionCode: 'btn:system-menu:save', parentMenuCode: 'PC_SYSTEM', sortNo: 1 },
  { menuCode: 'SYSTEM_MENU_DELETE', menuName: '删除菜单', permissionCode: 'btn:system-menu:delete', parentMenuCode: 'PC_SYSTEM', sortNo: 2 },
  // 系统管理 - API权限
  { menuCode: 'SYSTEM_API_SAVE', menuName: '新增API权限', permissionCode: 'btn:system-api:save', parentMenuCode: 'PC_SYSTEM', sortNo: 3 },
  { menuCode: 'SYSTEM_API_DELETE', menuName: '删除API权限', permissionCode: 'btn:system-api:delete', parentMenuCode: 'PC_SYSTEM', sortNo: 4 },
  // 系统管理 - 参数
  { menuCode: 'SYSTEM_CONFIG_SAVE', menuName: '新增参数', permissionCode: 'btn:system-config:save', parentMenuCode: 'PC_SYSTEM', sortNo: 5 },
  { menuCode: 'SYSTEM_CONFIG_DELETE', menuName: '删除参数', permissionCode: 'btn:system-config:delete', parentMenuCode: 'PC_SYSTEM', sortNo: 6 },
  // 系统管理 - 字典
  { menuCode: 'SYSTEM_DICT_SAVE', menuName: '新增字典', permissionCode: 'btn:system-dict:save', parentMenuCode: 'PC_SYSTEM', sortNo: 7 },
  { menuCode: 'SYSTEM_DICT_DELETE', menuName: '删除字典', permissionCode: 'btn:system-dict:delete', parentMenuCode: 'PC_SYSTEM', sortNo: 8 },
  // 系统管理 - 按钮
  { menuCode: 'SYSTEM_BUTTON_SAVE', menuName: '新增按钮', permissionCode: 'btn:system-button:save', parentMenuCode: 'PC_SYSTEM', sortNo: 9 },
  { menuCode: 'SYSTEM_BUTTON_DELETE', menuName: '删除按钮', permissionCode: 'btn:system-button:delete', parentMenuCode: 'PC_SYSTEM', sortNo: 10 },
  // 系统管理 - 角色
  { menuCode: 'SYSTEM_ROLE_SAVE', menuName: '新增角色', permissionCode: 'btn:system-role:save', parentMenuCode: 'PC_SYSTEM_ROLES', sortNo: 1 },
  { menuCode: 'SYSTEM_ROLE_DELETE', menuName: '删除角色', permissionCode: 'btn:system-role:delete', parentMenuCode: 'PC_SYSTEM_ROLES', sortNo: 2 },
  { menuCode: 'SYSTEM_ROLE_AUTH', menuName: '角色授权', permissionCode: 'btn:system-role:auth', parentMenuCode: 'PC_SYSTEM_ROLES', sortNo: 3 },
  // 系统管理 - 用户
  { menuCode: 'SYSTEM_USER_ASSIGN_ROLE', menuName: '分配角色', permissionCode: 'btn:system-user:assign-role', parentMenuCode: 'PC_SYSTEM_USERS', sortNo: 1 },
  { menuCode: 'SYSTEM_USER_ASSIGN_SCOPE', menuName: '数据权限', permissionCode: 'btn:system-user:assign-scope', parentMenuCode: 'PC_SYSTEM_USERS', sortNo: 2 },
];

async function batchInitButtons() {
  await ElMessageBox.confirm(
    `将批量创建 ${defaultButtonConfigs.length} 个常用按钮，是否继续？`,
    '批量初始化按钮',
    { type: 'warning' },
  );
  loading.value = true;
  errorMessage.value = '';
  errorStatus.value = undefined;
  try {
    const menuMap = new Map(flatMenus.value.map((m) => [m.menuCode, m.id]));
    const created: string[] = [];
    const skipped: string[] = [];
    for (const cfg of defaultButtonConfigs) {
      const parentId = menuMap.get(cfg.parentMenuCode);
      if (!parentId) {
        skipped.push(`${cfg.menuName}（未找到菜单 ${cfg.parentMenuCode}）`);
        continue;
      }
      const exists = buttons.value.some((b) => b.menuCode === cfg.menuCode);
      if (exists) {
        skipped.push(`${cfg.menuName}（已存在）`);
        continue;
      }
      await saveButton({
        parentId,
        menuCode: cfg.menuCode,
        menuName: cfg.menuName,
        permissionCode: cfg.permissionCode,
        sortNo: cfg.sortNo,
        menuStatus: 1,
      });
      created.push(cfg.menuName);
    }
    ElMessage.success(`成功创建 ${created.length} 个按钮${skipped.length > 0 ? `，跳过 ${skipped.length} 个` : ''}`);
    if (skipped.length > 0) {
      console.warn('跳过的按钮：', skipped);
    }
    await loadAll();
  } catch (error) {
    if (error !== 'cancel') {
      errorStatus.value = getHttpStatus(error);
      errorMessage.value = getErrorMessage(error, '批量初始化按钮失败');
      ElMessage.error(errorMessage.value);
    }
  } finally {
    loading.value = false;
  }
}

function resetRoleScopeForm(row?: DataScopeConfig) {
  editingRoleScopeId.value = row?.id;
  Object.assign(roleScopeForm, {
    roleId: selectedRole.value?.id,
    scopeType: row?.scopeType || 'SELF',
    deptId: row?.deptId,
    includeChildren: row?.includeChildren ?? true,
    targetUserId: row?.targetUserId,
    enabled: row?.enabled ?? true,
    remark: row?.remark || '',
  });
}

async function reloadRoleDataScopes() {
  if (!selectedRole.value) {
    return;
  }
  roleScopeRows.value = await fetchRoleDataScopes(selectedRole.value.id);
}

async function saveRoleDataScope() {
  if (!selectedRole.value) {
    return;
  }
  if (roleScopeForm.scopeType === 'CUSTOM_DEPT' && !roleScopeForm.deptId) {
    ElMessage.warning('请选择指定部门');
    return;
  }
  if (roleScopeForm.scopeType === 'CUSTOM_USER' && !roleScopeForm.targetUserId) {
    ElMessage.warning('请选择指定人员');
    return;
  }
  roleAuthSaving.value = true;
  try {
    const payload = {
      ...roleScopeForm,
      roleId: selectedRole.value.id,
    };
    if (editingRoleScopeId.value) {
      await updateRoleDataScope(editingRoleScopeId.value, payload);
    } else {
      await createRoleDataScope(payload);
    }
    ElMessage.success('数据权限已保存');
    resetRoleScopeForm();
    await reloadRoleDataScopes();
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '数据权限保存失败'));
  } finally {
    roleAuthSaving.value = false;
  }
}

async function removeRoleDataScope(row: DataScopeConfig) {
  await ElMessageBox.confirm('确认删除该角色数据权限规则？', '删除确认', { type: 'warning' });
  await deleteRoleDataScope(row.id);
  ElMessage.success('已删除');
  await reloadRoleDataScopes();
}

async function openUserDataScope(row: OrgUser) {
  selectedUser.value = row;
  userScopeVisible.value = true;
  userScopeLoading.value = true;
  userScopeSubordinateIds.value = [];
  userScopeRows.value = [];
  resetUserScopeForm();
  try {
    const [scope, scopeRows] = await Promise.all([
      fetchUserDataScope(row.id),
      authStore.hasPermission('api:system:data-scope-user-get') ? fetchPersonalDataScopes(row.id) : Promise.resolve([]),
    ]);
    userScopeSubordinateIds.value = scope.subordinateUserIds || [];
    userScopeRows.value = scopeRows;
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '人员数据权限加载失败'));
  } finally {
    userScopeLoading.value = false;
  }
}

function openUserRoles(row: OrgUser) {
  selectedUser.value = row;
  selectedUserRoleIds.value = roles.value
    .filter((role) => row.roleCodes?.includes(role.roleCode))
    .map((role) => role.id);
  userRoleVisible.value = true;
}

async function saveUserRoles() {
  if (!selectedUser.value) {
    return;
  }
  if (selectedUserRoleIds.value.length === 0) {
    ElMessage.warning('请至少选择一个角色');
    return;
  }
  userRoleSaving.value = true;
  try {
    await assignUserRoles({
      userId: selectedUser.value.id,
      roleIds: selectedUserRoleIds.value,
    });
    ElMessage.success('人员角色已保存');
    userRoleVisible.value = false;
    await loadUsers();
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '人员角色保存失败'));
  } finally {
    userRoleSaving.value = false;
  }
}

function resetUserScopeForm(row?: DataScopeConfig) {
  editingUserScopeId.value = row?.id;
  Object.assign(userScopeForm, {
    userId: selectedUser.value?.id,
    scopeType: row?.scopeType || 'CUSTOM_DEPT',
    deptId: row?.deptId,
    includeChildren: row?.includeChildren ?? true,
    targetUserId: row?.targetUserId,
    enabled: row?.enabled ?? true,
    remark: row?.remark || '',
  });
}

async function reloadUserDataScopes() {
  if (!selectedUser.value) {
    return;
  }
  userScopeRows.value = await fetchPersonalDataScopes(selectedUser.value.id);
}

async function saveUserDataScope() {
  if (!selectedUser.value) {
    return;
  }
  if (userScopeForm.scopeType === 'CUSTOM_DEPT' && !userScopeForm.deptId) {
    ElMessage.warning('请选择指定部门');
    return;
  }
  if (userScopeForm.scopeType === 'CUSTOM_USER' && !userScopeForm.targetUserId) {
    ElMessage.warning('请选择指定人员');
    return;
  }
  userScopeSaving.value = true;
  try {
    const payload = {
      ...userScopeForm,
      userId: selectedUser.value.id,
    };
    if (editingUserScopeId.value) {
      await updatePersonalDataScope(editingUserScopeId.value, payload);
    } else {
      await createPersonalDataScope(payload);
    }
    ElMessage.success('人员数据权限已保存');
    resetUserScopeForm();
    await reloadUserDataScopes();
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '人员数据权限保存失败'));
  } finally {
    userScopeSaving.value = false;
  }
}

async function removeUserDataScope(row: DataScopeConfig) {
  await ElMessageBox.confirm('确认删除该个人数据权限规则？', '删除确认', { type: 'warning' });
  await deletePersonalDataScope(row.id);
  ElMessage.success('已删除');
  await reloadUserDataScopes();
}

async function startFeishuOrgSync() {
  try {
    syncTask.value = await syncFeishuOrgAsync();
    ElMessage.success(`同步任务已提交：${syncTask.value.taskNo}`);
    startSyncPolling(syncTask.value.taskNo);
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '飞书组织同步任务提交失败'));
  }
}

function startSyncPolling(taskNo: string) {
  stopSyncPolling();
  syncPollingTimer.value = window.setInterval(async () => {
    try {
      syncTask.value = await fetchSyncTask(taskNo);
      if (!orgSyncing.value) {
        stopSyncPolling();
        if (syncTask.value.taskStatus === 'SUCCESS') {
          ElMessage.success('飞书组织同步完成');
          await loadAll();
        }
        if (syncTask.value.taskStatus === 'FAILED') {
          ElMessage.error(syncTask.value.failureReason || '飞书组织同步失败');
        }
      }
    } catch (error) {
      stopSyncPolling();
      ElMessage.error(getErrorMessage(error, '同步任务状态查询失败'));
    }
  }, 2000);
}

function stopSyncPolling() {
  if (syncPollingTimer.value) {
    window.clearInterval(syncPollingTimer.value);
    syncPollingTimer.value = undefined;
  }
}

onMounted(() => {
  syncActiveTab(route.path);
  void loadAll();
});

onBeforeUnmount(() => {
  stopSyncPolling();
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
        <h2 class="section-title">系统管理</h2>
        <p class="section-subtitle">菜单、接口权限、参数、字典、组织、用户和角色均接入真实系统/组织服务。</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadAll">刷新</el-button>
    </section>

    <section class="content-panel">
      <AppState
        v-if="errorMessage"
        :type="errorStatus === 403 ? 'forbidden' : 'error'"
        :description="errorMessage"
        @retry="loadAll"
      />
      <el-tabs v-else v-model="activeTab">
        <el-tab-pane label="菜单管理" name="menu">
          <div class="table-toolbar">
            <el-button v-if="authStore.hasPermission('api:system:menu-save')" type="primary" :icon="Plus" @click="openDrawer('menu')">新增菜单</el-button>
          </div>
          <el-table v-loading="loading" :data="menus" row-key="id" stripe>
            <el-table-column prop="menuName" label="菜单名称" min-width="180" />
            <el-table-column prop="menuCode" label="编码" width="140" />
            <el-table-column prop="path" label="路径" min-width="180" />
            <el-table-column prop="permissionCode" label="权限标识" min-width="180" />
            <el-table-column prop="sortNo" label="排序" width="80" />
            <el-table-column label="操作" width="170">
              <template #default="{ row }">
                <el-button size="small" :icon="Edit" :disabled="!authStore.hasPermission('api:system:menu-save')" @click="openDrawer('menu', row)">编辑</el-button>
                <el-button size="small" type="danger" :icon="Delete" :disabled="!authStore.hasPermission('api:system:menu-delete')" @click="confirmDelete('menu', row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="API 权限" name="api">
          <div class="table-toolbar">
            <el-input v-model="apiKeyword" clearable placeholder="接口编码、名称或路径" @change="loadAll" />
            <el-button v-if="authStore.hasPermission('api:system:api-permission-save')" type="primary" :icon="Plus" @click="openDrawer('api')">新增权限</el-button>
          </div>
          <el-table v-loading="loading" :data="apis" stripe>
            <el-table-column prop="apiCode" label="接口编码" min-width="180" />
            <el-table-column prop="apiName" label="接口名称" min-width="180" />
            <el-table-column prop="httpMethod" label="方法" width="90" />
            <el-table-column prop="apiPath" label="路径" min-width="240" show-overflow-tooltip />
            <el-table-column prop="permissionCode" label="权限标识" min-width="180" />
            <el-table-column label="操作" width="170">
              <template #default="{ row }">
                <el-button size="small" :icon="Edit" :disabled="!authStore.hasPermission('api:system:api-permission-save')" @click="openDrawer('api', row)">编辑</el-button>
                <el-button size="small" type="danger" :icon="Delete" :disabled="!authStore.hasPermission('api:system:api-permission-delete')" @click="confirmDelete('api', row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="参数管理" name="config">
          <div class="table-toolbar">
            <el-button v-if="authStore.hasPermission('api:system:config-save')" type="primary" :icon="Plus" @click="openDrawer('config')">新增参数</el-button>
          </div>
          <el-table v-loading="loading" :data="configs" stripe>
            <el-table-column prop="configKey" label="参数键" min-width="220" />
            <el-table-column prop="configValue" label="参数值" min-width="180" />
            <el-table-column prop="configDesc" label="说明" min-width="240" />
            <el-table-column label="操作" width="170">
              <template #default="{ row }">
                <el-button size="small" :icon="Edit" :disabled="!authStore.hasPermission('api:system:config-save')" @click="openDrawer('config', row)">编辑</el-button>
                <el-button size="small" type="danger" :icon="Delete" :disabled="!authStore.hasPermission('api:system:config-delete')" @click="confirmDelete('config', row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="字典管理" name="dict">
          <div class="table-toolbar">
            <el-input v-model="dictCode" clearable placeholder="字典编码" @change="loadAll" />
            <el-button v-if="authStore.hasPermission('api:system:dict-item-save')" type="primary" :icon="Plus" @click="openDrawer('dict')">新增字典项</el-button>
          </div>
          <el-table v-loading="loading" :data="dictItems" stripe>
            <el-table-column prop="dictCode" label="字典编码" min-width="160" />
            <el-table-column prop="dictName" label="字典名称" min-width="160" />
            <el-table-column prop="itemCode" label="项编码" min-width="160" />
            <el-table-column prop="itemName" label="项名称" min-width="160" />
            <el-table-column prop="sortNo" label="排序" width="90" />
            <el-table-column label="操作" width="170">
              <template #default="{ row }">
                <el-button size="small" :icon="Edit" :disabled="!authStore.hasPermission('api:system:dict-item-save')" @click="openDrawer('dict', row)">编辑</el-button>
                <el-button size="small" type="danger" :icon="Delete" :disabled="!authStore.hasPermission('api:system:dict-item-delete')" @click="confirmDelete('dict', row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="按钮管理" name="button">
          <el-alert
            type="info"
            :closable="false"
            show-icon
            title="按钮权限控制前端按钮显隐，真实接口安全仍由「API 权限」保障。每个敏感按钮背后都应有对应的 API 权限兜底。"
          />
          <div class="org-layout">
            <aside class="dept-tree-panel">
              <div class="dept-tree-panel__header">
                <strong>菜单归属</strong>
                <el-button link type="primary" @click="selectButtonMenu()">全部</el-button>
              </div>
              <el-tree
                v-loading="loading"
                :data="buttonMenuTree"
                node-key="id"
                highlight-current
                :props="{ label: 'menuName', children: 'children' }"
                @node-click="selectButtonMenu"
              >
                <template #default="{ data }">
                  <span class="dept-tree-node">
                    <span>{{ data.menuName }}</span>
                    <small>{{ data.menuCode }}</small>
                  </span>
                </template>
              </el-tree>
            </aside>

            <section class="org-users-panel">
              <div class="table-toolbar table-toolbar--between">
                <div>
                  <strong>{{ selectedButtonMenuName }}</strong>
                  <span class="muted">对应按钮 {{ filteredButtons.length }} 个</span>
                </div>
                <el-button
                  v-if="authStore.hasPermission('api:system:button-save')"
                  type="primary"
                  :icon="Plus"
                  @click="openDrawer('button')"
                >
                  新增按钮
                </el-button>
                <el-button
                  v-if="authStore.hasPermission('api:system:button-save')"
                  type="warning"
                  :icon="Refresh"
                  @click="batchInitButtons"
                >
                  批量初始化
                </el-button>
              </div>
              <el-table v-loading="loading" :data="filteredButtons" stripe>
                <el-table-column prop="menuName" label="按钮名称" min-width="160" />
                <el-table-column prop="menuCode" label="按钮编码" min-width="180" />
                <el-table-column prop="permissionCode" label="权限标识" min-width="200" show-overflow-tooltip />
                <el-table-column prop="sortNo" label="排序" width="90" />
                <el-table-column label="状态" width="90">
                  <template #default="{ row }">{{ statusText(row.menuStatus) }}</template>
                </el-table-column>
                <el-table-column label="操作" width="170">
                  <template #default="{ row }">
                    <el-button size="small" :icon="Edit" :disabled="!authStore.hasPermission('api:system:button-save')" @click="openDrawer('button', row)">编辑</el-button>
                    <el-button size="small" type="danger" :icon="Delete" :disabled="!authStore.hasPermission('api:system:button-delete')" @click="confirmDelete('button', row.id)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </section>
          </div>
        </el-tab-pane>

        <el-tab-pane label="组织管理" name="org">
          <div class="sync-panel">
            <div class="sync-panel__main">
              <strong>飞书组织架构同步</strong>
              <span class="muted">组织架构只允许从飞书同步，页面不提供手工新增、修改、删除组织。</span>
            </div>
            <el-button
              type="primary"
              :icon="Refresh"
              :loading="orgSyncing"
              :disabled="!authStore.hasPermission('api:system:org-sync-feishu')"
              @click="startFeishuOrgSync"
            >
              同步飞书组织架构
            </el-button>
          </div>
          <el-descriptions v-if="syncTask" class="sync-descriptions" :column="3" border>
            <el-descriptions-item label="任务ID">{{ syncTask.taskNo }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ syncStatusText(syncTask.taskStatus) }}</el-descriptions-item>
            <el-descriptions-item label="当前进度">{{ syncTask.currentStatus || '-' }}</el-descriptions-item>
            <el-descriptions-item label="部门">{{ syncTask.syncedDeptCount }} / {{ syncTask.totalDeptCount }}</el-descriptions-item>
            <el-descriptions-item label="人员">{{ syncTask.syncedUserCount }} / {{ syncTask.totalUserCount }}</el-descriptions-item>
            <el-descriptions-item label="失败">{{ syncTask.failedCount }}</el-descriptions-item>
          </el-descriptions>
          <div class="org-layout">
            <aside class="dept-tree-panel">
              <div class="dept-tree-panel__header">
                <strong>部门组织架构</strong>
                <el-button link type="primary" @click="selectDept()">全部</el-button>
              </div>
              <el-tree
                v-loading="loading"
                :data="depts"
                node-key="id"
                highlight-current
                :props="deptTreeProps"
                @node-click="selectDept"
              >
                <template #default="{ data }">
                  <span class="dept-tree-node">
                    <span>{{ data.deptName }}</span>
                    <small>
                      {{ deptTypeText(data.deptType) }} · {{ data.deptCode }}
                      <template v-if="data.childCount"> · 下级 {{ data.childCount }}</template>
                      <template v-if="data.syncStatus"> · {{ data.syncStatus }}</template>
                    </small>
                  </span>
                </template>
              </el-tree>
            </aside>

            <section class="org-users-panel">
              <div class="table-toolbar table-toolbar--between">
                <div>
                  <strong>{{ selectedDeptName }}</strong>
                  <span class="muted">对应人员 {{ orgUsers.length }} 人</span>
                </div>
                <el-input v-model="userKeyword" clearable placeholder="姓名、工号或手机号" @change="loadUsers" />
              </div>
              <el-table v-loading="loading" :data="pagedOrgUsers" stripe>
                <el-table-column prop="employeeNo" label="工号" width="120" />
                <el-table-column prop="username" label="姓名" width="120" />
                <el-table-column prop="deptName" label="部门" min-width="160" show-overflow-tooltip />
                <el-table-column prop="divisionName" label="事业部" min-width="150" show-overflow-tooltip />
                <el-table-column prop="officeName" label="办事处" min-width="150" show-overflow-tooltip />
                <el-table-column prop="positionName" label="职务" min-width="140" show-overflow-tooltip />
                <el-table-column prop="managerUsername" label="上级" width="120" />
                <el-table-column label="下级" min-width="180" show-overflow-tooltip>
                  <template #default="{ row }">{{ subordinateText(row.id) }}</template>
                </el-table-column>
                <el-table-column label="数据权限" width="160">
                  <template #default="{ row }">{{ userDataScopeText(row) }}</template>
                </el-table-column>
                <el-table-column prop="feishuUserId" label="飞书UserId" min-width="180" show-overflow-tooltip />
                <el-table-column prop="feishuOpenId" label="飞书OpenId" min-width="180" show-overflow-tooltip />
              </el-table>
              <el-pagination
                v-model:current-page="orgUserPage"
                v-model:page-size="orgUserPageSize"
                class="table-pagination"
                layout="total, sizes, prev, pager, next"
                :page-sizes="[10, 20, 50]"
                :total="orgUsers.length"
              />
            </section>
          </div>
        </el-tab-pane>

        <el-tab-pane label="用户管理" name="users">
          <div class="table-toolbar">
            <el-input v-model="userKeyword" clearable placeholder="姓名、工号或手机号" @change="loadUsers" />
          </div>
          <el-table v-loading="loading" :data="pagedUsers" stripe>
            <el-table-column prop="employeeNo" label="工号" width="120" />
            <el-table-column prop="username" label="姓名" width="130" />
            <el-table-column prop="mobile" label="手机号" min-width="140" />
            <el-table-column prop="deptName" label="部门" min-width="180" />
            <el-table-column prop="divisionName" label="事业部" min-width="160" show-overflow-tooltip />
            <el-table-column prop="officeName" label="办事处" min-width="160" show-overflow-tooltip />
            <el-table-column prop="positionName" label="职务" min-width="140" show-overflow-tooltip />
            <el-table-column prop="jobTitle" label="职位" min-width="140" show-overflow-tooltip />
            <el-table-column prop="managerUsername" label="直属上级" width="130" />
            <el-table-column label="直属下级" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">{{ subordinateText(row.id) }}</template>
            </el-table-column>
            <el-table-column label="数据权限" width="170">
              <template #default="{ row }">{{ userDataScopeText(row) }}</template>
            </el-table-column>
            <el-table-column prop="roleCodes" label="角色" min-width="220" show-overflow-tooltip>
              <template #default="{ row }">{{ (row.roleCodes || []).join(', ') || '-' }}</template>
            </el-table-column>
            <el-table-column prop="feishuUserId" label="飞书UserId" min-width="180" show-overflow-tooltip />
            <el-table-column prop="feishuOpenId" label="飞书OpenId" min-width="180" show-overflow-tooltip />
            <el-table-column prop="feishuUnionId" label="飞书UnionId" min-width="180" show-overflow-tooltip />
            <el-table-column prop="hrUserId" label="HR用户ID" min-width="140" show-overflow-tooltip />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">{{ statusText(row.userStatus) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="210" fixed="right">
              <template #default="{ row }">
                <el-button
                  size="small"
                  :icon="Edit"
                  :disabled="!authStore.hasPermission('api:system:assign-user-roles')"
                  @click="openUserRoles(row)"
                >
                  角色
                </el-button>
                <el-button
                  size="small"
                  :disabled="!authStore.hasPermission('api:system:assign-user-data-scope')"
                  @click="openUserDataScope(row)"
                >
                  数据权限
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="userPage"
            v-model:page-size="userPageSize"
            class="table-pagination"
            layout="total, sizes, prev, pager, next"
            :page-sizes="[10, 20, 50]"
            :total="users.length"
          />
        </el-tab-pane>

        <el-tab-pane label="角色/数据权限" name="roles">
          <div class="table-toolbar">
            <el-button type="primary" :icon="Plus" :disabled="!authStore.hasPermission('api:system:role-save')" @click="openRoleEdit()">新增角色</el-button>
          </div>
          <el-table v-loading="loading" :data="pagedRoles" stripe>
            <el-table-column prop="roleCode" label="角色编码" min-width="180" />
            <el-table-column prop="roleName" label="角色名称" min-width="160" />
            <el-table-column label="数据范围" width="130">
              <template #default="{ row }">{{ dataScopeText(row.dataScope) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">{{ statusText(row.roleStatus) }}</template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="220" show-overflow-tooltip />
            <el-table-column label="操作" width="230">
              <template #default="{ row }">
                <el-button size="small" :icon="Edit" :disabled="!authStore.hasPermission('api:system:role-save')" @click="openRoleEdit(row)">编辑</el-button>
                <el-button size="small" :icon="Edit" :disabled="!roleAuthAllowed" @click="openRoleAuth(row)">授权</el-button>
                <el-button size="small" type="danger" :disabled="!authStore.hasPermission('api:system:role-delete')" @click="confirmDeleteRole(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="rolePage"
            v-model:page-size="rolePageSize"
            class="table-pagination"
            layout="total, sizes, prev, pager, next"
            :page-sizes="[10, 20, 50]"
            :total="roles.length"
          />
        </el-tab-pane>
      </el-tabs>
    </section>

    <el-drawer v-model="drawerVisible" title="系统配置" size="520px">
      <el-form v-if="drawerType === 'menu'" label-position="top">
        <el-form-item label="父级ID"><el-input-number v-model="menuForm.parentId" :min="0" /></el-form-item>
        <el-form-item label="菜单编码"><el-input v-model="menuForm.menuCode" /></el-form-item>
        <el-form-item label="菜单名称"><el-input v-model="menuForm.menuName" /></el-form-item>
        <el-form-item label="菜单类型"><el-input-number v-model="menuForm.menuType" :min="1" :max="3" /></el-form-item>
        <el-form-item label="路径"><el-input v-model="menuForm.path" /></el-form-item>
        <el-form-item label="组件"><el-input v-model="menuForm.component" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="menuForm.icon" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="menuForm.permissionCode" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="menuForm.sortNo" :min="0" /></el-form-item>
      </el-form>

      <el-form v-if="drawerType === 'api'" label-position="top">
        <el-form-item label="接口编码"><el-input v-model="apiForm.apiCode" /></el-form-item>
        <el-form-item label="接口名称"><el-input v-model="apiForm.apiName" /></el-form-item>
        <el-form-item label="HTTP 方法"><el-select v-model="apiForm.httpMethod"><el-option label="GET" value="GET" /><el-option label="POST" value="POST" /><el-option label="DELETE" value="DELETE" /></el-select></el-form-item>
        <el-form-item label="接口路径"><el-input v-model="apiForm.apiPath" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="apiForm.permissionCode" /></el-form-item>
      </el-form>

      <el-form v-if="drawerType === 'config'" label-position="top">
        <el-form-item label="参数键"><el-input v-model="configForm.configKey" /></el-form-item>
        <el-form-item label="参数值"><el-input v-model="configForm.configValue" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="configForm.configDesc" type="textarea" :rows="3" /></el-form-item>
      </el-form>

      <el-form v-if="drawerType === 'dict'" label-position="top">
        <el-form-item label="字典编码"><el-input v-model="dictForm.dictCode" /></el-form-item>
        <el-form-item label="项编码"><el-input v-model="dictForm.itemCode" /></el-form-item>
        <el-form-item label="项名称"><el-input v-model="dictForm.itemName" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="dictForm.sortNo" :min="0" /></el-form-item>
      </el-form>

      <el-form v-if="drawerType === 'button'" label-position="top">
        <el-form-item label="所属菜单">
          <el-select v-model="buttonForm.parentId" filterable placeholder="选择按钮归属的菜单">
            <el-option
              v-for="menu in flatMenus"
              :key="menu.id"
              :label="`${menu.menuName} · ${menu.menuCode}`"
              :value="menu.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="按钮编码"><el-input v-model="buttonForm.menuCode" placeholder="WORK_PLAN_DELETE" /></el-form-item>
        <el-form-item label="按钮名称"><el-input v-model="buttonForm.menuName" placeholder="删除计划" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="buttonForm.permissionCode" placeholder="btn:work-plan:delete" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="buttonForm.sortNo" :min="0" /></el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="buttonForm.menuStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="drawerVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDrawer">保存</el-button>
      </template>
    </el-drawer>

    <el-dialog v-model="roleEditVisible" width="520px" title="角色管理">
      <el-form label-position="top">
        <el-form-item label="角色编码">
          <el-input v-model="roleForm.roleCode" placeholder="ROLE_..." />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="roleForm.roleName" />
        </el-form-item>
        <el-form-item label="角色类型">
          <el-select v-model="roleForm.roleType">
            <el-option label="系统角色" :value="1" />
            <el-option label="业务角色" :value="2" />
            <el-option label="管理角色" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="兼容数据范围">
          <el-select v-model="roleForm.dataScope">
            <el-option label="本人" :value="1" />
            <el-option label="本办事处" :value="2" />
            <el-option label="本事业部" :value="3" />
            <el-option label="全部" :value="4" />
            <el-option label="自定义" :value="5" />
            <el-option label="营销管理部" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="roleForm.roleStatus" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="roleForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleEditVisible = false">取消</el-button>
        <el-button type="primary" :loading="roleSaving" :disabled="!canManageRoles" @click="submitRole">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="roleAuthVisible" width="760px" title="角色授权">
      <div v-loading="roleAuthLoading" class="role-auth">
        <div class="role-auth__header">
          <strong>{{ selectedRole?.roleName || '-' }}</strong>
          <span>{{ selectedRole?.roleCode || '-' }}</span>
        </div>

        <el-tabs v-model="roleAuthTab">
          <el-tab-pane label="菜单与按钮" name="menus">
            <div class="role-auth__toolbar">
              <span>授权菜单、页面和按钮权限</span>
              <el-button
                type="primary"
                :loading="roleAuthSaving"
                :disabled="!authStore.hasPermission('api:system:role-assign-menus')"
                @click="saveRoleMenus"
              >
                保存菜单授权
              </el-button>
            </div>
            <el-tree
              ref="menuTreeRef"
              class="role-auth__tree"
              :data="menus"
              node-key="id"
              show-checkbox
              default-expand-all
              :props="{ label: 'menuName', children: 'children' }"
            >
              <template #default="{ data }">
                <span class="role-auth__tree-node">
                  <span>{{ data.menuName }}</span>
                  <small>{{ data.menuCode }} · {{ menuTypeText(data.menuType) }}</small>
                </span>
              </template>
            </el-tree>
          </el-tab-pane>

          <el-tab-pane label="接口权限" name="apis">
            <div class="role-auth__toolbar">
              <span>授权网关接口 permission-code</span>
              <el-button
                type="primary"
                :loading="roleAuthSaving"
                :disabled="!authStore.hasPermission('api:system:role-assign-apis')"
                @click="saveRoleApis"
              >
                保存接口授权
              </el-button>
            </div>
            <el-select
              v-model="roleApiIds"
              class="role-auth__select"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              placeholder="选择接口权限"
            >
              <el-option
                v-for="api in apis"
                :key="api.id"
                :label="`${api.apiName || api.apiCode} · ${api.permissionCode || api.apiCode}`"
                :value="api.id"
              />
            </el-select>
          </el-tab-pane>

          <el-tab-pane label="数据权限" name="scope">
            <div class="role-auth__toolbar">
              <span>角色可配置多条数据权限规则，默认只能向下可见。</span>
              <el-button type="primary" link @click="resetRoleScopeForm()">新增规则</el-button>
            </div>
            <el-table :data="roleScopeRows" stripe empty-text="未配置数据权限规则">
              <el-table-column label="权限范围" min-width="180">
                <template #default="{ row }">{{ scopeTypeText(row.scopeType) }}</template>
              </el-table-column>
              <el-table-column label="对象" min-width="180">
                <template #default="{ row }">{{ scopeTargetText(row) }}</template>
              </el-table-column>
              <el-table-column label="包含下级" width="100">
                <template #default="{ row }">{{ row.includeChildren ? '是' : '否' }}</template>
              </el-table-column>
              <el-table-column label="状态" width="90">
                <template #default="{ row }">{{ row.enabled ? '启用' : '禁用' }}</template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button size="small" :disabled="!canManageRoleDataScope" @click="resetRoleScopeForm(row)">编辑</el-button>
                  <el-button size="small" type="danger" :disabled="!canManageRoleDataScope" @click="removeRoleDataScope(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-form label-position="top" class="role-auth__form scope-form">
              <el-form-item label="数据范围">
                <el-select v-model="roleScopeForm.scopeType">
                  <el-option
                    v-for="option in scopeTypeOptions"
                    :key="option.value"
                    :label="`${option.value} · ${option.label}`"
                    :value="option.value"
                  />
                </el-select>
              </el-form-item>

              <el-form-item v-if="['CUSTOM_DEPT', 'DEPT', 'DEPT_AND_CHILDREN'].includes(roleScopeForm.scopeType)" label="指定部门">
                <el-select
                  v-model="roleScopeForm.deptId"
                  filterable
                  clearable
                  placeholder="不选则按用户主部门计算；指定部门规则必须选择"
                >
                  <el-option
                    v-for="dept in flatDepts"
                    :key="dept.id"
                    :label="`${dept.deptName} · ${dept.deptCode}`"
                    :value="dept.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item v-if="roleScopeForm.scopeType === 'CUSTOM_USER'" label="指定人员">
                <el-select v-model="roleScopeForm.targetUserId" filterable clearable placeholder="选择可见人员">
                  <el-option
                    v-for="user in users"
                    :key="user.id"
                    :label="`${user.username} · ${user.employeeNo}`"
                    :value="user.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="包含下级部门">
                <el-switch v-model="roleScopeForm.includeChildren" />
              </el-form-item>
              <el-form-item label="启用">
                <el-switch v-model="roleScopeForm.enabled" />
              </el-form-item>

              <el-button
                type="primary"
                :loading="roleAuthSaving"
                :disabled="!canManageRoleDataScope"
                @click="saveRoleDataScope"
              >
                {{ editingRoleScopeId ? '保存规则' : '新增规则' }}
              </el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="按钮授权" name="buttons">
            <div class="role-auth__toolbar">
              <span>勾选该角色可见的按钮，按钮控制前端显隐，接口安全由 API 权限保障。</span>
              <el-button
                type="primary"
                :loading="roleButtonSaving"
                :disabled="!authStore.hasPermission('api:system:role-assign-buttons')"
                @click="saveRoleButtons"
              >
                保存按钮授权
              </el-button>
            </div>
            <el-table
              :data="buttons"
              row-key="id"
              stripe
              empty-text="暂无按钮，请先在「按钮管理」中维护"
            >
              <el-table-column width="46">
                <template #default="{ row }">
                  <el-checkbox
                    :model-value="roleButtonIds.includes(row.id)"
                    @change="(value: boolean) => toggleRoleButton(row.id, value)"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="menuName" label="按钮名称" min-width="140" />
              <el-table-column prop="menuCode" label="按钮编码" min-width="160" />
              <el-table-column prop="permissionCode" label="权限标识" min-width="200" show-overflow-tooltip />
              <el-table-column label="所属菜单" min-width="160" show-overflow-tooltip>
                <template #default="{ row }">{{ menuNameOf(row.parentId) }}</template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>

    <el-dialog v-model="userScopeVisible" width="700px" title="人员数据权限">
      <div v-loading="userScopeLoading" class="role-auth">
        <div class="role-auth__header">
          <strong>{{ selectedUser?.username || '-' }}</strong>
          <span>{{ selectedUser?.employeeNo || '-' }}</span>
        </div>
        <el-alert
          class="scope-alert"
          type="info"
          :closable="false"
          show-icon
          title="默认规则：直属上级自动看到直属下级。这里仅配置额外可见部门或人员。"
        />
        <el-form label-position="top" class="role-auth__form">
          <el-form-item label="默认下级">
            <el-select
              v-model="userScopeSubordinateIds"
              multiple
              disabled
              collapse-tags
              collapse-tags-tooltip
              placeholder="无直属下级"
            >
              <el-option
                v-for="user in users.filter((item) => userScopeSubordinateIds.includes(item.id))"
                :key="user.id"
                :label="`${user.username} · ${user.employeeNo}`"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
        </el-form>
        <el-table :data="userScopeRows" stripe empty-text="未配置个人额外数据权限">
          <el-table-column label="权限范围" min-width="180">
            <template #default="{ row }">{{ scopeTypeText(row.scopeType) }}</template>
          </el-table-column>
          <el-table-column label="对象" min-width="180">
            <template #default="{ row }">{{ scopeTargetText(row) }}</template>
          </el-table-column>
          <el-table-column label="包含下级" width="100">
            <template #default="{ row }">{{ row.includeChildren ? '是' : '否' }}</template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
          <el-table-column label="状态" width="90">
            <template #default="{ row }">{{ row.enabled ? '启用' : '禁用' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" :disabled="!canManageUserDataScope" @click="resetUserScopeForm(row)">编辑</el-button>
              <el-button size="small" type="danger" :disabled="!canManageUserDataScope" @click="removeUserDataScope(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-form label-position="top" class="role-auth__form scope-form">
          <el-form-item label="额外权限范围">
            <el-select v-model="userScopeForm.scopeType">
              <el-option
                v-for="option in scopeTypeOptions"
                :key="option.value"
                :label="`${option.value} · ${option.label}`"
                :value="option.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item v-if="['CUSTOM_DEPT', 'DEPT', 'DEPT_AND_CHILDREN'].includes(userScopeForm.scopeType)" label="指定部门">
            <el-select v-model="userScopeForm.deptId" filterable clearable placeholder="选择可见部门">
              <el-option
                v-for="dept in flatDepts"
                :key="dept.id"
                :label="`${dept.deptName} · ${dept.deptCode}`"
                :value="dept.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item v-if="userScopeForm.scopeType === 'CUSTOM_USER'" label="指定人员">
            <el-select v-model="userScopeForm.targetUserId" filterable clearable placeholder="选择可见人员">
              <el-option
                v-for="user in users"
                :key="user.id"
                :label="`${user.username} · ${user.employeeNo}`"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="包含下级部门">
            <el-switch v-model="userScopeForm.includeChildren" />
          </el-form-item>
          <el-form-item label="启用">
            <el-switch v-model="userScopeForm.enabled" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="userScopeForm.remark" type="textarea" :rows="2" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="userScopeVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="userScopeSaving"
          :disabled="!canManageUserDataScope"
          @click="saveUserDataScope"
        >
          {{ editingUserScopeId ? '保存规则' : '新增规则' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="userRoleVisible" width="620px" title="人员角色配置">
      <div class="role-auth">
        <div class="role-auth__header">
          <strong>{{ selectedUser?.username || '-' }}</strong>
          <span>{{ selectedUser?.employeeNo || '-' }}</span>
        </div>
        <el-alert
          class="scope-alert"
          type="warning"
          :closable="false"
          show-icon
          title="飞书同步会按销售组织与职务自动刷新默认业务角色；这里用于人工校正测试账号或特殊人员。"
        />
        <el-select
          v-model="selectedUserRoleIds"
          class="role-auth__select"
          multiple
          filterable
          collapse-tags
          collapse-tags-tooltip
          placeholder="选择角色"
        >
          <el-option
            v-for="role in roles"
            :key="role.id"
            :label="`${role.roleName} · ${role.roleCode}`"
            :value="role.id"
          />
        </el-select>
      </div>
      <template #footer>
        <el-button @click="userRoleVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="userRoleSaving"
          :disabled="!authStore.hasPermission('api:system:assign-user-roles') || selectedUserRoleIds.length === 0"
          @click="saveUserRoles"
        >
          保存角色
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.table-toolbar {
  display: flex;
  gap: 10px;
  align-items: center;
  justify-content: flex-end;
  margin-bottom: 12px;
}

.table-toolbar--between {
  justify-content: space-between;
}

.table-toolbar .el-input {
  width: 280px;
}

.sync-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  padding: 12px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 6px;
}

.sync-panel__main {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 4px;
}

.sync-descriptions {
  margin-bottom: 12px;
}

.org-layout {
  display: grid;
  grid-template-columns: minmax(240px, 300px) minmax(0, 1fr);
  gap: 14px;
  align-items: start;
  height: calc(100vh - 230px);
  min-height: 520px;
}

.dept-tree-panel,
.org-users-panel {
  height: 100%;
  min-height: 0;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 6px;
  padding: 12px;
}

.dept-tree-panel {
  overflow-y: auto;
}

.org-users-panel {
  overflow: hidden;
}

.org-users-panel :deep(.el-table) {
  height: calc(100% - 92px);
}

.dept-tree-panel__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.dept-tree-node {
  display: inline-flex;
  min-width: 0;
  align-items: baseline;
  gap: 8px;
}

.dept-tree-node small,
.muted {
  color: var(--el-text-color-secondary);
}

.table-pagination {
  justify-content: flex-end;
  margin-top: 12px;
}

.scope-alert {
  margin-bottom: 14px;
}

.role-auth__header {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 12px;
}

.role-auth__header span,
.role-auth__tree-node small {
  color: var(--el-text-color-secondary);
}

.role-auth__toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.role-auth__tree {
  max-height: 420px;
  overflow: auto;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 6px;
  padding: 8px;
}

.role-auth__tree-node {
  display: inline-flex;
  align-items: baseline;
  gap: 8px;
  min-width: 0;
}

.role-auth__select,
.role-auth__form .el-select {
  width: 100%;
}

.scope-form {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid var(--el-border-color-lighter);
}

@media (max-width: 960px) {
  .org-layout {
    grid-template-columns: 1fr;
  }
}
</style>
