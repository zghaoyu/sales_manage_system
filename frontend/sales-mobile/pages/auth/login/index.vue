<template>
  <view class="login-page">
    <view class="login-hero">
      <view class="brand-mark">SPM</view>
      <text class="login-hero__eyebrow">XJ-SPM</text>
      <text class="login-hero__title">销售过程管理</text>
      <text class="login-hero__meta">{{ runtimeInfo.isFeishu ? '飞书 H5 自动免登入口' : '本地开发模式' }}</text>
    </view>

    <view class="login-panel">
      <text class="panel-title">{{ runtimeInfo.isFeishu ? '正在准备飞书免登' : '本地开发模式' }}</text>
      <text class="panel-desc">
        {{ runtimeInfo.isFeishu ? '检测到飞书/Lark 容器，将自动获取 code 并调用后端登录。' : '当前不是飞书容器，请输入本地联调 code 或 SFA token。' }}
      </text>
      <text v-if="autoLoginMessage" class="mode-tip">{{ autoLoginMessage }}</text>

      <view class="action-stack">
        <button class="login-primary" :loading="loading" @click="handleFeishuLogin">飞书免登进入</button>
        <button class="login-secondary" :loading="loading" @click="handleSfaLogin">SFA 入口进入</button>
      </view>

      <view v-if="showTestAccounts" class="test-panel">
        <view class="section-heading">
          <text class="section-title">测试账号登录</text>
          <text class="section-meta">验证码固定 123456，走真实登录接口</text>
        </view>
        <view class="test-grid">
          <button
            v-for="account in testAccounts"
            :key="account.mobile"
            class="test-account"
            :loading="loadingMobile === account.mobile"
            :disabled="loading"
            @click="handleTestAccountLogin(account)"
          >
            <text class="test-account__name">{{ account.name }}</text>
            <text class="test-account__meta">{{ account.role }} · {{ account.mobile }}</text>
            <text class="test-account__desc">{{ account.desc }}</text>
          </button>
        </view>
        <view class="manual-test">
          <input class="input" v-model="manualMobile" type="number" placeholder="输入测试手机号" />
          <button
            class="login-secondary"
            :loading="loadingMobile === manualMobile"
            :disabled="loading || !manualMobile"
            @click="handleManualSmsLogin"
          >
            使用手机号登录
          </button>
        </view>
      </view>

      <view class="status-grid">
        <view class="status-item">
          <text class="status-label">入口来源</text>
          <text class="status-value">{{ entryContext.source }}</text>
        </view>
        <view class="status-item">
          <text class="status-label">SFA Token</text>
          <text class="status-value">{{ entryContext.sfaToken ? '已获取' : '待获取' }}</text>
        </view>
        <view class="status-item">
          <text class="status-label">JSBridge</text>
          <text class="status-value">{{ runtimeInfo.canRequestAuthCode ? '可用' : '未就绪' }}</text>
        </view>
        <view class="status-item">
          <text class="status-label">运行模式</text>
          <text class="status-value">{{ runtimeInfo.isFeishu ? '飞书/Lark' : '本地开发模式' }}</text>
        </view>
      </view>

      <view class="debug-panel">
        <button class="debug-toggle" @click="showDebug = !showDebug">
          {{ showDebug ? '收起联调参数' : '展开联调参数' }}
        </button>
        <view v-if="showDebug" class="debug-form">
        <input class="input" v-model="manualFeishuCode" placeholder="本地联调飞书 code，如 emp:SD001" />
        <input class="input" v-model="manualSfaToken" placeholder="本地联调 SFA token，如 mock-sfa:SD001" />
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { loginByFeishuCode, loginBySfaToken, loginBySms } from '../../../api/auth'
import { getFeishuAuthCode, getFeishuRuntimeInfo, prepareFeishuSdk } from '../../../utils/feishu'
import { getSfaEntryContext } from '../../../utils/sfaBridge'
import { clearAccessToken } from '../../../utils/token'

const TEST_SMS_CODE = '123456'
const TEST_ACCOUNTS = [
  { name: '销售主任张三', mobile: '13800000006', role: '销售主任', desc: '原始销售主任账号' },
  { name: '王刚', mobile: '13910000001', role: '事业部总监', desc: '测试事业部A' },
  { name: '赵明', mobile: '13910000002', role: '办事处经理', desc: '测试办事处A' },
  { name: '李晨', mobile: '13910000003', role: '销售主任', desc: '测试办事处A' },
  { name: '周雨', mobile: '13910000004', role: '销售主任', desc: '测试办事处A' },
  { name: '吴江中', mobile: '13910000005', role: '暂代负责人', desc: '测试办事处B 闽南区域' },
  { name: '陈南', mobile: '13910000006', role: '销售主任', desc: '吴江中下级' },
  { name: '林海', mobile: '13910000007', role: '销售主任', desc: '吴江中下级' },
  { name: '吴莲玉', mobile: '13910000008', role: '暂代负责人', desc: '测试办事处B 岗西区域' },
  { name: '黄峰', mobile: '13910000009', role: '销售主任', desc: '吴莲玉下级' },
  { name: '郑川', mobile: '13910000010', role: '销售主任', desc: '吴莲玉下级' },
  { name: '张强', mobile: '13910000011', role: '事业部总监', desc: '测试事业部B' },
  { name: '钱峰', mobile: '13910000012', role: '办事处经理', desc: '测试办事处C' },
  { name: '孙安', mobile: '13910000013', role: '销售主任', desc: '测试办事处C' },
  { name: '冯博', mobile: '13910000014', role: '销售主任', desc: '测试办事处C' },
  { name: '杜明南', mobile: '13910000015', role: '暂代负责人', desc: '测试办事处D 闽南区域' },
  { name: '顾成', mobile: '13910000016', role: '销售主任', desc: '杜明南下级' },
  { name: '韩立', mobile: '13910000017', role: '销售主任', desc: '杜明南下级' },
  { name: '高西宁', mobile: '13910000018', role: '暂代负责人', desc: '测试办事处D 岗西区域' },
  { name: '彭辰', mobile: '13910000019', role: '销售主任', desc: '高西宁下级' },
  { name: '罗飞', mobile: '13910000020', role: '销售主任', desc: '高西宁下级' }
]

export default {
  name: 'MobileLoginPage',
  data() {
    return {
      loading: false,
      entryContext: {
        source: 'DIRECT',
        employeeNo: '',
        sfaToken: ''
      },
      runtimeInfo: {
        isFeishu: false,
        canRequestAuthCode: false
      },
      autoLoginTried: false,
      autoLoginMessage: '',
      showDebug: false,
      manualFeishuCode: '',
      manualSfaToken: '',
      manualMobile: '',
      loadingMobile: '',
      testAccounts: TEST_ACCOUNTS
    }
  },
  onLoad() {
    this.initializeLogin()
  },
  methods: {
    async initializeLogin() {
      this.entryContext = getSfaEntryContext()
      this.runtimeInfo = getFeishuRuntimeInfo()
      this.showDebug = !this.runtimeInfo.isFeishu
      try {
        await prepareFeishuSdk()
        this.runtimeInfo = getFeishuRuntimeInfo()
      } catch (error) {
        if (this.runtimeInfo.isFeishu) {
          this.autoLoginMessage = error.message || '飞书 JSBridge 初始化失败'
        }
      }
      if (this.runtimeInfo.isFeishu) {
        this.autoLoginMessage = '已识别飞书/Lark 环境，正在自动登录。'
        this.autoLoginTried = true
        await this.handleFeishuLogin()
      } else {
        this.showDebug = true
      }
    },
    async handleFeishuLogin() {
      if (this.loading) {
        return
      }
      this.loading = true
      try {
        if (!this.manualFeishuCode) {
          await prepareFeishuSdk()
        }
        this.runtimeInfo = getFeishuRuntimeInfo()
        const code = this.manualFeishuCode || await getFeishuAuthCode()
        if (!code) {
          throw new Error('本地开发模式需输入联调 code，如 emp:SD001')
        }
        const result = await loginByFeishuCode(code)
        await this.saveStoreContext(result)
        this.redirectByRole(result.currentUser, result.permissionSummary)
      } catch (error) {
        this.autoLoginMessage = `飞书登录失败：${error.message || '登录失败'}`
        uni.showToast({ title: error.message || '登录失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async handleSfaLogin() {
      if (this.loading) {
        return
      }
      this.loading = true
      try {
        const token = this.entryContext.sfaToken || this.manualSfaToken
        if (!token) {
          throw new Error('缺少 SFA token')
        }
        const result = await loginBySfaToken(token)
        await this.saveStoreContext(result)
        this.redirectByRole(result.currentUser, result.permissionSummary)
      } catch (error) {
        uni.showToast({ title: error.message || '登录失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async handleTestAccountLogin(account) {
      await this.handleSmsLogin(account.mobile)
    },
    async handleManualSmsLogin() {
      await this.handleSmsLogin(this.manualMobile)
    },
    async handleSmsLogin(mobile) {
      if (this.loading || !mobile) {
        return
      }
      this.loading = true
      this.loadingMobile = mobile
      try {
        const result = await loginBySms(mobile, TEST_SMS_CODE)
        await this.saveStoreContext(result)
        this.redirectByRole(result.currentUser, result.permissionSummary)
      } catch (error) {
        uni.showToast({ title: error.message || '测试账号登录失败', icon: 'none' })
      } finally {
        this.loading = false
        this.loadingMobile = ''
      }
    },
    async saveStoreContext(result) {
      if (!this.$store) {
        return
      }
      await this.$store.dispatch('user/setCurrentUser', result.currentUser || {})
      await this.$store.dispatch('permission/setPermissionSummary', result.permissionSummary || {})
    },
    redirectByRole(user, permissionSummary) {
      const roles = permissionSummary && Array.isArray(permissionSummary.roleList)
        ? permissionSummary.roleList
        : (user && Array.isArray(user.roleCodes) ? user.roleCodes : [])
      if (roles.includes('ROLE_DIVISION_DIRECTOR')) {
        uni.reLaunch({ url: '/pages/division-director/h5/index' })
        return
      }
      if (roles.includes('ROLE_OFFICE_MANAGER')) {
        uni.reLaunch({ url: '/pages/office-manager/workbench/index' })
        return
      }
      if (roles.includes('ROLE_SALES_DIRECTOR')) {
        uni.reLaunch({ url: '/pages/sales-director/workbench/index' })
        return
      }
      clearAccessToken()
      const message = '当前角色不允许登录移动端，请使用 PC 管理后台'
      this.autoLoginMessage = message
      uni.showToast({ title: message, icon: 'none' })
    }
  },
  computed: {
    showTestAccounts() {
      return !this.runtimeInfo.isFeishu || this.showDebug
    }
  }
}
</script>

<style scoped>
.login-page {
  display: block;
  overflow-x: hidden;
  min-height: 100vh;
  padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
  color: #14213d;
  background: #f6f8fb;
}

.login-page button::after {
  border: 0;
}

.login-hero {
  display: block;
  width: 100%;
  min-height: 360rpx;
  padding: calc(56rpx + env(safe-area-inset-top)) 40rpx 72rpx;
  color: #ffffff;
  background: linear-gradient(145deg, #1264f6 0%, #2747d8 56%, #6537c8 100%);
}

.brand-mark {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 92rpx;
  height: 92rpx;
  margin-bottom: 28rpx;
  color: #1947d8;
  background: #ffffff;
  border-radius: 20rpx;
  font-size: 28rpx;
  font-weight: 800;
  letter-spacing: 0;
}

.login-hero__eyebrow {
  display: block;
  margin-bottom: 12rpx;
  font-size: 24rpx;
  line-height: 1.3;
  opacity: 0.86;
}

.login-hero__title {
  display: block;
  font-size: 44rpx;
  font-weight: 800;
  line-height: 1.25;
}

.login-hero__meta {
  display: block;
  margin-top: 18rpx;
  font-size: 27rpx;
  line-height: 1.45;
  opacity: 0.9;
}

.login-panel {
  display: block;
  position: relative;
  z-index: 1;
  width: calc(100% - 32px);
  max-width: none;
  margin: -22px 16px 0;
  padding: 34rpx 30rpx 30rpx;
  background: #ffffff;
  border: 1rpx solid #e7edf6;
  border-radius: 16rpx;
  box-shadow: 0 18rpx 46rpx rgba(20, 33, 61, 0.1);
}

.panel-title {
  display: block;
  color: #111827;
  font-size: 34rpx;
  font-weight: 800;
  line-height: 1.3;
}

.panel-desc {
  display: block;
  margin-top: 10rpx;
  color: #667085;
  font-size: 25rpx;
  line-height: 1.5;
}

.mode-tip {
  display: block;
  margin-top: 18rpx;
  padding: 16rpx 18rpx;
  color: #1769ff;
  background: #edf4ff;
  border-radius: 10rpx;
  font-size: 24rpx;
  line-height: 1.45;
}

.action-stack {
  margin-top: 30rpx;
}

.login-primary,
.login-secondary,
.debug-toggle {
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-width: 0;
  height: 88rpx;
  padding: 0 28rpx;
  border-radius: 12rpx;
  font-size: 29rpx;
  font-weight: 800;
  line-height: 1.2;
  letter-spacing: 0;
}

.login-primary {
  color: #ffffff;
  background: #1769ff;
  box-shadow: 0 10rpx 22rpx rgba(23, 105, 255, 0.24);
}

.login-secondary {
  margin-top: 18rpx;
  color: #1769ff;
  background: #edf4ff;
}

.test-panel {
  margin-top: 30rpx;
  padding-top: 26rpx;
  border-top: 1rpx solid #eef2f7;
}

.section-heading {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16rpx;
}

.section-title,
.section-meta {
  display: block;
  line-height: 1.35;
}

.section-title {
  color: #111827;
  font-size: 30rpx;
  font-weight: 800;
}

.section-meta {
  flex: 1;
  color: #667085;
  font-size: 22rpx;
  text-align: right;
}

.test-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14rpx;
  margin-top: 18rpx;
}

.test-account {
  box-sizing: border-box;
  display: block;
  width: 100%;
  min-width: 0;
  min-height: 152rpx;
  padding: 18rpx;
  color: #172033;
  text-align: left;
  background: #fbfcff;
  border: 1rpx solid #e4eaf3;
  border-radius: 12rpx;
}

.test-account__name,
.test-account__meta,
.test-account__desc {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.35;
}

.test-account__name {
  color: #101828;
  font-size: 27rpx;
  font-weight: 800;
}

.test-account__meta {
  margin-top: 8rpx;
  color: #1769ff;
  font-size: 22rpx;
  font-weight: 700;
}

.test-account__desc {
  margin-top: 8rpx;
  color: #667085;
  font-size: 22rpx;
}

.manual-test {
  margin-top: 18rpx;
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16rpx;
  margin-top: 30rpx;
}

.status-item {
  min-height: 104rpx;
  padding: 18rpx;
  background: #f8fafc;
  border: 1rpx solid #edf1f7;
  border-radius: 12rpx;
}

.status-label,
.status-value {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-label {
  color: #8a94a6;
  font-size: 22rpx;
  line-height: 1.35;
}

.status-value {
  margin-top: 10rpx;
  color: #111827;
  font-size: 26rpx;
  font-weight: 700;
  line-height: 1.35;
}

.debug-panel {
  margin-top: 24rpx;
  padding-top: 22rpx;
  border-top: 1rpx solid #eef2f7;
}

.debug-toggle {
  height: 72rpx;
  color: #475467;
  background: #f6f8fb;
  font-size: 25rpx;
  font-weight: 700;
}

.debug-form {
  margin-top: 16rpx;
}

.input {
  box-sizing: border-box;
  width: 100%;
  height: 82rpx;
  margin-top: 16rpx;
  padding: 0 22rpx;
  font-size: 26rpx;
  color: #1f2937;
  background: #ffffff;
  border: 1rpx solid #dbe3ef;
  border-radius: 8rpx;
}
</style>
