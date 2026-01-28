<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
    Back,
    Unlock,
    Lock,
    UserFilled,
    Clock,
    Trophy,
    Message,
    DataAnalysis
} from '@element-plus/icons-vue';
import dayjs from 'dayjs';
import DiscService, { type DiscAttemptDetail } from '../../services/disc.service';

// Import Chart.js
import { Bar } from 'vue-chartjs';
import {
    Chart as ChartJS,
    Title,
    Tooltip,
    Legend,
    BarElement,
    CategoryScale,
    LinearScale
} from 'chart.js';

// Đăng ký các thành phần Chart
ChartJS.register(Title, Tooltip, Legend, BarElement, CategoryScale, LinearScale);

const route = useRoute();
const router = useRouter();
const loading = ref(false);
const detail = ref<DiscAttemptDetail | null>(null);

// --- CONFIG CHART ---
const chartData = computed(() => {
    if (!detail.value?.score) return { labels: [], datasets: [] };
    const s = detail.value.score;
    return {
        labels: ['D - Thống trị', 'I - Ảnh hưởng', 'S - Kiên định', 'C - Tuân thủ'],
        datasets: [
            {
                label: 'Điểm số',
                backgroundColor: [
                    'rgba(239, 68, 68, 0.8)',  // Red (D)
                    'rgba(234, 179, 8, 0.8)',  // Yellow (I)
                    'rgba(34, 197, 94, 0.8)',  // Green (S)
                    'rgba(59, 130, 246, 0.8)'  // Blue (C)
                ],
                borderColor: [
                    '#ef4444', '#eab308', '#22c55e', '#3b82f6'
                ],
                borderWidth: 1,
                data: [s.D, s.I, s.S, s.C],
                borderRadius: 6,
                barThickness: 50, // Độ dày cột
            }
        ]
    };
});

const chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
        legend: { display: false }, // Ẩn chú thích vì màu sắc đã rõ ràng
        tooltip: {
            callbacks: {
                label: (context: any) => ` Điểm số: ${context.raw}`
            }
        }
    },
    scales: {
        y: {
            beginAtZero: true,
            max: 100, // Giả sử thang điểm 100, nếu là 28 thì sửa thành 30
            grid: { color: '#f3f4f6' }
        },
        x: {
            grid: { display: false }
        }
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
        'Hành động này sẽ nâng cấp kết quả của user lên mức FULL. User sẽ xem được toàn bộ báo cáo chi tiết. Bạn có chắc chắn không?',
        'Xác nhận mở khóa',
        {
            confirmButtonText: 'Mở khóa ngay',
            cancelButtonText: 'Hủy',
            type: 'warning',
            icon: Unlock
        }
    ).then(async () => {
        try {
            await DiscService.unlockResult(Number(route.params.id));
            ElMessage.success('Đã mở khóa Report thành công!');
            fetchDetail(); // Reload lại để cập nhật trạng thái UI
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
    if (level === 'full') return 'FULL REPORT';
    if (level === 'basic') return 'BASIC REPORT';
    return 'CHƯA CÓ KẾT QUẢ'; // Hoặc 'NONE'
});

const isFullReport = computed(() => {
    console.log(detail.value)
    return detail.value?.resultLevel?.toLowerCase() === 'full';
});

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
                    <p class="text-xs text-slate-500">Xem lại kết quả, biểu đồ và can thiệp quyền truy cập</p>
                </div>
            </div>

            <div class="flex items-center gap-3" v-if="detail">
                <div class="mr-4 text-right hidden md:block">
                    <div class="text-xs text-slate-400 font-bold uppercase tracking-wider">Report Level</div>
                    <div class="font-bold text-sm" :class="isFullReport ? 'text-green-600' : 'text-slate-600'">
                        {{ reportStatus }}
                    </div>
                </div>

                <el-button v-if="isFullReport == false" type="warning" :icon="Unlock" size="large"
                    class="!font-bold !shadow-md shadow-orange-200" @click="handleUnlock">
                    Mở khóa Full Report
                </el-button>

                <el-tag v-else type="success" effect="dark" size="large" class="!border-none"
                    style="height: 40px; padding: 0 20px;">
                    <div class="flex items-center gap-2 text-sm font-bold">
                        <el-icon :size="16">
                            <Unlock />
                        </el-icon>
                        <span>Đã mở khóa</span>
                    </div>
                </el-tag>
            </div>
        </div>

        <div v-if="detail" class="grid grid-cols-1 lg:grid-cols-3 gap-6">

            <div class="lg:col-span-1 space-y-6">

                <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-200">
                    <h3
                        class="font-bold text-slate-700 mb-6 flex items-center gap-2 uppercase text-xs tracking-wider border-b pb-2">
                        <el-icon>
                            <UserFilled />
                        </el-icon> Thông tin thí sinh
                    </h3>

                    <div class="flex items-center gap-4 mb-6">
                        <el-avatar :size="64" :src="detail.user?.avatar"
                            class="!bg-indigo-50 !text-indigo-600 border-2 border-indigo-100 font-bold text-xl">
                            {{ detail.user?.fullName?.charAt(0) || 'U' }}
                        </el-avatar>
                        <div>
                            <div class="font-bold text-lg text-slate-800">{{ detail.user?.fullName || detail.email }}
                            </div>
                            <div class="text-slate-500 text-sm flex items-center gap-1">
                                <el-icon>
                                    <Message />
                                </el-icon> {{ detail.email || detail.user?.email }}
                            </div>
                        </div>
                    </div>

                    <div class="bg-slate-50 rounded-lg p-4 space-y-3 text-sm">
                        <div class="flex justify-between border-b border-slate-200 pb-2">
                            <span class="text-slate-500">Bài Test:</span>
                            <span class="font-medium text-slate-800 text-right w-1/2 truncate">{{ detail.templateTitle
                                }}</span>
                        </div>
                        <div class="flex justify-between border-b border-slate-200 pb-2">
                            <span class="text-slate-500">Ngày nộp:</span>
                            <span class="font-medium text-slate-800 flex items-center gap-1">
                                <el-icon>
                                    <Clock />
                                </el-icon> {{ dayjs(detail.createdAt).format('HH:mm DD/MM/YYYY') }}
                            </span>
                        </div>
                        <div class="flex justify-between pt-1">
                            <span class="text-slate-500">Trạng thái:</span>
                            <el-tag size="small" :type="detail.status === 'scored' ? 'success' : 'warning'">{{
                                detail.status }}</el-tag>
                        </div>
                    </div>
                </div>

                <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-200 h-[400px] flex flex-col">
                    <h3
                        class="font-bold text-slate-700 mb-4 flex items-center gap-2 uppercase text-xs tracking-wider border-b pb-2">
                        <el-icon>
                            <DataAnalysis />
                        </el-icon> Biểu đồ kết quả
                    </h3>
                    <div class="flex-1 relative w-full">
                        <Bar v-if="detail.score" :data="chartData" :options="chartOptions" />
                        <el-empty v-else description="Chưa có dữ liệu điểm số" :image-size="100" />
                    </div>
                </div>
            </div>

            <div class="lg:col-span-2">
                <div
                    class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden flex flex-col h-full max-h-[calc(100vh-120px)]">

                    <div
                        class="px-6 py-4 border-b border-slate-200 bg-slate-50/50 flex justify-between items-center sticky top-0 backdrop-blur-sm z-10">
                        <h3 class="font-bold text-slate-700 flex items-center gap-2">
                            Chi tiết câu trả lời
                            <el-tag effect="dark" round size="small" class="!bg-slate-700 !border-none">{{
                                detail.answers?.length || 0 }}</el-tag>
                        </h3>
                        <div class="flex gap-4 text-xs font-medium">
                            <div class="flex items-center gap-1 text-emerald-600"><span
                                    class="w-2 h-2 bg-emerald-500 rounded-full"></span> Most (Giống nhất)</div>
                            <div class="flex items-center gap-1 text-rose-600"><span
                                    class="w-2 h-2 bg-rose-500 rounded-full"></span> Least (Khác nhất)</div>
                        </div>
                    </div>

                    <div class="overflow-y-auto custom-scrollbar p-6 space-y-4 flex-1">
                        <div v-for="(ans, idx) in detail.answers" :key="idx"
                            class="border border-slate-100 rounded-xl p-4 hover:bg-slate-50/80 transition-colors hover:shadow-sm">

                            <div class="font-medium text-slate-800 mb-4 flex gap-3">
                                <span
                                    class="flex-shrink-0 w-6 h-6 rounded bg-slate-200 text-slate-600 flex items-center justify-center text-xs font-bold">
                                    {{ idx + 1 }}
                                </span>
                                <span>{{ ans.questionContent }}</span>
                            </div>

                            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">

                                <div
                                    class="bg-emerald-50/50 border border-emerald-100 p-3 rounded-lg relative overflow-hidden group">
                                    <div
                                        class="absolute top-0 right-0 bg-emerald-100 text-emerald-700 text-[10px] font-bold px-2 py-0.5 rounded-bl-lg">
                                        MOST</div>
                                    <div class="text-slate-700 font-medium pr-8">{{ ans.mostOptionContent }}</div>
                                    <div class="mt-2 flex">
                                        <span class="px-2 py-0.5 rounded text-[10px] font-bold uppercase tracking-wide"
                                            :class="getFactorColorClass(ans.mostFactor || 'D')">
                                            Nhóm {{ ans.mostFactor }}
                                        </span>
                                    </div>
                                </div>

                                <div
                                    class="bg-rose-50/50 border border-rose-100 p-3 rounded-lg relative overflow-hidden group">
                                    <div
                                        class="absolute top-0 right-0 bg-rose-100 text-rose-700 text-[10px] font-bold px-2 py-0.5 rounded-bl-lg">
                                        LEAST</div>
                                    <div class="text-slate-700 font-medium pr-8">{{ ans.leastOptionContent }}</div>
                                    <div class="mt-2 flex">
                                        <span
                                            class="px-2 py-0.5 rounded text-[10px] font-bold uppercase tracking-wide text-gray-500 bg-gray-200">
                                            Nhóm {{ ans.leastFactor }}
                                        </span>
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

<style scoped>
/* Custom Scrollbar cho vùng chi tiết câu hỏi */
.custom-scrollbar::-webkit-scrollbar {
    width: 6px;
}

.custom-scrollbar::-webkit-scrollbar-track {
    background: transparent;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
    background: #cbd5e1;
    border-radius: 4px;
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
    background: #94a3b8;
}
</style>