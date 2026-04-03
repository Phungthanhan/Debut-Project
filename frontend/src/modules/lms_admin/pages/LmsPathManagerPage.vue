<template>
  <div class="p-6 max-w-7xl mx-auto hide-scrollbar">
    <div
      class="flex flex-col sm:flex-row sm:justify-between sm:items-center gap-4 mb-8 bg-white p-6 rounded-3xl border border-slate-100 shadow-sm"
    >
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">
          🗺️ Quản lý Lộ trình Học tập
        </h1>
        <p class="text-slate-500 text-base mt-1.5 max-w-2xl">
          Thiết kế các chuỗi khóa học bắt buộc theo từng chức danh hoặc giai
          đoạn của CTV.
        </p>
      </div>
      <el-button
        type="primary"
        size="large"
        class="!rounded-2xl !h-14 !bg-indigo-600 hover:!bg-indigo-700 !border-none !text-lg !font-bold px-8 hover-lift shadow-md"
        @click="showPathModal = true"
      >
        <span class="mr-3">➕</span> Tạo Lộ trình
      </el-button>
    </div>

    <div
      class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6"
      v-loading="store.isLoading"
    >
      <div
        v-for="path in store.paths"
        :key="path.id"
        class="bg-white rounded-3xl p-6 border-2 border-slate-100 hover:border-indigo-300 transition-all duration-300 shadow-sm hover:shadow-xl group flex flex-col"
      >
        <div class="flex justify-between items-start mb-4">
          <span
            class="px-3 py-1 bg-emerald-100 text-emerald-700 text-xs font-black rounded-lg uppercase tracking-wider"
          >
            {{ path.status }}
          </span>
        </div>

        <h3 class="text-xl font-black text-slate-800 mb-2">{{ path.title }}</h3>
        <p class="text-slate-500 text-sm line-clamp-2 mb-6 flex-1">
          {{ path.description || "Chưa có mô tả..." }}
        </p>

        <el-button
          type="primary"
          plain
          class="w-full !rounded-xl !h-12 !font-bold !border-indigo-200 hover:!bg-indigo-50 hover:!border-indigo-400"
          @click="openPathDrawer(path)"
        >
          📚 Quản lý & Gắn khóa học
        </el-button>
      </div>
    </div>

    <el-empty
      v-if="!store.isLoading && store.paths.length === 0"
      description="Chưa có lộ trình nào. Hãy tạo lộ trình đầu tiên!"
    />

    <el-dialog
      v-model="showPathModal"
      title="Tạo Lộ trình mới"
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
            placeholder="VD: Lộ trình cho CTV Mới..."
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
            @click="handleCreatePath"
            :loading="store.isSubmitting"
            class="!rounded-xl !h-12 !bg-indigo-600 !border-none !font-bold px-8 hover-lift"
          >
            Tạo Lộ trình
          </el-button>
        </span>
      </template>
    </el-dialog>

    <el-drawer
      v-model="showDrawer"
      :title="`🗺️ Lộ trình: ${selectedPath?.title}`"
      size="600px"
      class="!p-0 rounded-l-[calc(var(--radius)+10px)]"
    >
      <div class="h-full flex flex-col">
        <div class="p-6 bg-slate-50 border-b border-slate-100">
          <h4 class="font-black text-slate-800 mb-4 flex items-center gap-2">
            <span class="text-indigo-600 text-lg">➕</span> Thêm khóa học vào Lộ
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
                v-for="course in store.courses"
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
              class="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex items-center justify-between gap-4 group hover:border-indigo-300 transition-colors"
            >
              <div class="flex items-center gap-4 flex-1 overflow-hidden">
                <div
                  class="w-10 h-10 rounded-full bg-indigo-600 text-white font-black flex items-center justify-center shrink-0 shadow-md"
                >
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
                  class="!bg-slate-50 hover:!bg-slate-200 !border-none !text-lg"
                  :disabled="index === 0"
                  @click="handleSwap(course.id, 'UP')"
                  title="Đẩy lên"
                  >⬆️</el-button
                >
                <el-button
                  circle
                  size="small"
                  class="!bg-slate-50 hover:!bg-slate-200 !border-none !text-lg"
                  :disabled="index === store.currentPathCourses.length - 1"
                  @click="handleSwap(course.id, 'DOWN')"
                  title="Kéo xuống"
                  >⬇️</el-button
                >
                <el-button
                  circle
                  size="small"
                  type="danger"
                  plain
                  class="ml-2 hover-lift !border-none"
                  @click="confirmRemoveCourse(course)"
                  title="Xóa khóa học"
                  >🗑️</el-button
                >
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
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { useLmsAdminStore } from "../stores/lms-admin.store";
import { ElMessage, ElMessageBox } from "element-plus";

const store = useLmsAdminStore();

const showPathModal = ref(false);
const showDrawer = ref(false);
const selectedPath = ref<any>(null);

// 🔥 ĐÃ SỬA: Khai báo thêm durationDays
const pathForm = reactive({
  title: "",
  description: "",
  durationDays: 0,
});

const selectedCourseIdToAdd = ref<number | null>(null);
const isMandatoryAdd = ref(true);

onMounted(() => {
  store.fetchPaths();
  store.fetchCourses();
});

const handleCreatePath = async () => {
  if (!pathForm.title) {
    ElMessage.warning("Vui lòng nhập tên lộ trình!");
    return;
  }
  const success = await store.createPath({ ...pathForm });
  if (success) {
    showPathModal.value = false;
    pathForm.title = "";
    pathForm.description = "";
    pathForm.durationDays = 0; // Reset lại form
  }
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

const handleSwap = async (courseId: number, direction: "UP" | "DOWN") => {
  await store.swapCourseOrderInPath(selectedPath.value.id, courseId, direction);
};

const confirmRemoveCourse = (course: any) => {
  ElMessageBox.confirm(
    `Lưu ý: Nếu bạn xóa khóa "${course.title}", % tiến độ của các CTV đang theo học lộ trình này sẽ tự động thay đổi. Bạn chắc chắn muốn xóa?`,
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
</script>

<style scoped>
:deep(.custom-dialog .el-dialog__header) {
  margin-bottom: 0;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}
:deep(.custom-dialog .el-dialog__title) {
  font-weight: 900;
  color: #1e293b;
}
</style>
