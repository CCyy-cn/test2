<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="关联计划">
              <el-select v-model="searchForm.mr_planid" placeholder="请选择关联计划" clearable>
                <el-option 
                  v-for="item in planOptions" 
                  :key="item.id" 
                  :label="item.mp_title" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="审核状态">
              <el-select v-model="searchForm.mr_status" placeholder="请选择审核状态" clearable>
                <el-option label="待审核" :value="2" />
                <el-option label="已通过" :value="3" />
                <el-option label="需修改" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6" class="search-buttons">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 数据表格区 -->
    <div class="table-area">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        class="custom-table"
      >
        <el-table-column prop="mp_title" label="计划标题" min-width="150" />
        <el-table-column prop="mr_content" label="报告内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="mr_status" label="审核状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.mr_status)" size="small">{{ getStatusText(row.mr_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="提交用户" min-width="120" />
        <el-table-column prop="cd" label="提交时间" min-width="160" />
        <el-table-column label="操作" width="180" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" type="primary" class="edit-btn" @click="handleReview(row)">审核</el-button>
              <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-area">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 30, 50]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 审核表单 Dialog -->
    <el-dialog
      title="报告审核"
      v-model="dialogVisible"
      width="600px"
      class="review-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="计划标题">
          <el-input v-model="form.mp_title" disabled />
        </el-form-item>
        <el-form-item label="报告内容">
          <el-input v-model="form.mr_content" type="textarea" :rows="4" disabled />
        </el-form-item>
        <el-form-item label="现场照片">
          <div class="image-preview">
            <el-image 
              v-for="(img, index) in form.mr_imgs" 
              :key="index" 
              :src="img.url" 
              :preview-src-list="form.mr_imgs.map(item => item.url)"
              preview-teleported
              style="width: 100px; height: 100px; margin-right: 10px;"
              fit="cover"
            />
          </div>
        </el-form-item>
        <el-form-item label="审核状态" prop="mr_status">
          <el-select v-model="form.mr_status" placeholder="请选择审核状态" style="width: 100%">
            <el-option label="已通过" :value="3" />
            <el-option label="需修改" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核意见" prop="mr_feedback">
          <el-input v-model="form.mr_feedback" type="textarea" :rows="4" placeholder="请输入审核意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看详情 Dialog -->
    <el-dialog
      title="查看详情"
      v-model="viewDialogVisible"
      width="600px"
      class="view-dialog"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="计划标题">{{ currentRow.mp_title }}</el-descriptions-item>
        <el-descriptions-item label="绿化ID">{{ currentRow.mp_greeneryid }}</el-descriptions-item>
        <el-descriptions-item label="负责管理员">{{ currentRow.mp_managerid }}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{ currentRow.mp_startdate }}</el-descriptions-item>
        <el-descriptions-item label="结束日期">{{ currentRow.mp_enddate }}</el-descriptions-item>
        <el-descriptions-item label="维护内容">{{ currentRow.mp_content }}</el-descriptions-item>
        <el-descriptions-item label="计划状态">{{ currentRow.mp_status }}</el-descriptions-item>
        <el-descriptions-item label="报告内容">{{ currentRow.mr_content }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="getStatusTagType(currentRow.mr_status)" size="small">{{ getStatusText(currentRow.mr_status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核意见">{{ currentRow.mr_feedback || '暂无' }}</el-descriptions-item>
        <el-descriptions-item label="现场照片">
          <div class="image-preview">
            <el-image 
              v-for="(img, index) in currentRow.mr_imgs" 
              :key="index" 
              :src="img.url" 
              :preview-src-list="currentRow.mr_imgs.map(item => item.url)"
              preview-teleported
              style="width: 100px; height: 100px; margin-right: 10px;"
              fit="cover"
            />
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="提交用户">{{ currentRow.username }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentRow.cd }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentRow.md }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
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
const tableData = ref([]);
const searchForm = ref({
  mr_planid: '',
  mr_status: ''
});
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 计划选项
const planOptions = ref([]);

// 表单相关
const dialogVisible = ref(false);
const viewDialogVisible = ref(false);
const form = ref({});
const currentRow = ref({});
const formRef = ref();

// 表单验证规则
const rules = {
  mr_status: [
    { required: true, message: '请选择审核状态', trigger: 'change' }
  ],
  mr_feedback: [
    { required: true, message: '请输入审核意见', trigger: 'blur' }
  ]
};

// 获取数据
const fetchData = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current,
    ...searchForm.value
  };
  
  if (!params.mr_planid) delete params.mr_planid;
  if (!params.mr_status) delete params.mr_status;

  const res = await request('/maintenancereport/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 获取计划选项
const fetchPlanOptions = async () => {
  const res = await request('/maintenanceplan/index', { limit: 999 }, 'get');
  planOptions.value = res.data;
};

// 状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 2:
      return 'warning';
    case 3:
      return 'success';
    case 4:
      return 'danger';
    default:
      return 'info';
  }
};

// 状态文本
const getStatusText = (status) => {
  switch (status) {
    case 2:
      return '待审核';
    case 3:
      return '已通过';
    case 4:
      return '需修改';
    default:
      return '未知';
  }
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    mr_planid: '',
    mr_status: ''
  };
  pagination.current = 1;
  fetchData();
};

// 分页变化
const handleSizeChange = (val) => {
  pagination.size = val;
  fetchData();
};

const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchData();
};

// 审核操作
const handleReview = (row) => {
  form.value = { ...row };
  dialogVisible.value = true;
};

// 查看详情
const handleView = (row) => {
  currentRow.value = row;
  viewDialogVisible.value = true;
};

// 提交审核
const submitForm = async () => {
  try {
    await formRef.value.validate();
    
    const updateData = {
      mr_status: form.value.mr_status,
      mr_feedback: form.value.mr_feedback
    };
    
    await request(`/maintenancereport/update?id=${form.value.id}`, updateData, 'put');
    ElMessage.success('审核成功');
    dialogVisible.value = false;
    fetchData();
  } catch (error) {
    console.error('审核失败:', error);
  }
};

// 关闭对话框
const handleDialogClose = () => {
  formRef.value.clearValidate();
};

// 初始化
onMounted(() => {
  fetchPlanOptions();
  fetchData();
});
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f8fafc;
  min-height: 100vh;
}

/* 搜索区域样式 */
.search-area {
  background: white;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.custom-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
}

.custom-form :deep(.el-input__wrapper),
.custom-form :deep(.el-select__wrapper) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.custom-form :deep(.el-input__wrapper:hover),
.custom-form :deep(.el-select__wrapper:hover) {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

.search-buttons {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
}

/* 表格区域 */
.table-area {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.custom-table :deep(.el-table__header th) {
  background-color: #f1f5f9;
  font-weight: 600;
  color: #1e293b;
}

.custom-table :deep(.el-table__body td) {
  color: #334155;
}

/* 操作按钮样式 */
.action-column :deep(.cell) {
  padding: 8px 0;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.view-btn,
.edit-btn {
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.view-btn {
  color: #475569;
  background: #f1f5f9;
  border: 1px solid #e2e8f0;
}

.view-btn:hover {
  background: #e2e8f0;
  color: #1e293b;
}

.edit-btn {
  background: #4f46e5;
  border: none;
}

.edit-btn:hover {
  background: #4338ca;
  transform: scale(1.05);
}

/* 分页区域 */
.pagination-area {
  padding: 20px 24px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid #e2e8f0;
  background: #f8fafc;
}

/* Dialog 样式 */
.review-dialog :deep(.el-dialog__header),
.view-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.review-dialog :deep(.el-dialog__body),
.view-dialog :deep(.el-dialog__body) {
  padding: 0 24px 24px;
}

.dialog-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
}

.dialog-form :deep(.el-input__wrapper),
.dialog-form :deep(.el-select__wrapper),
.dialog-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 24px 24px;
}

.image-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>