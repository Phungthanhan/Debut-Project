<template>
  <div class="holland-question-page p-6">
    <div class="flex justify-between items-center mb-6">
      <div>
        <h2 class="text-2xl font-bold text-gray-800">Kho câu hỏi Holland</h2>
        <p class="text-gray-500 text-sm mt-1">
          Quản lý các câu hỏi trắc nghiệm cho 6 nhóm tính cách (RIASEC)
        </p>
      </div>
      <el-button
        v-permission="'HOLLAND_QUESTION_MANAGE'"
        type="primary"
        @click="openModal()"
      >
        <el-icon class="mr-2"><Plus /></el-icon> Thêm câu hỏi
      </el-button>
    </div>

    <div class="bg-white p-4 rounded shadow-sm mb-4 flex gap-4 items-center">
      <span class="text-sm font-semibold text-gray-600">Lọc theo nhóm:</span>
      <el-radio-group v-model="filterCategory" size="small">
        <el-radio-button label="">Tất cả</el-radio-button>
        <el-radio-button
          v-for="(label, key) in RIASEC_MAP"
          :key="key"
          :label="key"
        >
          {{ key }} - {{ label }}
        </el-radio-button>
      </el-radio-group>
    </div>

    <el-card shadow="never" v-loading="loading">
      <el-table
        :data="filteredQuestions"
        style="width: 100%"
        stripe
        height="600"
      >
        <el-table-column type="index" label="STT" width="70" align="center" />

        <el-table-column label="Nội dung câu hỏi" min-width="400">
          <template #default="{ row }">
            <span class="font-medium text-gray-700">{{ row.content }}</span>
          </template>
        </el-table-column>
        <el-table-column label="Nhóm RIASEC" width="150" align="center">
          <template #default="{ row }">
            <el-tag :type="getRiasecColor(row.riasecCategory)" effect="dark">
              {{ row.riasecCategory }}
            </el-tag>
            <div class="text-xs text-gray-400 mt-1">
              {{ RIASEC_MAP[row.riasecCategory] }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="120" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              @change="toggleStatus(row)"
              active-color="#13ce66"
              inactive-color="#ff4949"
              :disabled="!authStore.hasPermission('HOLLAND_QUESTION_MANAGE')"
            />
          </template>
        </el-table-column>

        <el-table-column
          label="Thao tác"
          width="100"
          align="right"
          fixed="right"
        >
          <template #default="{ row }">
            <el-button
              v-permission="'HOLLAND_QUESTION_MANAGE'"
              type="primary"
              link
              icon="Edit"
              @click="openModal(row)"
            >
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="mt-4 text-right text-gray-500 text-sm">
        Tổng số: {{ filteredQuestions.length }} câu hỏi
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="isEditMode ? 'Cập nhật câu hỏi' : 'Thêm câu hỏi mới'"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-position="top"
      >
        <el-form-item label="Nội dung câu hỏi" prop="content">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="Ví dụ: Tôi thích làm việc với máy móc..."
            @input="handleContentInput"
          />
        </el-form-item>

        <el-form-item
          label="Thuộc nhóm tính cách (RIASEC)"
          prop="riasecCategory"
        >
          <el-select
            v-model="formData.riasecCategory"
            placeholder="Chọn nhóm"
            class="w-full"
          >
            <el-option
              v-for="(label, key) in RIASEC_MAP"
              :key="key"
              :label="key + ' - ' + label"
              :value="key"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="Trạng thái" v-if="isEditMode">
          <el-switch v-model="formData.isActive" active-text="Đang sử dụng" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">Hủy</el-button>
          <el-button
            v-if="isEditMode"
            v-permission="'HOLLAND_QUESTION_MANAGE'"
            type="primary"
            :loading="submitting"
            @click="submitForm"
          >
            Lưu thay đổi
          </el-button>
          <el-button
            v-else
            v-permission="'HOLLAND_QUESTION_MANAGE'"
            type="primary"
            :loading="submitting"
            @click="submitForm"
          >
            Tạo mới
          </el-button>
        </div>
      </template>
    </el-dialog>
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
import { Plus, Edit } from "@element-plus/icons-vue";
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
const filterCategory = ref("");
const formRef = ref<FormInstance>();

// Form Model
const formData = reactive({
  id: null as number | null,
  content: "",
  riasecCategory: "",
  isActive: true,
});

const isEditMode = computed(() => !!formData.id);

// ==========================================
// THÊM VALIDATE VÀ FORMATTER Ở ĐÂY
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
// LOGIC GỐC (GIỮ NGUYÊN 100%)
// ==========================================

// --- Computed ---
const filteredQuestions = computed(() => {
  if (!filterCategory.value) return questions.value;
  return questions.value.filter(
    (q) => q.riasecCategory === filterCategory.value,
  );
});

// --- Methods ---

// 1. Load danh sách
const fetchQuestions = async () => {
  loading.value = true;
  try {
    const res = await DiscService.getHollandQuestions();
    if (res.code === 1000) {
      // CÁCH SỬA LỖI: Sort mảng theo ID giảm dần (Câu hỏi mới nhất có ID lớn nhất sẽ lên đầu)
      const data = res.result || [];
      questions.value = data.sort((a: HollandQuestion, b: HollandQuestion) => b.id - a.id);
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
    // Edit Mode
    formData.id = row.id;
    formData.content = row.content;
    formData.riasecCategory = row.riasecCategory;
    formData.isActive = row.isActive;
  } else {
    // Create Mode
    formData.id = null;
    formData.content = "";
    formData.riasecCategory = "";
    formData.isActive = true;
  }
  dialogVisible.value = true;

  // Xóa đỏ form khi mở lại Modal
  setTimeout(() => {
    formRef.value?.clearValidate();
  }, 50);
};

// 3. Submit Form
const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      // --- THÊM CONFIRM Ở ĐÂY ---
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
        return; // User bấm hủy thì dừng lại, không gọi API
      }
      // -------------------------

      submitting.value = true;
      try {
        const payloadContent = formData.content.trim(); // Trim kỹ lại trước khi gửi

        if (isEditMode.value && formData.id) {
          // Update
          const res = await DiscService.updateHollandQuestion(formData.id, {
            content: payloadContent,
            riasecCategory: formData.riasecCategory,
            isActive: formData.isActive,
          });
          if (res.code === 1000) {
            ElMessage.success("Cập nhật thành công");
            fetchQuestions(); // Reload list
            dialogVisible.value = false;
          }
        } else {
          // Create
          const res = await DiscService.createHollandQuestion({
            content: payloadContent,
            riasecCategory: formData.riasecCategory,
          });
          if (res.code === 1000) {
            ElMessage.success("Thêm mới thành công");
            fetchQuestions(); // Reload list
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
    // 1. Hiện Popup xác nhận
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${row.isActive ? "BẬT" : "TẮT"} câu hỏi #${row.id} không?`,
      "Xác nhận trạng thái",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" },
    );

    await DiscService.updateHollandQuestion(row.id, { isActive: row.isActive });
    ElMessage.success(`Đã ${row.isActive ? "bật" : "tắt"} câu hỏi #${row.id}`);
  } catch (e: any) {
    row.isActive = !row.isActive; // Revert nếu lỗi
    // Chỉ báo màu đỏ nếu lỗi thực sự từ phía Server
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
    E: "",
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
.holland-question-page {
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* THUỐC ĐẶC TRỊ LỖI BỊ DẸT INPUT */
:deep(.el-form-item__error) {
  font-size: 12px;
  font-weight: 500;
  padding-top: 2px;
}
</style>
