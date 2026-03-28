<template>
  <div class="min-h-screen bg-slate-50 flex items-center justify-center p-4">
    <div class="max-w-md w-full bg-white rounded-2xl shadow-xl overflow-hidden">
      <div class="bg-gradient-to-r from-indigo-600 to-blue-500 p-6 text-center">
        <h2 class="text-2xl font-black text-white mb-2">Trở thành Đối tác GoalIn</h2>
        <p class="text-indigo-100 text-sm">Cùng lan tỏa tri thức và gia tăng thu nhập không giới hạn.</p>
      </div>

      <div v-if="sponsorInfo" class="bg-indigo-50 px-6 py-4 flex items-center gap-4 border-b border-indigo-100">
        <div class="w-10 h-10 rounded-full bg-indigo-200 flex items-center justify-center text-indigo-700 font-bold text-lg">
          {{ sponsorInfo.sponsorName.charAt(0) }}
        </div>
        <div>
          <p class="text-xs text-indigo-500 font-medium uppercase tracking-wider">Người hướng dẫn của bạn</p>
          <p class="text-indigo-900 font-bold">{{ sponsorInfo.sponsorName }}</p>
        </div>
      </div>

      <div class="p-6">
        <el-form 
          ref="formRef" 
          :model="form" 
          :rules="rules" 
          label-position="top" 
          @keyup.enter="handleRegister"
        >
          <el-form-item label="Họ và tên" prop="fullName">
            <el-input v-model="form.fullName" placeholder="Nhập họ và tên thật" size="large" />
          </el-form-item>

          <el-form-item label="Email" prop="email">
            <el-input v-model="form.email" placeholder="ví dụ: nguyenvan.a@gmail.com" size="large" />
          </el-form-item>

          <el-form-item label="Số điện thoại" prop="phone">
            <el-input v-model="form.phone" placeholder="Nhập số điện thoại Zalo" size="large" />
          </el-form-item>

          <el-form-item label="Mật khẩu" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="Tạo mật khẩu an toàn" size="large" />
          </el-form-item>

          <el-form-item label="Mã giới thiệu" prop="referralCode">
            <el-input 
              v-model="form.referralCode" 
              placeholder="Nhập mã giới thiệu" 
              size="large"
              :disabled="isReferralLocked"
              @blur="checkReferralCode"
            >
              <template #prefix>
                <span class="text-slate-400">🎁</span>
              </template>
            </el-input>
            <div v-if="!sponsorInfo && form.referralCode && !isValidatingRef" class="text-xs text-amber-500 mt-1">
              Vui lòng nhập mã hợp lệ để tiếp tục
            </div>
          </el-form-item>

          <el-button 
            type="primary" 
            size="large" 
            class="w-full !mt-4 !bg-indigo-600 hover:!bg-indigo-700 !border-none !rounded-lg !font-bold"
            :loading="isLoading"
            @click="handleRegister"
          >
            Đăng Ký Trở Thành Đối Tác
          </el-button>
        </el-form>

        <div class="mt-6 text-center text-sm text-slate-500">
          Đã có tài khoản? 
          <router-link to="/auth/login" class="text-indigo-600 font-bold hover:underline">Đăng nhập ngay</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';

// 🔥 Lấy qua Store thay vì gọi API trực tiếp
import { useAuthStore } from '../stores/auth.store';

const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();
const formRef = ref<FormInstance>();

const isLoading = ref(false);
const isValidatingRef = ref(false);

const sponsorInfo = ref<{ sponsorName: string; sponsorRank: string } | null>(null);
const isReferralLocked = ref(false); 

const form = reactive({
  fullName: '',
  email: '',
  phone: '',
  password: '',
  referralCode: ''
});

const rules = reactive<FormRules>({
  fullName: [{ required: true, message: 'Vui lòng nhập họ tên', trigger: 'blur' }],
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: 'blur' },
    { type: 'email', message: 'Email không đúng định dạng', trigger: 'blur' }
  ],
  password: [{ required: true, message: 'Vui lòng tạo mật khẩu', trigger: 'blur' }, { min: 6, message: 'Mật khẩu tối thiểu 6 ký tự', trigger: 'blur' }],
  referralCode: [{ required: true, message: 'Mã giới thiệu là bắt buộc', trigger: 'blur' }]
});

const checkReferralCode = async () => {
  if (!form.referralCode) {
    sponsorInfo.value = null;
    return;
  }
  
  isValidatingRef.value = true;
  try {
    // 🔥 Gọi hàm từ Store
    const result = await authStore.resolveReferralCode(form.referralCode);
    sponsorInfo.value = result;
  } finally {
    isValidatingRef.value = false;
  }
};

const handleRegister = async () => {
  if (!formRef.value) return;
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!sponsorInfo.value) {
        ElMessage.warning('Mã giới thiệu không hợp lệ. Vui lòng kiểm tra lại!');
        return;
      }

      isLoading.value = true;
      try {
        // 🔥 Gọi hàm từ Store
        const isSuccess = await authStore.registerAffiliate(form);
        if (isSuccess) {
          router.push('/auth/login');
        }
      } catch (error) {
        // Lỗi đã được Store tự show qua appStore.notifyError
      } finally {
        isLoading.value = false;
      }
    }
  });
};

onMounted(() => {
  const refCodeFromUrl = route.query.ref as string;
  if (refCodeFromUrl) {
    form.referralCode = refCodeFromUrl;
    isReferralLocked.value = true; 
    checkReferralCode(); 
  }
});
</script>