<template>
  <div class="min-h-screen bg-slate-50 p-6 md:p-10">
    <div class="mb-10 text-center max-w-2xl mx-auto">
      <div class="w-20 h-20 bg-gradient-to-tr from-yellow-400 to-orange-500 rounded-full flex items-center justify-center mx-auto mb-6 shadow-lg shadow-orange-200">
        <el-icon class="text-4xl text-white"><Trophy /></el-icon>
      </div>
      <h1 class="text-3xl font-black text-slate-800 tracking-tight mb-3">Tủ Khóa Chứng Chỉ</h1>
      <p class="text-slate-500">Nơi vinh danh những nỗ lực và quá trình nâng cấp bản thân của bạn tại Goalin.</p>
    </div>

    <div v-if="isLoading" class="flex justify-center py-20">
      <el-icon class="is-loading text-4xl text-blue-500"><Loading /></el-icon>
    </div>

    <div v-else-if="!certificates.length" class="text-center py-20 bg-white rounded-3xl border border-dashed border-slate-300 max-w-3xl mx-auto">
      <el-icon class="text-6xl text-slate-300 mb-4"><DocumentDelete /></el-icon>
      <h3 class="text-xl font-bold text-slate-700">Bạn chưa có chứng chỉ nào</h3>
      <p class="text-slate-500 mt-2 mb-6">Hãy hoàn thành các khóa học bắt buộc để nhận chứng nhận nhé!</p>
      <el-button type="primary" size="large" @click="goToCourses" class="font-bold rounded-xl px-8 shadow-md">
        KHÁM PHÁ KHÓA HỌC NGAY
      </el-button>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-8 max-w-7xl mx-auto">
      
      <div v-for="(cert, index) in certificates" :key="index" class="group bg-white rounded-3xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 border border-slate-100 flex flex-col">
        
        <div class="h-48 bg-slate-800 relative overflow-hidden flex items-center justify-center p-6 text-center">
          <div class="absolute inset-0 opacity-20" style="background-image: repeating-linear-gradient(45deg, #1e293b 25%, transparent 25%, transparent 75%, #1e293b 75%, #1e293b), repeating-linear-gradient(45deg, #1e293b 25%, #0f172a 25%, #0f172a 75%, #1e293b 75%, #1e293b); background-position: 0 0, 10px 10px; background-size: 20px 20px;"></div>
          
          <div class="relative z-10 border-2 border-yellow-500/50 p-4 w-full h-full flex flex-col items-center justify-center bg-slate-900/40 backdrop-blur-sm">
            <el-icon class="text-3xl text-yellow-500 mb-2"><Medal /></el-icon>
            <h4 class="text-white font-black uppercase tracking-widest text-sm line-clamp-2">{{ cert.courseName }}</h4>
          </div>
        </div>

        <div class="p-6 flex-1 flex flex-col">
          <div class="flex-1">
            <p class="text-xs font-bold text-slate-400 uppercase tracking-wider mb-1">Mã xác thực</p>
            <p class="font-mono text-blue-600 font-bold mb-4 bg-blue-50 inline-block px-3 py-1 rounded-lg">
              {{ cert.certificateCode }}
            </p>
            
            <p class="text-xs font-bold text-slate-400 uppercase tracking-wider mb-1">Ngày hoàn thành</p>
            <p class="text-slate-800 font-medium mb-6 flex items-center gap-2">
              <el-icon><Calendar /></el-icon> {{ formatDate(cert.issuedAt) }}
            </p>
          </div>

          <div class="flex gap-3 pt-6 border-t border-slate-100 mt-auto">
            <el-button type="primary" class="flex-1 font-bold rounded-xl" @click="downloadPdf(cert.certificateCode || '')">
              <el-icon class="mr-2"><Download /></el-icon> TẢI PDF
            </el-button>
            <el-tooltip content="Sao chép link xác thực để gắn vào CV" placement="top">
              <el-button plain class="flex-none rounded-xl" @click="copyVerifyLink(cert.certificateCode || '')">
                <el-icon><Link /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
        </div>

      </div>

    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { Trophy, Medal, Loading, DocumentDelete, Calendar, Download, Link } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { CertificationService } from '../services/certification.service';
import type { CertificateVerifyResponse } from '../models/certification.model';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

const router = useRouter();
const authStore = useAuthStore(); // Khởi tạo store
const certificates = ref<CertificateVerifyResponse[]>([]);
const isLoading = ref(true);

const fetchMyCertificates = async () => {
  try {
    // 1. Lấy userId thật từ state của Pinia
    const userId = authStore.user?.id; 
    
    // 2. Chặn nếu chưa đăng nhập hoặc mất session
    if (!userId) {
      ElMessage.warning("Vui lòng đăng nhập để xem chứng chỉ của bạn.");
      isLoading.value = false;
      return;
    }

    // 3. Gọi API với userId thật
    const res = await CertificationService.getMyCertificates(userId);
    
    // Xử lý linh hoạt format trả về từ axios
    const data = (res as any).data || res;
    certificates.value = data.result || [];

  } catch (error) {
    ElMessage.error("Không thể tải danh sách chứng chỉ");
    console.error("Lỗi fetch certificates:", error);
  } finally {
    isLoading.value = false;
  }
};

const downloadPdf = async (code: string) => {
  try {
    ElMessage.info("Đang khởi tạo file PDF...");
    const res = await CertificationService.downloadPdf(code);
    
    // Tạo link ảo để trình duyệt tải file blob
    const url = window.URL.createObjectURL(new Blob([res.data || res]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `Goalin_Certificate_${code}.pdf`);
    document.body.appendChild(link);
    link.click();
    link.remove();
  } catch (error) {
    ElMessage.error("Lỗi khi tải file PDF");
  }
};

const copyVerifyLink = (code: string) => {
  const verifyUrl = `${window.location.origin}/verify?code=${code}`;
  navigator.clipboard.writeText(verifyUrl);
  ElMessage.success("Đã sao chép link xác thực!");
};

const formatDate = (dateStr?: string) => {
  if (!dateStr) return '';
  return new Date(dateStr).toLocaleDateString('vi-VN');
};

const goToCourses = () => {
  router.push('/courses'); 
};

onMounted(() => {
  // Vì authStore có thể cần thời gian lấy profile nếu reload trang,
  // đảm bảo hàm này chạy sau khi đã có thông tin user
  if (authStore.user) {
    fetchMyCertificates();
  } else {
    // Nếu chưa có, đợi fetchUserProfile hoàn tất ở file App/Layout rồi mới fetch
    // Hoặc gọi lại fetchUserProfile ở đây nếu cần thiết
    authStore.fetchUserProfile().then(() => {
        fetchMyCertificates();
    });
  }
});
</script>