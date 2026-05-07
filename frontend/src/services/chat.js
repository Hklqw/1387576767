import request from '@/utils/request'

export function sendMessage(data) {
    return request({
        url: '/chat/send',
        method: 'post',
        data
    })
}

export function getConversation(userId) {
    return request({
        url: `/chat/conversation/${userId}`,
        method: 'get'
    })
}

export function getConversationList() {
    return request({
        url: '/chat/conversations',
        method: 'get'
    })
}
