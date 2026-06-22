<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="公告标题">
              <el-input v-model="searchForm.no_title" placeholder="请输入公告标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.no_status" placeholder="请选择状态" clearable>
                <el-option label="草稿" :value="2" />
                <el-option label="已发布" :value="3" />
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

    <!-- 操作按钮区 -->
    <div class="action-area">
      <el-button type="primary" class="add-btn" @click="handleAdd">新增公告</el-button>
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
        <el-table-column prop="no_title" label="公告标题" min-width="200" />
        <el-table-column prop="no_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.no_status == 2 ? 'warning' : 'success'" size="small">
              {{ row.no_status == 2 ? '草稿' : '已发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="创建时间" width="160" />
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

    <!-- 公告表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="800px"
      class="notice-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="公告标题" prop="no_title">
          <el-input v-model="form.no_title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告摘要" prop="no_excerpt">
          <el-input v-model="form.no_excerpt" type="textarea" :rows="3" placeholder="请输入公告摘要" />
        </el-form-item>
        <el-form-item label="公告封面" prop="no_cover">
          <UploadImg v-model:imageUrl="form.no_cover" />
        </el-form-item>
        <el-form-item label="公告内容" prop="no_content">
          <WangEditor height="400px" v-model:value="form.no_content" />
        </el-form-item>
        <el-form-item label="状态" prop="no_status">
          <el-select v-model="form.no_status" placeholder="请选择状态" style="width: 100%">
            <el-option label="草稿" :value="2" />
            <el-option label="已发布" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 查看公告详情 Dialog -->
    <el-dialog
      title="查看公告详情"
      v-model="viewDialogVisible"
      width="800px"
      class="view-dialog"
    >
      <div class="detail-content">
        <div class="detail-item">
          <span class="label">公告标题：</span>
          <span class="value">{{ currentRow.no_title }}</span>
        </div>
        <div class="detail-item">
          <span class="label">公告摘要：</span>
          <span class="value">{{ currentRow.no_excerpt }}</span>
        </div>
        <div class="detail-item">
          <span class="label">公告封面：</span>
          <div class="value">
            <img v-if="currentRow.no_cover" :src="currentRow.no_cover" alt="公告封面" style="max-width: 200px; max-height: 150px;" />
            <span v-else>暂无封面</span>
          </div>
        </div>
        <div class="detail-item">
          <span class="label">公告内容：</span>
          <div class="value" v-html="currentRow.no_content"></div>
        </div>
        <div class="detail-item">
          <span class="label">状态：</span>
          <span class="value">
            <el-tag :type="currentRow.no_status == 2 ? 'warning' : 'success'" size="small">
              {{ currentRow.no_status == 2 ? '草稿' : '已发布' }}
            </el-tag>
          </span>
        </div>
        <div class="detail-item">
          <span class="label">创建时间：</span>
          <span class="value">{{ currentRow.cd }}</span>
        </div>
      </div>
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

// 搜索表单
const searchForm = reactive({
  no_title: '',
  no_status: ''
});

// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表格数据
const tableData = ref([]);

// 表单数据
const form = reactive({
  no_title: '',
  no_excerpt: '',
  no_content: '',
  no_cover: '',
  no_status: 3
});

// 当前行数据（用于查看详情）
const currentRow = ref({});

// 表单验证规则
const rules = {
  no_title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' }
  ],
  no_excerpt: [
    { required: true, message: '请输入公告摘要', trigger: 'blur' }
  ],
  no_content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' }
  ],
  no_cover: [
    { required: true, message: '请上传公告封面', trigger: 'change' }
  ],
  no_status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
};

// 对话框控制
const dialogVisible = ref(false);
const viewDialogVisible = ref(false);
const dialogTitle = ref('');
const formRef = ref();

// 获取数据列表
const getList = async () => {
  const query = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  if (searchForm.no_title) {
    query.no_title = searchForm.no_title;
  }
  if (searchForm.no_status != '') {
    query.no_status = searchForm.no_status;
  }
  
  const res = await request('/notice/index', query, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  getList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.no_title = '';
  searchForm.no_status = '';
  pagination.current = 1;
  getList();
};

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.size = val;
  getList();
};

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.current = val;
  getList();
};

// 新增
const handleAdd = () => {
  Object.assign(form, {
    no_title: '',
    no_excerpt: '',
    no_content: '',
    no_cover: '',
    no_status: 3
  });
  dialogTitle.value = '新增公告';
  dialogVisible.value = true;
};

// 编辑
const handleEdit = (row) => {
  Object.assign(form, { ...row });
  dialogTitle.value = '编辑公告';
  dialogVisible.value = true;
};

// 查看
const handleView = (row) => {
  currentRow.value = { ...row };
  viewDialogVisible.value = true;
};

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除公告 "${row.no_title}" 吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/notice/destroy', { id: row.id }, 'delete');
    ElMessage.success('删除成功');
    getList();
  } catch (error) {
    // 用户取消删除
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate();
    
    if (form.id) {
      // 更新
      await request('/notice/update', { id: form.id, ...form }, 'put');
    } else {
      // 新增
      await request('/notice/store', form, 'post');
    }
    
    ElMessage.success('操作成功');
    dialogVisible.value = false;
    getList();
  } catch (error) {
    console.error('表单验证失败:', error);
  }
};

// 关闭对话框
const handleDialogClose = () => {
  formRef.value.clearValidate();
};

// 初始化数据
onMounted(() => {
  getList();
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
.notice-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.notice-dialog :deep(.el-dialog__body) {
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

/* 查看详情样式 */
.detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.detail-item {
  margin-bottom: 16px;
  line-height: 1.6;
}

.detail-item .label {
  font-weight: 600;
  color: #334155;
  display: inline-block;
  width: 100px;
  vertical-align: top;
}

.detail-item .value {
  color: #64748b;
  word-break: break-all;
}

.detail-item img {
  border-radius: 4px;
  border: 1px solid #e2e8f0;
}
</style>