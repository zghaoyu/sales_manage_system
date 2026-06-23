<template>
  <view class="division-tabbar">
    <button
      v-for="item in items"
      :key="item.key"
      :class="['division-tabbar__item', active === item.key ? 'is-active' : '']"
      @click="go(item)"
    >
      <text class="division-tabbar__icon">{{ item.icon }}</text>
      <text class="division-tabbar__label">{{ item.label }}</text>
    </button>
  </view>
</template>

<script>
const ITEMS = [
  { key: 'home', label: '首页', icon: '⌂', url: '/pages/division-director/h5/index' },
  { key: 'offices', label: '办事处', icon: '▣', url: '/pages/division-director/module/index?module=offices' },
  { key: 'targets', label: '目标', icon: '◎', url: '/pages/division-director/module/index?module=targets' },
  { key: 'profile', label: '我的', icon: '◉', url: '/pages/division-director/module/index?module=profile' }
]

export default {
  name: 'DivisionDirectorTabBar',
  props: {
    active: {
      type: String,
      default: 'home'
    }
  },
  data() {
    return {
      items: ITEMS
    }
  },
  methods: {
    go(item) {
      if (item.key === this.active) {
        return
      }
      if (item.key === 'home') {
        uni.reLaunch({ url: item.url })
        return
      }
      uni.redirectTo({ url: item.url })
    }
  }
}
</script>

<style scoped>
.division-tabbar {
  position: fixed;
  right: 14rpx;
  bottom: calc(10rpx + env(safe-area-inset-bottom));
  left: 14rpx;
  z-index: 40;
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  min-height: 104rpx;
  padding: 10rpx 8rpx;
  border: 1rpx solid #edf0f7;
  border-radius: 22rpx;
  background: #ffffff;
  box-shadow: 0 10rpx 34rpx rgba(31, 41, 55, 0.14);
}

.division-tabbar__item {
  display: flex;
  min-width: 0;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6rpx;
  color: #667085;
}

.division-tabbar__icon,
.division-tabbar__label {
  display: block;
}

.division-tabbar__icon {
  width: 38rpx;
  height: 38rpx;
  border-radius: 12rpx;
  font-size: 25rpx;
  line-height: 38rpx;
  text-align: center;
}

.division-tabbar__label {
  overflow: hidden;
  max-width: 96rpx;
  font-size: 20rpx;
  line-height: 1.2;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.division-tabbar__item.is-active {
  color: #4b3cff;
  font-weight: 800;
}

.division-tabbar__item.is-active .division-tabbar__icon {
  color: #ffffff;
  background: linear-gradient(135deg, #1677ff, #7b2cff);
}
</style>
