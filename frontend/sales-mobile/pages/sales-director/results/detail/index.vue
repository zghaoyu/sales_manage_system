<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">结果详情</text>
      <text class="brand-header__title">{{ result.resultNo || `结果 ${id}` }}</text>
      <text class="brand-header__meta">{{ result.resultDate || '-' }} · {{ auditStatusText(result.auditStatus) }}</text>
    </view>

    <view class="content">
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载结果详情中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">结果详情加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else class="card">
        <text class="list-title">实际工作内容</text>
        <text class="list-desc block-text">{{ result.actualContent || result.resultContent || '-' }}</text>
        <view class="detail-row">
          <text class="metric-label">关联计划</text>
          <text class="list-title">{{ result.planId || '-' }}</text>
        </view>
        <view class="detail-row">
          <text class="metric-label">员工</text>
          <text class="list-title">{{ result.employeeNo || '-' }}</text>
        </view>
        <view v-if="result.auditRemark" class="detail-row">
          <text class="metric-label">审核备注</text>
          <text class="risk-text">{{ result.auditRemark }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchWorkResultDetail } from '../../../../api/process'

export default {
  name: 'SalesDirectorResultDetailPage',
  data() {
    return {
      id: '',
      loading: false,
      errorMessage: '',
      result: {}
    }
  },
  onLoad(options) {
    this.id = options && options.id ? String(options.id) : ''
    this.loadResult()
  },
  methods: {
    async loadResult() {
      this.loading = true
      this.errorMessage = ''
      try {
        this.result = await fetchWorkResultDetail(this.id) || {}
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.result = {}
      } finally {
        this.loading = false
      }
    },
    auditStatusText(status) {
      const statusMap = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }
      return statusMap[status] || status || '待审核'
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.block-text {
  margin: 18rpx 0 10rpx;
}

.detail-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  padding: 20rpx 0;
  border-top: 1rpx solid #eef1f6;
}

.risk-text {
  flex: 1;
  color: #ff4d4f;
  font-size: 24rpx;
  text-align: right;
}

.state-card {
  min-height: 150rpx;
}
</style>
