<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">排行榜</text>
      <text class="brand-header__title">团队积分排行榜</text>
      <text class="brand-header__meta">读取 /office-manager/team-ranking</text>
    </view>

    <view class="content">
      <view class="card">
        <view class="card-row">
          <view>
            <text class="list-title">当前周期</text>
            <text class="list-desc">{{ periodCode }}</text>
          </view>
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
        <text class="list-desc">评分并刷新排行榜后会展示团队排名。</text>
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
/**
 * 页面名称：
 * 团队排行榜
 *
 * 来源：
 * 第2部分 办事处经理端PRD
 *
 * 功能：
 * 查看办事处团队积分排行
 */
import { fetchTeamRanking } from '../../../api/ranking'

export default {
  name: 'OfficeManagerRankingPage',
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
        const page = await fetchTeamRanking(this.periodCode)
        this.rankings = Array.isArray(page) ? page : (page.records || [])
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
