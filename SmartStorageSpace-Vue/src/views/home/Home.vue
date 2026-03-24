<script setup lang="ts">
import { ref, markRaw, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useTheme } from '@/composables/useTheme'
import SvgIcon from '@/components/icons/SvgIcon.vue'

const router = useRouter()
const { isDark, toggleTheme } = useTheme()

const animatedElements = ref<Set<string>>(new Set())
const observer = ref<IntersectionObserver | null>(null)

function initScrollAnimation() {
  observer.value = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const element = entry.target as HTMLElement
          const animId = element.dataset.animId
          if (animId && !animatedElements.value.has(animId)) {
            animatedElements.value.add(animId)
            element.classList.add('animate-triggered')
            observer.value?.unobserve(element)
          }
        }
      })
    },
    {
      threshold: 0.15,
      rootMargin: '0px 0px -50px 0px'
    }
  )

  document.querySelectorAll('.animate-on-scroll').forEach((el) => {
    observer.value?.observe(el)
  })
}

onMounted(() => {
  initScrollAnimation()
})

onUnmounted(() => {
  observer.value?.disconnect()
})

const faqItems = ref([
  {
    question: '如何租用格子？',
    answer: '点击"立即体验"按钮，选择您需要的格子规格和租用时长，完成支付即可开始使用。',
    open: false
  },
  {
    question: '格子可以存放哪些物品？',
    answer: '云巢驿站提供安全可靠的存储环境，适合存放行李、书籍、衣物、生活用品等各类物品。',
    open: false
  },
  {
    question: '如何续租或退订？',
    answer: '登录后进入"续订/退订"页面，可以选择续租时长或申请退订，退订将按比例退还剩余租金。',
    open: false
  },
  {
    question: '格子安全有保障吗？',
    answer: '我们采用智能化管理系统，24小时监控，确保您的物品安全。同时提供保险服务，让您的存储更加安心。',
    open: false
  }
])

const pricingPlans = ref([
  {
    name: '小型格子',
    size: '40×40×60cm',
    price: 99,
    period: '月',
    features: ['存放衣物、书籍', '小型行李箱', '办公文件'],
    recommended: false,
    icon: 'box'
  },
  {
    name: '中型格子',
    size: '60×50×80cm',
    price: 169,
    period: '月',
    features: ['衣物被褥', '家电配件', '生活用品', '行李箱'],
    recommended: true,
    icon: 'grid'
  },
  {
    name: '大型格子',
    size: '80×60×100cm',
 price: 259,
    period: '月',
    features: ['家具物品', '运动器材', '搬家行李', '商用存货'],
    recommended: false,
    icon: 'briefcase'
  }
])

const useCases = ref([
  {
    title: '行李寄存',
    description: '出行游玩、探亲访友，行李物品临时存放，轻松出行',
    icon: 'suitcase',
    color: '#3B82F6',
    tag: '短期存放'
  },
  {
    title: '毕业季存放',
    description: '毕业生行李物品寄存，告别租房困扰，轻松开启新旅程',
    icon: 'grid',
    color: '#10B981',
    tag: '毕业专属'
  },
  {
    title: '装修过渡',
    description: '新房装修期间家具物品寄存，安心等待新家落成',
    icon: 'home-filled',
    color: '#F59E0B',
    tag: '长期优惠'
  },
  {
    title: '短期出差',
    description: '出差期间房屋出租，物品安全寄存，省心又安心',
    icon: 'coordinate',
    color: '#8B5CF6',
    tag: '灵活便捷'
  }
])

function toggleFaq(index: number) {
  faqItems.value[index].open = !faqItems.value[index].open
}

const isTransitioning = ref(false)

function goToLogin() {
  if (isTransitioning.value) return
  isTransitioning.value = true
  router.push('/login')
  setTimeout(() => {
    isTransitioning.value = false
  }, 500)
}

function scrollToSection(event: MouseEvent, sectionId: string) {
  event.preventDefault()
  const element = document.getElementById(sectionId)
  if (element) {
    const headerOffset = 80
    const elementPosition = element.getBoundingClientRect().top
    const offsetPosition = elementPosition + window.pageYOffset - headerOffset

    window.scrollTo({
      top: offsetPosition,
      behavior: 'smooth'
    })
  }
}
</script>

<template>
  <div class="home-page">
    <!-- 背景装饰 -->
    <div class="home-background">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
      <div class="bg-shape bg-shape-3"></div>
    </div>

    <!-- 顶部导航 -->
    <header class="home-header">
      <div class="header-content">
        <div class="logo">
          <div class="logo-icon">
            <SvgIcon name="box" :size="24" />
          </div>
              <span class="logo-text">云巢驿站</span>
        </div>
        <nav class="header-nav">
          <a href="#features" @click="scrollToSection($event, 'features')">特色</a>
          <a href="#pricing" @click="scrollToSection($event, 'pricing')">价格</a>
          <a href="#scenarios" @click="scrollToSection($event, 'scenarios')">场景</a>
          <a href="#process" @click="scrollToSection($event, 'process')">流程</a>
          <a href="#testimonials" @click="scrollToSection($event, 'testimonials')">评价</a>
          <a href="#faq" @click="scrollToSection($event, 'faq')">FAQ</a>
        </nav>
        <div class="header-actions">
          <button class="theme-toggle" @click="toggleTheme" :title="isDark ? '切换到浅色模式' : '切换到深色模式'">
            <SvgIcon :name="isDark ? 'sunny' : 'moon'" :size="18" />
          </button>
          <el-button type="primary" size="default" class="login-btn" @click="goToLogin">
            登录
          </el-button>
        </div>
      </div>
    </header>

    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title animate-slide-in-left-elastic">
          云巢驿站
          <span class="highlight">CloudNest Hub</span>
        </h1>
        <p class="hero-subtitle animate-fade-in-up-elastic" style="animation-delay: 150ms;">
          安全可靠的智能存储空间管理解决方案<br/>
          让您的物品存储更加便捷高效
        </p>
        <div class="hero-actions animate-fade-in-up-elastic" style="animation-delay: 300ms;">
          <el-button type="primary" size="large" class="cta-btn primary" @click="goToLogin">
            立即体验
            <SvgIcon name="arrow-right" />
          </el-button>
          <el-button size="large" class="cta-btn secondary">
            了解更多
          </el-button>
        </div>
      </div>
        <div class="hero-visual animate-scale-in-elastic" style="animation-delay: 300ms;">
        <div class="hero-card">
          <div class="hero-card-icon">
            <SvgIcon name="grid" :size="48" />
          </div>
          <div class="hero-card-stats">
            <div class="stat-item">
              <span class="stat-value">500+</span>
              <span class="stat-label">可用格子</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">24h</span>
              <span class="stat-label">随时存取</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">99%</span>
              <span class="stat-label">用户满意度</span>
            </div>
          </div>
          <div class="hero-card-tags">
            <span class="tag"><SvgIcon name="lock" :size="14" />24h监控</span>
            <span class="tag"><SvgIcon name="grid" :size="14" />智能分配</span>
            <span class="tag"><SvgIcon name="money" :size="14" />安全保障</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 优势特点 -->
    <section id="features" class="features-section animate-on-scroll" data-anim-id="features">
      <div class="section-header">
        <h2 class="section-title">为什么选择云巢驿站？</h2>
        <p class="section-subtitle">四大核心优势，为您提供优质存储服务</p>
      </div>
      <div class="features-grid">
        <div class="feature-card glass-card animate-scale-in-elastic" style="animation-delay: 200ms;">
          <div class="feature-icon">
            <SvgIcon name="grid" :size="32" />
          </div>
          <h3>智能分配</h3>
          <p>AI 智能推荐最优存储方案，根据物品类型和数量自动匹配最适合的格子</p>
        </div>
        <div class="feature-card glass-card animate-scale-in-elastic" style="animation-delay: 350ms;">
          <div class="feature-icon">
            <SvgIcon name="clock" :size="32" />
          </div>
          <h3>实时查看</h3>
          <p>随时随地查看可用格子状态，掌握存储空间使用情况，合理规划存储</p>
        </div>
        <div class="feature-card glass-card animate-scale-in-elastic" style="animation-delay: 500ms;">
          <div class="feature-icon">
            <SvgIcon name="money" :size="32" />
          </div>
          <h3>便捷续费</h3>
          <p>一键续租轻松便捷，支持多种支付方式，到期自动提醒省心省力</p>
        </div>
        <div class="feature-card glass-card animate-scale-in-elastic" style="animation-delay: 650ms;">
          <div class="feature-icon">
            <SvgIcon name="lock" :size="32" />
          </div>
          <h3>安全可靠</h3>
          <p>24小时智能监控，专业保险保障，让您的物品存储安全无忧</p>
        </div>
      </div>
    </section>

    <!-- 价格套餐 -->
    <section id="pricing" class="pricing-section animate-on-scroll" data-anim-id="pricing">
      <div class="section-header">
        <h2 class="section-title">灵活定价 透明消费</h2>
        <p class="section-subtitle">多种规格可选，满足不同存储需求</p>
      </div>
      <div class="pricing-cards">
        <div 
          v-for="(plan, index) in pricingPlans" 
          :key="index"
          class="pricing-card glass-card"
          :class="{ 'is-recommended': plan.recommended }"
        >
          <div v-if="plan.recommended" class="recommended-badge">
            <SvgIcon name="star" :size="14" />
            推荐
          </div>
          <div class="pricing-icon" :style="{ background: plan.recommended ? 'linear-gradient(135deg, var(--color-primary), var(--color-primary-light))' : 'rgba(37, 99, 235, 0.1)' }">
            <SvgIcon :name="plan.icon" :size="32" :color="plan.recommended ? 'white' : 'var(--color-primary)'" />
          </div>
          <h3 class="pricing-name">{{ plan.name }}</h3>
          <p class="pricing-size">{{ plan.size }}</p>
          <div class="pricing-price">
            <span class="currency">¥</span>
            <span class="amount">{{ plan.price }}</span>
            <span class="period">/{{ plan.period }}</span>
          </div>
          <ul class="pricing-features">
            <li v-for="(feature, fIndex) in plan.features" :key="fIndex">
              <SvgIcon name="check" :size="14" class="check-icon" />
              {{ feature }}
            </li>
          </ul>
          <el-button 
            type="primary"
            size="large" 
            class="pricing-btn"
            @click="goToLogin"
          >
            立即租用
          </el-button>
        </div>
      </div>
    </section>

    <!-- 使用场景 -->
    <section id="process" class="process-section animate-on-scroll" data-anim-id="process">
      <div class="section-header">
        <h2 class="section-title">简单三步，轻松存储</h2>
        <p class="section-subtitle">便捷的服务流程，让您体验前所未有的存储服务</p>
      </div>
      <div class="process-steps">
        <div class="process-step animate-slide-in-left-elastic" style="animation-delay: 250ms;">
          <div class="step-number">1</div>
          <div class="step-content">
            <h3>选择格子</h3>
            <p>浏览可用格子，选择适合您物品的规格和位置</p>
          </div>
          <SvgIcon name="arrow-right" class="step-arrow" />
        </div>
        <div class="process-step animate-slide-in-left-elastic" style="animation-delay: 450ms;">
          <div class="step-number">2</div>
          <div class="step-content">
            <h3>确认订单</h3>
            <p>选择租用时长，确认订单信息，支持多种支付方式</p>
          </div>
          <SvgIcon name="arrow-right" class="step-arrow" />
        </div>
        <div class="process-step animate-slide-in-left-elastic" style="animation-delay: 650ms;">
          <div class="step-number">3</div>
          <div class="step-content">
            <h3>开始使用</h3>
            <p>支付成功后即可使用，随时存取，智能管理</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 使用场景 -->
    <section id="scenarios" class="scenarios-section animate-on-scroll" data-anim-id="scenarios">
      <div class="section-header">
        <h2 class="section-title">多元场景 全面覆盖</h2>
        <p class="section-subtitle">无论您有何种存储需求，云巢驿站都能为您提供最佳解决方案</p>
      </div>
      <div class="scenarios-grid">
        <div 
          v-for="(scenario, index) in useCases" 
          :key="index"
          class="scenario-card glass-card animate-scale-in-elastic"
          :style="{ '--scenario-color': scenario.color, animationDelay: `${(index + 1) * 100}ms` }"
        >
          <div class="scenario-icon-wrapper" :style="{ background: `${scenario.color}15` }">
            <SvgIcon :name="scenario.icon" :size="36" :color="scenario.color" />
          </div>
          <div class="scenario-tag" :style="{ background: `${scenario.color}20`, color: scenario.color }">
            {{ scenario.tag }}
          </div>
          <h3>{{ scenario.title }}</h3>
          <p>{{ scenario.description }}</p>
          <el-button text class="scenario-btn" @click="goToLogin">
            立即体验
            <SvgIcon name="arrow-right" />
          </el-button>
        </div>
      </div>
    </section>

    <!-- 用户评价 -->
    <section id="testimonials" class="testimonials-section animate-on-scroll" data-anim-id="testimonials">
      <div class="section-header">
        <h2 class="section-title">用户评价</h2>
        <p class="section-subtitle">来自真实用户的声音</p>
      </div>
      <div class="testimonials-grid">
        <div class="testimonial-card glass-card animate-scale-in-elastic" style="animation-delay: 250ms;">
          <div class="testimonial-content">
            <SvgIcon name="question-filled" class="quote-icon" />
            <p>服务非常周到，格子环境很好，存取也很方便。工作人员态度热情，强烈推荐！</p>
          </div>
          <div class="testimonial-author">
            <div class="author-avatar">张</div>
            <div class="author-info">
              <span class="author-name">张同学</span>
              <span class="author-title">学生</span>
            </div>
          </div>
        </div>
        <div class="testimonial-card glass-card animate-scale-in-elastic" style="animation-delay: 450ms;">
          <div class="testimonial-content">
            <SvgIcon name="question-filled" class="quote-icon" />
            <p>云巢驿站真的帮我解决了大问题，毕业季存放行李再也不用发愁了，价格也很实惠。</p>
          </div>
          <div class="testimonial-author">
            <div class="author-avatar">李</div>
            <div class="author-info">
              <span class="author-name">李女士</span>
              <span class="author-title">白领</span>
            </div>
          </div>
        </div>
        <div class="testimonial-card glass-card animate-scale-in-elastic" style="animation-delay: 650ms;">
          <div class="testimonial-content">
            <SvgIcon name="question-filled" class="quote-icon" />
            <p>界面设计很美观，操作简单易懂。续费也很方便，还会继续使用下去。</p>
          </div>
          <div class="testimonial-author">
            <div class="author-avatar">王</div>
            <div class="author-info">
              <span class="author-name">王先生</span>
              <span class="author-title">教师</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- FAQ -->
    <section id="faq" class="faq-section animate-on-scroll" data-anim-id="faq">
      <div class="section-header">
        <h2 class="section-title">常见问题</h2>
        <p class="section-subtitle">解答您最关心的问题</p>
      </div>
      <div class="faq-list">
        <div 
          v-for="(item, index) in faqItems" 
          :key="index"
          class="faq-item glass-card"
          :class="{ 'is-open': item.open }"
        >
          <div class="faq-question" @click="toggleFaq(index)">
            <span>{{ item.question }}</span>
            <SvgIcon name="arrow-right" class="faq-icon" :class="{ 'is-open': item.open }" />
          </div>
          <div class="faq-answer" :class="{ 'is-open': item.open }">
            <p>{{ item.answer }}</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 底部 -->
    <footer class="home-footer">
      <div class="footer-main">
          <div class="footer-brand">
            <div class="logo">
              <div class="logo-icon">
                <SvgIcon name="box" :size="20" />
              </div>
          <span class="logo-text">云巢驿站</span>
          </div>
          <p class="footer-desc">安全可靠的智能存储空间管理解决方案</p>
        </div>
        <div class="footer-links">
          <div class="link-group">
            <h4>服务</h4>
            <a href="#">格子租用</a>
            <a href="#">续租服务</a>
            <a href="#">退订退款</a>
          </div>
          <div class="link-group">
            <h4>帮助</h4>
            <a href="#">使用指南</a>
            <a href="#">常见问题</a>
            <a href="#">联系我们</a>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2024 云巢驿站 CloudNest Hub. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<style scoped lang="scss">
@keyframes transitionFadeIn {
  0% {
    transform: scaleY(0);
    opacity: 0;
  }
  50% {
    transform: scaleY(0.01);
    opacity: 0.5;
  }
  100% {
    transform: scaleY(1);
    opacity: 1;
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
    transform-origin: top;
  }
}

.home-page {
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
  scroll-behavior: smooth;
}

.glass-card {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(255, 255, 255, 0.3);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
    transform: translateY(-4px);
  }

  .dark & {
    background: rgba(30, 41, 59, 0.85);
    border: 1px solid rgba(148, 163, 184, 0.15);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);

    &:hover {
      box-shadow: 0 8px 32px rgba(0, 0, 0, 0.25);
    }
  }
}

.home-background {
  position: fixed;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 0;
  background: linear-gradient(135deg, rgba(148, 163, 184, 0.15) 0%, rgba(241, 245, 249, 0.95) 50%);

  .dark & {
    background: linear-gradient(135deg, rgba(30, 41, 59, 0.9) 0%, rgba(15, 23, 42, 0.98) 50%);
  }
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.6;

  &.bg-shape-1 {
    width: 600px;
    height: 600px;
    background: rgba(59, 130, 246, 0.2);
    top: -200px;
    right: -150px;

    .dark & {
      background: rgba(37, 99, 235, 0.25);
    }
  }

  &.bg-shape-2 {
    width: 500px;
    height: 500px;
    background: rgba(250, 204, 21, 0.15);
    bottom: 10%;
    left: -150px;

    .dark & {
      background: rgba(250, 204, 21, 0.1);
    }
  }

  &.bg-shape-3 {
    width: 400px;
    height: 400px;
    background: rgba(34, 197, 94, 0.15);
    top: 40%;
    right: -100px;

    .dark & {
      background: rgba(34, 197, 94, 0.1);
    }
  }
}

.home-header {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: 92%;
  max-width: 1200px;
  z-index: 100;
  padding: 12px 28px;
  background: rgba(255, 255, 255, 0.65);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.06);

  .dark & {
    background: rgba(30, 41, 59, 0.65);
    border: 1px solid rgba(148, 163, 184, 0.25);
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  }

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 12px;

    .logo-icon {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 44px;
      height: 44px;
      background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
      border-radius: 12px;
      color: white;
      box-shadow: 0 4px 12px rgba(37, 99, 235, 0.35);
    }

    .logo-text {
      font-family: var(--font-family-code);
      font-size: 20px;
      font-weight: 700;
      color: var(--color-text);
    }
  }

  .header-nav {
    display: flex;
    gap: 8px;

    @media (max-width: 768px) {
      display: none;
    }

    a {
      font-size: 15px;
      font-weight: 500;
      color: var(--color-muted);
      text-decoration: none;
      padding: 10px 18px;
      border-radius: 10px;
      transition: all 0.25s ease;
      position: relative;

      &::after {
        content: '';
        position: absolute;
        bottom: 6px;
        left: 50%;
        transform: translateX(-50%) scaleX(0);
        width: 20px;
        height: 2px;
        background: var(--color-primary);
        border-radius: 1px;
        transition: transform 0.25s ease;
      }

      &:hover {
        color: var(--color-primary);
        background: rgba(37, 99, 235, 0.08);
        
        &::after {
          transform: translateX(-50%) scaleX(1);
        }
      }
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: var(--spacing-sm);
  }

  .theme-toggle {
    display: flex;
    align-items: center;
    justify-content: center;
    width: auto;
    height: 36px;
    padding: 0 14px;
    border: none;
    border-radius: 12px;
    background: transparent;
    color: var(--color-primary);
    cursor: pointer;
    transition: all 0.3s ease;
    outline: none;

    &:hover {
      background: rgba(37, 99, 235, 0.1);
      transform: translateY(-2px);
    }

    .dark & {
      background: transparent;
      color: var(--color-text);

      &:hover {
        background: rgba(148, 163, 184, 0.15);
      }
    }
  }

  .login-btn {
    font-weight: 600;
    font-size: 15px;
    padding: 10px 24px;
    border-radius: 12px;
    background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
    border: none;
    box-shadow: 0 4px 12px rgba(37, 99, 235, 0.35);
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 20px rgba(37, 99, 235, 0.45);
    }
  }
}

.hero-section {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 120px var(--spacing-xl) var(--spacing-3xl);
  max-width: 1200px;
  margin: 0 auto;
  gap: var(--spacing-3xl);

  @media (max-width: 968px) {
    flex-direction: column;
    text-align: center;
    padding-top: 100px;
    min-height: auto;
  }

  .hero-content {
    flex: 1;
  }

  .hero-title {
    font-family: var(--font-family-code);
    font-size: 4rem;
    font-weight: 700;
    color: var(--color-text);
    line-height: 1.2;
    margin-bottom: var(--spacing-lg);

    @media (max-width: 768px) {
      font-size: 2.5rem;
    }

    .highlight {
      display: block;
      color: var(--color-primary);
    }
  }

  .hero-subtitle {
    font-size: var(--font-size-xl);
    color: var(--color-muted);
    line-height: 1.8;
    margin-bottom: var(--spacing-xl);

    @media (max-width: 768px) {
      font-size: var(--font-size-base);
    }
  }

  .hero-actions {
    display: flex;
    gap: var(--spacing-md);

    @media (max-width: 968px) {
      justify-content: center;
    }

    @media (max-width: 480px) {
      flex-direction: column;
    }

    .cta-btn {
      padding: 14px 32px;
      font-size: var(--font-size-base);
      font-weight: 600;
      border-radius: var(--border-radius-lg);
      display: flex;
      align-items: center;
      gap: var(--spacing-sm);
      transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);

      &.primary {
        background: var(--color-primary);
        border: none;
        
        &:hover {
          background: var(--color-primary-dark);
          transform: translateY(-3px) scale(1.02);
          box-shadow: 0 12px 28px rgba(37, 99, 235, 0.35);
        }

        &:active {
          transform: translateY(-1px) scale(0.98);
        }
      }

      &.secondary {
        background: rgba(255, 255, 255, 0.6);
        border: 2px solid var(--color-border);
        
        &:hover {
          background: rgba(255, 255, 255, 0.9);
          border-color: var(--color-primary);
          transform: translateY(-2px);
        }

        .dark & {
          background: rgba(30, 41, 59, 0.6);
          border-color: var(--color-border-dark);
          
          &:hover {
            border-color: var(--color-primary);
          }
        }
      }
    }
  }

  .hero-visual {
    flex: 1;
    display: flex;
    justify-content: center;
    align-items: center;

    @media (max-width: 968px) {
      display: none;
    }

    .hero-card {
      width: 100%;
      max-width: 480px;
      text-align: center;
      padding: 32px 40px;
      background: rgba(255, 255, 255, 0.85);
      backdrop-filter: blur(16px);
      border-radius: 20px;
      border: 1px solid rgba(255, 255, 255, 0.5);
      box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);

      .dark & {
        background: rgba(30, 41, 59, 0.85);
        border-color: rgba(148, 163, 184, 0.15);
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
      }
    }

    .hero-card-icon {
      width: 120px;
      height: 120px;
      margin: 0 auto 24px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
      border-radius: 50%;
      color: white;
      box-shadow: 0 8px 32px rgba(37, 99, 235, 0.35);

      .dark & {
        box-shadow: 0 8px 32px rgba(59, 130, 246, 0.4);
      }
    }

    .hero-card-stats {
      display: flex;
      justify-content: center;
      gap: 48px;
      margin-bottom: 24px;

      .stat-item {
        display: flex;
        flex-direction: column;
        align-items: center;

        .stat-value {
          font-family: var(--font-family-code);
          font-size: 28px;
          font-weight: 700;
          color: var(--color-text);
        }

        .stat-label {
          font-size: 14px;
          color: var(--color-muted);
          margin-top: 4px;
        }
      }
    }

    .hero-card-tags {
      display: flex;
      justify-content: center;
      gap: 12px;
      flex-wrap: wrap;

      .tag {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        padding: 8px 16px;
        background: rgba(255, 255, 255, 0.8);
        border: 1px solid rgba(255, 255, 255, 0.5);
        border-radius: 24px;
        font-size: 13px;
        color: var(--color-text);
        transition: all 0.3s ease;

        .dark & {
          background: rgba(30, 41, 59, 0.8);
          border-color: rgba(148, 163, 184, 0.2);
        }

        .el-icon {
          color: var(--color-primary);
          font-size: 14px;
        }

        &:hover {
          background: rgba(37, 99, 235, 0.1);
          border-color: var(--color-primary);
        }
      }
    }
  }
}

section {
  position: relative;
  z-index: 1;
  padding: var(--spacing-3xl) var(--spacing-xl);
  scroll-margin-top: 110px;
}

.section-header {
  text-align: center;
  max-width: 600px;
  margin: 0 auto var(--spacing-3xl);

  .section-title {
    font-family: var(--font-family-code);
    font-size: var(--font-size-3xl);
    font-weight: 700;
    color: var(--color-text);
    margin-bottom: var(--spacing-sm);
  }

  .section-subtitle {
    font-size: var(--font-size-base);
    color: var(--color-muted);
  }
}

.features-section {
  background: transparent;
  
  .dark & {
    background: transparent;
  }

  .features-grid {
    max-width: 1200px;
    margin: 0 auto;
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: var(--spacing-lg);

    @media (max-width: 1024px) {
      grid-template-columns: repeat(2, 1fr);
    }

    @media (max-width: 600px) {
      grid-template-columns: 1fr;
    }
  }

  .feature-card {
    padding: var(--spacing-xl);
    text-align: center;
    transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);

    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 12px 40px rgba(37, 99, 235, 0.15);

      .feature-icon {
        transform: scale(1.1);
        background: rgba(37, 99, 235, 0.2);
      }
    }

    .feature-icon {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 72px;
      height: 72px;
      background: rgba(37, 99, 235, 0.1);
      border-radius: 20px;
      color: var(--color-primary);
      margin-bottom: var(--spacing-md);
      transition: all 0.3s ease;
    }

    h3 {
      font-size: var(--font-size-lg);
      font-weight: 600;
      color: var(--color-text);
      margin-bottom: var(--spacing-sm);
    }

    p {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
      line-height: 1.6;
    }
  }
}

.pricing-section {
  max-width: 1200px;
  margin: 0 auto;
  padding-bottom: 100px;

  .section-header {
    margin-bottom: 48px;
  }

  .pricing-cards {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: var(--spacing-xl);
    align-items: stretch;

    @media (max-width: 1024px) {
      grid-template-columns: repeat(2, 1fr);
    }

    @media (max-width: 600px) {
      grid-template-columns: 1fr;
    }
  }

  .pricing-card {
    padding: var(--spacing-2xl) var(--spacing-xl);
    padding-top: 40px;
    text-align: center;
    position: relative;
    transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
    display: flex;
    flex-direction: column;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      inset: 0;
      border-radius: inherit;
      padding: 1px;
      background: linear-gradient(135deg, rgba(37, 99, 235, 0.2), rgba(37, 99, 235, 0.05));
      -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
      mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
      -webkit-mask-composite: xor;
      mask-composite: exclude;
      opacity: 0;
      transition: opacity 0.3s ease;
    }

    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 20px 50px rgba(37, 99, 235, 0.15);

      &::before {
        opacity: 1;
      }

      .pricing-icon {
        transform: scale(1.1);
      }
    }

    &.is-recommended {
      background: linear-gradient(135deg, rgba(37, 99, 235, 0.08) 0%, rgba(255, 255, 255, 0.9) 100%);
      border: none;

      .dark & {
        background: linear-gradient(135deg, rgba(37, 99, 235, 0.15) 0%, rgba(30, 41, 59, 0.9) 100%);
      }

      &::before {
        opacity: 1;
        background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
      }

      .pricing-icon {
        background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light)) !important;
        box-shadow: 0 8px 24px rgba(37, 99, 235, 0.4);
      }

      .pricing-price .amount {
        background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
      }
    }

    .recommended-badge {
      position: absolute;
      top: 20px;
      right: -35px;
      background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
      color: white;
      padding: 6px 40px;
      font-size: 12px;
      font-weight: 600;
      transform: rotate(45deg);
      box-shadow: 0 4px 12px rgba(37, 99, 235, 0.4);
      z-index: 1;
    }

    .pricing-icon {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 80px;
      height: 80px;
      border-radius: 24px;
      margin: 0 auto var(--spacing-lg);
      background: rgba(37, 99, 235, 0.1);
      color: var(--color-primary);
      transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      box-shadow: 0 4px 16px rgba(37, 99, 235, 0.15);
    }

    .pricing-name {
      font-size: var(--font-size-xl);
      font-weight: 700;
      color: var(--color-text);
      margin-bottom: 4px;
    }

    .pricing-size {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
      margin-bottom: var(--spacing-lg);
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;

      &::before,
      &::after {
        content: '';
        display: block;
        width: 24px;
        height: 1px;
        background: var(--color-border);
      }
    }

    .pricing-price {
      margin-bottom: var(--spacing-lg);

      .currency {
        font-size: var(--font-size-lg);
        color: var(--color-muted);
        font-weight: 500;
      }

      .amount {
        font-family: var(--font-family-code);
        font-size: 2.5rem;
        font-weight: 700;
        color: var(--color-text);
        transition: all 0.3s ease;
      }

      .period {
        font-size: var(--font-size-sm);
        color: var(--color-muted);
      }
    }

    .pricing-features {
      text-align: left;
      margin-bottom: var(--spacing-xl);
      flex: 1;

      li {
        display: flex;
        align-items: center;
        gap: var(--spacing-sm);
        font-size: var(--font-size-sm);
        color: var(--color-text);
        margin-bottom: var(--spacing-sm);
        padding: 8px 12px;
        background: rgba(37, 99, 235, 0.04);
        border-radius: 8px;
        transition: all 0.3s ease;

        &:hover {
          background: rgba(37, 99, 235, 0.08);
          transform: translateX(4px);
        }

        .check-icon {
          color: var(--color-success);
          flex-shrink: 0;
          background: rgba(16, 185, 129, 0.15);
          border-radius: 50%;
          padding: 2px;
        }
      }
    }

    .pricing-btn {
      width: 100%;
      font-weight: 600;
      padding: 14px 24px;
      border-radius: 14px;
      background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
      border: none;
      color: white;
      box-shadow: 0 4px 16px rgba(37, 99, 235, 0.3);
      transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);

      &:hover {
        transform: translateY(-3px) scale(1.02);
        box-shadow: 0 12px 28px rgba(37, 99, 235, 0.45);
      }

      &:active {
        transform: translateY(-1px) scale(0.98);
      }

      .dark & {
        background: linear-gradient(135deg, #3B82F6, #60A5FA);
        box-shadow: 0 4px 20px rgba(59, 130, 246, 0.4);
        
        &:hover {
          box-shadow: 0 8px 28px rgba(59, 130, 246, 0.5);
        }
      }
    }
  }
}

.scenarios-section {
  max-width: 1200px;
  margin: 0 auto;
  padding-bottom: 80px;

  .section-header {
    margin-bottom: 48px;
  }

  .scenarios-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: var(--spacing-xl);

    @media (max-width: 1024px) {
      grid-template-columns: repeat(2, 1fr);
    }

    @media (max-width: 600px) {
      grid-template-columns: 1fr;
    }
  }

  .scenario-card {
    padding: var(--spacing-xl);
    padding-top: 48px;
    text-align: center;
    position: relative;
    overflow: hidden;
    transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);

    &::before {
      content: '';
      position: absolute;
      bottom: 0;
      left: 50%;
      transform: translateX(-50%);
      width: 60%;
      height: 3px;
      background: linear-gradient(90deg, transparent, var(--scenario-color, var(--color-primary)), transparent);
      opacity: 0;
      transition: all 0.4s ease;
    }

    &:hover {
      transform: translateY(-8px);
      box-shadow: 0 20px 50px rgba(37, 99, 235, 0.15);

      &::before {
        opacity: 1;
        width: 80%;
      }

      .scenario-icon-wrapper {
        transform: scale(1.1);
        box-shadow: 0 12px 32px rgba(37, 99, 235, 0.25);

        &::after {
          opacity: 1;
          transform: scale(1.2);
        }
      }

      .scenario-btn {
        color: var(--scenario-color, var(--color-primary));
        transform: translateX(4px);
      }

      .scenario-tag {
        transform: scale(1.05);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
    }

    .scenario-icon-wrapper {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 88px;
      height: 88px;
      border-radius: 28px;
      margin-bottom: var(--spacing-lg);
      transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      position: relative;
      box-shadow: 0 8px 24px rgba(37, 99, 235, 0.15);

      &::after {
        content: '';
        position: absolute;
        inset: -4px;
        border-radius: 32px;
        background: inherit;
        opacity: 0;
        filter: blur(12px);
        transition: all 0.4s ease;
        z-index: -1;
      }
    }

    .scenario-tag {
      position: absolute;
      top: 16px;
      right: 16px;
      padding: 6px 14px;
      border-radius: 20px;
      font-size: 11px;
      font-weight: 600;
      transition: all 0.3s ease;
    }

    h3 {
      font-size: var(--font-size-lg);
      font-weight: 700;
      color: var(--color-text);
      margin-bottom: var(--spacing-sm);
    }

    p {
      font-size: var(--font-size-sm);
      color: var(--color-muted);
      line-height: 1.7;
      margin-bottom: var(--spacing-md);
    }

    .scenario-btn {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      font-weight: 600;
      font-size: var(--font-size-sm);
      color: var(--color-muted);
      transition: all 0.3s ease;
    }
  }
}

.process-section {
  max-width: 1000px;
  margin: 0 auto;

  .process-steps {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: var(--spacing-lg);

    @media (max-width: 768px) {
      flex-direction: column;
      align-items: center;
    }
  }

  .process-step {
    flex: 1;
    display: flex;
    align-items: center;
    gap: var(--spacing-md);
    padding: var(--spacing-lg);
    background: rgba(255, 255, 255, 0.6);
    border-radius: var(--border-radius-xl);
    position: relative;
    transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(37, 99, 235, 0.15);
      background: rgba(255, 255, 255, 0.85);

      .step-number {
        transform: scale(1.1);
      }
    }

    .dark & {
      background: rgba(30, 41, 59, 0.6);

      &:hover {
        background: rgba(30, 41, 59, 0.85);
      }
    }

    @media (max-width: 768px) {
      width: 100%;
      max-width: 400px;
    }

    .step-number {
      width: 48px;
      height: 48px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
      color: white;
      font-family: var(--font-family-code);
      font-size: var(--font-size-xl);
      font-weight: 700;
      border-radius: 50%;
      flex-shrink: 0;
      transition: all 0.3s ease;
      box-shadow: 0 2px 8px rgba(37, 99, 235, 0.3);
    }

    .step-content {
      flex: 1;

      h3 {
        font-size: var(--font-size-base);
        font-weight: 600;
        color: var(--color-text);
        margin-bottom: 4px;
      }

      p {
        font-size: var(--font-size-sm);
        color: var(--color-muted);
        line-height: 1.5;
      }
    }

    .step-arrow {
      position: absolute;
      right: -20px;
      color: var(--color-primary);
      opacity: 0.5;

      @media (max-width: 768px) {
        display: none;
      }
    }
  }
}

.testimonials-section {
  background: transparent;
  
  .dark & {
    background: transparent;
  }

  .testimonials-grid {
    max-width: 1200px;
    margin: 0 auto;
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: var(--spacing-lg);

    @media (max-width: 1024px) {
      grid-template-columns: repeat(2, 1fr);
    }

    @media (max-width: 600px) {
      grid-template-columns: 1fr;
    }
  }

  .testimonial-card {
    padding: var(--spacing-xl);
    transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);

    &:hover {
      transform: translateY(-4px);
      
      .quote-icon {
        opacity: 0.6;
        transform: scale(1.1);
      }
    }

    .testimonial-content {
      margin-bottom: var(--spacing-lg);

      .quote-icon {
        font-size: 32px;
        color: var(--color-primary);
        opacity: 0.3;
        margin-bottom: var(--spacing-sm);
        transition: all 0.3s ease;
      }

      p {
        font-size: var(--font-size-sm);
        color: var(--color-text);
        line-height: 1.7;
        font-style: italic;
      }
    }

    .testimonial-author {
      display: flex;
      align-items: center;
      gap: var(--spacing-sm);

      .author-avatar {
        width: 44px;
        height: 44px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: var(--color-primary);
        color: white;
        font-weight: 600;
        border-radius: 50%;
      }

      .author-info {
        display: flex;
        flex-direction: column;

        .author-name {
          font-size: var(--font-size-sm);
          font-weight: 600;
          color: var(--color-text);
        }

        .author-title {
          font-size: var(--font-size-xs);
          color: var(--color-muted);
        }
      }
    }
  }
}

.faq-section {
  max-width: 800px;
  margin: 0 auto;
  padding-bottom: 100px;

  .faq-list {
    display: flex;
    flex-direction: column;
    gap: var(--spacing-md);
  }

  .faq-item {
    padding: 0;
    overflow: hidden;
    transition: all 0.3s ease;

    &.is-open {
      box-shadow: var(--shadow-lg);
    }

    .faq-question {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: var(--spacing-lg);
      cursor: pointer;
      font-weight: 600;
      color: var(--color-text);
      transition: all 0.2s ease;

      &:hover {
        background: rgba(37, 99, 235, 0.05);
      }

      .faq-icon {
        transition: transform 0.3s ease;
        color: var(--color-primary);

        &.is-open {
          transform: rotate(90deg);
        }
      }
    }

    .faq-answer {
      max-height: 0;
      opacity: 0;
      overflow: hidden;
      transition: max-height 0.3s ease, opacity 0.3s ease, padding 0.3s ease;
      padding: 0 var(--spacing-lg);

      &.is-open {
        max-height: 200px;
        opacity: 1;
        padding: 0 var(--spacing-lg) var(--spacing-lg);
      }

      p {
        font-size: var(--font-size-sm);
        color: var(--color-muted);
        line-height: 1.7;
      }
    }
  }
}

.home-footer {
  position: sticky;
  bottom: 0;
  z-index: 10;
  background: rgba(248, 250, 252, 0.95);
  border-top: 1px solid rgba(0, 0, 0, 0.06);
  padding: 24px;

  .dark & {
    background: rgba(15, 23, 42, 0.95);
    border-top: 1px solid rgba(148, 163, 184, 0.1);
  }

  .footer-main {
    max-width: 1000px;
    margin: 0 auto;
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 48px;

    @media (max-width: 768px) {
      flex-direction: column;
      gap: 24px;
      text-align: center;
      align-items: center;
    }
  }

  .footer-brand {
    .logo {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 8px;

      @media (max-width: 768px) {
        justify-content: center;
      }

      .logo-icon {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 32px;
        height: 32px;
        background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
        border-radius: 8px;
        color: white;
        box-shadow: 0 2px 6px rgba(37, 99, 235, 0.3);
      }

      .logo-text {
        font-family: var(--font-family-code);
        font-size: 16px;
        font-weight: 700;
        color: var(--color-text);
      }
    }

    .footer-desc {
      font-size: 12px;
      color: var(--color-muted);
      line-height: 1.5;
    }
  }

  .footer-links {
    display: flex;
    gap: 48px;

    @media (max-width: 600px) {
      gap: 32px;
    }

    .link-group {
      h4 {
        font-size: 12px;
        font-weight: 600;
        color: var(--color-text);
        margin-bottom: 10px;
        text-transform: uppercase;
        letter-spacing: 0.5px;
      }

      a {
        display: block;
        font-size: 12px;
        color: var(--color-muted);
        text-decoration: none;
        margin-bottom: 6px;
        transition: color 0.2s ease;

        &:hover {
          color: var(--color-primary);
        }
      }
    }
  }

  .footer-bottom {
    max-width: 1000px;
    margin: 16px auto 0;
    padding-top: 16px;
    border-top: 1px solid rgba(0, 0, 0, 0.05);
    text-align: center;

    .dark & {
      border-top-color: rgba(148, 163, 184, 0.08);
    }

    p {
      font-size: 11px;
      color: var(--color-muted);
    }
  }
}
</style>
