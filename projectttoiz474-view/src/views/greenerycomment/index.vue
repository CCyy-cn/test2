<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="绿化名称">
              <el-select
                v-model="searchForm.gco_greeneryid"
                placeholder="请选择绿化"
                clearable
                filterable
              >
                <el-option
                  v-for="item in greeneryList"
                  :key="item.id"
                  :label="item.smpgr_name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="审核状态">
              <el-select v-model="searchForm.gco_status" placeholder="请选择审核状态" clearable>
                <el-option label="待审核" :value="2" />
                <el-option label="已通过" :value="3" />
                <el-option label="已拒绝" :value="4" />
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
        <el-table-column prop="smpgr_name" label="绿化名称" min-width="150" />
        <el-table-column prop="username" label="评论用户" min-width="120" />
        <el-table-column prop="gco_content" label="评论内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="gco_status" label="审核状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.gco_status)">
              {{ getStatusText(row.gco_status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="评论时间" min-width="160" />
        <el-table-column label="操作" width="180" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" type="primary" class="edit-btn" @click="handleAudit(row)">审核</el-button>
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

    <!-- 审核表单 Dialog -->
    <el-dialog
      title="审核评论"
      v-model="dialogVisible"
      width="600px"
      class="audit-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="绿化名称" prop="smpgr_name">
          <el-input v-model="form.smpgr_name" placeholder="绿化名称" readonly />
        </el-form-item>
        <el-form-item label="评论用户" prop="username">
          <el-input v-model="form.username" placeholder="评论用户" readonly />
        </el-form-item>
        <el-form-item label="评论内容" prop="gco_content">
          <el-input
            v-model="form.gco_content"
            type="textarea"
            :rows="4"
            placeholder="评论内容"
            readonly
          />
        </el-form-item>
        <el-form-item label="审核状态" prop="gco_status">
          <el-select v-model="form.gco_status" placeholder="请选择审核状态" style="width: 100%">
            <el-option label="待审核" :value="2" />
            <el-option label="已通过" :value="3" />
            <el-option label="已拒绝" :value="4" />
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

// 状态转换
const getStatusText = (status) => {
  const statusMap = {
    2: '待审核',
    3: '已通过',
    4: '已拒绝'
  };
  return statusMap[status] || '未知状态';
};

const getStatusTagType = (status) => {
  const typeMap = {
    2: 'warning',
    3: 'success',
    4: 'danger'
  };
  return typeMap[status] || 'info';
};

// 响应式数据
const tableData = ref([]);
const greeneryList = ref([]);

const searchForm = reactive({
  gco_greeneryid: '',
  gco_status: ''
});

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
});

const dialogVisible = ref(false);
const formRef = ref();

// 表单数据
const form = reactive({
  id: null,
  gco_greeneryid: null,
  gco_content: '',
  gco_status: 2,
  smpgr_name: '',
  username: ''
});

// 表单验证规则
const rules = {
  gco_status: [
    { required: true, message: '请选择审核状态', trigger: 'change' }
  ]
};

// 获取数据
const fetchData = async () => {
  try {
    const query = {
      limit: pagination.size,
      pg: pagination.current
    };
    
    // 添加筛选条件
    if (searchForm.gco_greeneryid) {
      query.gco_greeneryid = searchForm.gco_greeneryid;
    }
    if (searchForm.gco_status != '') {
      query.gco_status = searchForm.gco_status;
    }
    
    const res = await request('/greenerycomment/index', query, 'get');
    tableData.value = res.data;
    pagination.total = res.total;
  } catch (error) {
    console.error('获取数据失败:', error);
  }
};

// 获取绿化列表
const fetchGreeneryList = async () => {
  try {
    const res = await request('/greenery/index', { limit: 999 }, 'get');
    greeneryList.value = res.data;
  } catch (error) {
    console.error('获取绿化列表失败:', error);
  }
};

// 查询
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置
const resetSearch = () => {
  searchForm.gco_greeneryid = '';
  searchForm.gco_status = '';
  pagination.current = 1;
  fetchData();
};

// 分页处理
const handleSizeChange = (size) => {
  pagination.size = size;
  pagination.current = 1;
  fetchData();
};

const handleCurrentChange = (current) => {
  pagination.current = current;
  fetchData();
};

// 审核操作
const handleAudit = (row) => {
  Object.assign(form, {
    id: row.id,
    gco_greeneryid: row.gco_greeneryid,
    gco_content: row.gco_content,
    gco_status: row.gco_status,
    smpgr_name: row.smpgr_name,
    username: row.username
  });
  dialogVisible.value = true;
};

// 删除操作
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除这条评论吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/greenerycomment/destroy', { id: row.id }, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error != 'cancel') {
      console.error('删除失败:', error);
    }
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate();
    
    const res = await request('/greenerycomment/update', {
      id: form.id,
      gco_status: form.gco_status
    }, 'put');
    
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

onMounted(() => {
  fetchData();
  fetchGreeneryList();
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
.audit-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.audit-dialog :deep(.el-dialog__body) {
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