<script setup lang="ts">
import { ref, onMounted, h, computed, reactive, watch } from 'vue';
import { Search, RefreshCw, AlertCircle, FileText, Edit, Eye, Plus, Calendar, XCircle } from 'lucide-vue-next';
import { ElTooltip, ElDatePicker, ElMessageBox, ElMessage } from 'element-plus';
import DataTable from '@/shared/components/base/BaseTable.vue';
import WorkshopRequestModal from '@/modules/workshop_management/pages/instructor/WorkshopRequestModal.vue';
import WorkshopContentModal from '@/modules/workshop_management/pages/instructor/WorkshopContentModal.vue';
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import  WorkshopService  from '@/modules/workshop_management/services/workshop.service';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

const authStore = useAuthStore();
const store = useWorkshopStore();
const { myProposals: proposals, loading } = storeToRefs(store);

const showModal = ref(false);
const showContentModal = ref(false);
const selectedProposal = ref<WorkshopProposal | null>(null);

const filter = reactive({
    keyword: '',
    status: '',
    dateRange: null as any,
    sortDir: 'desc',
    page: 1,
    limit: 10
});

const processedProposals = computed(() => {
    let result = proposals.value || [];

    if (filter.keyword.trim()) {
        const kw = filter.keyword.toLowerCase();
        result = result.filter(p => p.topic?.toLowerCase().includes(kw));
    }

    if (filter.status) {
        result = result.filter(p => p.status?.toLowerCase() === filter.status.toLowerCase());
    }

    if (filter.dateRange && filter.dateRange.length === 2) {
        const start = new Date(filter.dateRange[0]).getTime();
        const end = new Date(filter.dateRange[1]).getTime() + 86399999;
        result = result.filter(p => {
            if (!p.createdAt) return false;
            const time = new Date(p.createdAt).getTime();
            return time >= start && time <= end;
        });
    }

    result = result.sort((a, b) => {
        const timeA = new Date(a.createdAt || 0).getTime();
        const timeB = new Date(b.createdAt || 0).getTime();
        return filter.sortDir === 'asc' ? timeA - timeB : timeB - timeA;
    });

    return result;
});

const paginatedProposals = computed(() => {
    const start = (filter.page - 1) * filter.limit;
    const end = start + filter.limit;
    return processedProposals.value.slice(start, end);
});

// 4. Reset về trang 1 nếu đổi bộ lọc
watch(() => [filter.keyword, filter.status, filter.dateRange, filter.sortDir], () => {
    filter.page = 1;
});

const fetchData = () => { store.fetchMyProposals(); };
const openCreateModal = () => { selectedProposal.value = null; showModal.value = true; };
const openEditModal = (row: WorkshopProposal) => { selectedProposal.value = { ...row }; showModal.value = true; };

const statusStyleMap: Record<string, { pill: string; dot: string; label: string }> = {
    draft:    { pill: 'bg-gray-100 text-gray-500 border border-gray-200',        dot: 'bg-gray-400',    label: 'Bản nháp' },
    pending:  { pill: 'bg-amber-50 text-amber-700 border border-amber-200',      dot: 'bg-amber-400',   label: 'Chờ duyệt' },
    approved: { pill: 'bg-emerald-50 text-emerald-700 border border-emerald-200', dot: 'bg-emerald-400', label: 'Đã duyệt' },
    open:     { pill: 'bg-blue-50 text-blue-700 border border-blue-200',         dot: 'bg-blue-500',    label: 'Đang mở' },
    completed:{ pill: 'bg-purple-50 text-purple-700 border border-purple-200',   dot: 'bg-purple-500',  label: 'Đã hoàn thành' },
    cancelled:   { pill: 'bg-red-50 text-red-600 border border-red-200',          dot: 'bg-red-400',    label: 'Đã hủy' },
    rejected: { pill: 'bg-red-50 text-red-600 border border-red-200',            dot: 'bg-red-400',     label: 'Từ chối' },
};

const columns = [
    {
        key: 'topic', label: 'Tên Workshop', minWidth: '220px',
        render: (val: string) => h('span', { class: 'font-semibold text-gray-800 leading-snug' }, val)
    },
    {
        key: 'description', label: 'Mô tả ngắn', minWidth: '280px',
        render: (val: string) => h('span', { class: 'text-gray-400 text-xs line-clamp-2 leading-relaxed' }, val || '—')
    },
    {
        key: 'status', label: 'Trạng thái', width: '160px', align: 'center',
        render: (_: any, row: any) => {
            const val = row.status;
            if (!val) return h('span', { class: 'text-gray-300' }, '—');

            let statusKey = val.toLowerCase();

            if (statusKey === 'approved' && row.rejectionReason && row.rejectionReason.includes('Từ chối lịch')) {
                statusKey = 'rejected';
            }

            const s = statusStyleMap[statusKey] ?? { pill: 'bg-gray-100 text-gray-500 border border-gray-200', dot: 'bg-gray-400', label: val };
            let pillLabel = s.label;
            let badgeNode = null;

            const isWaitingConfirm = row.startDate && !row.isInstructorConfirmed;
            const isAdminInvite = row.isAdminCreated;

            if (isWaitingConfirm && statusKey !== 'rejected') {
                if (isAdminInvite) {
                    pillLabel = 'Bạn được mời';
                    badgeNode = h('span', {
                        class: 'inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold bg-blue-100 text-blue-600 whitespace-nowrap mt-1.5'
                    }, [h(AlertCircle, { size: 11 }), 'Cần xác nhận']);
                } else {
                    badgeNode = h('span', {
                        class: 'inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold bg-orange-100 text-orange-600 whitespace-nowrap mt-1.5'
                    }, [h(AlertCircle, { size: 11 }), 'Cần xác nhận lịch']);
                }
            }

            const statusPill = h('span', {
                class: `inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold whitespace-nowrap ${isAdminInvite && isWaitingConfirm && statusKey !== 'rejected' ? 'bg-blue-50 text-blue-700 border border-blue-200' : s.pill}`
            }, [
                h('span', { class: `w-1.5 h-1.5 rounded-full shrink-0 ${isAdminInvite && isWaitingConfirm && statusKey !== 'rejected' ? 'bg-blue-500' : s.dot}` }),
                pillLabel
            ]);

            if (badgeNode) {
                return h('div', { class: 'flex flex-col items-center gap-0.5' }, [statusPill, badgeNode]);
            }

            return h('div', { class: 'flex justify-center' }, [statusPill]);
        }
    },
    {
        key: 'createdAt', label: 'Ngày tạo', width: '110px', align: 'center',
        render: (val: string) => h('span', { class: 'text-gray-400 text-xs' }, val ? new Date(val).toLocaleDateString('vi-VN') : '—')
    },
    {
        key: 'actions', label: 'Thao tác', width: '160px', align: 'center', fixed: 'right',
        render: (_: any, row: any) => {
            let status = row.status?.toLowerCase() || '';

            // Đồng bộ logic ép nút bấm: Nếu đã từ chối lịch thì coi như bị rejected
            if (status === 'approved' && row.rejectionReason && row.rejectionReason.includes('Từ chối lịch')) {
                status = 'rejected';
            }

            const canCreate = authStore.hasPermission('WORKSHOP_CREATE');

            if (status === 'draft' && canCreate) {
                return h('button', {
                    class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-blue-50 text-blue-600 hover:bg-blue-100 border border-blue-100 transition whitespace-nowrap',
                    onClick: () => openEditModal(row)
                }, [h(Edit, { size: 13, class: 'shrink-0' }), 'Sửa']);
            }

            if (status === 'rejected' && canCreate) {
                const btn = h('div', { class: 'flex flex-col items-center gap-1' }, [
                    h('button', {
                        // Đã thêm whitespace-nowrap
                        class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-red-50 text-red-600 hover:bg-red-100 border border-red-100 transition whitespace-nowrap',
                        onClick: () => openEditModal(row)
                    }, [h(RefreshCw, { size: 13, class: 'shrink-0' }), 'Xem / Gửi lại']),
                    ...(row.rejectionReason
                        ? [h('span', { class: 'text-[10px] text-gray-400 max-w-[120px] text-center leading-tight truncate', title: row.rejectionReason }, row.rejectionReason)]
                        : [])
                ]);
                if (row.rejectionReason) {
                    return h(ElTooltip, { content: `Lý do: ${row.rejectionReason}`, placement: 'top' }, { default: () => btn });
                }
                return btn;
            }

            if (status === 'approved' && canCreate) {
                const isWaitingConfirm = row.startDate && !row.isInstructorConfirmed;

                // 3. Đã thêm class `whitespace-nowrap` vào nút Cập nhật & Lịch để fix vỡ giao diện
                const updateBtn = h('button', {
                    class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-emerald-50 text-emerald-600 hover:bg-emerald-100 border border-emerald-100 transition whitespace-nowrap',
                    onClick: () => { selectedProposal.value = { ...row }; showContentModal.value = true; }
                }, [h(Calendar, { size: 13, class: 'shrink-0' }), 'Cập nhật & Lịch']);

                if (isWaitingConfirm) {
                    // Đã thêm class `whitespace-nowrap` vào nút Từ chối
                    const rejectBtn = h('button', {
                        class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-red-50 text-red-600 hover:bg-red-100 border border-red-100 transition whitespace-nowrap',
                        onClick: () => handleRejectSchedule(row)
                    }, [h(XCircle, { size: 13, class: 'shrink-0' }), 'Từ chối']);

                    return h('div', { class: 'flex items-center justify-center gap-2' }, [updateBtn, rejectBtn]);
                }

                return h('div', { class: 'flex justify-center' }, [updateBtn]);
            }

            return h('button', {
                class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-gray-50 text-gray-500 hover:bg-gray-100 border border-gray-200 transition whitespace-nowrap',
                onClick: () => openEditModal(row)
            }, [h(Eye, { size: 13, class: 'shrink-0' }), 'Xem']);
        }
    }
];

const handleRejectSchedule = (row: any) => {
    ElMessageBox.prompt('Vui lòng nhập lý do từ chối lịch trình/lời mời này:', 'Xác nhận từ chối', {
        confirmButtonText: 'Gửi từ chối',
        cancelButtonText: 'Hủy bỏ',
        inputPattern: /.+/,
        inputErrorMessage: 'Lý do không được để trống',
        inputPlaceholder: 'Ví dụ: Tôi kẹt lịch vào ngày này...',
        type: 'warning',
   }).then(async ({ value }) => {
        try {
            await WorkshopService.rejectSchedule(row.id, value);
            
            ElMessage.success('Đã gửi phản hồi từ chối lịch!');
            fetchData(); // Reset lại bảng để làm mới trạng thái
        } catch (error: any) {
            ElMessage.error(error.response?.data?.message || 'Có lỗi xảy ra khi từ chối, vui lòng thử lại!');
        }
    }).catch(() => {
        // Hủy thao tác
    });
};

onMounted(fetchData);
</script>

<template>
    <div class="p-6 bg-gray-50 min-h-screen">
        <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden min-h-[600px]">

            <!-- Header -->
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center px-6 py-5 border-b border-gray-100 gap-4">
                <div>
                    <h1 class="text-xl font-bold text-gray-800 flex items-center gap-2.5">
                        <span class="p-2 bg-blue-100 rounded-lg">
                            <FileText class="w-5 h-5 text-blue-600" />
                        </span>
                        Workshop Của Tôi
                    </h1>
                    <p class="text-gray-400 text-sm mt-1">Quản lý và tạo mới các đề xuất Workshop.</p>
                </div>

                <button v-permission="'WORKSHOP_CREATE'" @click="openCreateModal"
                    class="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl text-sm font-bold text-white bg-blue-600 hover:bg-blue-700 shadow-md shadow-blue-100 transition">
                    <Plus class="w-4 h-4 shrink-0" />
                    Đề Xuất Mới
                </button>
            </div>

            <!-- Filter bar -->
            <div class="px-6 py-4 bg-gray-50/60 border-b border-gray-100">
                <div class="flex flex-wrap gap-3 items-center">
                    <el-input v-model="filter.keyword" placeholder="Tìm kiếm tên Workshop..."
                        class="flex-1 min-w-[180px]" size="default" clearable>
                        <template #prefix><Search class="w-4 h-4 text-gray-400" /></template>
                    </el-input>

                    <el-select v-model="filter.status" placeholder="Tất cả trạng thái" clearable size="default"
                        class="w-44">
                        <el-option label="Bản nháp" value="draft" />
                        <el-option label="Chờ duyệt" value="pending" />
                        <el-option label="Đã duyệt" value="approved" />
                        <el-option label="Đang mở" value="open" />
                        <el-option label="Đã hoàn thành" value="completed" />
                        <el-option label="Từ chối" value="rejected" />
                    </el-select>

                    <el-select v-model="filter.sortDir" size="default" class="w-44">
                        <el-option label="Mới nhất trước" value="desc" />
                        <el-option label="Cũ nhất trước" value="asc" />
                    </el-select>

                    <el-date-picker v-model="filter.dateRange" type="daterange" range-separator="—"
                        start-placeholder="Từ ngày" end-placeholder="Đến ngày"
                        format="DD/MM/YYYY" value-format="YYYY-MM-DD"
                        class="!w-56" size="default" />

                    <button @click="fetchData" :class="loading ? 'animate-spin' : ''"
                        class="p-2.5 rounded-lg border border-gray-200 bg-white hover:bg-gray-50 transition text-gray-400">
                        <RefreshCw class="w-4 h-4" />
                    </button>
                </div>
            </div>

            <!-- Table -->
            <DataTable :data="paginatedProposals" :columns="columns" v-loading="loading" />

            <!-- Footer count -->
            <div class="px-6 py-3 border-t border-gray-100 bg-gray-50/40 flex justify-between items-center">
                <span class="text-xs text-gray-400">
                    Hiển thị {{ paginatedProposals.length }} / {{ processedProposals.length }} đề xuất
                </span>
                
                <el-pagination
                    v-if="processedProposals.length > 0"
                    v-model:current-page="filter.page"
                    v-model:page-size="filter.limit"
                    :page-sizes="[5, 10, 20, 50]"
                    background
                    layout="sizes, prev, pager, next"
                    :total="processedProposals.length"
                />
            </div>
        </div>

        <WorkshopRequestModal v-model="showModal" :proposal="selectedProposal" @success="fetchData" />
        <WorkshopContentModal v-model="showContentModal" :proposal="selectedProposal!" @success="fetchData" />
    </div>
</template>

<style scoped>
:deep(td) {
    vertical-align: middle !important;
}
</style>
