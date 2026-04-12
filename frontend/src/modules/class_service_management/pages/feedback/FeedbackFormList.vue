<script setup lang="ts">
import { ref, onMounted, reactive, h, watch, computed } from "vue"; 
import { useRouter } from "vue-router";
import { ElDialog, ElPagination, ElTag, ElSelect, ElOption, ElButton } from "element-plus";
import { Search, Plus, ClipboardList, LayoutTemplate } from "lucide-vue-next";

import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import DataTable from "@/shared/components/base/BaseTable.vue";
import LockSwitch from "@/shared/components/base/LockSwitch.vue";
import EditButton from "@/shared/components/EditButton.vue";

import { useFeedbackFormStore } from "@/modules/class_service_management/stores/feedbackForm.store";
import { storeToRefs } from "pinia";
import type { FeedbackForm } from "../../services/feedback.service";
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import axios from 'axios';

const classTypes = ref<any[]>([]);
const authStore = useAuthStore();
const router = useRouter();
const store = useFeedbackFormStore();
const { forms, loading, total } = storeToRefs(store);

const showModal = ref(false);
const submitting = ref(false);

// Form Model & Filter
const formModel = reactive({ code: "", name: "", appliesTo: "CLASS", version: 1 });
const errors = reactive({ code: "", name: "" });
const searchQuery = ref("");
const filterAppliesTo = ref("");
const filterStatus = ref("");
const currentPage = ref(1);
const pageSize = ref(10);
const sortDir = ref("desc");

// --- LOAD DATA ---
const loadData = () => {
    store.fetchForms(currentPage.value, pageSize.value, {
        search: searchQuery.value,
        appliesTo: filterAppliesTo.value || undefined,
        isActive: filterStatus.value === "" ? undefined : (filterStatus.value === "true"),
        sortDir: sortDir.value // 🌟 TRUYỀN THÊM BIẾN SORT XUỐNG STORE
    });
};

const loadClassTypes = async () => {
    try {
        const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
        const res = await axios.get('http://localhost:8080/api/v1/admin/class-types', {
            headers: { Authorization: `Bearer ${token}` },
            params: { page: 1, size: 100 } 
        });
        // 🌟 FIX LỖI DROPDOWN TRỐNG: Lấy đúng mảng dữ liệu dù có phân trang hay không
        const rawData = res.data?.result?.content || res.data?.result || res.data || [];
        classTypes.value = Array.isArray(rawData) ? rawData : [];
        
        if (classTypes.value.length > 0) {
            formModel.appliesTo = classTypes.value[0].code;
        }
    } catch (error) {
        console.error("Lỗi tải loại lớp:", error);
    }
};

// 🌟 FIX LỖI SORT: Thêm sortDir vào mảng theo dõi (watch)
watch([searchQuery, filterAppliesTo, filterStatus, sortDir], () => { 
    currentPage.value = 1; 
    loadData(); 
});

const handleSizeChange = (val: number) => { pageSize.value = val; currentPage.value = 1; loadData(); };
const handleCurrentChange = (val: number) => { currentPage.value = val; loadData(); };

const validate = () => {
    let isValid = true;
    errors.code = ""; 
    errors.name = "";
    
    // Biểu thức kiểm tra mã độc (chứa dấu < hoặc >)
    const xssRegex = /[<>]/;

    // 1. Validate Mã Form
    if (!formModel.code.trim()) { 
        errors.code = "Mã Form không được để trống"; 
        isValid = false; 
    } else if (xssRegex.test(formModel.code)) {
        errors.code = "Mã Form không được chứa ký tự < hoặc > (Chống mã độc)";
        isValid = false;
    }
    
    // 2. Validate Tên Form
    if (!formModel.name.trim()) { 
        errors.name = "Tên Form không được để trống"; 
        isValid = false; 
    } else if (xssRegex.test(formModel.name)) {
        errors.name = "Tên Form không được chứa ký tự < hoặc > (Chống mã độc)";
        isValid = false;
    } else if (/\d/.test(formModel.name)) { 
        errors.name = "Tên Form chỉ được nhập chữ, không được chứa số!"; 
        isValid = false;
    }
    
    return isValid; 
};

const handleCreate = async () => {
    if (!validate()) return;
    submitting.value = true;

    const result = await store.createForm(formModel);

    submitting.value = false;
    if (result) {
        showModal.value = false;
        formModel.code = "";
        formModel.name = "";
        formModel.appliesTo = classTypes.value.length > 0 ? classTypes.value[0].code : "";

        if (typeof result === 'number') {
            router.push({ name: 'admin-feedback-detail', params: { id: result } });
        } else {
            loadData();
        }
    }
};

const toggleStatus = async (row: FeedbackForm, newValue: boolean) => {
    if (!row.id) return;
    const oldVal = row.isActive;
    row.isActive = newValue; 

    const success = await store.toggleFormStatus(row, newValue);
    if (!success) row.isActive = oldVal; 
};

const openDetail = (row: FeedbackForm) => {
    if (row.id) router.push({ name: 'admin-feedback-detail', params: { id: row.id } });
};

const columns = computed(() => [
    { key: 'code', label: 'Mã Form', width: '150px', render: (val: string) => h('span', { class: 'font-mono text-xs font-bold text-gray-500 bg-gray-100 px-2 py-1 rounded border' }, val) },
    {
        key: 'name', label: 'Tên Form Đánh Giá', minWidth: '220px',
        render: (val: string, row: any) => h('span', { class: 'font-bold text-gray-800 hover:text-indigo-600 cursor-pointer transition-colors', onClick: () => openDetail(row) }, val)
    },
    {
        key: 'appliesTo', label: 'Áp dụng cho', width: '220px', align: 'center',
        render: (val: string) => {
            const matchedType = classTypes.value.find(c => c.code === val);
            const label = matchedType ? matchedType.name : val;
            return h(ElTag, { type: 'primary', effect: 'plain', class: 'font-medium' }, () => label);
        }
    },
    {
        key: 'isActive', label: 'Trạng thái', width: '120px', align: 'center',
        render: (val: boolean) => h(ElTag, { type: val ? 'success' : 'info', effect: 'dark', size: 'small', class: 'uppercase font-bold' }, () => val ? 'Active' : 'Archived')
    },
    {
        key: 'actions', label: 'Thao tác', width: '180px', align: 'center', fixed: 'right',
        render: (_: any, row: any) => {
            const btns = [];
            if (authStore.hasPermission('FEEDBACK_FORM_PUBLISH')) {
                btns.push(h(LockSwitch, { modelValue: row.isActive, id: row.id, onChange: (val: boolean) => toggleStatus(row, val) }));
            }
            if (authStore.hasPermission('FEEDBACK_FORM_UPDATE')) {
                btns.push(h(EditButton, { onClick: () => openDetail(row) }));
            }
            return h('div', { class: 'flex items-center justify-center gap-4' }, btns);
        }
    }
]);

onMounted(() => {
    loadClassTypes();
    loadData();
});
</script>

<template>
    <div class="page bg-gray-50 min-h-screen">
        <div class="container mx-auto py-8 px-4">
            <div class="mb-8 flex flex-col md:flex-row justify-between items-end md:items-center gap-6">
                <div>
                    <h1
                        class="text-3xl font-bold tracking-tight text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600 flex items-center gap-3">
                        <ClipboardList class="w-8 h-8 text-blue-600" /> Quản Lý Feedback
                    </h1>
                    <p class="text-gray-500 mt-2 text-base font-medium">Thiết lập các mẫu đánh giá chất lượng đào tạo.</p>
                </div>
                <ElButton 
                    v-permission="'FEEDBACK_FORM_CREATE'"
                    type="primary" size="large" @click="showModal = true"
                    class="!rounded-full !font-bold !px-6 !py-5 shadow-lg shadow-blue-500/30 !bg-blue-600 !border-blue-600 hover:scale-105 transition-transform">
                    <Plus class="w-5 h-5 mr-2" /> Tạo Form Mới
                </ElButton>
            </div>

            <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden min-h-[600px]">
                <div class="p-5 border-b border-gray-100 bg-gray-50/50 grid grid-cols-1 md:grid-cols-12 gap-4">
                    <div class="md:col-span-5">
                        <BaseInput v-model="searchQuery" placeholder="Tìm kiếm tên hoặc mã form..." class="!h-10">
                            <template #prefix>
                                <Search class="w-4 h-4 text-gray-400" />
                            </template>
                        </BaseInput>
                    </div>
                    <div class="md:col-span-4">
                        <ElSelect v-model="filterAppliesTo" placeholder="Tất cả loại hình áp dụng" clearable class="w-full !h-10" size="large">
                            <ElOption v-for="ct in classTypes" :key="ct.code" :label="ct.name" :value="ct.code" />
                        </ElSelect>
                    </div>
                    <div class="md:col-span-3">
                        <ElSelect v-model="filterStatus" placeholder="Trạng thái" clearable class="w-full !h-10" size="large">
                            <ElOption label="Tất cả trạng thái" value="" />
                            <ElOption label="Đang hoạt động" value="true" />
                            <ElOption label="Đã lưu trữ" value="false" />
                        </ElSelect>
                    </div>
                </div>
                <div class="bg-gray-50 p-4 rounded-t-lg border-b border-gray-100 flex flex-wrap gap-4 items-center justify-between">
                    <div class="flex gap-4 w-full md:w-auto">
                        <ElSelect v-model="sortDir" class="!h-9 w-40">
                            <ElOption label="Mới nhất trước" value="desc" />
                            <ElOption label="Cũ nhất trước" value="asc" />
                        </ElSelect>
                    </div>
                    <BaseButton variant="default" size="sm" @click="loadData">Làm mới</BaseButton>
                </div>
                <div class="p-5" v-loading="loading">
                    <DataTable :data="forms" :columns="columns"
                        header-cell-class-name="!bg-gray-50 !text-gray-700 !font-bold !uppercase !text-xs !py-4"
                        row-class-name="hover:bg-blue-50/30 transition-colors" />

                    <div class="mt-6 flex justify-end">
                        <ElPagination v-model:current-page="currentPage" v-model:page-size="pageSize"
                            :page-sizes="[5, 10, 20, 50]" :background="true"
                            layout="total, sizes, prev, pager, next, jumper" :total="total"
                            @size-change="handleSizeChange" @current-change="handleCurrentChange" />
                    </div>
                </div>
            </div>

            <ElDialog v-model="showModal" width="500px" append-to-body class="feedback-modal" :show-close="false">
                <template #header>
                    <div class="flex items-center gap-3 py-2 border-b border-gray-100">
                        <div class="bg-blue-100 text-blue-600 p-2 rounded-lg">
                            <LayoutTemplate class="w-5 h-5" />
                        </div>
                        <span class="text-lg font-bold text-gray-800">Tạo mẫu đánh giá mới</span>
                    </div>
                </template>

                <div class="py-6 space-y-5 px-4">
                    <BaseInput v-model="formModel.code" label="Mã Form (Unique)" placeholder="VD: FB_END_COURSE" :error="errors.code" />
                    <BaseInput v-model="formModel.name" label="Tên Form" placeholder="VD: Đánh giá cuối khóa" :error="errors.name" />
                    
                    <div>
                        <label class="block text-sm font-bold text-gray-700 mb-1">Áp dụng cho</label>
                        <ElSelect v-model="formModel.appliesTo" placeholder="Chọn loại hình" class="w-full" size="large">
                            <ElOption v-for="ct in classTypes" :key="ct.code" :label="`${ct.name} (${ct.code})`" :value="ct.code" />
                        </ElSelect>
                    </div>
                </div>

                <template #footer>
                    <div class="flex justify-end gap-3 px-4 pb-4 pt-2">
                        <BaseButton variant="outline" @click="showModal = false">Hủy</BaseButton>
                        <BaseButton 
                            v-permission="'FEEDBACK_FORM_CREATE'"
                            variant="default" @click="handleCreate" :loading="submitting"
                            class="!bg-blue-600 !text-white shadow-md">Xác nhận tạo</BaseButton>
                    </div>
                </template>
            </ElDialog>
        </div>
    </div>
</template>

<style scoped>
:deep(.feedback-modal) {
    @apply rounded-2xl overflow-hidden;
}

:deep(.el-dialog__header) {
    @apply p-0;
}

:deep(.el-dialog__body) {
    @apply p-0;
}

:deep(.el-dialog__footer) {
    @apply bg-gray-50/50 border-t border-gray-100;
}
</style>