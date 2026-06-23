export interface AdminMenuItem {
  code: string;
  title: string;
  path: string;
  icon: string;
  children?: AdminMenuItem[];
}

export const adminMenuRegistry: AdminMenuItem[] = [
  {
    code: 'PC_WORKBENCH',
    title: '首页',
    path: '/dashboard',
    icon: 'HomeFilled',
  },
  {
    code: 'PC_TARGET',
    title: '目标管理',
    path: '/target',
    icon: 'Aim',
    children: [
      {
        code: 'PC_TARGET_INDICATORS',
        title: '指标库',
        path: '/target/indicators',
        icon: 'Aim',
      },
      {
        code: 'PC_TARGET_MONTHLY',
        title: '月度目标',
        path: '/target/monthly',
        icon: 'Aim',
      },
    ],
  },
  {
    code: 'PC_PROCESS',
    title: '工作过程',
    path: '/process',
    icon: 'List',
    children: [
      {
        code: 'PC_PROCESS_PLANS',
        title: '工作计划',
        path: '/process/plans',
        icon: 'List',
      },
      {
        code: 'PC_PROCESS_RESULTS',
        title: '工作结果',
        path: '/process/results',
        icon: 'List',
      },
      {
        code: 'PC_REPORT_DAILY',
        title: '日报',
        path: '/report/daily',
        icon: 'Document',
      },
      {
        code: 'PC_REPORT_WEEKLY',
        title: '周报',
        path: '/report/weekly',
        icon: 'Document',
      },
    ],
  },
  {
    code: 'PC_EVALUATION',
    title: '评价评分',
    path: '/evaluation',
    icon: 'Star',
    children: [
      {
        code: 'PC_EVALUATION_LIST',
        title: '评价',
        path: '/evaluation/evaluations',
        icon: 'Star',
      },
      {
        code: 'PC_SCORE_LIST',
        title: '评分',
        path: '/evaluation/scores',
        icon: 'Star',
      },
      {
        code: 'PC_POINTS',
        title: '积分',
        path: '/evaluation/points',
        icon: 'Medal',
      },
      {
        code: 'PC_RANKING',
        title: '排行榜',
        path: '/ranking',
        icon: 'Trophy',
      },
    ],
  },
  {
    code: 'PC_DASHBOARD',
    title: '分析看板',
    path: '/analytics',
    icon: 'DataAnalysis',
    children: [
      {
        code: 'PC_DASHBOARD_ANALYTICS',
        title: '经营分析',
        path: '/analytics',
        icon: 'DataAnalysis',
      },
      {
        code: 'PC_DIVISION_DIRECTOR',
        title: '事业部总监',
        path: '/division-director',
        icon: 'DataAnalysis',
      },
    ],
  },
  {
    code: 'PC_WORKFLOW',
    title: '审批中心',
    path: '/workflow',
    icon: 'Operation',
  },
  {
    code: 'PC_MARKETING',
    title: '营销管理',
    path: '/marketing',
    icon: 'DataAnalysis',
    children: [
      {
        code: 'PC_SALES_MANAGEMENT_OFFICE_SUPERVISION',
        title: '首页监督看板',
        path: '/marketing/dashboard',
        icon: 'DataAnalysis',
      },
      {
        code: 'PC_TARGET_INDICATORS',
        title: '指标库管理',
        path: '/target/indicators',
        icon: 'Aim',
      },
      {
        code: 'PC_TARGET_MONTHLY',
        title: '目标管理中心',
        path: '/target/monthly',
        icon: 'Aim',
      },
      {
        code: 'PC_SALES_MANAGEMENT_KEY_PROJECT_SUPERVISION',
        title: '重点项目监督',
        path: '/marketing/key-project-supervision',
        icon: 'List',
      },
      {
        code: 'PC_SALES_MANAGEMENT_EXCEPTIONS',
        title: '实际达成审核',
        path: '/marketing/actual-review',
        icon: 'List',
      },
      {
        code: 'PC_PROCESS_PLANS',
        title: '工作计划监督',
        path: '/process/plans',
        icon: 'List',
      },
      {
        code: 'PC_PROCESS_RESULTS',
        title: '工作结果监督',
        path: '/process/results',
        icon: 'List',
      },
      {
        code: 'PC_EVALUATION_LIST',
        title: '评价评分监督',
        path: '/evaluation/evaluations',
        icon: 'Star',
      },
      {
        code: 'PC_REPORT_DAILY',
        title: '日报广场管理',
        path: '/report/daily',
        icon: 'Document',
      },
      {
        code: 'PC_SALES_MANAGEMENT_CHAIRMAN_REPORT',
        title: '汇报导出',
        path: '/marketing/report-center',
        icon: 'Document',
      },
    ],
  },
  {
    code: 'PC_FEISHU',
    title: '飞书集成',
    path: '/feishu',
    icon: 'Connection',
    children: [
      {
        code: 'PC_FEISHU_CONTACT_SYNC',
        title: '组织同步结果',
        path: '/feishu/contact-sync',
        icon: 'Connection',
      },
    ],
  },
  {
    code: 'PC_SYSTEM',
    title: '系统管理',
    path: '/system',
    icon: 'Setting',
    children: [
      {
        code: 'PC_SYSTEM_ORG',
        title: '组织管理',
        path: '/system/org',
        icon: 'Setting',
      },
      {
        code: 'PC_SYSTEM_USERS',
        title: '人员管理',
        path: '/system/users',
        icon: 'Setting',
      },
      {
        code: 'PC_SYSTEM_ROLES',
        title: '角色权限',
        path: '/system/roles',
        icon: 'Setting',
      },
    ],
  },
];
