<template>
  <view class="page profile-page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__title">销售主任详情</text>
    </view>

    <view class="member-card">
      <view class="avatar">{{ initials(member.username) }}</view>
      <view class="member-main">
        <text class="member-name">{{ member.username || '团队成员' }} <text class="role-tag">销售主任</text></text>
        <text class="list-desc">{{ member.employeeNo || '-' }} · {{ member.roleName || '办事处团队' }}</text>
      </view>
      <text class="member-score">{{ member.score || 0 }}分</text>
    </view>

    <view class="content profile-content">
      <view v-if="errorMessages.length" class="warning-card">{{ errorMessages.join('；') }}</view>
      <view class="stat-grid">
        <view><text>{{ plans.length }}</text><text>工作计划</text></view>
        <view><text>{{ results.length }}</text><text>工作结果</text></view>
        <view><text>{{ dailyReports.length }}</text><text>日报</text></view>
        <view><text>{{ weeklyReports.length }}</text><text>周报</text></view>
      </view>

      <scroll-view class="member-tabs" scroll-x>
        <view v-for="tab in tabs" :key="tab.value" :class="['member-tab', activeTab === tab.value ? 'active' : '']" @click="activeTab = tab.value">{{ tab.label }}</view>
      </scroll-view>

      <view v-if="loading" class="card state-card"><text class="list-title">加载成员业务数据中</text></view>

      <view v-else-if="activeTab === 'plan'" class="card list-card">
        <view v-if="!plans.length" class="empty-line">暂无工作计划</view>
        <view v-for="plan in plans" :key="plan.id" class="business-row">
          <view class="row-head"><text>{{ plan.planDate || '-' }}</text><text class="pill">{{ statusText(plan.planStatus) }}</text></view>
          <text class="business-title">{{ plan.planContent || plan.planNo || '-' }}</text>
          <text class="list-desc">{{ plan.workType || '工作计划' }}</text>
        </view>
      </view>

      <view v-else-if="activeTab === 'result'" class="card list-card">
        <view v-if="!results.length" class="empty-line">暂无工作结果</view>
        <view v-for="result in results" :key="result.id" class="business-row">
          <view class="row-head"><text>{{ result.resultDate || '-' }}</text><text class="pill">{{ statusText(result.auditStatus) }}</text></view>
          <text class="business-title">{{ result.resultContent || result.resultNo || '-' }}</text>
          <view class="row-actions">
            <button class="ghost-button mini-button" @click="viewResult(result)">查看详情</button>
            <button class="primary-button mini-button" :disabled="result.auditStatus !== 'APPROVED'" @click="evaluate(result)">去评价</button>
          </view>
        </view>
      </view>

      <view v-else-if="activeTab === 'daily'" class="card list-card">
        <view v-if="!dailyReports.length" class="empty-line">暂无日报</view>
        <view v-for="report in dailyReports" :key="report.id" class="business-row">
          <view class="row-head"><text>{{ report.reportDate || '-' }}</text><text class="pill">{{ statusText(report.reportStatus) }}</text></view>
          <text class="business-title">{{ report.summary || report.reportNo || '-' }}</text>
          <text class="list-desc">评价时选择同日已审核工作结果，系统会自动关联计划。</text>
        </view>
      </view>

      <view v-else class="card list-card">
        <view v-if="!weeklyReports.length" class="empty-line">暂无周报</view>
        <view v-for="report in weeklyReports" :key="report.id" class="business-row">
          <view class="row-head"><text>{{ report.periodCode || `${report.weekStartDate || ''}~${report.weekEndDate || ''}` }}</text><text class="pill">{{ statusText(report.reportStatus) }}</text></view>
          <text class="business-title">{{ report.workSummary || report.targetSummary || report.reportNo || '-' }}</text>
          <text class="list-desc">{{ report.achievementSummary || report.problemSummary || '暂无成果摘要' }}</text>
          <button class="primary-button score-button" @click="score(report)">周评分</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { fetchTeamMembers } from '../../../api/officeManager'
import { fetchMyDailyReports, fetchMyWeeklyReports, fetchMyWorkPlans, fetchMyWorkResults } from '../../../api/process'

export default {
  name: 'OfficeManagerMemberProfilePage',
  data() {
    return {
      id: '', loading: true, member: {}, plans: [], results: [], dailyReports: [], weeklyReports: [], errorMessages: [], activeTab: 'plan',
      tabs: [
        { label: '计划', value: 'plan' }, { label: '结果', value: 'result' }, { label: '日报', value: 'daily' }, { label: '评价/周评分', value: 'weekly' }
      ]
    }
  },
  onLoad(options) { this.id = options && options.id ? String(options.id) : ''; this.loadMember() },
  methods: {
    async loadMember() {
      this.loading = true; this.errorMessages = []
      const query = { memberUserId: Number(this.id) }
      const requests = [fetchTeamMembers(), fetchMyWorkPlans(query), fetchMyWorkResults(query), fetchMyDailyReports(query), fetchMyWeeklyReports(query)]
      const settled = await Promise.all(requests.map((promise) => promise.then((value) => ({ value })).catch((error) => ({ error }))))
      const members = !settled[0].error && Array.isArray(settled[0].value) ? settled[0].value : []
      this.member = members.find((item) => String(item.userId) === this.id) || {}
      const keys = ['members', 'plans', 'results', 'dailyReports', 'weeklyReports']
      const labels = ['成员', '计划', '结果', '日报', '周报']
      settled.forEach((item, index) => {
        if (item.error) this.errorMessages.push(`${labels[index]}加载失败：${item.error.message || '请求失败'}`)
        else if (index > 0) this[keys[index]] = Array.isArray(item.value) ? item.value : []
      })
      this.loading = false
    },
    initials(name) { return (name || '员').slice(0, 1) },
    statusText(status) {
      return { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回', DRAFT: '草稿', SUBMITTED: '已提交' }[status] || status || '未提交'
    },
    viewResult(result) { uni.navigateTo({ url: `/pages/office-manager/result-detail/index?id=${result.id}` }) },
    evaluate(result) {
      if (result.auditStatus !== 'APPROVED') { uni.showToast({ title: '结果审核通过后才能评价', icon: 'none' }); return }
      const name = encodeURIComponent(this.member.username || this.member.employeeNo || '团队成员')
      uni.navigateTo({ url: `/pages/office-manager/evaluation/index?memberUserId=${this.id}&memberName=${name}&resultId=${result.id}&planId=${result.planId}` })
    },
    score(report) {
      const name = encodeURIComponent(this.member.username || this.member.employeeNo || '团队成员')
      const period = encodeURIComponent(report.periodCode || '')
      uni.navigateTo({ url: `/pages/office-manager/score/index?memberUserId=${this.id}&memberName=${name}&periodCode=${period}` })
    }
  }
}
</script>

<style scoped>
.profile-page{background:#f6f7fb}.compact-header{min-height:230rpx;padding-top:76rpx;text-align:center}.member-card{position:relative;z-index:2;display:flex;align-items:center;gap:18rpx;margin:-58rpx 24rpx 0;padding:26rpx;border-radius:20rpx;background:#fff;box-shadow:0 8rpx 28rpx rgba(31,41,55,.12)}.avatar{display:flex;align-items:center;justify-content:center;width:82rpx;height:82rpx;border-radius:50%;color:#fff;background:linear-gradient(135deg,#1677ff,#7b2cff);font-size:32rpx;font-weight:800}.member-main{flex:1}.member-name{display:block;color:#111827;font-size:29rpx;font-weight:800}.role-tag{padding:4rpx 10rpx;border-radius:8rpx;color:#4b3cff;background:#f1efff;font-size:19rpx}.member-score{color:#4b3cff;font-size:28rpx;font-weight:800}.profile-content{margin-top:0;padding-top:24rpx}.warning-card{padding:20rpx;margin-bottom:18rpx;border-radius:14rpx;color:#ad6800;background:#fff7e6;font-size:22rpx}.stat-grid{display:grid;grid-template-columns:repeat(4,1fr);margin-bottom:20rpx;border-radius:16rpx;background:#fff;box-shadow:0 4rpx 16rpx rgba(75,60,255,.06)}.stat-grid view{padding:22rpx 5rpx;text-align:center;border-right:1rpx solid #eef1f6}.stat-grid view:last-child{border:0}.stat-grid text{display:block}.stat-grid text:first-child{color:#4b3cff;font-size:30rpx;font-weight:800}.stat-grid text:last-child{margin-top:6rpx;color:#667085;font-size:19rpx}.member-tabs{margin-bottom:18rpx;white-space:nowrap;background:#fff}.member-tab{display:inline-block;padding:22rpx 28rpx;color:#667085;font-size:25rpx}.member-tab.active{color:#4b3cff;font-weight:800;border-bottom:4rpx solid #4b3cff}.list-card{padding-top:8rpx;padding-bottom:8rpx}.business-row{padding:24rpx 0;border-bottom:1rpx solid #eef1f6}.business-row:last-child{border:0}.row-head{display:flex;align-items:center;justify-content:space-between;color:#344054;font-size:22rpx}.business-title{display:block;margin:14rpx 0 8rpx;color:#111827;font-size:27rpx;font-weight:700;line-height:1.5}.row-actions{display:flex;justify-content:flex-end;gap:14rpx;margin-top:18rpx}.mini-button{height:60rpx;padding:0 24rpx;font-size:23rpx}.score-button{width:100%;height:64rpx;margin-top:18rpx}.empty-line{padding:42rpx 0;color:#98a2b3;font-size:24rpx;text-align:center}.state-card{min-height:150rpx}
</style>
