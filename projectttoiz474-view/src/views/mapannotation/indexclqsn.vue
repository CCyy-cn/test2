<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="关联绿化">
              <el-select v-model="searchForm.ma_greeneryid" placeholder="请选择关联绿化" clearable>
                <el-option 
                  v-for="item in greeneryOptions" 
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增标注</el-button>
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
        <el-table-column prop="ma_label" label="标注标签" min-width="150" />
        <el-table-column prop="ma_latitude" label="纬度" min-width="120" />
        <el-table-column prop="ma_longitude" label="经度" min-width="120" />
        <el-table-column prop="smpgr_name" label="关联绿化" min-width="150" />
        <el-table-column prop="cd" label="创建时间" min-width="160" />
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

    <!-- 标注表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="520px"
      class="annotation-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="100px"
        class="dialog-form"
      >
        <el-form-item label="关联绿化" prop="ma_greeneryid">
          <el-select v-model="form.ma_greeneryid" placeholder="请选择关联绿化" style="width: 100%">
            <el-option 
              v-for="item in greeneryOptions" 
              :key="item.id" 
              :label="item.smpgr_name" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="纬度" prop="ma_latitude">
          <el-input v-model="form.ma_latitude" placeholder="请输入纬度" />
        </el-form-item>
        <el-form-item label="经度" prop="ma_longitude">
          <el-input v-model="form.ma_longitude" placeholder="请输入经度" />
        </el-form-item>
        <el-form-item label="标注标签" prop="ma_label">
          <el-input v-model="form.ma_label" placeholder="请输入标注标签" />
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
  ma_greeneryid: ''
});

const tableData = ref([]);
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

const dialogVisible = ref(false);
const dialogTitle = ref('');
const formRef = ref();

// 表单数据
const form = reactive({
  id: null,
  ma_greeneryid: '',
  ma_latitude: '',
  ma_longitude: '',
  ma_label: ''
});

// 绿化选项
const greeneryOptions = ref([]);

// 表单验证规则
const rules = {
  ma_greeneryid: [
    { required: true, message: '请选择关联绿化', trigger: 'change' }
  ],
  ma_latitude: [
    { required: true, message: '请输入纬度', trigger: 'blur' }
  ],
  ma_longitude: [
    { required: true, message: '请输入经度', trigger: 'blur' }
  ],
  ma_label: [
    { required: true, message: '请输入标注标签', trigger: 'blur' }
  ]
};

// 获取数据列表
const getDataList = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加查询条件
  if (searchForm.ma_greeneryid) {
    params.ma_greeneryid = searchForm.ma_greeneryid;
  }
  
  const res = await request('/mapannotation/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 获取绿化选项
const getGreeneryOptions = async () => {
  const res = await request('/greenery/index', { limit: 999 }, 'get');
  greeneryOptions.value = res.data;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  getDataList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.ma_greeneryid = '';
  pagination.current = 1;
  getDataList();
};

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val;
  getDataList();
};

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val;
  getDataList();
};

// 打开新增对话框
const handleAdd = () => {
  dialogTitle.value = '新增标注';
  Object.assign(form, {
    id: null,
    ma_greeneryid: '',
    ma_latitude: '',
    ma_longitude: '',
    ma_label: ''
  });
  dialogVisible.value = true;
};

// 打开编辑对话框
const handleEdit = (row) => {
  dialogTitle.value = '编辑标注';
  Object.assign(form, {
    id: row.id,
    ma_greeneryid: row.ma_greeneryid,
    ma_latitude: row.ma_latitude,
    ma_longitude: row.ma_longitude,
    ma_label: row.ma_label
  });
  dialogVisible.value = true;
};

// 打开查看对话框
const handleView = (row) => {
  dialogTitle.value = '查看标注';
  Object.assign(form, {
    id: row.id,
    ma_greeneryid: row.ma_greeneryid,
    ma_latitude: row.ma_latitude,
    ma_longitude: row.ma_longitude,
    ma_label: row.ma_label
  });
  dialogVisible.value = true;
  // 查看模式下禁用表单
  setTimeout(() => {
    const inputs = document.querySelectorAll('.dialog-form .el-input__wrapper');
    inputs.forEach(input => {
      input.style.pointerEvents = 'none';
      input.style.opacity = '0.6';
    });
    const selects = document.querySelectorAll('.dialog-form .el-select');
    selects.forEach(select => {
      select.style.pointerEvents = 'none';
      select.style.opacity = '0.6';
    });
  }, 0);
};

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate();
    
    if (form.id) {
      // 更新
      await request('/mapannotation/update?id=' + form.id, form, 'put');
    } else {
      // 新增
      await request('/mapannotation/store', form, 'post');
    }
    
    ElMessage.success('操作成功');
    dialogVisible.value = false;
    getDataList();
  } catch (error) {
    console.error('提交失败:', error);
  }
};

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条记录吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/mapannotation/destroy?id=' + row.id, {}, 'delete');
    ElMessage.success('删除成功');
    getDataList();
  } catch (error) {
    console.error('删除失败:', error);
  }
};

// 关闭对话框
const handleDialogClose = () => {
  dialogVisible.value = false;
  // 恢复表单位置事件
  setTimeout(() => {
    const inputs = document.querySelectorAll('.dialog-form .el-input__wrapper');
    inputs.forEach(input => {
      input.style.pointerEvents = '';
      input.style.opacity = '';
    });
    const selects = document.querySelectorAll('.dialog-form .el-select');
    selects.forEach(select => {
      select.style.pointerEvents = '';
      select.style.opacity = '';
    });
  }, 0);
};

// 初始化
onMounted(() => {
  getGreeneryOptions();
  getDataList();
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
.annotation-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.annotation-dialog :deep(.el-dialog__body) {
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