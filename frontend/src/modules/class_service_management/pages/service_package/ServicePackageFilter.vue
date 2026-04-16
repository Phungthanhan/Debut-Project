<script setup lang="ts">
import { ref, watch } from "vue";
import { ElInput, ElSelect, ElOption } from 'element-plus';
import { Search, Filter, X, ListFilter } from "lucide-vue-next";
import BaseButton from "@/shared/components/base/BaseButton.vue";

const props = defineProps<{ 
  searchQuery: string; 
  priceFilter: string; 
  studentFilter: string;
  sortDir: string; 
}>();
const emit = defineEmits<{
  (e: 'update:searchQuery', val: string): void;
  (e: 'update:priceFilter', val: string): void;
  (e: 'update:studentFilter', val: string): void;
  (e: 'create'): void;
  (e: 'update:sortDir', val: string): void;
}>();

const localSort = ref(props.sortDir);
const localSearch = ref(props.searchQuery);
const localPrice = ref(props.priceFilter);
const localStudent = ref(props.studentFilter);

watch(localSearch, (val) => emit('update:searchQuery', val));
watch(localPrice, (val) => emit('update:priceFilter', val));
watch(localStudent, (val) => emit('update:studentFilter', val));
watch(localSort, (val) => emit('update:sortDir', val));

const reset = () => { localSearch.value = ""; localPrice.value = ""; localStudent.value = ""; };
</script>

<template>
  <div class="bg-white p-5 rounded-lg border border-gray-100 shadow-sm mb-6 space-y-5 border-l-4 border-l-indigo-500">
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <h2 class="text-base font-bold text-gray-800 flex items-center gap-2 uppercase tracking-wide">
        <ListFilter class="w-5 h-5 text-indigo-600"/> Bộ lọc tìm kiếm
      </h2>
      <BaseButton variant="ghost" size="sm" @click="reset" class="text-gray-500 hover:text-red-500">
         <X class="w-4 h-4 mr-1"/> Xóa lọc
      </BaseButton>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-12 gap-4">
      <div class="lg:col-span-5">
        <ElInput v-model="localSearch" placeholder="Tìm theo tên hoặc mã gói..." clearable size="large">
          <template #prefix><Search class="h-4 w-4 text-gray-400" /></template>
        </ElInput>
      </div>

      <div class="lg:col-span-3">
        <ElSelect v-model="localPrice" placeholder="Mức giá" filterable clearable class="w-full" size="large">
          <ElOption label="Tất cả mức giá" value="" />
          <ElOption label="Dưới 1 triệu" value="under_1m" />
          <ElOption label="1 triệu - 5 triệu" value="1m_5m" />
          <ElOption label="Trên 5 triệu" value="over_5m" />
        </ElSelect>
      </div>

      <div class="lg:col-span-4">
        <ElSelect v-model="localStudent" placeholder="Quy mô lớp học" filterable clearable class="w-full" size="large">
          <ElOption label="Tất cả quy mô" value="" />
          <ElOption label="Nhóm nhỏ (< 10 HV)" value="small" />
          <ElOption label="Trung bình (10 - 30 HV)" value="medium" />
          <ElOption label="Lớp lớn (> 30 HV)" value="large" />
        </ElSelect>
      </div>
    </div>
  </div>
</template>