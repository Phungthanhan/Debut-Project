<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElSkeleton } from 'element-plus';
import { Star, StarHalf, MessageSquareWarning } from 'lucide-vue-next';
import BaseButton from "@/shared/components/base/BaseButton.vue";

// 👇 IMPORT STORE
import { useFeedbackResultStore } from "@/modules/class_service_management/stores/feedbackResult.store";
import { storeToRefs } from "pinia";

const route = useRoute();
const router = useRouter();
const resultId = Number(route.params.id);

const store = useFeedbackResultStore();
const { detail, loading } = storeToRefs(store);

onMounted(() => {
   store.fetchDetail(resultId);
});

// 👇 GIỮ NGUYÊN HÀM CHECK RATING CỦA BẠN
const isRatingValue = (val: string) => {
   const num = Number(val);
   return !isNaN(num) && num >= 0 && num <= 5;
};
</script>

<template>
   <div class="p-6 max-w-6xl mx-auto space-y-6">
      <div class="flex items-center justify-between">
         <div class="flex items-center gap-4">
            <BaseButton variant="outline" size="icon" @click="router.back()">←</BaseButton>
            <div>
               <h1 class="text-2xl font-bold text-gray-900 tracking-tight">Chi tiết Bài làm</h1>
               <p class="text-sm text-gray-500" v-if="detail">ID Bài nộp: #{{ detail?.id }}</p>
            </div>
         </div>
      </div>

      <div v-if="loading" class="bg-white p-6 rounded-lg shadow-sm border space-y-4">
         <ElSkeleton :rows="5" animated />
      </div>

      <div v-else-if="detail" class="grid grid-cols-1 lg:grid-cols-12 gap-6">
         <div class="lg:col-span-4 space-y-6">
            <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-200 sticky top-6">
               <h3 class="font-bold text-gray-800 border-b pb-3 mb-4 flex items-center gap-2">📂 Thông tin hồ sơ</h3>
               <div class="space-y-5">
                  <div class="group">
                     <label class="block text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Học viên</label>
                     <div class="flex items-center gap-3">
                        <div
                           class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 font-bold text-lg">
                           {{ detail.studentName ? detail.studentName.charAt(0).toUpperCase() : 'U' }}
                        </div>
                        <div>
                           <p class="font-bold text-gray-900">{{ detail.studentName || 'Unknown' }}</p>
                           <p class="text-xs text-gray-500">Student</p>
                        </div>
                     </div>
                  </div>
                  <div><label class="block text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Lớp
                        học</label>
                     <p class="font-medium text-gray-900 bg-gray-50 p-2 rounded border border-gray-100">{{
                        detail.className }}</p>
                  </div>
                  <div><label class="block text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Form đánh
                        giá</label>
                     <p class="font-medium text-gray-900">{{ detail.formName }}</p>
                  </div>
                  <div><label class="block text-xs font-bold text-gray-400 uppercase tracking-wider mb-1">Thời gian
                        nộp</label>
                     <p class="font-mono text-sm text-gray-700">{{ new Date(detail.submittedAt).toLocaleString('vi-VN')
                        }}</p>
                  </div>
               </div>
            </div>
         </div>

         <div class="lg:col-span-8">
            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
               <div class="bg-gray-50 px-6 py-4 border-b border-gray-200 flex justify-between items-center">
                  <h3 class="font-bold text-gray-800">Nội dung trả lời</h3>
                  <span class="bg-blue-600 text-white text-xs font-bold px-2.5 py-1 rounded-full">{{
                     detail.answers.length }} câu hỏi</span>
               </div>

               <div class="divide-y divide-gray-100">
                  <div v-for="(ans, index) in detail.answers" :key="index"
                     class="p-6 hover:bg-blue-50/30 transition-colors group">
                     <div class="flex gap-4">
                        <span
                           class="flex-shrink-0 w-8 h-8 flex items-center justify-center bg-gray-100 text-gray-500 font-bold rounded-lg text-sm group-hover:bg-blue-600 group-hover:text-white transition-colors">
                           {{ index + 1 }}
                        </span>

                        <div class="flex-1 space-y-3">
                           <p class="font-bold text-gray-900 text-base leading-snug">{{ ans.questionContent }}</p>

                           <div class="relative">
                              <div class="absolute left-0 top-0 bottom-0 w-1 bg-blue-200 rounded-full"></div>
                              <div class="pl-4 py-1">

                                 <div v-if="ans.answerValue && isRatingValue(ans.answerValue)">
                                    <div class="flex items-center gap-3">
                                       <span class="font-bold text-3xl text-gray-900">{{ ans.answerValue }}</span>

                                       <div class="flex items-center gap-1 pb-1">
                                          <template v-for="i in 5" :key="i">
                                             <Star v-if="i <= Math.floor(Number(ans.answerValue))" class="w-5 h-5"
                                                color="#facc15" fill="#facc15" stroke-width="1.5" />
                                             <StarHalf
                                                v-else-if="i === Math.ceil(Number(ans.answerValue)) && Number(ans.answerValue) % 1 !== 0"
                                                class="w-5 h-5" color="#facc15" fill="#facc15" stroke-width="1.5" />
                                             <Star v-else class="w-5 h-5" color="#e5e7eb" fill="#f3f4f6"
                                                stroke-width="1.5" />
                                          </template>
                                       </div>
                                    </div>

                                    <div v-if="Number(ans.answerValue) < 5 && ans.note"
                                       class="mt-3 bg-red-100 p-3 rounded-lg border border-red-200 flex gap-3">
                                       <div class="mt-0.5">
                                          <MessageSquareWarning class="w-4 h-4 text-red-600" />
                                       </div>
                                       <div>
                                          <p class="text-xs font-bold text-red-600 uppercase mb-1">Lý do đánh giá thấp:
                                          </p>
                                          <p class="text-sm text-gray-800 italic leading-relaxed">{{ ans.note }}</p>
                                       </div>
                                    </div>
                                 </div>

                                 <div v-else-if="ans.answerValue">
                                    <p class="text-gray-700 text-sm whitespace-pre-line leading-relaxed">{{
                                       ans.answerValue }}</p>
                                 </div>

                                 <p class="text-gray-400 text-sm italic" v-else>
                                    (Người dùng không trả lời câu hỏi này)
                                 </p>
                              </div>
                           </div>
                        </div>
                     </div>
                  </div>
               </div>
            </div>
         </div>
      </div>
   </div>
</template>