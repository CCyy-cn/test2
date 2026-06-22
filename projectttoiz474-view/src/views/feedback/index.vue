<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="处理状态">
              <el-select v-model="searchForm.fb_status" placeholder="请选择处理状态" clearable>
                <el-option label="未处理" :value="2" />
                <el-option label="已回复" :value="3" />
                <el-option label="已关闭" :value="4" />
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
        <el-table-column prop="fb_content" label="反馈内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="fb_contact" label="联系方式" min-width="150" />
        <el-table-column prop="fb_status" label="处理状态" min-width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.fb_status)" size="small">{{ getStatusText(row.fb_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="cd" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="220" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" class="view-btn" @click="handleReply(row)">回复</el-button>
              <el-button size="small" type="primary" class="edit-btn" @click="handleView(row)">查看详情</el-button>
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

    <!-- 回复反馈 Dialog -->
    <el-dialog
      title="回复反馈"
      v-model="dialogVisible"
      width="600px"
      class="reply-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="反馈内容">
          <el-input v-model="form.fb_content" type="textarea" :rows="4" readonly />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.fb_contact" readonly />
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="form.fb_status" placeholder="请选择处理状态" style="width: 100%">
            <el-option label="未处理" :value="2" />
            <el-option label="已回复" :value="3" />
            <el-option label="已关闭" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="管理员回复" prop="fb_reply">
          <el-input v-model="form.fb_reply" type="textarea" :rows="4" placeholder="请输入管理员回复内容" />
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
      title="反馈详情"
      v-model="detailDialogVisible"
      width="600px"
      class="detail-dialog"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="反馈内容">{{ currentRow.fb_content }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ currentRow.fb_contact }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusTagType(currentRow.fb_status)" size="small">{{ getStatusText(currentRow.fb_status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="管理员回复" v-if="currentRow.fb_reply">
          {{ currentRow.fb_reply }}
        </el-descriptions-item>
        <el-descriptions-item label="用户名">{{ currentRow.username }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentRow.cd }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentRow.md }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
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

// 状态映射
const statusMap = {
  2: { text: '未处理', type: 'warning' },
  3: { text: '已回复', type: 'success' },
  4: { text: '已关闭', type: 'info' }
};

// 状态标签类型
const getStatusTagType = (status) => {
  return statusMap[status].type || 'info';
};

// 状态文本
const getStatusText = (status) => {
  return statusMap[status].text || '未知';
};

// 响应式数据
const searchForm = reactive({
  fb_status: ''
});

const tableData = ref([]);
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表单相关
const formRef = ref();
const dialogVisible = ref(false);
const detailDialogVisible = ref(false);
const currentRow = ref({});
const form = reactive({
  id: null,
  fb_content: '',
  fb_contact: '',
  fb_reply: '',
  fb_status: 2
});

// 表单验证规则
const rules = {
  fb_reply: [
    { required: true, message: '请输入管理员回复内容', trigger: 'blur' }
  ]
};

// 获取数据
const fetchData = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加查询条件
  if (searchForm.fb_status != '') {
    params.fb_status = searchForm.fb_status;
  }

  const res = await request('/feedback/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.fb_status = '';
  pagination.current = 1;
  fetchData();
};

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val;
  fetchData();
};

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchData();
};

// 回复反馈
const handleReply = (row) => {
  Object.assign(form, {
    id: row.id,
    fb_content: row.fb_content,
    fb_contact: row.fb_contact,
    fb_reply: row.fb_reply || '',
    fb_status: row.fb_status || 2
  });
  dialogVisible.value = true;
};

// 查看详情
const handleView = (row) => {
  currentRow.value = row;
  detailDialogVisible.value = true;
};

// 删除反馈
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除这条反馈吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    const res = await request(`/feedback/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    console.log('取消删除');
  }
};

// 提交表单
const submitForm = async () => {
  await formRef.value.validate();
  
  const res = await request(`/feedback/update?id=${form.id}`, {
    fb_reply: form.fb_reply,
    fb_status: form.fb_status
  }, 'put');
  
  ElMessage.success('回复成功');
  dialogVisible.value = false;
  fetchData();
};

// 关闭对话框
const handleDialogClose = () => {
  formRef.value.clearValidate();
};

// 初始化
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
.reply-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.reply-dialog :deep(.el-dialog__body) {
  padding: 0 24px 24px;
}

.detail-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.detail-dialog :deep(.el-dialog__body) {
  padding: 24px;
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

/* Descriptions 样式 */
:deep(.el-descriptions__label) {
  font-weight: 600;
  color: #334155;
}

:deep(.el-descriptions__content) {
  color: #64748b;
}
</style>