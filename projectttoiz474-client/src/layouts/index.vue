<template>
  <div class="layout-container">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <!-- Logo 区域 -->
      <div class="logo">
        <span class="logo-text">南通大学绿化管理</span>
        <!-- 抽象叶形负空间图标 -->
        <svg class="leaf-icon" viewBox="0 0 24 24" width="16" height="16">
          <path
            d="M8 18c-2.21 0-4-1.79-4-4s1.79-4 4-4 4 1.79 4 4-1.79 4-4 4zm0-6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z"
            fill="currentColor"
          />
          <path
            d="M16 6c2.21 0 4 1.79 4 4s-1.79 4-4 4-4-1.79-4-4 1.79-4 4-4zm0 6c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2z"
            fill="currentColor"
          />
        </svg>
      </div>

      <!-- 主菜单 -->
      <nav class="main-nav">
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/index/index' }"
          @click="go('/index/index')"
        >
          首页
        </a>
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/map/browse' }"
          @click="go('/map/browse')"
        >
          地图浏览
        </a>
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/greenery/index' }"
          @click="go('/greenery/index')"
        >
          绿化查询
        </a>
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/news/index' }"
          @click="go('/news/index')"
        >
          平台资讯
        </a>
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/post/index' }"
          @click="go('/post/index')"
        >
          交流讨论
        </a>
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/feedback/index' }"
          @click="go('/feedback/index')"
        >
          留言反馈
        </a>
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/user/index' }"
          @click="go('/user/index')"
        >
          个人中心
        </a>
        <a
          href="javascript:void(0)"
          class="nav-item"
          :class="{ active: currentPath == '/notice/index' }"
          @click="go('/notice/index')"
        >
          通知公告列表
        </a>
      </nav>

      <!-- 用户下拉菜单 -->
      <div class="user-dropdown">
        <el-dropdown trigger="click" @command="handleCommand">
          <div class="user-trigger">
            <img v-if="userInfo.avatar" :src="userInfo.avatar" class="avatar" />
            <span v-else class="avatar-placeholder">👤</span>
            <span class="username">{{ userInfo.user_name }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="/user/index">
                <i class="fas fa-user"></i>
                <span>个人中心</span>
              </el-dropdown-item>
              <el-dropdown-item command="/user/collect">
                <i class="fas fa-star"></i>
                <span>我的收藏</span>
              </el-dropdown-item>
              <el-dropdown-item command="/user/history">
                <i class="fas fa-clock"></i>
                <span>浏览历史</span>
              </el-dropdown-item>
              <el-dropdown-item command="/user/post">
                <i class="fas fa-edit"></i>
                <span>我的帖子</span>
              </el-dropdown-item>
              <el-dropdown-item command="/user/edit">
                <i class="fas fa-cog"></i>
                <span>个人信息</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <i class="fas fa-sign-out-alt"></i>
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <!-- 主内容区 -->
    <Main />
  </div>
</template>

<script setup lang="ts">
import { GlobalStore } from "@/stores";
import { useRouter } from "vue-router";
import { LOGIN_URL } from "@/config/config";
import { computed } from "vue";

import Main from "@/layouts/components/Main/index.vue";

const globalStore = GlobalStore();
const router = useRouter();
const userInfo = globalStore.userInfo;

const go = (url) => {
  router.push({ path: url });
};

const logout = () => {
  router.replace(LOGIN_URL);
  globalStore.setToken("");
  globalStore.userInfo = {};
};

// 获取当前路径用于激活状态判断
const currentPath = computed(() => router.currentRoute.value.path);

// 处理下拉菜单命令
const handleCommand = (command) => {
  if (command == "logout") {
    logout();
  } else {
    go(command);
  }
};
</script>

<style scoped>
/* 整体布局容器 */
.layout-container {
  min-width: 1200px;
  background-color: #f8f9f5;
}

/* 顶部导航栏 */
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background-color: #e8f0e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  box-sizing: border-box;
  z-index: 1000;
  /* 添加叶脉背景纹理 - 极低透明度 */
  background-image: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cpath d='M20,50 Q30,30 40,50 T60,50 T80,50' stroke='%234a7c59' stroke-width='0.5' fill='none' opacity='0.03'/%3E%3C/svg%3E");
  background-size: 200px 200px;
  /* 视差缓动效果 */
  transition: background-position 0.5s ease-out;
}

.navbar:hover {
  background-position: 5px 5px;
}

/* Logo 样式 */
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-text {
  font-family: "Source Han Sans CN", "Microsoft YaHei", sans-serif;
  font-size: 20px;
  font-weight: 500;
  color: #2d3724;
  letter-spacing: 0.5px;
  line-height: 1;
}

.leaf-icon {
  color: #2d3724;
  flex-shrink: 0;
}

/* 主导航菜单 */
.main-nav {
  display: flex;
  gap: 32px;
}

.nav-item {
  position: relative;
  font-size: 15px;
  color: #2d3724;
  text-decoration: none;
  letter-spacing: 0.8px;
  padding: 8px 0;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

/* 默认悬停效果 */
.nav-item:hover {
  color: #4a7c59;
}

.nav-item:hover::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #6b9e78;
  animation: slideIn 0.3s forwards;
}

/* 激活状态 */
.nav-item.active {
  font-weight: 600;
  color: #2d3724;
  background-color: rgba(107, 158, 120, 0.08);
}

.nav-item.active::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background-color: #4a7c59;
}

/* 点击反馈动画 */
.nav-item:active {
  transform: scale(0.98);
  opacity: 0.9;
  transition: all 0.1s ease-in-out;
}

/* 用户下拉菜单触发器 */
.user-dropdown {
  display: flex;
  align-items: center;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.user-trigger:hover {
  background-color: rgba(107, 158, 120, 0.12);
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 1px solid #d0d8c8;
}

.avatar-placeholder {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background-color: #e8f0e6;
  color: #6b9e78;
  font-size: 16px;
}

.username {
  color: #2d3724;
  font-size: 14px;
  font-weight: 500;
}

/* 自定义Element Plus下拉菜单样式 */
:deep(.el-dropdown-menu) {
  background-color: #ffffff;
  border: none;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(45, 55, 36, 0.12);
  min-width: 220px;
  padding: 8px 0;
  animation: dropdownSlide 0.25s cubic-bezier(0.25, 0.46, 0.45, 0.94) forwards;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 48px;
  padding: 0 16px;
  font-size: 14px;
  color: #2d3724;
  background-color: transparent;
  transition: all 0.15s ease;
}

:deep(.el-dropdown-menu__item i) {
  color: #6b9e78;
  font-size: 16px;
  width: 16px;
  text-align: center;
}

:deep(.el-dropdown-menu__item:hover) {
  background-color: rgba(107, 158, 120, 0.06);
  color: #4a7c59;
}

:deep(.el-dropdown-menu__item:hover i) {
  color: #4a7c59;
}

/* 分隔线样式 */
:deep(.el-dropdown-menu__item--divided) {
  border-top: 1px solid #d0d8c8;
  margin-top: 4px;
  padding-top: 4px;
}

/* 点击反馈效果 */
:deep(.el-dropdown-menu__item:active) {
  transform: translateY(1px);
  background-color: rgba(107, 158, 120, 0.1);
  transition: all 0.15s ease;
}

/* 动画定义 */
@keyframes slideIn {
  from {
    transform: scaleX(0);
    transform-origin: left;
  }
  to {
    transform: scaleX(1);
  }
}

@keyframes dropdownSlide {
  from {
    opacity: 0;
    transform: translateY(-5px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 呼吸脉冲动画 - 用于首次访问时的激活项提示 */
@keyframes breathePulse {
  0% {
    box-shadow: inset 0 -3px 0 #6b9e78;
  }
  50% {
    box-shadow: inset 0 -3px 0 #4a7c59;
  }
  100% {
    box-shadow: inset 0 -3px 0 #6b9e78;
  }
}

/* 智能菜单聚焦引导 - 可通过JS添加pulse类实现，此处预留样式 */
.nav-item.pulse::after {
  animation: breathePulse 1.2s ease-in-out;
}
</style>