<template>
  <div class="animate-in fade-in slide-in-from-bottom-2 duration-300">
    <div class="rounded-2xl bg-white shadow-sm ring-1 ring-slate-200/50">
      <div
        class="flex flex-col sm:flex-row items-center justify-between border-b border-slate-100 p-6"
      >
        <div>
          <h2 class="text-base font-semibold leading-6 text-slate-900">
            Danh sách Nhãn nhu cầu
          </h2>
          <p class="mt-1 text-sm text-slate-500">
            Các nhãn này sẽ hiển thị dưới dạng Dropdown cho Sale chọn khi tạo
            Khách hàng.
          </p>
        </div>
        <button
          @click="openTagModal()"
          class="mt-4 sm:mt-0 inline-flex items-center justify-center rounded-xl bg-indigo-600 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 transition-all active:scale-95"
        >
          <Plus class="-ml-1 mr-2 h-4 w-4" />
          Thêm Nhãn mới
        </button>
      </div>

      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-slate-200">
          <thead class="bg-slate-50/50">
            <tr>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Tên hiển thị
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-left text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Mã Code
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-center text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Màu sắc
              </th>
              <th
                scope="col"
                class="px-6 py-4 text-right text-xs font-semibold text-slate-500 uppercase tracking-wider"
              >
                Thao tác
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-100 bg-white">
            <tr v-if="isTagLoading">
              <td
                colspan="4"
                class="px-6 py-8 text-center text-sm text-slate-500"
              >
                Đang tải dữ liệu...
              </td>
            </tr>
            <tr v-else-if="tagsList.length === 0">
              <td
                colspan="4"
                class="px-6 py-12 text-center text-sm text-slate-500"
              >
                Chưa có nhãn nào được tạo.
              </td>
            </tr>
            <tr
              v-for="tag in tagsList"
              :key="tag.id"
              class="hover:bg-slate-50/50 transition-colors"
            >
              <td class="whitespace-nowrap px-6 py-4">
                <div class="font-medium text-slate-900">{{ tag.name }}</div>
              </td>
              <td class="whitespace-nowrap px-6 py-4">
                <span
                  class="inline-flex items-center rounded-md px-2 py-1 text-xs font-bold ring-1 ring-inset"
                  :style="{
                    color: tag.color,
                    backgroundColor: tag.color + '15',
                    borderColor: tag.color + '30',
                  }"
                >
                  {{ tag.code }}
                </span>
              </td>
              <td class="whitespace-nowrap px-6 py-4 text-center">
                <div
                  class="mx-auto h-5 w-5 rounded-full ring-2 ring-white shadow-sm"
                  :style="{ backgroundColor: tag.color }"
                ></div>
              </td>
              <td
                class="whitespace-nowrap px-6 py-4 text-right text-sm font-medium"
              >
                <button
                  @click="openTagModal(tag)"
                  class="text-indigo-600 hover:text-indigo-900 mx-2 transition-colors"
                >
                  <Edit2 class="h-4 w-4" />
                </button>
                <button
                  @click="deleteTag(tag.id)"
                  class="text-red-500 hover:text-red-700 mx-2 transition-colors"
                >
                  <Trash2 class="h-4 w-4" />
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div
      v-if="isTagModalOpen"
      class="relative z-50"
      aria-labelledby="modal-title"
      role="dialog"
      aria-modal="true"
    >
      <div
        class="fixed inset-0 bg-slate-900/40 backdrop-blur-sm transition-opacity"
        @click="closeTagModal"
      ></div>
      <div class="fixed inset-0 z-10 w-screen overflow-y-auto">
        <div
          class="flex min-h-full items-end justify-center p-4 text-center sm:items-center sm:p-0"
        >
          <div
            class="relative transform overflow-hidden rounded-2xl bg-white text-left shadow-xl transition-all sm:my-8 sm:w-full sm:max-w-md animate-in zoom-in-95 duration-200"
          >
            <div
              class="flex items-center justify-between border-b border-slate-100 px-6 py-4"
            >
              <h3 class="text-lg font-semibold text-slate-900" id="modal-title">
                {{ isEditMode ? "Cập nhật Nhãn" : "Tạo Nhãn mới" }}
              </h3>
              <button
                @click="closeTagModal"
                class="rounded-lg p-1 text-slate-400 hover:bg-slate-100 hover:text-slate-500 transition-colors"
              >
                <X class="h-5 w-5" />
              </button>
            </div>
            <div class="px-6 py-5 space-y-4">
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-1"
                  >Tên hiển thị <span class="text-red-500">*</span></label
                >
                <input
                  v-model="tagForm.name"
                  type="text"
                  placeholder="Ví dụ: Quan tâm Du học"
                  class="block w-full rounded-xl border-slate-200 px-4 py-2.5 text-sm shadow-sm transition-all focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 outline-none border"
                />
              </div>
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-1"
                  >Mã Code (hệ thống) <span class="text-red-500">*</span></label
                >
                <input
                  v-model="tagForm.code"
                  type="text"
                  placeholder="Ví dụ: #DuHoc"
                  class="block w-full rounded-xl border-slate-200 px-4 py-2.5 text-sm shadow-sm transition-all focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 outline-none border"
                />
                <p class="mt-1.5 text-[11px] text-slate-500">
                  Viết liền không dấu, nên bắt đầu bằng dấu #
                </p>
              </div>
              <div>
                <label class="block text-sm font-medium text-slate-700 mb-2"
                  >Màu sắc nhận diện</label
                >
                <div class="flex flex-wrap gap-3">
                  <button
                    v-for="color in presetColors"
                    :key="color"
                    @click="tagForm.color = color"
                    type="button"
                    class="h-8 w-8 rounded-full shadow-sm ring-2 ring-offset-2 transition-all hover:scale-110"
                    :class="
                      tagForm.color === color
                        ? 'ring-slate-400 scale-110'
                        : 'ring-transparent'
                    "
                    :style="{ backgroundColor: color }"
                  ></button>
                  <input
                    type="color"
                    v-model="tagForm.color"
                    class="h-8 w-8 cursor-pointer rounded border-0 p-0"
                    title="Chọn màu tùy ý"
                  />
                </div>
              </div>
            </div>
            <div
              class="bg-slate-50 px-6 py-4 flex items-center justify-end gap-3 border-t border-slate-100"
            >
              <button
                type="button"
                @click="closeTagModal"
                class="rounded-xl px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-200 transition-colors"
              >
                Hủy bỏ
              </button>
              <button
                type="button"
                @click="saveTag"
                class="rounded-xl bg-indigo-600 px-6 py-2.5 text-sm font-semibold text-white shadow-sm hover:bg-indigo-500 active:scale-95 transition-all"
              >
                Lưu Nhãn
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import request from "@/shared/services/request";
import { Plus, Edit2, Trash2, X } from "lucide-vue-next";

const tagsList = ref<any[]>([]);
const isTagLoading = ref(false);
const isTagModalOpen = ref(false);
const isEditMode = ref(false);
const tagForm = ref({ id: null, name: "", code: "", color: "#6366f1" });

const presetColors = [
  "#ef4444",
  "#f59e0b",
  "#10b981",
  "#3b82f6",
  "#6366f1",
  "#8b5cf6",
  "#ec4899",
  "#64748b",
];

const fetchTags = async () => {
  isTagLoading.value = true;
  try {
    const res: any = await request.get("/crm/tags");
    tagsList.value = res.result || res.data || [];
  } catch (error) {
    ElMessage.error("Lỗi tải danh sách Nhãn");
  } finally {
    isTagLoading.value = false;
  }
};

const openTagModal = (row?: any) => {
  if (row) {
    isEditMode.value = true;
    tagForm.value = { ...row };
  } else {
    isEditMode.value = false;
    tagForm.value = { id: null, name: "", code: "#", color: "#6366f1" };
  }
  isTagModalOpen.value = true;
};

const closeTagModal = () => {
  isTagModalOpen.value = false;
};

const saveTag = async () => {
  if (!tagForm.value.name || !tagForm.value.code) {
    return ElMessage.warning("Vui lòng nhập đủ tên và mã Code!");
  }
  try {
    if (isEditMode.value) {
      await request.put(`/crm/tags/${tagForm.value.id}`, tagForm.value);
      ElMessage.success("Cập nhật Tag thành công!");
    } else {
      await request.post("/crm/tags", tagForm.value);
      ElMessage.success("Thêm Tag mới thành công!");
    }
    closeTagModal();
    fetchTags();
  } catch (error: any) {
    ElMessage.error(
      error.response?.data?.message || "Lỗi lưu Tag, mã Code có thể bị trùng!",
    );
  }
};

const deleteTag = async (id: number) => {
  ElMessageBox.confirm(
    "Bạn có chắc chắn muốn xóa nhãn này? Báo cáo cũ sẽ không bị ảnh hưởng.",
    "Xóa Nhãn",
    {
      confirmButtonText: "Xóa ngay",
      cancelButtonText: "Hủy",
      type: "warning",
    },
  )
    .then(async () => {
      try {
        await request.delete(`/crm/tags/${id}`);
        ElMessage.success("Đã xóa Nhãn!");
        fetchTags();
      } catch (error) {
        ElMessage.error("Lỗi khi xóa Nhãn!");
      }
    })
    .catch(() => {});
};

onMounted(() => {
  fetchTags();
});
</script>
