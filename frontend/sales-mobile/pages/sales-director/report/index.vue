<template>
  <view class="page">
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">日报</text>
      <text class="brand-header__title">我的日报</text>
      <text class="brand-header__meta">读取 /daily-report/my-list，提交 /daily-report/save</text>
    </view>

    <view class="content">
      <view class="card action-card">
        <view>
          <text class="list-title">新增日报</text>
          <text class="list-desc">记录今日工作总结，提交后进入真实日报接口。</text>
        </view>
        <button class="primary-button" @click="showForm = !showForm">{{ showForm ? '收起' : '填写' }}</button>
      </view>

      <view v-if="showForm" class="card form-card">
        <view class="form-item">
          <text class="form-label">日报日期</text>
          <picker mode="date" :value="reportForm.reportDate" @change="handleDateChange">
            <view class="input-field">{{ reportForm.reportDate }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">工作总结</text>
          <textarea v-model="reportForm.workSummary" class="textarea-field" maxlength="500" placeholder="填写今日目标推进、客户拜访、问题和支持需求" />
        </view>
        <button class="primary-button full-button" :loading="submitting" @click="submitReport">提交日报</button>
      </view>

      <view class="section-title">
        <text>日报记录</text>
        <text class="section-link" @click="loadReports">刷新</text>
      </view>
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载日报中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">日报加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else-if="reports.length === 0" class="card state-card">
        <text class="list-title">暂无日报</text>
        <text class="list-desc">提交日报后会展示在这里。</text>
      </view>
      <view v-else class="card">
        <view v-for="report in reports" :key="report.id" class="list-item">
          <text class="list-title">{{ report.reportDate || '-' }} · {{ statusText(report.reportStatus) }}</text>
          <text class="list-desc">{{ report.workSummary || report.reportNo || '-' }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
/**
 * 页面名称：
 * 我的日报
 *
 * 来源：
 * 第1部分 销售主任端PRD
 *
 * 功能：
 * 提交和查看个人日报
 */
import { fetchMyDailyReports, saveDailyReport } from '../../../api/process'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'SalesDirectorReportPage',
  data() {
    return {
      loading: false,
      submitting: false,
      showForm: false,
      errorMessage: '',
      reports: [],
      reportForm: {
        reportDate: this.today(),
        workSummary: ''
      }
    }
  },
  onLoad() {
    this.loadReports()
  },
  methods: {
    async loadReports() {
      this.loading = true
      this.errorMessage = ''
      try {
        const rows = await fetchMyDailyReports()
        this.reports = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.reports = []
      } finally {
        this.loading = false
      }
    },
    async submitReport() {
      if (!this.reportForm.workSummary.trim()) {
        uni.showToast({ title: '请填写工作总结', icon: 'none' })
        return
      }
      const user = getCurrentUserCache() || {}
      this.submitting = true
      try {
        await saveDailyReport({
          reportNo: `DR${Date.now()}`,
          userId: user.id || user.userId || 0,
          employeeNo: user.employeeNo || '',
          divisionId: user.divisionId || 0,
          officeId: user.officeId || 0,
          reportDate: this.reportForm.reportDate,
          workSummary: this.reportForm.workSummary.trim(),
          reportStatus: 1
        })
        this.reportForm.workSummary = ''
        this.showForm = false
        uni.showToast({ title: '日报已提交', icon: 'success' })
        await this.loadReports()
      } catch (error) {
        uni.showToast({ title: error.message || '提交失败', icon: 'none' })
      } finally {
        this.submitting = false
      }
    },
    handleDateChange(event) {
      this.reportForm.reportDate = event.detail.value
    },
    today() {
      const date = new Date()
      const year = date.getFullYear()
      const month = `${date.getMonth() + 1}`.padStart(2, '0')
      const day = `${date.getDate()}`.padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    statusText(status) {
      return status === 1 || status === 'SUBMITTED' ? '已提交' : (status || '草稿')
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
  height: 190rpx;
  line-height: 1.5;
}

.full-button {
  width: 100%;
}

.state-card {
  min-height: 150rpx;
}
</style>
