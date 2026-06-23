<template>
  <view class="page form-page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__title">每日评价</text>
      <text class="brand-header__meta">基于已审核工作结果进行经理点评</text>
    </view>
    <view class="content">
      <view class="card context-card">
        <view class="context-avatar">{{ initials(memberName) }}</view>
        <view><text class="list-title">{{ memberName || '未选择团队成员' }}</text><text class="list-desc">{{ resultSummary }}</text></view>
      </view>
      <view v-if="!canSubmit" class="warning-card">请从“团队成员 → 结果 → 去评价”进入，系统会自动关联成员、计划和工作结果。</view>
      <view class="card form-card">
        <view class="form-item"><text class="form-label">工作亮点</text><textarea v-model="form.advantage" class="textarea-field short" maxlength="200" placeholder="本次工作做得好的地方" /></view>
        <view class="form-item"><text class="form-label">存在问题</text><textarea v-model="form.problem" class="textarea-field short" maxlength="200" placeholder="需要改进的问题" /></view>
        <view class="form-item"><text class="form-label">改进建议 <text class="required">*</text></text><textarea v-model="form.suggestion" class="textarea-field" maxlength="500" placeholder="结合计划和实际结果给出具体建议" /></view>
        <view class="form-item"><text class="form-label">明日要求</text><textarea v-model="form.tomorrowRequirement" class="textarea-field short" maxlength="200" placeholder="下一步行动要求" /></view>
        <button class="primary-button full-button" :disabled="!canSubmit" :loading="submitting" @click="submitEvaluation">提交评价</button>
      </view>
    </view>
  </view>
</template>

<script>
import { createEvaluation } from '../../../api/evaluation'
import { fetchWorkResultDetail } from '../../../api/process'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'OfficeManagerEvaluationPage',
  data() {
    return { submitting: false, memberUserId: 0, memberName: '', resultId: 0, planId: 0, result: {}, form: { advantage: '', problem: '', suggestion: '', tomorrowRequirement: '' } }
  },
  computed: {
    canSubmit() { return this.memberUserId > 0 && this.resultId > 0 && this.planId > 0 },
    resultSummary() { return this.result.resultContent || this.result.resultNo || (this.resultId ? '已关联审核通过的工作结果' : '尚未选择工作结果') }
  },
  onLoad(options) {
    this.memberUserId = Number(options && options.memberUserId) || 0
    this.memberName = decodeURIComponent((options && options.memberName) || '')
    this.resultId = Number(options && options.resultId) || 0
    this.planId = Number(options && options.planId) || 0
    if (this.resultId) this.loadResult()
  },
  methods: {
    initials(name) { return (name || '员').slice(0, 1) },
    async loadResult() {
      try { this.result = await fetchWorkResultDetail(this.resultId) || {}; this.planId = Number(this.result.planId || this.planId) }
      catch (error) { uni.showToast({ title: error.message || '结果详情加载失败', icon: 'none' }) }
    },
    async submitEvaluation() {
      if (!this.canSubmit || !this.form.suggestion.trim()) { uni.showToast({ title: '请填写改进建议', icon: 'none' }); return }
      const manager = getCurrentUserCache() || {}
      this.submitting = true
      try {
        await createEvaluation({ resultId: this.resultId, planId: this.planId, evaluatedUserId: this.memberUserId, evaluatorUserId: manager.id || manager.userId || 0, evaluationDate: this.today(), advantage: this.form.advantage.trim(), problem: this.form.problem.trim(), suggestion: this.form.suggestion.trim(), tomorrowRequirement: this.form.tomorrowRequirement.trim(), evaluationContent: this.form.suggestion.trim(), aiGenerated: 0 })
        uni.showToast({ title: '评价已提交', icon: 'success' }); setTimeout(() => uni.navigateBack(), 500)
      } catch (error) { uni.showToast({ title: error.message || '提交失败', icon: 'none' }) }
      finally { this.submitting = false }
    },
    today() { const date = new Date(); return `${date.getFullYear()}-${`${date.getMonth() + 1}`.padStart(2, '0')}-${`${date.getDate()}`.padStart(2, '0')}` }
  }
}
</script>

<style scoped>
.form-page{background:#f6f7fb}.compact-header{min-height:260rpx;padding-top:80rpx;text-align:center}.context-card{display:flex;align-items:center;gap:18rpx}.context-avatar{display:flex;align-items:center;justify-content:center;width:72rpx;height:72rpx;border-radius:50%;color:#fff;background:linear-gradient(135deg,#1677ff,#7b2cff);font-size:28rpx;font-weight:800}.warning-card{padding:20rpx;margin-bottom:18rpx;border-radius:14rpx;color:#ad6800;background:#fff7e6;font-size:22rpx}.form-card,.form-item{display:flex;flex-direction:column;gap:16rpx}.form-label{color:#344054;font-size:25rpx;font-weight:700}.required{color:#ff4d4f}.textarea-field{width:100%;height:180rpx;padding:20rpx;border:1rpx solid #e8ecf3;border-radius:12rpx;color:#111827;background:#f8fafc;font-size:25rpx;line-height:1.5}.textarea-field.short{height:124rpx}.full-button{width:100%;margin-top:8rpx}
</style>
