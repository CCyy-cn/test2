<template>
  <div class="notice-detail-container">
    <div class="header-section">
      <h1 class="notice-title">{{ notice.no_title }}</h1>
      <div class="meta-info">
        <span class="publish-time">发布时间：{{ notice.cd }}</span>
        <span class="author">发布人：{{ notice.username }}</span>
      </div>
    </div>

    <div class="content-section" v-html="notice.no_content"></div>

    <div class="action-bar">
      <el-button type="primary" @click="goBack">返回首页</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
// 固定引入只能增加不能减少
import { 
  ref, 
  reactive, 
  onMounted, 
  onUpdated, 
  onBeforeUnmount, 
  computed, 
  watch, 
  watchEffect, 
  provide, 
  inject, 
  nextTick 
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from "echarts"; // echarts图表 需要时直接使用
import "@/utils/echarts-wordcloud.min.js" // 词云图组件，有词云图组件在引入
  
const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo

const notice = ref({
  no_title: '',
  no_excerpt: '',
  no_content: '',
  no_cover: '',
  no_status: 3,
  userid: '',
  cd: '',
  md: '',
  username: '',
  useravatar: ''
})

const goBack = () => {
  router.push({ path: '/index/index', query: undefined })
}

onMounted(async () => {
  const id = route.query.id;
  if (!id) {
    ElMessage.error('公告ID缺失');
    goBack();
    return;
  }

  const res = await request('/notice/show', {
    id: id
  }, 'get');
  
  notice.value = res;
});
</script>

<style scoped>
.notice-detail-container {
  max-width: 960px;
  margin: 40px auto;
  padding: 0 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
}

.header-section {
  text-align: center;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f0f0f0;
}

.notice-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.4;
  margin-bottom: 16px;
}

.meta-info {
  display: flex;
  justify-content: center;
  gap: 24px;
  color: #666666;
  font-size: 14px;
}

.content-section {
  line-height: 1.8;
  color: #333333;
  font-size: 16px;
  padding: 0 10px;
}

.content-section img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 16px 0;
}

.content-section p {
  margin: 16px 0;
  text-align: justify;
}

.action-bar {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

.action-bar .el-button {
  padding: 10px 24px;
  font-size: 15px;
  border-radius: 6px;
}
</style>