<script setup lang="ts">
import { ref, onMounted, h, watch } from "vue";
import { ElPagination, ElTooltip, ElButton } from 'element-plus';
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

// --- STATE ---
const currentPage = ref(1);
const pageSize = ref(10);

// Modal State
const showModal = ref(false);
const selectedService = ref<ServicePackageExtended | null>(null);

// --- API FETCH (Qua Store) ---
const loadData = () => {
  store.fetchPackages(currentPage.value, pageSize.value);
};

// Watch Filters từ Store
watch(() => filters.value, () => {
  currentPage.value = 1;
  loadData();
}, { deep: true });

const handleSizeChange = (val: number) => { pageSize.value = val; currentPage.value = 1; loadData(); };
const handleCurrentChange = (val: number) => { currentPage.value = val; loadData(); };

const openCreate = () => { selectedService.value = null; showModal.value = true; };
const openEdit = (row: ServicePackageExtended) => { selectedService.value = row; showModal.value = true; };

// Xử lý đổi trạng thái (Active/Inactive)
const handleToggleStatus = async (val: boolean, row: ServicePackageExtended) => {
  if (!row.id) return;
  // Optimistic UI: Cập nhật trước, nếu lỗi thì revert
  const oldVal = row.isActive;
  row.isActive = val;

  const success = await store.toggleStatus(row.id, val);
  if (!success) {
    row.isActive = oldVal; // Revert nếu lỗi
  }
};

// Xử lý đổi trạng thái Public (Dùng hàm update)
const handleTogglePublic = async (val: boolean, row: ServicePackageExtended) => {
  if (!row.id) return;
  const oldVal = row.isPublic;
  row.isPublic = val;

  // Gọi update full object nhưng chỉ đổi isPublic
  const success = await store.updatePackage(row.id, { ...row, isPublic: val });
  if (!success) {
    row.isPublic = oldVal;
  }
};

// --- HELPER: Create Icon Button ---
const createIconBtn = (tooltip: string, iconComponent: any, type: string, onClick: () => void) => {
  return h(ElTooltip, { content: tooltip, placement: 'top', effect: 'dark' }, {
    default: () => h(ElButton, { type: type as any, circle: true, plain: true, size: 'small', onClick, class: '!border-0 hover:scale-110 transition-transform' }, {
      default: () => h(iconComponent, { size: 16 })
    })
  });
};

// --- COLUMNS CONFIG ---
const columns = [
  {
    key: 'code', label: 'Mã gói', width: '100px',
    render: (val: string) => h('span', { class: 'font-mono text-xs font-bold text-gray-500 bg-gray-100 px-2 py-1 rounded border border-gray-200' }, val)
  },
  {
    key: 'images', label: 'Hình ảnh', width: '100px', align: 'center',
    render: (val: any) => {
      const originalSrc = (Array.isArray(val) && val.length > 0) ? val[0] : null;
      
      const src = originalSrc 
        ? optimizeCloudinaryAvatar(originalSrc, 100) 
        : 'https://placehold.co/100x100?text=No+Image';

      return h('div', { class: 'w-12 h-12 rounded-lg border border-gray-200 overflow-hidden shadow-sm mx-auto' },
        h('img', { src, class: 'w-full h-full object-cover', loading: 'lazy' }) // 💡 Mẹo: thêm loading="lazy" để lướt tới đâu load tới đó
      );
    }
  },
  {
    key: 'name', label: 'Tên gói dịch vụ', minWidth: '200px',
    render: (val: string, row: any) => h('div', { class: 'flex flex-col' }, [
      h('span', { class: 'text-sm font-bold text-gray-800 hover:text-indigo-600 transition-colors cursor-pointer' }, val),
      h('span', { class: 'text-xs text-gray-400 mt-0.5 line-clamp-1' }, row.description || 'Không có mô tả')
    ])
  },
  {
    key: 'defaultPrice', label: 'Học phí', width: '140px',
    render: (val: number) => h('span', { class: 'text-sm font-bold text-emerald-600 bg-emerald-50 px-2 py-1 rounded-md' },
      new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val))
  },
  {
    key: 'targetStudentCount', label: 'Sĩ số', width: '120px', align: 'center',
    render: (val: any, row: any) => h('div', { class: 'text-xs font-medium text-gray-600' }, [
      h('span', `Min: ${row.minStudentCount}`),
      h('span', { class: 'mx-1 text-gray-300' }, '|'),
      h('span', { class: 'text-indigo-600 font-bold' }, `Max: ${val}`)
    ])
  },
  {
    key: 'isPublic', label: 'Công khai', width: '120px', align: 'center',
    render: (val: boolean, row: any) => {
      // 🛠️ CHECK QUYỀN UPDATE ĐỂ ĐỔI TRẠNG THÁI PUBLIC
      const hasUpdatePerm = authStore.hasPermission('SERVICE_PACKAGE_UPDATE');
      
      return h('div', { class: 'flex flex-col items-center gap-1' }, [
        h(BaseSwitch, { 
          modelValue: !!val, 
          size: 'sm',
          disabled: !hasUpdatePerm, // Mờ đi nếu không có quyền
          'onUpdate:modelValue': (v: boolean) => {
            if (hasUpdatePerm) handleTogglePublic(v, row);
          } 
        }),
        h('span', { class: `text-[10px] font-bold ${val ? 'text-blue-600' : 'text-gray-400'}` }, val ? 'Public' : 'Hidden')
      ])
    }
  },
  {
    key: 'isActive', label: 'Trạng thái', width: '120px', align: 'center',
    render: (val: boolean, row: any) => {
      // 🛠️ CHECK QUYỀN ACTIVATE ĐỂ BẬT/TẮT GÓI DỊCH VỤ
      const hasActivatePerm = authStore.hasPermission('SERVICE_PACKAGE_ACTIVATE');
      
      return h('div', { class: 'flex flex-col items-center gap-1' }, [
        h(BaseSwitch, { 
          modelValue: !!val, 
          size: 'sm', 
          disabled: !hasActivatePerm, // Mờ đi nếu không có quyền
          'onUpdate:modelValue': (v: boolean) => {
            if (hasActivatePerm) handleToggleStatus(v, row);
          } 
        }),
        h('span', { class: `text-[10px] font-bold ${val ? 'text-green-600' : 'text-red-400'}` }, val ? 'Active' : 'Inactive')
      ])
    }
  },
  {
    key: 'actions', label: '', width: '100px', fixed: 'right', align: 'center',
    render: (_: any, row: any) => {
      const buttons = [];
      
      // 🛠️ CHECK QUYỀN UPDATE ĐỂ HIỆN NÚT CHỈNH SỬA
      if (authStore.hasPermission('SERVICE_PACKAGE_UPDATE')) {
        buttons.push(createIconBtn('Chỉnh sửa', Edit, 'primary', () => openEdit(row)));
      }
      
      return h('div', { class: 'flex justify-center gap-1' }, buttons);
    }
  }
];

onMounted(loadData);
</script>

<template>
  <div class="page bg-gray-50 min-h-screen">
    <div class="container mx-auto py-8 px-4">
      <div class="mb-8 flex flex-col md:flex-row justify-between items-end md:items-center gap-6">
        <div>
          <h1
            class="text-3xl font-bold tracking-tight text-transparent bg-clip-text bg-gradient-to-r from-indigo-600 to-purple-600 flex items-center gap-3">
            <Package class="w-8 h-8 text-indigo-600" /> Quản Lý Gói Dịch Vụ
          </h1>
          <p class="text-gray-500 mt-2 text-base font-medium">Cấu hình các gói học phí và dịch vụ đào tạo.</p>
        </div>

        <el-button v-permission="'SERVICE_PACKAGE_CREATE'" @click="openCreate"
          class="!rounded-full !font-bold !px-6 !py-5 transition-transform hover:scale-105 shadow-lg shadow-indigo-500/30 !bg-indigo-600 !border-indigo-600">
          <el-icon class="mr-2">
            <Plus />
          </el-icon> Thêm gói mới
        </el-button>
      </div>

      <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden min-h-[600px]">
        <div class="p-1">
          <ServicePackageFilter v-model:searchQuery="filters.search" v-model:priceFilter="filters.priceRange"
            v-model:studentFilter="filters.studentSize" @create="openCreate" />
        </div>

        <div v-loading="loading" element-loading-text="Đang tải dữ liệu..." class="px-5 pb-5 min-h-[300px]">
          <DataTable :data="services" :columns="columns"
            header-cell-class-name="!bg-gray-50 !text-gray-700 !font-bold !uppercase !text-xs !py-4"
            row-class-name="hover:bg-indigo-50/30 transition-colors" />

          <div class="mt-6 flex justify-end border-t border-gray-100 pt-4">
            <ElPagination v-model:current-page="currentPage" v-model:page-size="pageSize"
              :page-sizes="[5, 10, 20, 50, 100]" :background="true" layout="total, sizes, prev, pager, next, jumper"
              :total="total" @size-change="handleSizeChange" @current-change="handleCurrentChange" />
          </div>
        </div>
      </div>

      <ServicePackageForm v-model="showModal" :edit-data="selectedService" @success="loadData" />
    </div>
  </div>
</template>