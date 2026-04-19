<template>
  <div class="p-6 bg-gray-50 min-h-screen">
    <div class="mb-6 flex justify-between items-center">
      <div>
        <h1 class="text-2xl font-bold text-gray-800">
          Quản lý Giáo Trình (Blueprints)
        </h1>
        <p class="text-gray-500 text-sm mt-1">
          Định nghĩa nội dung từng buổi học, thẻ yêu cầu và bài khảo sát cuối buổi.
        </p>
      </div>
      <BaseButton variant="outline" @click="loadBlueprints" :loading="loadingList">
        <el-icon class="mr-2"><Refresh /></el-icon> Làm mới danh sách
      </BaseButton>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="lg:col-span-1" v-permission="'COACHING_PRODUCT_MANAGE'">
        <el-card shadow="never" class="rounded-xl border-gray-200 sticky top-6">
          <template #header>
            <div class="flex justify-between items-center">
              <h3 class="font-bold text-gray-800">
                {{ isEditing ? "Cập nhật Giáo trình" : "Tạo Giáo trình mới" }}
              </h3>
              <BaseButton v-if="isEditing" variant="ghost" size="sm" @click="cancelEdit">
                Hủy sửa
              </BaseButton>
            </div>
          </template>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
            <el-form-item label="Tên Giáo trình / Buổi học" prop="name">
              <el-input
                v-model="form.name"
                placeholder="VD: Buổi 1: Khám phá bản thân"
                clearable
              />
            </el-form-item>

            <el-form-item label="Mô tả chi tiết" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                placeholder="Nội dung sẽ giảng dạy..."
              />
            </el-form-item>

            <el-form-item label="Bài Khảo sát cuối buổi (Tùy chọn)">
              <el-select
                v-model="form.surveyId"
                placeholder="Tìm và chọn bài khảo sát..."
                class="w-full"
                filterable
                clearable
                :loading="loadingSurveys"
              >
                <el-option
                  v-for="survey in availableSurveys"
                  :key="survey.id"
                  :label="survey.title"
                  :value="survey.id"
                >
                  <span class="float-left font-bold text-gray-700">{{ survey.title }}</span>
                  <span class="float-right text-gray-400 text-xs">ID: {{ survey.id }}</span>
                </el-option>
              </el-select>
              <div class="text-xs text-gray-400 mt-1">
                Hệ thống sẽ tự động bắn bài này khi Giảng viên kết thúc lớp.
              </div>
            </el-form-item>

            <el-form-item label="Thẻ Phân Loại Ghép Lớp (Matching Tags)">
              <el-select
                v-model="form.matchingTags"
                multiple
                placeholder="Chọn thẻ định hướng lớp học..."
                class="w-full"
                :loading="loadingTags"
              >
                <el-option
                  v-for="tag in availableTags"
                  :key="tag.id"
                  :label="`${tag.tagName} (${tag.tagKey})`"
                  :value="tag.tagKey"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="Quy tắc Ghép Lớp AI (Matching Rule)" prop="matchingRule">
              <el-select
                v-model="form.matchingRule"
                placeholder="Chọn quy tắc ghép lớp..."
                class="w-full"
              >
                <el-option label="Ưu tiên Lịch rảnh (Thường dùng cho Buổi 1 / Kickoff)" value="SCHEDULE_DRIVEN" />
                <el-option label="Ưu tiên Tag Tính cách (Thường dùng từ Buổi 2 trở đi)" value="TAG_DRIVEN" />
              </el-select>
            </el-form-item>

            <el-form-item label="Thời lượng học (Phút)" prop="durationMinutes">
              <el-input-number 
                v-model="form.durationMinutes" 
                :min="15" 
                :max="480" 
                :step="15" 
                class="w-full" 
                controls-position="right"
              />
              <div class="text-xs text-gray-400 mt-1 w-full">
                Thời gian này được AI dùng để tính toán Giờ Kết Thúc dự kiến khi gom lớp.
              </div>
            </el-form-item>

            <div class="bg-indigo-50 text-indigo-700 p-3 rounded-lg text-xs mb-4 border border-indigo-100 flex gap-2 items-start">
              <el-icon class="text-lg mt-0.5"><InfoFilled /></el-icon>
              <div>
                <strong>Lưu ý về Thuật toán:</strong> Hệ thống sẽ KHÔNG chặn học
                viên nếu họ thiếu thẻ. Thay vào đó, AI sẽ dùng các thẻ này làm
                <strong>tiêu chí gom nhóm</strong> để phân học viên có cùng đặc
                điểm vào chung một lớp.
              </div>
            </div>

            <BaseButton
              :variant="isEditing ? 'warning' : 'primary'"
              class="w-full h-11 font-bold mt-2"
              :loading="isSubmitting"
              @click="submitBlueprint"
            >
              <el-icon class="mr-2"><Monitor /></el-icon>
              {{ isEditing ? "Lưu Thay Đổi" : "Lưu Giáo Trình" }}
            </BaseButton>
          </el-form>
        </el-card>
      </div>

      <div class="lg:col-span-2">
        <el-card shadow="never" class="rounded-xl border-gray-200 h-full">
          <el-table
            :data="blueprints"
            v-loading="loadingList"
            stripe
            border
            height="600px"
          >
            <el-table-column label="ID" prop="id" width="70" align="center" />

            <el-table-column label="Tên Giáo trình" prop="name" min-width="250">
              <template #default="{ row }">
                <div
                  class="font-bold"
                  :class="row.isActive ? 'text-gray-800' : 'text-gray-400 line-through'"
                >
                  {{ row.name }}
                </div>
                <div class="text-xs text-gray-500 line-clamp-1 mt-0.5">
                  {{ row.description }}
                </div>
              </template>
            </el-table-column>

            <el-table-column label="Trạng thái" width="120" align="center">
              <template #default="{ row }">
                <el-switch
                  v-model="row.isActive"
                  inline-prompt
                  active-text="Mở"
                  inactive-text="Khóa"
                  :disabled="!authStore.hasPermission('COACHING_PRODUCT_MANAGE')"
                  :before-change="() => confirmToggleBlueprint(row)"
                />
              </template>
            </el-table-column>

            <el-table-column label="Thao tác" width="80" align="center">
              <template #default="{ row }">
                <BaseButton
                  v-permission="'COACHING_PRODUCT_MANAGE'"
                  variant="ghost"
                  size="sm"
                  class="text-indigo-600"
                  @click="editBlueprint(row)"
                >
                  Sửa
                </BaseButton>
              </template>
            </el-table-column>
            <el-table-column label="Thời lượng" prop="durationMinutes" width="100" align="center">
              <template #default="{ row }">
                <span class="font-medium text-gray-600">{{ row.durationMinutes || 120 }}p</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { Monitor, Refresh, InfoFilled } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { useAdminStore } from "../stores/admin.store";
import AdminService, {
  type TagResponse,
  type SurveyResponse,
} from "../services/admin.service";
import { useAuthStore } from '@/modules/auth/stores/auth.store';
import BaseButton from '@/shared/components/base/BaseButton.vue';

const authStore = useAuthStore();
const store = useAdminStore();

const isSubmitting = ref(false);
const loadingTags = ref(false);
const loadingList = ref(false);
const loadingSurveys = ref(false);

const availableTags = ref<TagResponse[]>([]);
const blueprints = ref<any[]>([]);
const availableSurveys = ref<SurveyResponse[]>([]);

const isEditing = ref(false);
const editingId = ref<number | null>(null);

const formRef = ref<FormInstance>();
const form = ref({
  name: "",
  description: "",
  durationMinutes: 120,
  surveyId: undefined as number | undefined,
  matchingTags: [] as string[],
  matchingRule: "TAG_DRIVEN",
});

// ==========================================
// BỘ RULES VALIDATE CHỐNG XSS
// ==========================================
const rules = reactive<FormRules>({
  name: [
    { required: true, message: 'Vui lòng nhập tên giáo trình', trigger: 'blur' },
    { min: 3, max: 150, message: 'Độ dài tên từ 3 đến 150 ký tự', trigger: 'blur' },
    { 
      // Chỉ cho phép chữ, số, khoảng trắng và các dấu cơ bản (- _ . , : ( ) &)
      pattern: /^[\p{L}\p{N}\s\-_.,:()&]+$/u, 
      message: 'Tên chứa ký tự không hợp lệ. Vui lòng không dùng ký tự đặc biệt.', 
      trigger: 'blur' 
    }
  ],
  durationMinutes: [ // 🔥 Thêm rule này
    { required: true, message: 'Bắt buộc nhập thời lượng', trigger: 'blur' }
  ],
  description: [
    { max: 1000, message: 'Mô tả không được vượt quá 1000 ký tự', trigger: 'blur' },
    { 
      // Chặn triệt để các thẻ HTML để chống XSS
      pattern: /^[^<>]*$/, 
      message: 'Mô tả không được chứa ký tự < hoặc >', 
      trigger: 'blur' 
    }
  ],
  matchingRule: [ // 🔥 Thêm cục rule này
    { required: true, message: 'Vui lòng chọn quy tắc ghép lớp', trigger: 'change' }
  ]
});

const loadTags = async () => {
  loadingTags.value = true;
  try {
    const res = await AdminService.getAllTags();
    if (res.code === 1000) availableTags.value = res.result || [];
  } catch (e) {
    console.error(e);
  } finally {
    loadingTags.value = false;
  }
};

const loadBlueprints = async () => {
  loadingList.value = true;
  try {
    const res = await AdminService.getAllBlueprints();
    if (res.code === 1000) blueprints.value = res.result || [];
  } catch (e) {
    ElMessage.error("Không thể tải danh sách giáo trình");
  } finally {
    loadingList.value = false;
  }
};

const loadSurveys = async () => {
  loadingSurveys.value = true;
  try {
    const res = await AdminService.getAllSurveys();
    if (res.code === 1000) availableSurveys.value = res.result || [];
  } catch (e) {
    console.error("Lỗi tải danh sách khảo sát:", e);
  } finally {
    loadingSurveys.value = false;
  }
};

const editBlueprint = (row: any) => {
  isEditing.value = true;
  editingId.value = row.id;
  form.value = {
    name: row.name,
    description: row.description,
    durationMinutes: row.durationMinutes || 120,
    surveyId: row.surveyId,
    matchingTags: row.matchingTags ? [...row.matchingTags] : [],
    matchingRule: row.matchingRule || "TAG_DRIVEN", // 🔥 Gán giá trị khi mở Form Sửa
  };
};

const cancelEdit = () => {
  isEditing.value = false;
  editingId.value = null;
  form.value = {
    name: "",
    description: "",
    durationMinutes: 120,
    surveyId: undefined,
    matchingTags: [],
    matchingRule: "TAG_DRIVEN", // 🔥 Reset lại mặc định
  };
  if (formRef.value) formRef.value.clearValidate();
};

const submitBlueprint = async () => {
  if (!formRef.value) return;

  // GỌI VALIDATE TRƯỚC KHI LƯU
  await formRef.value.validate(async (valid) => {
    if (!valid) return;

    isSubmitting.value = true;
    try {
      let success = false;
      if (isEditing.value && editingId.value) {
        success = await store.updateBlueprint(editingId.value, form.value);
      } else {
        const res = await AdminService.createBlueprint(form.value);
        if (res.code === 1000) success = true;
      }

      if (success) {
        if (!isEditing.value) ElMessage.success("Đã tạo Giáo trình thành công!");
        cancelEdit();
        loadBlueprints();
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || "Lỗi khi lưu Giáo trình");
    } finally {
      isSubmitting.value = false;
    }
  });
};

const confirmToggleBlueprint = (row: any) => {
  const actionName = row.isActive ? "KHÓA" : "MỞ";
  return new Promise<boolean>((resolve, reject) => {
    ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${actionName} giáo trình "${row.name}" không?`,
      "Xác nhận thao tác",
      {
        confirmButtonText: "Đồng ý",
        cancelButtonText: "Hủy",
        type: "warning",
      },
    )
      .then(async () => {
        const success = await store.toggleBlueprintStatus(row.id);
        if (success) {
          resolve(true); 
        } else {
          reject(new Error("Lỗi API")); 
        }
      })
      .catch(() => {
        reject(new Error("Đã hủy thao tác"));
      });
  });
};

onMounted(() => {
  loadTags();
  loadBlueprints();
  loadSurveys();
});
</script>