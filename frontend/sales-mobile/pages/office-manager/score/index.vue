<template>
  <view class="page form-page">
    <mobile-back-button />
    <view class="brand-header compact-header"><text class="brand-header__title">周评分</text><text class="brand-header__meta">基于成员周报和系统数据评分</text></view>
    <view class="content">
      <view class="card context-card"><view class="context-avatar">{{ initials(memberName) }}</view><view><text class="list-title">{{ memberName || '未选择团队成员' }}</text><text class="list-desc">评分周期：{{ periodCode || '未选择周报' }}</text></view><text class="final-score">{{ averageScore }}分</text></view>
      <view v-if="!canSubmit" class="warning-card">请从“团队成员 → 评价/周评分 → 周评分”进入，系统会自动关联成员和周期。</view>
      <view class="card score-card">
        <view v-for="field in scoreFields" :key="field.key" class="score-row"><text>{{ field.label }}</text><input v-model="scores[field.key]" type="number" maxlength="3" /><text>分</text></view>
        <view class="form-item"><text class="form-label">经理点评</text><textarea v-model="comment" class="textarea-field" maxlength="300" placeholder="结合本周计划、结果和目标达成情况进行点评" /></view>
        <button class="primary-button full-button" :disabled="!canSubmit" :loading="submitting" @click="submitWeekScore">提交周评分</button>
      </view>
    </view>
  </view>
</template>

<script>
import { submitScore } from '../../../api/evaluation'
import { getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'OfficeManagerScorePage',
  data() {
    return { submitting: false, memberUserId: 0, memberName: '', periodCode: '', comment: '', scores: { plan: 85, result: 85, target: 85, project: 85, attitude: 85, collaboration: 85 }, scoreFields: [{ key: 'plan', label: '计划执行' }, { key: 'result', label: '结果质量' }, { key: 'target', label: '目标达成' }, { key: 'project', label: '重点项目' }, { key: 'attitude', label: '工作态度' }, { key: 'collaboration', label: '团队协作' }] }
  },
  computed: {
    canSubmit() { return this.memberUserId > 0 && Boolean(this.periodCode) },
    averageScore() { const values = Object.values(this.scores).map(Number).filter((item) => !Number.isNaN(item)); return values.length ? Math.round(values.reduce((sum, item) => sum + item, 0) / values.length) : 0 }
  },
  onLoad(options) { this.memberUserId = Number(options && options.memberUserId) || 0; this.memberName = decodeURIComponent((options && options.memberName) || ''); this.periodCode = decodeURIComponent((options && options.periodCode) || '') },
  methods: {
    initials(name) { return (name || '员').slice(0, 1) },
    async submitWeekScore() {
      const values = Object.values(this.scores).map(Number)
      if (!this.canSubmit || values.some((value) => Number.isNaN(value) || value < 0 || value > 100)) { uni.showToast({ title: '各项分数应为 0-100', icon: 'none' }); return }
      const manager = getCurrentUserCache() || {}; const evaluatorUserId = manager.id || manager.userId || 0; const finalScore = this.averageScore
      this.submitting = true
      try {
        await submitScore({ scorePeriod: 1, periodCode: this.periodCode, userId: this.memberUserId, evaluatorUserId, planScore: Number(this.scores.plan), resultScore: Number(this.scores.result), targetScore: Number(this.scores.target), projectScore: Number(this.scores.project), attitudeScore: Number(this.scores.attitude), collaborationScore: Number(this.scores.collaboration), totalScore: finalScore, managerAdjustScore: 0, finalScore, scoreComment: this.comment.trim() })
        uni.showToast({ title: '评分已提交', icon: 'success' }); setTimeout(() => uni.navigateBack(), 500)
      } catch (error) { uni.showToast({ title: error.message || '提交失败', icon: 'none' }) }
      finally { this.submitting = false }
    }
  }
}
</script>

<style scoped>
.form-page{background:#f6f7fb}.compact-header{min-height:260rpx;padding-top:80rpx;text-align:center}.context-card{display:flex;align-items:center;gap:18rpx}.context-avatar{display:flex;align-items:center;justify-content:center;width:72rpx;height:72rpx;border-radius:50%;color:#fff;background:linear-gradient(135deg,#1677ff,#7b2cff);font-size:28rpx;font-weight:800}.context-card>view:nth-child(2){flex:1}.final-score{color:#4b3cff;font-size:34rpx;font-weight:800}.warning-card{padding:20rpx;margin-bottom:18rpx;border-radius:14rpx;color:#ad6800;background:#fff7e6;font-size:22rpx}.score-card{padding-top:8rpx}.score-row{display:flex;align-items:center;padding:20rpx 0;border-bottom:1rpx solid #eef1f6;color:#344054;font-size:25rpx}.score-row>text:first-child{flex:1}.score-row input{width:110rpx;height:62rpx;margin-right:8rpx;border:1rpx solid #d9ddff;border-radius:10rpx;color:#4b3cff;background:#f8fafc;font-size:27rpx;font-weight:800;text-align:center}.form-item{display:flex;flex-direction:column;gap:14rpx;margin-top:24rpx}.form-label{font-size:25rpx;font-weight:700}.textarea-field{width:100%;height:160rpx;padding:20rpx;border:1rpx solid #e8ecf3;border-radius:12rpx;background:#f8fafc;font-size:25rpx}.full-button{width:100%;margin-top:24rpx}
</style>
