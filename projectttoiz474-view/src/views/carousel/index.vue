<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="轮播图标题">
              <el-input v-model="searchForm.ca_title" placeholder="请输入轮播图标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6" class="search-buttons">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 操作按钮区 -->
    <div class="action-area">
      <el-button type="primary" class="add-btn" @click="handleAdd">新增轮播图</el-button>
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
        <el-table-column prop="ca_cover" label="轮播图图片" min-width="150">
          <template #default="{ row }">
            <el-image
              :src="row.ca_cover"
              :preview-src-list="[row.ca_cover]"
              fit="cover"
              style="width: 80px; height: 60px; border-radius: 4px;"
              preview-teleported
            />
          </template>
        </el-table-column>
        <el-table-column prop="ca_title" label="轮播图标题" min-width="150" />
        <el-table-column prop="ca_excerpt" label="轮播图简介" min-width="200" show-overflow-tooltip />
        <el-table-column prop="cd" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="220" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
              <el-button size="small" type="primary" class="edit-btn" @click="handleEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" class="delete-btn" @click="handleDelete(row)">删除</el-button>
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

    <!-- 轮播图表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      class="carousel-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="轮播图标题" prop="ca_title">
          <el-input v-model="form.ca_title" placeholder="请输入轮播图标题" />
        </el-form-item>
        <el-form-item label="轮播图图片" prop="ca_cover">
          <UploadImg v-model:imageUrl="form.ca_cover" />
        </el-form-item>
        <el-form-item label="轮播图简介" prop="ca_excerpt">
          <el-input v-model="form.ca_excerpt" type="textarea" :rows="4" placeholder="请输入轮播图简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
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

// 搜索表单
const searchForm = reactive({
  ca_title: ''
});

// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表格数据
const tableData = ref([]);

// 对话框相关
const dialogVisible = ref(false);
const dialogTitle = ref('');
const formMode = ref(''); // 'add', 'edit', 'view'

// 表单数据
const form = reactive({
  id: null,
  ca_title: '',
  ca_cover: '',
  ca_excerpt: ''
});

// 表单验证规则
const rules = {
  ca_title: [
    { required: true, message: '请输入轮播图标题', trigger: 'blur' }
  ],
  ca_cover: [
    { required: true, message: '请上传轮播图图片', trigger: 'change' }
  ],
  ca_excerpt: [
    { required: true, message: '请输入轮播图简介', trigger: 'blur' }
  ]
};

// 表单引用
const formRef = ref();

// 获取数据列表
const fetchData = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加搜索条件
  if (searchForm.ca_title) {
    params.ca_title = searchForm.ca_title;
  }
  
  const res = await request('/carousel/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 处理搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.ca_title = '';
  pagination.current = 1;
  fetchData();
};

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.size = val;
  fetchData();
};

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchData();
};

// 处理新增
const handleAdd = () => {
  Object.assign(form, {
    id: null,
    ca_title: '',
    ca_cover: '',
    ca_excerpt: ''
  });
  formMode.value = 'add';
  dialogTitle.value = '新增轮播图';
  dialogVisible.value = true;
};

// 处理查看
const handleView = (row) => {
  Object.assign(form, { ...row });
  formMode.value = 'view';
  dialogTitle.value = '查看轮播图';
  dialogVisible.value = true;
};

// 处理编辑
const handleEdit = (row) => {
  Object.assign(form, { ...row });
  formMode.value = 'edit';
  dialogTitle.value = '编辑轮播图';
  dialogVisible.value = true;
};

// 处理删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除轮播图 "${row.ca_title}" 吗？`, '确认删除', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request(`/carousel/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    console.log('取消删除');
  }
};

// 提交表单
const submitForm = async () => {
  await formRef.value.validate();
  
  try {
    if (formMode.value == 'add') {
      await request('/carousel/store', form, 'post');
      ElMessage.success('新增成功');
    } else if (formMode.value == 'edit') {
      await request(`/carousel/update?id=${form.id}`, form, 'put');
      ElMessage.success('更新成功');
    }
    
    dialogVisible.value = false;
    fetchData();
  } catch (error) {
    console.error('操作失败:', error);
  }
};

// 关闭对话框
const handleDialogClose = () => {
  if (formRef.value) {
    formRef.value.clearValidate();
  }
};

// 初始化数据
onMounted(() => {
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

/* 操作按钮区域 */
.action-area {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-end;
}

.add-btn {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  border: none;
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.add-btn:hover {
  background: linear-gradient(135deg, #4338ca, #6d28d9);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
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
.edit-btn,
.delete-btn {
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

.delete-btn {
  background: #ef4444;
  border: none;
}

.delete-btn:hover {
  background: #dc2626;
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
.carousel-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.carousel-dialog :deep(.el-dialog__body) {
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
</style>