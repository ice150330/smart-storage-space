export * from './user'
export * from './storage'
export * from './order'
export * from './payment'
export * from './message'
export * from './admin'

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}
