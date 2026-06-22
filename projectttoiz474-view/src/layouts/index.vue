<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
      <div class="logo-container">
        <h1 v-if="!isCollapse" class="logo-title">南通大学绿化管理系统</h1>
        <div v-else class="logo-icon">绿</div>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        class="menu-list"
        @select="handleMenuSelect"
      >
        <template v-for="item in menuList" :key="item.id">
          <el-sub-menu v-if="item.children && item.children.length > 0" :index="item.path || item.url || item.id.toString()">
            <template #title>
              <span>{{ item.name }}</span>
            </template>
            <template v-for="subItem in item.children" :key="subItem.id">
              <el-sub-menu v-if="subItem.children && subItem.children.length > 0" :index="subItem.path || subItem.url || subItem.id.toString()">
                <template #title>
                  <span>{{ subItem.name }}</span>
                </template>
                <el-menu-item
                  v-for="childItem in subItem.children"
                  :key="childItem.id"
                  :index="childItem.path || childItem.url"
                >
                  {{ childItem.name }}
                </el-menu-item>
              </el-sub-menu>
              <el-menu-item v-else :index="subItem.path || subItem.url">
                {{ subItem.name }}
              </el-menu-item>
            </template>
          </el-sub-menu>
          <el-menu-item v-else :index="item.path || item.url">
            {{ item.name }}
          </el-menu-item>
        </template>
      </el-menu>
      
      <div class="toggle-btn" @click="toggleCollapse">
        <i :class="isCollapse ? 'el-icon-d-arrow-right' : 'el-icon-d-arrow-left'"></i>
      </div>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <div class="user-info">
            <el-dropdown @command="handleUserCommand">
              <div class="user-avatar">
                <img :src="userInfo.avatar" alt="" class="avatar-img" />
                <span class="user-name">{{ userInfo.user_name }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </el-header>
      
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { GlobalStore } from "@/stores";
import { AuthStore } from "@/stores/modules/auth";

const route = useRoute();
const router = useRouter();
const authStore = AuthStore();
const globalStore = GlobalStore();

// 折叠状态
const isCollapse = ref(false);

const activeMenu = computed(() => route.path);

// 跳转个人信息
const toEdit = () => {
  router.push('/user/edit')
}

// 退出登录
const logout = () => {
  globalStore.setToken("");
  localStorage.removeItem("menuData");
  globalStore.userInfo = {}
  router.replace('/login');
};

/**
 * 用户信息格式
 {
    user_name:'用户名',
    avatar:'头像'
 }
 **/
const userInfo = computed(() => globalStore.userInfo);

/**
 * menuList 示例返回数据格式
 * {
    "id": 4,
    "name": "用户中心",
    "perName": "用户中心",
    "perUrl": "",
    "url": "",
    "path": "",
    "children": [
        {
            "id": 5,
            "name": "用户管理",
            "perName": "用户管理",
            "perUrl": "/user/usermanage",
            "url": "/user/usermanage",
            "path": "/user/usermanage",
            "children": [],
            "component": "/user/usermanage",
            "meta": {
                "title": "用户管理",
            }
        },
    ],
    "component": "/4",
    "meta": {
        "title": "用户中心",
    }
}
*/ 
const menuList = computed(() => authStore.showMenuListGet); // 菜单数据，格式如上，直接使用

// 切换折叠状态
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value;
};

// 处理菜单选择
const handleMenuSelect = (index) => {
  if (index.startsWith('/') && index != route.path) {
    router.push(index);
  }
};

// 处理用户命令
const handleUserCommand = (command) => {
  if (command == 'profile') {
    toEdit();
  } else if (command == 'logout') {
    logout();
  }
};
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
  
  .sidebar {
    background: #1E4A3D;
    transition: all 0.3s ease;
    overflow-x: hidden;
    position: relative;
    
    .logo-container {
      display: flex;
      align-items: center;
      padding: 20px 16px;
      border-bottom: 1px solid rgba(255, 255, 255, 0.1);
      
      .logo-title {
        color: white;
        font-size: 16px;
        font-weight: 500;
        margin: 0;
        white-space: nowrap;
      }
      
      .logo-icon {
        width: 32px;
        height: 32px;
        background: #D97706;
        border-radius: 4px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        font-size: 14px;
      }
    }
    
    .menu-list {
      border-right: none;
      background: transparent;
      
      :deep(.el-menu-item),
      :deep(.el-sub-menu__title) {
        color: rgba(255, 255, 255, 0.8);
        height: 48px;
        line-height: 48px;
        
        &:hover {
          background-color: rgba(255, 255, 255, 0.1);
          color: white;
        }
      }
      
      :deep(.el-menu-item.is-active) {
        background-color: #D97706 !important;
        color: white !important;
        border-radius: 4px;
        margin: 4px 8px;
      }
      
      :deep(.el-sub-menu.is-active) {
        > .el-sub-menu__title {
          color: white;
        }
      }
    }
    
    .toggle-btn {
      position: absolute;
      bottom: 16px;
      left: 50%;
      transform: translateX(-50%);
      width: 32px;
      height: 32px;
      background: #D97706;
      border-radius: 4px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        background: #c26a0a;
      }
    }
  }
  
  .header {
    background: #F5F0E8;
    padding: 0;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    border-bottom: 1px solid #e5e5e5;
    
    .header-content {
      display: flex;
      align-items: center;
      justify-content: flex-end;
      height: 100%;
      padding: 0 20px;
      
      .user-info {
        .user-avatar {
          display: flex;
          align-items: center;
          cursor: pointer;
          
          .avatar-img {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            margin-right: 10px;
            object-fit: cover;
          }
          
          .user-name {
            color: #333;
            font-size: 14px;
          }
        }
      }
    }
  }
  
  .main-content {
    background: #f8fafc;
    padding: 20px;
  }
}

:deep(.el-sub-menu) {
  .el-menu {
    background: rgba(30, 74, 61, 0.2);
    
    .el-menu-item {
      background: transparent;
      margin: 0 8px;
      border-radius: 4px;
      
      &:hover {
        background-color: rgba(255, 255, 255, 0.1);
      }
    }
  }
}
</style>