<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import {
  ElMessage,
  ElMessageBox,
  type FormInstance,
  type FormRules,
} from "element-plus";
import { Plus, EditPen, Document } from "@element-plus/icons-vue";
import dayjs from "dayjs";
import DiscService from "../../services/disc.service";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

const authStore = useAuthStore();
const router = useRouter();
const loading = ref(false);
const surveys = ref<any[]>([]);

// Dialog state
const dialogVisible = ref(false);
const creating = ref(false);
const formRef = ref<FormInstance>();

const form = reactive({
  title: "",
  isActive: true,
});

// ==========================================
// VALIDATION & FORMATTER (BẢO VỆ FORM TẠO MỚI)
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

// Chặn HTML và khoảng trắng thừa ngay lúc gõ
const handleTitleInput = (val: string) => {
  let s = val.replace(/^\s+/, "");
  s = s.replace(/<[^>]*>?/gm, ""); // Chặn HTML
  form.title = s;
};

// Reset form khi đóng popup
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
      surveys.value = res.result;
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

  // QUÉT FORM TRƯỚC KHI GỌI API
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
          dialogVisible.value = false; // Tự động trigger @closed để reset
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
    // Thêm hộp thoại xác nhận
    await ElMessageBox.confirm(
      `Bạn có chắc chắn muốn ${row.isActive ? "BẬT" : "TẮT"} khảo sát "${row.title}" không?`,
      "Xác nhận",
      { confirmButtonText: "Đồng ý", cancelButtonText: "Hủy", type: "warning" },
    );
    // Gọi API cập nhật trạng thái
    const res = await DiscService.updateSurveyStatus(row.id, row.isActive);
    if (res.code === 1000) {
      ElMessage.success(
        `Đã ${row.isActive ? "bật" : "tắt"} khảo sát: ${row.title}`,
      );
    } else {
      throw new Error();
    }
  } catch (e: any) {
    // Nếu gọi API lỗi hoặc User bấm Hủy, tự động gạt công tắc về lại vị trí cũ
    row.isActive = !row.isActive;

    // CHỈ BÁO LỖI KHI ĐÓ LÀ LỖI API (KHÔNG PHẢI DO USER BẤM 'CANCEL')
    if (e !== "cancel") {
      ElMessage.error(
        e?.response?.data?.message || "Không thể thay đổi trạng thái",
      );
    }
  }
};
</script>

<template>
  <div class="page p-6 bg-slate-50 min-h-screen">
    <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
      <div class="flex justify-between items-center mb-6">
        <div class="flex items-center gap-3">
          <div
            class="w-10 h-10 bg-blue-100 text-blue-600 rounded-lg flex items-center justify-center"
          >
            <el-icon size="24"><Document /></el-icon>
          </div>
          <div>
            <h1 class="text-xl font-bold text-slate-800">
              Quản lý Form Khảo sát (Intake Survey)
            </h1>
            <p class="text-sm text-slate-500">
              Tạo các biểu mẫu để thu thập thêm thông tin người dùng.
            </p>
          </div>
        </div>
        <el-button
          v-permission="'SURVEY_MANAGE'"
          type="primary"
          :icon="Plus"
          @click="dialogVisible = true"
          >Tạo Form mới</el-button
        >
      </div>

      <el-table
        :data="surveys"
        v-loading="loading"
        style="width: 100%"
        class="border rounded-lg"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />

        <el-table-column prop="title" label="Tên Khảo sát" min-width="250">
          <template #default="{ row }">
            <span
              class="font-bold text-slate-700 cursor-pointer hover:text-blue-600"
              @click="goToBuilder(row.id)"
            >
              {{ row.title }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="Ngày tạo" width="160">
          <template #default="{ row }">
            <span class="text-sm text-slate-500">{{
              dayjs(row.createdAt).format("DD/MM/YYYY HH:mm")
            }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Cấu trúc" width="200" align="right">
          <template #default="{ row }">
            <el-button
              v-permission="'SURVEY_MANAGE'"
              type="primary"
              plain
              :icon="EditPen"
              @click="goToBuilder(row.id)"
            >
              Biên tập câu hỏi
            </el-button>
          </template>
        </el-table-column>

        <el-table-column label="Trạng thái" width="120" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isActive"
              inline-prompt
              active-text="Bật"
              inactive-text="Tắt"
              :disabled="!authStore.hasPermission('SURVEY_MANAGE')"
              @change="handleToggleStatus(row)"
            />
          </template>
        </el-table-column>
      </el-table>

      <el-dialog
        v-model="dialogVisible"
        title="Tạo Form Khảo Sát Mới"
        width="500px"
        @closed="handleDialogClose"
      >
        <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-position="top"
        >
          <el-form-item label="Tên Form khảo sát (Bắt buộc)" prop="title">
            <el-input
              v-model="form.title"
              placeholder="VD: Khảo sát định hướng sinh viên IT..."
              size="large"
              maxlength="100"
              show-word-limit
              @input="handleTitleInput"
            />
          </el-form-item>
          <el-form-item label="Trạng thái">
            <el-switch
              v-model="form.isActive"
              active-text="Bật ngay"
              inactive-text="Tạo nháp"
            />
          </el-form-item>
        </el-form>

        <template #footer>
          <div class="flex justify-end gap-2">
            <el-button @click="dialogVisible = false">Hủy</el-button>
            <el-button
              v-permission="'SURVEY_MANAGE'"
              type="primary"
              :loading="creating"
              @click="handleCreate"
              >Tạo mới</el-button
            >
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
  padding-top: 2px;
}
</style>
