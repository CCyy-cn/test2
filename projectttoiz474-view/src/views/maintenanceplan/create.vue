<template>
  <div class="page-container">
    <!-- 创建维护计划表单 -->
    <div class="form-area">
      <el-card class="form-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">创建维护计划</span>
          </div>
        </template>
        
        <el-form
          :model="form"
          :rules="rules"
          ref="formRef"
          label-width="120px"
          class="create-form"
        >
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="计划标题" prop="mp_title">
                <el-input v-model="form.mp_title" placeholder="请输入计划标题" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="绿化选择" prop="mp_greeneryid">
                <el-select v-model="form.mp_greeneryid" placeholder="请选择绿化" style="width: 100%">
                  <el-option 
                    v-for="item in greeneryList" 
                    :key="item.id" 
                    :label="item.smpgr_name" 
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="负责管理员" prop="mp_managerid">
                <el-select v-model="form.mp_managerid" placeholder="请选择负责管理员" style="width: 100%">
                  <el-option 
                    v-for="item in managerList" 
                    :key="item.id" 
                    :label="item.vfzgm_nick" 
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="状态" prop="mp_status">
                <el-select v-model="form.mp_status" placeholder="请选择状态" style="width: 100%">
                  <el-option label="待执行" :value="2" />
                  <el-option label="执行中" :value="3" />
                  <el-option label="已完成" :value="4" />
                  <el-option label="已取消" :value="5" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="开始日期" prop="mp_startdate">
                <el-date-picker
                  v-model="form.mp_startdate"
                  type="date"
                  placeholder="请选择开始日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="结束日期" prop="mp_enddate">
                <el-date-picker
                  v-model="form.mp_enddate"
                  type="date"
                  placeholder="请选择结束日期"
                  format="YYYY-MM-DD"
                  value-format="YYYY-MM-DD"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="维护内容" prop="mp_content">
                <el-input 
                  v-model="form.mp_content" 
                  type="textarea" 
                  :rows="4" 
                  placeholder="请输入维护内容" 
                />
              </el-form-item>
            </el-col>
          </el-row>
          
          <div class="form-actions">
            <el-button @click="handleReset">重置</el-button>
            <el-button type="primary" @click="handleSubmit">提交</el-button>
          </div>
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

// 响应式数据
const formRef = ref();
const form = ref({
  mp_title: '',
  mp_greeneryid: null,
  mp_managerid: null,
  mp_startdate: '',
  mp_enddate: '',
  mp_content: '',
  mp_status: 2
});

const rules = {
  mp_title: [
    { required: true, message: '请输入计划标题', trigger: 'blur' }
  ],
  mp_greeneryid: [
    { required: true, message: '请选择绿化', trigger: 'change' }
  ],
  mp_managerid: [
    { required: true, message: '请选择负责管理员', trigger: 'change' }
  ],
  mp_startdate: [
    { required: true, message: '请选择开始日期', trigger: 'change' }
  ],
  mp_enddate: [
    { required: true, message: '请选择结束日期', trigger: 'change' }
  ],
  mp_content: [
    { required: true, message: '请输入维护内容', trigger: 'blur' }
  ],
  mp_status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
};

const greeneryList = ref([]);
const managerList = ref([]);

// 初始化下拉数据
const initDropdownData = async () => {
  try {
    // 获取绿化数据
    const greeneryRes = await request('/greenery/index', { limit: 999 }, 'get');
    greeneryList.value = greeneryRes.data;

    // 获取管理员数据
    const managerRes = await request('/greenerymanager/index', { limit: 999 }, 'get');
    managerList.value = managerRes.data;
  } catch (error) {
    console.error('获取下拉数据失败:', error);
  }
};

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate();
    
    const res = await request('/maintenanceplan/store', form.value, 'post');
    ElMessage.success('计划创建成功');
    
    // 重置表单
    form.value = {
      mp_title: '',
      mp_greeneryid: null,
      mp_managerid: null,
      mp_startdate: '',
      mp_enddate: '',
      mp_content: '',
      mp_status: 2
    };
  } catch (error) {
    console.error('创建失败:', error);
    if (error.message) {
      ElMessage.error(error.message);
    }
  }
};

// 重置表单
const handleReset = () => {
  form.value = {
    mp_title: '',
    mp_greeneryid: null,
    mp_managerid: null,
    mp_startdate: '',
    mp_enddate: '',
    mp_content: '',
    mp_status: 2
  };
};

// 页面加载时初始化数据
onMounted(() => {
  initDropdownData();
});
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
  padding: 16px 24px;
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
}

.create-form {
  padding: 24px;
}

.create-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
}

.create-form :deep(.el-input__wrapper),
.create-form :deep(.el-select__wrapper),
.create-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.create-form :deep(.el-input__wrapper:hover),
.create-form :deep(.el-select__wrapper:hover) {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

.create-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #e2e8f0;
}

.form-actions .el-button {
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.form-actions .el-button--primary {
  background: #4f46e5;
  border: none;
}

.form-actions .el-button--primary:hover {
  background: #4338ca;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.2);
}
</style>