<template>
  <div class="h-[calc(100vh-64px)] bg-gray-50 flex flex-col p-4 md:p-6 overflow-hidden">
    
    <div class="flex justify-between items-center mb-4 shrink-0">
      <div class="flex items-center gap-3">
        <el-button :icon="Back" circle @click="$router.push('/portal/kanban')" />
        <div>
          <h1 class="text-xl font-bold text-gray-800 flex items-center gap-2">
            {{ editForm.student_name || 'Khách hàng #' + route.params.id }}
            <el-tag size="small" type="success" effect="dark" class="rounded-full">Đang tư vấn</el-tag>
          </h1>
          <p class="text-xs text-gray-500 mt-1 flex items-center gap-2">
            <el-icon><Monitor /></el-icon> Nguồn: {{ leadStore.leadDetail?.utm_source || 'Tự nhiên' }}
          </p>
        </div>
      </div>

      <div class="flex gap-2">
        <el-button type="danger" plain class="font-bold">Đánh Rớt</el-button>
        <el-button type="success" class="font-bold shadow-md shadow-green-200" @click="showConvertModal = true">
          <el-icon class="mr-1"><Trophy /></el-icon> Chốt Đơn (Convert)
        </el-button>
      </div>
    </div>

    <div class="flex-1 grid grid-cols-1 lg:grid-cols-3 gap-6 overflow-hidden" v-loading="leadStore.loading">
      
      <div class="col-span-1 bg-white rounded-xl shadow-sm border border-gray-200 flex flex-col overflow-hidden">
        <div class="bg-indigo-50 px-4 py-3 border-b border-indigo-100 font-bold text-indigo-800 flex justify-between items-center shrink-0">
          Thông tin liên hệ
          <el-button size="small" type="primary" :loading="isSaving" @click="handleSaveInfo">Lưu</el-button>
        </div>
        
        <div class="p-4 overflow-y-auto flex-1 custom-scrollbar">
          <el-form label-position="top">
            <el-form-item label="Họ và Tên">
              <el-input v-model="editForm.student_name" prefix-icon="User" />
            </el-form-item>
            <el-form-item label="Số điện thoại">
              <el-input v-model="editForm.phone" prefix-icon="Phone" />
            </el-form-item>
            <el-form-item label="Email">
              <el-input v-model="editForm.email" prefix-icon="Message" />
            </el-form-item>
            
            <el-divider border-style="dashed" />
            
            <el-form-item label="Ghi chú từ Cộng tác viên" v-if="editForm.affiliate_note">
              <div class="bg-yellow-50 text-yellow-800 p-3 rounded-md border border-yellow-200 text-sm w-full">
                {{ editForm.affiliate_note }}
              </div>
            </el-form-item>

            <el-form-item label="Ghi chú riêng của Sale">
              <el-input 
                v-model="editForm.sale_note" 
                type="textarea" 
                rows="4" 
                placeholder="Nhập thông tin khai thác được, nỗi đau của khách..." 
              />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <div class="col-span-1 lg:col-span-2 flex flex-col overflow-hidden gap-4">
        
        <div class="rounded-xl p-4 shrink-0 shadow-sm border" :class="discBanner.bgClass">
          <div class="flex items-start gap-4">
            <div class="w-12 h-12 rounded-full bg-white/20 flex items-center justify-center text-2xl font-black text-white shrink-0">
              {{ discBanner.type }}
            </div>
            <div>
              <h3 class="font-bold text-white text-lg">{{ discBanner.title }}</h3>
              <p class="text-white/90 text-sm mt-1 leading-relaxed">
                <span class="font-bold">Kịch bản khuyên dùng:</span> {{ discBanner.advice }}
              </p>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-xl shadow-sm border border-gray-200 flex-1 flex flex-col overflow-hidden">
          <el-tabs v-model="activeTab" class="custom-tabs shrink-0 px-4 pt-2 border-b border-gray-100">
            <el-tabPane label="Lịch sử (Timeline)" name="history"></el-tabPane>
            <el-tabPane label="Gọi điện" name="call"></el-tabPane>
            <el-tabPane label="Gửi Email" name="email"></el-tabPane>
          </el-tabs>

          <div class="flex-1 overflow-y-auto p-4 bg-gray-50/50 custom-scrollbar">
            
            <div v-show="activeTab === 'history'">
              <el-timeline v-if="leadStore.histories.length > 0">
                <el-timeline-item 
                  v-for="(log, idx) in leadStore.histories" 
                  :key="idx" 
                  :timestamp="formatDate(log.created_at)"
                  :type="idx === 0 ? 'primary' : 'info'"
                  placement="top"
                >
                  <el-card shadow="never" class="border-gray-100">
                    <p class="text-sm text-gray-700">
                      Chuyển trạng thái từ 
                      <el-tag size="small" type="info">{{ log.old_stage_id || 'Mới' }}</el-tag>
                      sang 
                      <el-tag size="small" type="success">{{ log.new_stage_id }}</el-tag>
                    </p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-else description="Chưa có lịch sử dịch chuyển thẻ" :image-size="80" />
            </div>

            <div v-show="activeTab === 'call'" class="text-center py-10">
              <el-button type="success" size="large" circle class="!w-16 !h-16 !text-2xl shadow-lg shadow-green-200">
                <el-icon><Microphone /></el-icon>
              </el-button>
              <p class="mt-4 text-gray-500 font-bold">Bấm để gọi qua tổng đài IP</p>
            </div>

            <div v-show="activeTab === 'email'">
               <el-input type="textarea" rows="5" placeholder="Soạn nội dung Email..." />
               <el-button type="primary" class="mt-3">Gửi Email</el-button>
            </div>

          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router';
import { useCrmsLeadStore } from '../stores/crms-lead.store';
import { Back, Monitor, Trophy, Microphone, User, Phone, Message } from '@element-plus/icons-vue';

const route = useRoute();
const leadId = Number(route.params.id);
const leadStore = useCrmsLeadStore();

const activeTab = ref('history');
const isSaving = ref(false);
const showConvertModal = ref(false); // Modal chốt đơn

// Form Bindings (Sẽ hứng dữ liệu từ custom_data của JSONB)
const editForm = ref({
  student_name: '',
  phone: '',
  email: '',
  affiliate_note: '',
  sale_note: '',
  disc_type: 'Unknown' // Ví dụ: 'D', 'I', 'S', 'C'
});

onMounted(async () => {
  await leadStore.fetchDetailAndHistory(leadId);
  syncDataToForm();
});

const syncDataToForm = () => {
  if (leadStore.leadDetail && leadStore.leadDetail.custom_data) {
    const data = leadStore.leadDetail.custom_data;
    editForm.value = {
      student_name: data.student_name || '',
      phone: data.phone || '',
      email: data.email || '',
      affiliate_note: data.affiliate_note || '',
      sale_note: data.sale_note || '',
      disc_type: data.disc_type || 'Unknown'
    };
  }
};

const handleSaveInfo = async () => {
  isSaving.value = true;
  await leadStore.saveCustomData(leadId, editForm.value);
  isSaving.value = false;
};

// ==========================================
// TÍNH TOÁN BANNER DISC THÔNG MINH
// ==========================================
const discBanner = computed(() => {
  const type = editForm.value.disc_type?.toUpperCase();
  
  if (type === 'D') return { type: 'D', title: 'Nhóm Thống trị (Dominance)', advice: 'Nói ngắn gọn, đi thẳng vào kết quả. Tránh kể lể rườm rà. Tập trung vào lợi ích cốt lõi.', bgClass: 'bg-gradient-to-r from-red-500 to-rose-600 border-red-400' };
  
  if (type === 'I') return { type: 'I', title: 'Nhóm Ảnh hưởng (Influence)', advice: 'Khen ngợi, tạo không khí vui vẻ. Kể câu chuyện thành công của người khác. Đừng ép họ đọc số liệu.', bgClass: 'bg-gradient-to-r from-yellow-400 to-orange-500 border-yellow-300' };
  
  if (type === 'S') return { type: 'S', title: 'Nhóm Kiên định (Steadiness)', advice: 'Nói chậm, nhẹ nhàng, chân thành. Cung cấp sự an toàn và bảo đảm. Cho họ thời gian suy nghĩ, không dồn ép chốt sale.', bgClass: 'bg-gradient-to-r from-emerald-500 to-green-600 border-green-400' };
  
  if (type === 'C') return { type: 'C', title: 'Nhóm Tuân thủ (Compliance)', advice: 'Đưa ra số liệu, biểu đồ, bằng chứng rõ ràng. Trả lời chi tiết mọi thắc mắc. Đừng nói phóng đại.', bgClass: 'bg-gradient-to-r from-blue-500 to-indigo-600 border-blue-400' };

  // Fallback nếu chưa làm test DISC
  return { type: '?', title: 'Khách hàng chưa làm bài test DISC', advice: 'Hãy gửi link test cho khách hoặc giao tiếp thận trọng, dò hỏi để đoán nhóm tính cách.', bgClass: 'bg-gradient-to-r from-gray-600 to-gray-700 border-gray-500' };
});

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleString('vi-VN');
};
</script>

<style scoped>
/* Vuốt mượt */
.custom-scrollbar::-webkit-scrollbar { width: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background-color: #cbd5e1; border-radius: 4px; }

/* Ẩn gạch chân mặc định của Tabs */
.custom-tabs :deep(.el-tabs__nav-wrap::after) { display: none; }
.custom-tabs :deep(.el-tabs__item) { font-weight: bold; }
</style>