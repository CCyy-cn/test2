<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="计划标题">
              <el-input v-model="searchForm.mp_title" placeholder="请输入计划标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="绿化ID">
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增维护计划</el-button>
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
        <el-table-column prop="vfzgm_nick" label="负责人" min-width="100" />
        <el-table-column prop="qeagm_phone" label="联系电话" min-width="120" />
        <el-table-column prop="mp_startdate" label="开始日期" min-width="120" />
        <el-table-column prop="mp_enddate" label="结束日期" min-width="120" />
        <el-table-column prop="mp_status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.mp_status)" size="small">{{ getStatusText(row.mp_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="mp_content" label="维护内容" min-width="200" show-overflow-tooltip />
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

    <!-- 维护计划表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      class="maintenance-plan-dialog"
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
        <el-form-item label="绿化选择" prop="mp_greeneryid">
          <el-select v-model="form.mp_greeneryid" placeholder="请选择绿化" style="width: 100%">
            <el-option 
              v-for="item in greeneryList" 
              :key="item.id" 
              :label="item.smpgr_name" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="负责管理员">
          <el-input v-model="currentManagerInfo.vfzgm_nick" disabled placeholder="当前管理员" />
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

// 状态映射
const statusMap = {
  2: { text: '待执行', type: 'info' },
  3: { text: '执行中', type: 'warning' },
  4: { text: '已完成', type: 'success' },
  5: { text: '已取消', type: 'danger' }
};

// 绿化列表
const greeneryList = ref([]);
// 当前管理员信息
const currentManagerInfo = ref({});

// 搜索表单
const searchForm = reactive({
  mp_title: '',
  mp_greeneryid: '',
  mp_status: ''
});

// 表格数据
const tableData = ref([]);
// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 弹窗控制
const dialogVisible = ref(false);
const dialogTitle = ref('');
const formType = ref(''); // add, edit, view
const formRef = ref();

// 表单数据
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

// 表单验证规则
const rules = {
  mp_title: [
    { required: true, message: '请输入计划标题', trigger: 'blur' }
  ],
  mp_greeneryid: [
    { required: true, message: '请选择绿化', trigger: 'change' }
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

// 获取状态标签类型
const getStatusTagType = (status) => {
  return statusMap[status]?.type || 'info';
};

// 获取状态文本
const getStatusText = (status) => {
  return statusMap[status]?.text || '未知';
};

// 获取绿化列表
const fetchGreeneryList = async () => {
  const res = await request('/greenery/index', { limit: 999 }, 'get');
  greeneryList.value = res.data;
};

// 获取当前管理员信息
const fetchCurrentManagerInfo = async () => {
  const res = await request('/greenerymanager/index', { uid: userInfo.id }, 'get');
  if (res.data && res.data.length > 0) {
    currentManagerInfo.value = res.data[0];
    // 设置表单中的管理员ID
    form.mp_managerid = res.data[0].id;
  }
};

// 获取数据列表
const fetchDataList = async () => {
  const query = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加搜索条件
  if (searchForm.mp_title) {
    query.mp_title = searchForm.mp_title;
  }
  if (searchForm.mp_greeneryid) {
    query.mp_greeneryid = searchForm.mp_greeneryid;
  }
  if (searchForm.mp_status) {
    query.mp_status = searchForm.mp_status;
  }

  const res = await request('/maintenanceplan/index', query, 'get');
  tableData.value = res.data;
  pagination.total = res.total || 0;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchDataList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.mp_title = '';
  searchForm.mp_greeneryid = '';
  searchForm.mp_status = '';
  pagination.current = 1;
  fetchDataList();
};

// 处理分页大小变化
const handleSizeChange = (val) => {
  pagination.current = 1;
  pagination.size = val;
  fetchDataList();
};

// 处理当前页变化
const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchDataList();
};

// 新增
const handleAdd = () => {
  Object.assign(form, {
    id: null,
    mp_title: '',
    mp_greeneryid: '',
    mp_managerid: currentManagerInfo.value.id,
    mp_startdate: '',
    mp_enddate: '',
    mp_content: '',
    mp_status: 2
  });
  formType.value = 'add';
  dialogTitle.value = '新增维护计划';
  dialogVisible.value = true;
};

// 编辑
const handleEdit = (row) => {
  Object.assign(form, { ...row });
  formType.value = 'edit';
  dialogTitle.value = '编辑维护计划';
  dialogVisible.value = true;
};

// 查看
const handleView = (row) => {
  Object.assign(form, { ...row });
  formType.value = 'view';
  dialogTitle.value = '查看维护计划';
  dialogVisible.value = true;
};

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除维护计划 "${row.mp_title}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    await request(`/maintenanceplan/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchDataList();
  } catch (error) {
    // 取消删除
  }
};

// 提交表单
const submitForm = async () => {
  if (formType.value == 'view') {
    dialogVisible.value = false;
    return;
  }

  if (!formRef.value) {
    return;
  }

  await formRef.value.validate();

  try {
    if (formType.value == 'add') {
      // 创建时确保管理员ID为当前管理员
      const submitData = { ...form };
      submitData.mp_managerid = currentManagerInfo.value.id;
      await request('/maintenanceplan/store', submitData, 'post');
      ElMessage.success('计划保存成功');
    } else if (formType.value == 'edit') {
      await request(`/maintenanceplan/update?id=${form.id}`, form, 'put');
      ElMessage.success('计划更新成功');
    }
    
    dialogVisible.value = false;
    fetchDataList();
  } catch (error) {
    ElMessage.error('操作失败');
  }
};

// 关闭弹窗
const handleDialogClose = () => {
  formRef.value?.clearValidate();
  dialogVisible.value = false;
};

onMounted(async () => {
  await Promise.all([
    fetchGreeneryList(),
    fetchCurrentManagerInfo()
  ]);
  fetchDataList();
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
.maintenance-plan-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.maintenance-plan-dialog :deep(.el-dialog__body) {
  padding: 0 24px 24px;
}

.dialog-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #334155;
}

.dialog-form :deep(.el-input__wrapper),
.dialog-form :deep(.el-select__wrapper),
.dialog-form :deep(.el-textarea__inner),
.dialog-form :deep(.el-date-editor) {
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
