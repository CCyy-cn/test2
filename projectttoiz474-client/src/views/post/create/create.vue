<template>
  <div class="post-create-container">
    <div class="form-wrapper">
      <h2 class="page-title">发布交流帖子</h2>
      
      <el-form 
        ref="postFormRef" 
        :model="postData" 
        label-position="top"
        class="post-form"
      >
        <!-- 标题输入 -->
        <el-form-item 
          label="帖子标题" 
          prop="jiipo_title"
          :rules="[{ required: true, message: '请输入帖子标题', trigger: 'blur' }]"
        >
          <el-input
            v-model="postData.jiipo_title"
            placeholder="请输入帖子标题（最多50字）"
            maxlength="50"
            show-word-limit
            clearable
          />
        </el-form-item>

        <!-- 封面图上传 -->
        <el-form-item 
          label="封面图片" 
          prop="po_cover"
          :rules="[{ required: true, message: '请上传封面图片', trigger: 'change' }]"
        >
          <UploadImg v-model:imageUrl="postData.po_cover" />
          <div class="upload-tip">建议尺寸：800×400px，支持jpg/png格式</div>
        </el-form-item>

        <!-- 状态选择 -->
        <el-form-item 
          label="帖子状态" 
          prop="po_status"
          :rules="[{ required: true, message: '请选择帖子状态', trigger: 'change' }]"
        >
          <el-select 
            v-model="postData.po_status" 
            placeholder="请选择帖子状态"
            style="width: 100%"
          >
            <el-option :label="'正常'" :value="2" />
            <el-option :label="'已删除'" :value="3" />
            <el-option :label="'违规屏蔽'" :value="4" />
          </el-select>
        </el-form-item>

        <!-- 内容编辑器 -->
        <el-form-item 
          label="帖子内容" 
          prop="po_content"
          :rules="[{ required: true, message: '请输入帖子内容', trigger: 'blur' }]"
        >
          <WangEditor 
            height="400px" 
            v-model:value="postData.po_content" 
          />
        </el-form-item>

        <!-- 提交按钮 -->
        <div class="form-actions">
          <el-button 
            type="primary" 
            size="large"
            @click="handleSubmit"
            :loading="submitting"
          >
            {{ submitting ? '发布中...' : '立即发布' }}
          </el-button>
          <el-button 
            size="large"
            @click="goBack"
          >
            返回
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
// 固定引入只能增加不能减少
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

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute,useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from "echarts"; // echarts图表 需要时直接使用
import "@/utils/echarts-wordcloud.min.js" // 词云图组件，有词云图组件在引入
  
const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

/**
全局组件可直接使用：
富文本编辑：<WangEditor height="400px" v-model:value="字段名称" />
单图上传：<UploadImg  v-model:imageUrl="字段名称" />
多图上传：<UploadManyImg  v-model:imageUrl="字段名称" />
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/

/**
 * 
  {
    id:'',
    user_name:''
  }
 */
const userInfo = globalStore.userInfo

const postFormRef = ref(null);
const submitting = ref(false);

// 初始化表单数据
const postData = reactive({
  jiipo_title: '',
  po_cover: '',
  po_status: 2, // 默认正常状态
  po_content: ''
});

const goBack = () => {
  router.push({ path: '/post/index', query: {} });
};

const handleSubmit = async () => {
  if (!postFormRef.value) return;
  
  try {
    await postFormRef.value.validate();
    
    submitting.value = true;
    
    // 构造提交数据
    const submitData = {
      jiipo_title: postData.jiipo_title,
      po_cover: postData.po_cover,
      po_status: postData.po_status,
      po_content: postData.po_content,
      userid: userInfo.id
    };
    
    const res = await request('/post/store', submitData, 'post');
    
    ElMessage.success('发布成功！');
    
    // 跳转到详情页
    router.push({ 
      path: '/post/detail', 
      query: { id: res.id } 
    });
    
  } catch (error) {
    console.error('发布失败:', error);
    ElMessage.error('发布失败，请稍后重试');
  } finally {
    submitting.value = false;
  }
};

onMounted(async () => {
  // 页面加载时确保用户已登录
  if (!userInfo.id) {
    ElMessage.warning('请先登录');
    router.push({ path: '/login' });
  }
});
</script>

<style scoped>
.post-create-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  padding: 40px 20px;
}

.form-wrapper {
  max-width: 800px;
  margin: 0 auto;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
  padding: 40px;
  position: relative;
  overflow: hidden;
}

.form-wrapper::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6px;
  background: linear-gradient(90deg, #409eff, #53a8ff);
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 32px;
  text-align: center;
  position: relative;
}

.page-title::after {
  content: '';
  display: block;
  width: 60px;
  height: 4px;
  background: #409eff;
  margin: 12px auto 0;
  border-radius: 2px;
}

.post-form {
  width: 100%;
}

.upload-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #666;
  line-height: 1.4;
}

.form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid #eee;
}

.el-form-item {
  margin-bottom: 28px;
}

.el-form-item__label {
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  font-size: 14px;
}

.el-input,
.el-select {
  width: 100%;
}

:deep(.w-e-text-container) {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

:deep(.w-e-toolbar) {
  border-top-left-radius: 4px;
  border-top-right-radius: 4px;
}

@media (max-width: 768px) {
  .form-wrapper {
    padding: 24px 16px;
    margin: 0 10px;
  }
  
  .page-title {
    font-size: 24px;
    margin-bottom: 24px;
  }
  
  .form-actions {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
