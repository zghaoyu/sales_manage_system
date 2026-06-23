<template>
  <view class="page">
    <view class="brand-header compact-header">
      <text class="brand-header__title">团队成员</text>
      <text class="brand-header__meta">查看成员计划、结果、日报和周报</text>
    </view>

    <view class="content">
      <view class="card">
        <view class="card-row">
          <view>
            <text class="list-title">团队成员</text>
            <text class="list-desc">共 {{ members.length }} 名销售主任</text>
          </view>
          <button class="ghost-button small-button" :loading="loading" @click="loadMembers">刷新</button>
        </view>
      </view>

      <view v-if="loading" class="card state-card">
        <text class="list-title">加载团队成员中</text>
      </view>
      <view v-else-if="errorMessage" class="card state-card">
        <text class="list-title">团队成员加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>
      <view v-else-if="members.length === 0" class="card state-card">
        <text class="list-title">暂无团队成员</text>
        <text class="list-desc">同步组织和员工后会展示本办事处成员。</text>
      </view>
      <view v-else class="card">
        <view v-for="member in members" :key="member.userId" class="member-row" @click="goProfile(member)">
          <view class="avatar">{{ initials(member.username) }}</view>
          <view class="member-main">
            <text class="list-title">{{ member.username || `用户 ${member.userId}` }}</text>
            <text class="list-desc">{{ member.employeeNo || '-' }} · {{ member.roleName || '-' }}</text>
          </view>
          <view class="member-score"><text>{{ member.score || 0 }}分</text><text class="member-arrow">›</text></view>
        </view>
      </view>
    </view>
    <office-manager-tab-bar current="team" />
  </view>
</template>

<script>
import { fetchTeamMembers } from '../../../api/officeManager'

export default {
  name: 'OfficeManagerTeamPage',
  data() {
    return {
      loading: false,
      errorMessage: '',
      members: []
    }
  },
  onLoad() {
    this.loadMembers()
  },
  methods: {
    async loadMembers() {
      this.loading = true
      this.errorMessage = ''
      try {
        const rows = await fetchTeamMembers()
        this.members = Array.isArray(rows) ? rows : []
      } catch (error) {
        this.errorMessage = error.message || '请求失败'
        this.members = []
      } finally {
        this.loading = false
      }
    },
    initials(name) {
      return (name || '员').slice(0, 1)
    },
    goProfile(member) {
      uni.navigateTo({ url: `/pages/office-manager/member-profile/index?id=${member.userId}` })
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 220rpx;
  padding-top: 78rpx;
  text-align: center;
}

.member-row {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #eef1f6;
}

.member-row:last-child {
  border-bottom: 0;
}

.avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  color: #ffffff;
  background: linear-gradient(135deg, #1677ff, #7b2cff);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30rpx;
  font-weight: 700;
}

.member-main {
  flex: 1;
  min-width: 0;
}
.member-score{display:flex;align-items:center;gap:12rpx;color:#4b3cff;font-size:24rpx;font-weight:700}.member-arrow{color:#98a2b3;font-size:36rpx}

.state-card {
  min-height: 150rpx;
}

.small-button {
  height: 60rpx;
  padding: 0 22rpx;
}
</style>
