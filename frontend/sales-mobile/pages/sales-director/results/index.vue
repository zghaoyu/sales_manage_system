<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">工作结果</text>
      <text class="brand-header__title">提交执行结果</text>
      <text class="brand-header__meta">结果审核通过后可评价和评分</text>
    </view>

    <view class="content">
      <view class="card action-card">
        <view>
          <text class="list-title">填写工作结果</text>
          <text class="list-desc">关联已审核计划后填写实际内容</text>
        </view>
        <button class="primary-button" @click="showResultForm = !showResultForm">{{ showResultForm ? '收起' : '填写' }}</button>
      </view>

      <view v-if="showResultForm" class="card form-card">
        <view class="form-item">
          <text class="form-label">关联计划ID</text>
          <input v-model="resultForm.planId" class="input-field" type="number" placeholder="填写已审核计划ID" />
        </view>
        <view class="form-item">
          <text class="form-label">结果日期</text>
          <picker mode="date" :value="resultForm.resultDate" @change="handleResultDateChange">
            <view class="picker-value">{{ resultForm.resultDate }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">实际工作内容</text>
          <textarea
            v-model="resultForm.actualContent"
            class="textarea-field"
            maxlength="500"
            placeholder="填写计划执行情况、成果、问题和支持需求"
          />
        </view>
        <button class="primary-button submit-button" :loading="submittingResult" @click="submitResult">提交结果</button>
      </view>

      <view class="section-title">
        <text>结果记录</text>
        <text class="section-link" @click="loadResults">刷新</text>
      </view>
      <view v-if="loadingResults" class="card state-card">
        <text class="list-title">加载结果中</text>
      </view>
      <view v-else-if="resultError" class="card state-card">
        <text class="list-title">结果加载失败</text>
        <text class="list-desc">{{ resultError }}</text>
        <button class="ghost-button retry-button" @click="loadResults">重试</button>
      </view>
      <view v-else-if="results.length === 0" class="card state-card">
        <text class="list-title">暂无结果</text>
        <text class="list-desc">提交工作结果后会展示在这里。</text>
      </view>
      <view v-else class="card">
        <view v-for="result in results" :key="result.id" class="list-item" @click="goDetail(result)">
          <view class="card-row">
            <view>
              <text class="list-title">{{ result.resultContent || result.actualContent || result.resultNo }}</text>
              <text class="list-desc">{{ result.resultDate || '-' }} · 计划ID {{ result.planId || '-' }}</text>
            </view>
            <text :class="['pill', result.auditStatus === 'REJECTED' ? 'risk-pill' : result.auditStatus === 'APPROVED' ? 'success-pill' : '']">
              {{ auditStatusText(result.auditStatus) }}
            </text>
          </view>
          <text v-if="result.auditRemark" class="list-desc">审核备注：{{ result.auditRemark }}</text>
        </view>
      </view>

      <view class="section-title">
        <text>我的积分</text>
        <text class="section-link" @click="loadPoints">刷新</text>
      </view>
      <view class="card">
        <view class="metric-grid">
          <view>
            <text class="metric-value">{{ pointSummary.totalPoints || 0 }}</text>
            <text class="metric-label">当前积分</text>
          </view>
          <view>
            <text class="metric-value">{{ pointSummary.detailCount || 0 }}</text>
            <text class="metric-label">积分明细</text>
          </view>
        </view>
      </view>
      <view v-if="pointError" class="card state-card">
        <text class="list-title">积分加载失败</text>
        <text class="list-desc">{{ pointError }}</text>
      </view>
      <view v-else-if="pointDetails.length > 0" class="card">
        <view v-for="detail in pointDetails" :key="detail.id" class="list-item">
          <view class="card-row">
            <view>
              <text class="list-title">{{ detail.pointPeriod }} · {{ detail.reason || detail.pointType }}</text>
              <text class="list-desc">{{ detail.pointDate }} · {{ detail.pointNo }}</text>
            </view>
            <text class="success-pill pill">+{{ detail.pointValue }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchMyDailyReports, fetchMyWorkResults, saveDailyReport, saveWorkResult } from '../../../api/process'
import { fetchPointDetails, fetchPointSummary } from '../../../api/evaluation'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'SalesDirectorResultsPage',
  data() {
    return {
      showResultForm: false,
      submittingResult: false,
      loadingResults: false,
      resultError: '',
      pointError: '',
      resultForm: {
        planId: '',
        resultDate: this.today(),
        actualContent: ''
      },
      results: [],
      dailyReports: [],
      pointSummary: {},
      pointDetails: []
    }
  },
  onLoad() {
    this.loadResults()
    this.loadDailyReports()
    this.loadPoints()
  },
  methods: {
    async loadResults() {
      this.loadingResults = true
      this.resultError = ''
      try {
        const rows = await fetchMyWorkResults()
        this.results = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.resultError = error.message || '请求失败'
        this.results = []
      } finally {
        this.loadingResults = false
      }
    },
    async loadDailyReports() {
      try {
        const rows = await fetchMyDailyReports()
        this.dailyReports = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.dailyReports = []
      }
    },
    async loadPoints() {
      this.pointError = ''
      try {
        const [summary, details] = await Promise.all([fetchPointSummary(), fetchPointDetails()])
        this.pointSummary = summary || {}
        this.pointDetails = Array.isArray(details) ? details : []
      } catch (error) {
        this.pointSummary = {}
        this.pointDetails = []
        this.pointError = error.message || '请求失败'
      }
    },
    async submitResult() {
      if (!Number(this.resultForm.planId)) {
        uni.showToast({ title: '请填写计划ID', icon: 'none' })
        return
      }
      if (!this.resultForm.actualContent.trim()) {
        uni.showToast({ title: '请填写工作结果', icon: 'none' })
        return
      }
      const user = this.currentUser()
      this.submittingResult = true
      try {
        await saveWorkResult({
          resultNo: this.nextNo('WR'),
          planId: Number(this.resultForm.planId),
          userId: this.userId(user),
          employeeNo: user.employeeNo || '',
          divisionId: user.divisionId || 0,
          officeId: user.officeId || 0,
          resultDate: this.resultForm.resultDate,
          actualContent: this.resultForm.actualContent.trim(),
          completionStatus: 1,
          auditStatus: 0
        })
        this.resultForm.actualContent = ''
        this.resultForm.planId = ''
        this.showResultForm = false
        uni.showToast({ title: '结果已提交', icon: 'success' })
        await this.loadResults()
      } catch (error) {
        uni.showToast({ title: error.message || '提交失败', icon: 'none' })
      } finally {
        this.submittingResult = false
      }
    },
    async submitDailyReport() {
      const user = this.currentUser()
      await saveDailyReport({
        reportNo: this.nextNo('DR'),
        userId: this.userId(user),
        employeeNo: user.employeeNo || '',
        divisionId: user.divisionId || 0,
        officeId: user.officeId || 0,
        reportDate: this.today(),
        workSummary: '',
        reportStatus: 1
      })
    },
    handleResultDateChange(event) {
      this.resultForm.resultDate = event.detail.value
    },
    currentUser() {
      return getCurrentUserCache() || {}
    },
    userId(user) {
      return user.id || user.userId || 0
    },
    today() {
      return this.formatDate(new Date())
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
    auditStatusText(status) {
      const statusMap = {
        PENDING: '待审核',
        APPROVED: '已通过',
        REJECTED: '已驳回',
        ABNORMAL: '异常'
      }
      return statusMap[status] || status || '待审核'
    },
    goDetail(result) {
      uni.navigateTo({ url: `/pages/sales-director/results/detail/index?id=${result.id}` })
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
