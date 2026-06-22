<template>
  <div class="user-center-container">
    <div class="header">
      <div class="avatar-section">
        <img 
          v-if="userInfo.avatar" 
          :src="userInfo.avatar" 
          alt="用户头像" 
          class="avatar"
        />
        <div v-else class="avatar-placeholder">
          {{ userInfo.user_name || 'U' }}
        </div>
        <h2 class="user-name">{{ userInfo.user_name || '未命名用户' }}</h2>
      </div>
    </div>

    <div class="grid-container">
      <div 
        class="grid-item" 
        @click="goToCollect"
      >
        <div class="icon-wrapper">
          <img 
            src="https://cdn-icons-png.flaticon.com/512/2437/2437380.png" 
            alt="我的收藏"
            class="grid-icon"
          />
        </div>
        <span class="grid-text">我的收藏</span>
      </div>

      <div 
        class="grid-item" 
        @click="goToHistory"
      >
        <div class="icon-wrapper">
          <img 
            src="https://cdn-icons-png.flaticon.com/512/3096/3096622.png" 
            alt="浏览历史"
            class="grid-icon"
          />
        </div>
        <span class="grid-text">浏览历史</span>
      </div>

      <div 
        class="grid-item" 
        @click="goToPost"
      >
        <div class="icon-wrapper">
          <img 
            src="https://cdn-icons-png.flaticon.com/512/3405/3405280.png" 
            alt="我的帖子"
            class="grid-icon"
          />
        </div>
        <span class="grid-text">我的帖子</span>
      </div>

      <div 
        class="grid-item" 
        @click="goToNotice"
      >
        <div class="icon-wrapper">
          <img 
            src="https://cdn-icons-png.flaticon.com/512/1054/1054858.png" 
            alt="通知公告"
            class="grid-icon"
          />
        </div>
        <span class="grid-text">通知公告</span>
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

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

const goToCollect = () => {
  router.push({ path: '/user/collect', query: undefined });
};

const goToHistory = () => {
  router.push({ path: '/user/history', query: undefined });
};

const goToPost = () => {
  router.push({ path: '/user/post', query: undefined });
};

const goToNotice = () => {
  router.push({ path: '/notice/index', query: undefined });
};

onMounted(async () => {
  // 页面为导航页，无需请求数据
});
</script>

<style scoped>
.user-center-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #e0f7e0 0%, #c8e6c9 100%);
  padding: 20px;
  box-sizing: border-box;
}

.header {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 40px;
  padding-top: 30px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.avatar-placeholder {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4caf50, #8bc34a);
  display: flex;
  justify-content: center;
  align-items: center;
  color: white;
  font-size: 32px;
  font-weight: bold;
  border: 3px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.user-name {
  margin-top: 16px;
  font-size: 22px;
  font-weight: 600;
  color: #2e7d32;
  text-align: center;
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  max-width: 600px;
  margin: 0 auto;
}

.grid-item {
  background: white;
  border-radius: 20px;
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.grid-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.15);
  background: #f1f8e9;
}

.grid-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #4caf50, #8bc34a);
}

.icon-wrapper {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}

.grid-icon {
  width: 48px;
  height: 48px;
  object-fit: contain;
}

.grid-text {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  text-align: center;
}

@media (max-width: 480px) {
  .grid-container {
    gap: 16px;
  }
  
  .grid-item {
    padding: 20px 12px;
  }
  
  .icon-wrapper {
    width: 56px;
    height: 56px;
  }
  
  .grid-icon {
    width: 40px;
    height: 40px;
  }
  
  .grid-text {
    font-size: 14px;
  }
}
</style>