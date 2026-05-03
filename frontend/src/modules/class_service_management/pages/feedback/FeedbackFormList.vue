<script setup lang="ts">
import { ref, onMounted, reactive, h, watch, computed } from "vue"; 
import { useRouter } from "vue-router";
import { ElDialog, ElPagination, ElTag, ElSelect, ElOption, ElButton } from "element-plus";
import { Search, Plus, ClipboardList, LayoutTemplate, RefreshCw } from "lucide-vue-next";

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

const formModel = reactive({ code: "", name: "", appliesTo: "CLASS", version: 1 });
const errors = reactive({ code: "", name: "" });
const searchQuery = ref("");
const filterAppliesTo = ref("");
const filterStatus = ref("");
const currentPage = ref(1);
const pageSize = ref(5);
const sortDir = ref("desc");

const loadData = () => {
    store.fetchForms(currentPage.value, pageSize.value, {
        search: searchQuery.value,
        appliesTo: filterAppliesTo.value || undefined,
        isActive: filterStatus.value === "" ? undefined : (filterStatus.value === "true"),
        sortDir: sortDir.value
    });
};

const loadClassTypes = async () => {
    try {
        const token = localStorage.getItem("accessToken") || localStorage.getItem("token");
        const res = await axios.get('http://localhost:8080/api/v1/admin/class-types', {
            headers: { Authorization: `Bearer ${token}` },
            params: { page: 1, size: 100 } 
        });
        const rawData = res.data?.result?.content || res.data?.result || res.data || [];
        classTypes.value = Array.isArray(rawData) ? rawData : [];
        
        if (classTypes.value.length > 0) {
            formModel.appliesTo = classTypes.value[0].code;
        }
    } catch (error) {
        console.error("Lỗi tải loại lớp:", error);
    }
};

watch([searchQuery, filterAppliesTo, filterStatus, sortDir], () => { 
    currentPage.value = 1; 
    loadData(); 
});

const handleSizeChange = (val: number) => { pageSize.value = val; currentPage.value = 1; loadData(); };
const handleCurrentChange = (val: number) => { currentPage.value = val; loadData(); };

const handleCreate = async () => {
    if (!validateAll()) return; 
    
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
    { key: 'code', label: 'Mã đánh giá', width: '150px', render: (val: string) => h('span', { class: 'rounded-lg border border-slate-200 bg-slate-50 px-2.5 py-1 font-mono text-xs font-black text-slate-600' }, val) },
    {
        key: 'name', label: 'Tên Đánh Giá', minWidth: '220px',
        render: (val: string, row: any) => h('span', { class: 'cursor-pointer font-bold text-slate-800 transition-colors hover:text-indigo-600', onClick: () => openDetail(row) }, val)
    },
    {
        key: 'appliesTo', label: 'Áp dụng cho', width: '220px', align: 'center',
        render: (val: string) => {
            const matchedType = classTypes.value.find(c => c.code === val);
            const label = matchedType ? matchedType.name : val;
            return h(ElTag, { type: 'primary', effect: 'plain', class: 'rounded-full !px-3 font-semibold' }, () => label);
        }
    },
    {
        key: 'isActive', label: 'Trạng thái', width: '120px', align: 'center',
        render: (val: boolean) => h(ElTag, { type: val ? 'success' : 'info', effect: 'dark', size: 'small', class: 'rounded-full uppercase font-bold' }, () => val ? 'Active' : 'Archived')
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
            return h('div', { class: 'flex items-center justify-center gap-3' }, btns);
        }
    }
]);

const validateField = (field: 'code' | 'name') => {
    if (field === 'code') {
        errors.code = "";
        const val = formModel.code.trim();
        const isDuplicateCode = forms.value.some(f => f.code.trim().toLowerCase() === val.toLowerCase() && f.id !== (formModel as any).id);

        if (!val) {
            errors.code = "Mã Form không được để trống";
        } else if (val.length < 3 || val.length > 50) {
            errors.code = "Mã Form phải từ 3 đến 50 ký tự";
        } else if (isDuplicateCode) {
            errors.code = "Mã Form này đã tồn tại!";
        }
    }
    
    if (field === 'name') {
        errors.name = "";
        const val = formModel.name.trim();
        const hasSpecialChars = /[^a-zA-ZÀ-ỹ\u0100-\u017F\u1EA0-\u1EF9\d\s]/.test(val);
        const isDuplicateName = forms.value.some(f => f.name.trim().toLowerCase() === val.toLowerCase() && f.id !== (formModel as any).id);

        if (!val) {
            errors.name = "Tên Form không được để trống";
        } else if (val.length < 5 || val.length > 100) {
            errors.name = "Tên Form phải từ 5 đến 100 ký tự";
        } else if (/\d/.test(val)) {
            errors.name = "Tên Form không được chứa số";
        } else if (hasSpecialChars) {
            errors.name = "Tên Form không được chứa ký tự đặc biệt";
        } else if (isDuplicateName) {
            errors.name = "Tên Form này đã tồn tại!";
        }
    }
};

watch(() => formModel.code, () => { if (errors.code) validateField('code'); });
watch(() => formModel.name, () => { if (errors.name) validateField('name'); });

const validateAll = () => {
    validateField('code');
    validateField('name');
    return !errors.code && !errors.name; 
};

onMounted(() => {
    loadClassTypes();
    loadData();
});
</script>

<template>
    <div class="page min-h-screen bg-gradient-to-br from-slate-50 via-indigo-50/40 to-blue-50/60">
        <div class="mx-auto max-w-[1440px] px-4 py-6 sm:px-6 lg:px-8 lg:py-8">
            <div class="mb-7 overflow-hidden rounded-[28px] border border-white/70 bg-white/85 shadow-xl shadow-indigo-100/60 backdrop-blur">
                <div class="flex flex-col gap-6 px-6 py-6 md:flex-row md:items-center md:justify-between lg:px-8">
                    <div class="min-w-0">
                        <div class="mb-3 inline-flex items-center gap-2 rounded-full border border-indigo-100 bg-indigo-50 px-3 py-1 text-xs font-bold uppercase tracking-[0.2em] text-indigo-700">
                            <ClipboardList class="h-4 w-4" />
                            Trung tâm đánh giá
                        </div>
                        <h1 class="text-2xl font-black tracking-tight text-slate-900 sm:text-3xl lg:text-4xl">
                            Quản Lý đánh giá
                        </h1>
                        <p class="mt-3 max-w-2xl text-sm font-medium leading-6 text-slate-500 sm:text-base">
                            Thiết lập, quản lý và xuất bản các mẫu đánh giá chất lượng đào tạo theo từng loại lớp.
                        </p>
                    </div>
                    <div class="flex w-full flex-col gap-3 sm:w-auto sm:flex-row sm:items-center">
                        <div class="rounded-2xl border border-slate-100 bg-slate-50/80 px-4 py-3">
                            <div class="text-xs font-semibold uppercase tracking-wide text-slate-400">Tổng mẫu</div>
                            <div class="mt-1 text-2xl font-black text-slate-900">{{ total }}</div>
                        </div>
                        <ElButton 
                            v-permission="'FEEDBACK_FORM_CREATE'"
                            type="primary" size="large" @click="showModal = true"
                            class="!h-12 !rounded-2xl !border-indigo-600 !bg-indigo-600 !px-6 !font-bold shadow-lg shadow-indigo-500/25 transition-all hover:-translate-y-0.5 hover:!border-indigo-700 hover:!bg-indigo-700 hover:shadow-xl hover:shadow-indigo-500/30">
                            <Plus class="mr-2 h-5 w-5" /> Tạo đánh giá mới
                        </ElButton>
                    </div>
                </div>
            </div>

            <div class="min-h-[620px] overflow-hidden rounded-[28px] border border-white/80 bg-white/95 shadow-xl shadow-slate-200/70 backdrop-blur">
                <div class="border-b border-slate-100 bg-slate-50/70 p-5">
                    <div class="mb-4 flex flex-col gap-2 sm:flex-row sm:items-end sm:justify-between">
                        <div>
                            <h2 class="text-base font-black text-slate-900">Bộ lọc mẫu đánh giá</h2>
                            <p class="text-xs font-medium text-slate-500">Tìm nhanh theo mã, tên form, loại áp dụng hoặc trạng thái.</p>
                        </div>
                        <BaseButton variant="outline" size="sm" @click="loadData" class="!h-10 !rounded-xl">
                            <RefreshCw class="mr-2 h-4 w-4" /> Làm mới
                        </BaseButton>
                    </div>

                    <div class="grid grid-cols-1 gap-4 lg:grid-cols-12">
                        <div class="lg:col-span-5">
                            <label class="filter-label">Tìm kiếm</label>
                            <BaseInput v-model="searchQuery" placeholder="Tìm kiếm tên hoặc mã form..." class="!h-10">
                                <template #prefix>
                                    <Search class="h-4 w-4 text-slate-400" />
                                </template>
                            </BaseInput>
                        </div>
                        <div class="lg:col-span-4">
                            <label class="filter-label">Loại áp dụng</label>
                            <ElSelect v-model="filterAppliesTo" placeholder="Tất cả loại hình áp dụng" clearable class="w-full !h-10" size="large">
                                <ElOption v-for="ct in classTypes" :key="ct.code" :label="ct.name" :value="ct.code" />
                            </ElSelect>
                        </div>
                        <div class="lg:col-span-3">
                            <label class="filter-label">Trạng thái</label>
                            <ElSelect v-model="filterStatus" placeholder="Trạng thái" clearable class="w-full !h-10" size="large">
                                <ElOption label="Tất cả trạng thái" value="" />
                                <ElOption label="Đang hoạt động" value="true" />
                                <ElOption label="Đã lưu trữ" value="false" />
                            </ElSelect>
                        </div>
                    </div>

                    <div class="mt-4 flex flex-col gap-3 rounded-2xl border border-slate-100 bg-white p-3 sm:flex-row sm:items-center sm:justify-between">
                        <span class="text-sm font-medium text-slate-500">Sắp xếp danh sách mẫu feedback</span>
                        <ElSelect v-model="sortDir" class="!h-10 w-full sm:w-44" size="large">
                            <ElOption label="Mới nhất trước" value="desc" />
                            <ElOption label="Cũ nhất trước" value="asc" />
                        </ElSelect>
                    </div>
                </div>

                <div class="p-5 lg:p-6" v-loading="loading">
                    <DataTable :data="forms" :columns="columns"
                        class="feedback-table overflow-hidden rounded-2xl border border-slate-100"
                        header-cell-class-name="!bg-slate-50 !text-slate-600 !font-black !uppercase !tracking-wide !text-xs !py-4"
                        row-class-name="hover:bg-indigo-50/40 transition-colors" />

                    <div class="mt-6 flex flex-col gap-3 border-t border-slate-100 pt-5 sm:flex-row sm:items-center sm:justify-between">
                        <span class="text-sm font-medium text-slate-500">Quản lý phân trang danh sách đánh giá</span>
                        <ElPagination v-model:current-page="currentPage" v-model:page-size="pageSize"
                            :page-sizes="[5, 10, 20, 50]" :background="true"
                            layout="total, sizes, prev, pager, next, jumper" :total="total"
                            @size-change="handleSizeChange" @current-change="handleCurrentChange" />
                    </div>
                </div>
            </div>

            <ElDialog v-model="showModal" width="min(520px, 94vw)" append-to-body class="feedback-modal" :show-close="false">
                <template #header>
                    <div class="flex items-start gap-3 border-b border-slate-100 px-6 py-5">
                        <div class="rounded-2xl bg-indigo-100 p-2.5 text-indigo-600">
                            <LayoutTemplate class="h-5 w-5" />
                        </div>
                        <div>
                            <span class="text-lg font-black text-slate-900">Tạo mẫu đánh giá mới</span>
                            <p class="mt-1 text-sm font-medium text-slate-500">Nhập thông tin cơ bản trước khi cấu hình câu hỏi.</p>
                        </div>
                    </div>
                </template>

                <div class="space-y-5 px-6 py-6">
                   <BaseInput 
                        v-model="formModel.code" 
                        label="Mã Form (Unique)" 
                        placeholder="VD: FB_END_COURSE" 
                        :error="errors.code" 
                        @blur="validateField('code')" 
                    />
                    
                    <BaseInput 
                        v-model="formModel.name" 
                        label="Tên Form" 
                        placeholder="VD: Đánh giá cuối khóa" 
                        :error="errors.name" 
                        @blur="validateField('name')" 
                    />
                    
                    <div>
                        <label class="mb-2 block text-sm font-bold text-slate-700">Áp dụng cho</label>
                        <ElSelect v-model="formModel.appliesTo" placeholder="Chọn loại hình" class="w-full" size="large">
                            <ElOption v-for="ct in classTypes" :key="ct.code" :label="`${ct.name} (${ct.code})`" :value="ct.code" />
                        </ElSelect>
                    </div>
                </div>

                <template #footer>
                    <div class="flex flex-col-reverse gap-3 px-6 py-4 sm:flex-row sm:justify-end">
                        <BaseButton variant="outline" @click="showModal = false" class="!h-11 !px-6">Hủy</BaseButton>
                        <BaseButton 
                            v-permission="'FEEDBACK_FORM_CREATE'"
                            variant="default" @click="handleCreate" :loading="submitting"
                            class="!h-11 !bg-indigo-600 !px-6 !text-white shadow-md shadow-indigo-200 hover:!bg-indigo-700">Xác nhận tạo</BaseButton>
                    </div>
                </template>
            </ElDialog>
        </div>
    </div>
</template>

<style scoped lang="postcss">
:deep(.feedback-modal) {
    @apply overflow-hidden rounded-[28px];
}

:deep(.el-dialog__header) {
    @apply p-0;
}

:deep(.el-dialog__body) {
    @apply p-0;
}

:deep(.el-dialog__footer) {
    @apply border-t border-slate-100 bg-slate-50/80;
}

:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
    border-radius: 12px;
}

:deep(.feedback-table .el-table__inner-wrapper::before) {
    display: none;
}

:deep(.feedback-table .el-table__row td) {
    padding: 14px 0;
}

:deep(.el-pagination.is-background .el-pager li),
:deep(.el-pagination.is-background button) {
    border-radius: 10px;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
    box-shadow: 0 8px 20px rgba(79, 70, 229, 0.24);
}

.filter-label {
    display: block;
    margin-bottom: 8px;
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 0.08em;
    text-transform: uppercase;
    color: #64748b;
}
</style>