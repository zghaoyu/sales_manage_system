<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">周总结</text>
      <text class="brand-header__title">我的周报</text>
      <text class="brand-header__meta">填写实际达成、偏差原因、困难和下周计划</text>
    </view>

    <view class="content">
      <view class="card form-card">
        <view class="card-row">
          <view>
            <text class="list-title">填写本周周报</text>
            <text class="list-desc">提交后由直属经理审核</text>
          </view>
          <button class="primary-button" @click="showForm = !showForm">{{ showForm ? '收起' : '填写' }}</button>
        </view>
        <view v-if="showForm" class="weekly-form">
          <view class="form-item">
            <text class="form-label">周期编码</text>
            <input v-model="form.periodCode" class="input-field" placeholder="如 2026-W25" />
          </view>
          <view class="form-row">
            <view class="form-item">
              <text class="form-label">周开始</text>
              <picker mode="date" :value="form.weekStartDate" @change="handleStartDateChange">
                <view class="input-field">{{ form.weekStartDate }}</view>
              </picker>
            </view>
            <view class="form-item">
              <text class="form-label">周结束</text>
              <picker mode="date" :value="form.weekEndDate" @change="handleEndDateChange">
                <view class="input-field">{{ form.weekEndDate }}</view>
              </picker>
            </view>
          </view>
          <view class="form-item">
            <text class="form-label">本周实际达成</text>
            <textarea v-model="form.targetSummary" class="textarea-field" maxlength="500" placeholder="填写本周目标和实际达成情况" />
          </view>
          <view class="form-item">
            <text class="form-label">本周工作总结</text>
            <textarea v-model="form.workSummary" class="textarea-field" maxlength="500" placeholder="填写本周工作总结" />
          </view>
          <view class="form-item">
            <text class="form-label">偏差原因与困难</text>
            <textarea v-model="form.problemSummary" class="textarea-field" maxlength="500" placeholder="填写偏差原因、问题与困难" />
          </view>
          <view class="form-item">
            <text class="form-label">需要支持与下周计划</text>
            <textarea v-model="form.nextWeekPlan" class="textarea-field" maxlength="500" placeholder="填写需要支持事项和下周计划" />
          </view>
          <button class="primary-button full-button" :loading="submitting" @click="submitWeekly">提交周报</button>
        </view>
      </view>

      <view v-if="loading" class="card state-card">
        <text class="list-title">加载周报中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">周报加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else-if="reports.length === 0" class="card state-card">
        <text class="list-title">暂无周报</text>
        <text class="list-desc">提交周报后会展示在这里。</text>
      </view>
      <view v-else class="card">
        <view v-for="report in reports" :key="report.id" class="list-item">
          <view class="card-row">
            <text class="list-title">{{ report.periodCode || report.weekCode || report.reportNo || '-' }}</text>
            <text :class="['pill', report.reportStatus === 'REJECTED' ? 'risk-pill' : report.reportStatus === 'COMMENTED' ? 'success-pill' : '']">
              {{ statusText(report.reportStatus) }}
            </text>
          </view>
          <text class="list-desc">{{ report.workSummary || report.summary || '-' }}</text>
          <text v-if="report.targetSummary" class="list-desc">实际达成：{{ report.targetSummary }}</text>
          <text v-if="report.managerComment" class="list-desc">审核意见：{{ report.managerComment }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchMyWeeklyReports, saveWeeklyReport } from '../../../api/process'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'SalesDirectorWeeklyPage',
  data() {
    return {
      loading: false,
      submitting: false,
      showForm: false,
      errorMessage: '',
      reports: [],
      form: {
        periodCode: '',
        weekStartDate: '',
        weekEndDate: '',
        targetSummary: '',
        workSummary: '',
        achievementSummary: '',
        problemSummary: '',
        nextWeekPlan: ''
      }
    }
  },
  onLoad() {
    this.initWeek()
    this.loadReports()
  },
  methods: {
    async loadReports() {
      this.loading = true
      this.errorMessage = ''
      try {
        const rows = await fetchMyWeeklyReports()
        this.reports = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.reports = []
      } finally {
        this.loading = false
      }
    },
    async submitWeekly() {
      if (!this.form.periodCode.trim()) {
        uni.showToast({ title: '请填写周期编码', icon: 'none' })
        return
      }
      if (!this.form.targetSummary.trim() || !this.form.workSummary.trim()) {
        uni.showToast({ title: '请填写实际达成和工作总结', icon: 'none' })
        return
      }
      const user = getCurrentUserCache() || {}
      this.submitting = true
      try {
        await saveWeeklyReport({
          reportNo: this.nextNo('WRP'),
          periodCode: this.form.periodCode.trim(),
          userId: user.id || user.userId || 0,
          divisionId: user.divisionId || 0,
          officeId: user.officeId || 0,
          weekStartDate: this.form.weekStartDate,
          weekEndDate: this.form.weekEndDate,
          targetSummary: this.form.targetSummary.trim(),
          workSummary: this.form.workSummary.trim(),
          achievementSummary: this.form.achievementSummary.trim(),
          problemSummary: this.form.problemSummary.trim(),
          nextWeekPlan: this.form.nextWeekPlan.trim(),
          reportStatus: 1
        })
        this.form.targetSummary = ''
        this.form.workSummary = ''
        this.form.achievementSummary = ''
        this.form.problemSummary = ''
        this.form.nextWeekPlan = ''
        this.showForm = false
        uni.showToast({ title: '周报已提交', icon: 'success' })
        await this.loadReports()
      } catch (error) {
        uni.showToast({ title: error.message || '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
      }
    },
    initWeek() {
      const now = new Date()
      const day = now.getDay() || 7
      const start = new Date(now)
      start.setDate(now.getDate() - day + 1)
      const end = new Date(start)
      end.setDate(start.getDate() + 6)
      this.form.weekStartDate = this.formatDate(start)
      this.form.weekEndDate = this.formatDate(end)
      this.form.periodCode = this.weekCode(start)
    },
    handleStartDateChange(event) {
      this.form.weekStartDate = event.detail.value
    },
    handleEndDateChange(event) {
      this.form.weekEndDate = event.detail.value
    },
    formatDate(date) {
      const year = date.getFullYear()
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    weekCode(date) {
      const firstDay = new Date(date.getFullYear(), 0, 1)
      const days = Math.floor((date - firstDay) / 86400000)
      const week = Math.ceil((days + firstDay.getDay() + 1) / 7)
      return `${date.getFullYear()}-W${String(week).padStart(2, '0')}`
    },
    nextNo(prefix) {
      return `${prefix}${Date.now()}`
    },
    statusText(status) {
      const statusMap = { DRAFT: '草稿', SUBMITTED: '待审核', COMMENTED: '已点评', REJECTED: '已驳回' }
      return statusMap[status] || status || '待审核'
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.state-card {
  min-height: 150rpx;
}

.form-card,
.weekly-form,
.form-item {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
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
  height: 170rpx;
  line-height: 1.5;
}

.full-button {
  width: 100%;
}
</style>
