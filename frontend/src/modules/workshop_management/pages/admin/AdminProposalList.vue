<script setup lang="ts">
import { ref, onMounted, h, watch, onActivated, computed, reactive } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { Search } from 'lucide-vue-next';
import { ElMessage, ElTag, ElButton, ElMessageBox, ElDatePicker, ElSelect, ElOption, ElInput } from 'element-plus';
import {
    FileText, CheckCircle, XCircle, Eye, Settings,
    User, Calendar, Link as LinkIcon, Image as ImageIcon, BookOpen, RefreshCcw, Info,
    Clock, Video, CheckSquare
} from 'lucide-vue-next';
import DataTable from '@/shared/components/base/BaseTable.vue';
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '@/modules/auth/stores/auth.store';

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const store = useWorkshopStore();
const { adminProposals: proposals, loading } = storeToRefs(store);

// State cho Modal Xử lý
const showDetailModal = ref(false);
const selectedProposal = ref<WorkshopProposal | null>(null);
const processing = ref(false);

const filter = reactive({
    keyword: '',
    status: '',
    instructorName: '',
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

    if (filter.instructorName.trim()) {
        const instKw = filter.instructorName.toLowerCase();
        result = result.filter(p => p.instructorName?.toLowerCase().includes(instKw));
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
        const timeA = a.createdAt ? new Date(a.createdAt).getTime() : 0;
        const timeB = b.createdAt ? new Date(b.createdAt).getTime() : 0;
        
        if (filter.sortDir === 'asc') {
            return timeA - timeB;
        } else {
            return timeB - timeA; 
        }
    });

    return result;
});

const paginatedProposals = computed(() => {
    const start = (filter.page - 1) * filter.limit;
    const end = start + filter.limit;
    return processedProposals.value.slice(start, end);
});

const goToSetup = (classId: number) => {
    router.push({ name: 'admin-workshop-detail', params: { id: classId } });
};

const fetchData = async () => {
    await store.fetchAllProposals();
};

const openDetail = (row: WorkshopProposal) => {
    selectedProposal.value = row;
    showDetailModal.value = true;
};

// --- Xử lý Duyệt ---
const handleApprove = async () => {
    if (!selectedProposal.value) return;

    try {
        await ElMessageBox.confirm(
            'Hành động này sẽ tạo ra một Lớp học (Workshop) mới ở trạng thái Nháp.',
            'Xác nhận Duyệt',
            { confirmButtonText: 'Duyệt ngay', cancelButtonText: 'Hủy', type: 'success' }
        );

        processing.value = true;
        const success = await store.approveProposal(selectedProposal.value.id);
        processing.value = false;

        if (success) {
            showDetailModal.value = false;
            ElMessage.success("Đã duyệt đề xuất và tạo lớp học thành công!");
        }
    } catch (e: any) {
        if (e !== 'cancel') ElMessage.error("Lỗi khi duyệt đề xuất");
    } finally {
        processing.value = false;
    }
};

// --- Xử lý Từ chối ---
const handleReject = async () => {
    if (!selectedProposal.value) return;
    try {
        const { value } = await ElMessageBox.prompt('Vui lòng nhập lý do từ chối', 'Xác nhận Từ Chối', {
            confirmButtonText: 'Xác nhận',
            cancelButtonText: 'Hủy',
            inputType: 'textarea',
            inputPlaceholder: 'Nhập lý do chi tiết để giảng viên biết...',
            inputPattern: /\S+/,
            inputErrorMessage: 'Lý do từ chối là bắt buộc'
        });

        processing.value = true;
        const success = await store.rejectProposal(selectedProposal.value.id, value);
        processing.value = false;

        if (success) {
            showDetailModal.value = false;
        }
    } catch (e: any) {
    } finally {
        processing.value = false;
    }
};

// 🛠️ XỬ LÝ ẢNH LỖI (Tránh hiện icon vỡ nếu giảng viên nhập sai link)
const handleImageError = (e: Event) => {
    (e.target as HTMLImageElement).src = 'https://placehold.co/600x400?text=Loi+Link+Anh';
};

// 🛠️ HÀM TÍNH TOÁN GIỜ KẾT THÚC (BYPASS TIMEZONE)
const getDisplayEndDate = (proposal: any) => {
    if (!proposal.startDate) return null;

    // Ép kiểu chuỗi để tránh lệch múi giờ (Thay 'T' bằng khoảng trắng)
    const start = new Date(proposal.startDate.replace('T', ' '));
    if (isNaN(start.getTime())) return null;

    // Lấy duration (Nếu có startDate mà không có duration thì cho mặc định 2h)
    const duration = (proposal.duration && proposal.duration > 0) ? proposal.duration : 2;
    const end = new Date(start.getTime() + (duration * 60 * 60 * 1000));

    return end.toLocaleString('vi-VN');
};

// --- Cấu hình Cột Bảng ---
const columns = [
    { key: 'id', label: 'ID', width: '70px', align: 'center' },
    { key: 'topic', label: 'Chủ đề', minWidth: '200px', class: 'font-bold' },
    {
        key: 'instructorName',
        label: 'Giảng viên',
        minWidth: '150px',
        render: (val: string) => {
            if (val && val !== 'Chưa cập nhật') {
                return h('div', { class: 'flex items-center gap-2' }, [
                    h(User, { size: 14, class: 'text-gray-500' }),
                    h('span', { class: 'font-medium' }, val)
                ]);
            }
            return h('span', { class: 'text-gray-400 italic' }, 'Chưa cập nhật');
        }
    },
    {
    key: 'status', label: 'Trạng thái', width: '120px', align: 'center',
    render: (val: string, row: any) => {
        if (!val) return h('span', { class: 'text-gray-400' }, '-');
        
        // BỔ SUNG COMPLETED VÀ RATED VÀO ĐÂY
        const map: any = {
            'pending': { type: 'warning', label: 'Chờ duyệt' },
            'approved': { type: 'success', label: 'Đã duyệt' },
            'rejected': { type: 'danger', label: 'Từ chối' },
            'cancelled': { type: 'info', label: 'Đã hủy' },
            'completed': { type: 'success', label: 'Hoàn thành' },
            'rated': { type: 'info', label: 'Đã đánh giá' } 
        };
        const s = map[val.toLowerCase()] || { type: 'info', label: val };

        if (val.toLowerCase() === 'approved') {
            // 🌟 SỬA Ở ĐÂY: Thêm toán tử || để bắt cả 2 trường hợp tên biến
            const isConfirmed = row.isInstructorConfirmed || row.instructorConfirmed;

            if (isConfirmed) {
                return h('div', { class: 'flex flex-col items-center gap-1' }, [
                    h(ElTag, { type: s.type }, () => s.label),
                    h('span', { class: 'text-[10px] text-green-600 font-bold flex items-center gap-1 leading-none', title: 'Giảng viên đã xác nhận lịch' }, [
                        h(CheckSquare, { size: 12 }), 'GV Đã xác nhận'
                    ])
                ]);
            } else if (row.startDate) {
                return h('div', { class: 'flex flex-col items-center gap-1' }, [
                    h(ElTag, { type: s.type }, () => s.label),
                    h('span', { class: 'text-[10px] text-orange-500 font-bold flex items-center gap-1 leading-none', title: 'Đang chờ giảng viên xác nhận lịch' }, [
                        h(Clock, { size: 12 }), 'Chờ xác nhận'
                    ])
                ]);
            }
        }

        // Với completed, rated, pending, cancelled, rejected -> Chỉ hiện Tag
        return h(ElTag, { type: s.type }, () => s.label);
        }
    },
    {
        key: 'createdAt', label: 'Ngày gửi', width: '120px', align: 'center',
        render: (val: string) => h('span', null, val ? new Date(val).toLocaleDateString('vi-VN') : '-')
    },
    {
        key: 'actions', label: 'Thao tác', width: '180px', align: 'center', fixed: 'right',
        render: (_: any, row: any) => {
            const buttons = [];
            buttons.push(h(ElButton, {
                type: 'primary', plain: true, size: 'small',
                onClick: () => openDetail(row)
            }, { default: () => [h(Eye, { size: 14, class: 'mr-1' }), 'Xem'] }));

            if (['approved', 'completed', 'rated'].includes(row.status?.toLowerCase()) && row.approvedClassId) {
                if (authStore.hasPermission('WORKSHOP_MANAGE')) {
                    buttons.push(h(ElButton, {
                        type: 'warning', plain: true, size: 'small', class: 'ml-2',
                        onClick: () => goToSetup(row.approvedClassId)
                    }, { default: () => [h(Settings, { size: 14, class: 'mr-1' }), 'Cấu hình'] }));
                }
            }
            return h('div', { class: 'flex items-center justify-center' }, buttons);
        }
    }
];

watch(() => [filter.keyword, filter.status, filter.instructorName, filter.dateRange, filter.sortDir], () => {
    filter.page = 1;
});
onMounted(fetchData);
watch(() => route.path, () => { fetchData(); });
onActivated(() => { fetchData(); });
</script>

<template>
    <div class="p-6 bg-white rounded-xl shadow-sm border border-gray-100 min-h-[600px]">
        <div class="flex justify-between items-center mb-6">
            <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                <FileText class="w-6 h-6 text-purple-600" /> Quản Lý Đề Xuất
            </h1>
            <div class="flex items-center gap-3">
                <el-select v-model="filter.sortDir" class="w-48" size="large">
                    <el-option label="Mới nhất trước" value="desc" />
                    <el-option label="Cũ nhất trước" value="asc" />
                </el-select>

                <el-button @click="fetchData" :loading="loading" circle>
                    <template #icon><RefreshCcw class="w-4 h-4" /></template>
                </el-button>
            </div>
        </div>

        <div class="bg-gray-50 rounded-xl border border-gray-200 p-4 mb-6 space-y-4">
            <div class="flex flex-wrap gap-4 items-center">
                <el-input v-model="filter.keyword" placeholder="Tìm kiếm tên Workshop..." class="w-full md:flex-1" size="large" clearable>
                    <template #prefix><Search class="w-4 h-4 text-gray-400" /></template>
                </el-input>

                <el-select v-model="filter.status" placeholder="Trạng thái" clearable size="large" class="w-full md:w-48">
                    <el-option label="Chờ duyệt" value="pending" />
                    <el-option label="Đã duyệt" value="approved" />
                    <el-option label="Hoàn thành" value="completed" />
                    <el-option label="Đã đánh giá" value="rated" />
                    <el-option label="Từ chối" value="rejected" />
                    <el-option label="Đã hủy" value="cancelled" />
                </el-select>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 pt-4 border-t border-gray-200">
                <el-input v-model="filter.instructorName" placeholder="Tìm tên Giảng viên..." size="large" clearable />
                <el-date-picker
                    v-model="filter.dateRange"
                    type="daterange"
                    range-separator="-"
                    start-placeholder="Từ ngày gửi"
                    end-placeholder="Đến ngày gửi"
                    format="DD/MM/YYYY"
                    value-format="YYYY-MM-DD"
                    class="!w-full"
                    size="large"
                />
            </div>
        </div>

        <DataTable :data="paginatedProposals" :columns="columns" v-loading="loading" />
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

        <el-dialog v-model="showDetailModal" title="Chi Tiết Đề Xuất Workshop" width="800px" top="5vh">
            <div v-if="selectedProposal" class="space-y-6 pb-4">

                <div class="border-b pb-4">
                    <div class="flex justify-between items-start mb-2">
                        <h2 class="text-xl font-bold text-gray-800 flex-1 mr-4">{{ selectedProposal.topic }}</h2>
                        <div class="flex items-center gap-2">
                            <el-tag v-if="selectedProposal.isInstructorConfirmed || selectedProposal.instructorConfirmed" type="success" effect="dark"
                                size="small">GV Đã Xác Nhận</el-tag>
                            <el-tag size="large" effect="dark"
                                :type="['approved', 'completed'].includes(selectedProposal.status?.toLowerCase()) ? 'success' : 
                                    ['pending'].includes(selectedProposal.status?.toLowerCase()) ? 'warning' : 
                                    ['rated', 'cancelled'].includes(selectedProposal.status?.toLowerCase()) ? 'info' : 'danger'">
                                {{ selectedProposal.status?.toUpperCase() }}
                            </el-tag>
                        </div>
                    </div>

                    <div class="flex gap-6 text-sm text-gray-500 mt-2">
                        <div class="flex items-center gap-1">
                            <User class="w-4 h-4" />
                            <span class="font-medium">GV:</span>
                            {{ selectedProposal.instructorName || 'Chưa cập nhật' }}
                        </div>
                        <div class="flex items-center gap-1">
                            <Calendar class="w-4 h-4" />
                            <span class="font-medium">Ngày gửi:</span>
                            {{ selectedProposal.createdAt ? new
                                Date(selectedProposal.createdAt).toLocaleDateString('vi-VN') : '-' }}
                        </div>
                    </div>
                </div>

                <div class="bg-blue-50 p-4 rounded-xl border border-blue-100">
                    <h3 class="font-bold text-blue-700 mb-3 flex items-center gap-2 text-sm">
                        <Clock class="w-4 h-4" /> Thông tin Lịch trình & Địa điểm (Do Admin xếp)
                    </h3>
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div v-if="selectedProposal.startDate">
                            <div class="text-xs text-gray-500 mb-1">Thời gian bắt đầu</div>
                            <div class="font-medium text-gray-800 flex items-center gap-2">
                                <Calendar class="w-4 h-4 text-blue-500" />
                                {{ new Date(selectedProposal.startDate.replace('T', ' ')).toLocaleString('vi-VN') }}
                            </div>
                        </div>
                        <div v-if="selectedProposal.startDate">
                            <div class="text-xs text-gray-500 mb-1">Thời gian kết thúc (Dự kiến)</div>
                            <div class="font-medium text-gray-800 flex items-center gap-2">
                                <Clock class="w-4 h-4 text-orange-500" />
                                {{ getDisplayEndDate(selectedProposal) || 'Chưa cập nhật' }}
                            </div>
                        </div>
                        <div class="md:col-span-2">
                            <div class="text-xs text-gray-500 mb-1">Link Meeting Online</div>
                            <div v-if="selectedProposal.meetingUrl"
                                class="flex items-center gap-2 bg-white p-2 rounded border border-blue-100">
                                <Video class="w-4 h-4 text-green-600" />
                                <a :href="selectedProposal.meetingUrl" target="_blank"
                                    class="text-blue-600 underline text-sm truncate hover:text-blue-800">
                                    {{ selectedProposal.meetingUrl }}
                                </a>
                            </div>
                            <div v-else class="text-sm text-gray-400 italic">Chưa cập nhật link meeting</div>
                        </div>
                    </div>
                </div>

                <div v-if="selectedProposal.feedbackFormId || selectedProposal.feedbackFormName"
                    class="bg-indigo-50 p-3 rounded-lg border border-indigo-100 flex items-center gap-2 text-indigo-700">
                    <Info class="w-5 h-5" />
                    <span class="font-bold text-sm">Form đánh giá được chọn:</span>
                    <span class="text-sm bg-white px-2 py-0.5 rounded border border-indigo-200">
                        {{ selectedProposal.feedbackFormName || `Form ID: ${selectedProposal.feedbackFormId}` }}
                    </span>
                </div>

                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div>
                        <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2">
                            <FileText class="w-4 h-4 text-blue-500" /> Mô tả / Mục tiêu
                        </h3>
                        <div
                            class="bg-gray-50 p-3 rounded-lg text-gray-700 text-sm leading-relaxed border min-h-[120px]">
                            {{ selectedProposal.description }}
                        </div>

                        <div class="mt-4">
                            <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2">
                                <LinkIcon class="w-4 h-4 text-blue-500" /> Tài liệu đính kèm
                            </h3>
                            <a v-if="selectedProposal.materialsUrl" :href="selectedProposal.materialsUrl"
                                target="_blank"
                                class="text-blue-600 underline text-sm break-all hover:text-blue-800 flex items-center gap-1">
                                {{ selectedProposal.materialsUrl }}
                            </a>
                            <span v-else class="text-gray-400 text-sm italic">Không có tài liệu đính kèm</span>
                        </div>
                    </div>

                    <div>
                        <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2">
                            <ImageIcon class="w-4 h-4 text-blue-500" /> Ảnh bìa (Thumbnail)
                        </h3>
                        <div
                            class="w-full aspect-video bg-gray-100 rounded-lg overflow-hidden border flex items-center justify-center">
                            <img v-if="selectedProposal.thumbnailUrl" :src="selectedProposal.thumbnailUrl"
                                class="w-full h-full object-cover" alt="Thumbnail" @error="handleImageError" />
                            <span v-else class="text-gray-400 text-sm">Chưa có ảnh</span>
                        </div>
                    </div>
                </div>

                <div>
                    <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2">
                        <BookOpen class="w-4 h-4 text-blue-500" /> Nội dung giáo trình
                    </h3>
                    <div
                        class="bg-white p-4 rounded-lg border border-gray-200 text-sm text-gray-700 whitespace-pre-line max-h-60 overflow-y-auto shadow-inner">
                        {{ selectedProposal.outline || 'Chưa cập nhật nội dung chi tiết.' }}
                    </div>
                </div>

            </div>

            <template #footer>
                <div class="flex justify-end gap-3 pt-4 border-t"
                    v-if="selectedProposal?.status?.toLowerCase() === 'pending'">
                    <el-button v-permission="'WORKSHOP_MANAGE'" type="danger" :icon="XCircle" @click="handleReject" :loading="processing">
                        Từ Chối
                    </el-button>
                    <el-button v-permission="'WORKSHOP_MANAGE'" type="success" :icon="CheckCircle" @click="handleApprove" :loading="processing">
                        Phê Duyệt
                    </el-button>
                </div>
                <div v-else class="flex justify-end pt-4 border-t">
                    <el-button @click="showDetailModal = false">Đóng</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>