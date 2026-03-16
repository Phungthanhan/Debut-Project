<script setup lang="ts">
import { ref, onMounted, h } from 'vue';
import { ElTag, ElButton, ElTooltip } from 'element-plus';
import { Plus, Edit, FileText, Eye, RefreshCw, AlertCircle } from 'lucide-vue-next';
import DataTable from '@/shared/components/base/BaseTable.vue';
import WorkshopRequestModal from '@/modules/workshop_management/pages/instructor/WorkshopRequestModal.vue';
import WorkshopContentModal from '@/modules/workshop_management/pages/instructor/WorkshopContentModal.vue';
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // Import store

const authStore = useAuthStore(); // Khởi tạo store
const store = useWorkshopStore();
const { myProposals: proposals, loading } = storeToRefs(store);

// State cho Modal
const showModal = ref(false);
const showContentModal = ref(false);
const selectedProposal = ref<WorkshopProposal | null>(null);

const fetchData = () => {
    store.fetchMyProposals();
};

const openCreateModal = () => {
    selectedProposal.value = null;
    showModal.value = true;
};

// Hàm này dùng chung cho cả Sửa, Xem và Gửi lại
const openEditModal = (row: WorkshopProposal) => {
    selectedProposal.value = { ...row };
    showModal.value = true;
};

// --- CẤU HÌNH CỘT ---
const columns = [
    { key: 'topic', label: 'Tên Workshop', minWidth: '250px', class: 'font-bold' },
    { key: 'description', label: 'Mô tả ngắn', minWidth: '300px' },
    {
        key: 'status', label: 'Trạng thái', width: '180px', align: 'center',
        render: (_: any, row: any) => {
            const val = row.status;
            if (!val) return h('span', { class: 'text-gray-400' }, '-');
            const statusKey = val.toLowerCase();
            const map: any = {
                'draft': { type: 'info', label: 'Bản nháp', effect: 'light' },
                'pending': { type: 'warning', label: 'Chờ duyệt', effect: 'light' },
                'approved': { type: 'success', label: 'Đã duyệt', effect: 'light' },
                'rejected': { type: 'danger', label: 'Từ chối', effect: 'plain' }
            };
            const s = map[statusKey] || { type: 'info', label: val };
            if (statusKey === 'approved' && row.startDate && !row.isInstructorConfirmed) {
                return h('div', { class: 'flex flex-col items-center gap-1' }, [
                    h(ElTag, { type: s.type, effect: s.effect }, () => s.label),
                    h('span', { class: 'text-[10px] text-orange-500 font-bold flex items-center gap-1 leading-none' }, [
                        h(AlertCircle, { size: 12 }), 'Cần xác nhận lịch'
                    ])
                ]);
            }

            return h(ElTag, { type: s.type, effect: s.effect }, () => s.label);
        }
    },
    {
        key: 'createdAt', label: 'Ngày tạo', width: '150px', align: 'center',
        render: (val: string) => h('span', null, val ? new Date(val).toLocaleDateString('vi-VN') : '-')
    },
    {
        key: 'actions', label: 'Thao tác', width: '150px', align: 'center', fixed: 'right',
        render: (_: any, row: any) => {
            const status = row.status ? row.status.toLowerCase() : '';
            // 🛠️ Lấy quyền CREATE từ Store
            const canCreate = authStore.hasPermission('WORKSHOP_CREATE'); 

            if (status === 'draft' && canCreate) { // 🛠️ Check quyền
                return h(ElButton, {
                    type: 'primary', plain: true, size: 'small',
                    onClick: () => openEditModal(row)
                }, { default: () => [h(Edit, { size: 14, class: 'mr-1' }), 'Sửa'] });
            }
            if (status === 'rejected' && canCreate) { // 🛠️ Check quyền
                const btn = h(ElButton, {
                    type: 'danger', plain: true, size: 'small',
                    onClick: () => openEditModal(row)
                }, { default: () => [h(RefreshCw, { size: 14, class: 'mr-1' }), 'Gửi lại'] });
                if (row.rejectionReason) {
                    return h(ElTooltip, { content: `Lý do: ${row.rejectionReason}`, placement: 'top' }, { default: () => btn });
                }
                return btn;
            }
            if (status === 'approved' && canCreate) { // 🛠️ Check quyền
                return h(ElButton, {
                    type: 'success', plain: true, size: 'small',
                    onClick: () => {
                        selectedProposal.value = { ...row };
                        showContentModal.value = true;
                    }
                }, { default: () => [h(Edit, { size: 14, class: 'mr-1' }), 'Cập nhật & Lịch'] });
            }
            // Nút XEM thì ai cũng thấy được (miễn là vào được trang này)
            return h(ElButton, {
                type: 'info', plain: true, size: 'small',
                onClick: () => openEditModal(row)
            }, { default: () => [h(Eye, { size: 14, class: 'mr-1' }), 'Xem'] });
        }
    }
];

onMounted(fetchData);
</script>

<template>
    <div class="p-6 bg-white rounded-xl shadow-sm border border-gray-100 min-h-[600px]">
        <div class="flex justify-between items-center mb-6">
            <div>
                <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
                    <component :is="FileText" class="w-6 h-6 text-blue-600" />
                    <span>Workshop Của Tôi</span>
                </h1>
                <p class="text-gray-500 text-sm mt-1">Quản lý các đề xuất Workshop của bạn.</p>
            </div>
            <ElButton v-permission="'WORKSHOP_CREATE'" type="primary" size="large" @click="openCreateModal" class="!font-bold shadow-md shadow-blue-200">
                <Plus class="w-5 h-5 mr-1" /> Đề Xuất Mới
            </ElButton>
        </div>

        <DataTable :data="proposals" :columns="columns" v-loading="loading" />

        <WorkshopRequestModal v-model="showModal" :proposal="selectedProposal" @success="fetchData" />
        <WorkshopContentModal v-model="showContentModal" :proposal="selectedProposal!" @success="fetchData" />
    </div>
</template>