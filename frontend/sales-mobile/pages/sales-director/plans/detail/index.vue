<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">计划详情</text>
      <text class="brand-header__title">{{ plan.planNo || `计划 ${id}` }}</text>
      <text class="brand-header__meta">{{ plan.planDate || '-' }} · {{ planStatusText(plan.planStatus) }}</text>
    </view>

    <view class="content">
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载计划详情中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">计划详情加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else class="card">
        <text class="list-title">计划内容</text>
        <text class="list-desc block-text">{{ plan.planContent || '-' }}</text>
        <view class="detail-row">
          <text class="metric-label">工作类型</text>
          <text class="list-title">{{ plan.workType || '-' }}</text>
        </view>
        <view class="detail-row">
          <text class="metric-label">员工</text>
          <text class="list-title">{{ plan.employeeNo || '-' }}</text>
        </view>
        <view v-if="plan.rejectReason" class="detail-row">
          <text class="metric-label">驳回原因</text>
          <text class="risk-text">{{ plan.rejectReason }}</text>
        </view>
        <button class="ghost-button full-button" @click="goChange">发起计划变更</button>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchWorkPlanDetail } from '../../../../api/process'

export default {
  name: 'SalesDirectorPlanDetailPage',
  data() {
    return {
      id: '',
      loading: false,
      errorMessage: '',
      plan: {}
    }
  },
  onLoad(options) {
    this.id = options && options.id ? String(options.id) : ''
    this.loadPlan()
  },
  methods: {
    async loadPlan() {
      this.loading = true
      this.errorMessage = ''
      try {
        this.plan = await fetchWorkPlanDetail(this.id) || {}
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.plan = {}
      } finally {
        this.loading = false
      }
    },
    goChange() {
      uni.navigateTo({ url: `/pages/sales-director/plans/change/index?id=${this.id}` })
    },
    planStatusText(status) {
      const statusMap = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回', CHANGED: '已变更' }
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

.full-button {
  width: 100%;
  margin-top: 20rpx;
}

.state-card {
  min-height: 150rpx;
}
</style>
