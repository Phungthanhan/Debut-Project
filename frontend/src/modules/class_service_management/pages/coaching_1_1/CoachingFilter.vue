<script setup lang="ts">
import { ref, watch } from "vue";
import { ElSelect, ElOption, ElDatePicker } from 'element-plus';
import { X, ListFilter } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import { CoachingStatus } from "@/modules/class_service_management/stores/coaching.store";
import type { UserShortInfo } from "@/modules/user/services/user.service";

// Props & Emits
const props = defineProps<{
  search: string;
  status: string;
  priceRange: string;
  dateRange: any;
  studentId: number | null;
  instructorId: number | null;
  operatorId: number | null;
  sortBy: string;
  students: UserShortInfo[];
  instructors: UserShortInfo[];
  operators: UserShortInfo[];
}>();

const emit = defineEmits<{
  (e: 'update:search', val: string): void;
  (e: 'update:status', val: string): void;
  (e: 'update:priceRange', val: string): void;
  (e: 'update:dateRange', val: any): void;
  (e: 'create'): void;
  (e: 'update:studentId', val: number | null): void;
  (e: 'update:instructorId', val: number | null): void;
  (e: 'update:operatorId', val: number | null): void;
  (e: 'update:sortBy', val: string): void;
}>();

// State
const localSearch = ref(props.search);
const localStatus = ref(props.status);
const localPrice = ref(props.priceRange);
const localDate = ref(props.dateRange);
const localStudent = ref(props.studentId);
const localInstructor = ref(props.instructorId);
const localOperator = ref(props.operatorId);
const localSort = ref(props.sortBy);

// Watchers
watch(localSearch, (val) => emit('update:search', val));
watch(localStatus, (val) => emit('update:status', val));
watch(localPrice, (val) => emit('update:priceRange', val));
watch(localDate, (val) => emit('update:dateRange', val));
watch(localStudent, (val) => emit('update:studentId', val));
watch(localInstructor, (val) => emit('update:instructorId', val));
watch(localOperator, (val) => emit('update:operatorId', val));
watch(localSort, (val) => emit('update:sortBy', val));

const sortOptions = [
  { label: 'Mới nhất', value: 'createdAt' },
  { label: 'Cũ nhất', value: 'createdAt_asc' }, // Bạn có thể handle ở store để tách asc/desc
  { label: 'Học phí tăng dần', value: 'cost_asc' },
  { label: 'Học phí giảm dần', value: 'cost_desc' },
];

// Options
const statusOptions = [
  { label: 'Tất cả trạng thái', value: '' },
  { label: 'Nháp', value: CoachingStatus.DRAFT },
  { label: 'Đã xếp lịch', value: CoachingStatus.SCHEDULED },
  { label: 'Đã xác nhận', value: CoachingStatus.CONFIRMED },
  { label: 'Hoàn thành', value: CoachingStatus.COMPLETED },
  { label: 'Đã hủy', value: CoachingStatus.CANCELED },
];

const priceOptions = [
  { label: 'Tất cả mức phí', value: '' },
  { label: 'Miễn phí', value: 'free' },
  { label: 'Dưới 500.000đ', value: 'under_500k' },
  { label: '500.000đ - 2.000.000đ', value: '500k_2m' },
  { label: 'Trên 2.000.000đ', value: 'over_2m' },
];

const resetFilter = () => {
  localSearch.value = "";
  localStatus.value = "";
  localPrice.value = "";
  localDate.value = null;
  localStudent.value = null;
  localInstructor.value = null;
  localOperator.value = null;
  localSort.value = 'createdAt';
};

const clearSearchInput = () => {
  localSearch.value = "";
};
</script>

<template>
  <div class="bg-white p-5 rounded-lg border border-gray-100 shadow-sm mb-6 space-y-5 border-l-4 border-l-blue-500">
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <h2 class="text-base font-bold text-gray-800 flex items-center gap-2 uppercase tracking-wide">
        <ListFilter class="w-5 h-5 text-blue-600" /> Bộ lọc tìm kiếm
      </h2>
      <div class="flex gap-2 w-full sm:w-auto">
        <BaseButton variant="ghost" size="sm" @click="resetFilter" title="Xóa bộ lọc"
          class="text-gray-500 hover:text-red-500">
          <X class="w-4 h-4 mr-1" /> Xóa lọc
        </BaseButton>
      </div>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-4 items-center">

      <div class="lg:col-span-4 h-[40px]">
        <form class="custom-search-form" @submit.prevent>
          <label for="search">
            <input required autocomplete="off" placeholder="Nhập tên session..." id="search" type="text"
              v-model="localSearch">
            <div class="icon">
              <svg stroke-width="2" stroke="currentColor" viewBox="0 0 24 24" fill="none"
                xmlns="http://www.w3.org/2000/svg" class="swap-on">
                <path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" stroke-linejoin="round" stroke-linecap="round">
                </path>
              </svg>
              <svg stroke-width="2" stroke="currentColor" viewBox="0 0 24 24" fill="none"
                xmlns="http://www.w3.org/2000/svg" class="swap-off">
                <path d="M10 19l-7-7m0 0l7-7m-7 7h18" stroke-linejoin="round" stroke-linecap="round"></path>
              </svg>
            </div>
            <button type="button" class="close-btn" @click="clearSearchInput">
              <svg viewBox="0 0 20 20" class="h-5 w-5" xmlns="http://www.w3.org/2000/svg">
                <path clip-rule="evenodd"
                  d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z"
                  fill-rule="evenodd"></path>
              </svg>
            </button>
          </label>
        </form>
      </div>

      <div class="lg:col-span-3">
        <ElDatePicker v-model="localDate" type="daterange" range-separator="-" start-placeholder="Từ ngày"
          end-placeholder="Đến ngày" format="DD/MM/YYYY" value-format="YYYY-MM-DD" class="!w-full" size="large" />
      </div>

      <div class="lg:col-span-2">
        <ElSelect v-model="localPrice" placeholder="Mức phí" clearable filterable class="w-full" size="large">
          <ElOption v-for="opt in priceOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </ElSelect>
      </div>

      <div class="lg:col-span-3">
        <ElSelect v-model="localStatus" placeholder="Trạng thái" clearable filterable class="w-full" size="large">
          <ElOption v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </ElSelect>
      </div>
      <div class="lg:col-span-12 grid grid-cols-1 sm:grid-cols-4 gap-4 items-center mt-4 pt-4 border-t border-gray-100">
    <div>
        <ElSelect v-model="localStudent" placeholder="Lọc Học viên" clearable filterable class="w-full">
            <ElOption v-for="user in students" :key="user.id" :label="user.fullName || user.email" :value="user.id" />
          </ElSelect>
        </div>
        <div>
          <ElSelect v-model="localInstructor" placeholder="Lọc Giảng viên" clearable filterable class="w-full">
            <ElOption v-for="user in instructors" :key="user.id" :label="user.fullName || user.email" :value="user.id" />
          </ElSelect>
        </div>
        <div>
          <ElSelect v-model="localOperator" placeholder="Lọc Trợ giảng" clearable filterable class="w-full">
            <ElOption v-for="user in operators" :key="user.id" :label="user.fullName || user.email" :value="user.id" />
          </ElSelect>
        </div>
        <div>
          <ElSelect v-model="localSort" placeholder="Sắp xếp" class="w-full">
            <ElOption v-for="opt in sortOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </ElSelect>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* From Uiverse.io by satyamchaudharydev - Customized for layout */
.custom-search-form {
  --input-bg: #fff;
  /* Nền trắng để khớp với các input khác */
  --padding: 1.5em;
  --rotate: 80deg;
  --gap: 2em;
  --icon-change-color: #2563EB;
  /* Blue-600 */
  --height: 40px;
  /* Khớp với size="large" của Element Plus */

  width: 100%;
  /* Full width của cột grid */
  padding-inline-end: 1em;
  background: var(--input-bg);
  position: relative;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  /* Border giống Element Plus */
  transition: all 0.2s;
}

.custom-search-form:hover {
  border-color: #c0c4cc;
}

.custom-search-form:focus-within {
  border-color: #2563EB;
  /* Blue focus */
}

.custom-search-form label {
  display: flex;
  align-items: center;
  width: 100%;
  height: var(--height);
  margin: 0;
}

.custom-search-form input {
  width: 100%;
  padding-inline-start: calc(var(--padding) + var(--gap));
  outline: none;
  background: none;
  border: 0;
  font-size: 14px;
  color: #606266;
}

.custom-search-form svg {
  color: #909399;
  /* Gray icon color */
  transition: 0.3s cubic-bezier(.4, 0, .2, 1);
  position: absolute;
  height: 16px;
}

.icon {
  position: absolute;
  left: var(--padding);
  transition: 0.3s cubic-bezier(.4, 0, .2, 1);
  display: flex;
  justify-content: center;
  align-items: center;
}

.swap-off {
  transform: rotate(-80deg);
  opacity: 0;
  visibility: hidden;
}

.close-btn {
  background: none;
  border: none;
  right: 10px;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #111;
  padding: 0.1em;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  transition: 0.3s;
  opacity: 0;
  transform: scale(0);
  visibility: hidden;
  cursor: pointer;
}

.close-btn:hover {
  background-color: #f2f6fc;
  color: #f56c6c;
}

.custom-search-form input:focus~.icon {
  transform: rotate(var(--rotate)) scale(1.3);
}

.custom-search-form input:focus~.icon .swap-off {
  opacity: 1;
  transform: rotate(-80deg);
  visibility: visible;
  color: var(--icon-change-color);
}

.custom-search-form input:focus~.icon .swap-on {
  opacity: 0;
  visibility: visible;
}

.custom-search-form input:valid~.icon {
  transform: scale(1.3) rotate(var(--rotate))
}

.custom-search-form input:valid~.icon .swap-off {
  opacity: 1;
  visibility: visible;
  color: var(--icon-change-color);
}

.custom-search-form input:valid~.icon .swap-on {
  opacity: 0;
  visibility: visible;
}

.custom-search-form input:valid~.close-btn {
  opacity: 1;
  visibility: visible;
  transform: scale(1);
  transition: 0s;
}
</style>