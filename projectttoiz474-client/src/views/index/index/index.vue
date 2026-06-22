<template>
  <div class="home-container">
    <!-- 轮播图区域 -->
    <div class="carousel-section">
      <div v-if="carouselList.length" class="carousel-wrapper">
        <div class="carousel-item" v-for="(item, index) in carouselList" :key="index">
          <img :src="item.ca_cover" alt="轮播图" class="carousel-img" />
          <div class="carousel-overlay">
            <h3 class="carousel-title">{{ item.ca_title }}</h3>
            <p class="carousel-excerpt">{{ item.ca_excerpt }}</p>
          </div>
        </div>
      </div>
      <div v-else class="carousel-placeholder">
        <span>暂无轮播图</span>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="content-section">
      <!-- 平台资讯 -->
      <div class="news-section">
        <div class="section-header">
          <h2>平台资讯</h2>
          <span class="more-link" @click="goToMore('news')">更多 ></span>
        </div>
        <div class="news-list">
          <div
            v-for="news in newsList"
            :key="news.id"
            class="news-item"
            @click="goToDetail('news', news.id)"
          >
            <div class="news-content">
              <h3 class="news-title">{{ news.ne_title }}</h3>
              <p class="news-excerpt">{{ news.ne_excerpt }}</p>
              <div class="news-meta">
                <span class="news-time">{{ news.cd }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 通知公告 -->
      <div class="notice-section">
        <div class="section-header">
          <h2>通知公告</h2>
          <span class="more-link" @click="goToMore('notice')">更多 ></span>
        </div>
        <div class="notice-list">
          <div
            v-for="notice in noticeList"
            :key="notice.id"
            class="notice-item"
            @click="goToDetail('notice', notice.id)"
          >
            <h3 class="notice-title">{{ notice.no_title }}</h3>
            <div class="notice-meta">
              <span class="notice-time">{{ notice.cd }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { 
  ref, 
  onMounted 
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const carouselList = ref([]);
const newsList = ref([]);
const noticeList = ref([]);

const goToDetail = (type, id) => {
  if (type == 'news') {
    router.push({ path: '/news/detail', query: { id } });
  } else if (type == 'notice') {
    router.push({ path: '/notice/detail', query: { id } });
  }
};

const goToMore = (type) => {
  if (type == 'news') {
    router.push({ path: '/news/index' });
  } else if (type == 'notice') {
    router.push({ path: '/notice/index' });
  }
};

onMounted(async () => {
  // 获取轮播图
  const carouselRes = await request('/carousel/index', {}, 'get');
  carouselList.value = carouselRes.data;

  // 获取平台资讯（只显示已发布的）
  const newsRes = await request('/news/index', {
    ne_status: 3,
    limit: 6
  }, 'get');
  newsList.value = newsRes.data;

  // 获取通知公告（只显示已发布的）
  const noticeRes = await request('/notice/index', {
    no_status: 3,
    limit: 5
  }, 'get');
  noticeList.value = noticeRes.data;
});
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: #f8f9fa;
  min-height: calc(100vh - 60px);
}

.carousel-section {
  margin-bottom: 30px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.carousel-wrapper {
  position: relative;
  height: 300px;
  display: flex;
  animation: slide 15s infinite ease-in-out;
}

@keyframes slide {
  0%, 100% { transform: translateX(0); }
  20% { transform: translateX(-100%); }
  40% { transform: translateX(-200%); }
  60% { transform: translateX(-300%); }
  80% { transform: translateX(-400%); }
}

.carousel-item {
  flex-shrink: 0;
  width: 100%;
  height: 100%;
  position: relative;
}

.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.carousel-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.7), transparent);
  padding: 20px;
  color: white;
}

.carousel-title {
  font-size: 22px;
  margin: 0 0 8px 0;
  font-weight: 600;
}

.carousel-excerpt {
  font-size: 14px;
  margin: 0;
  opacity: 0.9;
}

.carousel-placeholder {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #e9ecef;
  color: #6c757d;
  font-size: 18px;
}

.content-section {
  display: flex;
  gap: 30px;
}

.news-section,
.notice-section {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 20px;
  color: #2c3e50;
  margin: 0;
}

.more-link {
  color: #3498db;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s;
}

.more-link:hover {
  color: #2980b9;
  text-decoration: underline;
}

.news-list,
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.news-item,
.notice-item {
  padding: 16px;
  border-radius: 8px;
  transition: all 0.2s ease;
  cursor: pointer;
  border: 1px solid #eaeaea;
}

.news-item:hover,
.notice-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #3498db;
}

.news-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.news-title,
.notice-title {
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-excerpt {
  font-size: 14px;
  color: #555;
  line-height: 1.5;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-meta,
.notice-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.news-time,
.notice-time {
  font-size: 12px;
  color: #7f8c8d;
}

@media (max-width: 768px) {
  .home-container {
    padding: 15px;
  }

  .content-section {
    flex-direction: column;
  }

  .carousel-wrapper {
    height: 200px;
  }

  .carousel-title {
    font-size: 18px;
  }
}
</style>
