<template>
  <view class="page">
    <view class="brand-header compact-header review-header">
      <text class="brand-header__title">待审核中心</text>
      <text class="review-total">{{ pendingTotal }}</text>
    </view>

    <view class="content">
      <view class="filter-card card">
        <button
          v-for="tab in tabs"
          :key="tab.value"
          :class="['filter-button', activeTab === tab.value ? 'filter-button--active' : '']"
          @click="activeTab = tab.value"
        >
          {{ tab.label }}
        </button>
      </view>

      <view v-if="loading" class="card state-card">
        <text class="list-title">加载待审数据中</text>
      </view>
      <view v-else-if="errorMessages.length" class="warning-card">
        <text>{{ errorMessages.join('；') }}</text>
        <text class="section-link" @click="loadApprovals">重试</text>
      </view>

      <view v-if="!loading && (activeTab === 'all' || activeTab === 'plan')" class="card">
        <view class="section-head">
          <text class="list-title">待审核计划</text>
          <text class="pill">{{ pendingPlans.length }}</text>
        </view>
        <view v-if="pendingPlans.length === 0" class="empty-line">暂无待审核计划</view>
        <view v-for="plan in pendingPlans" :key="plan.id" class="list-item" @click="goPlanDetail(plan)">
          <view class="card-row">
            <view>
              <text class="list-title">{{ plan.planContent || plan.planNo }}</text>
              <text class="list-desc">{{ plan.employeeNo || '-' }} · {{ plan.planDate || '-' }} · {{ plan.workType || '-' }}</text>
            </view>
            <text class="pill">{{ planStatusText(plan.planStatus) }}</text>
          </view>
          <view class="approval-actions">
            <button class="ghost-button" :loading="actingId === plan.id" @click.stop="handleApprovePlan(plan, 2)">驳回</button>
            <button class="primary-button" :loading="actingId === plan.id" @click.stop="handleApprovePlan(plan, 1)">通过</button>
          </view>
        </view>
      </view>

      <view v-if="!loading && (activeTab === 'all' || activeTab === 'change')" class="card">
        <view class="section-head">
          <text class="list-title">待审批计划变更</text>
          <text class="pill">{{ pendingChanges.length }}</text>
        </view>
        <view v-if="pendingChanges.length === 0" class="empty-line">暂无待审批计划变更</view>
        <view v-for="change in pendingChanges" :key="change.id" class="list-item">
          <view class="card-row">
            <view>
              <text class="list-title">{{ change.afterContent || change.changeReason || '-' }}</text>
              <text class="list-desc">计划ID {{ change.planId || '-' }} · 申请人 {{ change.applyUserId || '-' }}</text>
            </view>
            <text class="pill">{{ changeStatusText(change.approveStatus) }}</text>
          </view>
          <text class="list-desc">原计划：{{ change.beforeContent || '-' }}</text>
          <text class="list-desc">原因：{{ change.changeReason || '-' }}</text>
          <text class="list-desc">附件：{{ change.attachmentUrl || '-' }}</text>
          <view class="approval-actions">
            <button class="ghost-button" :loading="actingId === change.id" @click.stop="handleApproveChange(change, 2)">驳回</button>
            <button class="primary-button" :loading="actingId === change.id" @click.stop="handleApproveChange(change, 1)">通过</button>
          </view>
        </view>
      </view>

      <view v-if="!loading && (activeTab === 'all' || activeTab === 'result')" class="card">
        <view class="section-head">
          <text class="list-title">待审核结果</text>
          <text class="pill">{{ pendingResults.length }}</text>
        </view>
        <view v-if="pendingResults.length === 0" class="empty-line">暂无待审核结果</view>
        <view v-for="result in pendingResults" :key="result.id" class="list-item" @click="goResultDetail(result)">
          <view class="card-row">
            <view>
              <text class="list-title">{{ result.resultContent || result.actualContent || result.resultNo }}</text>
              <text class="list-desc">
                {{ result.employeeNo || '-' }} · 计划ID {{ result.planId || '-' }} · {{ result.resultDate || '-' }}
              </text>
            </view>
            <text class="pill">{{ auditStatusText(result.auditStatus) }}</text>
          </view>
          <view class="approval-actions">
            <button class="ghost-button" :loading="actingId === result.id" @click.stop="handleAuditResult(result, 2)">驳回</button>
            <button class="primary-button" :loading="actingId === result.id" @click.stop="handleAuditResult(result, 1)">通过</button>
          </view>
        </view>
      </view>

    </view>
    <office-manager-tab-bar current="approvals" :badge="pendingTotal" />
  </view>
</template>

<script>
import {
  approveWorkPlan,
  approveWorkPlanChange,
  auditWorkResult,
  fetchPendingPlanChanges,
  fetchPendingPlans,
  fetchPendingResults
} from '../../../api/officeManager'

export default {
  name: 'OfficeManagerApprovalsPage',
  data() {
    return {
      activeTab: 'all',
      loading: false,
      actingId: 0,
      errorMessages: [],
      tabs: [
        { label: '全部', value: 'all' },
        { label: '计划', value: 'plan' },
        { label: '变更', value: 'change' },
        { label: '结果', value: 'result' }
      ],
      pendingPlans: [],
      pendingChanges: [],
      pendingResults: []
    }
  },
  computed: {
    pendingTotal() { return this.pendingPlans.length + this.pendingChanges.length + this.pendingResults.length }
  },
  onLoad(options) {
    if (options && this.tabs.some((item) => item.value === options.tab)) this.activeTab = options.tab
    this.loadApprovals()
  },
  methods: {
    async loadApprovals() {
      this.loading = true
      this.errorMessages = []
      const requests = [fetchPendingPlans(), fetchPendingPlanChanges(), fetchPendingResults()]
      const settled = await Promise.all(requests.map((promise) => promise.then((value) => ({ value })).catch((error) => ({ error }))))
      const keys = ['pendingPlans', 'pendingChanges', 'pendingResults']
      const labels = ['计划', '变更', '结果']
      settled.forEach((item, index) => {
        if (item.error) this.errorMessages.push(`${labels[index]}：${item.error.message || '加载失败'}`)
        else this[keys[index]] = Array.isArray(item.value) ? item.value : []
      })
      this.loading = false
    },
    async handleApprovePlan(plan, approveResult) {
      this.actingId = plan.id
      try {
        await approveWorkPlan(plan.id, approveResult, approveResult === 2 ? '经理驳回计划' : '')
        uni.showToast({ title: approveResult === 1 ? '计划已通过' : '计划已驳回', icon: 'success' })
        await this.loadApprovals()
      } catch (error) {
        uni.showToast({ title: error.message || '审核失败', icon: 'none' })
      } finally {
        this.actingId = 0
      }
    },
    async handleApproveChange(change, approveResult) {
      this.actingId = change.id
      try {
        await approveWorkPlanChange(change.id, approveResult, approveResult === 2 ? '经理驳回计划变更' : '')
        uni.showToast({ title: approveResult === 1 ? '变更已通过' : '变更已驳回', icon: 'success' })
        await this.loadApprovals()
      } catch (error) {
        uni.showToast({ title: error.message || '审批失败', icon: 'none' })
      } finally {
        this.actingId = 0
      }
    },
    async handleAuditResult(result, auditResult) {
      this.actingId = result.id
      try {
        await auditWorkResult(result.id, auditResult, auditResult === 1 ? '结果审核通过' : '经理驳回结果')
        uni.showToast({ title: auditResult === 1 ? '结果已通过' : '结果已驳回', icon: 'success' })
        await this.loadApprovals()
      } catch (error) {
        uni.showToast({ title: error.message || '审核失败', icon: 'none' })
      } finally {
        this.actingId = 0
      }
    },
    goPlanDetail(plan) {
      uni.navigateTo({ url: `/pages/office-manager/plan-detail/index?id=${plan.id}` })
    },
    goResultDetail(result) {
      uni.navigateTo({ url: `/pages/office-manager/result-detail/index?id=${result.id}` })
    },
    planStatusText(status) {
      const statusMap = {
        PENDING: '待审核',
        APPROVED: '已通过',
        REJECTED: '已驳回'
      }
      return statusMap[status] || status || '待审核'
    },
    auditStatusText(status) {
      const statusMap = {
        PENDING: '待审核',
        APPROVED: '已通过',
        REJECTED: '已驳回'
      }
      return statusMap[status] || status || '待审核'
    },
    changeStatusText(status) {
      const statusMap = {
        PENDING: '待审批',
        APPROVED: '已通过',
        REJECTED: '已驳回'
      }
      return statusMap[status] || status || '待审批'
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 210rpx;
}
.review-header { display:flex;align-items:center;justify-content:center;gap:14rpx;padding-top:80rpx;border-radius:0; }.review-total{padding:4rpx 13rpx;border-radius:20rpx;background:#ff4d4f;font-size:20rpx;font-weight:700}

.filter-card {
  display: flex;
  gap: 12rpx;
  overflow-x: auto;
}
.warning-card{display:flex;justify-content:space-between;gap:16rpx;padding:20rpx;margin-bottom:20rpx;border:1rpx solid #ffd591;border-radius:16rpx;color:#ad6800;background:#fff7e6;font-size:22rpx}

.filter-button {
  flex: 0 0 auto;
  min-width: 104rpx;
  height: 60rpx;
  border-radius: 999rpx;
  color: #667085;
  background: #f5f7fb;
  font-size: 24rpx;
}

.filter-button--active {
  color: #ffffff;
  background: linear-gradient(135deg, #1677ff, #7b2cff);
}

.approval-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18rpx;
  margin-top: 22rpx;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14rpx;
}

.empty-line {
  color: #667085;
  font-size: 24rpx;
  line-height: 1.5;
}

.state-card {
  min-height: 150rpx;
}

.retry-button {
  margin-top: 20rpx;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  margin-top: 18rpx;
}

.form-label {
  color: #344054;
  font-size: 26rpx;
  font-weight: 700;
}

.input-field {
  width: 100%;
  min-height: 78rpx;
  padding: 20rpx;
  border: 1rpx solid #e8ecf3;
  border-radius: 12rpx;
  color: #111827;
  background: #f8fafc;
  font-size: 26rpx;
}

.full-button {
  width: 100%;
  margin-top: 24rpx;
}
</style>
