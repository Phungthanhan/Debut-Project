<template>
  <div class="p-6 bg-gray-50 min-h-screen">

    <div v-if="!selectedProgram" class="max-w-7xl mx-auto">
      <h1 class="text-3xl font-bold mb-8 text-gray-800 border-l-8 border-blue-600 pl-4">
        Chương Trình Cộng Đồng & Workshop
      </h1>

      <div v-if="loading" class="flex flex-col items-center justify-center py-20">
        <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mb-4"></div>
        <p class="text-gray-500 font-medium">Đang tải dữ liệu...</p>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
        <div v-for="program in programs" :key="program.id"
          class="bg-white rounded-2xl shadow-sm hover:shadow-xl transition-all duration-300 border border-gray-200 overflow-hidden flex flex-col h-full group">

          <div class="relative h-52 overflow-hidden cursor-pointer" @click="viewDetail(program.id)">
            <img :src="program.thumbnail || 'https://placehold.co/600x400?text=Workshop'"
              class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110"
              alt="Thumbnail" />
            <div class="absolute inset-0 bg-black/20 group-hover:bg-black/10 transition-colors"></div>
            <span v-if="isEnrolled(program.id)"
              class="absolute top-3 right-3 bg-green-500 text-white text-xs font-bold px-3 py-1 rounded-full shadow-md">
              ĐÃ THAM GIA
            </span>
          </div>

          <div class="p-6 flex flex-col flex-grow">
            <h3
              class="font-bold text-xl mb-3 text-gray-800 line-clamp-2 min-h-[3.5rem] group-hover:text-blue-600 transition-colors cursor-pointer"
              @click="viewDetail(program.id)">
              {{ program.title }}
            </h3>

            <p class="text-gray-600 text-sm mb-4 line-clamp-3 flex-grow">
              {{ program.description }}
            </p>

            <div class="text-xs text-gray-500 border-t pt-4 mt-auto space-y-2">
              <div class="flex items-center gap-2">
                <span>📅</span>
                <span>Ngày tạo: {{ formatDate(program.createdAt || new Date().toISOString()) }}</span>
              </div>
            </div>
          </div>

          <div class="p-4 bg-gray-50 border-t flex gap-3">
            <button @click="viewDetail(program.id)"
              class="flex-1 border border-blue-600 text-blue-600 py-2.5 rounded-xl hover:bg-blue-50 transition font-bold text-sm">
              Xem Chi Tiết
            </button>

            <button @click="handleEnroll(program.id)" :disabled="isEnrolled(program.id)" :class="[
              'flex-1 py-2.5 rounded-xl transition font-bold text-sm shadow-sm',
              isEnrolled(program.id)
                ? 'bg-gray-300 text-gray-500 cursor-not-allowed border border-gray-300'
                : 'bg-blue-600 text-white hover:bg-blue-700 hover:shadow-md'
            ]">
              {{ isEnrolled(program.id) ? 'Đã Đăng Ký' : 'Đăng Ký' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <div v-else
      class="max-w-6xl mx-auto bg-white rounded-2xl shadow-xl overflow-hidden animate-fade-in my-8 border border-gray-100">

      <div class="p-4 border-b bg-gray-50 flex items-center">
        <button @click="store.selectedProgram = null"
          class="text-gray-600 hover:text-blue-600 flex items-center gap-2 font-bold transition">
          <span class="text-xl">←</span> Quay lại danh sách
        </button>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-2">

        <div class="relative w-full h-72 md:h-[500px] bg-gray-200">
          <img :src="selectedProgram.thumbnail || 'https://placehold.co/600x400?text=Chi+Tiet'"
            class="w-full h-full object-cover" alt="Detail Image" />
        </div>

        <div class="p-8 md:p-10 flex flex-col justify-center">
          <div class="inline-block bg-blue-100 text-blue-700 text-xs font-bold px-3 py-1 rounded-full mb-4 w-fit">
            WORKSHOP ID: #{{ selectedProgram.id }}
          </div>

          <h1 class="text-3xl md:text-4xl font-extrabold text-gray-900 mb-6 leading-tight">
            {{ selectedProgram.title }}
          </h1>

          <div class="space-y-4 mb-8 text-gray-600 text-base">
            <div class="flex items-center gap-3">
              <span class="text-xl">📅</span>
              <span><strong>Bắt đầu:</strong> {{ formatDate(selectedProgram.startDate || selectedProgram.createdAt)
              }}</span>
            </div>
            <div class="flex items-center gap-3">
              <span class="text-xl">💰</span>
              <span><strong>Học phí:</strong>
                <span :class="selectedProgram.price > 0 ? 'text-red-600 font-bold' : 'text-green-600 font-bold'">
                  {{ selectedProgram.price > 0 ? selectedProgram.price.toLocaleString() + ' đ' : 'Miễn phí' }}
                </span>
              </span>
            </div>
            <div class="flex items-center gap-3">
              <span class="text-xl">📍</span>
              <span><strong>Trạng thái:</strong>
                <span v-if="isEnrolled(selectedProgram.id)" class="text-blue-600 font-bold ml-1">Bạn đã tham gia</span>
                <span v-else class="text-green-600 font-bold ml-1">Đang mở đăng ký</span>
              </span>
            </div>
          </div>

          <div class="mb-6 p-4 rounded-xl border transition-all"
            :class="isEnrolled(selectedProgram.id) ? 'bg-blue-50 border-blue-200' : 'bg-gray-100 border-gray-200'">

            <div class="flex items-start gap-3">
              <div class="p-2 rounded-lg shrink-0"
                :class="isEnrolled(selectedProgram.id) ? 'bg-blue-600 text-white' : 'bg-gray-400 text-white'">
                <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24"
                  stroke="currentColor">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M17 8h2a2 2 0 012 2v6a2 2 0 01-2 2h-2v4l-4-4H9a1.994 1.994 0 01-1.414-.586m0 0L11 14h4a2 2 0 002-2V6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2v4l.586-.586z" />
                </svg>
              </div>

              <div class="flex flex-col">
                <h4 class="font-bold text-gray-900 mb-1">Tham gia nhóm lớp Zalo</h4>

                <div v-if="selectedProgram.workshopRules?.zaloGroupLink">
                  <p class="text-sm text-gray-600 mb-2">Trao đổi với giảng viên và các bạn học viên khác tại đây.</p>

                  <component :is="isEnrolled(selectedProgram.id) ? 'a' : 'span'"
                    :href="isEnrolled(selectedProgram.id) ? selectedProgram.workshopRules.zaloGroupLink : undefined"
                    :target="isEnrolled(selectedProgram.id) ? '_blank' : undefined"
                    class="inline-flex items-center font-bold text-sm break-all"
                    :class="isEnrolled(selectedProgram.id) ? 'text-blue-600 hover:underline cursor-pointer' : 'text-gray-500 cursor-text select-text'">

                    <span v-if="isEnrolled(selectedProgram.id)">👉 Bấm vào đây để tham gia ngay</span>
                    <span v-else>Link nhóm: {{ selectedProgram.workshopRules.zaloGroupLink }}</span>

                  </component>
                </div>

                <div v-else>
                  <p class="text-sm text-gray-500 italic">Chưa có thông tin nhóm Zalo cho workshop này.</p>
                </div>

              </div>
            </div>
          </div>
          <button @click="handleEnroll(selectedProgram.id)" :disabled="isEnrolled(selectedProgram.id)" :class="[
            'w-full font-bold py-4 px-6 rounded-xl transition-all shadow-lg transform text-lg flex items-center justify-center gap-2',
            isEnrolled(selectedProgram.id)
              ? 'bg-gray-200 text-gray-500 cursor-not-allowed'
              : 'bg-blue-600 text-white hover:bg-blue-700 hover:-translate-y-1 hover:shadow-blue-200'
          ]">
            <span v-if="isEnrolled(selectedProgram.id)">✓ BẠN ĐÃ ĐĂNG KÝ RỒI</span>
            <span v-else>🚀 Đăng Ký Tham Gia Ngay</span>
          </button>
        </div>
      </div>

      <div class="p-10 border-t bg-gray-50/50">
        <h3 class="text-2xl font-bold mb-6 text-gray-800 flex items-center gap-2">
          📝 Mô tả nội dung
        </h3>
        <div
          class="text-gray-700 leading-relaxed whitespace-pre-line text-lg bg-white p-6 rounded-xl border border-gray-200 shadow-sm">
          {{ selectedProgram.description }}
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useInteractionStore } from "@/modules/interaction_feedback/stores/interaction.store";
import { storeToRefs } from "pinia";

const store = useInteractionStore();
const { programs, selectedProgram, loading, enrollmentStatuses } = storeToRefs(store);

const formatDate = (dateString?: string) => {
  if (!dateString) return 'Chưa cập nhật';
  return new Date(dateString).toLocaleDateString('vi-VN', {
    weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
  });
};

const isEnrolled = (programId: number): boolean => {
  const rawStatus = enrollmentStatuses.value[programId];
  if (!rawStatus) return false;
  const status = rawStatus.toUpperCase();
  const activeStatuses = ['REGISTERED', 'REGISTERED_PENDING', 'COMPLETED', 'RATED'];
  return activeStatuses.includes(status);
};

const viewDetail = (id: number) => {
  store.fetchProgramDetail(id);
};

const handleEnroll = async (id: number) => {
  await store.enrollProgram(id);
};

onMounted(() => {
  store.fetchPrograms();
});
</script>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>