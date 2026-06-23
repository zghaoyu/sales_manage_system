<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">排行榜</text>
      <text class="brand-header__title">个人积分排行</text>
      <text class="brand-header__meta">{{ periodCode }} · 按积分排序</text>
    </view>

    <view class="content">
      <view class="card">
        <view class="card-row">
          <text class="list-title">排行榜快照</text>
          <button class="ghost-button small-button" :loading="loading" @click="loadRanking">刷新</button>
        </view>
      </view>
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载排行榜中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">排行榜加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else-if="rankings.length === 0" class="card state-card">
        <text class="list-title">暂无排行榜数据</text>
      </view>
      <view v-else class="card">
        <view v-for="item in rankings" :key="item.id" class="list-item">
          <view class="card-row">
            <view>
              <text class="list-title">第{{ item.rankNo }}名 · {{ item.scopeName || item.scopeId }}</text>
              <text class="list-desc">{{ item.periodCode }} · {{ item.snapshotDate || '-' }}</text>
            </view>
            <text class="success-pill pill">{{ item.scoreValue }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchRanking } from '../../../api/ranking'

export default {
  name: 'SalesDirectorRankingPage',
  data() {
    return {
      loading: false,
      errorMessage: '',
      periodCode: this.currentPeriod(),
      rankings: []
    }
  },
  onLoad() {
    this.loadRanking()
  },
  methods: {
    async loadRanking() {
      this.loading = true
      this.errorMessage = ''
      try {
        const page = await fetchRanking(this.periodCode)
        this.rankings = Array.isArray(page) ? page : page.records || []
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.rankings = []
      } finally {
        this.loading = false
      }
    },
    currentPeriod() {
      const date = new Date()
      const firstDay = new Date(date.getFullYear(), 0, 1)
      const passedDays = Math.floor((date.getTime() - firstDay.getTime()) / 86400000)
      const weekNo = `${Math.ceil((passedDays + firstDay.getDay() + 1) / 7)}`.padStart(2, '0')
      return `${date.getFullYear()}-W${weekNo}`
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.small-button {
  height: 60rpx;
  padding: 0 22rpx;
}

.state-card {
  min-height: 150rpx;
}
</style>
