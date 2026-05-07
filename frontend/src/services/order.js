import request from '@/utils/request'

export function getOrders(params) {
    return request({
        url: '/orders',
        method: 'get',
        params
    })
}

export function getOrderById(id) {
    return request({
        url: `/orders/${id}`,
        method: 'get'
    })
}

export function getOrderByOrderNo(orderNo) {
    return request({
        url: `/orders/no/${orderNo}`,
        method: 'get'
    })
}

export function createOrder(data) {
    return request({
        url: '/orders',
        method: 'post',
        data
    })
}

export function payOrder(id) {
    return request({
        url: `/orders/${id}/pay`,
        method: 'put'
    })
}

export function cancelOrder(id) {
    return request({
        url: `/orders/${id}/cancel`,
        method: 'put'
    })
}

export function completeOrder(id) {
    return request({
        url: `/orders/${id}/complete`,
        method: 'put'
    })
}

export function updateOrderStatus(id, status) {
    // Placeholder for now as backend doesn't have generic status update
    // Potentially mapped to specific actions based on status
    return Promise.resolve({ data: {} })
}
