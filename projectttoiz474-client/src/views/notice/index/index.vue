<template>
  <div class="notice-container">
    <div class="header">
      <h1>通知公告</h1>
      <p class="subtitle">及时了解校园最新动态</p>
    </div>

    <div class="notice-list">
      <div 
        v-for="item in noticeList" 
        :key="item.id"
        class="notice-item"
        @click="goToDetail(item.id)"
      >
        <div class="content">
          <h3 class="title">{{ item.no_title }}</h3>
          <p class="date">{{ item.cd }}</p>
        </div>
        <div class="arrow">
          <img src="https://cdn-icons-png.flaticon.com/512/271/271228.png" alt="arrow" />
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

const noticeList = ref([]);

const goToDetail = (id) => {
  router.push({ path: '/notice/detail', query: { id } });
};

onMounted(async () => {
  const res = await request('/notice/index', {
    no_status: 3  // 只查询已发布的公告
  }, 'get');
  noticeList.value = res.data;
});
</script>

<style scoped>
.notice-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 30px 20px;
  background: #f9fafb;
  min-height: calc(100vh - 120px);
}

.header {
  text-align: center;
  margin-bottom: 40px;
}

.header h1 {
  font-size: 32px;
  color: #1a202c;
  font-weight: 700;
  margin-bottom: 10px;
}

.subtitle {
  color: #64748b;
  font-size: 16px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.notice-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #e2e8f0;
}

.notice-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

.content {
  flex: 1;
  overflow: hidden;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.date {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.arrow {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0.7;
  transition: opacity 0.3s ease;
}

.notice-item:hover .arrow {
  opacity: 1;
}

.arrow img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}
</style>