<script setup lang="ts">
import { onMounted, computed, ref, onUnmounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useDiscStore } from '../../stores/disc.store';
import DiscService, { type DiscAttemptDetail } from '../../services/disc.service'; 
import { 
    Back, RefreshRight, DocumentChecked, 
    DataBoard, Aim, ChatLineSquare, Loading 
} from '@element-plus/icons-vue';
import { ElMessageBox } from 'element-plus';

// --- IMPORT CHART.JS ---
import { Bar } from 'vue-chartjs';
import {
    Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale
} from 'chart.js';

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale);

const route = useRoute();
const router = useRouter();
const store = useDiscStore();
const reportId = Number(route.params.id);

// --- STATE ---
const drawerVisible = ref(false);
const activeDrawerTab = ref('disc'); 
const discDetail = ref<DiscAttemptDetail | null>(null); // Dữ liệu chi tiết (Có tiêu đề câu hỏi)
const loadingDetail = ref(false);
const activeChartTab = ref('graph3');

// --- CONFIG CHART ---
const getChartColor = (opacity = 0.8) => ({
    D: `rgba(239, 68, 68, ${opacity})`,
    I: `rgba(234, 179, 8, ${opacity})`,
    S: `rgba(34, 197, 94, ${opacity})`,
    C: `rgba(59, 130, 246, ${opacity})`
});

const chartData = computed(() => {
    // Ưu tiên lấy từ discDetail để đồng bộ, nếu chưa load xong thì fallback
    const scores = discDetail.value?.basicResult?.chart_scores || store.editingReport?.disc_scores;
    
    if (!scores) return { labels: [], datasets: [] };

    let d=0, i=0, s=0, c=0;

    if (discDetail.value) {
        const prefix = `${activeChartTab.value}_`; 
        d = scores[`${prefix}D`] || 0;
        i = scores[`${prefix}I`] || 0;
        s = scores[`${prefix}S`] || 0;
        c = scores[`${prefix}C`] || 0;
    } else {
        d = scores['D'] || 0;
        i = scores['I'] || 0;
        s = scores['S'] || 0;
        c = scores['C'] || 0;
    }

    return {
        labels: ['D', 'I', 'S', 'C'],
        datasets: [{
            label: 'Điểm',
            backgroundColor: [getChartColor().D, getChartColor().I, getChartColor().S, getChartColor().C],
            data: [d, i, s, c],
            borderRadius: 4,
            barThickness: 40,
        }]
    };
});

const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: { legend: { display: false } },
    scales: {
        y: { beginAtZero: true, max: 100, grid: { color: '#f3f4f6' } },
        x: { grid: { display: false } }
    }
};

// --- LOGIC FETCH CHI TIẾT ---
const fetchDiscDetail = async () => {
    const attemptId = store.editingReport?.attempt_id || store.editingReport?.attemptId;
    
    if (!attemptId) return;
    
    loadingDetail.value = true;
    try {
        const res = await DiscService.getAttemptDetail(attemptId);
        if (res.code === 1000) {
            discDetail.value = res.result;
        }
    } catch (e) {
        console.error(e);
    } finally {
        loadingDetail.value = false;
    }
};

watch(drawerVisible, (newVal) => {
    if (newVal && !discDetail.value) {
        fetchDiscDetail();
    }
});

const getFactorColorClass = (factor: string) => {
    switch (factor) {
        case 'D': return 'text-red-600 bg-red-100';
        case 'I': return 'text-yellow-600 bg-yellow-100';
        case 'S': return 'text-green-600 bg-green-100';
        case 'C': return 'text-blue-600 bg-blue-100';
        default: return 'text-gray-600 bg-gray-100';
    }
}

// --- TỪ ĐIỂN DỊCH ---
const SECTION_LABELS: Record<string, string> = {
  executiveSummary: 'Tóm tắt & Tổng quan chung',
  surveyContextAnalysis: 'Phân tích vấn đề hiện tại (Từ khảo sát)',
  hollandCareerMatrix: 'Định hướng Nghề nghiệp & Sở thích (Holland)',
  actionableRoadmap: 'Lộ trình hành động cá nhân hóa',
  academicAndLearning: 'Hồ sơ học tập & Áp lực thi cử',
  socialAndCommunication: 'Tương tác xã hội & Giao tiếp học đường',
  parentalGuide: 'Góc nhìn & Lời khuyên dành cho Cha mẹ',
  behavioralProfile: 'Hồ sơ hành vi & Động lực làm việc',
  leadershipAndCommunication: 'Phong cách Lãnh đạo & Giao tiếp công sở',
  blindSpotsAndRisks: 'Điểm mù sự nghiệp & Rủi ro cản trở',
  coreProblem: 'Nhận định vấn đề cốt lõi',
  expertPerspective: 'Góc nhìn & Giải pháp từ chuyên gia',
  learningStyle: 'Phong cách tiếp thu & ghi nhớ',
  examPressure: 'Phản ứng với áp lực phòng thi',
  strengthsInSchool: 'Thế mạnh nổi trội trong lớp',
  peerInteraction: 'Cách tương tác với bạn bè',
  conflictResolution: 'Xử lý mâu thuẫn & bạo lực học đường',
  hollandAnalysis: 'Giải mã Đam mê / Sở thích nghề nghiệp',
  topMajors: 'Top 3 Khối thi / Ngành học phù hợp',
  idealEnvironment: 'Môi trường phát triển lý tưởng',
  howToUnderstand: 'Cách thấu hiểu tâm lý con',
  howToMotivate: 'Cách tạo động lực không áp lực',
  skillsToTrain: 'Kỹ năng mềm cần rèn luyện',
  suggestedActivities: 'Hoạt động ngoại khóa đề xuất',
  workStyle: 'Phong cách làm việc & ra quyết định',
  intrinsicMotivation: 'Động lực sâu xa bên trong',
  leadershipStyle: 'Kiểu dẫn dắt & Quản lý team',
  influenceAndSales: 'Năng lực thuyết phục & Bán hàng',
  officeCommunication: 'Cách giao tiếp khéo léo nơi công sở',
  idealCulture: 'Văn hóa doanh nghiệp chống Burnout',
  topRoles: 'Top 3 Vị trí phát huy tối đa tiềm năng',
  careerBlindSpots: 'Thói quen vô thức cản trở thăng tiến',
  stressTriggers: 'Yếu tố gây stress & Cách phòng tránh',
  shortTerm30Days: 'Kế hoạch hành động 30 ngày',
  longTermGrowth: 'Định hướng phát triển dài hạn',
};

const getLabel = (key: string) => SECTION_LABELS[key] || key;

// --- LOGIC BUTTONS ---
const handlePublish = async () => {
    await ElMessageBox.confirm(
        'Sau khi duyệt, người dùng sẽ xem được kết quả này ngay lập tức. Bạn chắc chắn chứ?',
        'Xác nhận công khai',
        { confirmButtonText: 'Duyệt & Public', cancelButtonText: 'Hủy', type: 'warning' }
    );
    await store.saveReport('PUBLISH');
    router.push({ name: 'DiscReviewQueue' }); 
};

const cooldown = ref(0);
let cooldownInterval: any = null;
const COOLDOWN_SECONDS = 30;
const storageKey = `cooldown_regen_${reportId}`;

const startCooldownTimer = (seconds: number) => {
    cooldown.value = seconds;
    if (cooldownInterval) clearInterval(cooldownInterval);
    cooldownInterval = setInterval(() => {
        cooldown.value--;
        if (cooldown.value <= 0) {
            clearInterval(cooldownInterval);
            localStorage.removeItem(storageKey); 
        }
    }, 1000);
};

const handleBeforeUnload = () => { if (reportId) store.releaseReportLock(reportId); };

onMounted(() => {
    if (reportId) {
        store.fetchReportForEdit(reportId);
        window.addEventListener('beforeunload', handleBeforeUnload);
        const savedEndTime = localStorage.getItem(storageKey);
        if (savedEndTime) {
            const endTime = parseInt(savedEndTime, 10);
            const now = Date.now();
            if (endTime > now) startCooldownTimer(Math.ceil((endTime - now) / 1000));
            else localStorage.removeItem(storageKey);
        }
    }
});

onUnmounted(() => {
    if (cooldownInterval) clearInterval(cooldownInterval);
    window.removeEventListener('beforeunload', handleBeforeUnload);
    if (reportId) store.releaseReportLock(reportId);
});

const handleRegenerate = async () => {
    if (cooldown.value > 0) return;
    try {
        await ElMessageBox.confirm(
            'Nội dung cũ sẽ bị mất. Mỗi lần tạo lại sẽ tốn chi phí. Bạn chắc chắn chứ?',
            'Xác nhận', { confirmButtonText: 'Tạo lại', cancelButtonText: 'Hủy', type: 'warning' }
        );
    } catch (e) { return; }
    await store.regenerateAI(reportId);
    const endTime = Date.now() + (COOLDOWN_SECONDS * 1000);
    localStorage.setItem(storageKey, endTime.toString());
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
           <div class="text-xs text-gray-500 flex gap-2 items-center">
              <span>Học viên: <b>{{ store.editingReport?.user_name || store.editingReport?.userName }}</b></span>
              <el-tag size="small" effect="plain" class="ml-2">
    {{ 
       store.editingReport?.target_type === 'undergraduate' ? 'Sinh viên ĐH' :
       store.editingReport?.target_type === 'student' ? 'Học sinh' : 
       store.editingReport?.target_type 
    }}
</el-tag>
           </div>
        </div>
      </div>

      <div class="flex gap-3 items-center">
        <el-button type="info" plain :icon="DataBoard" @click="drawerVisible = true">
            Xem hồ sơ gốc
        </el-button>
        
        <div class="h-6 w-px bg-gray-300 mx-2"></div>

        <el-button 
            v-permission="'DISC_REPORT_REGENERATE'"
            :icon="RefreshRight" 
            @click="handleRegenerate" 
            :loading="store.loading"
            :disabled="cooldown > 0" 
            :type="cooldown > 0 ? 'info' : 'default'"
        >
            {{ cooldown > 0 ? `Wait ${cooldown}s` : 'AI Viết lại' }}
        </el-button>
        
        <el-button v-permission="'DISC_REPORT_EDIT_DRAFT'" @click="store.saveReport('SAVE_DRAFT')" :loading="store.submitting">
            Lưu nháp
        </el-button>

        <el-button v-permission="'DISC_REPORT_PUBLISH'" type="primary" :icon="DocumentChecked" @click="handlePublish" :loading="store.submitting">
            Duyệt & Public
        </el-button>
      </div>
    </div>

    <div v-if="store.editingReport && store.editedContent" class="flex-grow flex overflow-hidden">
      
      <div class="w-1/2 bg-gray-50 border-r overflow-y-auto p-6 custom-scrollbar">
         <h3 class="font-bold text-gray-500 uppercase text-xs mb-4 sticky top-0 bg-gray-50 py-2 border-b z-10 flex justify-between">
            <span>🤖 Nội dung AI Gốc</span>
            <span class="text-[10px] bg-gray-200 px-2 rounded">Read-only</span>
         </h3>
         
         <div v-for="(value, key) in store.originalContent" :key="key" class="mb-8 opacity-80 hover:opacity-100 transition-opacity">
            <label class="block font-bold text-gray-700 mb-2 border-l-2 border-gray-400 pl-2">
                {{ getLabel(String(key)) }}
            </label>
            
            <div v-if="typeof value === 'string'" class="text-sm text-gray-800 bg-white p-3 rounded border border-gray-200 whitespace-pre-line shadow-sm">
                {{ value }}
            </div>
            
            <ul v-else-if="Array.isArray(value)" class="list-disc pl-5 text-sm text-gray-800 bg-white p-3 rounded border border-gray-200 shadow-sm">
                <li v-for="(item, idx) in value" :key="idx">{{ item }}</li>
            </ul>

            <div v-else-if="typeof value === 'object'" class="bg-white p-3 rounded border border-gray-200 text-sm shadow-sm">
                <div v-for="(subVal, subKey) in value" :key="subKey" class="mb-3">
                    <span class="font-semibold text-gray-700 block mb-1 text-xs uppercase">{{ getLabel(String(subKey)) }}</span> 
                    <span class="text-gray-600 block pl-2 border-l-2 border-gray-100">{{ subVal }}</span>
                </div>
            </div>
         </div>
      </div>

      <div class="w-1/2 bg-white overflow-y-auto p-6 custom-scrollbar relative">
         <h3 class="font-bold text-blue-600 uppercase text-xs mb-4 sticky top-0 bg-white py-2 border-b z-10 flex justify-between">
            <span>✍️ Bản chỉnh sửa (Chính thức)</span>
            <span class="text-[10px] text-green-600 bg-green-50 px-2 rounded">Sẽ hiển thị cho user</span>
         </h3>

         <div v-for="(value, key) in store.editedContent" :key="key" class="mb-8">
            <div class="flex justify-between items-center mb-2">
                <label class="font-bold text-blue-800 border-l-4 border-blue-500 pl-2">
                    {{ getLabel(String(key)) }}
                </label>
                <el-button link size="small" type="info" @click="store.editedContent[key] = JSON.parse(JSON.stringify(store.originalContent[key]))">
                    Reset mục này
                </el-button>
            </div>

            <div v-if="typeof value === 'string'">
                <el-input v-model="store.editedContent[key]" type="textarea" :autosize="{ minRows: 3, maxRows: 15 }" class="!text-base !leading-relaxed shadow-sm" />
            </div>

            <div v-else-if="Array.isArray(value)">
                <div v-for="(item, idx) in value" :key="idx" class="flex gap-2 mb-2 items-start">
                    <span class="text-gray-400 mt-2 text-xs">•</span>
                    <el-input v-model="store.editedContent[key][idx]" type="textarea" autosize />
                    <el-button link type="danger" size="small" @click="store.editedContent[key].splice(idx, 1)">✕</el-button>
                </div>
                <el-button size="small" plain class="w-full mt-2 border-dashed" @click="store.editedContent[key].push('')">+ Thêm ý</el-button>
            </div>

            <div v-else-if="typeof value === 'object'" class="pl-4 border-l-2 border-blue-50 py-2">
                <div v-for="(subVal, subKey) in value" :key="subKey" class="mb-4">
                    <label class="text-xs font-bold text-gray-500 uppercase block mb-1">{{ getLabel(String(subKey)) }}</label>
                    <el-input v-model="store.editedContent[key][subKey]" type="textarea" autosize />
                </div>
            </div>
         </div>
         <div class="h-20"></div>
      </div>
    </div>

    <el-drawer 
        v-model="drawerVisible" 
        title="Hồ sơ dữ liệu gốc" 
        size="650px" 
        append-to-body
        class="custom-drawer"
    >
        <div v-if="loadingDetail" class="h-full flex items-center justify-center">
             <div class="text-center">
                 <el-icon class="is-loading text-3xl text-blue-500"><Loading /></el-icon>
                 <p class="mt-2 text-gray-400 text-sm">Đang tải dữ liệu chi tiết...</p>
             </div>
        </div>

        <div v-else class="h-full flex flex-col">
            <el-tabs v-model="activeDrawerTab" class="flex-grow flex flex-col overflow-hidden">
                
                <el-tab-pane label="DISC & Câu trả lời" name="disc" class="h-full overflow-hidden flex flex-col">
                     <div class="flex-grow overflow-y-auto custom-scrollbar p-1 pb-20">
                        
                        <div class="bg-white p-4 rounded-xl border border-slate-200 mb-4 shadow-sm">
                             <h4 class="font-bold text-slate-700 mb-2 flex items-center gap-2 text-sm">
                                <el-icon><DataBoard /></el-icon> Biểu đồ DISC
                                <el-radio-group v-model="activeChartTab" size="small" class="ml-auto">
                                    <el-radio-button label="graph1">Most</el-radio-button>
                                    <el-radio-button label="graph2">Least</el-radio-button>
                                    <el-radio-button label="graph3">Diff</el-radio-button>
                                </el-radio-group>
                             </h4>
                             <div class="h-64 relative">
                                <Bar :data="chartData" :options="chartOptions" />
                             </div>
                        </div>

                        <div class="mb-4">
                             <h4 class="font-bold text-slate-700 mb-2 flex items-center gap-2 text-sm sticky top-0 bg-white py-2 z-10 border-b">
                                <el-icon><DocumentChecked /></el-icon> Chi tiết lựa chọn của User
                             </h4>
                             <div v-if="discDetail?.answers && discDetail.answers.length > 0" class="space-y-3">
                                <div v-for="(ans, idx) in discDetail.answers" :key="idx" class="border border-slate-100 rounded-lg p-3 bg-white shadow-sm hover:shadow-md transition-shadow">
                                    <div class="font-bold text-xs text-slate-500 mb-2 flex justify-between">
                                        <span>CÂU HỎI #{{ idx + 1 }}</span>
                                        <span class="bg-gray-100 px-2 rounded">{{ ans.questionContent }}</span>
                                    </div>
                                    <div class="grid grid-cols-2 gap-2 text-xs">
                                        <div class="bg-emerald-50 border border-emerald-100 p-2 rounded relative overflow-hidden">
                                            <div class="absolute top-0 right-0 bg-emerald-100 text-emerald-600 text-[9px] font-bold px-1.5 rounded-bl">MOST</div>
                                            <p class="font-medium text-slate-700 pr-6 line-clamp-2" :title="ans.mostOptionContent">{{ ans.mostOptionContent }}</p>
                                            <span class="inline-block mt-1 px-1.5 py-0.5 rounded text-[9px] font-bold" :class="getFactorColorClass(ans.mostFactor || 'D')">
                                                Nhóm {{ ans.mostFactor }}
                                            </span>
                                        </div>
                                        <div class="bg-rose-50 border border-rose-100 p-2 rounded relative overflow-hidden">
                                            <div class="absolute top-0 right-0 bg-rose-100 text-rose-600 text-[9px] font-bold px-1.5 rounded-bl">LEAST</div>
                                            <p class="font-medium text-slate-700 pr-6 line-clamp-2" :title="ans.leastOptionContent">{{ ans.leastOptionContent }}</p>
                                            <span class="inline-block mt-1 px-1.5 py-0.5 rounded text-[9px] font-bold bg-gray-200 text-gray-500">
                                                Nhóm {{ ans.leastFactor }}
                                            </span>
                                        </div>
                                    </div>
                                </div>
                             </div>
                             <el-empty v-else description="Không tìm thấy chi tiết bài làm" :image-size="60" />
                        </div>
                     </div>
                </el-tab-pane>

                <el-tab-pane label="Holland" name="holland" class="h-full overflow-y-auto custom-scrollbar p-4">
                    <div v-if="discDetail?.hollandCode" class="flex flex-col h-full">
                        <div class="bg-orange-50 p-6 rounded-xl border border-orange-200 text-center mb-6">
                            <h4 class="font-bold text-orange-800 text-sm uppercase tracking-wide mb-2">Mã Holland</h4>
                            <span class="text-6xl font-black text-orange-600 tracking-widest drop-shadow-sm">
                                {{ discDetail.hollandCode }}
                            </span>
                        </div>

                        <h4 class="font-bold text-slate-700 mb-3 flex items-center gap-2 text-sm">
                            <el-icon><Aim /></el-icon> Ý nghĩa các nhóm nổi trội
                        </h4>

                        <div class="space-y-3">
                            <div v-for="char in discDetail.hollandCode.split('')" :key="char" 
                                 class="flex gap-3 bg-white p-3 rounded-lg border border-slate-100 shadow-sm">
                                
                                <div class="w-10 h-10 flex-shrink-0 rounded-lg flex items-center justify-center font-bold text-white text-lg"
                                     :class="{
                                        'bg-red-500': char === 'R',
                                        'bg-purple-500': char === 'I',
                                        'bg-pink-500': char === 'A',
                                        'bg-orange-400': char === 'S',
                                        'bg-blue-500': char === 'E',
                                        'bg-slate-500': char === 'C'
                                     }">
                                    {{ char }}
                                </div>

                                <div>
                                    <h5 class="font-bold text-slate-700">
                                        <span v-if="char === 'R'">REALISTIC - Kỹ thuật</span>
                                        <span v-if="char === 'I'">INVESTIGATIVE - Nghiên cứu</span>
                                        <span v-if="char === 'A'">ARTISTIC - Nghệ thuật</span>
                                        <span v-if="char === 'S'">SOCIAL - Xã hội</span>
                                        <span v-if="char === 'E'">ENTERPRISING - Quản lý</span>
                                        <span v-if="char === 'C'">CONVENTIONAL - Nghiệp vụ</span>
                                    </h5>
                                    <p class="text-xs text-slate-500 mt-1 leading-relaxed">
                                        <span v-if="char === 'R'">Thích làm việc với đồ vật, máy móc, dụng cụ, cây cối, con vật. Ưa hoạt động thể chất, ngoài trời.</span>
                                        <span v-if="char === 'I'">Thích quan sát, tìm tòi, học hỏi, đánh giá, phân tích để giải quyết vấn đề. Tư duy logic, khoa học.</span>
                                        <span v-if="char === 'A'">Có khả năng nghệ thuật, sáng tạo, trực giác mạnh, thích làm việc trong các tình huống không cấu trúc.</span>
                                        <span v-if="char === 'S'">Thích làm việc với con người: huấn luyện, chữa trị, chăm sóc. Có khả năng ngôn ngữ, kiên nhẫn.</span>
                                        <span v-if="char === 'E'">Thích làm việc với con người để tác động, thuyết phục, lãnh đạo, quản lý vì mục tiêu kinh tế/tổ chức.</span>
                                        <span v-if="char === 'C'">Thích làm việc với dữ liệu, con số. Làm việc chi tiết, tỉ mỉ, tuân thủ quy trình, có tổ chức.</span>
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                    <el-empty v-else description="Chưa làm bài Holland" :image-size="100" />
                </el-tab-pane>

                <el-tab-pane label="Khảo sát" name="survey" class="h-full overflow-y-auto custom-scrollbar p-2">
                    <div class="bg-emerald-50 p-4 rounded-xl border border-emerald-200 min-h-full">
                        <h4 class="font-bold text-emerald-800 mb-4 flex items-center gap-2 border-b border-emerald-200 pb-2">
                            <el-icon><ChatLineSquare /></el-icon> Khảo sát nhu cầu & Vấn đề
                        </h4>
                        
                        <div v-if="discDetail?.surveyDetails && discDetail.surveyDetails.length > 0" class="space-y-4 pb-20">
                            <div v-for="item in discDetail.surveyDetails" :key="item.questionId" class="bg-white p-3 rounded-lg border border-emerald-100 shadow-sm">
                                <p class="text-emerald-700 font-bold text-xs mb-1 uppercase tracking-wide flex gap-2 items-start">
                                    <el-icon class="mt-0.5"><ChatLineSquare /></el-icon>
                                    {{ item.questionText }}
                                </p>
                                <div class="pl-5">
                                    <ul v-if="Array.isArray(item.answerContent)" class="list-disc pl-4 text-slate-700 text-sm space-y-1">
                                        <li v-for="(ans, idx) in item.answerContent" :key="idx">{{ ans }}</li>
                                    </ul>
                                    <p v-else class="text-slate-700 text-sm leading-relaxed">
                                        {{ item.answerContent }}
                                    </p>
                                </div>
                            </div>
                        </div>
                        <el-empty v-else description="Chưa làm khảo sát" :image-size="100" />
                    </div>
                </el-tab-pane>

            </el-tabs>
        </div>
    </el-drawer>

    <div v-if="!store.editingReport" class="flex-grow flex items-center justify-center">
        <el-skeleton animated class="w-1/2 p-6" />
    </div>
  </div>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f1f1; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }

:deep(.el-drawer__body) { padding: 0 !important; overflow: hidden; }
:deep(.el-tabs__header) { margin-bottom: 0; padding: 0 16px; background: #fff; border-bottom: 1px solid #e2e8f0; }
:deep(.el-tabs__content) { height: 100%; overflow: hidden; }
</style>