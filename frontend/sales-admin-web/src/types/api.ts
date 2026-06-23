/**
 * 后端统一响应结构，对齐 AGENTSV5.0 和第11部分 API 设计。
 */
export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T;
  traceId?: string;
}

export interface PageResult<T> {
  records: T[];
  total: number;
  pageNo: number;
  pageSize: number;
}

/**
 * 当前登录用户摘要，用于顶部栏、权限菜单和接口联调。
 */
export interface CurrentUser {
  id?: number;
  userId: number;
  employeeNo: string;
  username: string;
  mobile?: string;
  roleCodes: string[];
  deptId?: number;
  deptName?: string;
  divisionId?: number;
  officeId?: number;
  dataScope?: string;
}

/**
 * 当前登录用户权限摘要，由 auth-service 聚合菜单、按钮和接口权限。
 */
export interface PermissionSummary {
  roleList: string[];
  menuCodes: string[];
  buttonCodes: string[];
  apiPermissions: string[];
  dataScope: string;
}

/**
 * 登录接口返回结构，字段名兼容当前 auth-service 骨架。
 */
export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType?: string;
  expiresIn?: number;
  expireSeconds?: number;
  user?: CurrentUser;
  currentUser?: CurrentUser;
}

/**
 * 指标分类树节点。
 */
export interface IndicatorCategory {
  id: number;
  parentId?: number;
  categoryCode: string;
  categoryName: string;
  sortOrder?: number;
  children?: IndicatorCategory[];
}

/**
 * 指标库列表项，当前页面只展示基础字段，不提前实现复杂维护流程。
 */
export interface Indicator {
  id: number;
  indicatorCode: string;
  indicatorName: string;
  categoryId?: number;
  categoryName?: string;
  unit?: string;
  dataSource?: string;
  defaultWeight?: number;
  status?: string;
}

/**
 * 月度目标列表项，实际字段以后端目标服务 OpenAPI 为准。
 */
export interface MonthlyTarget {
  id: number;
  periodCode?: string;
  divisionId?: number;
  officeId?: number;
  userId?: number;
  indicatorId?: number;
  indicatorName?: string;
  categoryName?: string;
  unit?: string;
  targetValue?: number;
  actualValue?: number;
  achievementRate?: number;
  weight?: number;
  dataSource?: string;
  targetSource?: string;
  auditStatusCode?: number;
  auditStatus?: string;
  versionNo?: number;
  ownerName?: string;
  officeName?: string;
  divisionName?: string;
}

export interface WorkPlan {
  id: number;
  planNo: string;
  userId: number;
  employeeNo: string;
  divisionId?: number;
  officeId?: number;
  planDate: string;
  workType?: string;
  planContent: string;
  planStatus: string;
  submitTime?: string;
  approveUserId?: number;
  approveTime?: string;
  rejectReason?: string;
}

export interface WorkResult {
  id: number;
  resultNo: string;
  planId: number;
  userId: number;
  employeeNo?: string;
  divisionId?: number;
  officeId?: number;
  resultDate: string;
  resultContent?: string;
  actualContent?: string;
  completionStatus?: number;
  auditStatus: string;
  auditUserId?: number;
  auditTime?: string;
  auditRemark?: string;
}

export interface DailyReport {
  id: number;
  reportNo: string;
  userId: number;
  reportDate: string;
  summary?: string;
  reportStatus: string;
}

export interface DailyReportSavePayload {
  id?: number;
  reportNo: string;
  userId: number;
  employeeNo: string;
  divisionId?: number;
  officeId?: number;
  reportDate: string;
  workSummary: string;
  reportStatus: number;
}

export interface WeeklyReport {
  id: number;
  reportNo: string;
  periodCode: string;
  userId: number;
  weekStartDate?: string;
  weekEndDate?: string;
  workSummary?: string;
  targetSummary?: string;
  reportStatus?: string;
}

export interface Evaluation {
  id: number;
  planId: number;
  resultId: number;
  evaluatedUserId: number;
  evaluatorUserId: number;
  evaluationDate: string;
  advantage?: string;
  problem?: string;
  suggestion?: string;
  tomorrowRequirement?: string;
  evaluationContent?: string;
  aiGenerated?: number;
  evaluationStatus?: number;
}

export interface Score {
  id: number;
  scorePeriod: number;
  periodCode: string;
  userId: number;
  planScore: number;
  resultScore: number;
  targetScore: number;
  projectScore: number;
  totalScore: number;
  finalScore: number;
  scoreStatus: number;
}

export interface PointSummary {
  pointPeriod?: string;
  userId?: number;
  employeeNo?: string;
  divisionId?: number;
  officeId?: number;
  earnedPoints?: number;
  deductedPoints?: number;
  totalPoints?: number;
  detailCount?: number;
  latestPointTime?: string;
}

export interface PointDetail {
  id: number;
  pointNo: string;
  userId: number;
  employeeNo?: string;
  divisionId?: number;
  officeId?: number;
  pointPeriod: string;
  pointDate: string;
  pointType: string;
  pointDirection: number;
  pointValue: number;
  bizType: string;
  bizId: number;
  sourceScoreId?: number;
  reason?: string;
  remark?: string;
}

export interface Ranking {
  id: number;
  periodCode: string;
  rankingType: string;
  scopeType: number;
  scopeId: number;
  scopeName: string;
  parentScopeId?: number;
  rankNo: number;
  scoreValue: number;
  compareRate?: number;
  snapshotDate?: string;
}

export interface RankingRefreshResult {
  periodCode: string;
  rankingType: string;
  snapshotDate: string;
  refreshedCount: number;
}

export interface DashboardOverview {
  totalTargetValue: number;
  totalActualValue: number;
  targetAchievementRate: number;
  targetCount: number;
  pendingPlanCount: number;
  pendingResultCount: number;
  scoreCount: number;
  rankingCount: number;
}

export interface ApprovalTask {
  id: number;
  instanceId: number;
  instanceNo: string;
  title: string;
  bizType: string;
  bizId: number;
  nodeNo?: number;
  nodeName?: string;
  approverUserId?: number;
  approverRoleCode?: string;
  approveStatus: number;
  approveComment?: string;
  approveTime?: string;
  createTime?: string;
}

export interface ApprovalFlowConfig {
  id: number;
  flowCode: string;
  flowName: string;
  bizType: string;
  scopeType: number;
  scopeId: number;
  nodeConfigJson?: string;
  flowStatus: number;
  remark?: string;
  updateTime?: string;
}

export interface SystemMenu {
  id: number;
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
  children?: SystemMenu[];
}

export interface ApiPermission {
  id: number;
  apiCode: string;
  apiName?: string;
  httpMethod?: string;
  apiPath: string;
  permissionCode?: string;
  apiStatus?: number;
}

/**
 * 按钮权限节点，对应 sys_menu 中 menu_type=3 的记录。
 *
 * 按钮独立于菜单导航树，前端按 permissionCode 控制按钮显隐。
 */
export interface ButtonPermission {
  id: number;
  parentId: number;
  menuCode: string;
  menuName: string;
  permissionCode?: string;
  sortNo?: number;
  menuStatus?: number;
}

export interface SysConfig {
  id: number;
  configKey: string;
  configValue?: string;
  configDesc?: string;
  configStatus?: number;
}

export interface DictItem {
  id?: number;
  dictCode: string;
  dictName?: string;
  itemCode: string;
  itemName: string;
  sortNo?: number;
  itemStatus?: number;
}

export interface DeptNode {
  id: number;
  deptCode: string;
  deptName: string;
  parentId: number;
  deptType: number;
  leaderUserId?: number;
  sortNo?: number;
  deptStatus?: number;
  sourceType?: string;
  feishuDeptId?: string;
  parentFeishuDeptId?: string;
  hrDeptId?: string;
  syncStatus?: string;
  lastSyncTime?: string;
  childCount?: number;
  children?: DeptNode[];
}

export interface OrgUser {
  id: number;
  employeeNo: string;
  username: string;
  mobile?: string;
  email?: string;
  positionName?: string;
  jobTitle?: string;
  deptId?: number;
  deptName?: string;
  divisionId?: number;
  divisionName?: string;
  officeId?: number;
  officeName?: string;
  managerUserId?: number;
  managerUsername?: string;
  feishuUserId?: string;
  feishuOpenId?: string;
  feishuUnionId?: string;
  hrUserId?: string;
  userStatus?: number;
  roleCodes?: string[];
}

export interface OrgRole {
  id: number;
  roleCode: string;
  roleName: string;
  roleType?: number;
  dataScope?: number;
  roleStatus?: number;
  remark?: string;
}

export interface RolePermissionIds {
  roleId: number;
  ids: number[];
}

export interface UserDataScope {
  userId: number;
  deptIds: number[];
  userIds: number[];
  subordinateUserIds: number[];
}

export interface DataScopeConfig {
  id: number;
  roleId?: number;
  userId?: number;
  scopeType: string;
  deptId?: number;
  deptName?: string;
  includeChildren?: boolean;
  targetUserId?: number;
  targetUsername?: string;
  enabled?: boolean;
  remark?: string;
}

export interface EffectiveDataScope {
  userId: number;
  allData: boolean;
  scopeTypes: string[];
  visibleDeptIds: number[];
  visibleUserIds: number[];
}

export interface SyncTask {
  taskNo: string;
  taskType: string;
  taskStatus: string;
  totalDeptCount: number;
  syncedDeptCount: number;
  totalUserCount: number;
  syncedUserCount: number;
  failedCount: number;
  currentStatus?: string;
  failureReason?: string;
  startTime?: string;
  endTime?: string;
}

export interface FeishuConfigStatus {
  mode: string;
  endpoint: string;
  appIdConfigured: boolean;
  appSecretConfigured: boolean;
}

export interface FeishuContactSyncResult {
  mode: string;
  departmentsFetched: number;
  usersFetched: number;
  skippedUsers: number;
  failureReasons: string[];
  deptCreated: number;
  deptUpdated: number;
  userCreated: number;
  userUpdated: number;
}

export interface FeishuMessageRecord {
  id: number;
  receiverUserId?: number;
  title: string;
  content?: string;
  sendStatus?: number;
  createTime?: string;
}

export interface FeishuWikiSyncLog {
  id: number;
  syncNo: string;
  syncType: string;
  docId?: number;
  syncStatus?: number;
  startTime?: string;
  endTime?: string;
}
