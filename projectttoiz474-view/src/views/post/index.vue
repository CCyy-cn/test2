<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="帖子标题">
              <el-input v-model="searchForm.jiipo_title" placeholder="请输入帖子标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.po_status" placeholder="请选择状态" clearable>
                <el-option label="正常" :value="2" />
                <el-option label="已删除" :value="3" />
                <el-option label="违规屏蔽" :value="4" />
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增帖子</el-button>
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
        <el-table-column prop="jiipo_title" label="帖子标题" min-width="200" />
        <el-table-column prop="po_status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.po_status)" size="small">{{ getStatusText(row.po_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="发布人" width="120" />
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

    <!-- 帖子表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="720px"
      class="post-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="帖子标题" prop="jiipo_title">
          <el-input v-model="form.jiipo_title" placeholder="请输入帖子标题" />
        </el-form-item>
        <el-form-item label="封面图" prop="po_cover">
          <UploadImg v-model:imageUrl="form.po_cover" />
        </el-form-item>
        <el-form-item label="帖子内容" prop="po_content">
          <WangEditor height="400px" v-model:value="form.po_content" />
        </el-form-item>
        <el-form-item label="状态" prop="po_status">
          <el-select v-model="form.po_status" placeholder="请选择状态" style="width: 100%">
            <el-option label="正常" :value="2" />
            <el-option label="已删除" :value="3" />
            <el-option label="违规屏蔽" :value="4" />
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
const searchForm = reactive({
  jiipo_title: '',
  po_status: ''
})

const tableData = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const formMode = ref('add') // 'add' 或 'edit'
const formRef = ref()

// 表单数据
const form = reactive({
  id: null,
  jiipo_title: '',
  po_cover: '',
  po_content: '',
  po_status: 2
})

// 表单验证规则
const rules = {
  jiipo_title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' }
  ],
  po_cover: [
    { required: true, message: '请上传封面图', trigger: 'change' }
  ],
  po_content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' }
  ],
  po_status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 计算属性
const dialogTitle = computed(() => {
  return formMode.value == 'add' ? '新增帖子' : '编辑帖子'
})

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 2:
      return 'success'
    case 3:
      return 'info'
    case 4:
      return 'danger'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 2:
      return '正常'
    case 3:
      return '已删除'
    case 4:
      return '违规屏蔽'
    default:
      return '未知'
  }
}

// 加载数据
const loadData = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current,
    ...searchForm
  }
  
  const res = await request('/post/index', params, 'get')
  tableData.value = res.data
  pagination.total = res.total
}

// 查询
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置搜索
const resetSearch = () => {
  searchForm.jiipo_title = ''
  searchForm.po_status = ''
  pagination.current = 1
  loadData()
}

// 新增
const handleAdd = () => {
  formMode.value = 'add'
  Object.assign(form, {
    id: null,
    jiipo_title: '',
    po_cover: '',
    po_content: '',
    po_status: 2
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  formMode.value = 'edit'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 查看
const handleView = (row) => {
  formMode.value = 'view'
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除帖子 "${row.jiipo_title}" 吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await request(`/post/destroy?id=${row.id}`, {}, 'delete')
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    console.log('取消删除')
  }
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate()
    
    if (formMode.value == 'add') {
      await request('/post/store', form, 'post')
    } else {
      await request(`/post/update?id=${form.id}`, form, 'put')
    }
    
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
  }
}

// 关闭对话框
const handleDialogClose = () => {
  formRef.value.clearValidate()
}

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val
  pagination.current = 1
  loadData()
}

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val
  loadData()
}

// 初始化
onMounted(() => {
  loadData()
})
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
.post-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.post-dialog :deep(.el-dialog__body) {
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