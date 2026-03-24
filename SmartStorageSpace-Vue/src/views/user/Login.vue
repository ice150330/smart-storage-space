<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores'
import { ElMessage, FormInstance, FormRules } from 'element-plus'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const isLogin = ref(true)
const loading = ref(false)
const registerStep = ref(1)
const totalSteps = 2

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  studentId: '',
  phone: '',
  email: ''
})

const loginRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  studentId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

async function handleLogin() {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await userStore.loginAction(loginForm)
        ElMessage.success('登录成功')
        const redirect = route.query.redirect as string
        if (userStore.isAdmin) {
          router.push('/admin/system')
        } else {
          router.push(redirect || '/grid/select')
        }
      } catch (e) {
      } finally {
        loading.value = false
      }
    }
  })
}

async function handleRegister() {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        ElMessage.success('注册成功，请登录')
        isLogin.value = true
      } catch (e) {
      } finally {
        loading.value = false
      }
    }
  })
}

function nextStep() {
  if (registerStep.value < totalSteps) {
    registerStep.value++
  }
}

function prevStep() {
  if (registerStep.value > 1) {
    registerStep.value--
  }
}

function switchToLogin() {
  isLogin.value = true
  registerStep.value = 1
}

function switchToRegister() {
  isLogin.value = false
  registerStep.value = 1
}

function goToHome() {
  router.push('/')
}
</script>

<template>
  <div class="login-page">
    <div class="login-background">
      <div class="bg-shape shape-1"></div>
      <div class="bg-shape shape-2"></div>
      <div class="bg-shape shape-3"></div>
    </div>

    <header class="login-header">
      <button class="back-btn" @click="goToHome">
        <SvgIcon name="arrow-left" />
        <span>返回首页</span>
      </button>
    </header>

    <div class="login-container">
      <div class="intro-section animate-slide-in-left-elastic">
        <div class="intro-content">
          <div class="intro-icon-wrapper animate-scale-in-elastic">
            <div class="intro-icon">
              <SvgIcon name="grid" :size="40" />
            </div>
          </div>
            <h1 class="intro-title animate-fade-in-up-elastic">云巢驿站</h1>
          <p class="intro-desc animate-fade-in-up-elastic" style="animation-delay: 150ms;">安全可靠的智能存储空间管理解决方案</p>
          
          <div class="features-grid">
            <div class="feature-item animate-fade-in-up-elastic" style="animation-delay: 250ms;">
              <div class="feature-icon-wrap">
                <SvgIcon name="grid" :size="22" />
              </div>
              <div class="feature-info">
                <div class="feature-title">智能格子分配</div>
                <div class="feature-desc">灵活安全的存储方案</div>
              </div>
            </div>
            <div class="feature-item animate-fade-in-up-elastic" style="animation-delay: 350ms;">
              <div class="feature-icon-wrap">
                <SvgIcon name="clock" :size="22" />
              </div>
              <div class="feature-info">
                <div class="feature-title">实时库存查看</div>
                <div class="feature-desc">随时掌握可用格子</div>
              </div>
            </div>
            <div class="feature-item animate-fade-in-up-elastic" style="animation-delay: 450ms;">
              <div class="feature-icon-wrap">
                <SvgIcon name="money" :size="22" />
              </div>
              <div class="feature-info">
                <div class="feature-title">在线续费管理</div>
                <div class="feature-desc">多种支付方式</div>
              </div>
            </div>
            <div class="feature-item animate-fade-in-up-elastic" style="animation-delay: 550ms;">
              <div class="feature-icon-wrap">
                <SvgIcon name="bell" :size="22" />
              </div>
              <div class="feature-info">
                <div class="feature-title">消息及时推送</div>
                <div class="feature-desc">到期提醒通知</div>
              </div>
            </div>
          </div>
        </div>

        <div class="decorative-elements">
        </div>
      </div>

      <div class="form-section animate-slide-in-right-elastic">
        <div class="form-card glass-card">
          <div class="form-header animate-fade-in-up-elastic" style="animation-delay: 200ms;">
            <h2>{{ isLogin ? '欢迎回来' : '创建账号' }}</h2>
            <p>{{ isLogin ? '登录您的云巢驿站账户' : (registerStep === 1 ? '填写基本信息' : '设置账号密码') }}</p>
          </div>

          <div class="tab-switch">
            <button 
              :class="['tab-btn', { active: isLogin }]"
              @click="switchToLogin"
            >
              登录
            </button>
            <button 
              :class="['tab-btn', { active: !isLogin }]"
              @click="switchToRegister"
            >
              注册
            </button>
          </div>

          <el-form
            ref="loginFormRef"
            :model="isLogin ? loginForm : registerForm"
            :rules="isLogin ? loginRules : registerRules"
            class="login-form"
            @submit.prevent="isLogin ? handleLogin() : handleRegister()"
          >
            <transition name="fade-slide" mode="out-in">
              <template v-if="!isLogin">
                <div key="register" class="form-fields">
                  <template v-if="registerStep === 1">
                    <el-form-item prop="realName" class="form-item">
                      <el-input
                        v-model="registerForm.realName"
                        placeholder="真实姓名"
                        :prefix-icon="User"
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item prop="studentId" class="form-item">
                      <el-input
                        v-model="registerForm.studentId"
                        placeholder="学号"
                        :prefix-icon="Postcard"
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item prop="phone" class="form-item">
                      <el-input
                        v-model="registerForm.phone"
                        placeholder="手机号"
                        :prefix-icon="Phone"
                        size="large"
                      />
                    </el-form-item>
                    <el-button
                      type="primary"
                      class="next-btn"
                      size="large"
                      @click="nextStep"
                    >
                      下一步
                    </el-button>
                  </template>

                  <template v-else>
                    <el-form-item prop="email" class="form-item">
                      <el-input
                        v-model="registerForm.email"
                        placeholder="邮箱（选填）"
                        :prefix-icon="Message"
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item prop="username" class="form-item">
                      <el-input
                        v-model="registerForm.username"
                        placeholder="用户名"
                        :prefix-icon="User"
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item prop="password" class="form-item">
                      <el-input
                        v-model="registerForm.password"
                        type="password"
                        placeholder="密码"
                        :prefix-icon="Lock"
                        show-password
                        size="large"
                      />
                    </el-form-item>
                    <el-form-item prop="confirmPassword" class="form-item">
                      <el-input
                        v-model="registerForm.confirmPassword"
                        type="password"
                        placeholder="确认密码"
                        :prefix-icon="Lock"
                        show-password
                        size="large"
                      />
                    </el-form-item>
                    <div class="step-btns">
                      <el-button size="large" @click="prevStep">上一步</el-button>
                      <el-button
                        type="primary"
                        native-type="submit"
                        :loading="loading"
                        size="large"
                      >
                        {{ loading ? '注册中...' : '注册' }}
                      </el-button>
                    </div>
                  </template>
                </div>
              </template>
              <template v-else>
                <div key="login" class="form-fields">
                  <el-form-item prop="username" class="form-item">
                    <el-input
                      v-model="loginForm.username"
                      placeholder="用户名"
                      :prefix-icon="User"
                      size="large"
                    />
                  </el-form-item>
                  <el-form-item prop="password" class="form-item">
                    <el-input
                      v-model="loginForm.password"
                      type="password"
                      placeholder="密码"
                      :prefix-icon="Lock"
                      show-password
                      size="large"
                    />
                  </el-form-item>
                  <el-button
                    type="primary"
                    native-type="submit"
                    :loading="loading"
                    class="submit-btn"
                    size="large"
                  >
                    {{ loading ? '登录中...' : '登 录' }}
                  </el-button>
                </div>
              </template>
            </transition>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
@keyframes loginSlideIn {
 0% {
    opacity: 0;
    transform: translateX(25px) scale(0.96);
  }
  70% {
    opacity: 1;
    transform: translateX(-3px) scale(1.01);
  }
  100% {
    opacity: 1;
    transform: translateX(0) scale(1);
  }
}

@keyframes loginFadeIn {
  0% {
    opacity: 0;
    transform: translateY(15px);
  }
  70% {
    opacity: 1;
    transform: translateY(-2px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes transitionFadeOut {
  0% {
    transform: scaleY(1);
    opacity: 1;
  }
  100% {
    transform: scaleY(0);
    opacity: 0;
    transform-origin: bottom;
  }
}

@keyframes bgFloat {
  0%, 100% { 
    transform: translate(0, 0) scale(1); 
  }
  33% { 
    transform: translate(15px, -15px) scale(1.02); 
  }
  66% { 
    transform: translate(-10px, 10px) scale(0.98); 
  }
}

.login-page {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, rgba(148, 163, 184, 0.12) 0%, rgba(241, 245, 249, 0.92) 50%);
  animation: loginFadeIn 0.5s cubic-bezier(0.25, 0.46, 0.45, 0.94);

  .dark & {
    background: linear-gradient(135deg, rgba(30, 41, 59, 0.85) 0%, rgba(15, 23, 42, 0.98) 50%);
  }
}

.login-container {
  animation: loginSlideIn 0.55s cubic-bezier(0.25, 0.46, 0.45, 0.94) 0.1s both;
}

.login-background {
  position: fixed;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  animation: float 20s ease-in-out infinite;

  &.shape-1 {
    width: 600px;
    height: 600px;
    background: rgba(59, 130, 246, 0.2);
    top: -200px;
    right: -150px;
  }

  &.shape-2 {
    width: 500px;
    height: 500px;
    background: rgba(250, 204, 21, 0.12);
    bottom: -100px;
    left: -100px;
    animation-delay: -5s;
  }

  &.shape-3 {
    width: 400px;
    height: 400px;
    background: rgba(34, 197, 94, 0.12);
    top: 40%;
    left: 15%;
    animation-delay: -10s;
  }
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -30px) scale(1.05); }
  66% { transform: translate(-20px, 20px) scale(0.95); }
}

.login-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  padding: 20px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: var(--color-text);
  font-weight: 500;

  &:hover {
    background: white;
    transform: translateX(-4px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }

  .dark & {
    background: rgba(30, 41, 59, 0.8);
    border-color: rgba(148, 163, 184, 0.2);

    &:hover {
      background: rgba(30, 41, 59, 0.95);
    }
  }
}

.login-container {
  display: grid;
  grid-template-columns: 3fr 2fr;
  min-height: 100vh;
  position: relative;
  z-index: 1;

  @media (max-width: 968px) {
    grid-template-columns: 1fr;
  }
}

.intro-section {
  flex: 3;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 80px;
  position: relative;

  @media (max-width: 968px) {
    display: none;
  }

  .intro-content {
    text-align: center;
    max-width: 700px;
    position: relative;
    z-index: 2;
  }

  .intro-icon-wrapper {
    display: inline-flex;
    margin-bottom: 24px;
  }

  .intro-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100px;
    height: 100px;
    background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
    border-radius: 24px;
    color: white;
    box-shadow: 0 12px 40px rgba(59, 130, 246, 0.4);
  }

  .intro-title {
    font-family: var(--font-family-code);
    font-size: 36px;
    font-weight: 700;
    color: var(--color-text);
    margin-bottom: 8px;
  }

  .intro-desc {
    font-size: 15px;
    color: var(--color-muted);
    margin-bottom: 32px;
  }

  .intro-content {
    text-align: center;
    max-width: 800px;
    position: relative;
    z-index: 2;
  }

  .intro-icon-wrapper {
    display: inline-flex;
    margin-bottom: 32px;
  }

  .intro-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 140px;
    height: 140px;
    background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
    border-radius: 32px;
    color: white;
    box-shadow: 0 16px 56px rgba(59, 130, 246, 0.45);
  }

  .intro-title {
    font-family: var(--font-family-code);
    font-size: 48px;
    font-weight: 700;
    color: var(--color-text);
    margin-bottom: 12px;
  }

  .intro-desc {
    font-size: 18px;
    color: var(--color-muted);
    margin-bottom: 48px;
  }

  .features-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    width: 100%;
    max-width: 700px;
    margin: 0 auto;
    justify-content: center;
  }

  .feature-item {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 12px;
    padding: 16px 20px;
    background: rgba(255, 255, 255, 0.35);
    border: 1px solid rgba(255, 255, 255, 0.4);
    border-radius: 14px;
    backdrop-filter: blur(8px);
    transition: all 0.3s ease;
    flex: 1 1 calc(50% - 8px);
    max-width: calc(50% - 8px);
    min-width: 260px;

    &:hover {
      transform: translateY(-2px);
      background: rgba(255, 255, 255, 0.55);
      box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);

      .feature-icon-wrap {
        background: var(--color-primary);
        color: white;
      }
    }

    .dark & {
      background: rgba(30, 41, 59, 0.35);
      border-color: rgba(148, 163, 184, 0.12);

      &:hover {
        background: rgba(30, 41, 59, 0.55);
      }
    }

    .feature-icon-wrap {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40px;
      height: 40px;
      min-width: 40px;
      background: rgba(59, 130, 246, 0.12);
      border-radius: 10px;
      color: var(--color-primary);
      transition: all 0.3s ease;
    }

    .feature-info {
      display: flex;
      flex-direction: column;
      gap: 2px;
      min-width: 0;
      text-align: left;
    }

    .feature-title {
      font-size: 14px;
      font-weight: 600;
      color: var(--color-text);
    }

    .feature-desc {
      font-size: 12px;
      color: var(--color-muted);
      line-height: 1.4;
    }
  }
}

.form-section {
  display: flex;
  align-items: center;
  justify-content: flex-start;
  padding: 80px 100px 80px 60px;
  background: transparent;

  @media (max-width: 968px) {
    padding: 40px 24px;
    justify-content: center;
  }
}

.form-card {
  width: 100%;
  max-width: 400px;
  min-height: 480px;
  padding: 36px 32px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.glass-card {
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.4);
  border-radius: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);

  .dark & {
    background: rgba(30, 41, 59, 0.75);
    border: 1px solid rgba(148, 163, 184, 0.12);
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  }
}

.form-header {
  text-align: center;
  margin-bottom: 32px;

  h2 {
    font-family: var(--font-family-code);
    font-size: 28px;
    font-weight: 700;
    color: var(--color-text);
    margin-bottom: 8px;
  }

  p {
    font-size: 14px;
    color: var(--color-muted);
  }
}

.tab-switch {
  display: flex;
  background: var(--color-background);
  border-radius: 14px;
  padding: 4px;
  margin-bottom: 24px;

  .tab-btn {
    flex: 1;
    padding: 12px;
    border: none;
    background: transparent;
    border-radius: 12px;
    font-size: 15px;
    font-weight: 500;
    color: var(--color-muted);
    cursor: pointer;
    transition: all 0.3s ease;

    &.active {
      background: var(--color-primary);
      color: white;
      box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
    }

    &:not(.active):hover {
      color: var(--color-text);
    }
  }
}

.login-form {
  .form-fields {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .form-item {
    margin: 0;
  }

  :deep(.el-input__wrapper) {
    border-radius: 14px;
    box-shadow: none;
    border: 1px solid rgba(0, 0, 0, 0.08);
    background: rgba(255, 255, 255, 0.8);
    padding: 4px 14px;
    transition: all 0.25s ease;

    &:hover {
      border-color: var(--color-primary-light);
    }

    &.is-focus {
      border-color: var(--color-primary);
      box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.15);
    }
  }

  :deep(.el-input__inner) {
    color: var(--color-text);
    font-size: 15px;

    &::placeholder {
      color: var(--color-muted);
    }
  }

  :deep(.el-input__prefix) {
    color: var(--color-muted);
  }

  .dark & :deep(.el-input__wrapper) {
    background: rgba(30, 41, 59, 0.6);
    border-color: rgba(148, 163, 184, 0.15);
  }
}

.submit-btn,
.next-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 14px;
  margin-top: 8px;
  transition: all 0.3s ease;
}

.submit-btn {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  border: none;
  color: white;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.35);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(59, 130, 246, 0.45);
  }
}

.next-btn {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  border: none;
  color: white;
  box-shadow: 0 4px 16px rgba(59, 130, 246, 0.35);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 24px rgba(59, 130, 246, 0.45);
  }
}

.step-btns {
  display: flex;
  gap: 12px;
  margin-top: 8px;

  .el-button {
    flex: 1;
    height: 52px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 14px;
  }

  .el-button--primary {
    background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
    border: none;
    box-shadow: 0 4px 16px rgba(59, 130, 246, 0.35);

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 24px rgba(59, 130, 246, 0.45);
    }
  }
}

.fade-slide-enter-active {
  transition: all 0.35s ease-out;
}

.fade-slide-leave-active {
  transition: all 0.25s ease-in;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}
</style>
