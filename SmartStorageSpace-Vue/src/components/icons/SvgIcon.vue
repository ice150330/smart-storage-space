<template>
  <svg
    class="svg-icon"
    :class="$attrs.class"
    :style="customStyle"
    viewBox="0 0 24 24"
    fill="none"
    :stroke="color || 'currentColor'"
    stroke-width="1.5"
    stroke-linecap="round"
    stroke-linejoin="round"
  >
    <component :is="iconComponent" />
  </svg>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import * as icons from '@/assets/icons'

const props = defineProps<{
  name: string
  size?: number
  color?: string
}>()

const iconComponent = computed(() => {
  return (icons as any)[getIconName(props.name)]
})

const customStyle = computed(() => {
  const style: Record<string, string> = {}
  if (props.size) {
    style.width = props.size + 'px'
    style.height = props.size + 'px'
  }
  return style
})

function getIconName(name: string): string {
  const map: Record<string, string> = {
    'arrow-right': 'ArrowRight',
    'arrow-left': 'ArrowLeft',
    'd-arrow-left': 'DArrowLeft',
    'd-arrow-right': 'DArrowRight',
    'shopping-bag': 'ShoppingBag',
    'shopping-cart': 'ShoppingCart',
    'home-filled': 'HomeFilled',
    'trend-charts': 'TrendCharts',
    'data-analysis': 'DataAnalysis',
    'question-filled': 'QuestionFilled',
    'switch-button': 'SwitchButton'
  }
  
  if (map[name]) return map[name]
  return name.charAt(0).toUpperCase() + name.slice(1)
}
</script>

<style scoped>
.svg-icon {
  display: inline-block;
  vertical-align: middle;
  transition: color 0.2s ease;
  width: 20px;
  height: 20px;
}
</style>
