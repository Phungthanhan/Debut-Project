<script setup lang="ts">
import { onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useDiscStore } from '../../stores/disc.store';
import { Back, Checked, RefreshRight, DocumentChecked } from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';
import { onUnmounted, ref } from 'vue'; // Nhớ import onUnmounted

const route = useRoute();
const router = useRouter();
const store = useDiscStore();
const reportId = Number(route.params.id);

onMounted(() => {
  if (reportId) {
    store.fetchReportForEdit(reportId);
  }
});

// Mapping tiêu đề tiếng Việt (Reuse từ file trước hoặc import chung)
const SECTION_LABELS: Record<string, string> = {
  // === CHUNG ===
  overview: 'Tổng quan hành vi',

  // === KHỐI HỌC SINH (Student) ===
  academicProfile: '1. Hồ sơ cá nhân học tập',
  naturalCompetence: '2. Năng lực tự nhiên',
  motivationAndEmotion: '3. Động lực & cảm xúc học đường',
  communicationStyle: '4. Phong cách giao tiếp',
  growthEnvironment: '5. Môi trường phát triển',
  careerOrientation: '6. Định hướng nghề nghiệp',
  personalRoadmap: '7. Lộ trình cá nhân hóa',

  // === KHỐI NGƯỜI ĐI LÀM (Professional) ===
  professionalBehavior: 'Hồ sơ hành vi nghề nghiệp',
  professionalStrengths: 'Thế mạnh chuyên môn',
  careerBlindSpots: 'Điểm mù sự nghiệp',
  leadershipStyle: 'Phong cách lãnh đạo',
  officeCommunication: 'Giao tiếp công sở',
  organizationalPositioning: 'Định vị trong tổ chức',
  careerReorientation: 'Tái định hướng sự nghiệp',
  
  // Các key cũ (dự phòng)
  strengths: 'Điểm mạnh nổi bật',
  weaknesses: 'Điểm cần khắc phục',
  motivationAndStress: '3. Động lực & cảm xúc học đường'
};

const getLabel = (key: string) => SECTION_LABELS[key] || key;

// Hàm xử lý Publish
const handlePublish = async () => {
    await ElMessageBox.confirm(
        'Sau khi duyệt, người dùng sẽ xem được kết quả này ngay lập tức. Bạn chắc chắn chứ?',
        'Xác nhận công khai',
        { confirmButtonText: 'Duyệt & Public', cancelButtonText: 'Hủy', type: 'warning' }
    );
    
    await store.saveReport('PUBLISH');
    router.push({ name: 'DiscReviewQueue' }); // Quay về list
};

const cooldown = ref(0);
let cooldownInterval: any = null;
const COOLDOWN_SECONDS = 30;

const storageKey = `cooldown_regen_${reportId}`;

const startCooldownTimer = (seconds: number) => {
    cooldown.value = seconds;
    
    // Clear interval cũ nếu có để tránh chạy chồng chéo
    if (cooldownInterval) clearInterval(cooldownInterval);

    cooldownInterval = setInterval(() => {
        cooldown.value--;
        if (cooldown.value <= 0) {
            clearInterval(cooldownInterval);
            localStorage.removeItem(storageKey); // Xóa storage khi hết giờ
        }
    }, 1000);
};
const handleBeforeUnload = () => {
    if (reportId) {
        // Gọi API nhả khóa ngay lập tức (sử dụng sendBeacon nếu muốn chắc chắn hơn, 
        // nhưng gọi store action ở đây cũng tạm ổn)
        store.releaseReportLock(reportId);
    }
};
onMounted(() => {
    if (reportId) {
        store.fetchReportForEdit(reportId);

        window.addEventListener('beforeunload', handleBeforeUnload);
        
        // --- LOGIC CHỐNG F5 ---
        const savedEndTime = localStorage.getItem(storageKey);
        if (savedEndTime) {
            const endTime = parseInt(savedEndTime, 10);
            const now = Date.now();
            
            // Nếu thời gian kết thúc vẫn còn trong tương lai
            if (endTime > now) {
                const remainingSeconds = Math.ceil((endTime - now) / 1000);
                startCooldownTimer(remainingSeconds);
            } else {
                // Đã hết hạn trong lúc tắt máy -> Xóa
                localStorage.removeItem(storageKey);
            }
        }
    }
});

onUnmounted(() => {
    if (cooldownInterval) clearInterval(cooldownInterval);
    window.removeEventListener('beforeunload', handleBeforeUnload);

    // 3. [QUAN TRỌNG] Gọi API nhả khóa khi component bị hủy (Navigate đi trang khác)
    if (reportId) {
        store.releaseReportLock(reportId);
    }
});

const handleRegenerate = async () => {
    if (cooldown.value > 0) return;

    try {
        await ElMessageBox.confirm(
            'Nội dung cũ sẽ bị mất. Mỗi lần tạo lại sẽ tốn chi phí. Bạn chắc chắn chứ?',
            'Xác nhận',
            {
                confirmButtonText: 'Tạo lại',
                cancelButtonText: 'Hủy',
                type: 'warning'
            }
        );
    } catch (e) {
        return;
    }

    await store.regenerateAI(reportId);

    // 1. Tính thời điểm kết thúc: Hiện tại + 30s
    const endTime = Date.now() + (COOLDOWN_SECONDS * 1000);
    
    // 2. Lưu vào LocalStorage
    localStorage.setItem(storageKey, endTime.toString());

    // 3. Bắt đầu đếm
    startCooldownTimer(COOLDOWN_SECONDS);
};
</script>

<template>
  <div class="min-h-screen bg-gray-100 flex flex-col h-screen">
    
    <div class="bg-white border-b px-6 py-3 flex justify-between items-center shadow-sm z-10">
      <div class="flex items-center gap-4">
        <el-button link :icon="Back" @click="router.back()">Quay lại</el-button>
        <div>
           <h1 class="text-lg font-bold text-gray-800">Biên tập báo cáo #{{ reportId }}</h1>
           <div class="text-xs text-gray-500 flex gap-2">
              <span>Học viên: <b>{{ store.editingReport?.user_name }}</b></span>
              <span>•</span>
              <span :class="store.editingReport?.status === 'PUBLISHED' ? 'text-green-600' : 'text-orange-500'">
                {{ store.editingReport?.status === 'PUBLISHED' ? 'Đã công khai' : 'Đang chờ duyệt' }}
              </span>
           </div>
        </div>
      </div>

      <div class="flex gap-3">
        <el-button 
            :icon="RefreshRight" 
            @click="handleRegenerate" 
            :loading="store.loading"
            :disabled="cooldown > 0" 
            :type="cooldown > 0 ? 'info' : 'default'"
        >
            {{ cooldown > 0 ? `Đợi ${cooldown}s` : 'AI Viết lại' }}
        </el-button>
        <el-button @click="store.saveReport('SAVE_DRAFT')" :loading="store.submitting">
            Lưu nháp
        </el-button>
        <el-button type="primary" :icon="DocumentChecked" @click="handlePublish" :loading="store.submitting">
            Duyệt & Công khai
        </el-button>
      </div>
    </div>

    <div v-if="store.editingReport && store.editedContent" class="flex-grow flex overflow-hidden">
      
      <div class="w-1/2 bg-gray-50 border-r overflow-y-auto p-6 custom-scrollbar">
         <h3 class="font-bold text-gray-500 uppercase text-xs mb-4 top-0 bg-gray-50 py-2 border-b">
            🤖 Nội dung AI Gốc (Tham khảo)
         </h3>
         
         <div v-for="(value, key) in store.originalContent" :key="key" class="mb-8 opacity-70 hover:opacity-100 transition-opacity">
            <label class="block font-bold text-gray-700 mb-2 border-l-2 border-gray-400 pl-2">
                {{ getLabel(String(key)) }}
            </label>
            
            <div v-if="typeof value === 'string'" class="text-sm text-gray-800 bg-gray-200/50 p-3 rounded whitespace-pre-line">
                {{ value }}
            </div>
            
            <ul v-else-if="Array.isArray(value)" class="list-disc pl-5 text-sm text-gray-800 bg-gray-200/50 p-3 rounded">
                <li v-for="(item, idx) in value" :key="idx">{{ item }}</li>
            </ul>

            <div v-else-if="typeof value === 'object'" class="bg-gray-200/50 p-3 rounded text-sm">
                <div v-for="(subVal, subKey) in value" :key="subKey" class="mb-2">
                    <span class="font-semibold">{{ subKey }}:</span> {{ subVal }}
                </div>
            </div>
         </div>
      </div>

      <div class="w-1/2 bg-white overflow-y-auto p-6 custom-scrollbar relative">
         <h3 class="font-bold text-blue-600 uppercase text-xs mb-4 top-0 bg-white py-2 border-b z-10">
            ✍️ Bản chỉnh sửa (Chính thức)
         </h3>

         <div v-for="(value, key) in store.editedContent" :key="key" class="mb-8">
            <div class="flex justify-between items-center mb-2">
                <label class="font-bold text-blue-800 border-l-4 border-blue-500 pl-2">
                    {{ getLabel(String(key)) }}
                </label>
                <el-button link size="small" type="info" 
                    @click="store.editedContent[key] = store.originalContent[key]">
                    Reset mục này
                </el-button>
            </div>

            <div v-if="typeof value === 'string'">
                <el-input 
                    v-model="store.editedContent[key]" 
                    type="textarea" 
                    :autosize="{ minRows: 3, maxRows: 10 }"
                    class="!text-base !leading-relaxed"
                />
            </div>

            <div v-else-if="Array.isArray(value)">
                <p class="text-xs text-gray-400 mb-1">Mỗi dòng là một ý:</p>
                <div v-for="(item, idx) in value" :key="idx" class="flex gap-2 mb-2">
                    <span class="text-gray-400 mt-1">•</span>
                    <el-input 
                        v-model="store.editedContent[key][idx]" 
                        type="textarea" 
                        autosize 
                    />
                    <el-button link type="danger" size="small" @click="store.editedContent[key].splice(idx, 1)">X</el-button>
                </div>
                <el-button size="small" dashed class="w-full" @click="store.editedContent[key].push('')">+ Thêm ý</el-button>
            </div>

            <div v-else-if="typeof value === 'object'" class="pl-4 border-l border-gray-100">
                <div v-for="(subVal, subKey) in value" :key="subKey" class="mb-4">
                    <label class="text-sm font-semibold text-gray-600 block mb-1">{{ subKey }}</label>
                    <el-input 
                        v-model="store.editedContent[key][subKey]" 
                        type="textarea" 
                        autosize 
                    />
                </div>
            </div>

         </div>

         <div class="h-20"></div>
      </div>
    </div>

    <div v-else class="flex-grow flex items-center justify-center">
        <el-skeleton animated />
    </div>
  </div>
</template>

<style scoped>
/* Scrollbar đẹp hơn cho editor */
.custom-scrollbar::-webkit-scrollbar {
  width: 8px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f1f1;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>