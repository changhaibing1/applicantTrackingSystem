import { useUserStore } from '@/store/user'

const hasPermission = (permission) => {
  const userStore = useUserStore()
  return userStore.hasPermission(permission)
}

export const permissionDirective = {
  mounted(el, binding) {
    const { value } = binding
    if (value) {
      const permission = Array.isArray(value) ? value : [value]
      const hasAllPermission = permission.every(p => hasPermission(p))
      if (!hasAllPermission) {
        el.style.display = 'none'
      }
    }
  },
  updated(el, binding) {
    const { value } = binding
    if (value) {
      const permission = Array.isArray(value) ? value : [value]
      const hasAllPermission = permission.every(p => hasPermission(p))
      el.style.display = hasAllPermission ? '' : 'none'
    }
  }
}

export const hasRoleDirective = {
  mounted(el, binding) {
    const { value } = binding
    if (value) {
      const userStore = useUserStore()
      const userRole = userStore.userInfo.roleCode || ''
      const roles = Array.isArray(value) ? value : [value]
      const hasRole = roles.some(r => userRole === r)
      if (!hasRole) {
        el.style.display = 'none'
      }
    }
  },
  updated(el, binding) {
    const { value } = binding
    if (value) {
      const userStore = useUserStore()
      const userRole = userStore.userInfo.roleCode || ''
      const roles = Array.isArray(value) ? value : [value]
      const hasRole = roles.some(r => userRole === r)
      el.style.display = hasRole ? '' : 'none'
    }
  }
}