<template>
  <div class="lms-admin-page hide-scrollbar min-h-screen bg-gradient-to-br from-slate-50 via-indigo-50/30 to-sky-50/50 px-4 py-6 sm:px-6 lg:px-8"><div class="mx-auto max-w-[1500px]">
    <div
      class="mb-7 flex flex-col gap-6 rounded-[28px] border border-white/70 bg-white/90 p-6 shadow-xl shadow-indigo-100/60 backdrop-blur sm:flex-row sm:items-center sm:justify-between lg:p-8"
    >
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">
           Quản lý lộ trình đào tạo
        </h1>
        <p class="text-slate-500 text-base mt-1.5 max-w-2xl">
          Thiết kế các chuỗi khóa học bắt buộc theo từng chức danh hoặc giai
          đoạn của nhân viên.
        </p>
      </div>
      <el-button
        type="primary"
        size="large"
        class="!rounded-2xl !h-14 !bg-indigo-600 hover:!bg-indigo-700 !border-none !text-lg !font-bold px-8 hover-lift shadow-md"
        @click="openCreatePathModal"
      >
        Tạo lộ trình
      </el-button>
    </div>

    <div class="mb-7 flex flex-col gap-4 rounded-[24px] border border-white/80 bg-white/95 p-5 shadow-lg shadow-slate-200/60 backdrop-blur lg:flex-row lg:items-center lg:justify-between">
      <div class="flex w-full flex-col gap-3 sm:flex-row sm:items-center lg:max-w-4xl">
        <el-input 
          v-model="searchQuery" 
          placeholder="Tìm kiếm tên lộ trình..." 
          clearable 
          class="w-full sm:flex-1 !rounded-lg" 
        >
          <template #prefix>
            <span class="text-slate-400"><svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg></span>
          </template>
        </el-input>

        <el-select 
          v-model="filterDefault" 
          placeholder="Phân loại áp dụng" 
          clearable 
          class="w-full sm:w-64"
        >
          <el-option label="Tất cả lộ trình" value="" />
          <el-option label="Mặc định cho nhân viên mới" :value="true" />
          <el-option label="Lộ trình theo nhóm/chức danh" :value="false" />
        </el-select>

        <el-select 
          v-model="filterStatus" 
          placeholder="Trạng thái" 
          clearable 
          class="w-full sm:w-48"
        >
          <el-option label="Tất cả trạng thái" value="" />
          <el-option label="Đang hoạt động" value="ACTIVE" />
          <el-option label="Đã lưu trữ" value="ARCHIVED" />
        </el-select>
      </div>
    </div>

    <div
      class="grid grid-cols-1 gap-5 md:grid-cols-2 xl:grid-cols-3"
      v-loading="store.isLoading"
    >
      <div
        v-for="path in paginatedPaths" :key="path.id"
        class="group flex min-h-[260px] flex-col rounded-3xl border p-6 shadow-sm transition-all duration-300"
        :class="path.status === 'ARCHIVED' ? 'bg-gray-50 border-gray-200 opacity-70 grayscale-[20%]' : 'bg-white border-slate-100 hover:-translate-y-1 hover:border-indigo-200 hover:shadow-xl'"
      >
        <div class="flex justify-between items-start mb-4">
          <div class="flex gap-2 flex-wrap">
            <span
              class="px-3 py-1 text-xs font-black rounded-lg uppercase tracking-wider"
              :class="path.status === 'ARCHIVED' ? 'bg-gray-200 text-gray-500' : 'bg-emerald-100 text-emerald-700'"
            >
              {{ path.status === 'ARCHIVED' ? 'ĐÃ LƯU TRỮ' : 'ĐANG HOẠT ĐỘNG' }}
            </span>
            
            <span
              v-if="(path.isDefaultForAffiliate || path.is_default_for_affiliate) && path.status !== 'ARCHIVED'"
              class="px-3 py-1 bg-amber-100 text-amber-700 text-xs font-black rounded-lg uppercase tracking-wider flex items-center gap-1 shadow-sm ring-1 ring-amber-300"
            >
               ONBOARDING MẶC ĐỊNH
            </span>
          </div>
        </div>

        <h3 class="text-xl font-black text-slate-800 mb-2">{{ path.title }}</h3>
        <p class="text-slate-500 text-sm line-clamp-2 mb-6 flex-1">
          {{ path.description || "Chưa có mô tả..." }}
        </p>
        <div class="flex gap-2 w-full mt-auto">
          <template v-if="path.status === 'ARCHIVED'">
            <el-button
              type="success"
              class="w-full !rounded-xl !h-10 !font-bold"
              @click="handleRestorePath(path)"
            >
               Khôi phục lộ trình
            </el-button>
          </template>

          <template v-else>
            <el-button
              type="primary"
              plain
              class="flex-1 !rounded-xl !h-10 !font-bold !border-indigo-200 hover:!bg-indigo-50 hover:!border-indigo-400 !px-0"
              @click="openPathDrawer(path)"
            >
               Gắn khóa học
            </el-button>
            <el-button 
              class="!rounded-xl !h-10 !w-10 !px-0 !border-slate-200 !bg-white !text-slate-600 hover:!border-blue-200 hover:!bg-blue-50 hover:!text-blue-600" 
              @click="openEditPathModal(path)"
            >
              <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 20h9" /><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4 12.5-12.5z" /></svg>
            </el-button>
            <el-button 
              type="danger" 
              plain 
              class="!rounded-xl !h-10 !w-10 !px-0 !border-rose-100 !bg-rose-50 !text-rose-600 hover:!border-rose-200 hover:!bg-rose-100" 
              @click="handleDeletePath(path)"
            >
              <svg class="h-4 w-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18" /><path d="M8 6V4h8v2" /><path d="M19 6l-1 14H6L5 6" /><path d="M10 11v5" /><path d="M14 11v5" /></svg>
            </el-button>
          </template>
        </div>
      </div>
    </div>

    <el-empty
      v-if="!store.isLoading && filteredPaths.length === 0"
      description="Chưa có lộ trình nào. Hãy tạo lộ trình đầu tiên!"
    />

    <div v-if="filteredPaths.length > 0" class="mt-7 rounded-[24px] border border-white/80 bg-white/95 p-4 shadow-lg shadow-slate-200/60 backdrop-blur">
      <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div class="rounded-2xl bg-indigo-50 px-4 py-2 text-sm font-bold text-indigo-700">
          Hiển thị {{ paginatedPaths.length }} / {{ filteredPaths.length }} lộ trình
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[6, 9, 15, 30]" 
          layout=" sizes, prev, pager, next, jumper"
          :total="filteredPaths.length"
        />
      </div>
    </div>

    <el-dialog
      v-model="showPathModal"
      :title="isEditMode ? ' Chỉnh sửa Lộ trình' : ' Tạo lộ trình mới'"
      width="500px"
      class="!rounded-3xl overflow-hidden custom-dialog"
    >
      <div class="space-y-4">
        <div>
          <label class="block text-sm font-black text-slate-700 mb-2"
            >Tên lộ trình</label
          >
          <el-input
            v-model="pathForm.title"
            placeholder="VD: Lộ trình cho nhân viên Mới..."
            size="large"
            class="!rounded-xl"
          />
        </div>
        <div>
          <label class="block text-sm font-black text-slate-700 mb-2"
            >Mô tả chi tiết</label
          >
          <el-input
            v-model="pathForm.description"
            type="textarea"
            :rows="3"
            placeholder="Nhập mục tiêu của lộ trình này..."
            class="!rounded-xl"
          />
        </div>
        <div>
          <label class="block text-sm font-black text-slate-700 mb-2"
            >Thời gian hoàn thành tối đa (Ngày)</label
          >
          <el-input-number
            v-model="pathForm.durationDays"
            :min="0"
            :max="365"
            size="large"
            class="!w-full"
            controls-position="right"
          />
          <p class="text-xs font-medium text-slate-400 mt-1.5">
            * Nhập 0 nếu lộ trình này học bao lâu cũng được.
          </p>
        </div>
        <div v-if="isEditMode"> 
          <label class="block text-sm font-black text-slate-700 mb-2">Cài đặt Mặc định</label>
          <div class="p-4 bg-emerald-50 border border-emerald-100 rounded-xl flex items-center justify-between">
            <div>
              <p class="font-bold text-emerald-800 text-sm">Mặc định cho nhân viên mới</p>
              <p class="text-xs text-emerald-600 mt-1">Tự động gán lộ trình này khi có người mới vào hệ thống.</p>
            </div>
            <el-switch v-model="pathForm.isDefaultForAffiliate" />
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer flex justify-end gap-3 mt-4">
          <el-button
            @click="showPathModal = false"
            class="!rounded-xl !h-12 !px-6"
            >Hủy</el-button
          >
          <el-button
            type="primary"
            @click="handleSavePath"
            :loading="store.isSubmitting"
            class="!rounded-xl !h-12 !bg-indigo-600 !border-none !font-bold px-8 hover-lift"
          >
            {{ isEditMode ? 'Lưu thay đổi' : 'Tạo lộ trình' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-drawer
      v-model="showDrawer"
      :title="` Lộ trình: ${selectedPath?.title}`"
      size="600px"
      class="!p-0 rounded-l-[calc(var(--radius)+10px)]"
    >
      <div class="h-full flex flex-col">
        <div class="p-6 bg-slate-50 border-b border-slate-100">
          <h4 class="font-black text-slate-800 mb-4 flex items-center gap-2">
            <span class="text-indigo-600 text-lg"></span> Thêm khóa học vào Lộ
            trình
          </h4>
          <div class="flex gap-3">
            <el-select
              v-model="selectedCourseIdToAdd"
              placeholder="-- Chọn khóa học --"
              size="large"
              class="flex-1"
              filterable
            >
              <el-option
                v-for="course in availableCourses"
                :key="course.id"
                :label="course.title"
                :value="course.id"
              />
            </el-select>
            <el-button
              type="primary"
              @click="handleAddCourse"
              :loading="store.isSubmitting"
              class="!rounded-xl !h-10 !bg-indigo-600 !border-none !font-bold px-6 hover-lift"
              >Gắn vào</el-button
            >
          </div>
          <el-checkbox
            v-model="isMandatoryAdd"
            class="mt-3 font-bold text-slate-600"
            >Bắt buộc hoàn thành khóa này</el-checkbox
          >
        </div>

        <div
          class="flex-1 overflow-y-auto p-6 bg-slate-100/50"
          v-loading="store.isLoading"
        >
          <h4
            class="font-black text-slate-800 text-sm uppercase tracking-wider mb-4"
          >
            Trình tự học tập
          </h4>
          <div class="space-y-3">
            <div
              v-for="(course, index) in store.currentPathCourses"
              :key="course.id"
              draggable="true" 
              @dragstart="onDragStart($event, index)" 
              @dragover.prevent 
              @dragenter.prevent 
              @drop="onDrop($event, index)"
              @dragend="dragIndex = null"  class="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex items-center justify-between gap-4 group hover:border-indigo-300 transition-colors cursor-move"
              :class="{ 'opacity-40 border-dashed border-2 border-indigo-400': dragIndex === index }"
            >
              <div class="flex items-center gap-4 flex-1 overflow-hidden pointer-events-none">
                <div class="text-slate-300 font-bold text-xl px-1">⋮⋮</div>
                
                <div class="w-10 h-10 rounded-full bg-indigo-600 text-white font-black flex items-center justify-center shrink-0 shadow-md">
                  {{ index + 1 }}
                </div>
                <div class="flex-1 min-w-0">
                  <h5
                    class="font-bold text-slate-800 truncate"
                    :title="course.title"
                  >
                    {{ course.title }}
                  </h5>
                  <span
                    class="text-[10px] px-2 py-0.5 rounded text-white font-bold uppercase mt-1 inline-block"
                    :class="course.isMandatory ? 'bg-rose-500' : 'bg-slate-400'"
                  >
                    {{ course.isMandatory ? "Bắt buộc" : "Tự chọn" }}
                  </span>
                </div>
              </div>

              <div
                class="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity shrink-0"
              >
                <el-button
                  circle
                  size="small"
                  type="danger"
                  plain
                  class="ml-2 hover-lift !border-none"
                  @click="confirmRemoveCourse(course)"
                  title="Xóa khóa học"
                >
                  <Trash2 class="h-4 w-4" /> 
                </el-button>
              </div>
            </div>
          </div>
          <el-empty
            v-if="store.currentPathCourses.length === 0"
            description="Lộ trình này chưa có khóa học nào."
          />
        </div>
      </div>
    </el-drawer>
  </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from "vue";
import { useLmsAdminStore } from "../stores/lms-admin.store";
import { ElMessage, ElMessageBox } from "element-plus";
import { Trash2
} from "lucide-vue-next";

const store = useLmsAdminStore();
const searchQuery = ref("");
const filterDefault = ref<boolean | "">("");
const filterStatus = ref<string>("");
const isEditMode = ref(false);
const editingPathId = ref<number | null>(null);
const showPathModal = ref(false);
const showDrawer = ref(false);
const selectedPath = ref<any>(null);
const currentPage = ref(1);
const pageSize = ref(6);
const dragIndex = ref<number | null>(null);

  const openCreatePathModal = () => {
  isEditMode.value = false;
  editingPathId.value = null;
  pathForm.title = "";
  pathForm.description = "";
  pathForm.durationDays = 0;
  pathForm.isDefaultForAffiliate = false; 
  showPathModal.value = true;
};

// Mở Modal Sửa
const openEditPathModal = (path: any) => {
  isEditMode.value = true;
  editingPathId.value = path.id;
  pathForm.title = path.title;
  pathForm.description = path.description || "";
  pathForm.durationDays = path.durationDays || path.duration_days || 0;
  pathForm.isDefaultForAffiliate = path.isDefaultForAffiliate || path.is_default_for_affiliate || false; 
  showPathModal.value = true;
};

const filteredPaths = computed(() => {
  if (!store.paths) return [];
  
  return store.paths.filter((path: any) => {
    const matchSearch = path.title.toLowerCase().includes(searchQuery.value.toLowerCase()) || 
      (path.description && path.description.toLowerCase().includes(searchQuery.value.toLowerCase()));
                        
    const isDefault = path.isDefaultForAffiliate || path.is_default_for_affiliate || false;
    const matchStatus = filterStatus.value === "" || path.status === filterStatus.value;
    const matchDefault = filterDefault.value === "" || isDefault === filterDefault.value;

    return matchSearch && matchDefault && matchStatus;
  });
});

const paginatedPaths = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredPaths.value.slice(start, end);
});

watch([searchQuery, filterDefault, filterStatus], () => {
  currentPage.value = 1;
});

const handleSavePath = async () => {
  const title = pathForm.title.trim();
  const desc = pathForm.description ? pathForm.description.trim() : "";

  // 1. Validate độ dài
  if (!title || title.length < 5 || title.length > 150) {
    ElMessage.warning("Tên lộ trình phải từ 5 đến 150 ký tự!");
    return;
  }
  
  //  2. VALIDATE MỚI: CẤM NHẬP SỐ (0-9)
  if (/\d/.test(title)) {
    ElMessage.warning("Tên lộ trình KHÔNG được chứa chữ số!");
    return;
  }

  // 3. Vẫn bắt buộc phải có chữ cái (để tránh nhập toàn dấu chấm, phẩy !@#)
  if (!/[\p{L}]/u.test(title)) {
    ElMessage.warning("Tên lộ trình phải chứa chữ cái hợp lệ!");
    return;
  }

  // 4. Validate độ dài mô tả
  if (desc && desc.length > 500) {
    ElMessage.warning("Mô tả không được vượt quá 500 ký tự!");
    return;
  }
  if (desc) {
    if (desc.length < 3) {
      ElMessage.warning("Mô tả phải có ít nhất 3 ký tự!");
      return;
    }
    if (desc.length > 500) {
      ElMessage.warning("Mô tả không được vượt quá 500 ký tự!");
      return;
    }
  }
  if (isEditMode.value && pathForm.isDefaultForAffiliate) {
    
    if (!store.currentPathCourses || store.currentPathCourses.length === 0) {
      ElMessage.warning("Lộ trình đang rỗng! Bạn phải gắn ít nhất 1 khóa học vào trước khi cài làm Mặc định.");
      return;
    }
    const hasExistingDefault = store.paths.some((p: any) => 
      p.isDefaultForAffiliate === true && p.id !== editingPathId.value
    );
    if (hasExistingDefault) {
      ElMessage.warning("Đã có một lộ trình khác đang được cài làm mặc định. Vui lòng tắt nó trước!");
      return;
    }
  }
  // 5. Check trùng lặp tên lộ trình
  const isDuplicate = store.paths.some((p: any) => 
    p.title.trim().toLowerCase() === title.toLowerCase() && 
    p.id !== editingPathId.value
  );
  
  if (isDuplicate) {
    ElMessage.warning("Tên lộ trình này đã tồn tại! Vui lòng chọn tên khác.");
    return;
  }

  const payload = { ...pathForm, title, description: desc, isDefaultForAffiliate: pathForm.isDefaultForAffiliate};

  // Xử lý gọi API Sửa hoặc Tạo
  if (isEditMode.value && editingPathId.value) {
    const success = await store.updatePath(editingPathId.value, payload);
    if (success) {
      ElMessage.success("Đã cập nhật lộ trình!");
      showPathModal.value = false;
    }
  } else {
    const success = await store.createPath(payload);
    if (success) {
      ElMessage.success("Đã tạo lộ trình mới!");
      showPathModal.value = false;
    }
  }
};

const handleDeletePath = (path: any) => {
  ElMessageBox.confirm(
    `Lộ trình "${path.title}" sẽ bị xóa. Nếu lộ trình này đã có nhân viên theo học, hệ thống sẽ tự động đưa vào trạng thái LƯU TRỮ để bảo vệ dữ liệu. Bạn chắc chắn muốn tiếp tục?`,
    "Xác nhận Xóa / Lưu trữ",
    { type: "warning", confirmButtonText: "Đồng ý", cancelButtonText: "Hủy" }
  ).then(async () => {
    
    // 1. Gọi API Xóa xuống Backend
    await store.deletePath(path.id);
    
    ElMessage.success("Thao tác thành công!");
    
    // 2. 🔥 DÒNG QUAN TRỌNG NHẤT: Bắt Frontend tải lại danh sách mới ngay lập tức
    await store.fetchPaths(); 
    
  }).catch(() => {});
};

//  ĐÃ SỬA: Khai báo thêm durationDays
const pathForm = reactive({
  title: "",
  description: "",
  durationDays: 0,
  isDefaultForAffiliate: false
});

const selectedCourseIdToAdd = ref<number | null>(null);
const isMandatoryAdd = ref(true);

onMounted(() => {
  store.fetchPaths();
  store.fetchCourses();
});

const availableCourses = computed(() => {
  if (!store.courses) return [];
  const currentCourseIds = store.currentPathCourses.map((c: any) => c.id);
    return store.courses.filter((c: any) => !currentCourseIds.includes(c.id));
});

const handleRestorePath = (path: any) => {
  ElMessageBox.confirm(
    `Bạn có chắc chắn muốn khôi phục lộ trình "${path.title}"? Lộ trình này sẽ trạng thái HOẠT ĐỘNG và có thể gán cho nhân sự mới.`,
    "Xác nhận Khôi phục",
    { 
      confirmButtonText: "Đồng ý khôi phục", 
      cancelButtonText: "Hủy", 
      type: "success",
      confirmButtonClass: "!bg-emerald-500 hover:!bg-emerald-600 !border-none font-bold"
    }
  ).then(async () => {
    const success = await store.restorePath(path.id);
    if (success) {
      store.fetchPaths(); 
    }
  }).catch(() => {});
};

const openPathDrawer = async (path: any) => {
  selectedPath.value = path;
  selectedCourseIdToAdd.value = null;
  showDrawer.value = true;
  await store.fetchCoursesByPath(path.id);
};

const handleAddCourse = async () => {
  if (!selectedCourseIdToAdd.value) {
    ElMessage.warning("Vui lòng chọn một khóa học!");
    return;
  }

  const isExist = store.currentPathCourses.some(
    (c: any) => c.id === selectedCourseIdToAdd.value,
  );
  if (isExist) {
    ElMessage.warning("Khóa học này đã có trong lộ trình!");
    return;
  }

  const success = await store.addCourseToPath(selectedPath.value.id, {
    courseId: selectedCourseIdToAdd.value,
    isMandatory: isMandatoryAdd.value,
  });

  if (success) {
    selectedCourseIdToAdd.value = null;
    await store.fetchCoursesByPath(selectedPath.value.id);
  }
};

const confirmRemoveCourse = (course: any) => {
  ElMessageBox.confirm(
    `Lưu ý: Nếu bạn xóa khóa "${course.title}", % tiến độ của các nhân viên đang theo học lộ trình này sẽ tự động thay đổi. Bạn chắc chắn muốn xóa?`,
    "Xác nhận gỡ khóa học",
    {
      confirmButtonText: "Đồng ý xóa",
      cancelButtonText: "Hủy",
      type: "error",
      confirmButtonClass:
        "!bg-red-500 hover:!bg-red-600 !border-none font-bold",
    },
  )
    .then(async () => {
      const success = await store.removeCourseFromPath(
        selectedPath.value.id,
        course.id,
      );
      if (success) {
        ElMessage.success("Đã xóa khóa học khỏi lộ trình");
      }
    })
    .catch(() => {});
};


const onDragStart = (e: DragEvent, index: number) => {
  dragIndex.value = index;
  e.dataTransfer?.setData("text/plain", index.toString());
};

const onDrop = async (e: DragEvent, dropIndex: number) => {
  if (dragIndex.value === null || dragIndex.value === dropIndex) {
    dragIndex.value = null;
    return;
  }
  
  const courses = [...store.currentPathCourses];
  const draggedItem = courses.splice(dragIndex.value, 1)[0];
  
  if (draggedItem) {
    courses.splice(dropIndex, 0, draggedItem);
    store.currentPathCourses = courses; // UI cập nhật tức thì

    // 🌟 RESET NGAY LẬP TỨC Ở ĐÂY ĐỂ XÓA MỜ TRƯỚC KHI GỌI BACKEND
    dragIndex.value = null; 

    // Lấy ra mảng ID theo thứ tự mới
    const courseIds = courses.map((c: any) => c.id);
    
    // Gửi mảng ID xuống Backend lưu lại (Chạy ngầm)
    await store.reorderCoursesInPath(selectedPath.value.id, courseIds);
  }
};
</script>
<style scoped>
.lms-admin-page {
  color: #0f172a;
}
.lms-field-label {
  margin-bottom: 8px;
  display: block;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #64748b;
}
.lms-admin-page :deep(.el-input__wrapper),
.lms-admin-page :deep(.el-select__wrapper),
.lms-admin-page :deep(.el-input-number .el-input__wrapper),
.lms-admin-page :deep(.el-textarea__inner),
.custom-dialog :deep(.el-input__wrapper),
.custom-dialog :deep(.el-select__wrapper),
.custom-quiz-dialog :deep(.el-input__wrapper),
.custom-quiz-dialog :deep(.el-select__wrapper) {
  min-height: 44px;
  border-radius: 14px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}
.lms-admin-page :deep(.el-input__wrapper:hover),
.lms-admin-page :deep(.el-select__wrapper:hover),
.lms-admin-page :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #a5b4fc inset;
}
.lms-admin-page :deep(.el-table__inner-wrapper::before) {
  display: none;
}
.lms-admin-page :deep(.el-table__header th) {
  background: #f8fafc !important;
  color: #64748b;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}
.lms-admin-page :deep(.el-table__row:hover > td) {
  background: #f8fafc !important;
}
.custom-dialog :deep(.el-dialog),
.custom-quiz-dialog :deep(.el-dialog) {
  overflow: hidden;
  border-radius: 28px;
}
.custom-dialog :deep(.el-dialog__header),
.custom-quiz-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 22px 28px;
  border-bottom: 1px solid #e2e8f0;
  background: linear-gradient(135deg, #ffffff 0%, #eef2ff 100%);
}
.custom-dialog :deep(.el-dialog__title),
.custom-quiz-dialog :deep(.el-dialog__title) {
  font-weight: 900;
  color: #0f172a;
}
.lesson-drawer :deep(.el-drawer__header),
.path-drawer :deep(.el-drawer__header) {
  margin-bottom: 0;
  padding: 22px 24px;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 900;
  color: #0f172a;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  border-radius: 999px;
  background: #cbd5e1;
}
</style>
