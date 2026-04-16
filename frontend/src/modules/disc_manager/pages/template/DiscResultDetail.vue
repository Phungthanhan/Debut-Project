<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
    Back, Unlock, UserFilled, Message, DataAnalysis, 
    Aim, ChatLineSquare, DocumentChecked
} from '@element-plus/icons-vue';
import DiscService, { type DiscAttemptDetail } from '../../services/disc.service';

// Import Chart.js
import { Bar } from 'vue-chartjs';
import {
    Chart as ChartJS, Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale
} from 'chart.js';

ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale);

const route = useRoute();
const router = useRouter();
const loading = ref(false);
const detail = ref<DiscAttemptDetail | null>(null);

// State cho Tabs
const activeContentTab = ref('disc'); // 'disc' | 'holland' | 'survey'
const activeChartTab = ref('graph3'); 

// --- CONFIG CHART ---
const getChartColor = (opacity = 0.8) => ({
    D: `rgba(239, 68, 68, ${opacity})`, 
    I: `rgba(234, 179, 8, ${opacity})`, 
    S: `rgba(34, 197, 94, ${opacity})`, 
    C: `rgba(59, 130, 246, ${opacity})`  
});

const chartData = computed(() => {
    const scores = detail.value?.basicResult?.chart_scores;
    if (!scores) return { labels: [], datasets: [] };

    const prefix = `${activeChartTab.value}_`; 

    const d = scores[`${prefix}D`] || 0;
    const i = scores[`${prefix}I`] || 0;
    const s = scores[`${prefix}S`] || 0;
    const c = scores[`${prefix}C`] || 0;

    return {
        labels: ['D', 'I', 'S', 'C'],
        datasets: [{
            label: 'Điểm số',
            backgroundColor: [getChartColor().D, getChartColor().I, getChartColor().S, getChartColor().C],
            data: [d, i, s, c],
            borderRadius: 6,
            barThickness: 50,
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
    },
    animation: { duration: 500 }
};

// --- ACTIONS ---
const fetchDetail = async () => {
    loading.value = true;
    try {
        const res = await DiscService.getAttemptDetail(Number(route.params.id));
        if (res.code === 1000) {
            detail.value = res.result;
        }
    } catch (e) {
        ElMessage.error('Không tải được dữ liệu chi tiết');
    } finally {
        loading.value = false;
    }
};

const handleUnlock = () => {
    ElMessageBox.confirm(
        'Hành động này sẽ nâng cấp kết quả của user lên mức FULL.',
        'Xác nhận mở khóa',
        { confirmButtonText: 'Mở khóa', cancelButtonText: 'Hủy', type: 'warning', icon: Unlock }
    ).then(async () => {
        try {
            await DiscService.unlockResult(Number(route.params.id));
            ElMessage.success('Đã mở khóa Report thành công!');
            fetchDetail();
        } catch (e) {
            ElMessage.error('Có lỗi xảy ra khi mở khóa');
        }
    });
};

const getFactorColorClass = (factor: string) => {
    switch (factor) {
        case 'D': return 'text-red-600 bg-red-100';
        case 'I': return 'text-yellow-600 bg-yellow-100';
        case 'S': return 'text-green-600 bg-green-100';
        case 'C': return 'text-blue-600 bg-blue-100';
        default: return 'text-gray-600 bg-gray-100';
    }
}

const isFullReport = computed(() => detail.value?.resultLevel?.toLowerCase() === 'FULL');

onMounted(() => {
    fetchDetail();
});
</script>

<template>
    <div class="p-6 bg-slate-50 min-h-screen font-sans" v-loading="loading">
        <div class="mb-6 flex items-center justify-between">
            <div class="flex items-center gap-4">
                <el-button circle :icon="Back" @click="router.back()" class="!border-slate-300 hover:!bg-slate-100" />
                <div>
                    <h1 class="text-xl font-bold text-slate-800 flex items-center gap-2">
                        Chi tiết bài làm <span class="text-slate-400 font-normal">#{{ route.params.id }}</span>
                    </h1>
                </div>
            </div>
            <div class="flex items-center gap-3" v-if="detail">
                 <el-button 
                    v-if="!isFullReport" 
                    v-permission="'DISC_ATTEMPT_UNLOCK'"
                    type="warning" 
                    :icon="Unlock" 
                    @click="handleUnlock">
                    Mở khóa Full Report
                 </el-button>
                 <el-tag v-else type="success" size="large"><el-icon><Unlock /></el-icon> Đã mở khóa</el-tag>
            </div>
        </div>

        <div v-if="detail" class="grid grid-cols-1 lg:grid-cols-3 gap-6">
            
            <div class="lg:col-span-1 space-y-6">
                <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
                     <h3 class="font-bold text-slate-700 mb-6 flex items-center gap-2 uppercase text-xs tracking-wider border-b pb-2">
                        <el-icon><UserFilled /></el-icon> Thông tin thí sinh
                    </h3>
                    <div class="flex items-center gap-4 mb-6">
                        <el-avatar :size="64" :src="detail.user?.avatar" class="!bg-indigo-50 !text-indigo-600 border-2 border-indigo-100 font-bold text-xl">
                            {{ detail.user?.fullName?.charAt(0) || 'U' }}
                        </el-avatar>
                        <div>
                            <div class="font-bold text-lg text-slate-800">{{ detail.user?.fullName || detail.email }}</div>
                            <div class="text-slate-500 text-sm flex items-center gap-1"><el-icon><Message /></el-icon> {{ detail.email || detail.user?.email }}</div>
                        </div>
                    </div>
                </div>

                <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-200 min-h-[450px] flex flex-col">
                    <div class="flex justify-between items-center border-b pb-2 mb-4">
                        <h3 class="font-bold text-slate-700 flex items-center gap-2 uppercase text-xs tracking-wider">
                            <el-icon><DataAnalysis /></el-icon> Biểu đồ DISC
                        </h3>
                        <el-tag effect="dark" type="primary">{{ detail.dominantType || 'N/A' }}</el-tag>
                    </div>
                    
                    <el-radio-group v-model="activeChartTab" size="small" class="mb-4 w-full flex justify-center">
                        <el-radio-button label="graph1">Most</el-radio-button>
                        <el-radio-button label="graph2">Least</el-radio-button>
                        <el-radio-button label="graph3">Diff</el-radio-button>
                    </el-radio-group>

                    <div class="flex-1 relative w-full">
                        <Bar v-if="detail.basicResult?.chart_scores" :data="chartData" :options="chartOptions" />
                        <el-empty v-else description="Chưa có dữ liệu điểm số" :image-size="100" />
                    </div>
                </div>
            </div>

            <div class="lg:col-span-2">
                 <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden flex flex-col h-full min-h-[600px]">
                    
                    <div class="border-b border-slate-200">
                        <el-tabs v-model="activeContentTab" class="px-6 pt-2">
                            <el-tab-pane label="DISC Answers" name="disc">
                                <template #label>
                                    <span class="flex items-center gap-2"><el-icon><DocumentChecked /></el-icon> Trả lời DISC</span>
                                </template>
                            </el-tab-pane>
                            
                            <el-tab-pane label="Holland" name="holland">
                                <template #label>
                                    <span class="flex items-center gap-2"><el-icon><Aim /></el-icon> Holland</span>
                                </template>
                            </el-tab-pane>
                            
                            <el-tab-pane label="Survey" name="survey">
                                <template #label>
                                    <span class="flex items-center gap-2"><el-icon><ChatLineSquare /></el-icon> Survey</span>
                                </template>
                            </el-tab-pane>
                        </el-tabs>
                    </div>

                    <div class="flex-1 overflow-y-auto custom-scrollbar p-6 bg-slate-50/30">
                        
                        <div v-if="activeContentTab === 'disc'" class="space-y-4">
                            <div class="flex justify-between items-center mb-2">
                                <span class="text-sm text-slate-500">Tổng số câu: <b>{{ detail.answers?.length || 0 }}</b></span>
                            </div>
                            <div v-for="(ans, idx) in detail.answers" :key="idx" class="border border-slate-200 bg-white rounded-xl p-4 shadow-sm">
                                <div class="font-medium text-slate-800 mb-4 flex gap-3">
                                    <span class="flex-shrink-0 w-6 h-6 rounded bg-slate-100 text-slate-500 flex items-center justify-center text-xs font-bold">{{ idx + 1 }}</span>
                                    <span>{{ ans.questionContent }}</span>
                                </div>
                                <div class="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
                                    <div class="bg-emerald-50/50 border border-emerald-100 p-3 rounded-lg relative overflow-hidden">
                                        <div class="absolute top-0 right-0 bg-emerald-100 text-emerald-700 text-[10px] font-bold px-2 py-0.5 rounded-bl-lg">MOST</div>
                                        <div class="text-slate-700 font-medium pr-8">{{ ans.mostOptionContent }}</div>
                                        <div class="mt-2 flex"><span class="px-2 py-0.5 rounded text-[10px] font-bold uppercase tracking-wide" :class="getFactorColorClass(ans.mostFactor || 'D')">Nhóm {{ ans.mostFactor }}</span></div>
                                    </div>
                                    <div class="bg-rose-50/50 border border-rose-100 p-3 rounded-lg relative overflow-hidden">
                                        <div class="absolute top-0 right-0 bg-rose-100 text-rose-700 text-[10px] font-bold px-2 py-0.5 rounded-bl-lg">LEAST</div>
                                        <div class="text-slate-700 font-medium pr-8">{{ ans.leastOptionContent }}</div>
                                        <div class="mt-2 flex"><span class="px-2 py-0.5 rounded text-[10px] font-bold uppercase tracking-wide text-gray-500 bg-gray-200">Nhóm {{ ans.leastFactor }}</span></div>
                                    </div>
                                </div>
                            </div>
                        </div>

                        <div v-if="activeContentTab === 'holland'">
                            <div v-if="detail.hollandCode" class="flex flex-col items-center justify-center pt-10">
                                <div class="bg-orange-50 p-10 rounded-2xl border border-orange-200 text-center shadow-sm w-full max-w-lg">
                                    <h4 class="font-bold text-orange-800 text-sm uppercase tracking-wide mb-4">Kết quả Holland</h4>
                                    <span class="text-7xl font-black text-orange-600 tracking-[0.2em] drop-shadow-sm block mb-6">
                                        {{ detail.hollandCode }}
                                    </span>
                                    <div class="grid grid-cols-3 gap-4">
                                        <div v-for="char in detail.hollandCode.split('')" :key="char" class="bg-white p-3 rounded-lg border border-orange-100 shadow-sm">
                                            <span class="font-bold text-2xl text-slate-700 block mb-1">{{ char }}</span>
                                            <span class="text-[10px] text-slate-400 uppercase font-bold">Nhóm tính cách</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <el-empty v-else description="Người dùng chưa làm bài test Holland" :image-size="120" />
                        </div>

                        <div v-if="activeContentTab === 'survey'">
                             <div v-if="detail.surveyDetails && detail.surveyDetails.length > 0" class="space-y-4">
                                
                                <div v-for="item in detail.surveyDetails" :key="item.questionId" class="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm">
                                    
                                    <p class="text-emerald-800 font-bold text-sm mb-3 flex items-start gap-2">
                                        <el-icon class="mt-1"><ChatLineSquare /></el-icon> 
                                        <span>{{ item.questionText }}</span>
                                    </p>
                                    
                                    <div class="pl-6">
                                        <ul v-if="Array.isArray(item.answerContent)" class="list-disc pl-4 text-slate-700 space-y-1">
                                            <li v-for="(ans, idx) in item.answerContent" :key="idx">{{ ans }}</li>
                                        </ul>
                                        <p v-else class="text-slate-700 text-base leading-relaxed bg-slate-50 p-3 rounded border border-slate-100">
                                            {{ item.answerContent }}
                                        </p>
                                    </div>

                                </div>
                            </div>
                            <el-empty v-else description="Người dùng chưa làm khảo sát" :image-size="120" />
                        </div>

                    </div>
                 </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
/* Scrollbar đẹp hơn */
.custom-scrollbar::-webkit-scrollbar { width: 8px; }
.custom-scrollbar::-webkit-scrollbar-track { background: #f1f1f1; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #94a3b8; }

/* Fix Tab Header padding */
:deep(.el-tabs__header) { margin-bottom: 0; }
:deep(.el-tabs__nav-wrap::after) { height: 1px; background-color: #f1f5f9; }
</style>