<template>
  <div class="page min-h-screen bg-slate-50 p-4 md:p-8 font-sans">
    <div
      class="mx-auto max-w-7xl bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden"
    >
      <div
        class="p-6 md:p-8 border-b border-slate-100 flex flex-col md:flex-row md:items-center justify-between gap-4"
      >
        <div class="flex items-center gap-4">
          <div
            class="flex items-center justify-center w-12 h-12 bg-indigo-50 text-indigo-600 rounded-xl"
          >
            <el-icon :size="24"><List /></el-icon>
          </div>
          <div>
            <h2 class="text-2xl font-bold text-slate-800 tracking-tight">
              Kho câu hỏi Holland
            </h2>
            <p class="text-slate-500 text-sm mt-1">
              Quản lý thư viện câu hỏi trắc nghiệm cho 6 nhóm tính cách
              (RIASEC).
            </p>
          </div>
        </div>
        <el-button
          v-permission="'HOLLAND_QUESTION_MANAGE'"
          type="primary"
          size="large"
          class="!rounded-lg shadow-blue-500/30 shadow-md hover:shadow-lg transition-shadow"
          :icon="Plus"
          @click="openModal()"
        >
          Thêm Câu Hỏi
        </el-button>
      </div>

      <div class="p-6 md:p-8">
        <div
          class="bg-slate-50 border border-slate-200 rounded-xl p-4 mb-6 grid grid-cols-1 md:grid-cols-12 gap-4 items-center"
        >
          <div class="md:col-span-5">
            <el-input
              v-model="searchKeyword"
              placeholder="Tìm kiếm nội dung câu hỏi..."
              clearable
              class="w-full"
              @input="handleFilterChange"
            >
              <template #prefix
                ><el-icon><Search /></el-icon
              ></template>
            </el-input>
          </div>

          <div class="md:col-span-4">
            <el-select
              v-model="filterCategory"
              placeholder="Lọc theo nhóm RIASEC"
              clearable
              class="w-full"
              @change="handleFilterChange"
            >
              <template #prefix
                ><el-icon><Filter /></el-icon
              ></template>
              <el-option label="Tất cả các nhóm" value="" />
              <el-option
                v-for="(label, key) in RIASEC_MAP"
                :key="key"
                :label="`${key} - ${label}`"
                :value="key"
              />
            </el-select>
          </div>

          <div class="md:col-span-3">
            <el-select
              v-model="filterStatus"
              placeholder="Trạng thái"
              clearable
              class="w-full"
              @change="handleFilterChange"
            >
              <template #prefix
                ><el-icon><Filter /></el-icon
              ></template>
              <el-option label="Tất cả trạng thái" value="" />
              <el-option label="Đang sử dụng" :value="true" />
              <el-option label="Đang tắt" :value="false" />
            </el-select>
          </div>
        </div>

        <el-table
          :data="paginatedQuestions"
          v-loading="loading"
          style="width: 100%"
          :header-cell-style="{
            background: '#f8fafc',
            color: '#64748b',
            fontWeight: '600',
          }"
          class="rounded-lg overflow-hidden border border-slate-100"
        >
          <el-table-column label="STT" width="70" align="center">
            <template #default="{ $index }">
              <span class="font-mono text-sm text-slate-400 font-semibold">
                {{ (currentPage - 1) * pageSize + $index + 1 }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Nội dung câu hỏi" min-width="400">
            <template #default="{ row }">
              <div class="py-2">
                <span class="font-medium text-slate-800">{{
                  row.content
                }}</span>
                <div class="text-xs text-slate-400 font-mono mt-1">
                  ID: {{ row.id }}
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Nhóm RIASEC" width="180" align="center">
            <template #default="{ row }">
              <div class="flex flex-col items-center justify-center gap-1.5">
                <el-tag
                  :type="getRiasecColor(row.riasecCategory)"
                  effect="dark"
                  class="font-bold tracking-wider shadow-sm !rounded-md w-10 text-center !border-0"
                >
                  {{ row.riasecCategory }}
                </el-tag>
                <span class="text-xs text-slate-500 font-medium">
                  {{ RIASEC_MAP[row.riasecCategory] }}
                </span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="140" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.isActive"
                inline-prompt
                active-text="Bật"
                inactive-text="Tắt"
                :disabled="!authStore.hasPermission('HOLLAND_QUESTION_MANAGE')"
                style="
                  --el-switch-on-color: #10b981;
                  --el-switch-off-color: #94a3b8;
                "
                @change="toggleStatus(row)"
              />
            </template>
          </el-table-column>

          <el-table-column
            label="Thao tác"
            width="120"
            align="right"
            fixed="right"
          >
            <template #default="{ row }">
              <el-button
                v-permission="'HOLLAND_QUESTION_MANAGE'"
                type="primary"
                plain
                size="small"
                class="!rounded-lg !px-3 shadow-sm hover:shadow transition-all"
                :icon="Edit"
                @click="openModal(row)"
              >
                Sửa
              </el-button>
            </template>
          </el-table-column>

          <template #empty>
            <div class="py-12">
              <el-empty description="Không tìm thấy câu hỏi nào phù hợp" />
            </div>
          </template>
        </el-table>

        <div
          class="flex flex-col md:flex-row justify-between items-center mt-6 pt-4 border-t border-slate-100 gap-4"
        >
          <span class="text-sm text-slate-500">
            Hiển thị
            <strong class="text-slate-800">{{
              filteredQuestions.length
            }}</strong>
            câu hỏi
          </span>
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="filteredQuestions.length"
            :page-sizes="[10, 20, 50, 100]"
            layout="sizes, prev, pager, next"
            background
            class="justify-end"
          />
        </div>
      </div>

      <el-dialog
        v-model="dialogVisible"
        :title="isEditMode ? 'Cập nhật câu hỏi' : 'Thêm câu hỏi mới'"
        width="500px"
        class="!rounded-xl overflow-hidden"
        destroy-on-close
      >
        <div class="pt-2">
          <el-form
            ref="formRef"
            :model="formData"
            :rules="rules"
            label-position="top"
          >
            <el-form-item
              label="Nội dung câu hỏi"
              prop="content"
              class="font-medium"
            >
              <el-input
                v-model="formData.content"
                type="textarea"
                :rows="4"
                maxlength="500"
                show-word-limit
                class="!rounded-lg"
                placeholder="Ví dụ: Tôi thích làm việc với máy móc..."
                @input="handleContentInput"
              />
            </el-form-item>

            <el-form-item
              label="Thuộc nhóm tính cách (RIASEC)"
              prop="riasecCategory"
              class="font-medium"
            >
              <el-select
                v-model="formData.riasecCategory"
                placeholder="Chọn nhóm tính cách"
                class="w-full"
                size="large"
              >
                <el-option
                  v-for="(label, key) in RIASEC_MAP"
                  :key="key"
                  :label="`${key} - ${label}`"
                  :value="key"
                />
              </el-select>
            </el-form-item>

            <el-form-item
              v-if="isEditMode"
              label="Trạng thái"
              class="font-medium mb-0"
            >
              <div
                class="flex items-center gap-3 bg-slate-50 px-4 py-2 rounded-lg border border-slate-100 w-full"
              >
                <el-switch
                  v-model="formData.isActive"
                  style="--el-switch-on-color: #10b981"
                />
                <span
                  class="text-sm"
                  :class="
                    formData.isActive
                      ? 'text-green-600 font-medium'
                      : 'text-slate-500'
                  "
                >
                  {{ formData.isActive ? "Đang sử dụng" : "Đang tắt" }}
                </span>
              </div>
            </el-form-item>
          </el-form>
        </div>

        <template #footer>
          <div class="flex justify-end gap-3 pt-2">
            <el-button class="!rounded-lg" @click="dialogVisible = false"
              >Hủy bỏ</el-button
            >
            <el-button
              v-permission="'HOLLAND_QUESTION_MANAGE'"
              type="primary"
              :loading="submitting"
              class="!rounded-lg shadow-sm"
              @click="submitForm"
            >
              {{ isEditMode ? "Lưu thay đổi" : "Tạo mới" }}
            </el-button>
          </div>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from "vue";
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
} from "element-plus";
import { Plus, Edit, List, Search, Filter } from "@element-plus/icons-vue";
import DiscService, { type HollandQuestion } from "../../services/disc.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const RIASEC_MAP: Record<string, string> = {
  R: "Realistic (Kỹ thuật)",
  I: "Investigative (Nghiên cứu)",
  A: "Artistic (Nghệ thuật)",
  S: "Social (Xã hội)",
  E: "Enterprising (Quản lý)",
  C: "Conventional (Nghiệp vụ)",
};

// --- State ---
const questions = ref<HollandQuestion[]>([]);
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const formRef = ref<FormInstance>();

// Filter & Pagination States
const searchKeyword = ref("");
const filterCategory = ref("");
const filterStatus = ref<"" | boolean>("");
const currentPage = ref(1);
const pageSize = ref(10);

// Form Model
const formData = reactive({
  id: null as number | null,
  content: "",
  riasecCategory: "",
  isActive: true,
});

const isEditMode = computed(() => !!formData.id);

// ==========================================
// VALIDATE & FORMATTER
// ==========================================
const validateNotBlank = (rule: any, value: string, callback: any) => {
  if (!value || value.trim().length === 0) {
    callback(new Error("Nội dung không được để trống (hoặc toàn dấu cách)!"));
  } else {
    callback();
  }
};

const handleContentInput = (val: string) => {
  let s = val.replace(/^\s+/, ""); // Chặn dấu cách đầu tiên
  s = s.replace(/<[^>]*>?/gm, ""); // Chặn thẻ HTML
  formData.content = s;
};

// Validation Rules
const rules = reactive<FormRules>({
  content: [
    {
      required: true,
      message: "Vui lòng nhập nội dung câu hỏi",
      trigger: "blur",
    },
    { validator: validateNotBlank, trigger: ["blur", "change"] },
  ],
  riasecCategory: [
    { required: true, message: "Vui lòng chọn nhóm RIASEC", trigger: "change" },
  ],
});

// ==========================================
// LOGIC LỌC VÀ PHÂN TRANG (CLIENT-SIDE)
// ==========================================

// Reset lại trang 1 mỗi khi đổi filter
const handleFilterChange = () => {
  currentPage.value = 1;
};

const filteredQuestions = computed(() => {
  let result = questions.value;

  // Lọc theo nhóm RIASEC
  if (filterCategory.value) {
    result = result.filter((q) => q.riasecCategory === filterCategory.value);
  }

  // Lọc theo trạng thái
  if (filterStatus.value !== "") {
    result = result.filter((q) => q.isActive === filterStatus.value);
  }

  // Lọc theo từ khóa
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase().trim();
    result = result.filter((q) => q.content.toLowerCase().includes(keyword));
  }

  return result;
});

// Cắt mảng theo trang hiện tại
const paginatedQuestions = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredQuestions.value.slice(start, end);
});

// ==========================================
// LOGIC GỐC (GIỮ NGUYÊN 100%)
// ==========================================

// 1. Load danh sách
const fetchQuestions = async () => {
  loading.value = true;
  try {
    const res = await DiscService.getHollandQuestions();
    if (res.code === 1000) {
      const data = res.result || [];
      questions.value = data.sort(
        (a: HollandQuestion, b: HollandQuestion) => b.id - a.id,
      );
    }
  } catch (error) {
    ElMessage.error("Lỗi tải danh sách câu hỏi");
  } finally {
    loading.value = false;
  }
};

// 2. Mở Modal (Create hoặc Edit)
const openModal = (row?: HollandQuestion) => {
  if (row) {
    formData.id = row.id;
    formData.content = row.content;
    formData.riasecCategory = row.riasecCategory;
    formData.isActive = row.isActive;
  } else {
    formData.id = null;
    formData.content = "";
    formData.riasecCategory = "";
    formData.isActive = true;
  }
  dialogVisible.value = true;

  setTimeout(() => {
    formRef.value?.clearValidate();
  }, 50);
};

// 3. Submit Form
const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const actionText = isEditMode.value ? "lưu thay đổi" : "tạo mới";
        await ElMessageBox.confirm(
          `Bạn có chắc chắn muốn ${actionText} câu hỏi này?`,
          "Xác nhận",
          {
            confirmButtonText: "Đồng ý",
            cancelButtonText: "Hủy",
            type: "info",
          },
        );
      } catch (cancel) {
        return;
      }

      submitting.value = true;
      try {
        const payloadContent = formData.content.trim();

        if (isEditMode.value && formData.id) {
          const res = await DiscService.updateHollandQuestion(formData.id, {
            content: payloadContent,
            riasecCategory: formData.riasecCategory,
            isActive: formData.isActive,
          });
          if (res.code === 1000) {
            ElMessage.success("Cập nhật thành công");
            fetchQuestions();
            dialogVisible.value = false;
          }
        } else {
          const res = await DiscService.createHollandQuestion({
            content: payloadContent,
            riasecCategory: formData.riasecCategory,
          });
          if (res.code === 1000) {
            ElMessage.success("Thêm mới thành công");
            fetchQuestions();
            dialogVisible.value = false;
          }
        }
      } catch (error) {
        ElMessage.error("Có lỗi xảy ra");
      } finally {
        submitting.value = false;
      }
    } else {
      ElMessage.warning("Vui lòng kiểm tra lại thông tin nhập!");
    }
  });
};

// 4. Toggle nhanh trạng thái Active ở bảng
const toggleStatus = async (row: HollandQuestion) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${row.isActive ? "BẬT" : "TẮT"} câu hỏi #${row.id} không?`,
      "Xác nhận trạng thái",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" },
    );

    await DiscService.updateHollandQuestion(row.id, { isActive: row.isActive });
    ElMessage.success(`Đã ${row.isActive ? "bật" : "tắt"} câu hỏi #${row.id}`);
  } catch (e: any) {
    row.isActive = !row.isActive;
    if (e !== "cancel") {
      ElMessage.error("Không thể cập nhật trạng thái");
    }
  }
};

// Helper màu sắc cho Tag
const getRiasecColor = (code: string) => {
  const map: any = {
    R: "danger",
    I: "warning",
    A: "success",
    S: "primary",
    E: "info",
    C: "info",
  };
  return map[code] || "info";
};

// Lifecycle
onMounted(() => {
  fetchQuestions();
});
</script>

<style scoped>
:deep(.el-form-item__error) {
  font-size: 12px;
  font-weight: 500;
  padding-top: 4px;
}
:deep(.el-input__wrapper),
:deep(.el-select__wrapper) {
  box-shadow: 0 1px 2px 0 rgb(0 0 0 / 0.05) !important;
  border-radius: 8px;
}
:deep(.el-dialog__header) {
  margin-right: 0;
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 16px;
  font-weight: 600;
}
/* Tuỳ chỉnh pagination của Element Plus cho bo tròn đẹp mắt */
:deep(.el-pagination.is-background .el-pager li) {
  border-radius: 6px;
}
:deep(.el-pagination.is-background .btn-next),
:deep(.el-pagination.is-background .btn-prev) {
  border-radius: 6px;
}
</style>
