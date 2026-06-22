<template>
  <div class="feedback-page">
    <!-- 提交反馈区域 -->
    <div class="feedback-form-section">
      <h2 class="section-title">提交留言反馈</h2>
      <el-form
        ref="feedbackFormRef"
        :model="feedbackForm"
        label-width="100px"
        class="feedback-form"
      >
        <el-form-item label="反馈内容" prop="fb_content">
          <el-input
            v-model="feedbackForm.fb_content"
            type="textarea"
            :rows="5"
            placeholder="请详细描述您的问题或建议..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="联系方式" prop="fb_contact">
          <el-input
            v-model="feedbackForm.fb_contact"
            placeholder="请输入邮箱或手机号，便于我们联系您"
            maxlength="100"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            native-type="button"
            :loading="submitting"
            class="submit-btn"
            @click="submitFeedback"
          >
            提交反馈
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="divider"></div>

    <!-- 历史反馈列表 -->
    <div class="feedback-list-section">
      <h2 class="section-title">我的历史反馈</h2>
      <div v-if="feedbackList.length == 0" class="empty-state">
        <img
          src="https://cdn-icons-png.flaticon.com/512/3096/3096673.png"
          alt="无反馈"
          class="empty-icon"
        />
        <p>暂无任何反馈记录</p>
      </div>

      <div v-else class="feedback-list">
        <div
          v-for="item in feedbackList"
          :key="item.id"
          class="feedback-item"
        >
          <div class="feedback-header">
            <div class="user-info">
              <img
                v-if="item.useravatar"
                :src="item.useravatar"
                alt="头像"
                class="avatar"
              />
              <div v-else class="avatar-placeholder">
                {{ item.username || 'U' }}
              </div>
              <span class="username">{{ item.username }}</span>
            </div>
            <span class="status-badge" :class="getStatusClass(item.fb_status)">
              {{ getStatusText(item.fb_status) }}
            </span>
          </div>

          <div class="feedback-content">
            {{ item.fb_content }}
          </div>

          <div class="feedback-meta">
            <span class="time">{{ item.cd }}</span>
            <span v-if="item.fb_reply" class="reply-label">已回复</span>
          </div>

          <div v-if="item.fb_reply" class="admin-reply">
            <div class="reply-header">管理员回复：</div>
            <div class="reply-content">{{ item.fb_reply }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  nextTick,
  ref,
  onMounted
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { ElMessage } from 'element-plus'

const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 表单数据
const feedbackForm = ref({
  fb_content: '',
  fb_contact: ''
});

const submitting = ref(false);
const feedbackList = ref([]);
const feedbackFormRef = ref(null);

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    2: '未处理',
    3: '已回复',
    4: '已关闭'
  };
  return map[status] || '未知';
};

// 获取状态样式类
const getStatusClass = (status) => {
  const map = {
    2: 'status-pending',
    3: 'status-replied',
    4: 'status-closed'
  };
  return map[status] || '';
};

// 提交反馈
const submitFeedback = async () => {
  if (!feedbackForm.value.fb_content) {
    ElMessage.warning('请输入反馈内容');
    return;
  }
  if (!feedbackForm.value.fb_contact) {
    ElMessage.warning('请输入联系方式');
    return;
  }

  submitting.value = true;
  try {
    const data = {
      fb_content: feedbackForm.value.fb_content,
      fb_contact: feedbackForm.value.fb_contact,
      fb_reply: '', // 初始为空
      fb_status: 2 // 默认未处理
    };

    const res = await request('/feedback/store', data, 'post');
    ElMessage.success('反馈已提交');
    
    // 重置表单
    feedbackForm.value.fb_content = '';
    feedbackForm.value.fb_contact = '';
    await nextTick();
    feedbackFormRef.value?.clearValidate();
    
    // 刷新列表
    await loadFeedbackList();
  } catch (error) {
    ElMessage.error('提交失败，请稍后重试');
  } finally {
    submitting.value = false;
  }
};

// 加载反馈列表
const loadFeedbackList = async () => {
  const res = await request('/feedback/index', {
    userid: userInfo.id
  }, 'get');
  feedbackList.value = res.data || [];
};

onMounted(async () => {
  await loadFeedbackList();
});
</script>

<style scoped>
.feedback-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 22px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f0f0f0;
}

.feedback-form {
  padding: 0 16px;
}

.submit-btn {
  width: 120px;
  height: 40px;
  border-radius: 20px;
  font-weight: 500;
}

.divider {
  height: 1px;
  background: linear-gradient(to right, transparent, #e0e0e0, transparent);
  margin: 32px 0;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
}

.empty-icon {
  width: 80px;
  height: 80px;
  opacity: 0.6;
  margin-bottom: 16px;
}

.empty-state p {
  color: #888;
  font-size: 16px;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feedback-item {
  padding: 20px;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  background: #fafafa;
  transition: all 0.3s ease;
}

.feedback-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  border-color: #e0e0e0;
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
}

.avatar-placeholder {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 16px;
}

.username {
  font-weight: 500;
  color: #333;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background: #fff8e1;
  color: #ff9800;
}

.status-replied {
  background: #e8f5e9;
  color: #4caf50;
}

.status-closed {
  background: #fce4ec;
  color: #e91e63;
}

.feedback-content {
  line-height: 1.6;
  color: #333;
  margin-bottom: 12px;
  word-break: break-word;
}

.feedback-meta {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: #777;
}

.reply-label {
  color: #4caf50;
  font-weight: 500;
}

.admin-reply {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #e0e0e0;
}

.reply-header {
  font-weight: 600;
  color: #2575fc;
  margin-bottom: 8px;
  font-size: 14px;
}

.reply-content {
  line-height: 1.5;
  color: #555;
  background: #f9f9f9;
  padding: 12px;
  border-radius: 8px;
  font-style: italic;
}
</style>
