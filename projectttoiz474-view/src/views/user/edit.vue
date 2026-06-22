<template>
    <div class="container">
        <div class="profile-header">
            <div class="header-bg">
                <h1 class="title">绿化系统用户中心</h1>
                <p class="subtitle">南通大学绿化管理平台个人资料维护</p>
            </div>
        </div>
        
        <div class="profile-content">
            <div class="left-panel">
                <div class="avatar-section">
                    <div class="avatar-wrapper">
                        <UploadImg v-model:imageUrl="msgForm.avatar" />
                        <div class="avatar-overlay">
                            <span>点击更换头像</span>
                        </div>
                    </div>
                    <h3 class="username">{{ msgForm.user_name }}</h3>
                    <p class="user-role">系统用户</p>
                </div>
                
                <div class="info-card">
                    <h4 class="card-title">账户信息</h4>
                    <ul class="info-list">
                        <li class="info-item">
                            <span class="label">用户名：</span>
                            <span class="value">{{ msgForm.user_name }}</span>
                        </li>
                        <li class="info-item">
                            <span class="label">手机号：</span>
                            <span class="value">{{ msgForm.phone || '未设置' }}</span>
                        </li>
                        <li class="info-item">
                            <span class="label">邮箱：</span>
                            <span class="value">{{ msgForm.email || '未设置' }}</span>
                        </li>
                    </ul>
                </div>
            </div>
            
            <div class="right-panel">
                <div class="form-card">
                    <h4 class="form-title">基本信息编辑</h4>
                    <el-form :model="msgForm" label-width="80px" class="info-form">
                        <el-form-item label="用户名">
                            <el-input v-model="msgForm.user_name" placeholder="请输入用户名" />
                        </el-form-item>
                        <el-form-item label="手机号">
                            <el-input v-model="msgForm.phone" placeholder="请输入手机号" />
                        </el-form-item>
                        <el-form-item label="邮箱">
                            <el-input v-model="msgForm.email" placeholder="请输入邮箱地址" />
                        </el-form-item>
                        <el-form-item>
                            <el-button type="primary" @click="doUpdateUser" class="submit-btn">保存信息</el-button>
                        </el-form-item>
                    </el-form>
                </div>
                
                <div class="form-card password-card">
                    <h4 class="form-title">密码修改</h4>
                    <el-form :model="passwordForm" label-width="80px" class="password-form">
                        <el-form-item label="新密码">
                            <el-input v-model="passwordForm.password" type="password" placeholder="请输入新密码" />
                        </el-form-item>
                        <el-form-item label="确认密码">
                            <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
                        </el-form-item>
                        <el-form-item>
                            <el-button type="success" @click="sure" class="submit-btn">修改密码</el-button>
                        </el-form-item>
                    </el-form>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { ElMessage } from "element-plus";

const globalStore = GlobalStore();

/**
头像上传全局组件无需引入直接使用：<UploadImg  v-model:imageUrl="字段名称" />
*/

const userInfo = globalStore.userInfo;

// 密码修改表单
const passwordForm = reactive({
    password: '',
    confirmPassword: '',
    userId: userInfo.id,
    id: userInfo.id,
});

// 用户信息表单
const msgForm = reactive({
    user_name: userInfo.user_name,
    phone: userInfo.phone, 
    email: userInfo.email,
    avatar: userInfo.avatar,
    id: globalStore.userInfo.id,
});

// 固定代码无需修改
const sure = () => {
    if (passwordForm.password != passwordForm.confirmPassword) {
        ElMessage({ message: '两次密码不一致', type: 'warning' });
    } else if (!passwordForm.password) {
        ElMessage({ message: '请输入新密码', type: 'warning' });
    } else {
        request('/user/updatepassword?id=' + passwordForm.id, passwordForm, 'put').then(res => {
            // 无需判断返回值，直接修改成功
            ElMessage({ message: '密码修改成功', type: 'success' });
            passwordForm.password = '';
            passwordForm.confirmPassword = '';
        });
    }
};

// 固定代码无需修改
const doUpdateUser = () => {
    if (!msgForm.user_name) {
        ElMessage({ message: '用户名不能为空', type: 'warning' });
        return;
    }
    
    request("/user/update?id=" + msgForm.id, msgForm, "put").then(() => {
        // 请求发送直接提示成功无需await 和判断
        globalStore.setUserInfo(msgForm);
        ElMessage({ message: "更新成功", type: "success" });
    });
};
</script>

<style scoped>
.container {
    min-height: 100vh;
    background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
    padding: 20px;
}

.profile-header {
    margin-bottom: 30px;
}

.header-bg {
    background: linear-gradient(135deg, #4caf50 0%, #2e7d32 100%);
    border-radius: 12px;
    padding: 40px;
    color: white;
    text-align: center;
    box-shadow: 0 8px 32px rgba(76, 175, 80, 0.3);
}

.title {
    font-size: 28px;
    margin: 0 0 10px 0;
    font-weight: bold;
}

.subtitle {
    font-size: 16px;
    opacity: 0.9;
    margin: 0;
}

.profile-content {
    display: flex;
    gap: 30px;
    max-width: 1200px;
    margin: 0 auto;
}

.left-panel {
    flex: 1;
    min-width: 300px;
}

.right-panel {
    flex: 2;
    min-width: 500px;
}

.avatar-section {
    background: white;
    border-radius: 12px;
    padding: 30px;
    text-align: center;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    margin-bottom: 25px;
}

.avatar-wrapper {
    position: relative;
    width: 120px;
    height: 120px;
    margin: 0 auto 20px;
    border-radius: 50%;
    overflow: hidden;
    border: 4px solid #e8f5e9;
    cursor: pointer;
}

.avatar-wrapper:hover .avatar-overlay {
    opacity: 1;
}

.avatar-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 12px;
    opacity: 0;
    transition: opacity 0.3s ease;
}

.avatar-wrapper img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.username {
    font-size: 22px;
    color: #333;
    margin: 10px 0 5px 0;
    font-weight: bold;
}

.user-role {
    color: #666;
    font-size: 14px;
    margin: 0;
}

.info-card {
    background: white;
    border-radius: 12px;
    padding: 25px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.card-title {
    font-size: 18px;
    color: #333;
    margin: 0 0 20px 0;
    padding-bottom: 15px;
    border-bottom: 2px solid #e8f5e9;
    font-weight: bold;
}

.info-list {
    list-style: none;
    padding: 0;
    margin: 0;
}

.info-item {
    display: flex;
    justify-content: space-between;
    padding: 12px 0;
    border-bottom: 1px dashed #eee;
}

.info-item:last-child {
    border-bottom: none;
}

.label {
    color: #666;
    font-weight: 500;
}

.value {
    color: #333;
    font-weight: 500;
}

.form-card {
    background: white;
    border-radius: 12px;
    padding: 30px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
    margin-bottom: 25px;
}

.form-title {
    font-size: 20px;
    color: #333;
    margin: 0 0 25px 0;
    padding-bottom: 15px;
    border-bottom: 2px solid #e8f5e9;
    font-weight: bold;
}

.info-form, .password-form {
    max-width: 500px;
}

.submit-btn {
    width: 100%;
    height: 45px;
    font-size: 16px;
    font-weight: bold;
    border-radius: 8px;
}

.password-card {
    background: linear-gradient(135deg, #fff8e1 0%, #ffecb3 100%);
}

@media (max-width: 768px) {
    .profile-content {
        flex-direction: column;
    }
    
    .left-panel, .right-panel {
        min-width: auto;
    }
    
    .header-bg {
        padding: 25px 20px;
    }
    
    .title {
        font-size: 22px;
    }
    
    .subtitle {
        font-size: 14px;
    }
}
</style>