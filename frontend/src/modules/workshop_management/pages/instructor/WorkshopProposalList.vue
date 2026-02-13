<script setup lang="ts">
import { ref, onMounted, h } from 'vue';
import { ElTag, ElButton, ElTooltip } from 'element-plus';
import { Plus, Edit, FileText, Eye, RefreshCw } from 'lucide-vue-next';
import DataTable from '@/shared/components/base/BaseTable.vue';
import WorkshopRequestModal from '@/modules/workshop_management/pages/instructor/WorkshopRequestModal.vue';

// 👇 IMPORT STORE
import { useWorkshopStore, type WorkshopProposal } from '@/modules/workshop_management/stores/workshop.store';
import { storeToRefs } from 'pinia';

const store = useWorkshopStore();
const { myProposals: proposals, loading } = storeToRefs(store);

// State cho Modal
const showModal = ref(false);
const selectedProposal = ref<WorkshopProposal | null>(null);

const fetchData = () => {
    store.fetchMyProposals();
};

const openCreateModal = () => {
    selectedProposal.value = null;
    showModal.value = true;
};

// Hàm này dùng chung cho cả Sửa, Xem và Gửi lại
// Logic ReadOnly sẽ được xử lý bên trong WorkshopRequestModal dựa trên status
const openEditModal = (row: WorkshopProposal) => {
    selectedProposal.value = { ...row };
    showModal.value = true;
};

// --- CẤU HÌNH CỘT (ĐÃ SỬA THEO YÊU CẦU) ---
const columns = [
    { key: 'topic', label: 'Tên Workshop', minWidth: '250px', class: 'font-bold' },
    { key: 'description', label: 'Mô tả ngắn', minWidth: '300px' },
    {
        key: 'status', label: 'Trạng thái', width: '150px', align: 'center',
        render: (val: string) => {
            if (!val) return h('span', { class: 'text-gray-400' }, '-');
            const statusKey = val.toLowerCase();
            const map: any = {
                'draft': { type: 'info', label: 'Bản nháp', effect: 'light' },
                'pending': { type: 'warning', label: 'Chờ duyệt', effect: 'light' },
                'approved': { type: 'success', label: 'Đã duyệt', effect: 'light' },
                'rejected': { type: 'danger', label: 'Từ chối', effect: 'plain' }
            };
            const s = map[statusKey] || { type: 'info', label: val };
            return h(ElTag, { type: s.type, effect: s.effect }, () => s.label);
        }
    },
    {
        key: 'createdAt', label: 'Ngày tạo', width: '150px', align: 'center',
        render: (val: string) => h('span', null, val ? new Date(val).toLocaleDateString('vi-VN') : '-')
    },
    {
        key: 'actions', label: 'Thao tác', width: '140px', align: 'center', fixed: 'right',
        render: (_: any, row: any) => {
            const status = row.status ? row.status.toLowerCase() : '';

            // 1. DRAFT -> Sửa
            if (status === 'draft') {
                return h(ElButton, {
                    type: 'primary', plain: true, size: 'small',
                    onClick: () => openEditModal(row)
                }, { default: () => [h(Edit, { size: 14, class: 'mr-1' }), 'Sửa'] });
            }

            // 2. REJECTED -> Gửi lại (Thực chất là mở form để sửa rồi gửi)
            if (status === 'rejected') {
                const btn = h(ElButton, {
                    type: 'danger', plain: true, size: 'small',
                    onClick: () => openEditModal(row)
                }, { default: () => [h(RefreshCw, { size: 14, class: 'mr-1' }), 'Gửi lại'] });

                // Nếu có lý do từ chối thì hiện Tooltip
                if (row.rejectionReason) {
                    return h(ElTooltip, { content: `Lý do: ${row.rejectionReason}`, placement: 'top' }, { default: () => btn });
                }
                return btn;
            }

            // 3. TẤT CẢ TRẠNG THÁI CÒN LẠI (Approved, Pending...) -> Xem
            // (Modal sẽ tự động check status != draft để bật chế độ ReadOnly)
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
            <ElButton type="primary" size="large" @click="openCreateModal" class="!font-bold shadow-md shadow-blue-200">
                <Plus class="w-5 h-5 mr-1" /> Đề Xuất Mới
            </ElButton>
        </div>

        <DataTable :data="proposals" :columns="columns" v-loading="loading" />

        <WorkshopRequestModal v-model="showModal" :proposal="selectedProposal" @success="fetchData" />
    </div>
</template>