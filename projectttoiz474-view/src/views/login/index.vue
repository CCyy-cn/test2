<template>
  <div class="login-container">
    <!-- 背景装饰元素 -->
    <div class="background-elements">
      <div class="leaf leaf-1"></div>
      <div class="leaf leaf-2"></div>
      <div class="leaf leaf-3"></div>
      <div class="tree-outline"></div>
    </div>
    
    <!-- 主容器 -->
    <div class="main-container">
      <!-- 左侧绿色植物装饰 -->
      <div class="left-decoration">
        <div class="plant-group">
          <div class="plant plant-1"></div>
          <div class="plant plant-2"></div>
          <div class="plant plant-3"></div>
        </div>
        <div class="water-wave"></div>
      </div>

      <!-- 登录/注册卡片 -->
      <div class="card-container">
        <div class="card-header">
          <h1 class="system-title">南通大学绿化管理系统设计与实现</h1>
        </div>

        <!-- 切换按钮 -->
        <div class="switch-tabs">
          <button 
            class="tab-btn" 
            :class="{ active: currentView == 'login' }"
            @click="currentView = 'login'"
          >
            用户登录
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: currentView == 'register' }"
            @click="currentView = 'register'"
          >
            绿化管理员注册
          </button>
        </div>

        <!-- 登录表单 -->
        <div v-if="currentView == 'login'" class="form-container">
          <div class="role-selector">
            <label class="role-label">选择角色：</label>
            <select v-model="selectedRole" class="role-select">
              <option v-for="role in roles" :key="role.roleId" :value="role.roleId">
                {{ role.roleName }}
              </option>
            </select>
          </div>

          <el-form :model="loginForm" class="login-form">
            <el-form-item>
              <el-input
                v-model="loginForm.phone"
                placeholder="请输入手机号"
                prefix-icon="el-icon-phone"
                size="large"
                clearable
              />
            </el-form-item>
            
            <el-form-item>
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="el-icon-lock"
                size="large"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="success" 
                size="large" 
                class="submit-btn"
                @click="login"
                :loading="loginLoading"
              >
                登录系统
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <!-- 注册表单 -->
        <div v-if="currentView == 'register'" class="form-container">
          <el-form :model="teacherForm" class="register-form">
            <el-form-item>
              <el-input
                v-model="teacherForm.qeagm_phone"
                placeholder="请输入手机号"
                prefix-icon="el-icon-phone"
                size="large"
                clearable
              />
            </el-form-item>
            
            <el-form-item>
              <el-input
                v-model="teacherForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="el-icon-lock"
                size="large"
                show-password
              />
            </el-form-item>

            <el-form-item>
              <el-input
                v-model="teacherForm.vfzgm_nick"
                placeholder="请输入姓名"
                prefix-icon="el-icon-user"
                size="large"
                clearable
              />
            </el-form-item>

            <el-form-item>
              <el-input
                v-model="teacherForm.gm_department"
                placeholder="请输入所属部门"
                prefix-icon="el-icon-office-building"
                size="large"
                clearable
              />
            </el-form-item>

            <el-form-item>
              <el-input
                v-model="teacherForm.gm_remark"
                type="textarea"
                :rows="3"
                placeholder="请输入备注信息"
                size="large"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button 
                type="primary" 
                size="large" 
                class="submit-btn"
                @click="doRegister"
                :loading="registerLoading"
              >
                立即注册
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <!-- 右侧装饰 -->
      <div class="right-decoration">
        <div class="eco-symbol"></div>
        <div class="growth-indicator"></div>
      </div>
    </div>

    <!-- 底部标语 -->
    <div class="footer-slogan">
      <p>守护绿色校园 · 共建美丽通大</p>
    </div>
  </div>
</template>

<script setup name="login">
// 固定代码开发人员不要删除
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { GlobalStore } from "@/stores";
import { AuthStore } from "@/stores/modules/auth.js";
import { getHomeUrl } from "@/utils/util.js"; // 获取登录后跳转的第一个菜单
import { request } from '@/http/index';
import { ElMessage, ElMessageBox } from 'element-plus'
import { initDynamicRouter } from "@/routers/modules/dynamicRouter";

const router = useRouter();
const globalStore = GlobalStore();
const authStore = AuthStore();

const currentView = ref('login'); // 'login' 或 'register'
const loginLoading = ref(false);
const registerLoading = ref(false);

const loginForm = reactive({ 
  phone: "", 
  password: "",
  role_id: 1 // 默认管理员角色
});

const teacherForm = reactive({
  gm_avatar: "",
  gm_department: "",
  gm_remark: "",
  vfzgm_nick: "",
  qeagm_phone: "",
  password: ""
});

const selectedRole = ref(1); // 默认选择管理员角色
const roles = [
  { roleName: "管理员", roleId: 1 },
  { roleName: "绿化管理员", roleId: 4 }
];

const login = async () => {
  if (!loginForm.phone || !loginForm.password) {
    ElMessage.warning('请填写完整的登录信息');
    return;
  }

  loginLoading.value = true;
  
  try {
    // 验证角色与账户匹配
    const response = await request('/signin', {
      phone: loginForm.phone,
      password: loginForm.password,
      role_id: selectedRole.value
    }, 'post');

    if (response.authToken) {
      globalStore.setToken(response.authToken);
      
      // 获取用户信息
      const userInfo = await globalStore.getWebSiteMsg();
      
      // 验证角色匹配
      if (userInfo.role_id != selectedRole.value) {
        ElMessage.error('所选角色与账户不匹配');
        return;
      }
      
      await initDynamicRouter();
      const userMenus = await authStore.authMenuList;
      const HOME_URL = getHomeUrl(userMenus);
      
      ElMessage.success('登录成功');
      router.push(HOME_URL);
    } else {
      ElMessage.error('登录失败，请检查用户名和密码');
    }
  } catch (error) {
    console.error('登录错误:', error);
    ElMessage.error('登录失败，请稍后重试');
  } finally {
    loginLoading.value = false;
  }
};

const checkPhoneDuplicate = async (phone, excludeId = null) => {
  try {
    const { data: userList } = await request('/user/index', { limit: 999 });
    
    if (!Array.isArray(userList)) {
      console.error('获取的用户列表不是数组格式');
      return false;
    }
    
    const isDuplicate = userList.some(user => {
      if (excludeId && user.id == excludeId) return false;
      return user.phone == phone;
    });
    
    return isDuplicate;
  } catch (error) {
    console.error('检查手机号重复时出错:', error);
    return false;
  }
};

const doRegister = async () => {
  if (!teacherForm.qeagm_phone || !teacherForm.password || !teacherForm.vfzgm_nick) {
    ElMessage.warning('请填写完整的信息');
    return;
  }

  registerLoading.value = true;

  try {
    // 检查手机号是否已存在
    const isDuplicate = await checkPhoneDuplicate(teacherForm.qeagm_phone);
    if (isDuplicate) {
      ElMessage.error('该手机号已被注册');
      return;
    }

    // 执行绿化管理员注册
    const registerData = {
      gm_avatar: teacherForm.gm_avatar || '',
      gm_department: teacherForm.gm_department,
      gm_remark: teacherForm.gm_remark,
      vfzgm_nick: teacherForm.vfzgm_nick,
      qeagm_phone: teacherForm.qeagm_phone,
      password: teacherForm.password
    };

    const response = await request('/greenerymanager/store', registerData, 'post');
    
    if (response) {
      ElMessage.success('注册成功！请前往登录');
      currentView.value = 'login'; // 自动切换到登录页面
      
      // 清空表单
      Object.keys(teacherForm).forEach(key => {
        teacherForm[key] = '';
      });
    } else {
      ElMessage.error('注册失败，请稍后重试');
    }
  } catch (error) {
    console.error('注册错误:', error);
    ElMessage.error('注册失败，请稍后重试');
  } finally {
    registerLoading.value = false;
  }
};
</script>

<style scoped lang="scss">
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #2e7d32 0%, #4caf50 30%, #8bc34a 70%, #cddc39 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;

  .background-elements {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;

    .leaf {
      position: absolute;
      background: rgba(255, 255, 255, 0.1);
      border-radius: 50% 0;
      transform: rotate(45deg);
      
      &.leaf-1 {
        width: 120px;
        height: 120px;
        top: 10%;
        left: 15%;
        animation: float 6s ease-in-out infinite;
      }
      
      &.leaf-2 {
        width: 80px;
        height: 80px;
        top: 60%;
        right: 20%;
        animation: float 8s ease-in-out infinite 2s;
      }
      
      &.leaf-3 {
        width: 100px;
        height: 100px;
        bottom: 20%;
        left: 25%;
        animation: float 7s ease-in-out infinite 1s;
      }
    }

    .tree-outline {
      position: absolute;
      width: 200px;
      height: 200px;
      border: 2px solid rgba(255, 255, 255, 0.1);
      border-radius: 50% 50% 0 50%;
      bottom: -50px;
      right: -50px;
      transform: rotate(-45deg);
    }
  }

  .main-container {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    position: relative;
    z-index: 1;

    .left-decoration {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: flex-end;
      padding-right: 40px;

      .plant-group {
        display: flex;
        flex-direction: column;
        gap: 20px;

        .plant {
          width: 60px;
          height: 80px;
          background: linear-gradient(to top, #2e7d32, #4caf50);
          border-radius: 50% 50% 20px 20px;
          
          &.plant-1 {
            transform: rotate(-10deg);
          }
          
          &.plant-2 {
            width: 80px;
            height: 100px;
            transform: rotate(5deg);
          }
          
          &.plant-3 {
            width: 70px;
            height: 90px;
            transform: rotate(-5deg);
          }
        }
      }

      .water-wave {
        width: 100px;
        height: 20px;
        background: linear-gradient(45deg, rgba(255, 255, 255, 0.2), transparent);
        border-radius: 50%;
        margin-top: 30px;
        animation: wave 3s ease-in-out infinite;
      }
    }

    .card-container {
      width: 420px;
      background: rgba(255, 255, 255, 0.95);
      border-radius: 20px;
      padding: 40px;
      box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
      backdrop-filter: blur(10px);
      border: 1px solid rgba(255, 255, 255, 0.3);

      .card-header {
        text-align: center;
        margin-bottom: 30px;

        .system-title {
          color: #2e7d32;
          font-size: 24px;
          font-weight: bold;
          margin: 0;
          line-height: 1.4;
          text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
        }
      }

      .switch-tabs {
        display: flex;
        background: #f5f5f5;
        border-radius: 25px;
        padding: 5px;
        margin-bottom: 30px;

        .tab-btn {
          flex: 1;
          padding: 12px 20px;
          border: none;
          border-radius: 20px;
          background: transparent;
          cursor: pointer;
          font-size: 14px;
          transition: all 0.3s ease;
          color: #666;

          &.active {
            background: linear-gradient(135deg, #2e7d32, #4caf50);
            color: white;
            box-shadow: 0 4px 15px rgba(46, 125, 50, 0.3);
          }
        }
      }

      .form-container {
        .role-selector {
          margin-bottom: 20px;
          display: flex;
          align-items: center;
          gap: 10px;

          .role-label {
            color: #333;
            font-weight: 500;
          }

          .role-select {
            flex: 1;
            padding: 10px 15px;
            border: 2px solid #e0e0e0;
            border-radius: 8px;
            font-size: 14px;
            outline: none;
            transition: border-color 0.3s ease;

            &:focus {
              border-color: #4caf50;
            }
          }
        }

        .login-form, .register-form {
          :deep(.el-form-item) {
            margin-bottom: 20px;

            .el-input__wrapper {
              border-radius: 10px;
              box-shadow: inset 0 1px 3px rgba(0, 0, 0, 0.1);
              
              &:hover {
                box-shadow: inset 0 1px 3px rgba(0, 0, 0, 0.15);
              }
            }
          }

          .submit-btn {
            width: 100%;
            height: 48px;
            border-radius: 12px;
            font-size: 16px;
            font-weight: 600;
            letter-spacing: 1px;
            transition: all 0.3s ease;
            
            &:hover {
              transform: translateY(-2px);
              box-shadow: 0 8px 25px rgba(76, 175, 80, 0.4);
            }
          }
        }
      }
    }

    .right-decoration {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: flex-start;
      padding-left: 40px;

      .eco-symbol {
        width: 80px;
        height: 80px;
        background: radial-gradient(circle, #4caf50, #2e7d32);
        border-radius: 50%;
        position: relative;
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        font-size: 24px;
        font-weight: bold;
        
        &::before {
          content: '🌱';
          font-size: 32px;
        }
      }

      .growth-indicator {
        width: 4px;
        height: 100px;
        background: linear-gradient(to bottom, #4caf50, #2e7d32, transparent);
        margin-top: 20px;
        border-radius: 2px;
      }
    }
  }

  .footer-slogan {
    text-align: center;
    padding: 20px;
    color: rgba(255, 255, 255, 0.9);
    font-size: 16px;
    font-weight: 500;
    background: rgba(0, 0, 0, 0.1);
    backdrop-filter: blur(5px);
  }
}

@keyframes float {
  0%, 100% { transform: translateY(0px) rotate(45deg); }
  50% { transform: translateY(-20px) rotate(45deg); }
}

@keyframes wave {
  0%, 100% { transform: scaleX(1); }
  50% { transform: scaleX(1.1); }
}

@media (max-width: 768px) {
  .main-container {
    flex-direction: column;
    
    .left-decoration, .right-decoration {
      display: none;
    }
    
    .card-container {
      width: 100%;
      max-width: 420px;
      margin: 0 auto;
    }
  }
}
</style>