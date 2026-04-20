<script setup lang="ts">
import { ref, reactive, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
} from "element-plus";
import {
  Plus,
  EditPen,
  Document,
  Calendar,
  Search,
  Filter,
} from "@element-plus/icons-vue";
import dayjs from "dayjs";
import isBetween from "dayjs/plugin/isBetween"; // Import plugin của dayjs nếu cần mở rộng, ở đây dùng cách thủ công cho chắc chắn
import DiscService from "../../services/disc.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const router = useRouter();
const loading = ref(false);
const surveys = ref<any[]>([]);

// State bộ lọc
const searchKeyword = ref("");
const filterStatus = ref<"" | boolean>(""); // "" = Tất cả, true = Bật, false = Tắt
const filterDateRange = ref<[string, string] | null>(null); // Lưu mảng [Từ ngày, Đến ngày]

// Dialog state
const dialogVisible = ref(false);
const creating = ref(false);
const formRef = ref<FormInstance>();

const form = reactive({
  title: "",
  isActive: true,
});

// ==========================================
// COMPUTED: LỌC DANH SÁCH (TỪ KHÓA + TRẠNG THÁI + NGÀY TẠO)
// ==========================================
const filteredSurveys = computed(() => {
  let result = surveys.value;

  // 1. Lọc theo trạng thái
  if (filterStatus.value !== "") {
    result = result.filter((survey) => survey.isActive === filterStatus.value);
  }

  // 2. Lọc theo khoảng ngày tạo
  if (filterDateRange.value && filterDateRange.value.length === 2) {
    const startDate = dayjs(filterDateRange.value[0]).startOf("day");
    const endDate = dayjs(filterDateRange.value[1]).endOf("day");

    result = result.filter((survey) => {
      const createdDate = dayjs(survey.createdAt);
      // Kiểm tra ngày tạo có nằm trong khoảng (hoặc bằng) start/end không
      return (
        (createdDate.isAfter(startDate) ||
          createdDate.isSame(startDate, "day")) &&
        (createdDate.isBefore(endDate) || createdDate.isSame(endDate, "day"))
      );
    });
  }

  // 3. Lọc theo từ khóa (Tên form)
  if (searchKeyword.value.trim()) {
    const keyword = searchKeyword.value.toLowerCase().trim();
    result = result.filter((survey) =>
      survey.title?.toLowerCase().includes(keyword),
    );
  }

  return result;
});

// ==========================================
// VALIDATION & FORMATTER
// ==========================================
const validateNotBlank = (rule: any, value: string, callback: any) => {
  if (!value || value.trim().length === 0) {
    callback(new Error("Tên Form khảo sát không được để trống!"));
  } else {
    callback();
  }
};

const formRules = reactive<FormRules>({
  title: [
    {
      required: true,
      message: "Vui lòng nhập tên Form khảo sát",
      trigger: "blur",
    },
    { validator: validateNotBlank, trigger: ["blur", "change"] },
    {
      pattern: /^[^@#$%^*{}\[\]\\]+$/,
      message: "Không chứa ký tự đặc biệt (@, #, $, %...)",
      trigger: "blur",
    },
  ],
});

const handleTitleInput = (val: string) => {
  let s = val.replace(/^\s+/, "");
  s = s.replace(/<[^>]*>?/gm, "");
  form.title = s;
};

const handleDialogClose = () => {
  if (formRef.value) {
    formRef.value.resetFields();
  }
  form.title = "";
  form.isActive = true;
};

// ==========================================
// LOGIC GỐC
// ==========================================
const fetchData = async () => {
  loading.value = true;
  try {
    const res = await DiscService.getSurveys();
    if (res.code === 1000) {
      surveys.value = res.result.sort((a: any, b: any) => {
        return (
          new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
        );
      });
    }
  } catch (e) {
    ElMessage.error("Không thể tải danh sách khảo sát");
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchData();
});

const handleCreate = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (valid) {
      creating.value = true;
      try {
        const payload = {
          ...form,
          title: form.title.trim(),
        };
        const res = await DiscService.createSurvey(payload);
        if (res.code === 1000) {
          ElMessage.success("Tạo Form thành công");
          dialogVisible.value = false;
          fetchData();
        }
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Có lỗi xảy ra");
      } finally {
        creating.value = false;
      }
    } else {
      ElMessage.warning("Vui lòng kiểm tra lại thông tin nhập!");
    }
  });
};

const goToBuilder = (surveyId: number) => {
  router.push(`/admin/disc/surveys/${surveyId}/build`);
};

const handleToggleStatus = async (row: any) => {
  try {
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${row.isActive ? "BẬT" : "TẮT"} khảo sát "${row.title}" không?`,
      "Xác nhận",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" },
    );

    const res = await DiscService.updateSurveyStatus(row.id, row.isActive);
    if (res.code === 1000) {
      ElMessage.success(
        `Đã ${row.isActive ? "bật" : "tắt"} khảo sát: ${row.title}`,
      );
    } else {
      throw new Error();
    }
  } catch (e: any) {
    row.isActive = !row.isActive;
    if (e !== "cancel") {
      ElMessage.error(
        e?.response?.data?.message || "Không thể thay đổi trạng thái",
      );
    }
  }
};
</script>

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
            class="flex items-center justify-center w-12 h-12 bg-cyan-50 text-cyan-600 rounded-xl"
          >
            <el-icon :size="24"><Document /></el-icon>
          </div>
          <div>
            <h1 class="text-2xl font-bold text-slate-800 tracking-tight">
              Quản lý Form Khảo sát
            </h1>
            <p class="text-slate-500 text-sm mt-1">
              Tạo và quản lý các biểu mẫu (Intake Survey) để thu thập thêm thông
              tin.
            </p>
          </div>
        </div>
        <el-button
          v-permission="'SURVEY_MANAGE'"
          type="primary"
          size="large"
          class="!rounded-lg shadow-blue-500/30 shadow-md hover:shadow-lg transition-shadow"
          :icon="Plus"
          @click="dialogVisible = true"
        >
          Tạo Form Mới
        </el-button>
      </div>

      <div class="p-6 md:p-8">
        <div
          class="bg-slate-50 border border-slate-200 rounded-xl p-4 mb-6 grid grid-cols-1 md:grid-cols-12 gap-4 items-center"
        >
          <div class="md:col-span-5">
            <el-input
              v-model="searchKeyword"
              placeholder="Tìm kiếm theo tên form..."
              clearable
              class="w-full"
            >
              <template #prefix
                ><el-icon><Search /></el-icon
              ></template>
            </el-input>
          </div>

          <div class="md:col-span-3">
            <el-select
              v-model="filterStatus"
              placeholder="Trạng thái"
              clearable
              class="w-full"
            >
              <template #prefix
                ><el-icon><Filter /></el-icon
              ></template>
              <el-option label="Tất cả trạng thái" value="" />
              <el-option label="Đang bật (Active)" :value="true" />
              <el-option label="Đang tắt (Inactive)" :value="false" />
            </el-select>
          </div>

          <div class="md:col-span-4">
            <el-date-picker
              v-model="filterDateRange"
              type="daterange"
              range-separator="-"
              start-placeholder="Từ ngày"
              end-placeholder="Đến ngày"
              value-format="YYYY-MM-DD"
              class="w-full !w-full"
              :prefix-icon="Calendar"
            />
          </div>
        </div>

        <el-table
          :data="filteredSurveys"
          v-loading="loading"
          style="width: 100%"
          :header-cell-style="{
            background: '#f8fafc',
            color: '#64748b',
            fontWeight: '600',
          }"
          class="rounded-lg overflow-hidden border border-slate-100"
          :default-sort="{ prop: 'createdAt', order: 'descending' }"
        >
          <el-table-column label="STT" width="80" align="center">
            <template #default="{ $index }">
              <span class="font-mono text-sm text-slate-400 font-semibold">{{
                $index + 1
              }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="title" label="Tên Khảo sát" min-width="280">
            <template #default="{ row }">
              <div class="flex flex-col justify-center py-1.5">
                <span
                  class="font-semibold text-slate-800 hover:text-blue-600 cursor-pointer transition-colors"
                  @click="goToBuilder(row.id)"
                >
                  {{ row.title }}
                </span>
                <span class="text-xs text-slate-400 font-mono mt-0.5"
                  >ID: {{ row.id }}</span
                >
              </div>
            </template>
          </el-table-column>

          <el-table-column
            prop="createdAt"
            label="Ngày tạo"
            width="180"
            sortable
          >
            <template #default="{ row }">
              <div class="flex items-center gap-1.5 text-sm text-slate-500">
                <el-icon class="text-slate-400"><Calendar /></el-icon>
                {{ dayjs(row.createdAt).format("DD/MM/YYYY HH:mm") }}
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Cấu trúc" width="180" align="right">
            <template #default="{ row }">
              <el-button
                v-permission="'SURVEY_MANAGE'"
                type="primary"
                plain
                size="small"
                class="!rounded-lg !px-3 shadow-sm hover:shadow transition-all"
                :icon="EditPen"
                @click="goToBuilder(row.id)"
              >
                Biên tập câu hỏi
              </el-button>
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="140" align="center">
            <template #default="{ row }">
              <el-switch
                v-model="row.isActive"
                inline-prompt
                active-text="Bật"
                inactive-text="Tắt"
                :disabled="!authStore.hasPermission('SURVEY_MANAGE')"
                style="
                  --el-switch-on-color: #10b981;
                  --el-switch-off-color: #94a3b8;
                "
                @change="handleToggleStatus(row)"
              />
            </template>
          </el-table-column>

          <template #empty>
            <div class="py-12">
              <el-empty description="Không tìm thấy Form khảo sát nào" />
            </div>
          </template>
        </el-table>

        <div class="mt-4 text-sm text-slate-500 text-right">
          Hiển thị
          <strong class="text-slate-800">{{ filteredSurveys.length }}</strong>
          form khảo sát
        </div>
      </div>

      <el-dialog
        v-model="dialogVisible"
        title="Tạo Form Khảo Sát Mới"
        width="480px"
        class="!rounded-xl overflow-hidden"
        @closed="handleDialogClose"
      >
        <div class="pt-2">
          <el-form
            ref="formRef"
            :model="form"
            :rules="formRules"
            label-position="top"
          >
            <el-form-item
              label="Tên Form khảo sát (Bắt buộc)"
              prop="title"
              class="font-medium"
            >
              <el-input
                v-model="form.title"
                placeholder="VD: Khảo sát định hướng nghề nghiệp..."
                size="large"
                maxlength="100"
                show-word-limit
                class="!rounded-lg"
                @input="handleTitleInput"
              />
            </el-form-item>

            <el-form-item label="Trạng thái mặc định" class="font-medium mb-0">
              <div
                class="flex items-center gap-3 bg-slate-50 px-4 py-2 rounded-lg border border-slate-100 w-full"
              >
                <el-switch
                  v-model="form.isActive"
                  style="--el-switch-on-color: #10b981"
                />
                <span
                  class="text-sm"
                  :class="
                    form.isActive
                      ? 'text-green-600 font-medium'
                      : 'text-slate-500'
                  "
                >
                  {{
                    form.isActive
                      ? "Bật ngay (Sẵn sàng sử dụng)"
                      : "Tạo nháp (Lưu tạm)"
                  }}
                </span>
              </div>
            </el-form-item>
          </el-form>
        </div>

        <template #footer>
          <div class="flex justify-end gap-3 pt-2">
            <el-button class="!rounded-lg" @click="dialogVisible = false">
              Hủy bỏ
            </el-button>
            <el-button
              v-permission="'SURVEY_MANAGE'"
              type="primary"
              :loading="creating"
              class="!rounded-lg shadow-sm"
              @click="handleCreate"
            >
              Tạo mới
            </el-button>
          </div>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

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
/* Style cho date picker để đồng bộ viền bo góc */
:deep(.el-date-editor) {
  --el-input-border-radius: 8px;
  box-shadow: 0 1px 2px 0 rgb(0 0 0 / 0.05) !important;
}
:deep(.el-dialog__header) {
  margin-right: 0;
  border-bottom: 1px solid #f1f5f9;
  padding-bottom: 16px;
  font-weight: 600;
}
</style>
