<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
    Back, Unlock, UserFilled, Clock, Message, DataAnalysis
} from '@element-plus/icons-vue';
import dayjs from 'dayjs';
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
const activeChartTab = ref('graph3'); // Mặc định hiển thị biểu đồ 3 (Kết quả cuối cùng)

// --- CONFIG CHART ---
// Helper lấy màu sắc
const getChartColor = (opacity = 0.8) => ({
    D: `rgba(239, 68, 68, ${opacity})`, // Red
    I: `rgba(234, 179, 8, ${opacity})`, // Yellow
    S: `rgba(34, 197, 94, ${opacity})`, // Green
    C: `rgba(59, 130, 246, ${opacity})`  // Blue
});

const chartData = computed(() => {
    // Lấy dữ liệu từ basicResult (Backend mới trả về)
    const scores = detail.value?.basicResult?.chart_scores;
    
    // Fallback nếu không có dữ liệu
    if (!scores) return { labels: [], datasets: [] };

    // Xác định prefix dựa trên Tab đang chọn
    // graph1_most, graph2_least, graph3_diff
    const prefix = `${activeChartTab.value}_`; // Ex: graph3_

    const d = scores[`${prefix}D`] || 0;
    const i = scores[`${prefix}I`] || 0;
    const s = scores[`${prefix}S`] || 0;
    const c = scores[`${prefix}C`] || 0;

    return {
        labels: ['D - Thống trị', 'I - Ảnh hưởng', 'S - Kiên định', 'C - Tuân thủ'],
        datasets: [
            {
                label: 'Điểm số',
                backgroundColor: [
                    getChartColor().D, getChartColor().I, getChartColor().S, getChartColor().C
                ],
                borderColor: [
                    '#ef4444', '#eab308', '#22c55e', '#3b82f6'
                ],
                borderWidth: 1,
                data: [d, i, s, c],
                borderRadius: 6,
                barThickness: 50,
            }
        ]
    };
});

const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
        legend: { display: false },
        tooltip: {
            callbacks: {
                label: (context: any) => ` Điểm quy đổi: ${context.raw}`
            }
        }
    },
    scales: {
        y: {
            beginAtZero: true,
            max: 100, // Hoặc 28 tùy thang điểm bạn cấu hình
            grid: { color: '#f3f4f6' }
        },
        x: { grid: { display: false } }
    },
    animation: {
        duration: 500 // Animation nhẹ khi chuyển tab
    }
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
        'Hành động này sẽ nâng cấp kết quả của user lên mức FULL. User sẽ xem được toàn bộ báo cáo chi tiết.',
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

const reportStatus = computed(() => {
    const level = detail.value?.resultLevel?.toLowerCase();
    if (level === 'FULL') return 'FULL REPORT';
    if (level === 'BASIC') return 'BASIC REPORT';
    return 'CHƯA CÓ KẾT QUẢ';
});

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
                 <el-button v-if="!isFullReport" type="warning" :icon="Unlock" @click="handleUnlock">Mở khóa Full Report</el-button>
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
                    </div>
                    
                    <el-radio-group v-model="activeChartTab" size="small" class="mb-4 w-full flex justify-center">
                        <el-radio-button label="graph1">Biểu đồ 1 (Most)</el-radio-button>
                        <el-radio-button label="graph2">Biểu đồ 2 (Least)</el-radio-button>
                        <el-radio-button label="graph3">Biểu đồ 3 (Diff)</el-radio-button>
                    </el-radio-group>

                    <div class="flex-1 relative w-full">
                        <Bar v-if="detail.basicResult?.chart_scores" :data="chartData" :options="chartOptions" />
                        <el-empty v-else description="Chưa có dữ liệu điểm số" :image-size="100" />
                    </div>
                    
                    <div class="text-center text-xs text-slate-400 mt-2 italic">
                        <span v-if="activeChartTab === 'graph1'">Hành vi nơi công cộng (Người khác thấy)</span>
                        <span v-if="activeChartTab === 'graph2'">Hành vi khi áp lực (Bản năng gốc)</span>
                        <span v-if="activeChartTab === 'graph3'">Hành vi tự nhận thức (Kết quả tổng hợp)</span>
                    </div>
                </div>
            </div>

            <div class="lg:col-span-2">
                 <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden flex flex-col h-full max-h-[calc(100vh-120px)]">
                    <div class="px-6 py-4 border-b border-slate-200 bg-slate-50/50 flex justify-between items-center sticky top-0 backdrop-blur-sm z-10">
                        <h3 class="font-bold text-slate-700 flex items-center gap-2">
                            Chi tiết câu trả lời
                            <el-tag effect="dark" round size="small" class="!bg-slate-700 !border-none">{{ detail.answers?.length || 0 }}</el-tag>
                        </h3>
                    </div>
                    <div class="overflow-y-auto custom-scrollbar p-6 space-y-4 flex-1">
                        <div v-for="(ans, idx) in detail.answers" :key="idx" class="border border-slate-100 rounded-xl p-4">
                            <div class="font-medium text-slate-800 mb-4 flex gap-3">
                                <span class="flex-shrink-0 w-6 h-6 rounded bg-slate-200 text-slate-600 flex items-center justify-center text-xs font-bold">{{ idx + 1 }}</span>
                                <span>{{ ans.questionContent }} {{ console.log(ans) }}</span>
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
                 </div>
            </div>
        </div>
    </div>
</template>