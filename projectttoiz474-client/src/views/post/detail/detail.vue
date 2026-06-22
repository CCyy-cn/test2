<template>
  <div class="post-detail-container">
    <!-- 返回按钮 -->
    <div class="back-button" @click="goBack">
      <img src="https://cdn-icons-png.flaticon.com/512/2223/2223615.png" alt="返回" />
      <span>返回帖子列表</span>
    </div>

    <!-- 帖子详情区域 -->
    <div class="post-content">
      <h1 class="post-title">{{ post.jiipo_title }}</h1>
      <div class="post-meta">
        <div class="author-info">
          <img v-if="post.useravatar" :src="post.useravatar" class="avatar" />
          <img v-else src="https://cdn-icons-png.flaticon.com/512/149/149071.png" class="avatar" />
          <span class="username">{{ post.username }}</span>
        </div>
        <span class="create-time">{{ post.cd }}</span>
      </div>

      <div v-if="post.po_cover" class="post-cover">
        <img :src="post.po_cover" alt="帖子封面" />
      </div>

      <div class="post-body" v-html="post.po_content"></div>
    </div>

    <!-- 评论区 -->
    <div class="comments-section">
      <h2 class="section-title">评论（{{ comments.length }}）</h2>

      <!-- 评论列表 -->
      <div class="comments-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <img v-if="comment.useravatar" :src="comment.useravatar" class="comment-avatar" />
            <img v-else src="https://cdn-icons-png.flaticon.com/512/149/149071.png" class="comment-avatar" />
            <div class="comment-user-info">
              <span class="comment-username">{{ comment.username }}</span>
              <span class="comment-time">{{ comment.cd }}</span>
            </div>
          </div>
          <div class="comment-content">{{ comment.pco_content }}</div>
        </div>
      </div>

      <!-- 发表评论 -->
      <div class="comment-form">
        <h3 class="form-title">发表评论</h3>
        <el-input
          v-model="newCommentContent"
          type="textarea"
          :rows="4"
          placeholder="请输入您的评论内容..."
          class="comment-textarea"
        />
        <el-button
          type="primary"
          class="submit-btn"
          @click="submitComment"
          :disabled="!newCommentContent"
        >
          提交评论
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
// 固定引入只能增加不能减少
import { 
  ref, 
  onMounted 
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 响应式数据
const post = ref({});
const comments = ref([]);
const newCommentContent = ref('');

// 获取ID
const id = route.query.id;

// 返回列表
const goBack = () => {
  router.push({ path: '/post/index', query: undefined });
};

// 获取帖子详情
const fetchPostDetail = async () => {
  const res = await request('/post/show', { id }, 'get');
  post.value = res;
};

// 获取评论列表
const fetchComments = async () => {
  const res = await request('/postcomment/index', { pco_postid: id }, 'get');
  comments.value = res.data || [];
};

// 提交评论
const submitComment = async () => {
  if (!newCommentContent.value) {
    ElMessage.warning('评论内容不能为空');
    return;
  }

  await request('/postcomment/store', {
    pco_postid: id,
    pco_content: newCommentContent.value,
    pco_status: 2 // 待审核
  }, 'post');

  ElMessage.success('评论成功');
  newCommentContent.value = '';
  await fetchComments(); // 刷新评论列表
};

// 页面加载时获取数据
onMounted(async () => {
  if (!id) {
    ElMessage.error('缺少帖子ID');
    router.push({ path: '/post/index' });
    return;
  }
  await fetchPostDetail();
  await fetchComments();
});
</script>

<style scoped>
.post-detail-container {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.back-button {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #409eff;
  cursor: pointer;
  margin-bottom: 24px;
  font-weight: 500;
  width: fit-content;
}

.back-button img {
  width: 20px;
  height: 20px;
}

.post-content {
  margin-bottom: 40px;
}

.post-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin-bottom: 16px;
  line-height: 1.4;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
}

.username {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.create-time {
  font-size: 14px;
  color: #888;
}

.post-cover {
  margin: 24px 0;
  text-align: center;
}

.post-cover img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.post-body {
  font-size: 16px;
  line-height: 1.8;
  color: #444;
  word-break: break-word;
}

.comments-section {
  border-top: 1px solid #eee;
  padding-top: 32px;
}

.section-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
}

.comments-list {
  margin-bottom: 32px;
  max-height: 400px;
  overflow-y: auto;
  padding-right: 8px;
}

.comment-item {
  padding: 16px 0;
  border-bottom: 1px solid #f5f5f5;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.comment-user-info {
  display: flex;
  flex-direction: column;
}

.comment-username {
  font-weight: 600;
  color: #333;
  font-size: 15px;
}

.comment-time {
  font-size: 13px;
  color: #888;
}

.comment-content {
  font-size: 15px;
  line-height: 1.6;
  color: #555;
  padding-left: 48px;
}

.comment-form .form-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 16px;
  color: #333;
}

.comment-textarea {
  margin-bottom: 16px;
}

.submit-btn {
  padding: 10px 24px;
  font-size: 16px;
  border-radius: 6px;
  background: #409eff;
  border-color: #409eff;
  transition: all 0.3s;
}

.submit-btn:hover:not(:disabled) {
  background: #66b1ff;
  border-color: #66b1ff;
}

.submit-btn:disabled {
  opacity: 0.6;
}
</style>
