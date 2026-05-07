// 获取图片完整URL
export function getImageUrl(url) {
    if (!url) return 'https://via.placeholder.com/200x200?text=商品图片'
    if (url.startsWith('http')) return url
    // 本地上传的图片，通过代理访问后端
    return url
}
