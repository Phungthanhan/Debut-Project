<script setup lang="ts">
import { ref, onMounted, h, watch, onActivated, computed, reactive } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { Search, UploadCloud,  Loader2, X, Trash2, RefreshCcw, FileText, CheckCircle, XCircle, Eye, Settings, User, Calendar, Link as LinkIcon, Image as ImageIcon, BookOpen, Info, Clock, Video } from 'lucide-vue-next';
import { ElMessage, ElButton, ElMessageBox, ElDatePicker, ElSelect, ElOption, ElInput, ElPagination } from 'element-plus';
import DataTable from '@/shared/components/base/BaseTable.vue';
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import WorkshopService from '@/modules/workshop_management/services/workshop.service';
import { uploadService } from "@/modules/profiles_roles/services/upload.service";

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const store = useWorkshopStore();
const { adminProposals: proposals, loading } = storeToRefs(store);
const currentPage = ref(1);
const pageSize = ref(5);
const showDetailModal = ref(false);
const selectedProposal = ref<WorkshopProposal | null>(null);
const processing = ref(false);
const showCreateModal = ref(false);
const creating = ref(false);
const createFormRef = ref();
const isUploadingImage = ref(false);
const isUploadingDoc = ref(false);

const createForm = reactive({
    title: '',
    description: '',
    meetingUrl: '',
    thumbnailUrl: '',
    materialsUrl: '',
    contentDetail: ''
});

const createRules = reactive({
    title: [{ required: true, message: "Vui lòng nhập tên Workshop", trigger: "blur" }],
    description: [{ required: true, message: "Vui lòng nhập mô tả", trigger: "blur" }],
});

const openCreateModal = () => {
    Object.assign(createForm, {
        title: '', description: '', instructorId: null,
        thumbnailUrl: '', materialsUrl: '', contentDetail: ''
    });
    showCreateModal.value = true;
};

const handleImageUpload = async (event: any) => {
    const file = event.target.files[0];
    if (!file) return;
    const validTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
    if (!validTypes.includes(file.type)) {
        ElMessage.error('Chỉ hỗ trợ định dạng ảnh!');
        event.target.value = ''; return;
    }
    if (file.size > 5 * 1024 * 1024) {
        ElMessage.error('Kích thước ảnh tối đa 5MB!');
        event.target.value = ''; return;
    }

    isUploadingImage.value = true;
    try {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('folder', 'workshop_thumbnails');
        const res = await uploadService.uploadFile(formData);
        const anyRes = res as any;
        const uploadedUrl = anyRes?.message || anyRes?.data?.message || anyRes?.result || anyRes?.data?.result || anyRes?.url;
        if (uploadedUrl) {
            createForm.thumbnailUrl = uploadedUrl;
            ElMessage.success('Tải ảnh bìa thành công!');
        }
    } catch (error) { ElMessage.error('Lỗi tải ảnh!'); } 
    finally { isUploadingImage.value = false; event.target.value = ''; }
};

// Hàm Upload Tài liệu
const handleDocUpload = async (event: any) => {
    const file = event.target.files[0];
    if (!file) return;
    const validExtensions = ['.pdf', '.doc', '.docx', '.xls', '.xlsx', '.ppt', '.pptx', '.zip', '.rar'];
    const fileExt = file.name.substring(file.name.lastIndexOf('.')).toLowerCase();
    if (!validExtensions.includes(fileExt)) {
        ElMessage.error('Định dạng tài liệu không hợp lệ!');
        event.target.value = ''; return;
    }
    if (file.size > 15 * 1024 * 1024) {
        ElMessage.error('Kích thước tối đa 15MB!');
        event.target.value = ''; return;
    }

    isUploadingDoc.value = true;
    try {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('folder', 'workshop_materials');
        const res = await uploadService.uploadFile(formData);
        const anyRes = res as any;
        const uploadedUrl = anyRes?.message || anyRes?.data?.message || anyRes?.result || anyRes?.data?.result || anyRes?.url;
        if (uploadedUrl) {
            createForm.materialsUrl = uploadedUrl;
            ElMessage.success('Tải tài liệu thành công!');
        }
    } catch (error) { ElMessage.error('Lỗi tải tài liệu!'); } 
    finally { isUploadingDoc.value = false; event.target.value = ''; }
};

const submitCreateWorkshop = async () => {
    if (!createFormRef.value) return;
    await createFormRef.value.validate(async (valid: boolean) => {
        if (valid) {
            creating.value = true;
            try {
                const res = await WorkshopService.createWorkshopByAdmin(createForm);
                if(res) {
                    ElMessage.success("Đã tạo Workshop thành công ở trạng thái Nháp!");
                    showCreateModal.value = false;
                    await fetchData(); 
                }
            } catch (error: any) {
                ElMessage.error(error?.response?.data?.message || "Lỗi khi tạo Workshop");
            } finally { creating.value = false; }
        }
    });
};

const filter = reactive({
    keyword: '',
    status: '',
    instructorName: '',
    dateRange: null as any,
    sortDir: 'desc'
});

const paginatedProposals = computed(() => {
    const start = (currentPage.value - 1) * pageSize.value;
    const end = start + pageSize.value;
    return filteredProposals.value.slice(start, end);
});

const filteredProposals = computed(() => {
    let result = proposals.value || [];

    if (filter.keyword.trim()) {
        const kw = filter.keyword.toLowerCase();
        result = result.filter(p => p.topic?.toLowerCase().includes(kw)||String(p.id).toLowerCase().includes(kw));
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
        return filter.sortDir === 'asc' ? timeA - timeB : timeB - timeA;
    });

    return result;
});

const handleCancelWorkshop = async (classId: number, workshopName: string) => {
    // 1. Kiểm tra ID hợp lệ
    if (!classId) {
        ElMessage.warning("Đề xuất này chưa được tạo thành Workshop chính thức, không thể thao tác!");
        return;
    }

    try {
        // 2. Hiện Popup Prompt bắt nhập lý do
        const { value: reason } = await ElMessageBox.prompt(
            `Bạn có chắc chắn muốn HỦY workshop "${workshopName}" không? Hành động này sẽ thay đổi trạng thái của workshop.`,
            'Xác nhận Hủy Workshop',
            {
                confirmButtonText: 'Xác nhận Hủy',
                cancelButtonText: 'Đóng',
                type: 'warning', // Chuyển sang warning vì đây là Hủy chứ không phải Xóa vĩnh viễn
                confirmButtonClass: 'el-button--warning',
                inputType: 'textarea',
                inputPlaceholder: 'Vui lòng nhập lý do hủy (ít nhất 5 ký tự)...',
                
                // 3. Tích hợp bộ VALIDATE
                inputValidator: (val) => {
                    if (!val || val.trim() === "") return "Lý do không được để trống!";
                    if (val.length < 5) return "Lý do phải có ít nhất 5 ký tự!";
                    if (val.length > 255) return "Lý do không được vượt quá 255 ký tự!";
                    if (/[<>]/.test(val)) return "Lý do không được chứa ký tự đặc biệt (<, >)!";
                    return true;
                }
            }
        );

        // 4. GỌI API HỦY WORKSHOP
        // Truyền thẳng tham số reason vào hàm cancelWorkshop của Service
        await WorkshopService.cancelWorkshop(classId, reason);

        ElMessage.success("Đã hủy Workshop thành công!");
        
        // 5. Cập nhật lại danh sách tại chỗ
        await fetchData(); 

    } catch (error: any) {
        if (error !== 'cancel') {
            console.error("Lỗi hủy workshop:", error);
            ElMessage.error(error.response?.data?.message || "Không thể hủy Workshop!");
        }
    }
};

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
        if (success) { showDetailModal.value = false; ElMessage.success("Đã duyệt đề xuất và tạo lớp học thành công!"); }
    } catch (e: any) {
        if (e !== 'cancel') ElMessage.error("Lỗi khi duyệt đề xuất");
    } finally { processing.value = false; }
};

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
        if (success) { showDetailModal.value = false; }
    } catch (e: any) {
    } finally { processing.value = false; }
};

const handleImageError = (e: Event) => {
    (e.target as HTMLImageElement).src = 'https://placehold.co/600x400?text=Loi+Link+Anh';
};

const getDisplayEndDate = (proposal: any) => {
    if (!proposal.startDate) return null;
    const start = new Date(proposal.startDate.replace('T', ' '));
    if (isNaN(start.getTime())) return null;
    const duration = (proposal.duration && proposal.duration > 0) ? proposal.duration : 2;
    const end = new Date(start.getTime() + (duration * 60 * 60 * 1000));
    return end.toLocaleString('vi-VN');
};

// --- Map màu trạng thái dùng class thuần (không dùng El Tag để có thể style tự do) ---
const statusStyleMap: Record<string, { pill: string; dot: string; label: string }> = {
    pending:     { pill: 'bg-amber-50 text-amber-700 border border-amber-200',  dot: 'bg-amber-400', label: 'Chờ duyệt' },
    approved:    { pill: 'bg-emerald-50 text-emerald-700 border border-emerald-200', dot: 'bg-emerald-400', label: 'Đã duyệt' },
    open:        { pill: 'bg-blue-50 text-blue-700 border border-blue-200',     dot: 'bg-blue-400', label: 'Đang mở' }, // 🌟 THÊM MỚI
    in_progress: { pill: 'bg-indigo-50 text-indigo-700 border border-indigo-200',dot: 'bg-indigo-400', label: 'Đang diễn ra' }, // 🌟 THÊM MỚI
    rejected:    { pill: 'bg-red-50 text-red-600 border border-red-200',        dot: 'bg-red-400', label: 'Từ chối' },
    cancelled:   { pill: 'bg-gray-100 text-gray-500 border border-gray-200',    dot: 'bg-gray-400', label: 'Đã hủy' },
    completed:   { pill: 'bg-teal-50 text-teal-700 border border-teal-200',     dot: 'bg-teal-400', label: 'Hoàn thành' },
    rated:       { pill: 'bg-purple-50 text-purple-700 border border-purple-200', dot: 'bg-purple-400', label: 'Đã đánh giá' },
};

// --- Cột bảng ---
const columns = [
    { key: 'id', label: 'ID', width: '65px', align: 'center',
      render: (val: any) => h('span', { class: 'text-xs font-mono text-gray-400' }, `#${val}`)
    },
    { key: 'topic', label: 'Chủ đề', minWidth: '200px',
      render: (val: string) => h('span', { class: 'font-semibold text-gray-800 leading-snug' }, val)
    },
    {
        key: 'instructorName', label: 'Giảng viên', minWidth: '150px',
        render: (val: string) => {
            if (val && val !== 'Chưa cập nhật') {
                return h('div', { class: 'flex items-center gap-2' }, [
                    h('div', { class: 'w-7 h-7 rounded-full bg-gradient-to-br from-purple-100 to-blue-100 flex items-center justify-center text-xs font-bold text-purple-700 shrink-0' }, val.charAt(0)),
                    h('span', { class: 'font-medium text-gray-700' }, val)
                ]);
            }
            return h('span', { class: 'text-gray-400 italic text-xs' }, 'Chưa cập nhật');
        }
    },
    {
        key: 'status', label: 'Trạng thái', width: '150px', align: 'center',
        render: (_: any, row: any) => {
            const val = row.status;
            if (!val) return h('span', { class: 'text-gray-300' }, '—');

            let statusKey = val.toLowerCase();

            // 1. Ép trạng thái về Từ chối nếu có lý do từ chối lịch
            if (statusKey === 'approved' && row.rejectionReason && row.rejectionReason.includes('Từ chối lịch')) {
                statusKey = 'rejected';
            }

            const s = statusStyleMap[statusKey] ?? { pill: 'bg-gray-100 text-gray-500 border border-gray-200', dot: 'bg-gray-400', label: val };

            const statusPill = h('span', {
                class: `inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold ${s.pill}`
            }, [
                h('span', { class: `w-1.5 h-1.5 rounded-full shrink-0 ${s.dot}` }),
                s.label
            ]);

            if (statusKey !== 'rejected' && statusKey === 'approved' && row.startDate && !row.isInstructorConfirmed) {
                const confirmBadge = h('span', {
                    class: 'inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold bg-orange-100 text-orange-600 whitespace-nowrap mt-1'
                }, [h(Clock, { size: 11 }), 'Chờ GV xác nhận']);
                return h('div', { class: 'flex flex-col items-center gap-1' }, [statusPill, confirmBadge]);
            }

            if (statusKey !== 'rejected' && statusKey === 'approved' && row.startDate && row.isInstructorConfirmed) {
                const confirmedBadge = h('span', {
                    class: 'inline-flex items-center gap-1 px-2 py-0.5 rounded-full text-[10px] font-bold bg-emerald-100 text-emerald-600 whitespace-nowrap mt-1'
                }, [h(CheckCircle, { size: 11 }), 'GV đã xác nhận']);                 
                return h('div', { class: 'flex flex-col items-center gap-1' }, [statusPill, confirmedBadge]);
            }

            if (statusKey === 'rejected' && row.rejectionReason) {
                const rejectReasonText = h('span', {
                    class: 'text-[10px] text-red-500 max-w-[130px] text-center leading-tight mt-1 line-clamp-2',
                    title: row.rejectionReason
                }, 'GV Đã từ chối');
                return h('div', { class: 'flex flex-col items-center gap-0' }, [statusPill, rejectReasonText]);
            }

            return h('div', { class: 'flex justify-center' }, [statusPill]);
        }
    },
    {
        key: 'createdAt', label: 'Ngày gửi', width: '110px', align: 'center',
        render: (val: string) => h('span', { class: 'text-gray-500 text-xs' }, val ? new Date(val).toLocaleDateString('vi-VN') : '—')
    },
    {
        key: 'actions', label: 'Thao tác', width: '185px', align: 'center', fixed: 'right',
        render: (_: any, row: any) => {
            const buttons = [];

            // 1. Nút Xem (Luôn hiện)
            buttons.push(h('button', {
                class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-blue-50 text-blue-600 hover:bg-blue-100 border border-blue-100 transition',
                onClick: () => openDetail(row)
            }, [h(Eye, { size: 13, class: 'shrink-0' }), 'Xem']));

            // 🌟 2. SỬA Ở ĐÂY: Nút Xóa (Chỉ hiện khi trạng thái KHÁC 'cancelled')
            if (row.status?.toLowerCase() !== 'cancelled') {
                buttons.push(h('button', {
                    class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-red-50 text-red-600 hover:bg-red-100 border border-red-100 transition',
                    onClick: () => handleCancelWorkshop(row.approvedClassId, row.topic)
                }, [h(Trash2, { size: 13, class: 'shrink-0' }), 'Xóa']));
            }

            // 3. Nút Cấu hình (Chỉ hiện cho các trạng thái hợp lệ)
            if (['approved', 'open', 'in_progress', 'completed', 'rated'].includes(row.status?.toLowerCase()) && row.approvedClassId) {
                if (authStore.hasPermission('WORKSHOP_MANAGE')) {
                    buttons.push(h('button', {
                        class: 'inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-semibold bg-amber-50 text-amber-600 hover:bg-amber-100 border border-amber-100 transition',
                        onClick: () => goToSetup(row.approvedClassId)
                    }, [h(Settings, { size: 13, class: 'shrink-0' }), 'Cấu hình']));
                }
            }

            return h('div', { class: 'flex items-center justify-center gap-1.5' }, buttons);
        }
    }
];

onMounted(() => {
    fetchData(); 
});
watch(() => route.path, () => { fetchData(); });
watch(filter, () => {
    currentPage.value = 1;
}, { deep: true });
onActivated(() => { fetchData(); });
const handleSizeChange = (val: number) => {
    pageSize.value = val;
    currentPage.value = 1;
};

const handleCurrentChange = (val: number) => {
    currentPage.value = val;
};
</script>

<template>
    <div class="p-6 bg-gray-50 min-h-screen">
        <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden min-h-[600px]">

            <!-- Header -->
            <div class="flex justify-between items-center px-6 py-5 border-b border-gray-100">
                <h1 class="text-xl font-bold text-gray-800 flex items-center gap-2.5">
                    <span class="p-2 bg-purple-100 rounded-lg">
                        <FileText class="w-5 h-5 text-purple-600" />
                    </span>
                    Quản Lý Đề Xuất Workshop
                </h1>
                <div class="flex items-center gap-2">
                    <el-button type="primary" @click="openCreateModal" class="!rounded-lg font-bold shadow-md">
                        <template #icon><Plus class="w-4 h-4" /></template>
                        Tạo Workshop Trực Tiếp
                    </el-button>
                    <el-select v-model="filter.sortDir" class="w-44" size="default">
                        <el-option label="Mới nhất trước" value="desc" />
                        <el-option label="Cũ nhất trước" value="asc" />
                    </el-select>
                    <el-button @click="fetchData" :loading="loading" size="default" circle>
                        <template #icon><RefreshCcw class="w-4 h-4" /></template>
                    </el-button>
                </div>
            </div>

            <!-- Filter bar -->
            <div class="px-6 py-4 bg-gray-50/60 border-b border-gray-100">
                <div class="flex flex-wrap gap-3 items-center">
                    <el-input v-model="filter.keyword" placeholder="Tìm kiếm tên Workshop..." class="flex-1 min-w-[180px]"
                        size="default" clearable>
                        <template #prefix><Search class="w-4 h-4 text-gray-400" /></template>
                    </el-input>

                    <el-select v-model="filter.status" placeholder="Tất cả trạng thái" clearable size="default" class="w-48">
                        <el-option label="Chờ duyệt" value="pending" />
                        <el-option label="Đã duyệt" value="approved" />
                        <el-option label="Đang mở" value="open" /> <el-option label="Đang diễn ra" value="in_progress" /> <el-option label="Hoàn thành" value="completed" />
                        <el-option label="Đã đánh giá" value="rated" />
                        <el-option label="Từ chối" value="rejected" />
                        <el-option label="Đã hủy" value="cancelled" />
                    </el-select>

                    <el-input v-model="filter.instructorName" placeholder="Tên giảng viên..." size="default"
                        clearable class="w-44">
                        <template #prefix><User class="w-4 h-4 text-gray-400" /></template>
                    </el-input>

                    <el-date-picker v-model="filter.dateRange" type="daterange" range-separator="—"
                        start-placeholder="Từ ngày" end-placeholder="Đến ngày"
                        format="DD/MM/YYYY" value-format="YYYY-MM-DD"
                        class="!w-56" size="default" />
                </div>
            </div>

            <DataTable :data="paginatedProposals" :columns="columns" v-loading="loading" />

            <div v-if="filteredProposals.length > 0" class="flex flex-col sm:flex-row items-center justify-between px-6 py-4 border-t border-gray-100 bg-gray-50/40 gap-4">
                <span class="text-sm text-gray-500 font-medium">
                    Hiển thị <strong>{{ (currentPage - 1) * pageSize + 1 }}-{{ Math.min(currentPage * pageSize, filteredProposals.length) }}</strong> 
                    trong tổng số <strong>{{ filteredProposals.length }}</strong> đề xuất
                </span>
                
                <el-pagination
                    v-model:current-page="currentPage"
                    v-model:page-size="pageSize"
                    :page-sizes="[5, 10, 20, 50]"
                    :background="true"
                    layout="sizes, prev, pager, next, jumper"
                    :total="filteredProposals.length"
                    @size-change="handleSizeChange"
                    @current-change="handleCurrentChange"
                />
            </div>
        </div>

        <!-- Modal Chi Tiết -->
        <el-dialog v-model="showDetailModal" title="Chi Tiết Đề Xuất Workshop" width="800px" top="5vh"
            class="!rounded-2xl overflow-hidden">
            <div v-if="selectedProposal" class="space-y-5 pb-4">

                <!-- Tiêu đề + trạng thái -->
                <div class="border-b pb-4">
                    <div class="flex justify-between items-start gap-4 mb-3">
                        <h2 class="text-xl font-bold text-gray-800 flex-1">{{ selectedProposal.topic }}</h2>
                        <div class="flex items-center justify-between px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl flex-wrap gap-2">
                <div class="flex items-center gap-2">
                  <User class="w-4 h-4 text-slate-400" />
                  <span class="text-sm font-semibold text-slate-800">{{
                    selectedProposal.instructorName || "Chưa phân công"
                  }}</span>
                </div>
                
                <span
                  class="text-sm font-semibold text-slate-700"
                  :class="{
                    'text-emerald-600': selectedProposal.confirmedBy,
                    'text-red-500': selectedProposal.rejectionReason && selectedProposal.rejectionReason.includes('Từ chối lịch'),
                    'text-orange-500': !selectedProposal.confirmedBy && selectedProposal.startDate && (!selectedProposal.rejectionReason || !selectedProposal.rejectionReason.includes('Từ chối lịch')),
                  }"
                >
                  {{
                    selectedProposal.confirmedBy
                      ? "Đã xác nhận"
                      : (selectedProposal.rejectionReason && selectedProposal.rejectionReason.includes('Từ chối lịch')
                          ? "Đã từ chối"
                          : (selectedProposal.startDate ? "Chờ xác nhận" : "Đang chờ"))
                  }}
                </span>
              </div>
              
              <div v-if="selectedProposal.rejectionReason && selectedProposal.rejectionReason.includes('Từ chối lịch')" class="mt-2 text-xs text-red-600 bg-red-50 border border-red-100 p-2.5 rounded-lg">
                <span class="font-bold">Lý do GV từ chối:</span> {{ selectedProposal.rejectionReason.replace('Từ chối lịch: ', '') }}
              </div>
                    </div>
                    <div class="flex gap-5 text-sm text-gray-500">
                        <div class="flex items-center gap-1.5">
                            <User class="w-4 h-4" />
                            <span class="font-medium">GV:</span>
                            {{ selectedProposal.instructorName || 'Chưa cập nhật' }}
                        </div>
                        <div class="flex items-center gap-1.5">
                            <Calendar class="w-4 h-4" />
                            <span class="font-medium">Ngày gửi:</span>
                            {{ selectedProposal.createdAt ? new Date(selectedProposal.createdAt).toLocaleDateString('vi-VN') : '—' }}
                        </div>
                    </div>
                </div>

                <!-- Lịch trình -->
                <div class="bg-blue-50 p-4 rounded-xl border border-blue-100">
                    <h3 class="font-bold text-blue-700 mb-3 flex items-center gap-2 text-sm">
                        <Clock class="w-4 h-4" /> Thông tin Lịch trình & Địa điểm
                    </h3>
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div v-if="selectedProposal.startDate">
                            <div class="text-xs text-gray-500 mb-1">Thời gian bắt đầu</div>
                            <div class="font-medium text-gray-800 flex items-center gap-2 text-sm">
                                <Calendar class="w-4 h-4 text-blue-500" />
                                {{ new Date(selectedProposal.startDate.replace('T', ' ')).toLocaleString('vi-VN') }}
                            </div>
                        </div>
                        <div v-if="selectedProposal.startDate">
                            <div class="text-xs text-gray-500 mb-1">Thời gian kết thúc (Dự kiến)</div>
                            <div class="font-medium text-gray-800 flex items-center gap-2 text-sm">
                                <Clock class="w-4 h-4 text-orange-500" />
                                {{ getDisplayEndDate(selectedProposal) || 'Chưa cập nhật' }}
                            </div>
                        </div>
                        <div class="md:col-span-2">
                            <div class="text-xs text-gray-500 mb-1">Link Meeting Online</div>
                            <div v-if="selectedProposal.meetingUrl"
                                class="flex items-center gap-2 bg-white p-2 rounded-lg border border-blue-100">
                                <Video class="w-4 h-4 text-green-600 shrink-0" />
                                <a :href="selectedProposal.meetingUrl" target="_blank"
                                    class="text-blue-600 underline text-sm truncate hover:text-blue-800">
                                    {{ selectedProposal.meetingUrl }}
                                </a>
                            </div>
                            <div v-else class="text-sm text-gray-400 italic">Chưa cập nhật link meeting</div>
                        </div>
                    </div>
                </div>

                <!-- Form đánh giá -->
                <div v-if="selectedProposal.feedbackFormId || selectedProposal.feedbackFormName"
                    class="bg-indigo-50 p-3 rounded-xl border border-indigo-100 flex items-center gap-2 text-indigo-700">
                    <Info class="w-5 h-5 shrink-0" />
                    <span class="font-bold text-sm">Form đánh giá:</span>
                    <span class="text-sm bg-white px-2.5 py-0.5 rounded-lg border border-indigo-200 font-medium">
                        {{ selectedProposal.feedbackFormName || `Form ID: ${selectedProposal.feedbackFormId}` }}
                    </span>
                </div>

                <!-- Mô tả + Ảnh -->
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                    <div>
                        <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2 text-sm">
                            <FileText class="w-4 h-4 text-blue-500" /> Mô tả / Mục tiêu
                        </h3>
                        <div class="bg-gray-50 p-3 rounded-xl text-gray-700 text-sm leading-relaxed border min-h-[120px]">
                            {{ selectedProposal.description }}
                        </div>
                        <div class="mt-4">
                            <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2 text-sm">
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
                        <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2 text-sm">
                            <ImageIcon class="w-4 h-4 text-blue-500" /> Ảnh bìa (Thumbnail)
                        </h3>
                        <div class="w-full aspect-video bg-gray-100 rounded-xl overflow-hidden border flex items-center justify-center">
                            <img v-if="selectedProposal.thumbnailUrl" :src="selectedProposal.thumbnailUrl"
                                class="w-full h-full object-cover" alt="Thumbnail" @error="handleImageError" />
                            <span v-else class="text-gray-400 text-sm">Chưa có ảnh</span>
                        </div>
                    </div>
                </div>

                <!-- Giáo trình -->
                <div>
                    <h3 class="font-bold text-gray-700 mb-2 flex items-center gap-2 text-sm">
                        <BookOpen class="w-4 h-4 text-blue-500" /> Nội dung giáo trình
                    </h3>
                    <div class="bg-white p-4 rounded-xl border border-gray-200 text-sm text-gray-700 whitespace-pre-line max-h-60 overflow-y-auto shadow-inner">
                        {{ selectedProposal.outline || 'Chưa cập nhật nội dung chi tiết.' }}
                    </div>
                </div>
            </div>

            <template #footer>
                <div class="flex justify-end gap-2 pt-4 border-t"
                    v-if="selectedProposal?.status?.toLowerCase() === 'pending'">
                    <button v-permission="'WORKSHOP_MANAGE'" @click="handleReject" :disabled="processing"
                        class="inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-semibold bg-red-50 text-red-600 border border-red-100 hover:bg-red-100 transition disabled:opacity-50">
                        <XCircle class="w-4 h-4" /> Từ Chối
                    </button>
                    <button v-permission="'WORKSHOP_MANAGE'" @click="handleApprove" :disabled="processing"
                        class="inline-flex items-center gap-2 px-4 py-2 rounded-lg text-sm font-semibold bg-green-600 text-white hover:bg-green-700 shadow-md shadow-green-100 transition disabled:opacity-50">
                        <CheckCircle class="w-4 h-4" /> Phê Duyệt
                    </button>
                </div>
                <div v-else class="flex justify-end pt-4 border-t">
                    <button @click="showDetailModal = false"
                        class="px-4 py-2 rounded-lg text-sm font-semibold bg-gray-100 text-gray-600 hover:bg-gray-200 transition">
                        Đóng
                    </button>
                </div>
            </template>
        </el-dialog>
        <el-dialog v-model="showCreateModal" title="Tạo Workshop Trực Tiếp" width="870px" top="5vh" class="!rounded-2xl">
            <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-position="top" class="space-y-5" v-loading="creating">
                
                <div class="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <div class="space-y-4">
                        <el-form-item label="Tên Workshop" prop="title" class="!mb-0">
                            <el-input v-model="createForm.title" placeholder="VD: Nhập môn AI với Python..." maxlength="150" show-word-limit />
                        </el-form-item>

                        <el-form-item label="Mô tả ngắn" prop="description" class="!mb-0">
                            <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="Mô tả mục tiêu, đối tượng học viên..." maxlength="1000" show-word-limit />
                        </el-form-item>

                        <el-form-item class="!mb-0">
                            <template #label>
                                <div class="flex items-center gap-1.5 mb-0.5">
                                    <FileText class="w-4 h-4 text-blue-500 shrink-0" />
                                    <span class="text-sm font-semibold text-gray-700">Tài liệu đính kèm</span><span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                                </div>
                            </template>
                            
                            <div v-if="createForm.materialsUrl" class="w-full mt-1 flex items-center justify-between p-3 rounded-xl border border-blue-100 bg-blue-50/60">
                                <a :href="createForm.materialsUrl" target="_blank" class="flex items-center gap-3 hover:underline overflow-hidden">
                                    <div class="p-2 bg-blue-100 rounded-lg text-blue-600 shrink-0"><FileText class="w-4 h-4" /></div>
                                    <div><p class="text-sm font-bold text-blue-800">Tài liệu Workshop</p></div>
                                </a>
                                <button @click.prevent="createForm.materialsUrl = ''" class="p-1.5 text-red-400 hover:text-red-600 hover:bg-red-100 rounded-md"><X class="w-4 h-4" /></button>
                            </div>

                            <label v-else class="w-full mt-1 flex flex-col items-center justify-center h-24 border-2 border-dashed border-gray-300 hover:border-blue-400 rounded-xl cursor-pointer bg-gray-50 transition group" :class="{'opacity-60 pointer-events-none': isUploadingDoc}">
                                <Loader2 v-if="isUploadingDoc" class="w-6 h-6 text-blue-500 animate-spin mb-1" />
                                <UploadCloud v-else class="w-6 h-6 text-gray-400 group-hover:text-blue-500 mb-1" />
                                <p class="text-xs text-gray-500 font-semibold">Nhấn để chọn file</p>
                                <input type="file" class="hidden" @change="handleDocUpload" accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.zip,.rar" :disabled="isUploadingDoc" />
                            </label>
                        </el-form-item>
                    </div>

                    <div class="space-y-4">

                        <div>
                            <div class="flex items-center gap-1.5 mb-2">
                                <ImageIcon class="w-4 h-4 text-orange-500 shrink-0" />
                                <span class="text-sm font-semibold text-gray-700">Ảnh bìa Workshop</span><span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span>
                            </div>
                            <div v-if="createForm.thumbnailUrl" class="relative w-full h-32 rounded-xl overflow-hidden shadow-sm border border-gray-200 group">
                                <img :src="createForm.thumbnailUrl" class="w-full h-full object-cover" />
                                <div class="absolute inset-0 bg-slate-900/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-all">
                                    <button @click.prevent="createForm.thumbnailUrl = ''" class="px-4 py-2 rounded-xl bg-red-500 text-white text-xs font-bold hover:bg-red-600 flex items-center gap-1.5"><X class="w-4 h-4" /> Bỏ ảnh</button>
                                </div>
                            </div>
                            <label v-else class="w-full flex flex-col items-center justify-center h-32 border-2 border-dashed border-gray-300 hover:border-orange-400 rounded-xl cursor-pointer bg-gray-50 transition group" :class="{'opacity-60 pointer-events-none': isUploadingImage}">
                                <Loader2 v-if="isUploadingImage" class="w-6 h-6 text-orange-500 animate-spin mb-1" />
                                <ImageIcon v-else class="w-6 h-6 text-gray-400 group-hover:text-orange-500 mb-1" />
                                <p class="text-xs text-gray-500 font-semibold">Tải ảnh bìa lên</p>
                                <input type="file" class="hidden" @change="handleImageUpload" accept="image/*" :disabled="isUploadingImage" />
                            </label>
                        </div>
                    </div>
                </div>

                <div>
                    <div class="flex items-center gap-1.5 mb-1.5"><BookOpen class="w-4 h-4 text-emerald-500 shrink-0" /><span class="text-sm font-semibold text-gray-700">Giáo trình chi tiết</span><span class="text-xs text-gray-400 font-normal">(tuỳ chọn)</span></div>
                    <el-form-item prop="contentDetail" class="!mb-0">
                        <el-input v-model="createForm.contentDetail" type="textarea" :rows="4" placeholder="Mô tả các phần mục, timeline dự kiến..." maxlength="2000" show-word-limit />
                    </el-form-item>
                </div>
            </el-form>

            <template #footer>
                <div class="flex justify-end gap-2 pt-4 border-t border-gray-100">
                    <el-button @click="showCreateModal = false" class="!rounded-lg">Hủy</el-button>
                    <el-button type="primary" @click="submitCreateWorkshop" :loading="creating" class="!bg-blue-600 !rounded-lg font-bold shadow-md">Lưu Workshop Mới</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<style scoped>
/* Đảm bảo cột status không bị giật chiều cao khi có/không có badge GV */
:deep(td) {
    vertical-align: middle !important;
}
</style>
