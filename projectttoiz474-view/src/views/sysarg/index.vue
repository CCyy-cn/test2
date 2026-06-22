<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="配置键名">
              <el-input v-model="searchForm.confkey" placeholder="请输入配置键名" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="配置类型">
              <el-select v-model="searchForm.conftype" placeholder="请选择配置类型" clearable>
                <el-option label="字符串" value="string" />
                <el-option label="数字" value="number" />
                <el-option label="布尔值" value="boolean" />
                <el-option label="JSON数据" value="json" />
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增参数</el-button>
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
        <el-table-column prop="confkey" label="配置键名" min-width="150" />
        <el-table-column prop="confname" label="配置名称" min-width="150" />
        <el-table-column prop="confvalue" label="配置值" min-width="200" show-overflow-tooltip />
        <el-table-column prop="conftype" label="配置类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.conftype)" size="small">{{ getTypeText(row.conftype) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="confdesc" label="配置描述" min-width="180" show-overflow-tooltip />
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

    <!-- 参数表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      class="param-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="配置键名" prop="confkey">
          <el-input v-model="form.confkey" placeholder="请输入配置键名" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="配置名称" prop="confname">
          <el-input v-model="form.confname" placeholder="请输入配置名称" />
        </el-form-item>
        <el-form-item label="配置值" prop="confvalue">
          <el-input v-model="form.confvalue" type="textarea" :rows="4" placeholder="请输入配置值" />
        </el-form-item>
        <el-form-item label="配置类型" prop="conftype">
          <el-select v-model="form.conftype" placeholder="请选择配置类型" style="width: 100%">
            <el-option label="字符串" value="string" />
            <el-option label="数字" value="number" />
            <el-option label="布尔值" value="boolean" />
            <el-option label="JSON数据" value="json" />
          </el-select>
        </el-form-item>
        <el-form-item label="配置描述" prop="confdesc">
          <el-input v-model="form.confdesc" type="textarea" :rows="3" placeholder="请输入配置描述" />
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
  confkey: '',
  conftype: ''
});

// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表格数据
const tableData = ref([]);

// 对话框控制
const dialogVisible = ref(false);
const dialogTitle = ref('');
const formMode = ref(''); // 'add', 'edit', 'view'

// 表单数据
const form = reactive({
  id: null,
  confkey: '',
  confname: '',
  confvalue: '',
  conftype: '',
  confdesc: ''
});

// 表单引用
const formRef = ref();

// 表单验证规则
const rules = {
  confkey: [
    { required: true, message: '请输入配置键名', trigger: 'blur' }
  ],
  confname: [
    { required: true, message: '请输入配置名称', trigger: 'blur' }
  ],
  confvalue: [
    { required: true, message: '请输入配置值', trigger: 'blur' }
  ],
  conftype: [
    { required: true, message: '请选择配置类型', trigger: 'change' }
  ],
  confdesc: [
    { required: true, message: '请输入配置描述', trigger: 'blur' }
  ]
};

// 获取数据列表
const fetchData = async () => {
  try {
    const params = {
      limit: pagination.size,
      pg: pagination.current,
      ...searchForm
    };
    
    const res = await request('/sysarg/index', params, 'get');
    tableData.value = res.data || [];
    pagination.total = res.total || 0;
  } catch (error) {
    console.error('获取数据失败:', error);
    ElMessage.error('获取数据失败');
  }
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.confkey = '';
  searchForm.conftype = '';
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

// 新增
const handleAdd = () => {
  Object.assign(form, {
    id: null,
    confkey: '',
    confname: '',
    confvalue: '',
    conftype: '',
    confdesc: ''
  });
  dialogTitle.value = '新增系统参数';
  formMode.value = 'add';
  dialogVisible.value = true;
  nextTick(() => {
    if (formRef.value) {
      formRef.value.clearValidate();
    }
  });
};

// 编辑
const handleEdit = (row) => {
  Object.assign(form, { ...row });
  dialogTitle.value = '编辑系统参数';
  formMode.value = 'edit';
  dialogVisible.value = true;
  nextTick(() => {
    if (formRef.value) {
      formRef.value.clearValidate();
    }
  });
};

// 查看
const handleView = (row) => {
  Object.assign(form, { ...row });
  dialogTitle.value = '查看系统参数';
  formMode.value = 'view';
  dialogVisible.value = true;
};

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确认删除配置 "${row.confname}" 吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    });

    await request(`/sysarg/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error != 'cancel') {
      console.error('删除失败:', error);
      ElMessage.error('删除失败');
    }
  }
};

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return;

  try {
    await formRef.value.validate();
    
    let res;
    if (formMode.value == 'add') {
      res = await request('/sysarg/store', form, 'post');
      ElMessage.success('新增成功');
    } else if (formMode.value == 'edit') {
      res = await request(`/sysarg/update?id=${form.id}`, form, 'put');
      ElMessage.success('更新成功');
    }
    
    dialogVisible.value = false;
    fetchData();
  } catch (error) {
    console.error('提交失败:', error);
    if (error.message) {
      ElMessage.error(error.message);
    } else {
      ElMessage.error('提交失败');
    }
  }
};

// 关闭对话框
const handleDialogClose = () => {
  dialogVisible.value = false;
};

// 获取配置类型标签类型
const getTypeTagType = (type) => {
  switch (type) {
    case 'string':
      return 'info';
    case 'number':
      return 'success';
    case 'boolean':
      return 'warning';
    case 'json':
      return 'info';
    default:
      return 'info';
  }
};

// 获取配置类型文本
const getTypeText = (type) => {
  switch (type) {
    case 'string':
      return '字符串';
    case 'number':
      return '数字';
    case 'boolean':
      return '布尔值';
    case 'json':
      return 'JSON数据';
    default:
      return type;
  }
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
.param-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.param-dialog :deep(.el-dialog__body) {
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
