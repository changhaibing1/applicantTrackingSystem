import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/components/Layout.vue'),
    children: [
      {
        path: ':pathMatch(.*)*',
        name: 'NotFoundStatic',
        component: () => import('@/views/Dashboard.vue')
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/Forbidden.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const routeMap = {
  '首页': { path: '首页', component: () => import('@/views/Dashboard.vue') },
  '供应商管理': { path: 'supplier', component: () => import('@/views/Supplier.vue') },
  '注册审核': { path: 'supplier-audit', component: () => import('@/views/SupplierAudit.vue') },
  '岗位管理': { path: 'job', component: () => import('@/views/Job.vue') },
  '资源池管理': { path: 'pool', component: () => import('@/views/PoolManage.vue') },
  '合同管理': { path: 'contract', component: () => import('@/views/Contract.vue') },
  '招聘填报': { path: 'recruit', component: () => import('@/views/Recruit.vue') },
  '填报草稿': { path: 'draft', component: () => import('@/views/Recruit.vue') },
  '快捷筛选': { path: 'recruit-filter', component: () => import('@/views/Recruit.vue') },
  '统计分析': { path: 'statistics', component: () => import('@/views/Statistics.vue') },
  '数据概览': { path: 'dashboard', component: () => import('@/views/Dashboard.vue') },
  '供应商汇总': { path: 'stat-supplier', component: () => import('@/views/Statistics.vue') },
  '资源池汇总': { path: 'stat-pool', component: () => import('@/views/ResourcePoolSummary.vue') },
  '信创汇总': { path: 'stat-xinchuang', component: () => import('@/views/Statistics.vue') },
  '合同汇总': { path: 'stat-contract', component: () => import('@/views/Statistics.vue') },
  '月度汇总': { path: 'stat-month', component: () => import('@/views/Statistics.vue') },
  '图表分析': { path: 'chart', component: () => import('@/views/Statistics.vue') },
  '报表导出': { path: 'export', component: () => import('@/views/Statistics.vue') },
  '预警消息': { path: 'warning', component: () => import('@/views/Message.vue') },
  '消息列表': { path: 'message', component: () => import('@/views/Message.vue') },
  '预警配置': { path: 'warn-config', component: () => import('@/views/SysConfig.vue') },
  '操作日志': { path: 'log', component: () => import('@/views/OperLog.vue') },
  '当期日志': { path: 'log-current', component: () => import('@/views/OperLog.vue') },
  '归档日志': { path: 'log-archive', component: () => import('@/views/ArchiveLog.vue') },
  '数据归档': { path: 'archive', component: () => import('@/views/Archive.vue') },
  '系统配置': { path: 'sysconfig', component: () => import('@/views/SysConfig.vue') },
  '数据维护': { path: 'maintain', component: () => import('@/views/SysConfig.vue') },
  '系统管理': { path: 'system', component: () => import('@/views/RoleManage.vue') },
  '角色管理': { path: 'role', component: () => import('@/views/RoleManage.vue') },
  '用户管理': { path: 'user', component: () => import('@/views/UserManage.vue') },
  '个人中心': { path: 'profile', component: () => import('@/views/Profile.vue') },
  '通知公告': { path: 'system/notice', component: () => import('@/views/system/notice/index.vue') }
}

let firstRoutePath = '/supplier'

let isDynamicRoutesAdded = false

export const initDynamicRoutes = async () => {
  const userStore = useUserStore()
  
  try {
    if (userStore.menuList.length === 0) {
      await userStore.fetchUserMenu()
    }
    
    if (userStore.permissionSet.size === 0) {
      await userStore.fetchUserPermissions()
    }
    
    router.getRoutes().forEach(r => {
      if (r.name && (r.name.startsWith('menu_') || r.name === 'notFound' || r.name === 'NotFoundStatic')) {
        router.removeRoute(r.name)
      }
    })
    
    let firstValidPath = null
    
    const processMenu = (menu) => {
      const mapItem = routeMap[menu.menuName]
      if (!mapItem) return null
      
      const route = {
        path: mapItem.path,
        name: 'menu_' + menu.menuId,
        component: mapItem.component,
        meta: {
          menuName: menu.menuName,
          perms: menu.perms,
          menuId: menu.menuId
        },
        children: []
      }
      
      if (!firstValidPath && (!menu.visible || menu.visible !== 1)) {
        firstValidPath = '/' + mapItem.path
      }
      
      return route
    }
    
    const registerMenuRoutes = (menu) => {
      const route = processMenu(menu)
      if (route) {
        router.addRoute('Layout', route)
      }
      
      if (menu.children && menu.children.length > 0) {
        menu.children.forEach(child => {
          registerMenuRoutes(child)
        })
      }
    }
    
    userStore.menuList.forEach(menu => {
      registerMenuRoutes(menu)
    })
    
    if (firstValidPath) {
      firstRoutePath = firstValidPath
    }
    
    router.addRoute('Layout', {
      path: '/:pathMatch(.*)*',
      name: 'notFound',
      component: () => import('@/views/Dashboard.vue')
    })
    
    isDynamicRoutesAdded = true
    
  } catch (error) {
    console.error('初始化动态路由失败:', error)
    isDynamicRoutesAdded = false
    throw error
  }
}

export const getFirstRoutePath = () => firstRoutePath

router.beforeEach(async (to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.path === '/login' || to.path === '/register') {
    if (token) {
      try {
        if (!isDynamicRoutesAdded) {
          await initDynamicRoutes()
        }
        next({ path: firstRoutePath, replace: true })
      } catch (error) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        next()
      }
    } else {
      next()
    }
    return
  }
  
  if (!token) {
    next('/login')
    return
  }
  
  if (!isDynamicRoutesAdded) {
    try {
      await initDynamicRoutes()
      if (to.path === '/') {
        next({ path: firstRoutePath, replace: true })
      } else {
        next({ ...to, replace: true })
      }
    } catch (error) {
      console.error('初始化动态路由失败:', error)
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      next('/login')
    }
    return
  }
  
  if (to.path === '/403') {
    next()
    return
  }
  
  if (to.path === '/') {
    next({ path: firstRoutePath, replace: true })
    return
  }
  
  next()
})

export default router