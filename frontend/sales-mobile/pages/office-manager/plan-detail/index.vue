<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">计划审核详情</text>
      <text class="brand-header__title">{{ plan.planNo || `计划 ${id}` }}</text>
      <text class="brand-header__meta">{{ plan.employeeNo || '-' }} · {{ plan.planDate || '-' }}</text>
    </view>

    <view class="content">
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载计划中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">计划加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else class="card">
        <text class="list-title">{{ plan.workType || '工作计划' }}</text>
        <text class="list-desc block-text">{{ plan.planContent || '-' }}</text>
        <view class="detail-row">
          <text class="metric-label">状态</text>
          <text class="pill">{{ planStatusText(plan.planStatus) }}</text>
        </view>
        <view class="form-item">
          <text class="form-label">驳回原因</text>
          <textarea v-model="rejectReason" class="textarea-field" maxlength="300" placeholder="驳回时填写原因" />
        </view>
        <view class="approval-actions">
          <button class="ghost-button" :loading="acting" @click="submitAudit(2)">驳回</button>
          <button class="primary-button" :loading="acting" @click="submitAudit(1)">通过</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { approveWorkPlan } from '../../../api/officeManager'
import { fetchWorkPlanDetail } from '../../../api/process'

export default {
  name: 'OfficeManagerPlanDetailPage',
  data() {
    return {
      id: '',
      loading: false,
      acting: false,
      errorMessage: '',
      rejectReason: '',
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
      } finally {
        this.loading = false
      }
    },
    async submitAudit(result) {
      this.acting = true
      try {
        await approveWorkPlan(Number(this.id), result, result === 2 ? (this.rejectReason || '经理驳回计划') : '')
        uni.showToast({ title: result === 1 ? '计划已通过' : '计划已驳回', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 600)
      } catch (error) {
        uni.showToast({ title: error.message || '审核失败', icon: 'none' })
      } finally {
        this.acting = false
      }
    },
    planStatusText(status) {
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
  margin: 18rpx 0;
}

.detail-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 0;
  border-top: 1rpx solid #eef1f6;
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

.textarea-field {
  width: 100%;
  height: 160rpx;
  padding: 20rpx;
  border: 1rpx solid #e8ecf3;
  border-radius: 12rpx;
  color: #111827;
  background: #f8fafc;
  font-size: 26rpx;
  line-height: 1.5;
}

.approval-actions {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 18rpx;
  margin-top: 22rpx;
}

.state-card {
  min-height: 150rpx;
}
</style>
