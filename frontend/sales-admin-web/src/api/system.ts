import { httpClient, unwrapResponse } from '@/api/http';
import type {
  ApiPermission,
  ButtonPermission,
  DataScopeConfig,
  DeptNode,
  DictItem,
  EffectiveDataScope,
  OrgRole,
  OrgUser,
  RolePermissionIds,
  SyncTask,
  SysConfig,
  SystemMenu,
  UserDataScope,
} from '@/types/api';

export interface MenuSavePayload {
  id?: number;
  parentId: number;
  menuCode: string;
  menuName: string;
  menuType: number;
  path?: string;
  component?: string;
  icon?: string;
  permissionCode?: string;
  sortNo?: number;
  visible?: number;
  menuStatus?: number;
}

export interface ApiPermissionSavePayload {
  id?: number;
  apiCode: string;
  apiName?: string;
  httpMethod?: string;
  apiPath: string;
  permissionCode?: string;
  apiStatus?: number;
}

export interface ConfigSavePayload {
  id?: number;
  configKey: string;
  configValue?: string;
  configDesc?: string;
  configStatus?: number;
}

export interface DictItemSavePayload {
  id?: number;
  dictCode: string;
  itemCode: string;
  itemName: string;
  sortNo?: number;
  itemStatus?: number;
}

export interface RoleMenuAssignPayload {
  roleId: number;
  menuIds: number[];
}

export interface RoleApiAssignPayload {
  roleId: number;
  apiIds: number[];
}

export interface ButtonSavePayload {
  id?: number;
  parentId: number;
  menuCode: string;
  menuName: string;
  permissionCode?: string;
  sortNo?: number;
  menuStatus?: number;
}

export interface RoleButtonAssignPayload {
  roleId: number;
  buttonIds: number[];
}

export interface RoleDataScopeAssignPayload {
  roleId: number;
  dataScope: string;
  deptIds?: number[];
  userIds?: number[];
}

export interface UserDataScopeAssignPayload {
  userId: number;
  deptIds?: number[];
  userIds?: number[];
}

export interface UserRoleAssignPayload {
  userId: number;
  roleIds: number[];
}

export interface RoleSavePayload {
  id?: number;
  roleCode: string;
  roleName: string;
  roleType?: number;
  dataScope?: number;
  roleStatus?: number;
  remark?: string;
}

export interface DataScopeConfigPayload {
  roleId?: number;
  userId?: number;
  scopeType: string;
  deptId?: number;
  includeChildren?: boolean;
  targetUserId?: number;
  enabled?: boolean;
  remark?: string;
}

export function fetchMenuTree() {
  return unwrapResponse<SystemMenu[]>(httpClient.get('/api/v1/menu/tree'));
}

export function saveMenu(payload: MenuSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/menu/save', payload));
}

export function deleteMenu(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/menu/delete/${id}`));
}

export function fetchApiPermissions(keyword = '') {
  return unwrapResponse<ApiPermission[]>(httpClient.get('/api/v1/api-permission/list', { params: { keyword } }));
}

export function saveApiPermission(payload: ApiPermissionSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/api-permission/save', payload));
}

export function deleteApiPermission(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/api-permission/delete/${id}`));
}

export function fetchConfigs() {
  return unwrapResponse<SysConfig[]>(httpClient.get('/api/v1/config/list'));
}

export function saveConfig(payload: ConfigSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/config/save', payload));
}

export function deleteConfig(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/config/delete/${id}`));
}

export function fetchDictItems(dictCode = '') {
  return unwrapResponse<DictItem[]>(httpClient.get('/api/v1/dict/list', { params: { dictCode } }));
}

export function saveDictItem(payload: DictItemSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/dict-item/save', payload));
}

export function deleteDictItem(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/dict-item/delete/${id}`));
}

export function fetchDeptTree() {
  return unwrapResponse<DeptNode[]>(httpClient.get('/api/v1/org/depts/tree'));
}

export function fetchSystemOrgTree() {
  return unwrapResponse<DeptNode[]>(httpClient.get('/api/v1/system/org/tree'));
}

export function fetchDeptChildren(parentId = 0) {
  return unwrapResponse<DeptNode[]>(httpClient.get('/api/v1/org/depts/children', { params: { parentId } }));
}

export function fetchOrgUsers(params: { keyword?: string; deptId?: number; userStatus?: number } = {}) {
  return unwrapResponse<OrgUser[]>(httpClient.get('/api/v1/org/users', { params }));
}

export function fetchSystemOrgUsers(params: { keyword?: string; deptId?: number; userStatus?: number } = {}) {
  return unwrapResponse<OrgUser[]>(httpClient.get('/api/v1/system/org/users', { params }));
}

export function fetchOrgRoles() {
  return unwrapResponse<OrgRole[]>(httpClient.get('/api/v1/org/roles'));
}

export function fetchRoleMenus(roleId: number) {
  return unwrapResponse<RolePermissionIds>(httpClient.get(`/api/v1/role/${roleId}/menus`));
}

export function assignRoleMenus(payload: RoleMenuAssignPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.post('/api/v1/role/assign-menus', payload));
}

export function fetchRoleApis(roleId: number) {
  return unwrapResponse<RolePermissionIds>(httpClient.get(`/api/v1/role/${roleId}/apis`));
}

export function assignRoleApis(payload: RoleApiAssignPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.post('/api/v1/role/assign-apis', payload));
}

/**
 * 查询按钮列表。
 *
 * @param menuId 所属菜单 ID，为空时返回全部启用按钮
 * @returns 按钮列表
 */
export function fetchButtons(menuId?: number) {
  return unwrapResponse<ButtonPermission[]>(httpClient.get('/api/v1/button/list', { params: { menuId } }));
}

export function saveButton(payload: ButtonSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/button/save', payload));
}

export function deleteButton(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/button/delete/${id}`));
}

export function fetchRoleButtons(roleId: number) {
  return unwrapResponse<RolePermissionIds>(httpClient.get(`/api/v1/role/${roleId}/buttons`));
}

export function assignRoleButtons(payload: RoleButtonAssignPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.post('/api/v1/role/assign-buttons', payload));
}

export function assignRoleDataScope(payload: RoleDataScopeAssignPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.post('/api/v1/role/assign-data-scope', payload));
}

export function fetchUserDataScope(userId: number) {
  return unwrapResponse<UserDataScope>(httpClient.get(`/api/v1/role/user-data-scope/${userId}`));
}

export function assignUserDataScope(payload: UserDataScopeAssignPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.post('/api/v1/role/assign-user-data-scope', payload));
}

export function assignUserRoles(payload: UserRoleAssignPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.post('/api/v1/role/assign-user-roles', payload));
}

export function saveRole(payload: RoleSavePayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/role/save', payload));
}

export function deleteRole(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/role/delete/${id}`));
}

export function fetchRoleDataScopes(roleId: number) {
  return unwrapResponse<DataScopeConfig[]>(httpClient.get(`/api/v1/system/data-scope/role/${roleId}`));
}

export function createRoleDataScope(payload: DataScopeConfigPayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/system/data-scope/role', payload));
}

export function updateRoleDataScope(id: number, payload: DataScopeConfigPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.put(`/api/v1/system/data-scope/role/${id}`, payload));
}

export function deleteRoleDataScope(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/system/data-scope/role/${id}`));
}

export function fetchPersonalDataScopes(userId: number) {
  return unwrapResponse<DataScopeConfig[]>(httpClient.get(`/api/v1/system/data-scope/user/${userId}`));
}

export function createPersonalDataScope(payload: DataScopeConfigPayload) {
  return unwrapResponse<{ id: number }>(httpClient.post('/api/v1/system/data-scope/user', payload));
}

export function updatePersonalDataScope(id: number, payload: DataScopeConfigPayload) {
  return unwrapResponse<{ success: boolean }>(httpClient.put(`/api/v1/system/data-scope/user/${id}`, payload));
}

export function deletePersonalDataScope(id: number) {
  return unwrapResponse<{ success: boolean }>(httpClient.delete(`/api/v1/system/data-scope/user/${id}`));
}

export function fetchCurrentEffectiveDataScope() {
  return unwrapResponse<EffectiveDataScope>(httpClient.get('/api/v1/system/data-scope/current'));
}

export function syncFeishuOrgAsync() {
  return unwrapResponse<SyncTask>(httpClient.post('/api/v1/system/org/sync-feishu'));
}

export function fetchSyncTask(taskNo: string) {
  return unwrapResponse<SyncTask>(httpClient.get(`/api/v1/system/org/sync-task/${taskNo}`));
}
