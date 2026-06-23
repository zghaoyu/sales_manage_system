<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">计划变更</text>
      <text class="brand-header__title">调整工作计划</text>
      <text class="brand-header__meta">提交后进入办事处经理审批，通过后生效</text>
    </view>

    <view class="content">
      <view v-if="errorMessage" class="card state-card">
        <text class="list-title">计划读取失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view class="card form-card">
        <view class="form-item">
          <text class="form-label">计划日期</text>
          <picker mode="date" :value="form.planDate" @change="handleDateChange">
            <view class="input-field">{{ form.planDate || '选择日期' }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">计划内容</text>
          <textarea v-model="form.planContent" class="textarea-field" maxlength="500" />
        </view>
        <view class="form-item">
          <text class="form-label">变更原因</text>
          <textarea v-model="changeReason" class="textarea-field" maxlength="300" placeholder="填写客户变化、资源冲突等变更原因" />
        </view>
        <view class="form-item">
          <text class="form-label">附件截图</text>
          <input v-model="attachmentUrl" class="input-field" placeholder="填写已上传截图地址" />
        </view>
        <button class="primary-button full-button" :loading="submitting" @click="submitChange">提交审批</button>
      </view>

      <view v-if="changes.length" class="card">
        <view class="section-title">
          <text>变更记录</text>
          <text class="section-link" @click="loadChanges">刷新</text>
        </view>
        <view v-for="item in changes" :key="item.id" class="list-item">
          <view class="card-row">
            <text class="list-title">{{ item.afterContent || '-' }}</text>
            <text :class="['pill', item.approveStatus === 'REJECTED' ? 'risk-pill' : item.approveStatus === 'APPROVED' ? 'success-pill' : '']">
              {{ statusText(item.approveStatus) }}
            </text>
          </view>
          <text class="list-desc">原因：{{ item.changeReason || '-' }}</text>
          <text v-if="item.rejectReason" class="list-desc">驳回：{{ item.rejectReason }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { applyWorkPlanChange, fetchMyWorkPlanChanges, fetchWorkPlanDetail } from '../../../../api/process'

export default {
  name: 'SalesDirectorPlanChangePage',
  data() {
    return {
      id: '',
      submitting: false,
      errorMessage: '',
      changeReason: '',
      attachmentUrl: '',
      changes: [],
      form: {
        planDate: '',
        planContent: ''
      }
    }
  },
  onLoad(options) {
    this.id = options && options.id ? String(options.id) : ''
    this.loadPlan()
    this.loadChanges()
  },
  methods: {
    async loadPlan() {
      try {
        const plan = await fetchWorkPlanDetail(this.id)
        this.form = { ...plan }
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
      }
    },
    async loadChanges() {
      try {
        const rows = await fetchMyWorkPlanChanges()
        this.changes = Array.isArray(rows)
          ? rows.filter((item) => String(item.planId) === String(this.id))
          : []
      } catch (error) {
        this.changes = []
      }
    },
    async submitChange() {
      if (!this.form.planContent || !this.form.planContent.trim()) {
        uni.showToast({ title: '请填写计划内容', icon: 'none' })
        return
      }
      if (!this.changeReason.trim()) {
        uni.showToast({ title: '请填写变更原因', icon: 'none' })
        return
      }
      if (!this.attachmentUrl.trim()) {
        uni.showToast({ title: '请填写附件截图地址', icon: 'none' })
        return
      }
      this.submitting = true
      try {
        await applyWorkPlanChange({
          planId: Number(this.id),
          afterContent: this.form.planContent.trim(),
          changeReason: this.changeReason.trim(),
          attachmentUrl: this.attachmentUrl.trim()
        })
        this.changeReason = ''
        this.attachmentUrl = ''
        uni.showToast({ title: '已提交审批', icon: 'success' })
        await this.loadChanges()
        setTimeout(() => uni.navigateBack(), 600)
      } catch (error) {
        uni.showToast({ title: error.message || '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
      }
    },
    handleDateChange(event) {
      this.form.planDate = event.detail.value
    },
    statusText(status) {
      const statusMap = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回' }
      return statusMap[status] || status || '待审核'
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 280rpx;
}

.form-card,
.form-item {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.form-label {
  color: #344054;
  font-size: 26rpx;
  font-weight: 700;
}

.input-field,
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
  height: 180rpx;
  line-height: 1.5;
}

.full-button {
  width: 100%;
}

.state-card {
  min-height: 150rpx;
}
</style>
