<script setup lang="ts">
import { ref, onMounted, h } from 'vue';
import { ElMessage, ElMessageBox, ElTag } from 'element-plus';
import { useAuthStore } from '@/modules/auth/stores/auth.store'; // Nhớ trỏ đúng đường dẫn
const authStore = useAuthStore();

// Import Custom Components
import BaseTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

// 👇 IMPORT STORE (Thay thế InvitationService)
import { useInvitationStore } from '@/modules/user_management/stores/invitation.store';
import { storeToRefs } from 'pinia';

const store = useInvitationStore();
// Lấy state từ store (thay vì khai báo ref local)
const { invitations, loading } = storeToRefs(store);

const submitting = ref(false);
const showModal = ref(false);
const form = ref({ email: '', roleId: 3 });

const roles = [
    { id: 3, name: 'INSTRUCTOR', label: 'Giảng viên' }, // Thêm label cho dễ đọc nếu muốn
];

// --- CẤU HÌNH CỘT (Giữ nguyên logic render của bạn) ---
const columns = [
    {
        key: 'email',
        label: 'Email được mời',
        sortable: true,
        filterable: true
    },
    {
        key: 'invitedRole',
        label: 'Vai trò',
        sortable: true,
        render: (role: any) => h('span', role?.name || '-')
    },
    {
        key: 'status',
        label: 'Trạng thái',
        sortable: true,
        render: (status: string) => {
            // Giữ nguyên logic class và text cũ của bạn, có thể tối ưu bằng map
            const map: any = {
                'accepted': { class: 'bg-green-100 text-green-700', text: 'Đã chấp nhận' },
                'pending': { class: 'bg-yellow-100 text-yellow-700', text: 'Đang chờ' },
                'expired': { class: 'bg-gray-100 text-gray-700', text: 'Hết hạn' }
            };

            const item = map[status] || { class: 'bg-gray-100 text-gray-700', text: status };
            return h('span', { class: `px-2 py-1 rounded text-xs font-bold ${item.class}` }, item.text);
        }
    },
    {
        key: 'expiresAt',
        label: 'Ngày hết hạn',
        sortable: true,
        render: (date: string) => h('span', new Date(date).toLocaleDateString('vi-VN'))
    },
    {
        key: 'actions',
        label: 'Hành động',
        align: 'right',
        render: (_: any, row: any) => {
            if (row.status !== 'pending') return null;

            const actionButtons = [];

            // 🛠️ Check quyền USER_CREATE mới cho hiển thị nút "Gửi lại"
            if (authStore.hasPermission('USER_CREATE')) {
                actionButtons.push(
                    h(BaseButton, {
                        size: 'sm', variant: 'outline', onClick: () => handleResend(row.id)
                    }, () => 'Gửi lại')
                );
            }

            // 🛠️ Check quyền USER_DELETE mới cho hiển thị nút "Hủy"
            if (authStore.hasPermission('USER_DELETE')) {
                actionButtons.push(
                    h(BaseButton, {
                        size: 'sm', variant: 'ghost', class: 'text-red-500 hover:bg-red-50', onClick: () => handleDelete(row.id)
                    }, () => 'Hủy')
                );
            }

            return h('div', { class: 'flex justify-end gap-2' }, actionButtons);
        }
    }
];

// --- ACTIONS (Dùng Store) ---

const handleInvite = async () => {
    // 1. Validate Logic (Giữ nguyên của bạn)
    if (!form.value.email) {
        ElMessage.warning('Vui lòng nhập Email'); // Dùng ElMessage đẹp hơn alert
        return;
    }

    // Thêm validate regex email cho chắc chắn
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(form.value.email)) {
        ElMessage.warning("Email không đúng định dạng");
        return;
    }

    // 2. Gọi Store
    submitting.value = true;

    // Store action trả về true/false để biết thành công hay thất bại
    const success = await store.inviteUser(form.value.email, form.value.roleId);

    submitting.value = false;

    if (success) {
        showModal.value = false;
        form.value = { email: '', roleId: 3 }; // Reset form
        // Không cần gọi loadData() vì trong store.inviteUser đã gọi fetchInvitations rồi
    }
};

const handleResend = async (id: number) => {
    await store.resendInvitation(id);
    // Store tự handle thông báo success/error
};

const handleDelete = async (id: number) => {
    try {
        await ElMessageBox.confirm(
            'Hủy lời mời sẽ xóa toàn bộ thông tin và tài khoản chờ của nhân viên này khỏi hệ thống. Bạn có chắc chắn?', 
            'Cảnh báo quan trọng', 
            {
                confirmButtonText: 'Xác nhận xóa sạch',
                cancelButtonText: 'Đóng',
                type: 'error', // Chuyển sang màu đỏ để cảnh báo mạnh
            }
        );

        await store.deleteInvitation(id);
        ElMessage.success("Đã hủy lời mời và xóa tài khoản thành công");
    } catch {
        // User bấm Cancel
    }
};

// Load data khi mounted
onMounted(() => {
    store.fetchInvitations();
});
</script>

<template>
    <div class="p-6 space-y-6">
        <div class="flex justify-between items-center">
            <h2 class="text-xl font-bold text-[var(--text-primary)]">Quản lý Lời mời nhân sự</h2>
            <BaseButton v-permission="'USER_CREATE'" @click="showModal = true" class="!bg-blue-600 text-white">
                + Mời nhân sự mới
            </BaseButton>
        </div>

        <div class="bg-white rounded-lg shadow-sm border border-[var(--border-color)] p-4">
            <BaseTable :data="invitations" :columns="columns" :loading="loading" :page-size="10" />
        </div>

        <div v-if="showModal"
            class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm animate-in fade-in duration-200">
            <div class="bg-white rounded-lg shadow-xl w-full max-w-md overflow-hidden flex flex-col">
                <div class="px-6 py-4 border-b flex justify-between items-center bg-gray-50">
                    <h3 class="font-bold text-lg text-gray-800">Gửi lời mời tham gia</h3>
                    <button @click="showModal = false"
                        class="text-gray-400 hover:text-red-500 text-xl font-bold">✕</button>
                </div>

                <div class="p-6 space-y-4">
                    <div>
                        <label class="block text-sm font-medium mb-1 text-gray-700">Email người nhận</label>
                        <input v-model="form.email" type="email" placeholder="example@goalin.com"
                            class="w-full h-10 px-3 rounded-[var(--radius-md)] border border-[var(--border-color)] bg-[var(--bg-surface)] text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--color-primary)] transition-all">
                    </div>

                    <div>
                        <label class="block text-sm font-medium mb-1 text-gray-700">Vai trò hệ thống</label>
                        <div class="relative">
                            <select v-model="form.roleId"
                                class="w-full h-10 px-3 appearance-none rounded-[var(--radius-md)] border border-[var(--border-color)] bg-[var(--bg-surface)] text-[var(--text-primary)] focus:outline-none focus:ring-2 focus:ring-[var(--color-primary)] transition-all">
                                <option v-for="role in roles" :key="role.id" :value="role.id">
                                    {{ role.name }} ({{ role.label || role.name }})
                                </option>
                            </select>
                            <div
                                class="absolute inset-y-0 right-0 flex items-center px-2 pointer-events-none text-gray-500">
                                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                        d="M19 9l-7 7-7-7"></path>
                                </svg>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="px-6 py-4 bg-gray-50 flex justify-end gap-3 border-t">
                    <BaseButton variant="ghost" @click="showModal = false">Hủy</BaseButton>
                    <BaseButton @click="handleInvite" :disabled="submitting"
                        :class="submitting ? 'opacity-70 cursor-not-allowed !bg-blue-600 text-white' : '!bg-blue-600 text-white'">
                        {{ submitting ? 'Đang gửi...' : 'Gửi lời mời' }}
                    </BaseButton>
                </div>
            </div>
        </div>
    </div>
</template>