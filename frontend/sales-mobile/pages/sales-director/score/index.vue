<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">评分</text>
      <text class="brand-header__title">我的评分</text>
      <text class="brand-header__meta">读取 /score/my 和 /points/my-summary</text>
    </view>

    <view class="content">
      <view class="metric-grid">
        <view class="card metric-card">
          <text class="metric-label">当前积分</text>
          <text class="metric-value">{{ pointSummary.totalPoints || 0 }}</text>
          <text class="list-desc">积分汇总</text>
        </view>
        <view class="card metric-card">
          <text class="metric-label">评分记录</text>
          <text class="metric-value">{{ scores.length }}</text>
          <text class="list-desc">周/月评分</text>
        </view>
      </view>

      <view class="section-title">
        <text>我的评分</text>
        <text class="section-link" @click="loadScores">刷新</text>
      </view>
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载评分中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">评分加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else-if="scores.length === 0" class="card state-card">
        <text class="list-title">暂无评分</text>
        <text class="list-desc">经理完成周评分后会展示在这里。</text>
      </view>
      <view v-else class="card">
        <view v-for="item in scores" :key="item.id" class="list-item">
          <view class="card-row">
            <view>
              <text class="list-title">{{ item.periodCode || '-' }} · {{ scorePeriodText(item.scorePeriod) }}</text>
              <text class="list-desc">{{ item.scoreComment || '经理评分' }}</text>
            </view>
            <text class="success-pill pill">{{ item.finalScore || item.totalScore || 0 }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
/**
 * 页面名称：
 * 我的评分
 *
 * 来源：
 * 第1部分 销售主任端PRD
 *
 * 功能：
 * 查看周评分和积分
 */
import { fetchMyScores, fetchPointSummary } from '../../../api/evaluation'

export default {
  name: 'SalesDirectorScorePage',
  data() {
    return {
      loading: false,
      errorMessage: '',
      scores: [],
      pointSummary: {}
    }
  },
  onLoad() {
    this.loadScores()
  },
  methods: {
    async loadScores() {
      this.loading = true
      this.errorMessage = ''
      try {
        const [scores, pointSummary] = await Promise.all([fetchMyScores(), fetchPointSummary()])
        this.scores = Array.isArray(scores) ? scores : []
        this.pointSummary = pointSummary || {}
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.scores = []
        this.pointSummary = {}
      } finally {
        this.loading = false
      }
    },
    scorePeriodText(scorePeriod) {
      return Number(scorePeriod) === 2 ? '月评分' : '周评分'
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.metric-card {
  margin-bottom: 0;
}

.state-card {
  min-height: 150rpx;
}
</style>
