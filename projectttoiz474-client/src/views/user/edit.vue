<template>
  <div class="main-page">
    <div class="user-card">
      <div class="card-header">
        <h2>我的个人信息</h2>
        <p>南通大学绿化管理系统 · 共建绿色校园</p>
      </div>

      <div class="avatar-section">
        <div class="avatar-wrapper">
          <UploadImg v-model:imageUrl="msgForm.avatar" />
        </div>
        <h3>{{ msgForm.user_name || '用户' }}</h3>
      </div>

      <el-form
        ref="userMsgFormRef"
        :model="msgForm"
        :rules="userRules"
        label-position="top"
        class="user-form"
      >
        <el-form-item label="用户名" prop="user_name">
          <el-input v-model="msgForm.user_name" placeholder="请输入您的用户名" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="msgForm.phone" placeholder="请输入您的手机号" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="msgForm.email" placeholder="请输入您的邮箱地址" />
        </el-form-item>

        <el-form-item label="性别" prop="sex">
          <el-radio-group v-model="msgForm.sex">
            <el-radio
              v-for="option in sexOptions"
              :key="option.value"
              :value="option.value"
              border
            >
              {{ option.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <div class="form-actions">
        <el-button type="primary" @click="submitUserInfo">保存信息</el-button>
      </div>

      <div class="password-section">
        <h3>修改密码</h3>
        <el-form
          ref="passwordFormRef"
          :model="passwordForm"
          :rules="passwordRules"
          label-position="top"
          class="password-form"
        >
          <el-form-item label="新密码" prop="password">
            <el-input
              v-model="passwordForm.password"
              type="password"
              placeholder="请输入新密码"
              show-password
            />
          </el-form-item>

          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>
        </el-form>

        <div class="form-actions">
          <el-button type="success" @click="submitPassword">修改密码</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { ElMessage } from "element-plus";

const globalStore = GlobalStore();
const userMsgFormRef = ref();
const passwordFormRef = ref();

/**
头像上传全局组件无需引入直接使用：<UploadImg  v-model:imageUrl="字段名称" />
*/

const userInfo = globalStore.userInfo;

// 密码修改表单
const passwordForm = reactive({
  password: "",
  confirmPassword: "",
  userId: userInfo.id,
  id: userInfo.id,
});

// 用户信息表单
const normalizeSexValue = (value) => {
  if (value === 0 || value === "0") return 2;
  if (value === 1 || value === "1") return 1;
  if (value === 2 || value === "2") return 2;
  return undefined;
};

const msgForm = reactive({
  user_name: userInfo.user_name,
  phone: userInfo.phone,
  email: userInfo.email,
  avatar: userInfo.avatar,
  sex: normalizeSexValue(userInfo.sex),
  id: globalStore.userInfo.id,
  role_id: userInfo.role_id,
  status: userInfo.status,
  remark: userInfo.remark,
  is_super: userInfo.is_super,
});

// 性别选项
const sexOptions = [
  { label: "男", value: 1 },
  { label: "女", value: 2 },
];

// 密码确认验证函数
const validatePassword = (rule, value, callback) => {
  if (value != passwordForm.password) {
    callback(new Error("两次输入密码不一致"));
  } else {
    callback();
  }
};

// 表单验证规则 - 必须包含完整的验证规则
const userRules = {
  user_name: [
    { required: true, message: "请输入用户名", trigger: "blur" },
    { min: 2, max: 20, message: "用户名长度在 2 到 20 个字符", trigger: "blur" },
  ],
  phone: [
    { required: true, message: "请输入手机号", trigger: "blur" },
    { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号码", trigger: "blur" },
  ],
  email: [
    { required: true, message: "请输入邮箱", trigger: "blur" },
    { type: "email", message: "请输入正确的邮箱地址", trigger: "blur" },
  ],
};

const passwordRules = {
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { min: 6, max: 20, message: "密码长度在 6 到 20 个字符", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "请确认密码", trigger: "blur" },
    { validator: validatePassword, trigger: "blur" },
  ],
};

const validateUserInfo = () => {
  if (!msgForm.user_name || msgForm.user_name.length < 2 || msgForm.user_name.length > 20) {
    ElMessage({ message: "用户名长度在 2 到 20 个字符", type: "warning" });
    return false;
  }
  if (!/^1[3-9]\d{9}$/.test(msgForm.phone || "")) {
    ElMessage({ message: "请输入正确的手机号码", type: "warning" });
    return false;
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(msgForm.email || "")) {
    ElMessage({ message: "请输入正确的邮箱地址", type: "warning" });
    return false;
  }
  const normalizedSex = normalizeSexValue(msgForm.sex);
  if (!normalizedSex) {
    ElMessage({ message: "请选择性别", type: "warning" });
    return false;
  }
  msgForm.sex = normalizedSex;
  return true;
};

const submitUserInfo = () => {
  if (!validateUserInfo()) return;
  doUpdateUser();
};

const submitPassword = () => {
  passwordFormRef.value.validate((valid) => {
    if (valid) {
      sure();
    }
  });
};

// 固定代码无需修改
const sure = () => {
  if (passwordForm.password != passwordForm.confirmPassword) {
    ElMessage({ message: "两次密码不一致", type: "warning" });
  } else {
    request("/user/updatepassword?id=" + passwordForm.id, passwordForm, "put").then(
      (res) => {
        ElMessage({ message: "密码修改成功", type: "success" });
        // 重置密码表单
        passwordForm.password = "";
        passwordForm.confirmPassword = "";
      }
    );
  }
};

// 固定代码无需修改
const doUpdateUser = () => {
  const payload = { ...msgForm, sex: normalizeSexValue(msgForm.sex) };
  request("/user/update?id=" + msgForm.id, payload, "put").then((res) => {
    globalStore.setUserInfo({ ...globalStore.userInfo, ...payload });
    userMsgFormRef.value?.clearValidate();
    ElMessage({ message: "更新成功", type: "success" });
  });
};

const loadUserDetail = async () => {
  try {
    const res = await request(`/user/show?id=${msgForm.id}`, {}, "get");
    const detail = res?.data || res;
    msgForm.user_name = detail.user_name || "";
    msgForm.phone = detail.phone || "";
    msgForm.email = detail.email || "";
    msgForm.avatar = detail.avatar || "";
    msgForm.sex = normalizeSexValue(detail.sex);
    msgForm.role_id = detail.role_id;
    msgForm.status = detail.status;
    msgForm.remark = detail.remark ?? "";
    msgForm.is_super = detail.is_super;
    globalStore.setUserInfo({ ...globalStore.userInfo, ...detail, sex: msgForm.sex });
  } catch (error) {
    ElMessage({ message: "加载个人信息失败", type: "warning" });
  }
};

onMounted(() => {
  loadUserDetail();
});
</script>

<style scoped>
.main-page {
  display: flex;
  justify-content: center;
  padding: 40px 20px;
  background: linear-gradient(135deg, #e8f5e9 0%, #f1f8e9 100%);
  min-height: 100vh;
}

.user-card {
  width: 100%;
  max-width: 720px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 100, 0, 0.12);
  overflow: hidden;
  padding: 32px;
}

.card-header {
  text-align: center;
  margin-bottom: 28px;
}

.card-header h2 {
  color: #2e7d32;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
}

.card-header p {
  color: #4caf50;
  font-size: 16px;
  opacity: 0.85;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32px;
}

.avatar-wrapper {
  margin-bottom: 16px;
  width: 100px;
  height: 100px;
}

.avatar-wrapper :deep(img) {
  border-radius: 50%;
  border: 4px solid #c8e6c9;
}

.avatar-section h3 {
  font-size: 22px;
  color: #333;
  font-weight: 600;
}

.user-form,
.password-form {
  margin-bottom: 24px;
}

.user-form .el-form-item,
.password-form .el-form-item {
  margin-bottom: 20px;
}

.el-form-item__label {
  color: #2e7d32;
  font-weight: 600;
  padding-bottom: 6px;
}

.el-input__wrapper,
.el-radio__input {
  border-radius: 8px;
}

.el-radio.is-bordered {
  margin-right: 16px;
  padding: 8px 16px;
  border-color: #c8e6c9;
}

.el-radio.is-bordered.is-checked {
  border-color: #4caf50;
}

.form-actions {
  display: flex;
  justify-content: center;
  margin-top: 12px;
}

.form-actions .el-button {
  padding: 10px 32px;
  font-size: 16px;
  border-radius: 8px;
}

.password-section {
  border-top: 1px dashed #e0e0e0;
  padding-top: 28px;
  margin-top: 20px;
}

.password-section h3 {
  color: #2e7d32;
  font-size: 20px;
  margin-bottom: 20px;
  text-align: center;
}

:deep(.el-input__wrapper) {
  box-shadow: none;
  border: 1px solid #c8e6c9;
}

:deep(.el-input__wrapper:focus-within) {
  border-color: #4caf50;
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #4caf50;
}
</style>
