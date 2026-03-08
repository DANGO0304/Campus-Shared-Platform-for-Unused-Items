<!-- src/components/SkeletonItem.vue -->
<template>
  <view class="skeleton-item">
    <view class="skeleton-image" />
    <view class="skeleton-info">
      <view class="skeleton-line" style="width: 70%;" />
      <view class="skeleton-line" style="width: 40%;" />
      <view class="skeleton-line" style="width: 30%;" />
    </view>
  </view>
</template>

<style lang="scss" scoped>
.skeleton-item {
  display: flex;
  padding: 20rpx;
  background: white;
  border-radius: 16rpx;
  margin-bottom: 20rpx;

  .skeleton-image {
    width: 160rpx;
    height: 160rpx;
    border-radius: 8rpx;
    background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
    background-size: 200% 100%;
    animation: loading 1.5s infinite;
    margin-right: 20rpx;
  }

  .skeleton-info {
    flex: 1;
    display: flex;
    flex-direction: column;
    justify-content: space-around;

    .skeleton-line {
      height: 32rpx;
      background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
      background-size: 200% 100%;
      animation: loading 1.5s infinite;
      border-radius: 4rpx;
    }
  }
}

@keyframes loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
</style>