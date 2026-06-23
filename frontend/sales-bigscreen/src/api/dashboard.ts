export type DashboardDataMode = 'REAL' | 'EXPLICIT_MOCK'

export interface DashboardDataMeta {
  mock?: boolean
  mockReason?: string
  dataMode?: DashboardDataMode
}

export interface ChairmanSalesOverview {
  salesAmount: number
  targetRate: number
  divisionCount: number
  riskCount: number
  updatedAt: string
  mock?: boolean
  mockReason?: string
  dataMode?: DashboardDataMode
}

export interface RiskWarning {
  riskType: string
  riskLevel: string
  title: string
  mock?: boolean
  mockReason?: string
  dataMode?: DashboardDataMode
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  traceId?: string
}

const fallbackMockReason = '接口不可用，当前为前端隔离Mock数据，待真实服务联调'

const fallbackOverview: ChairmanSalesOverview = {
  salesAmount: 12860000,
  targetRate: 86.4,
  divisionCount: 6,
  riskCount: 8,
  updatedAt: '2026-06-19 16:00',
  mock: true,
  mockReason: fallbackMockReason,
  dataMode: 'EXPLICIT_MOCK'
}

const fallbackRisks: RiskWarning[] = [
  { riskType: '目标达成', riskLevel: 'HIGH', title: '事业二部月度达成率低于80%', mock: true, mockReason: fallbackMockReason, dataMode: 'EXPLICIT_MOCK' },
  { riskType: '过程执行', riskLevel: 'MEDIUM', title: '华南一区日报连续两日补交', mock: true, mockReason: fallbackMockReason, dataMode: 'EXPLICIT_MOCK' },
  { riskType: '重点项目', riskLevel: 'HIGH', title: '轻盈渠道铺货进度低于计划', mock: true, mockReason: fallbackMockReason, dataMode: 'EXPLICIT_MOCK' },
  { riskType: '人员管理', riskLevel: 'LOW', title: '新入职销售主任过程数据待补齐', mock: true, mockReason: fallbackMockReason, dataMode: 'EXPLICIT_MOCK' }
]

export async function fetchChairmanOverview(): Promise<ChairmanSalesOverview> {
  return request<ChairmanSalesOverview>('/api/v1/chairman/big-screen/sales-overview', fallbackOverview)
}

export async function fetchRiskWarnings(): Promise<RiskWarning[]> {
  return request<RiskWarning[]>('/api/v1/chairman/big-screen/risk-warning', fallbackRisks)
}

async function request<T>(url: string, fallback: T): Promise<T> {
  try {
    const response = await fetch(url)
    if (!response.ok) {
      return markFallback(fallback)
    }
    const body = (await response.json()) as ApiResponse<T>
    return body.code === 0 && body.data ? markReal(body.data) : markFallback(fallback)
  } catch {
    return markFallback(fallback)
  }
}

function markFallback<T>(fallback: T): T {
  return withMeta(fallback, {
    mock: true,
    mockReason: fallbackMockReason,
    dataMode: 'EXPLICIT_MOCK'
  })
}

function markReal<T>(data: T): T {
  return withMeta(data, {
    mock: false,
    dataMode: 'REAL'
  })
}

function withMeta<T>(data: T, meta: DashboardDataMeta): T {
  if (Array.isArray(data)) {
    return data.map((item) => mergeMeta(item, meta)) as T
  }
  return mergeMeta(data, meta) as T
}

function mergeMeta<T>(item: T, meta: DashboardDataMeta): T {
  if (!item || typeof item !== 'object') {
    return item
  }
  const current = item as DashboardDataMeta
  return {
    ...item,
    mock: current.mock ?? meta.mock,
    mockReason: current.mockReason ?? meta.mockReason,
    dataMode: current.dataMode ?? meta.dataMode
  }
}
