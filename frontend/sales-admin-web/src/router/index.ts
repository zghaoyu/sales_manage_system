import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';

import { useAuthStore } from '@/stores/auth';

const coveragePage = () => import('@/views/coverage/OperationalCoverageView.vue');
const salesManagementPage = () => import('@/views/sales-management/SalesManagementOpsView.vue');

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true },
  },
  {
    path: '/forbidden',
    name: 'forbidden',
    component: () => import('@/views/ForbiddenView.vue'),
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    children: [
      {
        path: '',
        redirect: '/dashboard',
      },
      {
        path: 'workbench',
        redirect: '/dashboard',
        meta: { menuCode: 'PC_WORKBENCH' },
      },
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '销售管理总控中心', menuCode: 'PC_WORKBENCH' },
      },
      {
        path: 'target',
        redirect: '/target/indicators',
        meta: { menuCode: 'PC_TARGET' },
      },
      {
        path: 'target/indicators',
        name: 'target-indicators',
        component: () => import('@/views/target/IndicatorListView.vue'),
        meta: { title: '指标库', menuCode: 'PC_TARGET_INDICATORS' },
      },
      {
        path: 'target/monthly',
        name: 'target-monthly',
        component: () => import('@/views/target/TargetMonthlyView.vue'),
        meta: { title: '月度目标', menuCode: 'PC_TARGET_MONTHLY' },
      },
      {
        path: 'process',
        name: 'process',
        component: () => import('@/views/process/WorkProcessView.vue'),
        meta: { title: '工作过程', menuCode: 'PC_PROCESS' },
      },
      {
        path: 'process/plans',
        name: 'process-plans',
        component: () => import('@/views/process/WorkProcessView.vue'),
        meta: { title: '工作计划', menuCode: 'PC_PROCESS_PLANS' },
      },
      {
        path: 'process/results',
        name: 'process-results',
        component: () => import('@/views/process/WorkProcessView.vue'),
        meta: { title: '工作结果', menuCode: 'PC_PROCESS_RESULTS' },
      },
      {
        path: 'report/daily',
        name: 'report-daily',
        component: () => import('@/views/report/ReportCenterView.vue'),
        meta: { title: '日报', menuCode: 'PC_REPORT_DAILY' },
      },
      {
        path: 'report/weekly',
        name: 'report-weekly',
        component: () => import('@/views/report/ReportCenterView.vue'),
        meta: { title: '周报', menuCode: 'PC_REPORT_WEEKLY' },
      },
      {
        path: 'evaluation',
        name: 'evaluation',
        component: () => import('@/views/evaluation/EvaluationScoreView.vue'),
        meta: { title: '评价评分', menuCode: 'PC_EVALUATION' },
      },
      {
        path: 'evaluation/evaluations',
        name: 'evaluation-evaluations',
        component: () => import('@/views/evaluation/EvaluationScoreView.vue'),
        meta: { title: '评价', menuCode: 'PC_EVALUATION_LIST' },
      },
      {
        path: 'evaluation/scores',
        name: 'evaluation-scores',
        component: () => import('@/views/evaluation/EvaluationScoreView.vue'),
        meta: { title: '评分', menuCode: 'PC_SCORE_LIST' },
      },
      {
        path: 'evaluation/points',
        name: 'evaluation-points',
        component: () => import('@/views/evaluation/EvaluationScoreView.vue'),
        meta: { title: '积分', menuCode: 'PC_POINTS' },
      },
      {
        path: 'ranking',
        name: 'ranking',
        component: () => import('@/views/evaluation/EvaluationScoreView.vue'),
        meta: { title: '排行榜', menuCode: 'PC_RANKING' },
      },
      {
        path: 'analytics',
        name: 'analytics',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '分析看板', menuCode: 'PC_DASHBOARD_ANALYTICS' },
      },
      {
        path: 'division-director',
        name: 'division-director',
        component: () => import('@/views/division-director/DivisionDirectorOpsView.vue'),
        meta: { title: '事业部总监驾驶舱', menuCode: 'PC_DIVISION_DIRECTOR' },
      },
      {
        path: 'division-director/office-ranking',
        name: 'division-director-office-ranking',
        component: () => import('@/views/division-director/DivisionDirectorOpsView.vue'),
        meta: { title: '事业部办事处排行', menuCode: 'PC_DIVISION_DIRECTOR' },
      },
      {
        path: 'workflow',
        name: 'workflow',
        component: () => import('@/views/workflow/WorkflowCenterView.vue'),
        meta: { title: '审批中心', menuCode: 'PC_WORKFLOW' },
      },
      {
        path: 'feishu',
        name: 'feishu',
        component: () => import('@/views/feishu/FeishuContactSyncView.vue'),
        meta: { title: '飞书集成', menuCode: 'PC_FEISHU' },
      },
      {
        path: 'feishu/contact-sync',
        name: 'feishu-contact-sync',
        component: () => import('@/views/feishu/FeishuContactSyncView.vue'),
        meta: { title: '飞书组织同步结果', menuCode: 'PC_FEISHU_CONTACT_SYNC' },
      },
      {
        path: 'system',
        name: 'system',
        component: () => import('@/views/system/SystemAdminView.vue'),
        meta: { title: '系统管理', menuCode: 'PC_SYSTEM' },
      },
      {
        path: 'system/org',
        name: 'system-org',
        component: () => import('@/views/system/SystemAdminView.vue'),
        meta: { title: '组织管理', menuCode: 'PC_SYSTEM_ORG' },
      },
      {
        path: 'system/users',
        name: 'system-users',
        component: () => import('@/views/system/SystemAdminView.vue'),
        meta: { title: '人员管理', menuCode: 'PC_SYSTEM_USERS' },
      },
      {
        path: 'system/roles',
        name: 'system-roles',
        component: () => import('@/views/system/SystemAdminView.vue'),
        meta: { title: '角色权限', menuCode: 'PC_SYSTEM_ROLES' },
      },
      {
        path: 'office-manager/dashboard',
        name: 'office-manager-dashboard',
        component: coveragePage,
        meta: { title: '办事处经理首页驾驶舱', menuCode: 'PC_OFFICE_MANAGER_DASHBOARD', coverageRole: '办事处经理PC端', coverageDomain: '经营驾驶舱', coverageStatus: 'PARTIAL_API' },
      },
      {
        path: 'office-manager/team',
        name: 'office-manager-team',
        component: coveragePage,
        meta: { title: '办事处经理团队成员', menuCode: 'PC_OFFICE_MANAGER_TEAM', coverageRole: '办事处经理PC端', coverageDomain: '团队管理', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/member-profile',
        name: 'office-manager-member-profile',
        component: coveragePage,
        meta: { title: '办事处经理成员画像', menuCode: 'PC_OFFICE_MANAGER_MEMBER_PROFILE', coverageRole: '办事处经理PC端', coverageDomain: '团队管理', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'office-manager/pending-plans',
        name: 'office-manager-pending-plans',
        component: coveragePage,
        meta: { title: '办事处经理待审核计划', menuCode: 'PC_OFFICE_MANAGER_PENDING_PLANS', coverageRole: '办事处经理PC端', coverageDomain: '计划审核', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/plan-detail',
        name: 'office-manager-plan-detail',
        component: coveragePage,
        meta: { title: '办事处经理计划详情', menuCode: 'PC_OFFICE_MANAGER_PLAN_DETAIL', coverageRole: '办事处经理PC端', coverageDomain: '计划审核', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/plan-change-approval',
        name: 'office-manager-plan-change-approval',
        component: coveragePage,
        meta: { title: '办事处经理计划变更审批', menuCode: 'PC_OFFICE_MANAGER_PLAN_CHANGE_APPROVAL', coverageRole: '办事处经理PC端', coverageDomain: '审批流', coverageStatus: 'PARTIAL_API' },
      },
      {
        path: 'office-manager/result-audit',
        name: 'office-manager-result-audit',
        component: coveragePage,
        meta: { title: '办事处经理结果审核', menuCode: 'PC_OFFICE_MANAGER_RESULT_AUDIT', coverageRole: '办事处经理PC端', coverageDomain: '结果审核', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/daily-evaluation',
        name: 'office-manager-daily-evaluation',
        component: coveragePage,
        meta: { title: '办事处经理每日评价', menuCode: 'PC_OFFICE_MANAGER_DAILY_EVALUATION', coverageRole: '办事处经理PC端', coverageDomain: '评价评分', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/weekly-score',
        name: 'office-manager-weekly-score',
        component: coveragePage,
        meta: { title: '办事处经理周评分', menuCode: 'PC_OFFICE_MANAGER_WEEKLY_SCORE', coverageRole: '办事处经理PC端', coverageDomain: '评价评分', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/target-achievement',
        name: 'office-manager-target-achievement',
        component: coveragePage,
        meta: { title: '办事处经理目标达成中心', menuCode: 'PC_OFFICE_MANAGER_TARGET_ACHIEVEMENT', coverageRole: '办事处经理PC端', coverageDomain: '目标管理', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/product-analysis',
        name: 'office-manager-product-analysis',
        component: coveragePage,
        meta: { title: '办事处经理产品分析', menuCode: 'PC_OFFICE_MANAGER_PRODUCT_ANALYSIS', coverageRole: '办事处经理PC端', coverageDomain: '经营分析', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'office-manager/key-projects',
        name: 'office-manager-key-projects',
        component: coveragePage,
        meta: { title: '办事处经理重点项目驾驶舱', menuCode: 'PC_OFFICE_MANAGER_KEY_PROJECTS', coverageRole: '办事处经理PC端', coverageDomain: '重点项目', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'office-manager/exceptions',
        name: 'office-manager-exceptions',
        component: coveragePage,
        meta: { title: '办事处经理异常中心', menuCode: 'PC_OFFICE_MANAGER_EXCEPTIONS', coverageRole: '办事处经理PC端', coverageDomain: '异常预警', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'office-manager/star-employees',
        name: 'office-manager-star-employees',
        component: coveragePage,
        meta: { title: '办事处经理明星员工', menuCode: 'PC_OFFICE_MANAGER_STAR_EMPLOYEES', coverageRole: '办事处经理PC端', coverageDomain: '团队激励', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'office-manager/daily-reports',
        name: 'office-manager-daily-reports',
        component: coveragePage,
        meta: { title: '办事处经理日报广场', menuCode: 'PC_OFFICE_MANAGER_DAILY_REPORTS', coverageRole: '办事处经理PC端', coverageDomain: '日报', coverageStatus: 'PARTIAL_API' },
      },
      {
        path: 'office-manager/weekly-summary',
        name: 'office-manager-weekly-summary',
        component: coveragePage,
        meta: { title: '办事处经理周总结', menuCode: 'PC_OFFICE_MANAGER_WEEKLY_SUMMARY', coverageRole: '办事处经理PC端', coverageDomain: '周总结', coverageStatus: 'PARTIAL_API' },
      },
      {
        path: 'office-manager/business-analysis',
        name: 'office-manager-business-analysis',
        component: coveragePage,
        meta: { title: '办事处经理经营分析', menuCode: 'PC_OFFICE_MANAGER_BUSINESS_ANALYSIS', coverageRole: '办事处经理PC端', coverageDomain: '经营分析', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'office-manager/ai-coach',
        name: 'office-manager-ai-coach',
        component: coveragePage,
        meta: { title: '办事处经理AI管理教练', menuCode: 'PC_OFFICE_MANAGER_AI_COACH', coverageRole: '办事处经理PC端', coverageDomain: 'AI管理', coverageStatus: 'EXPLICIT_MOCK' },
      },
      {
        path: 'office-manager/messages',
        name: 'office-manager-messages',
        component: coveragePage,
        meta: { title: '办事处经理消息中心', menuCode: 'PC_OFFICE_MANAGER_MESSAGES', coverageRole: '办事处经理PC端', coverageDomain: '消息', coverageStatus: 'REAL_API' },
      },
      {
        path: 'office-manager/profile',
        name: 'office-manager-profile',
        component: coveragePage,
        meta: { title: '办事处经理个人中心', menuCode: 'PC_OFFICE_MANAGER_PROFILE', coverageRole: '办事处经理PC端', coverageDomain: '个人中心', coverageStatus: 'REAL_API' },
      },
      {
        path: 'marketing',
        redirect: '/marketing/dashboard',
        meta: { title: '营销管理', menuCode: 'PC_MARKETING' },
      },
      {
        path: 'marketing/dashboard',
        name: 'marketing-dashboard',
        component: salesManagementPage,
        meta: { title: '营销管理监督看板', menuCode: 'PC_SALES_MANAGEMENT_OFFICE_SUPERVISION', coverageRole: '营销管理部PC端', coverageDomain: '监督管理', coverageStatus: 'REAL_API' },
      },
      {
        path: 'marketing/key-project-supervision',
        name: 'marketing-key-project-supervision',
        component: salesManagementPage,
        meta: { title: '营销管理部重点项目监督', menuCode: 'PC_SALES_MANAGEMENT_KEY_PROJECT_SUPERVISION', coverageRole: '营销管理部PC端', coverageDomain: '重点项目', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'marketing/actual-review',
        name: 'marketing-actual-review',
        component: salesManagementPage,
        meta: { title: '营销管理部实际达成审核', menuCode: 'PC_SALES_MANAGEMENT_EXCEPTIONS', coverageRole: '营销管理部PC端', coverageDomain: '实际达成审核', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'marketing/report-center',
        name: 'marketing-report-center',
        component: salesManagementPage,
        meta: { title: '营销管理部汇报导出', menuCode: 'PC_SALES_MANAGEMENT_CHAIRMAN_REPORT', coverageRole: '营销管理部PC端', coverageDomain: '汇报导出', coverageStatus: 'PARTIAL_API' },
      },
      {
        path: 'sales-management/office-supervision',
        name: 'sales-management-office-supervision',
        component: salesManagementPage,
        meta: { title: '营销管理部办事处监督', menuCode: 'PC_SALES_MANAGEMENT_OFFICE_SUPERVISION', coverageRole: '营销管理部PC端', coverageDomain: '监督管理', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'sales-management/division-pk',
        name: 'sales-management-division-pk',
        component: salesManagementPage,
        meta: { title: '营销管理部事业部PK', menuCode: 'PC_SALES_MANAGEMENT_DIVISION_PK', coverageRole: '营销管理部PC端', coverageDomain: '排名PK', coverageStatus: 'REAL_API' },
      },
      {
        path: 'sales-management/office-pk',
        name: 'sales-management-office-pk',
        component: salesManagementPage,
        meta: { title: '营销管理部办事处PK', menuCode: 'PC_SALES_MANAGEMENT_OFFICE_PK', coverageRole: '营销管理部PC端', coverageDomain: '排名PK', coverageStatus: 'REAL_API' },
      },
      {
        path: 'sales-management/manager-pk',
        name: 'sales-management-manager-pk',
        component: salesManagementPage,
        meta: { title: '营销管理部经理PK', menuCode: 'PC_SALES_MANAGEMENT_MANAGER_PK', coverageRole: '营销管理部PC端', coverageDomain: '排名PK', coverageStatus: 'REAL_API' },
      },
      {
        path: 'sales-management/director-pk',
        name: 'sales-management-director-pk',
        component: salesManagementPage,
        meta: { title: '营销管理部销售主任PK', menuCode: 'PC_SALES_MANAGEMENT_DIRECTOR_PK', coverageRole: '营销管理部PC端', coverageDomain: '排名PK', coverageStatus: 'REAL_API' },
      },
      {
        path: 'sales-management/key-project-supervision',
        name: 'sales-management-key-project-supervision',
        component: salesManagementPage,
        meta: { title: '营销管理部重点项目监督', menuCode: 'PC_SALES_MANAGEMENT_KEY_PROJECT_SUPERVISION', coverageRole: '营销管理部PC端', coverageDomain: '重点项目', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'sales-management/exceptions',
        name: 'sales-management-exceptions',
        component: salesManagementPage,
        meta: { title: '营销管理部异常预警', menuCode: 'PC_SALES_MANAGEMENT_EXCEPTIONS', coverageRole: '营销管理部PC端', coverageDomain: '异常预警', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'sales-management/supervision-tasks',
        name: 'sales-management-supervision-tasks',
        component: salesManagementPage,
        meta: { title: '营销管理部督办中心', menuCode: 'PC_SALES_MANAGEMENT_SUPERVISION_TASKS', coverageRole: '营销管理部PC端', coverageDomain: '督办', coverageStatus: 'PENDING_API' },
      },
      {
        path: 'sales-management/chairman-report',
        name: 'sales-management-chairman-report',
        component: salesManagementPage,
        meta: { title: '营销管理部董事长汇报', menuCode: 'PC_SALES_MANAGEMENT_CHAIRMAN_REPORT', coverageRole: '营销管理部PC端', coverageDomain: '董事长汇报', coverageStatus: 'PARTIAL_API' },
      },
      {
        path: 'sales-management/ai-inspector',
        name: 'sales-management-ai-inspector',
        component: salesManagementPage,
        meta: { title: '营销管理部AI督察官', menuCode: 'PC_SALES_MANAGEMENT_AI_INSPECTOR', coverageRole: '营销管理部PC端', coverageDomain: 'AI督察', coverageStatus: 'EXPLICIT_MOCK' },
      },
      {
        path: 'sales-management/ai-analyst',
        name: 'sales-management-ai-analyst',
        component: salesManagementPage,
        meta: { title: '营销管理部AI经营分析师', menuCode: 'PC_SALES_MANAGEMENT_AI_ANALYST', coverageRole: '营销管理部PC端', coverageDomain: 'AI分析', coverageStatus: 'EXPLICIT_MOCK' },
      },
      {
        path: 'sales-management/messages',
        name: 'sales-management-messages',
        component: salesManagementPage,
        meta: { title: '营销管理部消息中心', menuCode: 'PC_SALES_MANAGEMENT_MESSAGES', coverageRole: '营销管理部PC端', coverageDomain: '消息', coverageStatus: 'REAL_API' },
      },
      {
        path: 'sales-management/profile',
        name: 'sales-management-profile',
        component: salesManagementPage,
        meta: { title: '营销管理部个人中心', menuCode: 'PC_SALES_MANAGEMENT_PROFILE', coverageRole: '营销管理部PC端', coverageDomain: '个人中心', coverageStatus: 'REAL_API' },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

function httpStatus(error: unknown) {
  return (error as { response?: { status?: number } })?.response?.status;
}

router.beforeEach(async (to) => {
  const authStore = useAuthStore();
  if (to.meta.public) {
    return true;
  }
  if (!authStore.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } };
  }
  try {
    await authStore.hydrateCurrentUser();
    await authStore.hydratePermissions();
  } catch (error) {
    const status = httpStatus(error);
    if (status === 401) {
      return { name: 'login', query: { redirect: to.fullPath } };
    }
    if (status === 403) {
      authStore.clearSession();
      return { name: 'login', query: { redirect: to.fullPath, reason: 'permission' } };
    }
    return true;
  }
  if (to.name === 'forbidden') {
    return true;
  }
  const menuCode = typeof to.meta.menuCode === 'string' ? to.meta.menuCode : '';
  if (menuCode && authStore.permissionLoaded && !authStore.hasMenu(menuCode)) {
    const fallbackPath = authStore.firstAuthorizedPath;
    if (fallbackPath !== to.fullPath) {
      return fallbackPath;
    }
    return { name: 'forbidden' };
  }
  return true;
});

export default router;
