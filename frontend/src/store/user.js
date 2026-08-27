import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCurrentUserMenu, getCurrentUserPermissions } from '@/api/auth'
import { getTotalUnreadCount } from '@/api/warn'

/**
 * 用户状态管理 store
 * 管理用户登录状态、用户信息、菜单列表和权限信息
 */
export const useUserStore = defineStore('user', () => {
  // 用户登录 token，从 localStorage 持久化读取
  const token = ref(localStorage.getItem('token') || '')
  // 用户信息字符串，从 localStorage 读取
  const userInfoStr = localStorage.getItem('userInfo')
  // 用户信息对象，解析 localStorage 中的数据
  const userInfo = ref(userInfoStr && userInfoStr !== 'undefined' ? JSON.parse(userInfoStr) : {})
  // 用户菜单列表
  const menuList = ref([])
  // 用户权限集合，使用 Set 便于快速查找
  const permissionSet = ref(new Set())
  // 未读消息总数（通知公告 + 预警消息）
  const unreadCount = ref(0)

  /**
   * 用户登录，保存 token 和用户信息到 state 和 localStorage
   * @param {Object} data - 登录返回数据，包含 token 和 userInfo
   */
  const login = (data) => {
    token.value = data.token
    userInfo.value = data.userInfo
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(data.userInfo))
  }

  /**
   * 用户登出，清空所有状态和 localStorage 中的用户数据
   */
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    menuList.value = []
    permissionSet.value = new Set()
    unreadCount.value = 0
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  /**
   * 设置用户信息并持久化到 localStorage
   * @param {Object} info - 用户信息对象
   */
  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  /**
   * 从服务器获取当前用户的菜单列表
   * @throws {Error} 当接口调用失败时抛出错误
   */
  const fetchUserMenu = async () => {
    const res = await getCurrentUserMenu()
    if (res.code === 200) {
      menuList.value = res.data || []
    } else {
      throw new Error('获取菜单失败')
    }
  }

  /**
   * 从服务器获取当前用户的权限列表
   * @throws {Error} 当接口调用失败时抛出错误
   */
  const fetchUserPermissions = async () => {
    const res = await getCurrentUserPermissions()
    if (res.code === 200) {
      permissionSet.value = new Set(res.data || [])
    } else {
      throw new Error('获取权限失败')
    }
  }

  /**
   * 判断用户是否拥有指定权限
   * @param {String} permission - 权限标识
   * @returns {Boolean} 是否拥有该权限
   */
  const hasPermission = (permission) => {
    if (!permission) return true
    return permissionSet.value.has(permission)
  }

  /**
   * 手动设置菜单列表
   * @param {Array} menus - 菜单列表数组
   */
  const setMenuList = (menus) => {
    menuList.value = menus
  }

  /**
   * 手动设置权限集合
   * @param {Array} permissions - 权限标识数组
   */
  const setPermissionSet = (permissions) => {
    permissionSet.value = new Set(permissions)
  }

  /**
   * 从服务器获取未读消息总数
   */
  const fetchUnreadCount = async () => {
    try {
      const res = await getTotalUnreadCount()
      if (res.code === 200) {
        unreadCount.value = res.data || 0
      }
    } catch (error) {
      console.error('获取未读消息数量失败:', error)
    }
  }

  /**
   * 刷新未读消息数量（调用 fetchUnreadCount）
   */
  const refreshUnreadCount = async () => {
    await fetchUnreadCount()
  }

  /**
   * 清空未读消息数量
   */
  const clearUnreadCount = () => {
    unreadCount.value = 0
  }

  // 导出所有响应式状态和方法
  return {
    token,
    userInfo,
    menuList,
    permissionSet,
    unreadCount,
    login,
    logout,
    setUserInfo,
    fetchUserMenu,
    fetchUserPermissions,
    fetchUnreadCount,
    refreshUnreadCount,
    clearUnreadCount,
    hasPermission,
    setMenuList,
    setPermissionSet
  }
})
