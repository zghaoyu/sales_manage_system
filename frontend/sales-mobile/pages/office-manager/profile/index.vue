<template>
  <view class="page profile-page">
    <view class="brand-header profile-header">
      <view class="profile-avatar">{{ initials(userName) }}</view>
      <text class="brand-header__title">{{ userName }}</text>
      <text class="brand-header__meta">{{ employeeNo }} · 办事处经理</text>
    </view>
    <view class="content">
      <view class="card">
        <view class="profile-row"><text>当前角色</text><text>办事处经理</text></view>
        <view class="profile-row"><text>员工工号</text><text>{{ employeeNo }}</text></view>
        <view class="profile-row"><text>数据范围</text><text>{{ currentUser.dataScope || 'OFFICE' }}</text></view>
      </view>
      <button class="ghost-button logout-button" @click="logout">退出登录</button>
    </view>
    <office-manager-tab-bar current="profile" />
  </view>
</template>

<script>
import { clearAccessToken, getCurrentUserCache } from '../../../utils/token'

export default {
  name: 'OfficeManagerProfilePage',
  computed: {
    currentUser() { return getCurrentUserCache() || {} },
    userName() { return this.currentUser.username || this.currentUser.employeeNo || '办事处经理' },
    employeeNo() { return this.currentUser.employeeNo || '-' }
  },
  methods: {
    initials(name) { return (name || '管').slice(0, 1) },
    logout() {
      clearAccessToken()
      uni.reLaunch({ url: '/pages/auth/login/index' })
    }
  }
}
</script>

<style scoped>
.profile-page{background:#f6f7fb}.profile-header{display:flex;align-items:center;flex-direction:column;min-height:330rpx;padding-top:78rpx;text-align:center}.profile-avatar{display:flex;align-items:center;justify-content:center;width:104rpx;height:104rpx;margin-bottom:18rpx;border:4rpx solid rgba(255,255,255,.8);border-radius:50%;color:#4b3cff;background:#fff;font-size:40rpx;font-weight:800}.profile-row{display:flex;align-items:center;justify-content:space-between;padding:24rpx 0;border-bottom:1rpx solid #eef1f6;color:#667085;font-size:26rpx}.profile-row text:last-child{color:#111827;font-weight:700}.logout-button{width:100%;margin-top:28rpx;color:#ff4d4f;border-color:#ffd6d6}
</style>
