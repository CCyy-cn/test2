<template>
  <div class="page-container">
    <div class="form-area">
      <el-card class="form-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">绿化管理员信息</span>
          </div>
        </template>
        
        <el-form
          :model="greenerymanagerForm"
          :rules="rules"
          ref="formRef"
          label-width="120px"
          class="info-form"
        >
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="姓名" prop="vfzgm_nick">
                <el-input v-model="greenerymanagerForm.vfzgm_nick" placeholder="请输入姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="手机号" prop="qeagm_phone">
                <el-input v-model="greenerymanagerForm.qeagm_phone" placeholder="请输入手机号" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="所属部门" prop="gm_department">
                <el-input v-model="greenerymanagerForm.gm_department" placeholder="请输入所属部门" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="头像">
                <UploadImg v-model:imageUrl="greenerymanagerForm.gm_avatar" />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="24">
            <el-col :span="24">
              <el-form-item label="备注" prop="gm_remark">
                <el-input 
                  v-model="greenerymanagerForm.gm_remark" 
                  type="textarea" 
                  :rows="4" 
                  placeholder="请输入备注信息" 
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item>
            <el-button type="primary" @click="submitForm" class="submit-btn">保存信息</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
// 固定代码只能新增不能修改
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

import { ElMessage, ElMessageBox } from 'element-plus'
import { request } from '@/http/index'; // 请求数据直接用这个
import { GlobalStore } from '@/stores';
const globalStore = GlobalStore();
import * as echarts from "echarts"; // echarts图表 需要时直接使用


/**
* 当前登录用户信息数据，包含用户的角色数据比如教练、商家等
* 使用方法：
- 获取用户基本信息 
const userInfo = globalStore.userInfo
返回值：{
    id:'用户id',
    user_name:'用户名称',
    avatar:'头像',
    role_id:'角色id',
}

*/

const userInfo = globalStore.userInfo

/**
以下属于全局组件可直接使用不要引入：
富文本编辑：<WangEditor height="400px" v-model:value="字段名称" />
单图上传：<UploadImg  v-model:imageUrl="字段名称" />
多图上传：<UploadManyImg  v-model:imageUrl="字段名称" />
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/
// 固定代码只能新增不能修改

const greenerymanagerForm = ref({
  vfzgm_nick: '',
  qeagm_phone: '',
  gm_department: '',
  gm_avatar: '',
  gm_remark: ''
});

const formRef = ref();

const rules = {
  vfzgm_nick: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  qeagm_phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  gm_department: [
    { required: true, message: '请输入所属部门', trigger: 'blur' }
  ],
  gm_remark: [
    { required: true, message: '请输入备注', trigger: 'blur' }
  ]
};

onMounted(async () => {
  try {
    const greenerymanagerMsg = await request('/greenerymanager/show', { id: globalStore.getRoleDataByRoleId(userInfo.role_id).id });
    greenerymanagerForm.value = greenerymanagerMsg;
  } catch (error) {
    console.error('获取绿化管理员信息失败:', error);
  }
});

const submitForm = async () => {
  if (!formRef.value) return;
  
  try {
    await formRef.value.validate();
    
    await request('/greenerymanager/update?id=' + globalStore.getRoleDataByRoleId(userInfo.role_id).id, greenerymanagerForm.value, 'put');
    globalStore.setUserInfo({
      ...globalStore.userInfo,
      user_name: greenerymanagerForm.value.vfzgm_nick,
      avatar: greenerymanagerForm.value.gm_avatar,
      phone: greenerymanagerForm.value.qeagm_phone,
      [userInfo.role_id]: {
        ...globalStore.getRoleDataByRoleId(userInfo.role_id),
        ...greenerymanagerForm.value
      }
    });
    ElMessage.success('信息更新成功');
  } catch (error) {
    console.error('更新失败:', error);
    ElMessage.error('信息更新失败');
  }
};
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f8fafc;
  min-height: 100vh;
}

.form-area {
  max-width: 800px;
  margin: 0 auto;
}

.form-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.card-header {
  border-bottom: 1px solid #e2e8f0;
  padding: 16px 24px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.info-form {
  padding: 24px;
}

.info-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
}

.info-form :deep(.el-input__wrapper),
.info-form :deep(.el-select__wrapper),
.info-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.info-form :deep(.el-input__wrapper:hover),
.info-form :deep(.el-select__wrapper:hover) {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

.submit-btn {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  border: none;
  border-radius: 8px;
  padding: 10px 32px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #4338ca, #6d28d9);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
}
</style>
