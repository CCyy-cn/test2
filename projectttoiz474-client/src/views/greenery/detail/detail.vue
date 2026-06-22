<template>
  <div class="greenery-detail-container">
    <!-- 返回按钮 -->
    <div class="back-button" @click="goBack">
      <img src="https://cdn-icons-png.flaticon.com/512/2223/2223615.png" alt="返回" />
      <span>返回绿化列表</span>
    </div>

    <div class="detail-content">
      <!-- 左侧：图片轮播 -->
      <div class="image-section">
        <div v-if="greenery.gr_imgs && greenery.gr_imgs.length > 0" class="carousel">
          <div 
            v-for="(img, index) in greenery.gr_imgs" 
            :key="index"
            class="carousel-item"
            :class="{ active: currentImageIndex == index }"
          >
            <img :src="img.url" :alt="`绿化图片 ${index + 1}`" />
          </div>
          <div class="carousel-indicators" v-if="greenery.gr_imgs.length > 1">
            <span 
              v-for="(_, idx) in greenery.gr_imgs" 
              :key="idx"
              :class="{ active: currentImageIndex == idx }"
              @click="currentImageIndex = idx"
            ></span>
          </div>
        </div>
        <div v-else class="single-image-placeholder">
          <img :src="greenery.umngr_cover || emptyImage" alt="主图" />
        </div>
      </div>

      <!-- 右侧：详细信息 -->
      <div class="info-section">
        <div class="header">
          <h1>{{ greenery.smpgr_name }}</h1>
          <div class="actions">
            <button 
              class="collect-btn" 
              :class="{ collected: isCollected }"
              @click="toggleCollect"
            >
              <img 
                :src="isCollected 
                  ? 'https://cdn-icons-png.flaticon.com/512/7496/7496842.png' 
                  : 'https://cdn-icons-png.flaticon.com/512/7496/7496841.png'"
                alt="收藏"
              />
              <span>{{ isCollected ? '已收藏' : '收藏' }}</span>
            </button>
          </div>
        </div>

        <div class="basic-info">
          <div class="info-row">
            <label>学名：</label>
            <span>{{ greenery.gr_scientificname }}</span>
          </div>
          <div class="info-row">
            <label>科属：</label>
            <span>{{ greenery.gr_family }}</span>
          </div>
          <div class="info-row">
            <label>所属分类：</label>
            <span>{{ greenery.vnzgc_name }}</span>
          </div>
          <div class="info-row">
            <label>所属区域：</label>
            <span>{{ greenery.ga_name }}</span>
          </div>
          <div class="info-row">
            <label>地理位置：</label>
            <span>{{ greenery.ga_location }}</span>
          </div>
        </div>

        <div class="detail-blocks">
          <div class="block">
            <h3>形态特征</h3>
            <p>{{ greenery.gr_characteristic }}</p>
          </div>
          <div class="block">
            <h3>生长习性</h3>
            <p>{{ greenery.gr_habitat }}</p>
          </div>
          <div class="block">
            <h3>园林价值</h3>
            <p>{{ greenery.gr_value }}</p>
          </div>
          <div class="block">
            <h3>养护要点</h3>
            <div class="care-details">
              <div class="care-item">
                <span class="label">适应温度：</span>
                <span>{{ greenery.gr_temperature }}</span>
              </div>
              <div class="care-item">
                <span class="label">光照要求：</span>
                <span>{{ greenery.gr_light }}</span>
              </div>
              <div class="care-item">
                <span class="label">浇水频率：</span>
                <span>{{ greenery.gr_watering }}</span>
              </div>
              <div class="care-item">
                <span class="label">养护难度：</span>
                <span>{{ difficultyMap[greenery.gr_difficulty] || '未知' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 评论区 -->
    <div class="comments-section">
      <h2>用户评论 ({{ comments.length }})</h2>
      
      <!-- 发表评论 -->
      <div class="comment-form">
        <textarea 
          v-model="newCommentContent" 
          placeholder="请输入您的评论..."
          maxlength="500"
        ></textarea>
        <button 
          class="submit-btn" 
          :disabled="!newCommentContent" 
          @click="submitComment"
        >
          发表评论
        </button>
      </div>

      <!-- 评论列表 -->
      <div class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="user-info">
            <img 
              :src="comment.useravatar || 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png'" 
              alt="头像" 
              class="avatar"
            />
            <div class="user-meta">
              <span class="username">{{ comment.username }}</span>
              <span class="time">{{ comment.cd }}</span>
            </div>
          </div>
          <div class="comment-content">
            {{ comment.gco_content }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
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
import * as echarts from "echarts";

const emptyImage = `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(`
  <svg xmlns="http://www.w3.org/2000/svg" width="600" height="400" viewBox="0 0 600 400">
    <rect width="600" height="400" fill="#edf7ee"/>
    <circle cx="212" cy="154" r="42" fill="#9fd3aa"/>
    <path d="M112 320c34-80 82-120 144-120 56 0 103 32 144 96l28 24H112z" fill="#69a56f"/>
    <path d="M286 320c24-54 60-82 108-82 42 0 77 22 108 82H286z" fill="#3f7f53"/>
    <text x="300" y="360" text-anchor="middle" font-size="28" fill="#3f7f53" font-family="Arial, sans-serif">暂无图片</text>
  </svg>
`)}`;

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 难度映射
const difficultyMap = {
  2: '低',
  3: '中',
  4: '高'
};

// 响应式数据
const greenery = ref({});
const comments = ref([]);
const isCollected = ref(false);
const newCommentContent = ref('');
const currentImageIndex = ref(0);

// 路由参数
const id = route.query.id;

// 返回列表
const goBack = () => {
  router.push({ path: '/greenery/index', query: undefined });
};

// 获取绿化详情
const fetchGreeneryDetail = async () => {
  const res = await request('/greenery/show', { id }, 'get');
  greenery.value = res;
};

// 获取评论
const fetchComments = async () => {
  const res = await request('/greenerycomment/index', { gco_greeneryid: id }, 'get');
  comments.value = res.data || [];
};

// 检查是否已收藏
const checkIfCollected = async () => {
  if (!userInfo.id) {
    isCollected.value = false;
    return;
  }
  const res = await request('/greenerycollect/index', {
    userid: userInfo.id,
    gcl_greeneryid: id
  }, 'get');
  isCollected.value = (res.data && res.data.length > 0);
};

// 切换收藏状态
const toggleCollect = async () => {
  if (!userInfo.id) {
    ElMessage.warning('请先登录');
    return;
  }

  if (isCollected.value) {
    const collectRes = await request('/greenerycollect/index', {
      userid: userInfo.id,
      gcl_greeneryid: id
    }, 'get');
    const collectRecord = Array.isArray(collectRes?.data) ? collectRes.data[0] : null;
    if (!collectRecord?.id) {
      ElMessage.warning('未找到收藏记录');
      isCollected.value = false;
      return;
    }
    await request('/greenerycollect/destroy', { id: collectRecord.id }, 'delete');
    isCollected.value = false;
    ElMessage.success('已取消收藏');
  } else {
    // 收藏
    await request('/greenerycollect/store', {
      gcl_greeneryid: id
    }, 'post');
    isCollected.value = true;
    ElMessage.success('收藏成功');
  }
};

// 提交评论
const submitComment = async () => {
  if (!userInfo.id) {
    ElMessage.warning('请先登录');
    return;
  }
  if (!newCommentContent.value) {
    ElMessage.warning('评论内容不能为空');
    return;
  }

  await request('/greenerycomment/store', {
    gco_greeneryid: id,
    gco_content: newCommentContent.value,
    gco_status: 3 // 默认设为已通过（根据业务，前端可设为3）
  }, 'post');

  ElMessage.success('评论提交成功');
  newCommentContent.value = '';
  // 重新获取评论
  fetchComments();
};

// 记录浏览历史
const recordBrowseHistory = async () => {
  if (!userInfo.id) return;
  try {
    await request('/browsehistory/store', {
      bh_greeneryid: id,
      userid: userInfo.id
    }, 'post');
  } catch (e) {
    // 忽略错误，不影响主流程
  }
};

onMounted(async () => {
  if (!id) {
    ElMessage.error('缺少绿化ID');
    router.push({ path: '/greenery/index' });
    return;
  }

  await Promise.all([
    fetchGreeneryDetail(),
    fetchComments(),
    checkIfCollected()
  ]);

  // 记录浏览历史（异步，不阻塞）
  recordBrowseHistory();
});
</script>

<style scoped>
.greenery-detail-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 24px;
  background: #f9fafb;
  min-height: calc(100vh - 120px);
}

.back-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #1890ff;
  font-size: 16px;
  cursor: pointer;
  margin-bottom: 24px;
  transition: opacity 0.2s;
}
.back-button:hover {
  opacity: 0.8;
}
.back-button img {
  width: 20px;
  height: 20px;
}

.detail-content {
  display: flex;
  gap: 32px;
  margin-bottom: 40px;
}

.image-section {
  flex: 0 0 500px;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.carousel, .single-image-placeholder {
  position: relative;
  width: 100%;
  height: 500px;
}
.carousel img, .single-image-placeholder img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-item {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  transition: opacity 0.4s ease;
}
.carousel-item.active {
  opacity: 1;
}

.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}
.carousel-indicators span {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255,255,255,0.5);
  cursor: pointer;
  transition: background 0.2s;
}
.carousel-indicators span.active {
  background: white;
}

.info-section {
  flex: 1;
  background: white;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}
.header h1 {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

.collect-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background: #f0f9ff;
  border: 1px solid #bae7ff;
  color: #1890ff;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}
.collect-btn:hover {
  background: #e6f7ff;
}
.collect-btn.collected {
  background: #e6f7ff;
  border-color: #1890ff;
  color: #1890ff;
}
.collect-btn img {
  width: 18px;
  height: 18px;
}

.basic-info {
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #eee;
}
.info-row {
  display: flex;
  margin-bottom: 12px;
}
.info-row label {
  font-weight: 600;
  color: #4b5563;
  min-width: 100px;
}
.info-row span {
  color: #1f2937;
  flex: 1;
}

.detail-blocks {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.block h3 {
  font-size: 20px;
  color: #1f2937;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f9ff;
}
.block p {
  line-height: 1.6;
  color: #374151;
  white-space: pre-wrap;
}

.care-details {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}
.care-item {
  display: flex;
}
.care-item .label {
  font-weight: 600;
  color: #4b5563;
  min-width: 90px;
}

.comments-section {
  background: white;
  border-radius: 16px;
  padding: 32px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}
.comments-section h2 {
  font-size: 22px;
  color: #1f2937;
  margin: 0 0 24px 0;
}

.comment-form {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
}
.comment-form textarea {
  flex: 1;
  height: 100px;
  padding: 12px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  resize: none;
  font-size: 14px;
}
.comment-form textarea:focus {
  outline: none;
  border-color: #1890ff;
}
.submit-btn {
  padding: 0 24px;
  background: #1890ff;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}
.submit-btn:hover:not(:disabled) {
  background: #40a9ff;
}
.submit-btn:disabled {
  background: #b0b0b0;
  cursor: not-allowed;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.comment-item {
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}
.comment-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}
.user-meta {
  display: flex;
  flex-direction: column;
}
.username {
  font-weight: 600;
  color: #1f2937;
}
.time {
  font-size: 12px;
  color: #9ca3af;
}
.comment-content {
  line-height: 1.6;
  color: #374151;
}
</style>
