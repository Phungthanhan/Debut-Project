<template>
  <div class="min-h-screen bg-slate-50 flex flex-col items-center justify-center p-4">
    
    <div class="bg-white rounded-3xl shadow-xl shadow-slate-200/50 w-full max-w-md overflow-hidden relative border border-slate-100">
      
      <div class="h-2 w-full bg-gradient-to-r from-indigo-500 via-purple-500 to-pink-500"></div>
      
      <div class="p-8">
        <div class="flex justify-center mb-8">
          <div class="flex items-center gap-2">
            <div class="w-10 h-10 bg-slate-800 rounded-xl flex items-center justify-center text-white font-black text-xl">G</div>
            <span class="text-2xl font-black text-slate-800 tracking-tight">GOALIN.</span>
          </div>
        </div>

        <div v-if="status === 'LOADING'" class="text-center py-8">
          <el-icon class="is-loading text-4xl text-indigo-500 mb-4"><Loading /></el-icon>
          <h2 class="text-lg font-bold text-slate-800">Đang xử lý yêu cầu...</h2>
          <p class="text-sm text-slate-500 mt-2">Vui lòng đợi trong giây lát.</p>
        </div>

        <div v-else-if="status === 'ERROR'" class="text-center py-6">
          <div class="w-16 h-16 bg-rose-100 text-rose-600 rounded-full flex items-center justify-center mx-auto mb-4 text-3xl">✖</div>
          <h2 class="text-xl font-black text-slate-800">Liên kết không hợp lệ</h2>
          <p class="text-sm text-slate-500 mt-2">Đường dẫn hủy đăng ký này đã hết hạn hoặc không chính xác.</p>
        </div>

        <div v-else-if="status === 'SUCCESS'" class="animate-fade-in">
          <div class="text-center mb-6">
            <div class="w-16 h-16 bg-emerald-100 text-emerald-600 rounded-full flex items-center justify-center mx-auto mb-4 text-3xl">✓</div>
            <h2 class="text-xl font-black text-slate-800">Hủy đăng ký thành công</h2>
            <p class="text-sm text-slate-500 mt-2">Bạn sẽ không còn nhận được các email tự động từ chúng tôi nữa.</p>
          </div>

          <div class="bg-slate-50 border border-slate-100 rounded-2xl p-5 mt-6">
            <p class="font-bold text-slate-700 text-sm mb-3">Chúng tôi có thể làm tốt hơn ở đâu?</p>
            <p class="text-xs text-slate-500 mb-4">Ý kiến của bạn giúp Goalin cải thiện trải nghiệm tốt hơn (Không bắt buộc).</p>
            
            <el-radio-group v-model="selectedReason" class="flex flex-col gap-3 w-full !items-start">
              <el-radio label="Gửi email quá thường xuyên" class="!mr-0 w-full bg-white p-2 rounded-lg border border-slate-200" />
              <el-radio label="Nội dung không phù hợp với tôi" class="!mr-0 w-full bg-white p-2 rounded-lg border border-slate-200" />
              <el-radio label="Tôi đã mua/đăng ký dịch vụ rồi" class="!mr-0 w-full bg-white p-2 rounded-lg border border-slate-200" />
              <el-radio label="Lý do khác" class="!mr-0 w-full bg-white p-2 rounded-lg border border-slate-200" />
            </el-radio-group>

            <el-input 
              v-if="selectedReason === 'Lý do khác'" 
              v-model="otherReasonText" 
              placeholder="Nhập lý do của bạn..." 
              class="mt-3 !rounded-xl"
            />

            <el-button 
              type="primary" 
              class="w-full !rounded-xl !bg-slate-800 !border-none font-bold mt-4 !h-11"
              :disabled="!selectedReason"
              :loading="isSubmitting"
              @click="submitSurvey"
            >
              Gửi Góp Ý
            </el-button>
          </div>
        </div>

        <div v-else-if="status === 'SURVEY_DONE'" class="text-center py-6 animate-fade-in">
          <div class="text-4xl mb-4">💖</div>
          <h2 class="text-xl font-black text-slate-800">Cảm ơn bạn!</h2>
          <p class="text-sm text-slate-500 mt-2">Chúng tôi ghi nhận góp ý của bạn và sẽ không ngừng cải thiện dịch vụ. Chúc bạn một ngày tốt lành!</p>
        </div>

      </div>
    </div>
    
    <div class="mt-8 text-center">
      <p class="text-xs text-slate-400 font-medium">© 2026 Goalin CRM Automation. All rights reserved.</p>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { Loading } from '@element-plus/icons-vue';
import { crmPublicService } from '../services/crm-public.service';

const route = useRoute();

const status = ref<'LOADING' | 'SUCCESS' | 'ERROR' | 'SURVEY_DONE'>('LOADING');
const selectedReason = ref('');
const otherReasonText = ref('');
const isSubmitting = ref(false);

const leadId = Number(route.query.leadId);
const token = String(route.query.token);

onMounted(async () => {
  // Kiểm tra xem URL có đủ tham số không
  if (!leadId || !token || isNaN(leadId)) {
    status.value = 'ERROR';
    return;
  }

  // Gọi API Hủy đăng ký ngay khi trang vừa load
  try {
    await crmPublicService.unsubscribe(leadId, token);
    status.value = 'SUCCESS';
  } catch (error) {
    status.value = 'ERROR';
  }
});

const submitSurvey = async () => {
  if (!selectedReason.value) return;
  
  isSubmitting.value = true;
  const finalReason = selectedReason.value === 'Lý do khác' ? otherReasonText.value : selectedReason.value;
  
  try {
    await crmPublicService.submitReason(leadId, token, finalReason);
    status.value = 'SURVEY_DONE';
  } catch (error) {
    // Kể cả lỗi mạng cũng cứ báo done cho khách hàng đỡ phiền
    status.value = 'SURVEY_DONE'; 
  } finally {
    isSubmitting.value = false;
  }
};
</script>

<style scoped>
/* Ghi đè CSS của Element Plus Radio để nó full width */
:deep(.el-radio__label) {
  width: 100%;
  white-space: normal;
}
</style>