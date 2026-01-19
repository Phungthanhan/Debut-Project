<script setup>
import { ref, onMounted } from 'vue';
import { InvitationService } from '@/modules/admin/services/invitation.service';
import { ElMessage, ElMessageBox } from 'element-plus';

const invitations = ref([]);
const loading = ref(false);
const submitting = ref(false); // [MỚI] Biến để xoay nút Gửi
const showModal = ref(false);

// Mặc định role là INSTRUCTOR (id=3) hoặc tùy bạn chỉnh
const form = ref({ email: '', roleId: 3 });

const roles = [
    { id: 1, name: 'ADMIN' },
    { id: 3, name: 'INSTRUCTOR' }
];

const loadData = async () => {
    loading.value = true;
    try {
        const res = await InvitationService.getAll(); 
        const responseData = res.data || res; 
        invitations.value = responseData.result || []; 
    } catch (e) {
        console.error(e);
        ElMessage.error("Không tải được dữ liệu");
    } finally {
        loading.value = false;
    }
};

const handleInvite = async () => {
    // 1. Validate đơn giản
    if (!form.value.email) {
        ElMessage.warning('Vui lòng nhập Email');
        return;
    }

    submitting.value = true; // Bắt đầu xoay loading
    try {
        await InvitationService.create(form.value);
        ElMessage.success('Đã gửi lời mời thành công!');
        
        // 2. Tắt Modal
        showModal.value = false;
        
        // 3. [QUAN TRỌNG] Reset form về trắng
        form.value = { email: '', roleId: 3 };
        
        // 4. Load lại bảng
        loadData(); 
    } catch (e) {
        // Nếu lỗi (ví dụ trùng email), form VẪN MỞ để user sửa
        ElMessage.error(e.response?.data?.message || 'Lỗi gửi lời mời');
    } finally {
        submitting.value = false; // Tắt xoay loading
    }
};

const handleResend = async (id) => {
    try {
        await InvitationService.resend(id);
        ElMessage.success('Đã gửi lại email!');
    } catch (e) {
        ElMessage.error('Lỗi khi gửi lại');
    }
};

const handleDelete = async (id) => {
    try {
        await ElMessageBox.confirm('Bạn có chắc muốn hủy lời mời này?', 'Cảnh báo');
        await InvitationService.delete(id);
        ElMessage.success('Đã hủy lời mời');
        loadData();
    } catch (e) {
        // Cancelled or Error
    }
};

onMounted(loadData);
</script>

<template>
    <div class="p-6">
        <div class="flex justify-between mb-4 items-center">
            <h2 class="text-xl font-bold text-gray-700">Quản lý Lời mời nhân sự</h2>
            <el-button type="primary" @click="showModal = true">+ Mời nhân sự mới</el-button>
        </div>

        <el-table :data="invitations" v-loading="loading" style="width: 100%" border>
            <el-table-column prop="email" label="Email được mời" />
            
            <el-table-column label="Vai trò">
                <template #default="{ row }">
                    <span v-if="row.invitedRole">{{ row.invitedRole.name }}</span>
                </template>
            </el-table-column>

            <el-table-column prop="status" label="Trạng thái">
                <template #default="{ row }">
                    <el-tag v-if="row.status === 'accepted'" type="success">Đã chấp nhận</el-tag>
                    <el-tag v-else-if="row.status === 'pending'" type="warning">Đang chờ</el-tag>
                    <el-tag v-else type="info">{{ row.status }}</el-tag>
                </template>
            </el-table-column>

            <el-table-column label="Ngày hết hạn">
                <template #default="{ row }">
                    {{ new Date(row.expiresAt).toLocaleDateString('vi-VN') }}
                </template>
            </el-table-column>

            <el-table-column label="Hành động" width="200">
                <template #default="{ row }">
                    <div v-if="row.status === 'pending'" class="flex gap-2">
                        <el-button size="small" @click="handleResend(row.id)">Gửi lại</el-button>
                        <el-button type="danger" size="small" @click="handleDelete(row.id)">Hủy</el-button>
                    </div>
                </template>
            </el-table-column>
        </el-table>

        <el-dialog v-model="showModal" title="Gửi lời mời tham gia hệ thống" width="500px">
            <el-form :model="form" label-position="top">
                <el-form-item label="Email người nhận">
                    <el-input v-model="form.email" placeholder="example@goalin.com" />
                </el-form-item>
                <el-form-item label="Vai trò hệ thống">
                    <el-select v-model="form.roleId" class="w-full">
                        <el-option v-for="role in roles" :key="role.id" :label="role.name" :value="role.id" />
                    </el-select>
                </el-form-item>
            </el-form>
            <template #footer>
                <el-button @click="showModal = false" :disabled="submitting">Hủy</el-button>
                <el-button 
                    type="primary" 
                    @click="handleInvite" 
                    :loading="submitting"
                    :disabled="submitting"
                >
                    Gửi lời mời
                </el-button>
            </template>
        </el-dialog>
    </div>
</template>