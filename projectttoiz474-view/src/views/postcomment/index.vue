<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="帖子ID">
              <el-select v-model="searchForm.pco_postid" placeholder="请选择帖子" clearable>
                <el-option 
                  v-for="item in postList" 
                  :key="item.id" 
                  :label="item.jiipo_title" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="审核状态">
              <el-select v-model="searchForm.pco_status" placeholder="请选择审核状态" clearable>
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
        <el-table-column prop="pco_content" label="评论内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="jiipo_title" label="所属帖子" min-width="150" show-overflow-tooltip />
        <el-table-column prop="pco_status" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.pco_status)" size="small">{{ getStatusText(row.pco_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="创建时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" type="primary" class="audit-btn" @click="handleAudit(row, 3)">通过</el-button>
              <el-button size="small" type="warning" class="reject-btn" @click="handleAudit(row, 4)">拒绝</el-button>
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
  pco_postid: '',
  pco_status: ''
});

// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表格数据
const tableData = ref([]);

// 帖子列表
const postList = ref([]);

// 获取帖子列表
const getPostList = async () => {
  const res = await request('/post/index', {
    limit: 999
  }, 'get');
  postList.value = res.data;
};

// 获取评论列表
const getCommentList = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  if (searchForm.pco_postid) {
    params.pco_postid = searchForm.pco_postid;
  }
  if (searchForm.pco_status) {
    params.pco_status = searchForm.pco_status;
  }
  
  const res = await request('/postcomment/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  getCommentList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.pco_postid = '';
  searchForm.pco_status = '';
  pagination.current = 1;
  getCommentList();
};

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val;
  getCommentList();
};

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val;
  getCommentList();
};

// 审核状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 2:
      return 'info';
    case 3:
      return 'success';
    case 4:
      return 'danger';
    default:
      return 'info';
  }
};

// 审核状态文本
const getStatusText = (status) => {
  switch (status) {
    case 2:
      return '待审核';
    case 3:
      return '已通过';
    case 4:
      return '已拒绝';
    default:
      return '未知';
  }
};

// 审核评论
const handleAudit = async (row, status) => {
  try {
    await ElMessageBox.confirm(
      `确定要${status == 3 ? '通过' : '拒绝'}这条评论吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );
    
    const res = await request('/postcomment/update', {
      id: row.id,
      pco_status: status
    }, 'put');
    
    ElMessage.success('操作成功');
    getCommentList();
  } catch (error) {
    console.log(error);
  }
};

// 删除评论
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条评论吗？',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );
    
    const res = await request('/postcomment/destroy', {
      id: row.id
    }, 'delete');
    
    ElMessage.success('删除成功');
    getCommentList();
  } catch (error) {
    console.log(error);
  }
};

onMounted(() => {
  getPostList();
  getCommentList();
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

.audit-btn {
  background: #10b981;
  border: none;
}

.audit-btn:hover {
  background: #059669;
  transform: scale(1.05);
}

.reject-btn {
  background: #f59e0b;
  border: none;
}

.reject-btn:hover {
  background: #d97706;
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
.user-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.user-dialog :deep(.el-dialog__body) {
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