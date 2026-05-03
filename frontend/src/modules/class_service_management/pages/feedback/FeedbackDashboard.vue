<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useFeedbackResultStore } from '@/modules/class_service_management/stores/feedbackResult.store';
import { BarChart3, Star, Users, MessageSquare, CalendarDays, ChevronRight, Clock } from 'lucide-vue-next';
import dayjs from 'dayjs';

const router = useRouter();
const store = useFeedbackResultStore();
const activeTab = ref('classes');

onMounted(() => { store.fetchDashboardStats(); });

const stats = computed(() => store.dashboardStats?.overview || {
    totalFeedbacks: 0,
    avgClassRating: 0,
    avgMentorRating: 0,
    feedbacksThisMonth: 0
});

const recentFeedbacks = computed(() => store.dashboardStats?.recentFeedbacks || []);
const topClasses      = computed(() => store.dashboardStats?.topClasses      || []);
const topInstructors  = computed(() => store.dashboardStats?.topInstructors  || []);

const formatDate = (d: string) => d ? dayjs(d).format('DD/MM/YYYY HH:mm') : '—';

const goToFileClassFeedbacks  = (id: number) => router.push(`/admin/classes/${id}/feedbacks`);
const goToInstructorFeedbacks = (id: number) => router.push(`/admin/instructors/${id}/feedbacks`);
const goToFeedbackDetail      = (id: number) => router.push(`/admin/feedback-results/${id}`);

// Màu avatar từ tên
const avatarColor = (name: string) => {
    const colors = [
        'bg-blue-100 text-blue-600',
        'bg-purple-100 text-purple-600',
        'bg-emerald-100 text-emerald-600',
        'bg-orange-100 text-orange-600',
    ];
    return colors[(name?.charCodeAt(0) || 0) % colors.length];
};

// Progress bar cho rating
const ratingBarColor = (val: number) => {
    const pct = (val / 5) * 100;
    if (pct >= 90) return 'bg-emerald-400';
    if (pct >= 70) return 'bg-blue-400';
    if (pct >= 50) return 'bg-amber-400';
    return 'bg-red-400';
};

const tabs = [
    { key: 'classes',     label: 'Theo Lớp học / Sự kiện' },
    { key: 'instructors', label: 'Theo Giảng viên / Mentor' },
    { key: 'recent',      label: 'Feedback mới nhất' },
];
</script>

<template>
    <div class="min-h-screen bg-gray-50 pb-12">
        <div class="max-w-6xl mx-auto py-6 px-4 space-y-6">

            <!-- Page header -->
            <div class="flex justify-between items-end">
                <div>
                    <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2.5">
                        <span class="p-2 bg-blue-100 rounded-xl">
                            <BarChart3 class="w-6 h-6 text-blue-600" />
                        </span>
                        Thống Kê phản hồi
                    </h1>
                    <p class="text-sm text-gray-400 mt-1">Tổng quan chất lượng đào tạo và phản hồi từ học viên.</p>
                </div>
                <span class="text-xs text-gray-400 bg-white px-3 py-1.5 rounded-lg border border-gray-200 flex items-center gap-1.5">
                    <Clock class="w-3.5 h-3.5" />
                    Cập nhật: {{ dayjs().format('DD/MM/YYYY') }}
                </span>
            </div>

            <!-- Stat cards -->
            <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">

                <!-- Tổng Feedback -->
                <div class="relative bg-gradient-to-br from-blue-500 to-blue-600 rounded-2xl p-5 shadow-lg shadow-blue-200 overflow-hidden text-white">
                    <div class="absolute -top-3 -right-3 w-20 h-20 rounded-full bg-white/10" />
                    <div class="absolute -bottom-4 -left-4 w-16 h-16 rounded-full bg-white/10" />
                    <div class="relative z-10">
                        <div class="flex justify-between items-start mb-3">
                            <div class="p-2 bg-white/20 rounded-xl">
                                <MessageSquare class="w-6 h-6" />
                            </div>
                            <span class="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-white/20">Tất cả thời gian</span>
                        </div>
                        <p class="text-white/70 text-xs font-medium mb-0.5">Tổng Feedback</p>
                        <p class="text-3xl font-bold tracking-tight">{{ stats.totalFeedbacks }}</p>
                    </div>
                </div>

                <!-- TB Lớp học -->
                <div class="relative bg-gradient-to-br from-amber-400 to-orange-500 rounded-2xl p-5 shadow-lg shadow-orange-200 overflow-hidden text-white">
                    <div class="absolute -top-3 -right-3 w-20 h-20 rounded-full bg-white/10" />
                    <div class="absolute -bottom-4 -left-4 w-16 h-16 rounded-full bg-white/10" />
                    <div class="relative z-10">
                        <div class="flex justify-between items-start mb-3">
                            <div class="p-2 bg-white/20 rounded-xl">
                                <Star class="w-6 h-6 fill-white" />
                            </div>
                            <span class="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-white/20">Trung bình / 5★</span>
                        </div>
                        <p class="text-white/70 text-xs font-medium mb-0.5">TB Lớp học</p>
                        <p class="text-3xl font-bold tracking-tight">{{ stats.avgClassRating }}</p>
                    </div>
                </div>

                <!-- TB Giảng viên -->
                <div class="relative bg-gradient-to-br from-indigo-500 to-purple-600 rounded-2xl p-5 shadow-lg shadow-indigo-200 overflow-hidden text-white">
                    <div class="absolute -top-3 -right-3 w-20 h-20 rounded-full bg-white/10" />
                    <div class="absolute -bottom-4 -left-4 w-16 h-16 rounded-full bg-white/10" />
                    <div class="relative z-10">
                        <div class="flex justify-between items-start mb-3">
                            <div class="p-2 bg-white/20 rounded-xl">
                                <Users class="w-6 h-6" />
                            </div>
                            <span class="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-white/20">Trung bình / 5★</span>
                        </div>
                        <p class="text-white/70 text-xs font-medium mb-0.5">TB Giảng viên</p>
                        <p class="text-3xl font-bold tracking-tight">{{ stats.avgMentorRating }}</p>
                    </div>
                </div>

                <!-- Tháng này -->
                <div class="relative bg-gradient-to-br from-emerald-500 to-teal-600 rounded-2xl p-5 shadow-lg shadow-emerald-200 overflow-hidden text-white">
                    <div class="absolute -top-3 -right-3 w-20 h-20 rounded-full bg-white/10" />
                    <div class="absolute -bottom-4 -left-4 w-16 h-16 rounded-full bg-white/10" />
                    <div class="relative z-10">
                        <div class="flex justify-between items-start mb-3">
                            <div class="p-2 bg-white/20 rounded-xl">
                                <CalendarDays class="w-6 h-6" />
                            </div>
                            <span class="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-white/20">Tháng này</span>
                        </div>
                        <p class="text-white/70 text-xs font-medium mb-0.5">Feedback mới</p>
                        <p class="text-3xl font-bold tracking-tight">+{{ stats.feedbacksThisMonth }}</p>
                    </div>
                </div>
            </div>

            <!-- Tab table -->
            <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden">

                <!-- Custom tab bar -->
                <div class="flex border-b border-gray-100 px-6 pt-4 gap-1 overflow-x-auto">
                    <button v-for="t in tabs" :key="t.key" @click="activeTab = t.key"
                        class="px-4 py-2.5 text-sm font-semibold rounded-t-lg transition relative whitespace-nowrap"
                        :class="activeTab === t.key
                            ? 'text-blue-600 bg-blue-50/60'
                            : 'text-gray-400 hover:text-gray-600 hover:bg-gray-50'">
                        {{ t.label }}
                        <span v-if="activeTab === t.key"
                            class="absolute bottom-0 left-0 right-0 h-0.5 bg-blue-600 rounded-full" />
                    </button>
                </div>

                <!-- Tab: Lớp học -->
                <div v-show="activeTab === 'classes'" class="overflow-x-auto">
                    <table class="w-full text-sm">
                        <thead>
                            <tr class="bg-gray-50/60 border-b border-gray-100">
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">#</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">Tên Lớp học / Sự kiện</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">Loại</th>
                                <th class="px-5 py-3 text-center text-xs font-semibold text-gray-400 uppercase tracking-wide">Số đánh giá</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide w-52">Điểm TB</th>
                                <th class="px-5 py-3 text-center text-xs font-semibold text-gray-400 uppercase tracking-wide">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-50">
                            <tr v-for="(row, idx) in topClasses" :key="row.id" class="hover:bg-blue-50/10 transition">
                                <td class="px-5 py-3.5 text-gray-300 font-semibold text-xs">{{ String(Number(idx) + 1).padStart(2, '0') }}</td>
                                <td class="px-5 py-3.5">
                                    <span class="font-semibold text-gray-800">{{ row.name }}</span>
                                </td>
                                <td class="px-5 py-3.5">
                                    <span class="text-xs px-2.5 py-1 rounded-full font-semibold"
                                        :class="row.type === 'WORKSHOP'
                                            ? 'bg-blue-50 text-blue-600 border border-blue-100'
                                            : 'bg-indigo-50 text-indigo-600 border border-indigo-100'">
                                        {{ row.type === 'WORKSHOP' ? 'Workshop' : 'Lớp học' }}
                                    </span>
                                </td>
                                <td class="px-5 py-3.5 text-center">
                                    <span class="font-bold text-gray-700">{{ row.totalFeedbacks }}</span>
                                    <span class="text-gray-400 text-xs ml-1">đánh giá</span>
                                </td>
                                <td class="px-5 py-3.5">
                                    <div class="flex items-center gap-2">
                                        <el-rate :model-value="row.avgRating" disabled allow-half size="small" class="!h-auto shrink-0" />
                                        <div class="flex items-center gap-1.5 flex-1">
                                            <div class="flex-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
                                                <div class="h-full rounded-full transition-all"
                                                    :class="ratingBarColor(row.avgRating)"
                                                    :style="{ width: `${(row.avgRating / 5) * 100}%` }" />
                                            </div>
                                            <span class="text-xs font-bold text-gray-600 w-7 text-right">{{ row.avgRating }}</span>
                                        </div>
                                    </div>
                                </td>
                                <td class="px-5 py-3.5 text-center">
                                    <button @click="goToFileClassFeedbacks(row.id)"
                                        class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-blue-50 text-blue-600 hover:bg-blue-100 border border-blue-100 transition">
                                        Xem DS <ChevronRight class="w-3.5 h-3.5 shrink-0" />
                                    </button>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Tab: Giảng viên -->
                <div v-show="activeTab === 'instructors'" class="overflow-x-auto">
                    <table class="w-full text-sm">
                        <thead>
                            <tr class="bg-gray-50/60 border-b border-gray-100">
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">#</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">Giảng viên / Mentor</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">Vai trò</th>
                                <th class="px-5 py-3 text-center text-xs font-semibold text-gray-400 uppercase tracking-wide">Số đánh giá</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide w-52">Điểm TB</th>
                                <th class="px-5 py-3 text-center text-xs font-semibold text-gray-400 uppercase tracking-wide">Thao tác</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-50">
                            <tr v-for="(row, idx) in topInstructors" :key="row.id" class="hover:bg-purple-50/10 transition">
                                <td class="px-5 py-3.5 text-gray-300 font-semibold text-xs">{{ String(Number(idx) + 1).padStart(2, '0') }}</td>
                                <td class="px-5 py-3.5">
                                    <div class="flex items-center gap-2.5">
                                        <div class="w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold shrink-0"
                                            :class="avatarColor(row.name)">
                                            {{ row.name?.charAt(0) }}
                                        </div>
                                        <span class="font-semibold text-gray-800">{{ row.name }}</span>
                                    </div>
                                </td>
                                <td class="px-5 py-3.5">
                                    <span class="text-xs px-3 py-1 rounded-full font-semibold bg-purple-50 text-purple-600 border border-purple-100">
                                        {{ row.role || 'Giảng viên' }}
                                    </span>
                                </td>
                                <td class="px-5 py-3.5 text-center">
                                    <span class="font-bold text-gray-700">{{ row.totalFeedbacks }}</span>
                                    <span class="text-gray-400 text-xs ml-1">đánh giá</span>
                                </td>
                                <td class="px-5 py-3.5">
                                    <div class="flex items-center gap-2">
                                        <el-rate :model-value="row.avgRating" disabled allow-half size="small" class="!h-auto shrink-0" />
                                        <div class="flex items-center gap-1.5 flex-1">
                                            <div class="flex-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
                                                <div class="h-full rounded-full transition-all"
                                                    :class="ratingBarColor(row.avgRating)"
                                                    :style="{ width: `${(row.avgRating / 5) * 100}%` }" />
                                            </div>
                                            <span class="text-xs font-bold text-gray-600 w-7 text-right">{{ row.avgRating }}</span>
                                        </div>
                                    </div>
                                </td>
                                <td class="px-5 py-3.5 text-center">
                                    <button @click="goToInstructorFeedbacks(row.id)"
                                        class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-blue-50 text-blue-600 hover:bg-blue-100 border border-blue-100 transition">
                                        Xem DS <ChevronRight class="w-3.5 h-3.5 shrink-0" />
                                    </button>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Tab: Feedback mới nhất -->
                <div v-show="activeTab === 'recent'" class="overflow-x-auto">
                    <table class="w-full text-sm">
                        <thead>
                            <tr class="bg-gray-50/60 border-b border-gray-100">
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">Học viên</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">Mục tiêu đánh giá</th>
                                <th class="px-5 py-3 text-left text-xs font-semibold text-gray-400 uppercase tracking-wide">Mức độ</th>
                                <th class="px-5 py-3 text-center text-xs font-semibold text-gray-400 uppercase tracking-wide">Thời gian</th>
                                <th class="px-5 py-3 text-center text-xs font-semibold text-gray-400 uppercase tracking-wide">Chi tiết</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-50">
                            <tr v-for="row in recentFeedbacks" :key="row.id" class="hover:bg-gray-50/60 transition">
                                <td class="px-5 py-3.5">
                                    <div class="flex items-center gap-2.5">
                                        <div class="w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold shrink-0"
                                            :class="avatarColor(row.fullName || row.studentName || 'U')">
                                            {{ (row.fullName || row.studentName || 'U').charAt(0).toUpperCase() }}
                                        </div>
                                        <span class="font-semibold text-gray-800">
                                            {{ row.fullName || row.studentName }}
                                        </span>
                                    </div>
                                </td>
                                <td class="px-5 py-3.5 text-gray-500">{{ row.targetName }}</td>
                                <td class="px-5 py-3.5">
                                    <div class="flex items-center gap-2">
                                        <el-rate :model-value="row.rating" disabled allow-half size="small" class="!h-auto shrink-0" />
                                        <span class="text-xs font-bold text-amber-500">{{ row.rating }}</span>
                                    </div>
                                </td>
                                <td class="px-5 py-3.5 text-center">
                                    <span class="text-xs text-gray-400">{{ formatDate(row.date) }}</span>
                                </td>
                                <td class="px-5 py-3.5 text-center">
                                    <button @click="goToFeedbackDetail(row.id)"
                                        class="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg text-xs font-semibold bg-gray-50 text-gray-500 hover:bg-gray-100 border border-gray-200 transition">
                                        Chi tiết <ChevronRight class="w-3.5 h-3.5 shrink-0" />
                                    </button>
                                </td>
                            </tr>
                        </tbody>
                    </table>
                </div>

                <!-- Table footer -->
                <div class="px-6 py-3 border-t border-gray-50 bg-gray-50/40">
                    <span class="text-xs text-gray-400">
                        <template v-if="activeTab === 'classes'">Hiển thị {{ topClasses.length }} lớp học / sự kiện</template>
                        <template v-else-if="activeTab === 'instructors'">Hiển thị {{ topInstructors.length }} giảng viên / mentor</template>
                        <template v-else>Hiển thị {{ recentFeedbacks.length }} feedback gần nhất</template>
                    </span>
                </div>
            </div>

        </div>
    </div>
</template>

<style scoped>
:deep(td) {
    vertical-align: middle !important;
}
:deep(.el-rate__icon) {
    margin-right: 2px !important;
}
</style>
