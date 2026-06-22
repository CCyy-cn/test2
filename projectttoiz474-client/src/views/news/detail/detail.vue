<template>
  <div class="news-detail-container">
    <div class="news-header">
      <h1 class="news-title">{{ news.ne_title }}</h1>
      <div class="news-meta">
        <span class="author">
          <img :src="news.useravatar || 'https://cdn-icons-png.flaticon.com/512/3135/3135715.png'" 
               alt="作者头像" class="avatar" />
          {{ news.username }}
        </span>
        <span class="date">{{ news.cd }}</span>
      </div>
    </div>

    <div v-if="news.ne_cover" class="news-cover">
      <img :src="news.ne_cover" alt="资讯封面" />
    </div>

    <div class="news-content" v-html="news.ne_content"></div>

    <div class="navigation">
      <el-button 
        v-if="prevNews" 
        type="primary" 
        plain 
        size="small"
        @click="goToNews(prevNews.id)"
      >
        ← 上一篇：{{ prevNews.ne_title }}
      </el-button>
      <el-button 
        v-if="nextNews" 
        type="primary" 
        plain 
        size="small"
        @click="goToNews(nextNews.id)"
        style="margin-left: auto"
      >
        下一篇：{{ nextNews.ne_title }} →
      </el-button>
    </div>

    <div class="back-to-list">
      <el-button type="default" @click="goBackToList">返回资讯列表</el-button>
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
import { ElMessage } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const news = ref({});
const allNewsList = ref([]);
const prevNews = ref(null);
const nextNews = ref(null);

const id = route.query.id;

const goBackToList = () => {
  router.push({ path: '/news/index', query: undefined });
};

const goToNews = (id) => {
  router.push({ path: '/news/detail', query: { id } });
};

onMounted(async () => {
  if (!id) {
    ElMessage.error('缺少资讯ID');
    goBackToList();
    return;
  }

  // 获取当前资讯详情
  const res = await request('/news/show', { id });
  news.value = res;

  // 获取所有已发布的资讯用于上下篇导航（仅查询状态为3的）
  const listRes = await request('/news/index', { ne_status: 3 }, 'get');
  allNewsList.value = listRes.data || [];

  // 按创建时间排序（假设cd是字符串格式的时间，按字典序即可）
  allNewsList.value.sort((a, b) => {
    return new Date(b.cd) - new Date(a.cd); // 最新在前
  });

  const currentIndex = allNewsList.value.findIndex(item => item.id == id);
  
  if (currentIndex > -1) {
    if (currentIndex > 0) {
      prevNews.value = allNewsList.value[currentIndex - 1];
    }
    if (currentIndex < allNewsList.value.length - 1) {
      nextNews.value = allNewsList.value[currentIndex + 1];
    }
  }
});
</script>

<style scoped>
.news-detail-container {
  max-width: 960px;
  margin: 40px auto;
  padding: 0 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.news-header {
  text-align: center;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.news-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.4;
  margin-bottom: 12px;
}

.news-meta {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  color: #666;
  font-size: 14px;
}

.author {
  display: flex;
  align-items: center;
  gap: 6px;
}

.avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #ddd;
}

.date {
  display: flex;
  align-items: center;
  gap: 4px;
}

.news-cover {
  margin: 24px 0;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.news-cover img {
  width: 100%;
  display: block;
  height: auto;
}

.news-content {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 32px;
}

.news-content :deep(img) {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 16px auto;
  border-radius: 6px;
}

.news-content :deep(p) {
  margin: 16px 0;
  text-align: justify;
}

.news-content :deep(h2),
.news-content :deep(h3),
.news-content :deep(h4) {
  margin: 24px 0 16px;
  color: #1a1a1a;
  font-weight: 600;
}

.news-content :deep(ul),
.news-content :deep(ol) {
  padding-left: 24px;
  margin: 16px 0;
}

.navigation {
  display: flex;
  justify-content: space-between;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 12px;
}

.back-to-list {
  text-align: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .news-detail-container {
    margin: 20px 10px;
    padding: 0 15px;
  }

  .news-title {
    font-size: 22px;
  }

  .news-meta {
    flex-direction: column;
    gap: 8px;
  }

  .navigation {
    flex-direction: column;
  }

  .el-button--small {
    width: 100%;
  }
}
</style>
