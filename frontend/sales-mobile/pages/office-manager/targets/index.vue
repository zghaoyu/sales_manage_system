<template>
  <view class="page">
    <view class="brand-header compact-header">
      <text class="brand-header__title">团队目标驾驶舱</text>
      <text class="brand-header__meta">目标趋势、成员排行与风险分析</text>
    </view>
    <office-manager-tab-bar current="targets" />

    <view class="content">
      <view class="card">
        <view class="card-row">
          <view>
            <text class="list-title">目标记录</text>
            <text class="list-desc">当前账号可见范围内的月度目标</text>
          </view>
          <button class="ghost-button small-button" :loading="loading" @click="loadTargets">刷新</button>
        </view>
      </view>

      <view v-if="loading" class="card state-card">
        <text class="list-title">加载团队目标中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">团队目标加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else-if="targets.length === 0" class="card state-card">
        <text class="list-title">暂无团队目标</text>
        <text class="list-desc">当前账号没有可见目标数据。</text>
      </view>
      <view v-else class="card">
        <view v-for="item in targets" :key="item.id" class="list-item">
          <view class="card-row">
            <view>
              <text class="list-title">{{ item.indicatorName || '未命名指标' }}</text>
              <text class="list-desc">
                {{ item.periodCode || '-' }} · 用户 {{ item.userId || '-' }} · 目标 {{ item.targetValue || 0 }}
              </text>
            </view>
            <text class="pill">{{ percentText(item.achievementRate) }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
/**
 * 页面名称：
 * 团队目标
 *
 * 来源：
 * 第2部分 办事处经理端PRD
 *
 * 功能：
 * 查看办事处团队目标
 */
import { fetchMonthlyTargets } from '../../../api/target'

export default {
  name: 'OfficeManagerTargetsPage',
  data() {
    return {
      loading: false,
      errorMessage: '',
      targets: []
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
        const page = await fetchMonthlyTargets({ pageNo: 1, pageSize: 50 })
        this.targets = Array.isArray(page) ? page : (page.records || [])
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.targets = []
      } finally {
        this.loading = false
      }
    },
    percentText(value) {
      const numeric = value === null || value === undefined ? 0 : Number(value)
      return `${numeric.toFixed(1)}%`
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 220rpx;
  padding-top: 78rpx;
  text-align: center;
}

.small-button {
  height: 60rpx;
  padding: 0 22rpx;
}

.state-card {
  min-height: 150rpx;
}
</style>
