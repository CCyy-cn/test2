<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="植物名称">
              <el-input v-model="searchForm.smpgr_name" placeholder="请输入植物名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="所属分类">
              <el-select v-model="searchForm.gr_categoryid" placeholder="请选择所属分类" clearable>
                <el-option 
                  v-for="item in categoryOptions" 
                  :key="item.id" 
                  :label="item.vnzgc_name" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="所属区域">
              <el-select v-model="searchForm.gr_areaid" placeholder="请选择所属区域" clearable>
                <el-option 
                  v-for="item in areaOptions" 
                  :key="item.id" 
                  :label="item.ga_name" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.gr_status" placeholder="请选择状态" clearable>
                <el-option label="正常" :value="2" />
                <el-option label="维护中" :value="3" />
                <el-option label="已移除" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24" class="search-buttons">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 操作按钮区 -->
    <div class="action-area">
      <el-button type="primary" class="add-btn" @click="handleAdd">新增绿化信息</el-button>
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
        <el-table-column prop="smpgr_name" label="植物名称" min-width="150" />
        <el-table-column prop="vnzgc_name" label="所属分类" min-width="120" />
        <el-table-column prop="ga_name" label="所属区域" min-width="120" />
        <el-table-column prop="gr_status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.gr_status)" size="small">{{ getStatusText(row.gr_status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gr_temperature" label="适应温度" min-width="120" />
        <el-table-column prop="gr_light" label="光照要求" min-width="120" />
        <el-table-column prop="gr_difficulty" label="养护难度" min-width="100">
          <template #default="{ row }">
            {{ getDifficultyText(row.gr_difficulty) }}
          </template>
        </el-table-column>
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

    <!-- 绿化信息表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="800px"
      class="greenery-dialog"
      @close="handleDialogClose"
    >
      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-width="120px"
        class="dialog-form"
      >
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="植物名称" prop="smpgr_name">
              <el-input v-model="form.smpgr_name" placeholder="请输入植物名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属分类" prop="gr_categoryid">
              <el-select v-model="form.gr_categoryid" placeholder="请选择所属分类" style="width: 100%">
                <el-option 
                  v-for="item in categoryOptions" 
                  :key="item.id" 
                  :label="item.vnzgc_name" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="所属区域" prop="gr_areaid">
              <el-select v-model="form.gr_areaid" placeholder="请选择所属区域" style="width: 100%">
                <el-option 
                  v-for="item in areaOptions" 
                  :key="item.id" 
                  :label="item.ga_name" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="gr_status">
              <el-select v-model="form.gr_status" placeholder="请选择状态" style="width: 100%">
                <el-option label="正常" :value="2" />
                <el-option label="维护中" :value="3" />
                <el-option label="已移除" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="学名" prop="gr_scientificname">
              <el-input v-model="form.gr_scientificname" placeholder="请输入学名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="科属" prop="gr_family">
              <el-input v-model="form.gr_family" placeholder="请输入科属" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="适应温度" prop="gr_temperature">
              <el-input v-model="form.gr_temperature" placeholder="请输入适应温度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="光照要求" prop="gr_light">
              <el-input v-model="form.gr_light" placeholder="请输入光照要求" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="浇水频率" prop="gr_watering">
              <el-input v-model="form.gr_watering" placeholder="请输入浇水频率" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="养护难度" prop="gr_difficulty">
              <el-select v-model="form.gr_difficulty" placeholder="请选择养护难度" style="width: 100%">
                <el-option label="低" :value="2" />
                <el-option label="中" :value="3" />
                <el-option label="高" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="纬度" prop="gr_latitude">
              <el-input v-model="form.gr_latitude" placeholder="请输入纬度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经度" prop="gr_longitude">
              <el-input v-model="form.gr_longitude" placeholder="请输入经度" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="形态特征" prop="gr_characteristic">
          <el-input v-model="form.gr_characteristic" type="textarea" :rows="3" placeholder="请输入形态特征" />
        </el-form-item>
        <el-form-item label="生长习性" prop="gr_habitat">
          <el-input v-model="form.gr_habitat" type="textarea" :rows="3" placeholder="请输入生长习性" />
        </el-form-item>
        <el-form-item label="园林价值" prop="gr_value">
          <el-input v-model="form.gr_value" type="textarea" :rows="3" placeholder="请输入园林价值" />
        </el-form-item>
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="主图" prop="umngr_cover">
              <UploadImg v-model:imageUrl="form.umngr_cover" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="高清图集" prop="gr_imgs">
              <UploadManyImg v-model:imageUrl="form.gr_imgs" />
            </el-form-item>
          </el-col>
        </el-row>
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
  smpgr_name: '',
  gr_categoryid: null,
  gr_areaid: null,
  gr_status: null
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
const formType = ref(''); // add, edit, view

// 表单数据
const form = ref({
  id: null,
  smpgr_name: '',
  gr_categoryid: null,
  gr_areaid: null,
  gr_status: 2,
  gr_scientificname: '',
  gr_family: '',
  gr_characteristic: '',
  gr_habitat: '',
  gr_value: '',
  gr_temperature: '',
  gr_light: '',
  gr_watering: '',
  gr_difficulty: 2,
  umngr_cover: '',
  gr_imgs: [],
  gr_latitude: '',
  gr_longitude: ''
});

// 下拉选项
const categoryOptions = ref([]);
const areaOptions = ref([]);

// 表单验证规则
const rules = {
  smpgr_name: [{ required: true, message: '请输入植物名称', trigger: 'blur' }],
  gr_categoryid: [{ required: true, message: '请选择所属分类', trigger: 'change' }],
  gr_areaid: [{ required: true, message: '请选择所属区域', trigger: 'change' }],
  gr_status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  gr_scientificname: [{ required: true, message: '请输入学名', trigger: 'blur' }],
  gr_family: [{ required: true, message: '请输入科属', trigger: 'blur' }],
  gr_characteristic: [{ required: true, message: '请输入形态特征', trigger: 'blur' }],
  gr_habitat: [{ required: true, message: '请输入生长习性', trigger: 'blur' }],
  gr_value: [{ required: true, message: '请输入园林价值', trigger: 'blur' }],
  gr_temperature: [{ required: true, message: '请输入适应温度', trigger: 'blur' }],
  gr_light: [{ required: true, message: '请输入光照要求', trigger: 'blur' }],
  gr_watering: [{ required: true, message: '请输入浇水频率', trigger: 'blur' }],
  gr_difficulty: [{ required: true, message: '请选择养护难度', trigger: 'change' }],
  umngr_cover: [{ required: true, message: '请上传主图', trigger: 'blur' }]
};

// 表单引用
const formRef = ref(null);

// 获取数据列表
const fetchDataList = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current,
    ...searchForm
  };
  
  try {
    const res = await request('/greenery/index', params, 'get');
    tableData.value = res.data;
    pagination.total = res.total;
  } catch (error) {
    console.error('获取数据失败:', error);
  }
};

// 获取分类选项
const fetchCategoryOptions = async () => {
  try {
    const res = await request('/greenerycategory/index', { limit: 999 }, 'get');
    categoryOptions.value = res.data;
  } catch (error) {
    console.error('获取分类选项失败:', error);
  }
};

// 获取区域选项
const fetchAreaOptions = async () => {
  try {
    const res = await request('/greeneryarea/index', { limit: 999 }, 'get');
    areaOptions.value = res.data;
  } catch (error) {
    console.error('获取区域选项失败:', error);
  }
};

// 初始化数据
onMounted(() => {
  fetchDataList();
  fetchCategoryOptions();
  fetchAreaOptions();
});

// 状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 2: return 'success';
    case 3: return 'warning';
    case 4: return 'danger';
    default: return 'info';
  }
};

// 状态文字
const getStatusText = (status) => {
  switch (status) {
    case 2: return '正常';
    case 3: return '维护中';
    case 4: return '已移除';
    default: return '未知';
  }
};

// 养护难度文字
const getDifficultyText = (difficulty) => {
  switch (difficulty) {
    case 2: return '低';
    case 3: return '中';
    case 4: return '高';
    default: return '未知';
  }
};

// 处理查询
const handleSearch = () => {
  pagination.current = 1;
  fetchDataList();
};

// 重置查询
const resetSearch = () => {
  searchForm.smpgr_name = '';
  searchForm.gr_categoryid = null;
  searchForm.gr_areaid = null;
  searchForm.gr_status = null;
  pagination.current = 1;
  fetchDataList();
};

// 处理添加
const handleAdd = () => {
  dialogTitle.value = '新增绿化信息';
  formType.value = 'add';
  form.value = {
    id: null,
    smpgr_name: '',
    gr_categoryid: null,
    gr_areaid: null,
    gr_status: 2,
    gr_scientificname: '',
    gr_family: '',
    gr_characteristic: '',
    gr_habitat: '',
    gr_value: '',
    gr_temperature: '',
    gr_light: '',
    gr_watering: '',
    gr_difficulty: 2,
    umngr_cover: '',
    gr_imgs: [],
    gr_latitude: '',
    gr_longitude: ''
  };
  dialogVisible.value = true;
};

// 处理查看
const handleView = (row) => {
  dialogTitle.value = '查看绿化信息';
  formType.value = 'view';
  form.value = { ...row };
  dialogVisible.value = true;
};

// 处理编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑绿化信息';
  formType.value = 'edit';
  form.value = { ...row };
  dialogVisible.value = true;
};

// 处理删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除绿化信息 "${row.smpgr_name}" 吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request(`/greenery/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchDataList();
  } catch (error) {
    if (error != 'cancel') {
      console.error('删除失败:', error);
      ElMessage.error('删除失败');
    }
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value.validate();
    
    let res;
    if (formType.value == 'add') {
      res = await request('/greenery/store', form.value, 'post');
      ElMessage.success('新增成功');
    } else if (formType.value == 'edit') {
      res = await request(`/greenery/update?id=${form.value.id}`, form.value, 'put');
      ElMessage.success('更新成功');
    }
    
    dialogVisible.value = false;
    fetchDataList();
  } catch (error) {
    console.error('保存失败:', error);
    ElMessage.error('保存失败');
  }
};

// 关闭对话框
const handleDialogClose = () => {
  if (formRef.value) {
    formRef.value.clearValidate();
  }
};

// 分页大小变化
const handleSizeChange = (val) => {
  pagination.size = val;
  fetchDataList();
};

// 当前页变化
const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchDataList();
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
  justify-content: flex-end;
}

.add-btn {
  background: #4f46e5;
  border: none;
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.add-btn:hover {
  background: #4338ca;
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
.greenery-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.greenery-dialog :deep(.el-dialog__body) {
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