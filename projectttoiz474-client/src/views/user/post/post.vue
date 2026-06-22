<template>
  <div class="user-post-page">
    <div class="page-header">
      <h2>我的帖子</h2>
      <p>共 {{ total }} 条交流内容</p>
    </div>

    <div class="post-list">
      <div 
        v-for="post in postList" 
        :key="post.id"
        class="post-item"
        @click="goToDetail(post.id)"
      >
        <div class="post-cover">
          <img :src="post.po_cover" alt="封面图" />
        </div>
        <div class="post-content">
          <h3 class="post-title">{{ post.jiipo_title }}</h3>
          <div 
            class="post-body" 
            v-html="post.po_content"
          ></div>
          <div class="post-meta">
            <span class="username">{{ post.username }}</span>
            <span class="create-time">{{ post.cd }}</span>
          </div>
        </div>
      </div>

      <div v-if="postList.length == 0" class="empty-state">
        <img src="https://cdn-icons-png.flaticon.com/512/2291/2291946.png" alt="空状态" />
        <p>暂无发布的帖子</p>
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

const userInfo = globalStore.userInfo;

const postList = ref([]);
const total = ref(0);

const goToDetail = (id) => {
  router.push({ path: '/post/detail', query: { id } });
};

onMounted(async () => {
  const res = await request('/post/index', {
    userid: userInfo.id,
    po_status: 2 // 只查询正常状态的帖子
  }, 'get');
  
  postList.value = res.data;
  total.value = res.total;
});
</script>

<style scoped>
.user-post-page {
  padding: 24px;
  background-color: #f9fafb;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 32px;
}

.page-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 8px;
}

.page-header p {
  font-size: 16px;
  color: #6b7280;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.post-item {
  display: flex;
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.post-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.post-cover {
  width: 180px;
  flex-shrink: 0;
  height: 180px;
  overflow: hidden;
}

.post-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-content {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
}

.post-title {
  font-size: 20px;
  font-weight: 600;
  color: #111827;
  margin-bottom: 12px;
  line-height: 1.4;
}

.post-body {
  flex: 1;
  font-size: 15px;
  color: #4b5563;
  line-height: 1.6;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  text-overflow: ellipsis;
  margin-bottom: 16px;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #9ca3af;
  font-size: 14px;
}

.username {
  font-weight: 500;
}

.create-time {
  white-space: nowrap;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.empty-state img {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-state p {
  font-size: 18px;
  color: #6b7280;
}

@media (max-width: 768px) {
  .user-post-page {
    padding: 16px;
  }

  .post-item {
    flex-direction: column;
  }

  .post-cover {
    width: 100%;
    height: 200px;
  }

  .post-content {
    padding: 16px;
  }
}
</style>