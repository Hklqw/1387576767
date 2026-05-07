import request from '@/utils/request'

export function getDashboardOverview() {
    return request({
        url: '/statistics/overview',
        method: 'get'
    })
}

export function getSalesTrend(params) {
    return request({
        url: '/statistics/sales',
        method: 'get',
        params
    })
}

export function getTopProducts(params) {
    return request({
        url: '/statistics/top-products',
        method: 'get',
        params
    })
}
