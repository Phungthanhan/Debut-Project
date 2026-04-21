<script setup lang="ts">
import { computed, ref, watch } from "vue";
import { ElSelect, ElOption, ElDatePicker } from "element-plus";
import { Search, X, ListFilter } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import { CoachingStatus } from "@/modules/class_service_management/stores/coaching.store";
import type { UserShortInfo } from "@/modules/profiles_roles/services/user.service";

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
  (e: "update:search", val: string): void;
  (e: "update:status", val: string): void;
  (e: "update:priceRange", val: string): void;
  (e: "update:dateRange", val: any): void;
  (e: "create"): void;
  (e: "update:studentId", val: number | null): void;
  (e: "update:instructorId", val: number | null): void;
  (e: "update:operatorId", val: number | null): void;
  (e: "update:sortBy", val: string): void;
}>();

const localSearch = ref(props.search);
const localStatus = ref(props.status);
const localPrice = ref(props.priceRange);
const localDate = ref(props.dateRange);
const localStudent = ref(props.studentId);
const localInstructor = ref(props.instructorId);
const localOperator = ref(props.operatorId);
const localSort = ref(props.sortBy);

watch(localSearch, (val) => emit("update:search", val));
watch(localStatus, (val) => emit("update:status", val));
watch(localPrice, (val) => emit("update:priceRange", val));
watch(localDate, (val) => emit("update:dateRange", val));
watch(localStudent, (val) => emit("update:studentId", val));
watch(localInstructor, (val) => emit("update:instructorId", val));
watch(localOperator, (val) => emit("update:operatorId", val));
watch(localSort, (val) => emit("update:sortBy", val));

const sortOptions = [
  { label: "Mới nhất", value: "createdAt" },
  { label: "Cũ nhất", value: "createdAt_asc" },
  { label: "Học phí tăng dần", value: "cost_asc" },
  { label: "Học phí giảm dần", value: "cost_desc" },
];

const statusOptions = [
  { label: "Tất cả trạng thái", value: "" },
  { label: "Nháp", value: CoachingStatus.DRAFT },
  { label: "Đã xếp lịch", value: CoachingStatus.SCHEDULED },
  { label: "Đã xác nhận", value: CoachingStatus.CONFIRMED },
  { label: "Hoàn thành", value: CoachingStatus.COMPLETED },
  { label: "Đã hủy", value: CoachingStatus.CANCELED },
];

const priceOptions = [
  { label: "Tất cả mức phí", value: "" },
  { label: "Miễn phí", value: "free" },
  { label: "Dưới 500.000đ", value: "under_500k" },
  { label: "500.000đ - 2.000.000đ", value: "500k_2m" },
  { label: "Trên 2.000.000đ", value: "over_2m" },
];

const resetFilter = () => {
  localSearch.value = "";
  localStatus.value = "";
  localPrice.value = "";
  localDate.value = null;
  localStudent.value = null;
  localInstructor.value = null;
  localOperator.value = null;
  localSort.value = "createdAt";
};

const clearSearchInput = () => {
  localSearch.value = "";
};

const activeFilterCount = computed(() => {
  return [
    localSearch.value,
    localStatus.value,
    localPrice.value,
    localDate.value,
    localStudent.value,
    localInstructor.value,
    localOperator.value,
  ].filter(Boolean).length;
});
</script>

<template>
  <div
    class="filter-panel rounded-3xl border border-slate-100 bg-white p-4 shadow-sm sm:p-5"
  >
    <div
      class="mb-5 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between"
    >
      <div class="flex items-center gap-3">
        <div
          class="flex h-10 w-10 items-center justify-center rounded-2xl bg-blue-50 text-blue-600"
        >
          <ListFilter class="h-5 w-5" />
        </div>
        <div>
          <h2 class="text-base font-black text-slate-900">Bộ lọc tìm kiếm</h2>
          <p class="text-xs font-medium text-slate-500">
            Lọc nhanh theo học viên, giảng viên, thời gian và trạng thái
          </p>
        </div>
        <span
          v-if="activeFilterCount > 0"
          class="rounded-full bg-blue-600 px-2.5 py-1 text-xs font-bold text-white"
        >
          {{ activeFilterCount }}
        </span>
      </div>
      <div class="flex w-full justify-end sm:w-auto">
        <BaseButton
          variant="ghost"
          size="sm"
          @click="resetFilter"
          title="Xóa bộ lọc"
          class="!h-10 !rounded-xl text-slate-500 hover:text-red-500"
        >
          <X class="mr-1 h-4 w-4" /> Xóa lọc
        </BaseButton>
      </div>
    </div>

    <div class="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-12">
      <div class="xl:col-span-4">
        <label class="filter-label">Tìm kiếm</label>
        <form class="custom-search-form" @submit.prevent>
          <label for="search">
            <input
              autocomplete="off"
              placeholder="Nhập tên session..."
              id="search"
              type="text"
              v-model="localSearch"
            />
            <div class="icon text-slate-400">
              <Search class="h-4 w-4" />
            </div>
            <button
              v-if="localSearch"
              type="button"
              class="close-btn"
              @click="clearSearchInput"
            >
              <X class="h-4 w-4" />
            </button>
          </label>
        </form>
      </div>

      <div class="xl:col-span-3">
        <label class="filter-label">Khoảng ngày</label>
        <ElDatePicker
          v-model="localDate"
          type="daterange"
          range-separator="-"
          start-placeholder="Từ ngày"
          end-placeholder="Đến ngày"
          format="DD/MM/YYYY"
          value-format="YYYY-MM-DD"
          class="!w-full"
          size="large"
        />
      </div>

      <div class="xl:col-span-2">
        <label class="filter-label">Mức phí</label>
        <ElSelect
          v-model="localPrice"
          placeholder="Mức phí"
          clearable
          filterable
          class="w-full"
          size="large"
        >
          <ElOption
            v-for="opt in priceOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </ElSelect>
      </div>

      <div class="xl:col-span-3">
        <label class="filter-label">Trạng thái</label>
        <ElSelect
          v-model="localStatus"
          placeholder="Trạng thái"
          clearable
          filterable
          class="w-full"
          size="large"
        >
          <ElOption
            v-for="opt in statusOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </ElSelect>
      </div>

      <div class="border-t border-slate-100 pt-4 md:col-span-2 xl:col-span-12">
        <div class="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          <div>
            <label class="filter-label">Học viên</label>
            <ElSelect
              v-model="localStudent"
              placeholder="Lọc Học viên"
              clearable
              filterable
              class="w-full"
              size="large"
            >
              <ElOption
                v-for="user in students"
                :key="user.id"
                :label="user.fullName || user.email"
                :value="user.id"
              />
            </ElSelect>
          </div>
          <div>
            <label class="filter-label">Giảng viên</label>
            <ElSelect
              v-model="localInstructor"
              placeholder="Lọc Giảng viên"
              clearable
              filterable
              class="w-full"
              size="large"
            >
              <ElOption
                v-for="user in instructors"
                :key="user.id"
                :label="user.fullName || user.email"
                :value="user.id"
              />
            </ElSelect>
          </div>
          <div>
            <label class="filter-label">Trợ giảng</label>
            <ElSelect
              v-model="localOperator"
              placeholder="Lọc Trợ giảng"
              clearable
              filterable
              class="w-full"
              size="large"
            >
              <ElOption
                v-for="user in operators"
                :key="user.id"
                :label="user.fullName || user.email"
                :value="user.id"
              />
            </ElSelect>
          </div>
          <div>
            <label class="filter-label">Sắp xếp</label>
            <ElSelect
              v-model="localSort"
              placeholder="Sắp xếp"
              class="w-full"
              size="large"
            >
              <ElOption
                v-for="opt in sortOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </ElSelect>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-panel {
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.06);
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

.custom-search-form {
  --input-bg: #fff;
  --padding: 14px;
  --height: 40px;
  width: 100%;
  background: var(--input-bg);
  position: relative;
  border-radius: 12px;
  border: 1px solid #dcdfe6;
  transition: all 0.2s ease;
}

.custom-search-form:hover {
  border-color: #c0c4cc;
}

.custom-search-form:focus-within {
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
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
  height: var(--height);
  padding: 0 42px;
  outline: none;
  background: none;
  border: 0;
  font-size: 14px;
  color: #334155;
}

.custom-search-form input::placeholder {
  color: #94a3b8;
}

.icon {
  position: absolute;
  left: var(--padding);
  display: flex;
  justify-content: center;
  align-items: center;
}

.close-btn {
  background: none;
  border: none;
  right: 10px;
  position: absolute;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  padding: 0.1em;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  transition: 0.2s ease;
  cursor: pointer;
}

.close-btn:hover {
  background-color: #f2f6fc;
  color: #f56c6c;
}

:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  min-height: 40px;
  border-radius: 12px;
}
</style>
