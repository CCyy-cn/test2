<template>
  <div class="news-container">
    <div class="search-bar">
      <el-input
        v-model="searchQuery"
        placeholder="请输入资讯标题关键词"
        clearable
        @keyup.enter="fetchNewsList"
        style="width: 320px"
      >
        <template #append>
          <el-button @click="fetchNewsList">搜索</el-button>
        </template>
      </el-input>
    </div>

    <div class="news-list">
      <div
        v-for="item in newsList"
        :key="item.id"
        class="news-item"
        @click="goToDetail(item.id)"
      >
        <div class="news-content">
          <h3 class="news-title">{{ item.ne_title }}</h3>
          <p class="news-excerpt">{{ item.ne_excerpt }}</p>
          <div class="news-meta">
            <span class="publish-date">{{ item.cd }}</span>
          </div>
        </div>
        <div v-if="item.ne_cover" class="news-cover">
          <img :src="item.ne_cover" alt="封面图" />
        </div>
      </div>
    </div>

    <div class="pagination-wrapper" v-if="total > limit">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="limit"
        v-model:current-page="currentPage"
        @current-change="handlePageChange"
      />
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

const userInfo = globalStore.userInfo

// 分页与搜索参数
const searchQuery = ref('');
const currentPage = ref(1);
const limit = 10;
const total = ref(0);
const newsList = ref([]);

const fetchNewsList = async () => {
  const query = {
    ne_status: 3, // 只查询已发布的资讯
    pg: currentPage.value,
    limit: limit
  };
  if (searchQuery.value) {
    query.ne_title = searchQuery.value;
  }

  const res = await request('/news/index', query, 'get');
  newsList.value = res.data;
  total.value = res.total;
};

const goToDetail = (id) => {
  router.push({ path: '/news/detail', query: { id } });
};

const handlePageChange = (page) => {
  currentPage.value = page;
  fetchNewsList();
};

onMounted(() => {
  fetchNewsList();
});
</script>

<style scoped>
.news-container {
  padding: 24px;
  background-color: #f9fafb;
  min-height: calc(100vh - 120px);
}

.search-bar {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 24px;
}

.news-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.news-item {
  display: flex;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  height: 160px;
}

.news-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
}

.news-content {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.news-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-excerpt {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.5;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.news-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.publish-date {
  font-size: 13px;
  color: #6b7280;
  background: #f3f4f6;
  padding: 2px 8px;
  border-radius: 4px;
}

.news-cover {
  width: 200px;
  height: 160px;
  flex-shrink: 0;
  overflow: hidden;
}

.news-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 768px) {
  .news-item {
    flex-direction: column;
    height: auto;
  }

  .news-cover {
    width: 100%;
    height: 150px;
  }

  .search-bar {
    justify-content: center;
  }
}
</style>