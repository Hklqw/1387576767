<template>
  <div class="static-page">
    <div class="page-container">
      <a-card :bordered="false" class="content-card">
        <template #title>
          <h1 class="page-title">{{ title }}</h1>
        </template>
        <div class="page-content" v-html="content"></div>
      </a-card>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const pageData = {
  about: {
    title: '关于我们',
    content: `
      <p>淘乐购（TaoLeGou）是国内领先的综合性网上购物平台。</p>
      <p>我们要打造一个让消费者放心、满意的购物环境，提供海量优质商品，涵盖电子产品、服装鞋帽、家居用品、图书音像等主要品类。</p>
      <h3>我们的使命</h3>
      <p>让购物变得更简单、更快乐。</p>
      <h3>我们的愿景</h3>
      <p>成为用户最信赖的品质生活伙伴。</p>
    `
  },
  contact: {
    title: '联系客服',
    content: `
      <p>如果您在使用过程中遇到任何问题，欢迎通过以下方式联系我们：</p>
      <ul>
        <li><strong>在线客服：</strong> 点击页面右下角的客服图标（服务时间：9:00 - 22:00）</li>
        <li><strong>客服电话：</strong> 400-123-4567（24小时热线）</li>
        <li><strong>电子邮箱：</strong> service@taolegou.com</li>
        <li><strong>联系地址：</strong> 北京市海淀区科技园路88号淘乐购大厦</li>
      </ul>
    `
  },
  help: {
    title: '帮助中心',
    content: `
      <h3>购物指南</h3>
      <ul>
        <li><a href="#">注册流程</a></li>
        <li><a href="#">下单演示</a></li>
        <li><a href="#">支付方式</a></li>
      </ul>
      <h3>配送服务</h3>
      <ul>
        <li><a href="#">配送范围</a></li>
        <li><a href="#">运费标准</a></li>
        <li><a href="#">验货签收</a></li>
      </ul>
      <h3>售后服务</h3>
      <ul>
        <li><a href="#">退换货政策</a></li>
        <li><a href="#">退款说明</a></li>
        <li><a href="#">发票制度</a></li>
      </ul>
    `
  },
  merchant: {
    title: '商家入驻',
    content: `
      <h3>入驻标准</h3>
      <p>我们欢迎优质品牌商、零售商入驻淘乐购平台。</p>
      <ol>
        <li>企业资质齐全（营业执照、税务登记证等）</li>
        <li>品牌授权链路完整</li>
        <li>商品符合国家质量标准</li>
      </ol>
      <h3>入驻流程</h3>
      <p>1. 提交申请 -> 2. 资质审核 -> 3. 签署协议 -> 4. 缴纳保证金 -> 5. 开店营业</p>
      <p>如有意向，请发送企业介绍及合作意向至：partner@taolegou.com</p>
    `
  },
  privacy: {
    title: '隐私政策',
    content: `
      <p>我们非常重视您的隐私保护。本政策旨在说明我们如何收集、使用、存储和保护您的个人信息。</p>
      <h3>1. 信息收集</h3>
      <p>我们仅收集提供服务所必需的信息，包括但不限于注册信息、订单信息、浏览记录等。</p>
      <h3>2. 信息使用</h3>
      <p>我们使用您的信息为您提供个性化服务、处理订单、改善用户体验。</p>
      <h3>3. 信息保护</h3>
      <p>我们采取严格的安全措施保护您的数据安全，未经您的同意，不会向第三方共享您的个人信息。</p>
      <p>更详细的内容请参阅完整的《淘乐购隐私权政策》。</p>
    `
  }
}

const pageKey = computed(() => route.params.pageId)
const currentData = computed(() => pageData[pageKey.value] || { title: '页面不存在', content: '抱歉，您访问的页面不存在。' })
const title = computed(() => currentData.value.title)
const content = computed(() => currentData.value.content)

import { watchEffect } from 'vue'
watchEffect(() => {
  document.title = `${title.value} - 淘乐购`
})


</script>

<style scoped>
.static-page {
  padding: 24px 0;
  background-color: #f5f5f5;
  min-height: calc(100vh - 200px);
}

.page-container {
  max-width: 1000px;
  margin: 0 auto;
}

.content-card {
  min-height: 400px;
}

.page-title {
  font-size: 24px;
  color: #333;
  margin: 0;
  text-align: center;
  padding: 16px 0;
}

.page-content {
  font-size: 16px;
  line-height: 1.8;
  color: #666;
  padding: 0 24px;
}

:deep(.page-content h3) {
  font-size: 18px;
  color: #333;
  margin-top: 24px;
  margin-bottom: 16px;
  font-weight: 600;
  border-left: 4px solid #FF5000;
  padding-left: 12px;
}

:deep(.page-content p) {
  margin-bottom: 16px;
}

:deep(.page-content ul),
:deep(.page-content ol) {
  padding-left: 24px;
  margin-bottom: 16px;
}

:deep(.page-content li) {
  margin-bottom: 8px;
}

:deep(.page-content a) {
  color: #FF5000;
}

:deep(.page-content a:hover) {
  text-decoration: underline;
}
</style>
