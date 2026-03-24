import type { NavigationGuardNext, RouteLocationNormalized } from 'vue-router'
import { useUserStore } from '@/stores/user'

export function setupGuards(router: Router) {
  router.beforeEach(async (
    to: RouteLocationNormalized,
    from: RouteLocationNormalized,
    next: NavigationGuardNext
  ) => {
    const userStore = useUserStore()
    
    document.title = `${to.meta.title || '云巢驿站'} - CloudNest Hub`
    
    if (to.meta.public) {
      return next()
    }
    
    if (to.meta.requiresAuth) {
      if (!userStore.isLoggedIn) {
        const token = localStorage.getItem('token')
        if (token) {
          try {
            await userStore.fetchUserInfo()
          } catch {
            return next({ name: 'Login', query: { redirect: to.fullPath } })
          }
        } else {
          return next({ name: 'Login', query: { redirect: to.fullPath } })
        }
      } else if (!userStore.hasUserInfo) {
        try {
          await userStore.fetchUserInfo()
        } catch {
          // ignore error
        }
      }
    }
    
    next()
  })
  
  router.afterEach(() => {
    window.scrollTo(0, 0)
  })
}
