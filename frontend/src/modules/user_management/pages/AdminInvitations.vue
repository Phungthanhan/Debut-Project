<script setup>
import { ref, onMounted, h, computed } from 'vue';
import { InvitationService } from '@/modules/user_management/services/invitation.service';

// Import Custom Components
import BaseTable from '@/shared/components/base/BaseTable.vue';
import BaseButton from '@/shared/components/base/BaseButton.vue';

// State
const invitations = ref([]);
const loading = ref(false);
const submitting = ref(false);
const showModal = ref(false);

const form = ref({ email: '', roleId: 3 });

const roles = [
    { id: 1, name: 'ADMIN' },
    { id: 3, name: 'INSTRUCTOR' }
];

// --- CẤU HÌNH CỘT CHO BASETABLE ---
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
        // [SỬA LỖI] Bọc text trong h('span', ...)
        render: (role) => h('span', role?.name || '-')
    },
    {
        key: 'status',
        label: 'Trạng thái',
        sortable: true,
        render: (status) => {
            let className = 'px-2 py-1 rounded text-xs font-bold ';
            let text = status;

            if (status === 'accepted') {
                className += 'bg-green-100 text-green-700';
                text = 'Đã chấp nhận';
            } else if (status === 'pending') {
                className += 'bg-yellow-100 text-yellow-700';
                text = 'Đang chờ';
            } else {
                className += 'bg-gray-100 text-gray-700';
            }

            return h('span', { class: className }, text);
        }
    },
    {
        key: 'expiresAt',
        label: 'Ngày hết hạn',
        sortable: true,
        // [SỬA LỖI] Bọc ngày tháng trong h('span', ...)
        // Lỗi cũ: trả về string '26/1/2026' -> Vue tưởng là thẻ HTML <26/1/2026> -> Lỗi
        render: (date) => h('span', new Date(date).toLocaleDateString('vi-VN'))
    },
    {
        key: 'actions',
        label: 'Hành động',
        render: (_, row) => {
            if (row.status !== 'pending') return null;

            return h('div', { class: 'flex gap-2' }, [
                h(BaseButton, {
                    size: 'sm',
                    variant: 'outline',
                    onClick: () => handleResend(row.id)
                }, () => 'Gửi lại'),

                h(BaseButton, {
                    size: 'sm',
                    variant: 'destructive',
                    onClick: () => handleDelete(row.id)
                }, () => 'Hủy')
            ]);
        }
    }
];

// --- LOGIC API (Giữ nguyên) ---

const loadData = async () => {
    loading.value = true;
    try {
        const res = await InvitationService.getAll();
        const responseData = res.data || res;
        invitations.value = responseData.result || [];
    } catch (e) {
        console.error(e);
        alert("Không tải được dữ liệu");
    } finally {
        loading.value = false;
    }
};

const handleInvite = async () => {
    if (!form.value.email) {
        alert('Vui lòng nhập Email');
        return;
    }

    submitting.value = true;
    try {
        await InvitationService.create(form.value);
        alert('Đã gửi lời mời thành công!');

        showModal.value = false;
        form.value = { email: '', roleId: 3 };
        loadData();
    } catch (e) {
        alert(e.response?.data?.message || 'Lỗi gửi lời mời');
    } finally {
        submitting.value = false;
    }
};

const handleResend = async (id) => {
    try {
        await InvitationService.resend(id);
        alert('Đã gửi lại email!');
    } catch (e) {
        alert('Lỗi khi gửi lại');
    }
};

const handleDelete = async (id) => {
    if (!confirm('Bạn có chắc muốn hủy lời mời này?')) return;

    try {
        await InvitationService.delete(id);
        alert('Đã hủy lời mời');
        loadData();
    } catch (e) {
        console.error(e);
    }
};

onMounted(loadData);
</script>

<template>
    <div class="p-6 space-y-6">
        <div class="flex justify-between items-center">
            <h2 class="text-xl font-bold text-[var(--text-primary)]">Quản lý Lời mời nhân sự</h2>
            <BaseButton @click="showModal = true">
                + Mời nhân sự mới
            </BaseButton>
        </div>

        <div class="bg-white rounded-lg shadow-sm border border-[var(--border-color)] p-4">
            <BaseTable :data="invitations" :columns="columns" :page-size="10" />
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
                                    {{ role.name }}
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
                        :class="submitting ? 'opacity-70 cursor-not-allowed' : ''">
                        {{ submitting ? 'Đang gửi...' : 'Gửi lời mời' }}
                    </BaseButton>
                </div>
            </div>
        </div>
    </div>
</template>