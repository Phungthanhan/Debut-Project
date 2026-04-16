<script setup lang="ts">
import { ref, onMounted, h, watch } from "vue";
import { ElPagination, ElTooltip } from 'element-plus';
import { Package, Plus, Edit } from "lucide-vue-next";
import BaseSwitch from "@/shared/components/base/BaseSwitch.vue";
import DataTable from "@/shared/components/base/BaseTable.vue";
import ServicePackageForm from "./ServicePackageForm.vue";
import ServicePackageFilter from "./ServicePackageFilter.vue";
import { useServicePackageStore, type ServicePackageExtended } from "@/modules/class_service_management/stores/servicePackage.store";
import { storeToRefs } from "pinia";
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import { optimizeCloudinaryAvatar } from "@/shared/utils/cloudinaryHelper";

const authStore = useAuthStore();
const store = useServicePackageStore();
const { services, loading, total, filters } = storeToRefs(store);

const currentPage = ref(1);
const pageSize = ref(10);

const showModal = ref(false);
const selectedService = ref<ServicePackageExtended | null>(null);

const loadData = () => { store.fetchPackages(currentPage.value, pageSize.value); };

watch(() => filters.value, () => { currentPage.value = 1; loadData(); }, { deep: true });

const handleSizeChange = (val: number) => { pageSize.value = val; currentPage.value = 1; loadData(); };
const handleCurrentChange = (val: number) => { currentPage.value = val; loadData(); };

const openCreate = () => { selectedService.value = null; showModal.value = true; };
const openEdit = (row: ServicePackageExtended) => { selectedService.value = row; showModal.value = true; };

const handleToggleStatus = async (val: boolean, row: ServicePackageExtended) => {
    if (!row.id) return;
    const oldVal = row.isActive;
    row.isActive = val;
    const success = await store.toggleStatus(row.id, val);
    if (!success) row.isActive = oldVal;
};

const handleTogglePublic = async (val: boolean, row: ServicePackageExtended) => {
    if (!row.id) return;
    const oldVal = row.isPublic;
    row.isPublic = val;
    const success = await store.updatePackage(row.id, { ...row, isPublic: val });
    if (!success) row.isPublic = oldVal;
};

// Màu avatar từ id
const pkgColors = ['bg-indigo-500', 'bg-purple-500', 'bg-blue-500', 'bg-teal-500', 'bg-rose-500'];

const columns = [
    {
        key: 'code', label: 'Mã gói', width: '110px',
        render: (val: string) => h('span', {
            class: 'font-mono text-xs font-bold text-indigo-500 bg-indigo-50 px-2 py-1 rounded-md border border-indigo-100'
        }, val)
    },
    {
        key: 'images', label: 'Ảnh', width: '70px', align: 'center',
        render: (val: any, row: any, _col: any, rowIndex: number) => {
            const originalSrc = (Array.isArray(val) && val.length > 0) ? val[0] : null;
            if (originalSrc) {
                const src = optimizeCloudinaryAvatar(originalSrc, 100);
                return h('div', { class: 'w-10 h-10 rounded-xl border border-gray-200 overflow-hidden shadow-sm mx-auto' },
                    h('img', { src, class: 'w-full h-full object-cover', loading: 'lazy' })
                );
            }
            // Avatar chữ cái khi không có ảnh
            const color = pkgColors[(rowIndex || 0) % pkgColors.length];
            const initials = (row.name || '?').charAt(0).toUpperCase();
            return h('div', { class: `w-10 h-10 rounded-xl flex items-center justify-center text-sm font-bold text-white shadow-sm mx-auto ${color}` }, initials);
        }
    },
    {
        key: 'name', label: 'Tên gói dịch vụ', minWidth: '200px',
        render: (val: string, row: any) => h('div', { class: 'flex flex-col' }, [
            h('span', { class: 'text-sm font-semibold text-gray-800 leading-snug' }, val),
            h('span', { class: 'text-xs text-gray-400 mt-0.5 line-clamp-1' }, row.description || 'Không có mô tả')
        ])
    },
    {
        key: 'defaultPrice', label: 'Học phí', width: '150px',
        render: (val: number) => {
            const label = val === 0
                ? 'Miễn phí'
                : new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val);
            const cls = val === 0
                ? 'text-emerald-600 bg-emerald-50 border border-emerald-100'
                : 'text-indigo-600 bg-indigo-50 border border-indigo-100';
            return h('span', { class: `text-sm font-bold px-2.5 py-1 rounded-lg ${cls}` }, label);
        }
    },
    {
        key: 'targetStudentCount', label: 'Sĩ số', width: '130px', align: 'center',
        render: (val: any, row: any) => h('div', { class: 'inline-flex items-center gap-1 text-xs text-gray-500' }, [
            h('span', { class: 'text-gray-400' }, 'Min'),
            h('span', { class: 'font-semibold text-gray-700' }, String(row.minStudentCount)),
            h('span', { class: 'text-gray-200 mx-0.5' }, '|'),
            h('span', { class: 'text-gray-400' }, 'Max'),
            h('span', { class: 'font-bold text-indigo-600' }, String(val))
        ])
    },
    {
        key: 'isPublic', label: 'Công khai', width: '100px', align: 'center',
        render: (val: boolean, row: any) => {
            const hasUpdatePerm = authStore.hasPermission('SERVICE_PACKAGE_UPDATE');
            return h('div', { class: 'flex flex-col items-center gap-1' }, [
                h(BaseSwitch, {
                    modelValue: !!val, size: 'sm', disabled: !hasUpdatePerm,
                    'onUpdate:modelValue': (v: boolean) => { if (hasUpdatePerm) handleTogglePublic(v, row); }
                }),
                h('span', { class: `text-[10px] font-bold ${val ? 'text-blue-500' : 'text-gray-400'}` }, val ? 'Public' : 'Hidden')
            ]);
        }
    },
    {
        key: 'isActive', label: 'Trạng thái', width: '100px', align: 'center',
        render: (val: boolean, row: any) => {
            const hasActivatePerm = authStore.hasPermission('SERVICE_PACKAGE_ACTIVATE');
            return h('div', { class: 'flex flex-col items-center gap-1' }, [
                h(BaseSwitch, {
                    modelValue: !!val, size: 'sm', disabled: !hasActivatePerm,
                    'onUpdate:modelValue': (v: boolean) => { if (hasActivatePerm) handleToggleStatus(v, row); }
                }),
                h('span', { class: `text-[10px] font-bold ${val ? 'text-emerald-600' : 'text-red-400'}` }, val ? 'Active' : 'Inactive')
            ]);
        }
    },
    {
        key: 'actions', label: '', width: '60px', fixed: 'right', align: 'center',
        render: (_: any, row: any) => {
            if (!authStore.hasPermission('SERVICE_PACKAGE_UPDATE')) return null;
            return h(ElTooltip, { content: 'Chỉnh sửa', placement: 'top', effect: 'dark' }, {
                default: () => h('button', {
                    class: 'p-2 rounded-lg bg-gray-50 border border-gray-200 text-gray-400 hover:bg-indigo-50 hover:text-indigo-600 hover:border-indigo-200 transition',
                    onClick: () => openEdit(row)
                }, [h(Edit, { size: 15 })])
            });
        }
    }
];

onMounted(loadData);
</script>

<template>
    <div class="min-h-screen bg-gray-50 pb-12">
        <div class="max-w-6xl mx-auto py-6 px-4">

            <!-- Page header -->
            <div class="flex flex-col md:flex-row justify-between items-start md:items-end gap-4 mb-6">
                <div>
                    <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2.5">
                        <span class="p-2 bg-indigo-100 rounded-xl">
                            <Package class="w-6 h-6 text-indigo-600" />
                        </span>
                        Quản Lý Gói Dịch Vụ
                    </h1>
                    <p class="text-sm text-gray-400 mt-1">Cấu hình các gói học phí và dịch vụ đào tạo.</p>
                </div>

                <button v-permission="'SERVICE_PACKAGE_CREATE'" @click="openCreate"
                    class="inline-flex items-center gap-2 px-5 py-2.5 rounded-xl text-sm font-bold text-white bg-indigo-600 hover:bg-indigo-700 shadow-md shadow-indigo-200 transition">
                    <Plus class="w-4 h-4 shrink-0" />
                    Thêm gói mới
                </button>
            </div>

            <!-- Main card -->
            <div class="bg-white rounded-2xl shadow-sm border border-gray-100 overflow-hidden min-h-[600px]">

                <!-- Filter bar -->
                <div class="px-6 py-4 border-b border-gray-100 bg-gray-50/60">
                    <ServicePackageFilter
                        v-model:searchQuery="filters.search"
                        v-model:priceFilter="filters.priceRange"
                        v-model:studentFilter="filters.studentSize"
                        v-model:sortDir="filters.sortDir"
                        @create="openCreate" />
                </div>

                <!-- Table -->
                <div v-loading="loading" element-loading-text="Đang tải dữ liệu..." class="px-5 pb-5 min-h-[300px]">
                    <DataTable
                        :data="services"
                        :columns="columns"
                        header-cell-class-name="!bg-gray-50/60 !text-gray-400 !font-semibold !uppercase !text-xs !py-3 !tracking-wide"
                        row-class-name="hover:bg-indigo-50/20 transition group" />

                    <!-- Pagination -->
                    <div class="mt-5 flex items-center justify-between border-t border-gray-100 pt-4">
                        <span class="text-xs text-gray-400">
                            Hiển thị {{ services?.length || 0 }} / {{ total }} gói dịch vụ
                        </span>
                        <ElPagination
                            v-model:current-page="currentPage"
                            v-model:page-size="pageSize"
                            :page-sizes="[5, 10, 20, 50]"
                            :background="true"
                            layout="sizes, prev, pager, next"
                            :total="total"
                            @size-change="handleSizeChange"
                            @current-change="handleCurrentChange"
                            class="!p-0" />
                    </div>
                </div>
            </div>

            <ServicePackageForm v-model="showModal" :edit-data="selectedService" @success="loadData" />
        </div>
    </div>
</template>

<style scoped>
:deep(td) {
    vertical-align: middle !important;
}

:deep(.el-pagination.is-background .el-pager li.is-active) {
    @apply bg-indigo-600 !important;
}
:deep(.el-pagination.is-background .el-pager li:hover) {
    @apply text-indigo-600 !important;
}
</style>
