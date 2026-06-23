<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">评价</text>
      <text class="brand-header__title">我的评价</text>
      <text class="brand-header__meta">读取 /evaluation/my-list</text>
    </view>

    <view class="content">
      <view class="card">
        <view class="card-row">
          <view>
            <text class="list-title">评价记录</text>
            <text class="list-desc">经理每日评价和改进建议</text>
          </view>
          <button class="ghost-button small-button" :loading="loading" @click="loadEvaluations">刷新</button>
        </view>
      </view>

      <view v-if="loading" class="card state-card">
        <text class="list-title">加载评价中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">评价加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else-if="evaluations.length === 0" class="card state-card">
        <text class="list-title">暂无评价</text>
        <text class="list-desc">经理完成每日评价后会展示在这里。</text>
      </view>
      <view v-else class="card">
        <view v-for="item in evaluations" :key="item.id" class="list-item">
          <text class="list-title">{{ item.evaluationDate || '-' }} · 结果ID {{ item.resultId || '-' }}</text>
          <text class="list-desc">{{ item.evaluationContent || item.suggestion || '-' }}</text>
          <text v-if="item.problem" class="list-desc">问题：{{ item.problem }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
/**
 * 页面名称：
 * 我的评价
 *
 * 来源：
 * 第1部分 销售主任端PRD
 *
 * 功能：
 * 查看经理评价
 */
import { fetchMyEvaluations } from '../../../api/evaluation'

export default {
  name: 'SalesDirectorEvaluationPage',
  data() {
    return {
      loading: false,
      errorMessage: '',
      evaluations: []
    }
  },
  onLoad() {
    this.loadEvaluations()
  },
  methods: {
    async loadEvaluations() {
      this.loading = true
      this.errorMessage = ''
      try {
        const rows = await fetchMyEvaluations()
        this.evaluations = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.evaluations = []
      } finally {
        this.loading = false
      }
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
