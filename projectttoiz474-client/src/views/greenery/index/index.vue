<template>
  <div class="greenery-index-container">
    <!-- 筛选区域 -->
    <div class="filter-section">
      <div class="filter-item">
        <label>绿化分类：</label>
        <select v-model="filters.gr_categoryid" @change="fetchGreeneryList">
          <option value="">全部分类</option>
          <option
            v-for="category in greeneryCategories"
            :key="category.id"
            :value="category.id"
          >
            {{ category.vnzgc_name }}
          </option>
        </select>
      </div>
      <div class="filter-item">
        <label>绿化区域：</label>
        <select v-model="filters.gr_areaid" @change="fetchGreeneryList">
          <option value="">全部区域</option>
          <option
            v-for="area in greeneryAreas"
            :key="area.id"
            :value="area.id"
          >
            {{ area.ga_name }}
          </option>
        </select>
      </div>
      <div class="search-box">
        <input
          type="text"
          v-model="filters.smpgr_name"
          placeholder="请输入植物名称搜索..."
          @input="debouncedSearch"
        />
      </div>
    </div>

    <!-- 绿化列表 -->
    <div class="greenery-grid">
      <div
        v-for="item in greeneryList"
        :key="item.id"
        class="greenery-card"
        @click="goToDetail(item.id)"
      >
        <div class="card-image">
          <img
            :src="item.umngr_cover || 'https://cdn-icons-png.flaticon.com/512/3096/3096673.png'"
            alt="绿化图片"
          />
        </div>
        <div class="card-content">
          <h3 class="plant-name">{{ item.smpgr_name }}</h3>
          <p class="category">分类：{{ item.vnzgc_name }}</p>
          <p class="area">区域：{{ item.ga_name }}</p>
          <p class="description">{{ item.gr_characteristic }}</p>
        </div>
      </div>
    </div>

    <!-- 无数据提示 -->
    <div v-if="greeneryList.length == 0" class="no-data">
      暂无绿化信息
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  reactive,
  onMounted,
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo

// 筛选条件
const filters = reactive({
  gr_categoryid: '',
  gr_areaid: '',
  smpgr_name: '',
  gr_status: 2 // 只查询正常状态的数据
});

// 数据列表
const greeneryList = ref([]);
const greeneryCategories = ref([]);
const greeneryAreas = ref([]);

// 跳转详情页
const goToDetail = (id) => {
  router.push({ path: '/greenery/detail', query: { id } });
};

// 获取绿化分类
const fetchGreeneryCategories = async () => {
  const res = await request('/greenerycategory/index', {
    limit: 999
  }, 'get');
  greeneryCategories.value = res.data;
};

// 获取绿化区域
const fetchGreeneryAreas = async () => {
  const res = await request('/greeneryarea/index', {
    limit: 999
  }, 'get');
  greeneryAreas.value = res.data;
};

// 获取绿化列表
const fetchGreeneryList = async () => {
  const res = await request('/greenery/index', {
    ...filters
  }, 'get');
  greeneryList.value = res.data;
};

// 防抖搜索
let searchTimer = null;
const debouncedSearch = () => {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    fetchGreeneryList();
  }, 300);
};

onMounted(async () => {
  await Promise.all([
    fetchGreeneryCategories(),
    fetchGreeneryAreas()
  ]);
  fetchGreeneryList();
});
</script>

<style scoped>
.greenery-index-container {
  padding: 24px;
  background-color: #f8fafc;
  min-height: 100vh;
}

.filter-section {
  display: flex;
  gap: 24px;
  margin-bottom: 32px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  align-items: center;
  flex-wrap: wrap;
}

.filter-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-item label {
  font-weight: 600;
  color: #1e4d2b;
  white-space: nowrap;
}

.filter-item select {
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: white;
  font-size: 14px;
  min-width: 140px;
  color: #334155;
  cursor: pointer;
}

.search-box {
  flex: 1;
  min-width: 240px;
}

.search-box input {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}

.search-box input:focus {
  border-color: #22c55e;
}

.greenery-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.greenery-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.greenery-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.card-image {
  height: 160px;
  overflow: hidden;
  background-color: #f1f5f9;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.greenery-card:hover .card-image img {
  transform: scale(1.05);
}

.card-content {
  padding: 16px;
}

.plant-name {
  font-size: 18px;
  font-weight: 700;
  color: #1e4d2b;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.category,
.area {
  font-size: 14px;
  color: #475569;
  margin: 4px 0;
}

.description {
  font-size: 14px;
  color: #64748b;
  margin-top: 12px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.no-data {
  text-align: center;
  padding: 40px;
  color: #94a3b8;
  font-size: 16px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .greenery-index-container {
    padding: 16px;
  }

  .filter-section {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }

  .filter-item {
    flex-wrap: wrap;
  }

  .greenery-grid {
    grid-template-columns: 1fr;
  }
}
</style>
