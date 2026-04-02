<template>
  <div class="verify-container min-h-screen flex flex-col items-center justify-center p-6">
    <div class="absolute inset-0 z-0 opacity-40" style="background-image: radial-gradient(#6366f1 1px, transparent 1px); background-size: 30px 30px;"></div>

    <div class="relative z-10 w-full max-w-xl">
      <div class="bg-white/80 backdrop-blur-xl rounded-[2.5rem] shadow-[0_20px_50px_rgba(0,0,0,0.1)] border border-white p-8 md:p-12 transition-all duration-500">
        
        <div class="text-center mb-10">
          <div class="inline-flex items-center justify-center w-20 h-20 rounded-3xl bg-gradient-to-tr from-indigo-600 to-blue-500 shadow-lg shadow-indigo-200 mb-6 transform hover:rotate-12 transition-transform">
            <el-icon class="text-4xl text-white"><Medal /></el-icon>
          </div>
          <h1 class="text-3xl font-black text-slate-800 tracking-tight leading-tight">
            Xác Thực Chứng Chỉ
          </h1>
          <p class="text-slate-500 font-medium mt-2">Hệ thống Goalin Certification Authority</p>
        </div>

        <div class="relative group mb-10">
          <div class="absolute -inset-1 bg-gradient-to-r from-indigo-500 to-blue-600 rounded-2xl blur opacity-25 group-hover:opacity-50 transition duration-1000"></div>
          <div class="relative flex bg-white rounded-2xl p-1.5 shadow-sm border border-slate-100">
            <input 
              v-model="certCode"
              type="text"
              placeholder="Nhập mã chứng chỉ (VD: CERT-XXXX)"
              class="w-full px-5 py-3 outline-none text-slate-700 font-mono font-bold placeholder:font-sans placeholder:font-medium placeholder:text-slate-300"
              @keyup.enter="handleSearch"
            />
            <button 
              @click="handleSearch"
              :disabled="store.isVerifying"
              class="bg-slate-900 hover:bg-indigo-600 text-white px-8 py-3 rounded-xl font-bold transition-all flex items-center gap-2 disabled:opacity-50"
            >
              <el-icon v-if="store.isVerifying" class="is-loading"><Loading /></el-icon>
              <span v-else>KIỂM TRA</span>
            </button>
          </div>
        </div>

        <transition name="el-zoom-in-top">
          <div v-if="store.verifyResult?.isValid" class="result-card bg-white border border-slate-100 rounded-[2rem] p-8 shadow-2xl shadow-emerald-100/50 relative overflow-hidden">
            <div class="absolute top-0 right-0 bg-emerald-500 text-white px-4 py-1 rounded-bl-2xl text-[10px] font-black tracking-widest uppercase">
              Verified
            </div>

            <div class="flex items-center gap-4 mb-8">
              <div class="w-12 h-12 bg-emerald-100 rounded-full flex items-center justify-center text-emerald-600">
                <el-icon class="text-2xl"><CircleCheckFilled /></el-icon>
              </div>
              <div>
                <h3 class="font-black text-slate-800 text-lg uppercase tracking-tight">Chứng chỉ hợp lệ</h3>
                <p class="text-xs text-emerald-600 font-bold">Dữ liệu được xác thực trên Blockchain/Database</p>
              </div>
            </div>

            <div class="space-y-6">
              <div class="info-item">
                <span class="label">Học viên sở hữu</span>
                <p class="value text-indigo-600 truncate">{{ store.verifyResult.studentEmail }}</p>
              </div>
              
              <div class="info-item">
                <span class="label">Nội dung đào tạo</span>
                <p class="value text-slate-800">{{ store.verifyResult.courseName }}</p>
              </div>

              <div class="grid grid-cols-2 gap-4 pt-4 border-t border-slate-50">
                <div class="info-item">
                  <span class="label">Ngày cấp</span>
                  <p class="value-sm">{{ formatDate(store.verifyResult.issuedAt) }}</p>
                </div>
                <div class="info-item">
                  <span class="label">Mã hệ thống</span>
                  <p class="value-sm font-mono">{{ store.verifyResult.certificateCode }}</p>
                </div>
              </div>
            </div>

            <button 
              @click="downloadPdf"
              class="w-full mt-8 bg-emerald-50 hover:bg-emerald-100 text-emerald-700 py-4 rounded-2xl font-black text-sm transition-colors flex items-center justify-center gap-2 border border-emerald-200"
            >
              <el-icon><Download /></el-icon> TẢI XUỐNG BẢN GỐC (PDF)
            </button>
          </div>

          <div v-else-if="store.verifyResult && !store.verifyResult.isValid" class="bg-rose-50 border border-rose-100 rounded-[2rem] p-10 text-center group">
            <div class="w-20 h-20 bg-rose-100 rounded-full flex items-center justify-center mx-auto mb-4 group-hover:scale-110 transition-transform">
              <el-icon class="text-4xl text-rose-500"><WarningFilled /></el-icon>
            </div>
            <h3 class="font-black text-rose-700 text-xl mb-2 tracking-tight">Không tìm thấy dữ liệu!</h3>
            <p class="text-sm text-rose-500/80 font-medium leading-relaxed">
              Mã chứng chỉ này không tồn tại trên hệ thống hoặc đã bị thu hồi do vi phạm chính sách đào tạo.
            </p>
          </div>
        </transition>

      </div>
      
      <p class="mt-8 text-center text-slate-400 text-xs font-medium uppercase tracking-[0.2em]">
        &copy; 2026 GoalIn Education Group &bull; Secure Verification
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { Medal, Search, CircleCheckFilled, WarningFilled, Download, Loading } from '@element-plus/icons-vue';
import { useCertificationStore } from '../stores/certification.store';
import { CertificationService } from '../services/certification.service';
import { ElMessage } from 'element-plus';

const store = useCertificationStore();
const certCode = ref('');

const handleSearch = () => {
  const code = certCode.value.trim();
  if (!code) {
    ElMessage.warning("Vui lòng nhập mã chứng chỉ");
    return;
  }
  store.verifyCertificate(code);
};

const formatDate = (date: any) => {
  if (!date) return '02/04/2026'; // Mock cho bạn nếu backend trả null
  return new Date(date).toLocaleDateString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  });
};

const downloadPdf = async () => {
  const code = store.verifyResult?.certificateCode;
  if (!code) return;
  try {
    ElMessage.info("Đang khởi tạo file...");
    const res = await CertificationService.downloadPdf(code);
    const url = window.URL.createObjectURL(new Blob([res.data || res]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `Goalin_Cert_${code}.pdf`);
    document.body.appendChild(link);
    link.click();
    link.remove();
  } catch (error) {
    ElMessage.error("Lỗi tải file");
  }
};
</script>

<style scoped>
.verify-container {
  background-color: #f8fafc;
}

.label {
  @apply block text-[10px] text-slate-400 font-black uppercase tracking-widest mb-1;
}

.value {
  @apply text-lg font-black leading-tight;
}

.value-sm {
  @apply text-sm font-bold text-slate-700;
}

.result-card {
  animation: slideUp 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Custom Input Style */
input::placeholder {
  @apply text-slate-300;
}
</style>