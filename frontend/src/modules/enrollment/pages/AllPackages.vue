// frontend/src/modules/enrollment/pages/AllPackages.vue
<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRouter, useRoute } from "vue-router";
import { useEnrollmentStore } from "../store";
import CompanyHeader from "../components/CompanyHeader.vue";
import ServiceCard from "../components/ServiceCard.vue";
import {
  Search,
  Filter,
  Loader2,
  ArrowLeft,
  BookOpen,
  X,
  CheckSquare,
  Check,
} from "lucide-vue-next";

const store = useEnrollmentStore();
const router = useRouter();
const route = useRoute();

// --- ĐỊNH NGHĨA CÁC LOẠI KHÓA HỌC (Dựa trên Enum classTypeCode) ---
const AVAILABLE_TYPES = [
  { code: "CLASS", label: "Lớp học Chuyên sâu" },
  { code: "WORKSHOP", label: "Workshop / Talkshow" },
  { code: "GROUP_COACHING", label: "Coaching Nhóm" },
];

// --- STATE ---
const searchQuery = ref("");
const selectedTypes = ref<string[]>([]);
const isMobileFilterOpen = ref(false);

// --- INIT DATA ---
onMounted(() => {
  store.fetchPackages();

  const filterQuery = route.query.filter as string;
  if (filterQuery) {
    const q = filterQuery.toUpperCase();
    if (q === "ALL") {
      selectedTypes.value = AVAILABLE_TYPES.map((t) => t.code);
    } else if (AVAILABLE_TYPES.some((t) => t.code === q)) {
      selectedTypes.value = [q];
    }
  } else {
    // Mặc định check tất cả
    selectedTypes.value = AVAILABLE_TYPES.map((t) => t.code);
  }
});

// 🔥 HÀM CHUẨN HÓA DATA
const getNormalizedType = (pkg: any) => {
  if (pkg.classTypeCode) return pkg.classTypeCode.toUpperCase();
  return "UNKNOWN";
};

// 🔥 HÀM LỌC VÀ SORT CHÍNH
const filteredPackages = computed(() => {
  // 1. Loại bỏ Data rác & Coaching 1-1
  let result = store.packages.filter(
    (pkg) =>
      pkg.id &&
      pkg.name &&
      pkg.name.trim() !== "" &&
      pkg.name.toLowerCase() !== "test" &&
      getNormalizedType(pkg) !== "UNKNOWN" &&
      getNormalizedType(pkg) !== "COACHING_1_1",
  );

  // 2. Lọc theo Text Tìm kiếm
  if (searchQuery.value.trim()) {
    const q = searchQuery.value.toLowerCase().trim();
    result = result.filter(
      (pkg) =>
        pkg.name.toLowerCase().includes(q) ||
        (pkg.description && pkg.description.toLowerCase().includes(q)),
    );
  }

  // 3. Lọc theo Loại (Checkboxes)
  if (selectedTypes.value.length === 0) {
    return [];
  }
  result = result.filter((pkg) =>
    selectedTypes.value.includes(getNormalizedType(pkg)),
  );

  // 4. 🔥 SORT: ĐẨY WORKSHOP LÊN ĐẦU TIÊN
  result.sort((a, b) => {
    const typeA = getNormalizedType(a);
    const typeB = getNormalizedType(b);

    if (typeA === "WORKSHOP" && typeB !== "WORKSHOP") return -1;
    if (typeA !== "WORKSHOP" && typeB === "WORKSHOP") return 1;
    return (b.id || 0) - (a.id || 0);
  });

  return result;
});

// --- ACTIONS BỘ LỌC (Master Checkbox) ---
const isAllSelected = computed(
  () => selectedTypes.value.length === AVAILABLE_TYPES.length,
);

const toggleAll = () => {
  if (isAllSelected.value) {
    selectedTypes.value = []; // Đang chọn tất cả -> Bấm vào thì Xóa hết
  } else {
    selectedTypes.value = AVAILABLE_TYPES.map((t) => t.code); // Chưa chọn đủ -> Bấm vào thì Chọn tất cả
  }
};

const toggleType = (code: string) => {
  const index = selectedTypes.value.indexOf(code);
  if (index === -1) {
    selectedTypes.value.push(code);
  } else {
    selectedTypes.value.splice(index, 1);
  }
};

const resetAllFilters = () => {
  searchQuery.value = "";
  selectedTypes.value = AVAILABLE_TYPES.map((t) => t.code);
};

// --- ĐIỀU HƯỚNG ---
const goToDetail = (pkg: any) => {
  const type = getNormalizedType(pkg);
  if (type === "WORKSHOP") {
    router.push({ name: "WorkshopDetail", params: { id: pkg.id } });
  } else {
    router.push({ name: "PackageDetail", params: { id: pkg.id } });
  }
};
</script>

<template>
  <div class="min-h-screen bg-[#F6F8FA] font-sans pb-20">
    <CompanyHeader />

    <div class="container mx-auto px-4 lg:px-8 mt-8">
      <div class="mb-8">
        <button
          @click="router.push({ name: 'EnrollmentPackages' })"
          class="flex items-center gap-2 text-gray-500 hover:text-blue-600 font-bold text-sm mb-4 transition-colors w-fit"
        >
          <ArrowLeft class="w-4 h-4" /> Quay lại trang chủ
        </button>
        <h1 class="text-3xl font-extrabold text-gray-900 tracking-tight">
          Khám phá Lộ trình
        </h1>
        <p class="text-gray-500 mt-1 font-medium">
          Tìm kiếm và lựa chọn khóa học phù hợp nhất với mục tiêu của bạn.
        </p>
      </div>

      <button
        @click="isMobileFilterOpen = !isMobileFilterOpen"
        class="lg:hidden w-full mb-6 bg-white border border-gray-200 rounded-xl py-3 px-4 flex justify-between items-center font-bold text-gray-700 shadow-sm"
      >
        <div class="flex items-center gap-2">
          <Filter class="w-4 h-4 text-blue-600" /> Bộ lọc
        </div>
        <span
          class="bg-blue-100 text-blue-600 px-2 py-0.5 rounded-md text-xs"
          >{{ selectedTypes.length }}</span
        >
      </button>

      <div class="flex flex-col lg:flex-row gap-8 items-start">
        <div
          class="w-full lg:w-72 shrink-0 space-y-6"
          :class="{ 'hidden lg:block': !isMobileFilterOpen }"
        >
          <div
            class="bg-white rounded-[1.5rem] border border-gray-200/80 shadow-sm p-4"
          >
            <div class="relative">
              <Search
                class="absolute left-3 top-1/2 -translate-y-1/2 w-5 h-5 text-gray-400"
              />
              <input
                v-model="searchQuery"
                type="text"
                placeholder="Tìm khóa học, kỹ năng..."
                class="w-full pl-10 pr-10 py-3 rounded-xl border border-gray-200 bg-gray-50 focus:bg-white focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none text-sm transition-all font-medium"
              />
              <button
                v-if="searchQuery"
                @click="searchQuery = ''"
                class="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 bg-gray-100 p-1 rounded-full"
              >
                <X class="w-3.5 h-3.5" />
              </button>
            </div>
          </div>

          <div
            class="bg-white rounded-[1.5rem] border border-gray-200/80 shadow-sm p-5"
          >
            <div
              class="flex justify-between items-center mb-4 border-b border-gray-100 pb-4"
            >
              <h3 class="font-bold text-gray-900 flex items-center gap-2">
                <CheckSquare class="w-4 h-4 text-blue-600" /> Loại dịch vụ
              </h3>
            </div>

            <div class="space-y-1">
              <div
                @click="toggleAll"
                class="flex items-center gap-3 p-3 rounded-xl cursor-pointer transition-colors group hover:bg-gray-50 mb-2"
                :class="isAllSelected ? 'bg-blue-50/30' : ''"
              >
                <div
                  class="w-5 h-5 rounded-[6px] border flex items-center justify-center transition-all shadow-sm shrink-0"
                  :class="
                    isAllSelected
                      ? 'bg-blue-600 border-blue-600 text-white'
                      : 'bg-white border-gray-300 group-hover:border-blue-400'
                  "
                >
                  <Check
                    v-if="isAllSelected"
                    class="w-3.5 h-3.5"
                    stroke-width="3"
                  />
                </div>
                <span
                  class="font-bold text-sm transition-colors"
                  :class="isAllSelected ? 'text-blue-700' : 'text-gray-700'"
                >
                  Tất cả lộ trình
                </span>
              </div>

              <div
                v-for="type in AVAILABLE_TYPES"
                :key="type.code"
                @click="toggleType(type.code)"
                class="flex items-center gap-3 p-3 rounded-xl cursor-pointer transition-colors group hover:bg-gray-50 ml-2"
              >
                <div
                  class="w-5 h-5 rounded-[6px] border flex items-center justify-center transition-all shadow-sm shrink-0"
                  :class="
                    selectedTypes.includes(type.code)
                      ? 'bg-blue-600 border-blue-600 text-white'
                      : 'bg-white border-gray-300 group-hover:border-blue-400'
                  "
                >
                  <Check
                    v-if="selectedTypes.includes(type.code)"
                    class="w-3.5 h-3.5"
                    stroke-width="3"
                  />
                </div>
                <span
                  class="font-medium text-sm transition-colors"
                  :class="
                    selectedTypes.includes(type.code)
                      ? 'text-gray-900 font-bold'
                      : 'text-gray-600'
                  "
                >
                  {{ type.label }}
                </span>
              </div>
            </div>
          </div>
        </div>

        <div class="flex-1 w-full">
          <div
            class="mb-6 flex justify-between items-center bg-white p-4 rounded-[1.2rem] border border-gray-200/80 shadow-sm"
          >
            <div
              class="text-sm font-bold text-gray-500 flex items-center gap-2"
            >
              <span class="w-2 h-2 rounded-full bg-emerald-500"></span>
              Tìm thấy
              <span class="text-blue-600 text-lg mx-1">{{
                filteredPackages.length
              }}</span>
              kết quả
            </div>
          </div>

          <div
            v-if="store.isLoading"
            class="flex flex-col items-center justify-center py-32 bg-white rounded-[2rem] border border-gray-100 shadow-sm"
          >
            <Loader2 class="w-10 h-10 animate-spin text-blue-600 mb-4" />
            <p class="text-gray-500 font-bold">Đang tải danh sách...</p>
          </div>

          <div
            v-else-if="filteredPackages.length === 0"
            class="text-center py-32 bg-white rounded-[2rem] border border-dashed border-gray-300 shadow-sm"
          >
            <div
              class="w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-6 shadow-inner"
            >
              <BookOpen class="w-8 h-8 text-gray-400" />
            </div>
            <h3 class="text-xl font-bold text-gray-900 mb-2">
              Không tìm thấy Lộ trình
            </h3>
            <p class="text-gray-500 font-medium max-w-sm mx-auto">
              Không có khóa học nào khớp với bộ lọc hiện tại của bạn.
            </p>
            <button
              @click="resetAllFilters"
              class="mt-6 px-6 py-2.5 bg-blue-50 text-blue-600 font-bold rounded-xl hover:bg-blue-100 transition-colors"
            >
              Hiển thị tất cả
            </button>
          </div>

          <div
            v-else
            class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-2 xl:grid-cols-3 gap-6 lg:gap-8"
          >
            <ServiceCard
              v-for="pkg in filteredPackages"
              :key="pkg.id"
              :pkg="pkg"
              variant="course"
              @click-detail="goToDetail(pkg)"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
