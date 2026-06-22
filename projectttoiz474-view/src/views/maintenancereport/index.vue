<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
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

    <!-- 操作按钮区 -->
    <div class="action-area">
      <el-button type="primary" class="add-btn" @click="handleAdd">新增报告</el-button>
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
        <el-table-column prop="mp_title" label="关联计划" min-width="150" />
        <el-table-column prop="mr_content" label="报告内容" min-width="200" />
        <el-table-column prop="mr_status" label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.mr_status)" size="small">{{ getStatusText(row.mr_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="mr_feedback" label="审核意见" min-width="150" />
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

    <!-- 报告表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      class="report-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="关联计划" prop="mr_planid">
          <el-select v-model="form.mr_planid" placeholder="请选择关联计划" style="width: 100%" :disabled="!!form.id">
            <el-option
              v-for="item in planOptions"
              :key="item.id"
              :label="item.mp_title"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="报告内容" prop="mr_content">
          <el-input v-model="form.mr_content" type="textarea" :rows="4" placeholder="请输入报告内容" />
        </el-form-item>
        <el-form-item label="现场照片" prop="mr_imgs">
          <UploadManyImg v-model:imageUrl="form.mr_imgs" />
        </el-form-item>
        <el-form-item label="审核状态" prop="mr_status" v-if="form.id">
          <el-select v-model="form.mr_status" placeholder="请选择审核状态" style="width: 100%">
            <el-option label="待审核" :value="2" />
            <el-option label="已通过" :value="3" />
            <el-option label="需修改" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核意见" prop="mr_feedback" v-if="form.id && form.mr_status != 2">
          <el-input v-model="form.mr_feedback" type="textarea" :rows="3" placeholder="请输入审核意见" />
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

// 状态映射
const statusMap = {
  2: { text: '待审核', type: 'warning' },
  3: { text: '已通过', type: 'success' },
  4: { text: '需修改', type: 'danger' }
};

// 计算状态标签类型
const getStatusTagType = (status) => {
  return statusMap[status].type || 'info';
};

// 计算状态文本
const getStatusText = (status) => {
  return statusMap[status].text || '未知';
};

// 表单验证规则
const rules = {
  mr_planid: [{ required: true, message: '请选择关联计划', trigger: 'change' }],
  mr_content: [{ required: true, message: '请输入报告内容', trigger: 'blur' }]
};

// 响应式数据
const searchForm = reactive({
  mr_planid: '',
  mr_status: ''
});

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

const tableData = ref([]);
const dialogVisible = ref(false);
const formRef = ref();
const planOptions = ref([]);

// 表单数据
const form = reactive({
  id: null,
  mr_planid: '',
  mr_content: '',
  mr_imgs: [],
  mr_feedback: '',
  mr_status: 2
});

// 计算对话框标题
const dialogTitle = computed(() => {
  return form.id ? '编辑维护报告' : '新增维护报告';
});

// 获取维护计划选项
const getPlanOptions = async () => {
  const res = await request('/maintenanceplan/index', {
    limit: 999
  }, 'get');
  planOptions.value = res.data;
};

// 获取数据列表
const getDataList = async () => {
  const query = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加查询条件
  if (searchForm.mr_planid) {
    query.mr_planid = searchForm.mr_planid;
  }
  if (searchForm.mr_status) {
    query.mr_status = searchForm.mr_status;
  }
  
  const res = await request('/maintenancereport/index', query, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 处理搜索
const handleSearch = () => {
  pagination.current = 1;
  getDataList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.mr_planid = '';
  searchForm.mr_status = '';
  pagination.current = 1;
  getDataList();
};

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.size = val;
  getDataList();
};

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.current = val;
  getDataList();
};

// 处理新增
const handleAdd = () => {
  Object.assign(form, {
    id: null,
    mr_planid: '',
    mr_content: '',
    mr_imgs: [],
    mr_feedback: '',
    mr_status: 2
  });
  dialogVisible.value = true;
};

// 处理查看
const handleView = (row) => {
  Object.assign(form, { ...row });
  dialogVisible.value = true;
};

// 处理编辑
const handleEdit = (row) => {
  Object.assign(form, { ...row });
  dialogVisible.value = true;
};

// 处理删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除维护报告 "${row.mp_title}" 吗？`, '确认删除', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request(`/maintenancereport/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    getDataList();
  } catch (error) {
    console.error('删除失败:', error);
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate();
    
    const formData = { ...form };
    // 如果是编辑状态且不是待审核状态，保留审核意见
    if (!formData.id) {
      formData.mr_feedback = '';
    }
    
    if (formData.id) {
      await request(`/maintenancereport/update?id=${formData.id}`, formData, 'put');
      ElMessage.success('更新成功');
    } else {
      await request('/maintenancereport/store', formData, 'post');
      ElMessage.success('报告提交成功，请等待审核');
    }
    
    dialogVisible.value = false;
    getDataList();
  } catch (error) {
    console.error('提交失败:', error);
  }
};

// 处理对话框关闭
const handleDialogClose = () => {
  formRef.value.clearValidate();
};

// 初始化
onMounted(async () => {
  await getPlanOptions();
  await getDataList();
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
.report-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.report-dialog :deep(.el-dialog__body) {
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
