import request from '@/utils/request'

export function getCart() {
    return request({
        url: '/cart',
        method: 'get'
    })
}

export function addToCart(data) {
    return request({
        url: '/cart',
        method: 'post',
        data
    })
}

export function updateCartItem(id, quantity) {
    return request({
        url: `/cart/${id}`,
        method: 'put',
        params: { quantity }
    })
}

export function removeFromCart(id) {
    return request({
        url: `/cart/${id}`,
        method: 'delete'
    })
}

export function clearCart() {
    return request({
        url: '/cart',
        method: 'delete'
    })
}

export function getCartCount() {
    return request({
        url: '/cart/count',
        method: 'get'
    })
}
