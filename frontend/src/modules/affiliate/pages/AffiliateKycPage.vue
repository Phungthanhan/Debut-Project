<template>
  <div class="p-4 md:p-8 bg-slate-50 min-h-screen" v-loading="isLoading">
    
    <div class="max-w-5xl mx-auto">
      <div class="mb-8">
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-3">
          Hồ sơ & Thanh toán <span class="text-indigo-500 text-4xl">💳</span>
        </h1>
        <p class="text-slate-500 mt-2">
          Hoàn tất hồ sơ định danh (KYC) và cung cấp tài khoản ngân hàng chính chủ để nhận hoa hồng hàng tháng.
        </p>
      </div>

      <div class="mb-8 rounded-2xl p-5 border-2 flex items-center gap-5 shadow-sm bg-white transition-all"
           :class="{
             'border-amber-200': kycStatus === 'PENDING',
             'border-blue-200': kycStatus === 'SUBMITTED',
             'border-emerald-200': kycStatus === 'VERIFIED'
           }">
        <div class="w-14 h-14 rounded-full flex items-center justify-center text-3xl shrink-0"
             :class="kycStatus === 'VERIFIED' ? 'bg-emerald-100' : (kycStatus === 'SUBMITTED' ? 'bg-blue-100' : 'bg-amber-100')">
          {{ kycStatus === 'VERIFIED' ? '✅' : (kycStatus === 'SUBMITTED' ? '⏳' : '⚠️') }}
        </div>
        <div>
          <h3 class="text-lg font-bold text-slate-800">
            Trạng thái Hồ sơ: 
            <span :class="{
               'text-amber-600': kycStatus === 'PENDING',
               'text-blue-600': kycStatus === 'SUBMITTED',
               'text-emerald-600': kycStatus === 'VERIFIED'
            }">
              {{ getStatusText(kycStatus) }}
            </span>
          </h3>
          <p class="text-sm mt-1" :class="kycStatus === 'VERIFIED' ? 'text-emerald-600 font-medium' : 'text-slate-500'">
            {{ getStatusDescription(kycStatus) }}
          </p>
        </div>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" :disabled="kycStatus === 'VERIFIED' || kycStatus === 'SUBMITTED'">
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
          
          <div class="bg-white p-7 rounded-2xl shadow-sm border border-slate-200 h-full hover:shadow-md transition-shadow">
            <div class="flex items-center gap-3 mb-6 border-b border-slate-100 pb-4">
              <span class="w-8 h-8 rounded-lg bg-emerald-100 text-emerald-600 flex items-center justify-center font-bold">1</span>
              <h2 class="text-xl font-bold text-slate-800">Tài khoản Ngân hàng</h2>
            </div>

            <el-form-item label="Ngân hàng thụ hưởng (*)" prop="bankName">
              <el-select v-model="form.bankName" placeholder="Chọn Ngân hàng..." class="w-full custom-select" size="large" filterable>
                <el-option label="Vietcombank (VCB)" value="VCB" />
                <el-option label="Techcombank (TCB)" value="TCB" />
                <el-option label="MB Bank (MB)" value="MB" />
                <el-option label="VietinBank (CTG)" value="VietinBank" />
                <el-option label="BIDV" value="BIDV" />
                <el-option label="Agribank" value="Agribank" />
              </el-select>
            </el-form-item>

            <el-form-item label="Tên chủ tài khoản (*)" prop="bankAccountName">
              <el-input v-model="form.bankAccountName" placeholder="VD: NGUYEN VAN A" size="large" class="custom-input uppercase-input" />
              <span class="text-[12px] text-slate-400 mt-1 block font-medium">Viết hoa không dấu, phải khớp với CMND/CCCD.</span>
            </el-form-item>

            <el-form-item label="Số tài khoản (*)" prop="bankAccountNumber">
              <el-input v-model="form.bankAccountNumber" placeholder="Nhập số tài khoản" size="large" class="custom-input" />
            </el-form-item>

            <el-form-item label="Chi nhánh (Tùy chọn)">
              <el-input v-model="form.bankBranch" placeholder="VD: Chi nhánh Ba Đình, Hà Nội" size="large" class="custom-input" />
            </el-form-item>
          </div>

          <div class="bg-white p-7 rounded-2xl shadow-sm border border-slate-200 h-full hover:shadow-md transition-shadow">
            <div class="flex items-center gap-3 mb-6 border-b border-slate-100 pb-4">
              <span class="w-8 h-8 rounded-lg bg-indigo-100 text-indigo-600 flex items-center justify-center font-bold">2</span>
              <h2 class="text-xl font-bold text-slate-800">Định danh cá nhân (Thuế TNCN)</h2>
            </div>

            <div class="grid grid-cols-2 gap-5">
              <el-form-item label="Họ và Tên (*)" prop="fullName">
                <el-input v-model="form.fullName" placeholder="Nhập họ tên" size="large" class="custom-input" />
              </el-form-item>
              <el-form-item label="Số điện thoại (*)" prop="phone">
                <el-input v-model="form.phone" placeholder="Nhập SĐT" size="large" class="custom-input" />
              </el-form-item>
            </div>

            <div class="grid grid-cols-2 gap-5">
              <el-form-item label="Số CMND/CCCD (*)" prop="idCardNumber">
                <el-input v-model="form.idCardNumber" placeholder="12 số thẻ CCCD" size="large" class="custom-input" />
              </el-form-item>
              <el-form-item label="Mã số thuế (Tùy chọn)">
                <el-input v-model="form.taxCode" placeholder="Mã số thuế cá nhân" size="large" class="custom-input" />
              </el-form-item>
            </div>

            <el-form-item label="Ảnh chụp CMND/CCCD (Mặt trước & Sau) (*)" required>
              <div class="grid grid-cols-2 gap-5 w-full">
                
                <el-upload
                  class="cccd-uploader"
                  action="#"
                  :http-request="(opts : any) => handleUpload(opts, 'FRONT')"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  accept="image/jpeg, image/png, image/jpg"
                >
                  <div v-if="form.idCardFrontUrl" class="relative w-full h-32 rounded-xl overflow-hidden group">
                    <img :src="form.idCardFrontUrl" class="w-full h-full object-cover" />
                    <div v-if="kycStatus === 'PENDING'" class="absolute inset-0 bg-slate-900/60 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                      <span class="text-white text-sm font-bold">Đổi ảnh khác</span>
                    </div>
                  </div>
                  <div v-else v-loading="isUploadingFront" class="border-2 border-dashed border-slate-300 rounded-xl h-32 flex flex-col items-center justify-center bg-slate-50 hover:bg-slate-100 transition-colors w-full">
                    <span class="text-2xl mb-1">🖼️</span>
                    <span class="text-xs font-bold text-slate-500">Mặt trước</span>
                  </div>
                </el-upload>

                <el-upload
                  class="cccd-uploader"
                  action="#"
                  :http-request="(opts : any) => handleUpload(opts, 'BACK')"
                  :show-file-list="false"
                  :before-upload="beforeUpload"
                  accept="image/jpeg, image/png, image/jpg"
                >
                  <div v-if="form.idCardBackUrl" class="relative w-full h-32 rounded-xl overflow-hidden group">
                    <img :src="form.idCardBackUrl" class="w-full h-full object-cover" />
                    <div v-if="kycStatus === 'PENDING'" class="absolute inset-0 bg-slate-900/60 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                      <span class="text-white text-sm font-bold">Đổi ảnh khác</span>
                    </div>
                  </div>
                  <div v-else v-loading="isUploadingBack" class="border-2 border-dashed border-slate-300 rounded-xl h-32 flex flex-col items-center justify-center bg-slate-50 hover:bg-slate-100 transition-colors w-full">
                    <span class="text-2xl mb-1">🖼️</span>
                    <span class="text-xs font-bold text-slate-500">Mặt sau</span>
                  </div>
                </el-upload>

              </div>
              <p class="text-[12px] text-slate-400 mt-2 font-medium">Định dạng JPG, PNG. Kích thước tối đa 5MB. Cần chụp rõ nét, không bị lóa.</p>
            </el-form-item>
          </div>
        </div>

        <div class="mt-8 flex justify-end">
          <el-button 
            v-if="kycStatus === 'PENDING'"
            type="primary" 
            @click="submitForm" 
            :loading="isSubmitting"
            class="!rounded-xl !px-10 !h-12 !font-bold !bg-indigo-600 hover:!bg-indigo-700 !border-none shadow-lg shadow-indigo-200 hover:-translate-y-1 transition-all"
          >
            <span class="text-lg mr-2">🚀</span> Gửi Hồ Sơ Xét Duyệt
          </el-button>
          <el-button v-else-if="kycStatus === 'SUBMITTED'" disabled class="!rounded-xl !px-8 !h-12 !font-bold !bg-slate-100 !text-slate-500 !border-none">
            ⏳ Hồ sơ đang chờ Kế toán duyệt
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { storeToRefs } from 'pinia';
import { useAffiliateProfileStore } from '../stores/affiliate-profile.store';
import AffiliateProfileService, { type KycUpdateRequest } from '../services/affiliate-profile.service';

// Khởi tạo Store
const store = useAffiliateProfileStore();
const { kycStatus, isLoading, isSubmitting, profile } = storeToRefs(store);

const formRef = ref<FormInstance>();
const isUploadingFront = ref(false);
const isUploadingBack = ref(false);

const form = ref<KycUpdateRequest>({
  fullName: '',
  phone: '',
  idCardNumber: '',
  taxCode: '',
  bankName: '',
  bankAccountNumber: '',
  bankAccountName: '',
  bankBranch: '',
  idCardFrontUrl: '',
  idCardBackUrl: ''
});

const rules: FormRules = {
  bankName: [{ required: true, message: 'Vui lòng chọn ngân hàng', trigger: 'change' }],
  bankAccountName: [{ required: true, message: 'Vui lòng nhập tên chủ tài khoản', trigger: 'blur' }],
  bankAccountNumber: [{ required: true, message: 'Vui lòng nhập số tài khoản', trigger: 'blur' }],
  fullName: [{ required: true, message: 'Vui lòng nhập họ tên', trigger: 'blur' }],
  phone: [{ required: true, message: 'Vui lòng nhập SĐT', trigger: 'blur' }],
  idCardNumber: [{ required: true, message: 'Vui lòng nhập số CCCD', trigger: 'blur' }],
};

const getStatusText = (status: string) => {
  if (status === 'VERIFIED') return 'ĐÃ ĐƯỢC PHÊ DUYỆT';
  if (status === 'SUBMITTED') return 'ĐANG CHỜ XÉT DUYỆT';
  return 'CHƯA HOÀN TẤT';
};

const getStatusDescription = (status: string) => {
  if (status === 'VERIFIED') return 'Hồ sơ của bạn hoàn toàn hợp lệ. Bạn có thể rút hoa hồng về ngân hàng.';
  if (status === 'SUBMITTED') return 'Kế toán đang kiểm tra hồ sơ của bạn. Quá trình này thường mất 1-2 ngày làm việc.';
  return 'Vui lòng điền đầy đủ thông tin bên dưới và tải lên ảnh CCCD để hợp lệ hóa tài khoản.';
};

// Hàm chặn upload nếu file > 5MB hoặc sai định dạng
const beforeUpload = (file: File) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png';
  if (!isJpgOrPng) {
    ElMessage.error('Ảnh phải có định dạng JPG hoặc PNG!');
    return false;
  }
  const isLt5M = file.size / 1024 / 1024 < 5;
  if (!isLt5M) {
    ElMessage.error('Kích thước ảnh không được vượt quá 5MB!');
    return false;
  }
  return true;
};

// Upload gọi trực tiếp từ Service (không cần qua Pinia State)
const handleUpload = async (options: any, type: 'FRONT' | 'BACK') => {
  const file = options.file as File;
  
  if (type === 'FRONT') isUploadingFront.value = true;
  else isUploadingBack.value = true;

  try {
    const res: any = await AffiliateProfileService.uploadFile(file, 'goalin_kyc');
    const imageUrl = res.data || res.result; 

    if (type === 'FRONT') form.value.idCardFrontUrl = imageUrl;
    else form.value.idCardBackUrl = imageUrl;
    
    ElMessage.success('Tải ảnh lên thành công!');
  } catch (error) {
    ElMessage.error('Tải ảnh thất bại. Vui lòng thử lại.');
    console.error(error);
  } finally {
    if (type === 'FRONT') isUploadingFront.value = false;
    else isUploadingBack.value = false;
  }
};

// Gọi Action fetchProfile từ Store
const loadProfileData = async () => {
  await store.fetchProfile();
  
  if (profile.value) {
    form.value = {
      fullName: profile.value.fullName || '',
      phone: profile.value.phone || '',
      idCardNumber: profile.value.idCardNumber || '',
      taxCode: profile.value.taxCode || '',
      bankName: profile.value.bankName || '',
      bankAccountNumber: profile.value.bankAccountNumber || '',
      bankAccountName: profile.value.bankAccountName || '',
      bankBranch: profile.value.bankBranch || '',
      idCardFrontUrl: profile.value.idCardFrontUrl || '',
      idCardBackUrl: profile.value.idCardBackUrl || ''
    };
  }
};

// Gọi Action submitKyc từ Store
const submitForm = async () => {
  if (!formRef.value) return;
  
  if (!form.value.idCardFrontUrl || !form.value.idCardBackUrl) {
    ElMessage.warning('Vui lòng tải lên đầy đủ ảnh mặt trước và mặt sau CCCD!');
    return;
  }

  await formRef.value.validate(async (valid) => {
    if (valid) {
      const isSuccess = await store.submitKyc(form.value);
      if (isSuccess) {
        window.scrollTo({ top: 0, behavior: 'smooth' });
      }
    }
  });
};

onMounted(() => {
  loadProfileData();
});
</script>

<style scoped>
/* CSS Tùy chỉnh làm đẹp form */
:deep(.custom-input .el-input__wrapper),
:deep(.custom-select .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  padding: 8px 14px;
  transition: all 0.2s;
}

:deep(.custom-input .el-input__wrapper.is-focus),
:deep(.custom-select .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #6366f1 inset !important;
  background-color: #fcfcfd;
}

:deep(.uppercase-input .el-input__inner) {
  text-transform: uppercase;
  font-weight: 600;
  color: #1e293b;
}

/* Ẩn input file mặc định của Element Plus */
.cccd-uploader :deep(.el-upload) {
  width: 100%;
  display: block;
}
</style>