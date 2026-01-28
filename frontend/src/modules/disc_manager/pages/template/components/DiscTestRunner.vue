<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Check, Warning, Trophy } from '@element-plus/icons-vue';
import DiscService, { type DiscPreviewResult } from '../../../services/disc.service';

// --- PROPS & STATE ---
const props = defineProps<{
  mode?: 'preview' | 'public';
  templateId?: number;
}>();

const route = useRoute();
const loading = ref(false);
const testData = ref<DiscPreviewResult | null>(null);
const answers = ref<Record<number, { most: number | null; least: number | null }>>({});

// State cho Popup kết quả Preview
const showResultDialog = ref(false);
const previewResult = ref({
  most: { D: 0, I: 0, S: 0, C: 0 },
  least: { D: 0, I: 0, S: 0, C: 0 },
  diff: { D: 0, I: 0, S: 0, C: 0 }
});

const isPreview = computed(() => props.mode === 'preview');

// --- LOGIC ---

// 1. Fetch dữ liệu
const initData = async () => {
  loading.value = true;
  try {
    const idOrCode = props.templateId ? props.templateId : (route.params.id || route.params.code);
    
    const res = isPreview.value
      ? await DiscService.previewTemplate(Number(idOrCode))
      : await DiscService.getPublicTest(String(idOrCode));

    if (res.code === 1000 && res.result) {
      testData.value = res.result;
      // Init mảng câu trả lời
      res.result.questions.forEach((q) => {
        answers.value[q.id] = { most: null, least: null };
      });
    }
  } catch (error) {
    console.error(error);
    ElMessage.error("Không thể tải bài test. Vui lòng kiểm tra lại đường dẫn.");
  } finally {
    loading.value = false;
  }
};

// 2. Xử lý chọn đáp án (Mutual Exclusion)
const handleSelect = (questionId: number, optionId: number, type: 'most' | 'least') => {
  const currentAns = answers.value[questionId];
  if (!currentAns) return;

  if (type === 'most') {
    if (currentAns.least === optionId) currentAns.least = null; // Bỏ chọn bên Least nếu trùng
    currentAns.most = currentAns.most === optionId ? null : optionId; // Toggle
  } else {
    if (currentAns.most === optionId) currentAns.most = null; // Bỏ chọn bên Most nếu trùng
    currentAns.least = currentAns.least === optionId ? null : optionId; // Toggle
  }
};

// 3. Tính điểm giả lập (Chỉ dùng cho Preview)
const calculatePreviewScore = () => {
  // Reset điểm
  const scores = {
    most: { D: 0, I: 0, S: 0, C: 0 },
    least: { D: 0, I: 0, S: 0, C: 0 },
    diff: { D: 0, I: 0, S: 0, C: 0 }
  };

  // Duyệt qua từng câu trả lời
  testData.value?.questions.forEach(q => {
    const userAns = answers.value[q.id];
    
    // Tìm option tương ứng để lấy DiscFactor (D, I, S, C)
    const mostOpt = q.options.find(o => o.id === userAns?.most);
    const leastOpt = q.options.find(o => o.id === userAns?.least);

    if (mostOpt) scores.most[mostOpt.discFactor as keyof typeof scores.most]++;
    if (leastOpt) scores.least[leastOpt.discFactor as keyof typeof scores.least]++;
  });

  // Tính hiệu (Diff = Most - Least)
  (['D', 'I', 'S', 'C'] as const).forEach(factor => {
    scores.diff[factor] = scores.most[factor] - scores.least[factor];
  });

  previewResult.value = scores;
  showResultDialog.value = true;
};

// 4. Submit
const handleSubmit = () => {
  if (!testData.value) return;

  // Validate: Check chưa làm hết
  const unansweredQuestions = testData.value.questions.filter(q => {
    const ans = answers.value[q.id];
    return !ans?.most || !ans?.least; 
  });

  if (unansweredQuestions.length > 0) {
    ElMessage.warning(`Bạn chưa hoàn thành ${unansweredQuestions.length} câu hỏi. Hãy kiểm tra lại!`);
    
    const firstUnansweredId = unansweredQuestions[0]?.id;
    const element = document.getElementById(`question-${firstUnansweredId}`);
    if (element) element.scrollIntoView({ behavior: 'smooth', block: 'center' });
    
    return;
  }

  if (isPreview.value) {
    calculatePreviewScore();
  } else {
    // Logic nộp bài thật (Call API)
    console.log("Submitting answers:", answers.value);
    ElMessage.success("Nộp bài thành công (Logic API chưa kích hoạt)");
  }
};

onMounted(() => {
  initData();
});
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50 to-indigo-50 font-sans text-slate-800" :class="isPreview ? 'pb-8' : 'py-8'" v-loading="loading">
    
    <div v-if="isPreview" class="sticky top-4 left-0 w-[95%] mx-auto z-50 rounded-full backdrop-blur-md bg-white/70 border border-white/50 shadow-lg text-orange-600 px-6 py-3 flex items-center justify-center gap-3 animate-fade-in-down">
      <div class="bg-orange-100 p-1.5 rounded-full">
         <el-icon class="text-orange-500 font-bold"><Warning /></el-icon>
      </div>
      <span class="font-bold text-sm tracking-wide">CHẾ ĐỘ XEM TRƯỚC (PREVIEW MODE) - KẾT QUẢ GIẢ LẬP</span>
    </div>

    <div class="max-w-4xl mx-auto px-4 relative z-10" :class="{ 'mt-8': isPreview }" v-if="testData">
      
      <div class="text-center mb-10 mt-4">
        <div class="inline-block mb-2 px-3 py-1 rounded-full bg-blue-100 text-blue-700 text-xs font-bold uppercase tracking-widest">
            Assessment
        </div>
        <h1 class="text-4xl md:text-5xl font-extrabold mb-4 bg-gradient-to-r from-blue-700 via-indigo-600 to-violet-600 bg-clip-text text-transparent drop-shadow-sm">
          {{ testData.template.title }}
        </h1>
        <p class="text-slate-500 max-w-2xl mx-auto text-lg leading-relaxed font-light">
          {{ testData.template.description }}
        </p>
      </div>

      <div class="space-y-8">
        <div 
          v-for="(q, index) in testData.questions" 
          :key="q.id" 
          :id="`question-${q.id}`"
          class="bg-white rounded-2xl shadow-lg border border-slate-100 overflow-hidden transition-all duration-300 hover:shadow-xl hover:-translate-y-1 group"
        >
          <div class="bg-gradient-to-r from-slate-50 to-white px-6 py-5 border-b border-slate-100 flex gap-4 items-start">
            <span class="flex-shrink-0 w-10 h-10 rounded-xl bg-gradient-to-br from-blue-500 to-indigo-600 text-white flex items-center justify-center font-bold text-lg shadow-blue-200 shadow-md">
              {{ index + 1 }}
            </span>
            <h3 class="text-slate-800 font-bold text-xl pt-1 select-none leading-snug">
              {{ q.content }}
            </h3>
          </div>

          <div class="p-6 md:p-8">
            <div class="grid grid-cols-12 gap-2 md:gap-4 mb-4 text-xs uppercase tracking-wider font-bold text-slate-400 text-center">
              <div class="col-span-8 md:col-span-8 text-left pl-4">Phương án lựa chọn</div>
              <div class="col-span-2 md:col-span-2 text-emerald-600">Giống nhất</div>
              <div class="col-span-2 md:col-span-2 text-rose-600">Khác nhất</div>
            </div>

            <div class="space-y-3">
              <div 
                v-for="opt in q.options" 
                :key="opt.id" 
                class="grid grid-cols-12 gap-2 md:gap-4 items-center p-4 rounded-xl border transition-all duration-300 cursor-pointer"
                :class="{ 
                  'bg-emerald-50/60 border-emerald-200': answers[q.id]?.most === opt.id,
                  'bg-rose-50/60 border-rose-200': answers[q.id]?.least === opt.id,
                  'bg-slate-50 border-transparent hover:bg-white hover:border-slate-200 hover:shadow-md': !answers[q.id]?.most && !answers[q.id]?.least
                }"
              >
                <div class="col-span-8 md:col-span-8 text-slate-700 font-medium pl-2 select-none text-base" @click="handleSelect(q.id, opt.id, 'most')">
                  {{ opt.content }}
                </div>

                <div class="col-span-2 md:col-span-2 flex justify-center">
                  <div 
                    class="w-8 h-8 rounded-full border-2 flex items-center justify-center transition-all duration-300 relative overflow-hidden"
                    :class="[
                      answers[q.id]?.most === opt.id 
                        ? 'border-transparent shadow-lg shadow-emerald-200 scale-110' 
                        : 'border-slate-200 text-transparent hover:border-emerald-300 bg-white'
                    ]"
                    @click.stop="handleSelect(q.id, opt.id, 'most')"
                  >
                    <div v-if="answers[q.id]?.most === opt.id" class="absolute inset-0 bg-gradient-to-tr from-emerald-400 to-teal-500"></div>
                    <el-icon class="relative z-10 text-white font-bold" v-if="answers[q.id]?.most === opt.id"><Check /></el-icon>
                  </div>
                </div>

                <div class="col-span-2 md:col-span-2 flex justify-center">
                  <div 
                    class="w-8 h-8 rounded-full border-2 flex items-center justify-center transition-all duration-300 relative overflow-hidden"
                    :class="[
                      answers[q.id]?.least === opt.id 
                        ? 'border-transparent shadow-lg shadow-rose-200 scale-110' 
                        : 'border-slate-200 text-transparent hover:border-rose-300 bg-white'
                    ]"
                    @click.stop="handleSelect(q.id, opt.id, 'least')"
                  >
                     <div v-if="answers[q.id]?.least === opt.id" class="absolute inset-0 bg-gradient-to-tr from-rose-400 to-pink-500"></div>
                     <el-icon class="relative z-10 text-white font-bold" v-if="answers[q.id]?.least === opt.id"><Check /></el-icon>
                  </div>
                </div>

              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="mt-12 mb-20 text-center">
        <button 
          class="group relative inline-flex items-center justify-center px-12 py-4 text-lg font-bold text-white transition-all duration-200 bg-gradient-to-r from-blue-600 to-indigo-600 rounded-full focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-indigo-600 hover:shadow-xl hover:shadow-blue-300 hover:-translate-y-1 active:scale-95"
          @click="handleSubmit"
        >
          <span>Hoàn thành bài Test</span>
          <el-icon class="ml-2 group-hover:translate-x-1 transition-transform"><Trophy /></el-icon>
          
          <div class="absolute inset-0 -translate-x-full group-hover:animate-[shimmer_1.5s_infinite] bg-gradient-to-r from-transparent via-white/20 to-transparent z-10 w-full h-full skew-x-12"></div>
        </button>
        
        <p v-if="isPreview" class="mt-6 text-slate-400 text-sm font-medium bg-slate-100 inline-block px-4 py-1 rounded-lg">
          <span class="w-2 h-2 rounded-full bg-orange-400 inline-block mr-2"></span>
          Bạn đang ở chế độ giả lập (Simulator)
        </p>
      </div>
    </div>

    <el-empty v-else-if="!loading" description="Không tìm thấy dữ liệu bài test" />

    <el-dialog
      v-model="showResultDialog"
      title="KẾT QUẢ CHẤM ĐIỂM (PREVIEW)"
      width="600px"
      center
      append-to-body
      class="rounded-xl overflow-hidden"
    >
      <div class="text-center p-4">
        <div class="bg-blue-50 text-blue-800 p-4 rounded-lg mb-6 text-sm flex items-start gap-3">
             <el-icon class="text-lg mt-0.5"><Warning /></el-icon>
             <div class="text-left">
                 <strong>Lưu ý:</strong> Đây là <strong>Điểm Thô (Raw Score)</strong> đếm trực tiếp từ đáp án bạn chọn. 
                 Hệ thống thực tế sẽ dùng điểm này tra cứu bảng Norms (trong Cấu hình) để vẽ biểu đồ và xuất báo cáo.
             </div>
        </div>

        <div class="grid grid-cols-4 gap-4 mb-8">
          <div class="bg-gradient-to-b from-red-50 to-white p-4 rounded-xl border border-red-100 shadow-sm">
            <div class="text-3xl font-black text-red-600 mb-1">D</div>
            <div class="text-[10px] text-gray-500 uppercase font-bold tracking-wider">Thống trị</div>
            <div class="mt-4 space-y-2 text-sm border-t border-red-100 pt-3">
              <div class="flex justify-between"><span>Most:</span> <span class="font-bold text-red-700">{{ previewResult.most.D }}</span></div>
              <div class="flex justify-between"><span>Least:</span> <span class="font-bold text-red-700">{{ previewResult.least.D }}</span></div>
              <div class="bg-red-100/50 rounded px-2 py-1 mt-1 flex justify-between font-bold text-red-800">
                 <span>Diff:</span> <span>{{ previewResult.diff.D }}</span>
              </div>
            </div>
          </div>

          <div class="bg-gradient-to-b from-yellow-50 to-white p-4 rounded-xl border border-yellow-100 shadow-sm">
            <div class="text-3xl font-black text-yellow-600 mb-1">I</div>
            <div class="text-[10px] text-gray-500 uppercase font-bold tracking-wider">Ảnh hưởng</div>
            <div class="mt-4 space-y-2 text-sm border-t border-yellow-100 pt-3">
              <div class="flex justify-between"><span>Most:</span> <span class="font-bold text-yellow-700">{{ previewResult.most.I }}</span></div>
              <div class="flex justify-between"><span>Least:</span> <span class="font-bold text-yellow-700">{{ previewResult.least.I }}</span></div>
              <div class="bg-yellow-100/50 rounded px-2 py-1 mt-1 flex justify-between font-bold text-yellow-800">
                 <span>Diff:</span> <span>{{ previewResult.diff.I }}</span>
              </div>
            </div>
          </div>

          <div class="bg-gradient-to-b from-green-50 to-white p-4 rounded-xl border border-green-100 shadow-sm">
            <div class="text-3xl font-black text-green-600 mb-1">S</div>
            <div class="text-[10px] text-gray-500 uppercase font-bold tracking-wider">Kiên định</div>
            <div class="mt-4 space-y-2 text-sm border-t border-green-100 pt-3">
              <div class="flex justify-between"><span>Most:</span> <span class="font-bold text-green-700">{{ previewResult.most.S }}</span></div>
              <div class="flex justify-between"><span>Least:</span> <span class="font-bold text-green-700">{{ previewResult.least.S }}</span></div>
              <div class="bg-green-100/50 rounded px-2 py-1 mt-1 flex justify-between font-bold text-green-800">
                 <span>Diff:</span> <span>{{ previewResult.diff.S }}</span>
              </div>
            </div>
          </div>

          <div class="bg-gradient-to-b from-blue-50 to-white p-4 rounded-xl border border-blue-100 shadow-sm">
            <div class="text-3xl font-black text-blue-600 mb-1">C</div>
            <div class="text-[10px] text-gray-500 uppercase font-bold tracking-wider">Tuân thủ</div>
            <div class="mt-4 space-y-2 text-sm border-t border-blue-100 pt-3">
              <div class="flex justify-between"><span>Most:</span> <span class="font-bold text-blue-700">{{ previewResult.most.C }}</span></div>
              <div class="flex justify-between"><span>Least:</span> <span class="font-bold text-blue-700">{{ previewResult.least.C }}</span></div>
              <div class="bg-blue-100/50 rounded px-2 py-1 mt-1 flex justify-between font-bold text-blue-800">
                 <span>Diff:</span> <span>{{ previewResult.diff.C }}</span>
              </div>
            </div>
          </div>
        </div>

        <el-button type="primary" size="large" class="w-full" @click="showResultDialog = false">Đóng kết quả</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<style scoped>
/* Animation nhẹ nhàng cho thanh Preview */
@keyframes fadeInDown {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}
.animate-fade-in-down {
  animation: fadeInDown 0.5s ease-out forwards;
}

/* Animation bóng sáng chạy qua nút */
@keyframes shimmer {
  100% {
    transform: translateX(100%);
  }
}
</style>