import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getProfile } from '@/services/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
    const token = ref(localStorage.getItem('token') || '')
    const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

    const isLoggedIn = computed(() => !!token.value)
    const isAdmin = computed(() => user.value?.role === 'ADMIN')
    const isMerchant = computed(() => user.value?.role === 'MERCHANT')
    const hasDashboardAccess = computed(() => isAdmin.value || isMerchant.value)
    const username = computed(() => user.value?.username || '')

    async function login(credentials) {
        const res = await loginApi(credentials)
        token.value = res.data.token
        user.value = {
            id: res.data.userId,
            username: res.data.username,
            role: res.data.role
        }

        localStorage.setItem('token', token.value)
        localStorage.setItem('user', JSON.stringify(user.value))

        return res
    }

    async function register(data) {
        return await registerApi(data)
    }

    async function fetchProfile() {
        try {
            const res = await getProfile()
            user.value = res.data
            localStorage.setItem('user', JSON.stringify(user.value))
        } catch (error) {
            console.error('Failed to fetch profile:', error)
        }
    }

    function logout() {
        token.value = ''
        user.value = null
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        router.push('/login')
    }

    function hasRole(role) {
        return user.value?.role === role
    }

    return {
        token,
        user,
        isLoggedIn,
        isAdmin,
        isMerchant,
        hasDashboardAccess,
        username,
        login,
        register,
        logout,
        fetchProfile,
        hasRole
    }
})
