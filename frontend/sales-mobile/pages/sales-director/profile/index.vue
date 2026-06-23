<template>
  <view class="page">
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">个人中心</text>
      <text class="brand-header__title">{{ currentUser.username || currentUser.employeeNo || '未登录' }}</text>
      <text class="brand-header__meta">工号 {{ currentUser.employeeNo || '-' }} · {{ roleText }}</text>
    </view>

    <view class="content">
      <view v-if="errorMessage" class="card state-card">
        <text class="list-title">用户信息加载失败</text>
        <text class="list-desc">{{ errorMessage }}</text>
      </view>

      <view class="card">
        <view class="list-item">
          <text class="list-title">姓名</text>
          <text class="list-desc">{{ currentUser.username || '-' }}</text>
        </view>
        <view class="list-item">
          <text class="list-title">工号</text>
          <text class="list-desc">{{ currentUser.employeeNo || '-' }}</text>
        </view>
        <view class="list-item">
          <text class="list-title">职务</text>
          <text class="list-desc">{{ currentUser.positionName || currentUser.jobTitle || '-' }}</text>
        </view>
        <view class="list-item">
          <text class="list-title">事业部</text>
          <text class="list-desc">{{ currentUser.divisionName || currentUser.divisionId || '-' }}</text>
        </view>
        <view class="list-item">
          <text class="list-title">办事处</text>
          <text class="list-desc">{{ currentUser.officeName || currentUser.officeId || '-' }}</text>
        </view>
        <view class="list-item">
          <text class="list-title">上级</text>
          <text class="list-desc">{{ currentUser.managerUsername || '-' }}</text>
        </view>
      </view>

      <view v-if="canEnterManager" class="section-title">
        <text>办事处经理入口</text>
      </view>
      <view v-if="canEnterManager" class="card">
        <view class="manager-entry-row">
          <button class="ghost-button" @click="goManagerWorkbench">经理首页</button>
          <button class="ghost-button" @click="goManagerTeam">团队</button>
          <button class="ghost-button" @click="goManagerApprovals">待审核</button>
        </view>
      </view>

      <view v-if="canEnterDivision" class="section-title">
        <text>事业部总监入口</text>
      </view>
      <view v-if="canEnterDivision" class="card">
        <button class="ghost-button" @click="goDivisionH5">总监 H5 查看端</button>
      </view>
    </view>
  </view>
</template>

<script>
import { getCurrentOrgUser } from '../../../api/auth'
import { getCurrentUserCache, getPermissionSummaryCache, setCurrentUserCache } from '../../../utils/token'

export default {
  name: 'SalesDirectorProfilePage',
  data() {
    return {
      currentUser: getCurrentUserCache() || {},
      errorMessage: ''
    }
  },
  computed: {
    roleText() {
      const permission = getPermissionSummaryCache() || {}
      const roles = this.currentUser.roleCodes || permission.roleList || []
      return roles.length > 0 ? roles.join('、') : '角色未加载'
    },
    canEnterManager() {
      const permission = getPermissionSummaryCache() || {}
      const roles = this.currentUser.roleCodes || permission.roleList || []
      return roles.includes('ROLE_OFFICE_MANAGER')
    },
    canEnterDivision() {
      const permission = getPermissionSummaryCache() || {}
      const roles = this.currentUser.roleCodes || permission.roleList || []
      return roles.includes('ROLE_DIVISION_DIRECTOR')
    }
  },
  onLoad() {
    this.loadCurrentUser()
  },
  methods: {
    async loadCurrentUser() {
      this.errorMessage = ''
      try {
        const user = await getCurrentOrgUser()
        const permission = getPermissionSummaryCache() || {}
        this.currentUser = {
          ...(user || {}),
          roleCodes: (this.currentUser.roleCodes || permission.roleList || [])
        }
        setCurrentUserCache(this.currentUser)
      } catch (error) {
        this.errorMessage = error.message || '请先登录'
      }
    },
    goManagerWorkbench() {
      uni.navigateTo({ url: '/pages/office-manager/workbench/index' })
    },
    goManagerTeam() {
      uni.navigateTo({ url: '/pages/office-manager/team/index' })
    },
    goManagerApprovals() {
      uni.navigateTo({ url: '/pages/office-manager/approvals/index' })
    },
    goDivisionH5() {
      uni.navigateTo({ url: '/pages/division-director/h5/index' })
    }
  }
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.manager-entry-row {
  display: flex;
  gap: 14rpx;
}

.state-card {
  min-height: 150rpx;
}
</style>
