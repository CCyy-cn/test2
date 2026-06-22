<template>
  <div class="history-container">
    <div class="header">
      <h2>我的浏览历史</h2>
      <p>最近浏览的绿化信息记录</p>
    </div>

    <div v-if="browseHistory.length == 0" class="empty-state">
      <img src="https://cdn-icons-png.flaticon.com/512/3135/3135715.png" alt="无记录" />
      <p>暂无浏览记录</p>
    </div>

    <div v-else class="history-list">
      <div
        v-for="item in browseHistory"
        :key="item.id"
        class="history-item"
        @click="goToDetail(item.bh_greeneryid)"
      >
        <div class="item-cover">
          <img :src="item.umngr_cover" :alt="item.smpgr_name" v-if="item.umngr_cover" />
          <div v-else class="cover-placeholder">
            <img src="https://cdn-icons-png.flaticon.com/512/2972/2972181.png" alt="默认图" />
          </div>
        </div>
        <div class="item-info">
          <h3 class="plant-name">{{ item.smpgr_name }}</h3>
          <p class="browse-time">浏览时间：{{ item.cd }}</p>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="total > 20" class="pagination">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="20"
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

const browseHistory = ref([]);
const total = ref(0);
const currentPage = ref(1);

const fetchHistory = async (page = 1) => {
  const res = await request('/browsehistory/index', {
    userid: userInfo.id,
    limit: 20,
    pg: page
  }, 'get');
  browseHistory.value = res.data;
  total.value = res.total;
};

const goToDetail = (greeneryId) => {
  router.push({ 
    path: '/greenery/detail', 
    query: { id: greeneryId.toString() } 
  });
};

const handlePageChange = (page) => {
  currentPage.value = page;
  fetchHistory(page);
};

onMounted(() => {
  fetchHistory();
});
</script>

<style scoped>
.history-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  background: #f9fafb;
  min-height: calc(100vh - 120px);
}

.header {
  text-align: center;
  margin-bottom: 32px;
}

.header h2 {
  font-size: 28px;
  color: #1a6d3b;
  font-weight: 700;
  margin-bottom: 8px;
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
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.empty-state img {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-state p {
  color: #9ca3af;
  font-size: 16px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.history-item {
  display: flex;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.history-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0,0,0,0.12);
}

.item-cover {
  width: 120px;
  min-width: 120px;
  height: 120px;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.item-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #e5e7eb;
}

.cover-placeholder img {
  width: 48px;
  height: 48px;
  opacity: 0.5;
}

.item-info {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.plant-name {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.browse-time {
  color: #6b7280;
  font-size: 14px;
  margin: 0;
}

.pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}

:deep(.el-pagination.is-background .el-pager li:not(.disabled).active) {
  background-color: #1a6d3b !important;
}

:deep(.el-pagination.is-background .el-pager li:not(.disabled):hover) {
  color: #1a6d3b;
}
</style>