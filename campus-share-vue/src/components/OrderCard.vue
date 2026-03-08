<template>
  <view class="order-card">
    <view class="header">
      <text class="order-no">订单号：{{ order.orderNo }}</text>
      <text class="status" :class="statusClass">{{ statusText }}</text>
    </view>
    <view class="item-info">
      <image :src="order.item.mainImage || '/static/default-item.png'" mode="aspectFill" class="item-image" />
      <view class="item-detail">
        <text class="item-title">{{ order.item.title }}</text>
        <text class="item-price">￥{{ order.item.pricePerUnit }}/天</text>
      </view>
    </view>
    <view class="footer">
      <text>租借日期：{{ order.startDate }} 至 {{ order.endDate }}</text>
      <text class="total">￥{{ order.totalAmount }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{ order: any }>()

const statusText = computed(() => {
  const map: Record<string, string> = {
    PENDING_CONFIRMATION: '待确认',
    CONFIRMED: '已确认',
    IN_PROGRESS: '租借中',
    AWAITING_RETURN: '待归还',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    DISPUTED: '纠纷中'
  }
  return map[props.order.status] || props.order.status
})

const statusClass = computed(() => {
  const map: Record<string, string> = {
    PENDING_CONFIRMATION: 'pending',
    CONFIRMED: 'confirmed',
    IN_PROGRESS: 'progress',
    AWAITING_RETURN: 'awaiting',
    COMPLETED: 'completed',
    CANCELLED: 'cancelled',
    DISPUTED: 'disputed'
  }
  return map[props.order.status] || ''
})
</script>

<style lang="scss" scoped>
.order-card {
  padding: 20rpx 0;

  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;

    .order-no {
      font-size: 24rpx;
      color: #999;
    }

    .status {
      font-size: 24rpx;
      padding: 4rpx 12rpx;
      border-radius: 4rpx;
      color: white;

      &.pending { background-color: #ffaa00; }
      &.confirmed { background-color: #007aff; }
      &.progress { background-color: #4cd964; }
      &.awaiting { background-color: #ff9500; }
      &.completed { background-color: #34c759; }
      &.cancelled { background-color: #999; }
      &.disputed { background-color: #ff3b30; }
    }
  }

  .item-info {
    display: flex;
    align-items: center;
    margin-bottom: 20rpx;

    .item-image {
      width: 120rpx;
      height: 120rpx;
      border-radius: 8rpx;
      margin-right: 20rpx;
    }

    .item-detail {
      flex: 1;

      .item-title {
        font-size: 32rpx;
        font-weight: bold;
        display: block;
      }

      .item-price {
        font-size: 28rpx;
        color: #007aff;
      }
    }
  }

  .footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: 28rpx;

    .total {
      color: #007aff;
      font-weight: bold;
    }
  }
}
</style>