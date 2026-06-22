<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="绿化ID">
              <el-select v-model="searchForm.bh_greeneryid" placeholder="请选择绿化" clearable>
                <el-option
                  v-for="item in greeneryList"
                  :key="item.id"
                  :label="item.smpgr_name"
                  :value="item.id"
                />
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
      <el-button type="danger" class="delete-btn" @click="handleBatchDelete">批量删除</el-button>
    </div>

    <!-- 数据表格区 -->
    <div class="table-area">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        class="custom-table"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column prop="smpgr_name" label="绿化名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="username" label="用户信息" min-width="120">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :src="row.useravatar" size="small" class="user-avatar" />
              <span>{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="浏览时间" min-width="160" />
        <el-table-column label="操作" width="120" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <div class="action-buttons">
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

// 绿化列表
const greeneryList = ref([]);

// 表格数据
const tableData = ref([]);
const selectedRows = ref([]);

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 搜索表单
const searchForm = reactive({
  bh_greeneryid: ''
});

// 初始化数据
onMounted(() => {
  fetchGreeneryList();
  fetchData();
});

// 获取绿化列表
const fetchGreeneryList = async () => {
  try {
    const res = await request('/greenery/index', { limit: 999 }, 'get');
    greeneryList.value = res.data;
  } catch (error) {
    console.error('获取绿化列表失败:', error);
  }
};

// 获取数据
const fetchData = async () => {
  try {
    const params = {
      limit: pagination.size,
      pg: pagination.current
    };
    
    // 添加查询条件
    if (searchForm.bh_greeneryid) {
      params.bh_greeneryid = searchForm.bh_greeneryid;
    }
    
    const res = await request('/browsehistory/index', params, 'get');
    tableData.value = res.data;
    pagination.total = res.total || 0;
  } catch (error) {
    console.error('获取数据失败:', error);
  }
};

// 处理搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.bh_greeneryid = '';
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

// 处理表格选择变化
const handleSelectionChange = (val) => {
  selectedRows.value = val;
};

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length == 0) {
    ElMessage.warning('请至少选择一条记录');
    return;
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除这 ${selectedRows.value.length} 条浏览历史吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    const ids = selectedRows.value.map(row => row.id);
    for (const id of ids) {
      await request(`/browsehistory/destroy?id=${id}`, {}, 'delete');
    }

    ElMessage.success('批量删除成功');
    fetchData();
    selectedRows.value = [];
  } catch (error) {
    if (error != 'cancel') {
      console.error('批量删除失败:', error);
      ElMessage.error('批量删除失败');
    }
  }
};

// 处理删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条浏览历史吗？',
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    await request(`/browsehistory/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error != 'cancel') {
      console.error('删除失败:', error);
      ElMessage.error('删除失败');
    }
  }
};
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
  justify-content: flex-start;
}

.delete-btn {
  background: #ef4444;
  border: none;
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background: #dc2626;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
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

/* 用户信息样式 */
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  width: 24px !important;
  height: 24px !important;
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
</style>