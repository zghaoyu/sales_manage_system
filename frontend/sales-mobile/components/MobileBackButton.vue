<template>
  <button v-if="visible" class="mobile-back-button" @click="goBack">
    <text class="mobile-back-button__icon">‹</text>
    <text class="mobile-back-button__text">返回</text>
  </button>
</template>

<script>
import { getCurrentUserCache, getPermissionSummaryCache } from '../utils/token'

const ROOT_ROUTES = [
  'pages/auth/login/index',
  'pages/sales-director/workbench/index',
  'pages/sales-director/plans/index',
  'pages/sales-director/report/index',
  'pages/sales-director/profile/index',
  'pages/office-manager/workbench/index',
  'pages/division-director/h5/index'
]

export default {
  name: 'MobileBackButton',
  data() {
    return {
      visible: false
    }
  },
  mounted() {
    this.refreshVisible()
  },
  methods: {
    refreshVisible() {
      const pages = typeof getCurrentPages === 'function' ? getCurrentPages() : []
      const currentRoute = pages.length ? pages[pages.length - 1].route : ''
      this.visible = Boolean(currentRoute) && !ROOT_ROUTES.includes(currentRoute)
    },
    goBack() {
      const pages = typeof getCurrentPages === 'function' ? getCurrentPages() : []
      if (pages.length > 1) {
        uni.navigateBack()
        return
      }
      uni.reLaunch({ url: this.fallbackRoute() })
    },
    fallbackRoute() {
      const user = getCurrentUserCache() || {}
      const permission = getPermissionSummaryCache() || {}
      const roles = user.roleCodes || permission.roleList || []
      if (roles.includes('ROLE_DIVISION_DIRECTOR')) {
        return '/pages/division-director/h5/index'
      }
      if (roles.includes('ROLE_OFFICE_MANAGER')) {
        return '/pages/office-manager/workbench/index'
      }
      return '/pages/sales-director/workbench/index'
    }
  }
}
</script>

<style scoped>
.mobile-back-button {
  position: fixed;
  z-index: 50;
  top: calc(14rpx + env(safe-area-inset-top));
  left: 24rpx;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 112rpx;
  height: 48rpx;
  padding: 0 18rpx 0 12rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.5);
  border-radius: 999rpx;
  color: #ffffff;
  background: rgba(17, 24, 39, 0.28);
  box-shadow: 0 8rpx 24rpx rgba(17, 24, 39, 0.18);
  backdrop-filter: blur(12rpx);
}

.mobile-back-button__icon {
  margin-right: 4rpx;
  font-size: 36rpx;
  line-height: 1;
}

.mobile-back-button__text {
  font-size: 24rpx;
  font-weight: 600;
}
</style>
