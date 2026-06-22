<template>
  <div class="collect-page">
    <div class="header">
      <h1>我的收藏</h1>
      <p>您收藏的绿化植物信息</p>
    </div>

    <div v-if="greeneryList.length == 0" class="empty-state">
      <img src="https://cdn-icons-png.flaticon.com/512/2537/2537687.png" alt="empty" />
      <p>暂无收藏</p>
    </div>

    <div v-else class="grid-container">
      <div
        v-for="item in greeneryList"
        :key="item.id"
        class="card"
        @click="goToDetail(item.id)"
      >
        <div class="card-image">
          <img
            :src="item.umngr_cover || 'https://cdn-icons-png.flaticon.com/512/3067/3067903.png'"
            alt="绿化图片"
            onerror="this.src='https://cdn-icons-png.flaticon.com/512/3067/3067903.png'"
          />
        </div>
        <div class="card-content">
          <h3 class="title">{{ item.smpgr_name }}</h3>
          <div class="meta">
            <span class="category">{{ item.vnzgc_name }}</span>
            <span class="area">{{ item.ga_name }}</span>
          </div>
          <p class="description">{{ item.gr_characteristic }}</p>
          <div class="footer">
            <span class="difficulty">养护难度：{{ getDifficultyText(item.gr_difficulty) }}</span>
            <span class="status">{{ getStatusText(item.gr_status) }}</span>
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

const userInfo = globalStore.userInfo;

const greeneryList = ref([]);

const goToDetail = (id) => {
  router.push({ path: '/greenery/detail', query: { id } });
};

const getDifficultyText = (level) => {
  const map = { 2: '低', 3: '中', 4: '高' };
  return map[level] || '未知';
};

const getStatusText = (status) => {
  const map = { 2: '正常', 3: '维护中', 4: '已移除' };
  return map[status] || '未知';
};

onMounted(async () => {
  // 获取用户收藏的绿化ID列表
  const collectRes = await request('/greenerycollect/index', {
    userid: userInfo.id
  }, 'get');
  
  const collectData = collectRes.data;
  
  if (collectData.length == 0) {
    greeneryList.value = [];
    return;
  }
  
  // 提取绿化ID
  const greeneryIds = collectData.map(item => item.gcl_greeneryid).join(',');
  
  // 批量获取绿化详情（只查询状态为“正常”的）
  const greeneryRes = await request('/greenery/index', {
    id: greeneryIds,
    gr_status: 2
  }, 'get');
  
  greeneryList.value = greeneryRes.data;
});
</script>

<style scoped>
.collect-page {
  padding: 24px;
  background-color: #f9fafb;
  min-height: calc(100vh - 120px);
}

.header {
  text-align: center;
  margin-bottom: 32px;
}

.header h1 {
  font-size: 28px;
  color: #1a56db;
  margin-bottom: 8px;
  font-weight: 700;
}

.header p {
  color: #6b7280;
  font-size: 16px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.empty-state img {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-state p {
  font-size: 18px;
  color: #9ca3af;
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
}

.card-image {
  height: 180px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.card:hover .card-image img {
  transform: scale(1.05);
}

.card-content {
  padding: 16px;
}

.title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 10px 0;
  line-height: 1.4;
}

.meta {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.category,
.area {
  background-color: #e0f2fe;
  color: #0ea5e9;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.description {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 12px;
}

.footer {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #6b7280;
}

.difficulty,
.status {
  background-color: #f3f4f6;
  padding: 4px 8px;
  border-radius: 4px;
}
</style>