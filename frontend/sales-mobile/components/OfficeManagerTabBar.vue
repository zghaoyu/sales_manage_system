<template>
  <view class="manager-tabbar">
    <view
      v-for="item in items"
      :key="item.key"
      :class="['manager-tabbar__item', current === item.key ? 'manager-tabbar__item--active' : '']"
      @click="switchPage(item)"
    >
      <view class="manager-tabbar__icon">{{ item.icon }}</view>
      <text>{{ item.label }}</text>
      <text v-if="item.key === 'approvals' && badge" class="manager-tabbar__badge">{{ badge > 99 ? '99+' : badge }}</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'OfficeManagerTabBar',
  props: {
    current: { type: String, default: 'home' },
    badge: { type: Number, default: 0 }
  },
  data() {
    return {
      items: [
        { key: 'home', label: '首页', icon: '首', url: '/pages/office-manager/workbench/index' },
        { key: 'approvals', label: '待审核', icon: '审', url: '/pages/office-manager/approvals/index' },
        { key: 'targets', label: '目标', icon: '标', url: '/pages/office-manager/targets/index' },
        { key: 'team', label: '团队', icon: '团', url: '/pages/office-manager/team/index' },
        { key: 'profile', label: '我的', icon: '我', url: '/pages/office-manager/profile/index' }
      ]
    }
  },
  methods: {
    switchPage(item) {
      if (item.key !== this.current) {
        uni.redirectTo({ url: item.url })
      }
    }
  }
}
</script>

<style scoped>
.manager-tabbar {
  position: fixed;
  z-index: 50;
  right: 20rpx;
  bottom: calc(16rpx + env(safe-area-inset-bottom));
  left: 20rpx;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  min-height: 116rpx;
  padding: 12rpx 8rpx;
  border: 1rpx solid #edf0f7;
  border-radius: 24rpx;
  background: #ffffff;
  box-shadow: 0 12rpx 40rpx rgba(31, 41, 55, 0.14);
}

.manager-tabbar__item {
  position: relative;
  display: flex;
  align-items: center;
  flex-direction: column;
  justify-content: center;
  gap: 6rpx;
  color: #667085;
  font-size: 21rpx;
}

.manager-tabbar__item--active {
  color: #4b3cff;
  font-weight: 700;
}

.manager-tabbar__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44rpx;
  height: 44rpx;
  border-radius: 14rpx;
  font-size: 21rpx;
  font-weight: 800;
}

.manager-tabbar__item--active .manager-tabbar__icon {
  color: #ffffff;
  background: linear-gradient(135deg, #1677ff, #7b2cff);
  box-shadow: 0 6rpx 16rpx rgba(75, 60, 255, 0.24);
}

.manager-tabbar__badge {
  position: absolute;
  top: 0;
  left: 54%;
  min-width: 30rpx;
  height: 30rpx;
  padding: 0 7rpx;
  border: 3rpx solid #ffffff;
  border-radius: 999rpx;
  color: #ffffff;
  background: #ff4d4f;
  font-size: 17rpx;
  line-height: 27rpx;
  text-align: center;
}
</style>
