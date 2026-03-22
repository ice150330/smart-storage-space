<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="not-found-page">
    <div class="content animate-scale-in">
      <h1 class="code">404</h1>
      <h2 class="title">页面未找到</h2>
      <p class="description">抱歉，您访问的页面不存在或已被移除</p>
      <el-button type="primary" @click="router.push('/')">
        返回首页
      </el-button>
    </div>
  </div>
</template>

<style scoped lang="scss">
.not-found-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #EFF6FF 0%, #DBEAFE 100%);
}

.content {
  text-align: center;

  .code {
    font-size: 120px;
    font-weight: 700;
    color: var(--color-primary);
    line-height: 1;
    margin-bottom: var(--spacing-md);
  }

  .title {
    font-size: var(--font-size-2xl);
    margin-bottom: var(--spacing-sm);
  }

  .description {
    color: var(--color-muted);
    margin-bottom: var(--spacing-xl);
  }
}
</style>
