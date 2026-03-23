<template>
  <div class="min-h-screen bg-gray-50 flex flex-col items-center justify-center p-4">
    <div class="max-w-3xl w-full bg-white rounded-2xl shadow-xl overflow-hidden animate-fade-in">
      
      <div class="bg-gradient-to-r from-indigo-600 to-purple-600 p-8 text-center text-white">
        <h1 class="text-3xl font-extrabold mb-2">Khởi tạo Lộ trình Cá nhân hóa</h1>
        <p class="text-indigo-100 text-sm md:text-base max-w-lg mx-auto">
          Để hệ thống Gợi ý lớp học và Nhóm phù hợp nhất, hãy cho chúng tôi biết bạn đang ở giai đoạn nào nhé!
        </p>
      </div>

      <div class="p-8">
        <h2 class="text-lg font-bold text-gray-700 text-center mb-6">
          Bạn đang ở khối lớp nào?
        </h2>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
          
          <div 
            class="relative border-2 rounded-xl p-6 cursor-pointer transition-all duration-300 hover:shadow-lg"
            :class="selectedType === 'TARGET_9_11' ? 'border-indigo-600 bg-indigo-50' : 'border-gray-200 hover:border-indigo-300'"
            @click="selectedType = 'TARGET_9_11'"
          >
            <div v-if="selectedType === 'TARGET_9_11'" class="absolute top-4 right-4 text-indigo-600">
              <el-icon size="24"><CircleCheckFilled /></el-icon>
            </div>
            
            <div class="w-14 h-14 bg-indigo-100 text-indigo-600 rounded-full flex items-center justify-center mb-4">
              <el-icon size="28"><Compass /></el-icon>
            </div>
            <h3 class="text-xl font-bold text-gray-800 mb-2">Lớp 9 - 11</h3>
            <p class="text-sm text-gray-500">
              Giai đoạn khám phá bản thân, định hình nhóm tính cách và xây dựng nền tảng tư duy vững chắc từ sớm.
            </p>
          </div>

          <div 
            class="relative border-2 rounded-xl p-6 cursor-pointer transition-all duration-300 hover:shadow-lg"
            :class="selectedType === 'TARGET_12' ? 'border-purple-600 bg-purple-50' : 'border-gray-200 hover:border-purple-300'"
            @click="selectedType = 'TARGET_12'"
          >
            <div v-if="selectedType === 'TARGET_12'" class="absolute top-4 right-4 text-purple-600">
              <el-icon size="24"><CircleCheckFilled /></el-icon>
            </div>

            <div class="w-14 h-14 bg-purple-100 text-purple-600 rounded-full flex items-center justify-center mb-4">
              <el-icon size="28"><Trophy /></el-icon>
            </div>
            <h3 class="text-xl font-bold text-gray-800 mb-2">Lớp 12</h3>
            <p class="text-sm text-gray-500">
              Giai đoạn chạy nước rút. Lộ trình tập trung cao độ vào việc chọn ngành, chọn nghề và luyện thi đại học.
            </p>
          </div>

        </div>

        <div class="flex justify-center">
          <el-button 
            type="primary" 
            size="large" 
            class="w-full md:w-1/2 !py-6 text-lg font-bold shadow-lg shadow-indigo-200"
            :disabled="!selectedType"
            :loading="store.loading"
            @click="handleContinue"
          >
            Tiếp tục xây dựng lộ trình <el-icon class="ml-2"><Right /></el-icon>
          </el-button>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { Compass, Trophy, CircleCheckFilled, Right } from '@element-plus/icons-vue';
import { useCoachingGroupStore } from '../stores/coaching_group.store';

const router = useRouter();
const store = useCoachingGroupStore();

const selectedType = ref<'TARGET_9_11' | 'TARGET_12' | null>(null);

const handleContinue = async () => {
  if (!selectedType.value) return;

  const success = await store.submitTargetType({ target_type: selectedType.value });
  
  if (success) {
    // Chuyển hướng sang màn hình tiếp theo (2.3. Lấy lớp gợi ý)
    router.push('/enrollment/coaching-group/suggested-pathway');
  }
};
</script>

<style scoped>
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in {
  animation: fadeIn 0.5s ease-out forwards;
}
</style>