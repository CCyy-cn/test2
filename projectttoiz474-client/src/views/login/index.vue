<template>
  <div class="login-container">
    <!-- 左侧展示区 -->
    <div class="left-panel">
      <div class="title-container">
        <h1 class="main-title">南通大学绿化管理系统设计与实现</h1>
        <div class="leaf-vein-decoration"></div>
      </div>
      <!-- 背景装饰元素 -->
      <div class="background-decorations">
        <div class="tree-silhouette top-left"></div>
        <div class="tree-silhouette bottom-right"></div>
        <div class="leaf-particle" v-for="(particle, index) in leafParticles" :key="index" 
             :style="{ 
               left: particle.x + '%', 
               top: particle.y + '%',
               animationDelay: particle.delay + 's',
               opacity: particle.opacity
             }">
        </div>
      </div>
    </div>

    <!-- 右侧功能区 -->
    <div class="right-panel">
      <div class="form-card glass-effect">
        <!-- 登录注册切换标签 -->
        <div class="tab-container">
          <div class="tab-slider" :class="{ 'slide-to-register': isRegisterMode }"></div>
          <button 
            class="tab-button" 
            :class="{ active: !isRegisterMode }"
            @click="switchToLogin"
          >
            登录
          </button>
          <button 
            class="tab-button" 
            :class="{ active: isRegisterMode }"
            @click="switchToRegister"
          >
            注册
          </button>
        </div>

        <!-- 生态能量进度条 -->
        <div class="eco-energy-bar" v-if="isRegisterMode">
          <div class="eco-energy-fill" :style="{ width: ecoEnergy + '%' }"></div>
        </div>

        <!-- 登录表单 -->
        <div class="form-content" v-show="!isRegisterMode">
          <div class="input-group">
            <div class="input-wrapper">
              <i class="icon user-icon"></i>
              <input
                v-model="loginForm.phone"
                type="text"
                placeholder="请输入手机号"
                :class="{ 'error': loginError.phone, 'success': loginSuccess.phone }"
              />
              <i class="validation-icon success-icon" v-if="loginSuccess.phone">✓</i>
              <i class="validation-icon error-icon" v-if="loginError.phone">✕</i>
            </div>
            <span class="error-message" v-if="loginError.phone">{{ loginError.phone }}</span>
          </div>

          <div class="input-group">
            <div class="input-wrapper">
              <i class="icon lock-icon"></i>
              <input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                :class="{ 'error': loginError.password, 'success': loginSuccess.password }"
              />
              <i class="validation-icon success-icon" v-if="loginSuccess.password">✓</i>
              <i class="validation-icon error-icon" v-if="loginError.password">✕</i>
            </div>
            <span class="error-message" v-if="loginError.password">{{ loginError.password }}</span>
          </div>

          <button 
            class="submit-button" 
            @click="handleLogin"
            :disabled="isSubmitting"
          >
            <span v-if="!isSubmitting">登录</span>
            <span v-else>验证中...</span>
            <div v-if="isSubmitting" class="loading-spinner"></div>
          </button>
        </div>

        <!-- 注册表单 -->
        <div class="form-content" v-show="isRegisterMode">
          <div class="input-group">
            <div class="input-wrapper">
              <i class="icon user-icon"></i>
              <input
                v-model="registerForm.user_name"
                type="text"
                placeholder="请输入用户名"
                @blur="validateField('user_name')"
                :class="{ 'error': registerError.user_name, 'success': registerSuccess.user_name }"
              />
              <i class="validation-icon success-icon" v-if="registerSuccess.user_name">✓</i>
              <i class="validation-icon error-icon" v-if="registerError.user_name">✕</i>
            </div>
            <span class="error-message" v-if="registerError.user_name">{{ registerError.user_name }}</span>
          </div>

          <div class="input-group">
            <div class="input-wrapper">
              <i class="icon phone-icon"></i>
              <input
                v-model="registerForm.phone"
                type="text"
                placeholder="请输入手机号"
                @blur="validateField('phone')"
                :class="{ 'error': registerError.phone, 'success': registerSuccess.phone }"
              />
              <i class="validation-icon success-icon" v-if="registerSuccess.phone">✓</i>
              <i class="validation-icon error-icon" v-if="registerError.phone">✕</i>
            </div>
            <span class="error-message" v-if="registerError.phone">{{ registerError.phone }}</span>
          </div>

          <div class="input-group">
            <div class="input-wrapper">
              <i class="icon email-icon"></i>
              <input
                v-model="registerForm.email"
                type="email"
                placeholder="请输入邮箱"
                @blur="validateField('email')"
                :class="{ 'error': registerError.email, 'success': registerSuccess.email }"
              />
              <i class="validation-icon success-icon" v-if="registerSuccess.email">✓</i>
              <i class="validation-icon error-icon" v-if="registerError.email">✕</i>
            </div>
            <span class="error-message" v-if="registerError.email">{{ registerError.email }}</span>
          </div>

          <!-- 性别选择器 -->
          <div class="input-group gender-selector">
            <label class="gender-label">性别</label>
            <div class="gender-switch" :class="{ 'female-selected': registerForm.sex == 0 }">
              <span class="gender-option male" @click="registerForm.sex = 1">男</span>
              <span class="gender-option female" @click="registerForm.sex = 0">女</span>
              <div class="gender-slider" :class="{ 'slide-to-female': registerForm.sex == 0 }"></div>
            </div>
          </div>

          <div class="input-group">
            <div class="input-wrapper">
              <i class="icon lock-icon"></i>
              <input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入密码"
                @blur="validateField('password')"
                :class="{ 'error': registerError.password, 'success': registerSuccess.password }"
              />
              <i class="validation-icon success-icon" v-if="registerSuccess.password">✓</i>
              <i class="validation-icon error-icon" v-if="registerError.password">✕</i>
            </div>
            <span class="error-message" v-if="registerError.password">{{ registerError.password }}</span>
          </div>

          <div class="input-group">
            <div class="input-wrapper">
              <i class="icon lock-icon"></i>
              <input
                v-model="registerForm.comfirmpassword"
                type="password"
                placeholder="请确认密码"
                @blur="validateField('comfirmpassword')"
                :class="{ 'error': registerError.comfirmpassword, 'success': registerSuccess.comfirmpassword }"
              />
              <i class="validation-icon success-icon" v-if="registerSuccess.comfirmpassword">✓</i>
              <i class="validation-icon error-icon" v-if="registerError.comfirmpassword">✕</i>
            </div>
            <span class="error-message" v-if="registerError.comfirmpassword">{{ registerError.comfirmpassword }}</span>
          </div>

          <button 
            class="submit-button" 
            @click="handleRegister"
            :disabled="isSubmitting || ecoEnergy < 100"
          >
            <span v-if="!isSubmitting">注册</span>
            <span v-else>验证中...</span>
            <div v-if="isSubmitting" class="loading-spinner"></div>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="login">
import { ref, reactive, onMounted, watch } from "vue";
import { useRouter } from "vue-router";
import { GlobalStore } from "@/stores";
import { request } from '@/http/index';
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter();
const globalStore = GlobalStore();

const isRegisterMode = ref(false);
const isSubmitting = ref(false);

const loginForm = reactive({ phone: "", password: "" });
const registerForm = reactive({
  user_name: "",
  phone: "", 
  sex: 1, // 1 男 2 女
  email: "",
  password: "",
  comfirmpassword: "",
});

// 错误状态管理
const loginError = reactive({ phone: "", password: "" });
const loginSuccess = reactive({ phone: false, password: false });

const registerError = reactive({ 
  user_name: "", 
  phone: "", 
  email: "", 
  sex: "", 
  password: "", 
  comfirmpassword: "" 
});
const registerSuccess = reactive({ 
  user_name: false, 
  phone: false, 
  email: false, 
  sex: false, 
  password: false, 
  comfirmpassword: false 
});

// 生态能量进度条
const ecoEnergy = ref(0);

// 叶子粒子动画数据
const leafParticles = ref([]);

// 密码确认验证函数
const validateConfirmPassword = (rule, value, callback) => {
  if (value != registerForm.password) {
    callback(new Error('两次输入密码不一致'));
  } else {
    callback();
  }
};

// 注册表单验证规则
const registerRules = {
  user_name: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  sex: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  comfirmpassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
};

// 登录表单验证规则
const loginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
};

// 性别选项
const sexOptions = [
  { label: '女', value: 0 },
  { label: '男', value: 1 }
];

// 验证单个字段
const validateField = (field) => {
  const rules = registerRules[field];
  const value = registerForm[field];
  
  for (let rule of rules) {
    if (rule.required && (!value || value.toString() == '')) {
      registerError[field] = rule.message;
      registerSuccess[field] = false;
      return false;
    }
    
    if (rule.pattern && value && !rule.pattern.test(value)) {
      registerError[field] = rule.message;
      registerSuccess[field] = false;
      return false;
    }
    
    if (rule.min && value && value.length < rule.min) {
      registerError[field] = rule.message;
      registerSuccess[field] = false;
      return false;
    }
    
    if (rule.max && value && value.length > rule.max) {
      registerError[field] = rule.message;
      registerSuccess[field] = false;
      return false;
    }
    
    if (rule.type == 'email' && value) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(value)) {
        registerError[field] = rule.message;
        registerSuccess[field] = false;
        return false;
      }
    }
    
    if (field == 'comfirmpassword') {
      if (value != registerForm.password) {
        registerError[field] = '两次输入密码不一致';
        registerSuccess[field] = false;
        return false;
      }
    }
  }
  
  registerError[field] = '';
  registerSuccess[field] = true;
  return true;
};

// 计算生态能量
const calculateEcoEnergy = () => {
  if (!isRegisterMode.value) return;
  
  let completedFields = 0;
  const totalFields = 6; // user_name, phone, email, sex, password, comfirmpassword
  
  if (registerSuccess.user_name) completedFields++;
  if (registerSuccess.phone) completedFields++;
  if (registerSuccess.email) completedFields++;
  if (registerForm.sex != null && registerForm.sex != undefined) completedFields++;
  if (registerSuccess.password) completedFields++;
  if (registerSuccess.comfirmpassword) completedFields++;
  
  ecoEnergy.value = Math.round((completedFields / totalFields) * 100);
};

// 监听注册表单变化
watch(registerForm, () => {
  if (isRegisterMode.value) {
    calculateEcoEnergy();
  }
});

// 切换到登录
const switchToLogin = () => {
  isRegisterMode.value = false;
  // 重置错误状态
  Object.keys(loginError).forEach(key => {
    loginError[key] = "";
    loginSuccess[key] = false;
  });
};

// 切换到注册
const switchToRegister = () => {
  isRegisterMode.value = true;
  // 重置错误状态
  Object.keys(registerError).forEach(key => {
    registerError[key] = "";
    registerSuccess[key] = false;
  });
  calculateEcoEnergy();
};

// 登录处理
const handleLogin = async () => {
  // 验证表单
  let hasError = false;
  
  // 验证手机号
  if (!loginForm.phone) {
    loginError.phone = '请输入手机号';
    hasError = true;
  } else if (!/^1[3-9]\d{9}$/.test(loginForm.phone)) {
    loginError.phone = '请输入正确的手机号码';
    hasError = true;
  } else {
    loginError.phone = '';
    loginSuccess.phone = true;
  }
  
  // 验证密码
  if (!loginForm.password) {
    loginError.password = '请输入密码';
    hasError = true;
  } else {
    loginError.password = '';
    loginSuccess.password = true;
  }
  
  if (hasError) {
    // 添加震动效果
    const inputGroups = document.querySelectorAll('.input-group');
    inputGroups.forEach(group => {
      if (group.querySelector('.error')) {
        group.classList.add('shake');
        setTimeout(() => group.classList.remove('shake'), 500);
      }
    });
    return;
  }
  
  isSubmitting.value = true;
  try {
    await login();
  } finally {
    isSubmitting.value = false;
  }
};

// 注册处理
const handleRegister = async () => {
  // 验证所有字段
  let hasError = false;
  
  Object.keys(registerRules).forEach(field => {
    if (!validateField(field)) {
      hasError = true;
    }
  });
  
  if (hasError) {
    // 添加震动效果
    const inputGroups = document.querySelectorAll('.input-group');
    inputGroups.forEach(group => {
      if (group.querySelector('.error')) {
        group.classList.add('shake');
        setTimeout(() => group.classList.remove('shake'), 500);
      }
    });
    return;
  }
  
  if (ecoEnergy.value < 100) {
    ElMessage.error('请完善所有信息');
    return;
  }
  
  isSubmitting.value = true;
  try {
    await doRegister();
  } finally {
    isSubmitting.value = false;
  }
};

const login = async () => {
  const data = await request('/signin', loginForm, 'post');
  globalStore.setToken(data.authToken);
  if (data.authToken) {
    // 获取网站信息
    await globalStore.getWebSiteMsg()
    // 4.跳转到首页
    router.push('/');
  }
};

// 检查手机号是否存在固定函数不要修改
const checkPhoneDuplicate = async (phone, excludeId = null) => {
  try {
    // 1. 获取用户列表
    const { data: userList } = await request('/user/index',{phone:phone});
    return userList.length > 0
  } catch (error) {
    console.error('检查手机号重复时出错:', error);
    // 如果请求失败，默认返回false，避免阻塞用户操作
    return false;
  }
};

const doRegister = async () => {
  const isDuplicate = await checkPhoneDuplicate(registerForm.phone);
  if (isDuplicate) {
    ElMessage.error('该手机号已被注册');
    return;
  } 
  request('/register', registerForm, 'post').then(res => {
    ElMessage({ message: '注册成功，请重新登录', type: 'success' })
    switchToLogin();
  })
};

// 初始化叶子粒子
onMounted(() => {
  const particles = [];
  for (let i = 0; i < 8; i++) {
    particles.push({
      x: Math.random() * 100,
      y: Math.random() * 100,
      delay: Math.random() * 5,
      opacity: 0.3 + Math.random() * 0.4
    });
  }
  leafParticles.value = particles;
  
  // 根据季节设置主题色
  const month = new Date().getMonth() + 1;
  const root = document.documentElement;
  
  if (month >= 3 && month <= 5) {
    // 春季 - 嫩绿色
    root.style.setProperty('--primary-color', '#2e7d32');
    root.style.setProperty('--secondary-color', '#4caf50');
    root.style.setProperty('--accent-color', '#81c784');
  } else if (month >= 6 && month <= 8) {
    // 夏季 - 深绿色
    root.style.setProperty('--primary-color', '#1a5632');
    root.style.setProperty('--secondary-color', '#2e7d32');
    root.style.setProperty('--accent-color', '#4caf50');
  } else if (month >= 9 && month <= 11) {
    // 秋季 - 黄绿色
    root.style.setProperty('--primary-color', '#5d8c2a');
    root.style.setProperty('--secondary-color', '#7cb342');
    root.style.setProperty('--accent-color', '#9ccc65');
  } else {
    // 冬季 - 墨绿色
    root.style.setProperty('--primary-color', '#0d4726');
    root.style.setProperty('--secondary-color', '#1b5e20');
    root.style.setProperty('--accent-color', '#388e3c');
  }
});
</script>

<style lang="scss">
// CSS变量定义
:root {
  --primary-color: #1a5632;
  --secondary-color: #2e7d32;
  --accent-color: #4caf50;
  --error-color: #f44336;
  --success-color: #4caf50;
  --text-color: #333;
  --light-bg: #f8faf9;
  --card-bg: rgba(255, 255, 255, 0.85);
  --border-color: #e0e0e0;
}

.login-container {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, var(--light-bg) 0%, #e8f5e9 100%);
  font-family: 'Source Han Serif SC', '思源宋体', serif, sans-serif;
  
  @media (max-width: 1024px) {
    flex-direction: column;
  }
}

// 左侧展示区
.left-panel {
  flex: 0 0 60%;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  
  @media (max-width: 1024px) {
    flex: 0 0 40%;
    min-height: 300px;
  }
  
  .title-container {
    text-align: center;
    z-index: 2;
    
    .main-title {
      font-size: 28px;
      font-weight: 600;
      color: var(--primary-color);
      margin: 0;
      line-height: 1.4;
      text-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }
    
    .leaf-vein-decoration {
      height: 3px;
      background: linear-gradient(to right, transparent, var(--accent-color), transparent);
      margin-top: 16px;
      border-radius: 2px;
      position: relative;
      
      &::before,
      &::after {
        content: '';
        position: absolute;
        top: 50%;
        width: 8px;
        height: 8px;
        background: var(--accent-color);
        border-radius: 50%;
        transform: translateY(-50%);
      }
      
      &::before {
        left: 0;
      }
      
      &::after {
        right: 0;
      }
    }
  }
  
  .background-decorations {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    
    .tree-silhouette {
      position: absolute;
      width: 80px;
      height: 120px;
      background: 
        radial-gradient(circle at 50% 0%, var(--primary-color) 0%, transparent 70%),
        radial-gradient(circle at 30% 100%, var(--secondary-color) 0%, transparent 70%),
        radial-gradient(circle at 70% 100%, var(--secondary-color) 0%, transparent 70%);
      opacity: 0.1;
      
      &.top-left {
        top: 20%;
        left: 10%;
        transform: rotate(-15deg);
      }
      
      &.bottom-right {
        bottom: 20%;
        right: 10%;
        transform: rotate(15deg);
      }
    }
    
    .leaf-particle {
      position: absolute;
      width: 12px;
      height: 12px;
      background: var(--accent-color);
      clip-path: polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%);
      animation: float 15s infinite ease-in-out;
      opacity: 0.3;
    }
  }
}

// 右侧功能区
.right-panel {
  flex: 0 0 40%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  
  @media (max-width: 1024px) {
    flex: 0 0 60%;
    padding: 20px;
  }
  
  .form-card {
    width: 100%;
    max-width: 400px;
    padding: 32px;
    
    .tab-container {
      position: relative;
      display: flex;
      margin-bottom: 32px;
      height: 48px;
      
      .tab-slider {
        position: absolute;
        bottom: 0;
        left: 0;
        width: 50%;
        height: 4px;
        background: var(--primary-color);
        border-radius: 2px;
        transition: transform 0.35s ease-out;
        
        &.slide-to-register {
          transform: translateX(100%);
        }
      }
      
      .tab-button {
        flex: 1;
        background: none;
        border: none;
        font-size: 18px;
        font-weight: 600;
        color: var(--text-color);
        opacity: 0.6;
        cursor: pointer;
        position: relative;
        z-index: 1;
        transition: all 0.3s ease;
        
        &.active {
          opacity: 1;
          transform: scale(1.05);
        }
      }
    }
    
    .eco-energy-bar {
      height: 6px;
      background: #e0e0e0;
      border-radius: 3px;
      margin-bottom: 32px;
      overflow: hidden;
      
      .eco-energy-fill {
        height: 100%;
        background: linear-gradient(to right, var(--secondary-color), var(--accent-color));
        border-radius: 3px;
        transition: width 0.3s ease;
      }
    }
    
    .form-content {
      .input-group {
        margin-bottom: 24px;
        
        &.shake {
          animation: shake 0.5s ease-in-out;
        }
        
        &.gender-selector {
          display: flex;
          align-items: center;
          gap: 16px;
          
          .gender-label {
            font-weight: 500;
            color: var(--text-color);
            min-width: 40px;
          }
          
          .gender-switch {
            position: relative;
            width: 120px;
            height: 36px;
            background: var(--border-color);
            border-radius: 18px;
            cursor: pointer;
            overflow: hidden;
            
            .gender-option {
              position: absolute;
              top: 50%;
              transform: translateY(-50%);
              font-weight: 500;
              color: white;
              z-index: 2;
              user-select: none;
              
              &.male {
                left: 12px;
              }
              
              &.female {
                right: 12px;
              }
            }
            
            .gender-slider {
              position: absolute;
              top: 2px;
              left: 2px;
              width: 32px;
              height: 32px;
              background: var(--primary-color);
              border-radius: 50%;
              transition: transform 0.3s ease;
              clip-path: polygon(50% 0%, 100% 25%, 100% 75%, 50% 100%, 0% 75%, 0% 25%);
              
              &.slide-to-female {
                transform: translateX(84px);
              }
            }
          }
        }
        
        .input-wrapper {
          position: relative;
          height: 52px;
          border: 1px solid var(--border-color);
          border-radius: 8px;
          display: flex;
          align-items: center;
          padding: 0 16px;
          transition: all 0.3s ease;
          background: white;
          
          &:focus-within {
            border-color: var(--primary-color);
            box-shadow: 0 0 0 3px rgba(26, 86, 50, 0.2);
          }
          
          &.error {
            border-color: var(--error-color);
            box-shadow: 0 0 0 3px rgba(244, 67, 54, 0.2);
          }
          
          &.success {
            border-color: var(--success-color);
          }
          
          .icon {
            margin-right: 12px;
            color: var(--primary-color);
            font-size: 18px;
            
            &.user-icon::before {
              content: '👤';
            }
            
            &.lock-icon::before {
              content: '🔒';
            }
            
            &.phone-icon::before {
              content: '📱';
            }
            
            &.email-icon::before {
              content: '✉️';
            }
          }
          
          input {
            flex: 1;
            border: none;
            outline: none;
            font-size: 16px;
            color: var(--text-color);
            background: transparent;
            
            &::placeholder {
              color: #999;
            }
          }
          
          .validation-icon {
            position: absolute;
            right: 16px;
            font-size: 14px;
            font-weight: bold;
            
            &.success-icon {
              color: var(--success-color);
            }
            
            &.error-icon {
              color: var(--error-color);
            }
          }
        }
        
        .error-message {
          display: block;
          color: var(--error-color);
          font-size: 14px;
          margin-top: 8px;
          min-height: 20px;
        }
      }
      
      .submit-button {
        width: 100%;
        height: 48px;
        background: linear-gradient(to right, var(--primary-color), var(--secondary-color));
        color: white;
        border: none;
        border-radius: 8px;
        font-size: 16px;
        font-weight: 600;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: all 0.3s ease;
        
        &:hover:not(:disabled) {
          transform: translateY(-2px);
          box-shadow: 0 4px 12px rgba(26, 86, 50, 0.3);
        }
        
        &:active:not(:disabled) {
          transform: scale(0.98);
        }
        
        &:disabled {
          opacity: 0.6;
          background: #ccc;
          cursor: not-allowed;
          transform: none;
          box-shadow: none;
        }
        
        .loading-spinner {
          position: absolute;
          right: 16px;
          top: 50%;
          transform: translateY(-50%);
          width: 16px;
          height: 16px;
          border: 2px solid rgba(255, 255, 255, 0.3);
          border-top: 2px solid white;
          border-radius: 50%;
          animation: spin 1s linear infinite;
        }
      }
    }
  }
}

// 动画定义
@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  25% {
    transform: translateY(-20px) rotate(5deg);
  }
  50% {
    transform: translateY(-40px) rotate(0deg);
  }
  75% {
    transform: translateY(-20px) rotate(-5deg);
  }
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 30%, 50%, 70%, 90% { transform: translateX(-5px); }
  20%, 40%, 60%, 80% { transform: translateX(5px); }
}

@keyframes spin {
  0% { transform: translateY(-50%) rotate(0deg); }
  100% { transform: translateY(-50%) rotate(360deg); }
}

// 玻璃态效果
.glass-effect {
  background: var(--card-bg);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}
</style>