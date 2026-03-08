<template>
  <van-nav-bar
    :title="title"
    :left-text="leftText"
    :right-text="rightText"
    :fixed="fixed"
    :placeholder="placeholder"
    @click-left="handleClickLeft"
    @click-right="handleClickRight"
  >
    <template #left v-if="$slots.left">
      <slot name="left"></slot>
    </template>
    <template #right v-if="$slots.right">
      <slot name="right"></slot>
    </template>
  </van-nav-bar>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const props = defineProps({
  title: {
    type: String,
    default: '校园共享平台'
  },
  leftText: {
    type: String,
    default: '返回'
  },
  rightText: {
    type: String,
    default: ''
  },
  fixed: {
    type: Boolean,
    default: true
  },
  placeholder: {
    type: Boolean,
    default: true
  },
  goBack: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['clickLeft', 'clickRight'])

const handleClickLeft = () => {
  if (props.goBack) {
    router.back()
  }
  emit('clickLeft')
}

const handleClickRight = () => {
  emit('clickRight')
}
</script>

<style scoped>
/* 可以添加自定义样式 */
</style>