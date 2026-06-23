<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">目标详情</text>
      <text class="brand-header__title">{{ target.indicatorName || '月度目标' }}</text>
      <text class="brand-header__meta">{{ target.periodCode || '-' }}</text>
    </view>

    <view class="content">
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载目标详情中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">目标详情加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
        <button class="ghost-button retry-button" @click="loadTarget">重试</button>
      </view>
      <view v-else class="card">
        <view class="detail-row">
          <text class="metric-label">目标值</text>
          <text class="metric-value">{{ valueWithUnit(target.targetValue, target.unit) }}</text>
        </view>
        <view class="detail-row">
          <text class="metric-label">当前完成</text>
          <text class="metric-value">{{ valueWithUnit(target.actualValue, target.unit) }}</text>
        </view>
        <view class="detail-row">
          <text class="metric-label">达成率</text>
          <text class="metric-value">{{ percentText(target.achievementRate) }}</text>
        </view>
        <view class="detail-row">
          <text class="metric-label">审核状态</text>
          <text class="pill">{{ target.auditStatus || '-' }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchMyMonthlyTargets } from '../../../../api/target'

export default {
  name: 'SalesDirectorTargetDetailPage',
  data() {
    return {
      id: '',
      loading: false,
      errorMessage: '',
      target: {}
    }
  },
  onLoad(options) {
    this.id = options && options.id ? String(options.id) : ''
    this.loadTarget()
  },
  methods: {
    async loadTarget() {
      this.loading = true
      this.errorMessage = ''
      try {
        const rows = await fetchMyMonthlyTargets()
        const list = Array.isArray(rows) ? rows : []
        this.target = list.find((item) => String(item.id) === this.id) || list[0] || {}
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.target = {}
      } finally {
        this.loading = false
      }
    },
    valueWithUnit(value, unit) {
      return `${value === null || value === undefined ? 0 : value}${unit || ''}`
    },
    percentText(value) {
      const number = Number(value)
      return `${Number.isFinite(number) ? number.toFixed(1) : '0.0'}%`
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.detail-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 22rpx 0;
  border-bottom: 1rpx solid #eef1f6;
}

.detail-row:last-child {
  border-bottom: 0;
}

.state-card {
  min-height: 150rpx;
}

.retry-button {
  margin-top: 20rpx;
}
</style>
