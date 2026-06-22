<template>
  <div class="post-index-container">
    <div class="header-section">
      <h1 class="page-title">校园交流区</h1>
      <el-button 
        type="primary" 
        size="large"
        class="publish-btn"
        @click="goToCreate"
      >
        发布新帖
      </el-button>
    </div>

    <div class="search-bar">
      <el-input
        v-model="searchTitle"
        placeholder="请输入帖子标题关键词"
        clearable
        @input="handleSearch"
        style="width: 320px;"
      />
    </div>

    <div class="post-list">
      <div 
        v-for="post in postList" 
        :key="post.id"
        class="post-item"
        @click="goToDetail(post.id)"
      >
        <div class="post-header">
          <div class="user-info">
            <img 
              v-if="post.useravatar" 
              :src="post.useravatar" 
              alt="头像"
              class="avatar"
            />
            <div v-else class="avatar-placeholder">
              {{ post.userid ? post.userid.toString().slice(-2) : '??' }}
            </div>
            <div class="author">{{ post.username || `用户${post.userid}` }}</div>
            <span class="time">{{ post.cd }}</span>
          </div>
        </div>
        
        <h3 class="post-title">{{ post.jiipo_title }}</h3>
        
        <div 
          v-if="post.po_content" 
          class="post-content"
          v-html="formatContent(post.po_content)"
        ></div>
        
        <div class="divider"></div>
      </div>

      <div v-if="postList.length == 0" class="empty-state">
        <img src="https://cdn-icons-png.flaticon.com/512/2291/2291936.png" alt="无数据" class="empty-icon" />
        <p>暂无交流帖子，快去发布一个吧！</p>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > limit">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="limit"
        :current-page="currentPage"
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

const userInfo = globalStore.userInfo;

// 分页与搜索参数
const currentPage = ref(1);
const limit = 10;
const total = ref(0);
const searchTitle = ref('');
const postList = ref([]);

const fetchPosts = async () => {
  const query = {
    po_status: 2, // 只查询正常状态的帖子
    pg: currentPage.value,
    limit: limit
  };

  if (searchTitle.value) {
    query.jiipo_title = searchTitle.value;
  }

  const res = await request('/post/index', query, 'get');
  postList.value = res.data;
  total.value = res.total;
};

const handleSearch = () => {
  currentPage.value = 1;
  fetchPosts();
};

const handlePageChange = (page) => {
  currentPage.value = page;
  fetchPosts();
};

const goToDetail = (id) => {
  router.push({ path: '/post/detail', query: { id } });
};

const goToCreate = () => {
  router.push({ path: '/post/create' });
};

// 截断长文本（用于列表摘要）
const formatContent = (content) => {
  const div = document.createElement('div');
  div.innerHTML = content;
  let text = div.innerText || div.textContent || '';
  
  // 去除多余空白
  text = text.replace(/\s+/g, ' ');
  
  // 超过80字符截断并加...
  if (text.length > 80) {
    text = text.substring(0, 80) + '...';
  }
  
  return `<p>${text}</p>`;
};

onMounted(() => {
  fetchPosts();
});
</script>

<style scoped>
.post-index-container {
  padding: 24px 40px;
  background-color: #f9fafb;
  min-height: calc(100vh - 60px);
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

.publish-btn {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  border: none;
  border-radius: 12px;
  padding: 10px 24px;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
  transition: all 0.3s ease;
}

.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(79, 70, 229, 0.4);
}

.search-bar {
  margin-bottom: 32px;
  display: flex;
  justify-content: flex-end;
}

.post-list {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
}

.post-item {
  padding: 24px 32px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.post-item:hover {
  background-color: #f8fafc;
}

.post-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e5e7eb;
}

.avatar-placeholder {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #60a5fa, #8b5cf6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 14px;
  border: 2px solid #e5e7eb;
}

.author {
  font-weight: 600;
  color: #374151;
  font-size: 15px;
}

.time {
  color: #9ca3af;
  font-size: 13px;
  margin-left: auto;
}

.post-title {
  font-size: 20px;
  font-weight: 700;
  color: #111827;
  margin: 8px 0 12px;
  line-height: 1.4;
}

.post-content {
  color: #4b5563;
  font-size: 15px;
  line-height: 1.6;
  max-height: 60px;
  overflow: hidden;
}

.post-content p {
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.divider {
  height: 1px;
  background: #f3f4f6;
  margin-top: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  width: 80px;
  height: 80px;
  opacity: 0.6;
  margin-bottom: 16px;
}

.empty-state p {
  color: #6b7280;
  font-size: 16px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

/* 自定义分页样式 */
:deep(.el-pagination.is-background .btn-prev),
:deep(.el-pagination.is-background .btn-next),
:deep(.el-pagination.is-background .el-pager li) {
  background: white;
  border: 1px solid #d1d5db;
  color: #374151;
}

:deep(.el-pagination.is-background .el-pager li.active) {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  border-color: #4f46e5;
  color: white;
}
</style>