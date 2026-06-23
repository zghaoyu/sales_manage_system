<template>
  <view class="page">
    <mobile-back-button />
    <view class="brand-header compact-header">
      <text class="brand-header__eyebrow">消息中心</text>
      <text class="brand-header__title">我的消息</text>
      <text class="brand-header__meta">飞书消息以真实飞书通知为准，平台消息列表后端接口暂未开放</text>
    </view>

    <view class="content">
      <view class="card state-card">
        <text class="list-title">暂无平台内消息接口</text>
        <text class="list-desc">当前版本已支持飞书消息 Adapter；移动端不使用假消息列表冒充真实数据。</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'SalesDirectorMessagePage'
}
</script>

<style scoped>
.compact-header {
  min-height: 260rpx;
}

.state-card {
  min-height: 150rpx;
}
</style>
