<template>
  <view class="page">
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">工作计划</text>
      <text class="brand-header__title">提交明日计划</text>
      <text class="brand-header__meta">计划提交后进入办事处经理审核</text>
    </view>

    <view class="content">
      <view class="card action-card">
        <view>
          <text class="list-title">新增工作计划</text>
          <text class="list-desc">客户拜访、经销商开发、终端开发、活动执行</text>
        </view>
        <button class="primary-button" @click="showForm = !showForm">{{ showForm ? '收起' : '新建' }}</button>
      </view>

      <view v-if="showForm" class="card form-card">
        <view class="form-item">
          <text class="form-label">计划日期</text>
          <picker mode="date" :value="planForm.planDate" @change="handlePlanDateChange">
            <view class="picker-value">{{ planForm.planDate }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">工作类型</text>
          <picker :range="workTypes" :value="workTypeIndex" @change="handleWorkTypeChange">
            <view class="picker-value">{{ planForm.workType }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">计划内容</text>
          <textarea
            v-model="planForm.planContent"
            class="textarea-field"
            maxlength="500"
            placeholder="填写客户拜访、终端开发、活动执行等工作安排"
          />
        </view>
        <button class="primary-button submit-button" :loading="submitting" @click="submitPlan">提交计划</button>
      </view>

      <view class="section-title">
        <text>我的计划</text>
        <text class="section-link" @click="loadPlans">刷新</text>
      </view>
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载计划中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">计划加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
        <button class="ghost-button retry-button" @click="loadPlans">重试</button>
      </view>
      <view v-else-if="plans.length === 0" class="card state-card">
        <text class="list-title">暂无计划</text>
        <text class="list-desc">提交工作计划后会展示在这里。</text>
      </view>
      <view v-else class="card">
        <view v-for="plan in plans" :key="plan.id" class="list-item" @click="goDetail(plan)">
          <view class="card-row">
            <view>
              <text class="list-title">{{ plan.planContent || plan.planNo }}</text>
              <text class="list-desc">{{ plan.planDate || '-' }} · {{ plan.workType || '-' }} · {{ plan.employeeNo || '-' }}</text>
            </view>
            <text :class="['pill', plan.planStatus === 'REJECTED' ? 'risk-pill' : plan.planStatus === 'APPROVED' ? 'success-pill' : '']">
              {{ planStatusText(plan.planStatus) }}
            </text>
          </view>
          <text v-if="plan.rejectReason" class="list-desc">驳回原因：{{ plan.rejectReason }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchMyWorkPlans, saveWorkPlan } from '../../../api/process'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'SalesDirectorPlansPage',
  data() {
    return {
      loading: false,
      errorMessage: '',
      showForm: false,
      submitting: false,
      workTypes: ['客户拜访', '经销商开发', '终端开发', '活动执行', '其他'],
      workTypeIndex: 0,
      planForm: {
        planDate: this.nextDate(1),
        workType: '客户拜访',
        planContent: ''
      },
      plans: []
    }
  },
  onLoad() {
    this.loadPlans()
  },
  methods: {
    async loadPlans() {
      this.loading = true
      this.errorMessage = ''
      try {
        const rows = await fetchMyWorkPlans()
        this.plans = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.plans = []
      } finally {
        this.loading = false
      }
    },
    async submitPlan() {
      if (!this.planForm.planContent.trim()) {
        uni.showToast({ title: '请填写计划内容', icon: 'none' })
        return
      }
      const user = this.currentUser()
      this.submitting = true
      try {
        await saveWorkPlan({
          planNo: this.nextNo('WP'),
          userId: this.userId(user),
          employeeNo: user.employeeNo || '',
          divisionId: user.divisionId || 0,
          officeId: user.officeId || 0,
          planDate: this.planForm.planDate,
          workType: this.planForm.workType,
          planContent: this.planForm.planContent.trim(),
          planStatus: 1
        })
        this.planForm.planContent = ''
        this.showForm = false
        uni.showToast({ title: '计划已提交', icon: 'success' })
        await this.loadPlans()
      } catch (error) {
        uni.showToast({ title: error.message || '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
      }
    },
    handlePlanDateChange(event) {
      this.planForm.planDate = event.detail.value
    },
    handleWorkTypeChange(event) {
      this.workTypeIndex = Number(event.detail.value)
      this.planForm.workType = this.workTypes[this.workTypeIndex]
    },
    currentUser() {
      return getCurrentUserCache() || {}
    },
    userId(user) {
      return user.id || user.userId || 0
    },
    nextDate(offsetDays) {
      const date = new Date()
      date.setDate(date.getDate() + offsetDays)
      return this.formatDate(date)
    },
    formatDate(date) {
      const year = date.getFullYear()
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    nextNo(prefix) {
      return `${prefix}${Date.now()}`
    },
    planStatusText(status) {
      const statusMap = {
        DRAFT: '草稿',
        PENDING: '待审核',
        APPROVED: '已通过',
        REJECTED: '已驳回',
        CHANGED: '已变更',
        CANCELLED: '已取消'
      }
      return statusMap[status] || status || '待审核'
    },
    goDetail(plan) {
      uni.navigateTo({ url: `/pages/sales-director/plans/detail/index?id=${plan.id}` })
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.action-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22rpx;
}

.form-card {
  display: flex;
  flex-direction: column;
  gap: 22rpx;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.form-label {
  color: #344054;
  font-size: 26rpx;
  font-weight: 700;
}

.picker-value,
.textarea-field {
  width: 100%;
  min-height: 78rpx;
  padding: 20rpx;
  border: 1rpx solid #e8ecf3;
  border-radius: 12rpx;
  color: #111827;
  background: #f8fafc;
  font-size: 26rpx;
}

.textarea-field {
  height: 190rpx;
  line-height: 1.5;
}

.submit-button {
  width: 100%;
}

.state-card {
  min-height: 150rpx;
}

.retry-button {
  margin-top: 20rpx;
}
</style>
