<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">结果审核详情</text>
      <text class="brand-header__title">{{ result.resultNo || `结果 ${id}` }}</text>
      <text class="brand-header__meta">{{ result.employeeNo || '-' }} · {{ result.resultDate || '-' }}</text>
    </view>

    <view class="content">
      <view v-if="loading" class="card state-card">
        <text class="list-title">加载结果中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">结果加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else class="card">
        <text class="list-title">实际工作内容</text>
        <text class="list-desc block-text">{{ result.actualContent || result.resultContent || '-' }}</text>
        <view class="detail-row">
          <text class="metric-label">关联计划</text>
          <text class="list-title">{{ result.planId || '-' }}</text>
        </view>
        <view class="detail-row">
          <text class="metric-label">状态</text>
          <text class="pill">{{ auditStatusText(result.auditStatus) }}</text>
        </view>
        <view class="form-item">
          <text class="form-label">审核备注</text>
          <textarea v-model="auditRemark" class="textarea-field" maxlength="300" placeholder="通过或驳回均可填写备注" />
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
import { auditWorkResult } from '../../../api/officeManager'
import { fetchWorkResultDetail } from '../../../api/process'

export default {
  name: 'OfficeManagerResultDetailPage',
  data() {
    return {
      id: '',
      loading: false,
      acting: false,
      errorMessage: '',
      auditRemark: '',
      result: {}
    }
  },
  onLoad(options) {
    this.id = options && options.id ? String(options.id) : ''
    this.loadResult()
  },
  methods: {
    async loadResult() {
      this.loading = true
      this.errorMessage = ''
      try {
        this.result = await fetchWorkResultDetail(this.id) || {}
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
      } finally {
        this.loading = false
      }
    },
    async submitAudit(result) {
      this.acting = true
      try {
        await auditWorkResult(Number(this.id), result, result === 1 ? (this.auditRemark || '结果审核通过') : (this.auditRemark || '经理驳回结果'))
        uni.showToast({ title: result === 1 ? '结果已通过' : '结果已驳回', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 600)
      } catch (error) {
        uni.showToast({ title: error.message || '审核失败', icon: 'none' })
      } finally {
        this.acting = false
      }
    },
    auditStatusText(status) {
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
