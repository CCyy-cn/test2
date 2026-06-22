<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="计划标题">
              <el-input v-model="searchForm.mp_title" placeholder="请输入计划标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="绿化名称">
              <el-select v-model="searchForm.mp_greeneryid" placeholder="请选择绿化" clearable>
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
            <el-form-item label="管理员">
              <el-select v-model="searchForm.mp_managerid" placeholder="请选择管理员" clearable>
                <el-option
                  v-for="item in managerList"
                  :key="item.id"
                  :label="item.vfzgm_nick"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.mp_status" placeholder="请选择状态" clearable>
                <el-option label="待执行" :value="2" />
                <el-option label="执行中" :value="3" />
                <el-option label="已完成" :value="4" />
                <el-option label="已取消" :value="5" />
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增计划</el-button>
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
        <el-table-column prop="smpgr_name" label="绿化名称" min-width="120" />
        <el-table-column prop="vfzgm_nick" label="管理员姓名" min-width="120" />
        <el-table-column prop="qeagm_phone" label="联系电话" min-width="130" />
        <el-table-column prop="mp_startdate" label="开始日期" min-width="120" />
        <el-table-column prop="mp_enddate" label="结束日期" min-width="120" />
        <el-table-column prop="mp_status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.mp_status)" size="small">{{ getStatusText(row.mp_status) }}</el-tag>
          </template>
        </el-table-column>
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

    <!-- 计划表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      class="plan-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="120px"
        class="dialog-form"
      >
        <el-form-item label="计划标题" prop="mp_title">
          <el-input v-model="form.mp_title" placeholder="请输入计划标题" />
        </el-form-item>
        <el-form-item label="绿化名称" prop="mp_greeneryid">
          <el-select v-model="form.mp_greeneryid" placeholder="请选择绿化" style="width: 100%">
            <el-option
              v-for="item in greeneryList"
              :key="item.id"
              :label="item.smpgr_name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="负责管理员" prop="mp_managerid">
          <el-select v-model="form.mp_managerid" placeholder="请选择管理员" style="width: 100%">
            <el-option
              v-for="item in managerList"
              :key="item.id"
              :label="item.vfzgm_nick"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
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
        <el-form-item label="维护内容" prop="mp_content">
          <el-input v-model="form.mp_content" type="textarea" :rows="4" placeholder="请输入维护内容" />
        </el-form-item>
        <el-form-item label="状态" prop="mp_status">
          <el-select v-model="form.mp_status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待执行" :value="2" />
            <el-option label="执行中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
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
    2: '待执行',
    3: '执行中',
    4: '已完成',
    5: '已取消'
  };
  return statusMap[status] || '未知';
};

const getStatusTagType = (status) => {
  const typeMap = {
    2: 'warning',
    3: 'info',
    4: 'success',
    5: 'danger'
  };
  return typeMap[status] || 'info';
};

// 响应式数据
const searchForm = reactive({
  mp_title: '',
  mp_greeneryid: '',
  mp_managerid: '',
  mp_status: ''
});

const tableData = ref([]);
const greeneryList = ref([]);
const managerList = ref([]);

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

const dialogVisible = ref(false);
const formRef = ref(null);
const formMode = ref('add'); // add 或 edit

const form = reactive({
  id: null,
  mp_title: '',
  mp_greeneryid: '',
  mp_managerid: '',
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

// 计算属性
const dialogTitle = computed(() => {
  return formMode.value == 'add' ? '新增维护计划' : '编辑维护计划';
});

// 方法
const fetchData = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current,
    ...searchForm
  };
  
  const res = await request('/maintenanceplan/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

const fetchGreeneryList = async () => {
  const res = await request('/greenery/index', { limit: 999 }, 'get');
  greeneryList.value = res.data;
};

const fetchManagerList = async () => {
  const res = await request('/greenerymanager/index', { limit: 999 }, 'get');
  managerList.value = res.data;
};

const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

const resetSearch = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = '';
  });
  pagination.current = 1;
  fetchData();
};

const handleSizeChange = (val) => {
  pagination.size = val;
  fetchData();
};

const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchData();
};

const handleAdd = () => {
  formMode.value = 'add';
  Object.keys(form).forEach(key => {
    if (key != 'id') {
      form[key] = key == 'mp_status' ? 2 : '';
    } else {
      form[key] = null;
    }
  });
  dialogVisible.value = true;
};

const handleView = (row) => {
  Object.assign(form, row);
  formMode.value = 'view';
  dialogVisible.value = true;
};

const handleEdit = (row) => {
  Object.assign(form, row);
  formMode.value = 'edit';
  dialogVisible.value = true;
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除计划 "${row.mp_title}" 吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request(`/maintenanceplan/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    console.error('删除失败:', error);
  }
};

const submitForm = async () => {
  try {
    await formRef.value.validate();
    
    if (formMode.value == 'add') {
      await request('/maintenanceplan/store', form, 'post');
    } else {
      await request(`/maintenanceplan/update?id=${form.id}`, form, 'put');
    }
    
    ElMessage.success('操作成功');
    dialogVisible.value = false;
    fetchData();
  } catch (error) {
    console.error('操作失败:', error);
  }
};

const handleDialogClose = () => {
  if (formRef.value) {
    formRef.value.clearValidate();
  }
};

// 初始化
onMounted(() => {
  fetchGreeneryList();
  fetchManagerList();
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
.plan-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.plan-dialog :deep(.el-dialog__body) {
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
