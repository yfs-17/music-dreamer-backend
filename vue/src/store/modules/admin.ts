import { defineStore } from 'pinia'

export interface AdminTab {
  /** 路由地址，同时作为标签页的唯一标识 */
  path: string
  title: string
}

interface AdminState {
  sidebarCollapsed: boolean
  /** 后台已打开的标签页 */
  tabs: AdminTab[]
}

export const useAdminStore = defineStore('admin', {
  state: (): AdminState => ({
    sidebarCollapsed: false,
    tabs: [],
  }),

  getters: {
    sidebarWidth: (state) => (state.sidebarCollapsed ? '64px' : '210px'),
  },

  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },

    setSidebarCollapsed(collapsed: boolean) {
      this.sidebarCollapsed = collapsed
    },

    /** 同一路由重复打开只保留一个标签 */
    addTab(tab: AdminTab) {
      if (this.tabs.some((item) => item.path === tab.path)) {
        return
      }
      this.tabs.push(tab)
    },

    removeTab(path: string) {
      this.tabs = this.tabs.filter((item) => item.path !== path)
    },

    clearTabs() {
      this.tabs = []
    },
  },

  persist: {
    key: 'music-admin',
    pick: ['sidebarCollapsed'],
  },
})
