import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getCart, addToCart as addApi, updateCartItem as updateApi, removeFromCart as removeApi, clearCart as clearApi } from '@/services/cart'

export const useCartStore = defineStore('cart', () => {
    const items = ref([])
    const loading = ref(false)

    const itemCount = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
    const totalAmount = computed(() => items.value.reduce((sum, item) => sum + parseFloat(item.subtotal), 0))

    async function fetchCart() {
        loading.value = true
        try {
            const res = await getCart()
            items.value = res.data || []
        } catch (error) {
            console.error('Failed to fetch cart:', error)
        } finally {
            loading.value = false
        }
    }

    async function addToCart(productId, quantity = 1) {
        const res = await addApi({ productId, quantity })
        await fetchCart()
        return res
    }

    async function updateItem(id, quantity) {
        await updateApi(id, quantity)
        await fetchCart()
    }

    async function removeItem(id) {
        await removeApi(id)
        await fetchCart()
    }

    async function clearCart() {
        await clearApi()
        items.value = []
    }

    return {
        items,
        loading,
        itemCount,
        totalAmount,
        fetchCart,
        addToCart,
        updateItem,
        removeItem,
        clearCart
    }
})
