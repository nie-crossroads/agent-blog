/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_SITE_BLOG_URL?: string
  readonly VITE_SITE_CADENZA_URL?: string
  readonly VITE_SITE_CADENZA_LOGIN_URL?: string
  readonly VITE_SITE_CLIPBRIDGE_URL?: string
  readonly VITE_SITE_CLIPBRIDGE_LOGIN_URL?: string
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, unknown>
  export default component
}
