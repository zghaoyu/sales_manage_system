<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">目标管理</text>
      <text class="brand-header__title">我的目标</text>
      <text class="brand-header__meta">销售目标、实际完成和达成率</text>
    </view>

    <view class="content">
      <view class="card">
        <view class="card-row">
          <view class="progress-ring">
            <text class="progress-ring__value">{{ averageRate }}</text>
            <text class="progress-ring__label">综合达成</text>
          </view>
          <view class="target-summary">
            <text class="metric-label">目标数</text>
            <text class="metric-value">{{ targets.length }}</text>
            <text class="list-desc">数据来自目标服务 /target/monthly/my</text>
          </view>
        </view>
      </view>

      <view v-if="loading" class="card state-card">
        <text class="list-title">加载目标中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">目标加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
        <button class="ghost-button retry-button" @click="loadTargets">重试</button>
      </view>
      <view v-else-if="targets.length === 0" class="card state-card">
        <text class="list-title">暂无目标数据</text>
        <text class="list-desc">当前账号没有可见月度目标。</text>
      </view>
      <view v-else class="card">
        <view v-for="item in targets" :key="item.id" class="indicator-row" @click="goDetail(item)">
          <view>
            <text class="list-title">{{ item.indicatorName || '未命名指标' }}</text>
            <text class="list-desc">
              {{ item.periodCode || '-' }} · 目标 {{ valueWithUnit(item.targetValue, item.unit) }} · 当前
              {{ valueWithUnit(item.actualValue, item.unit) }}
            </text>
          </view>
          <view class="indicator-side">
            <text :class="['pill', rateNumber(item.achievementRate) >= 80 ? 'success-pill' : 'risk-pill']">
              {{ item.auditStatus || '-' }}
            </text>
            <text class="percent">{{ percentText(item.achievementRate) }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchMyMonthlyTargets } from '../../../api/target'

export default {
  name: 'SalesDirectorTargetsPage',
  data() {
    return {
      loading: false,
      errorMessage: '',
      targets: []
    }
  },
  computed: {
    averageRate() {
      if (!this.targets.length) {
        return '0%'
      }
      const total = this.targets.reduce((sum, item) => sum + this.rateNumber(item.achievementRate), 0)
      return `${(total / this.targets.length).toFixed(1)}%`
    }
  },
  onLoad() {
    this.loadTargets()
  },
  methods: {
    async loadTargets() {
      this.loading = true
      this.errorMessage = ''
      try {
        const rows = await fetchMyMonthlyTargets()
        this.targets = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.targets = []
      } finally {
        this.loading = false
      }
    },
    valueWithUnit(value, unit) {
      const numeric = value === null || value === undefined ? 0 : Number(value)
      return `${numeric}${unit || ''}`
    },
    rateNumber(value) {
      return value === null || value === undefined ? 0 : Number(value)
    },
    percentText(value) {
      return `${this.rateNumber(value).toFixed(1)}%`
    },
    goDetail(item) {
      uni.navigateTo({ url: `/pages/sales-director/targets/detail/index?id=${item.id}` })
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.progress-ring {
  width: 180rpx;
  height: 180rpx;
  border: 18rpx solid #7b2cff;
  border-left-color: #dce4ff;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.progress-ring__value {
  color: #111827;
  font-size: 36rpx;
  font-weight: 800;
}

.progress-ring__label {
  color: #667085;
  font-size: 21rpx;
}

.target-summary {
  flex: 1;
}

.indicator-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #eef1f6;
}

.indicator-row:last-child {
  border-bottom: 0;
}

.indicator-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10rpx;
}

.percent {
  color: #111827;
  font-size: 28rpx;
  font-weight: 700;
}

.state-card {
  min-height: 150rpx;
}

.retry-button {
  margin-top: 20rpx;
}
</style>
