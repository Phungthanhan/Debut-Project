<script setup lang="ts">
import { ref, reactive, watch, onMounted } from "vue";
import { ElMessage, type FormInstance, type FormRules } from "element-plus";
import { useDiscStore } from "../../stores/disc.store";
import DiscService from "../../services/disc.service";

const props = defineProps<{ isCreate: boolean }>();
const emit = defineEmits(["saved"]);
const discStore = useDiscStore();

const formRef = ref<FormInstance>();
const loading = ref(false);

// Danh sách Survey để đổ vào Dropdown
const surveyOptions = ref<any[]>([]);

const form = reactive({
  code: "",
  title: "",
  description: "",
  targetType: "INDIVIDUAL",
  accessLevel: "OPEN",
  price: 0,
  hasHollandTest: false,
  linkedSurveyId: null as number | null,
});

// ==========================================
// CÁC HÀM CHẶN KÝ TỰ BẬY BẠ
// ==========================================
const handleCodeInput = (val: string) => {
  // Chặn khoảng trắng ở đầu
  let s = val.replace(/^\s+/, "");
  // Ép viết hoa, cho phép chữ, số, dấu gạch ngang (-) và gạch dưới (_)
  s = s.toUpperCase().replace(/[^A-Z0-9_\-]/g, "");
  form.code = s;
};

const handleTitleInput = (val: string) => {
  let s = val.replace(/^\s+/, ""); // Chặn khoảng trắng đầu câu
  s = s.replace(/<[^>]*>?/gm, ""); // Chặn hoàn toàn thẻ HTML
  form.title = s;
};

const handleDescInput = (val: string) => {
  let s = val.replace(/^\s+/, "");
  s = s.replace(/<[^>]*>?/gm, ""); // Chặn hoàn toàn thẻ HTML
  form.description = s;
};

// ==========================================
// OBJECT RULES ĐỂ BÁO LỖI ĐỎ
// ==========================================
const rules = reactive<FormRules>({
  code: [
    { required: true, message: "Vui lòng nhập mã đề thi", trigger: "blur" },
    { whitespace: true, message: "Không được để trống", trigger: "blur" },
  ],
  title: [
    { required: true, message: "Tiêu đề là bắt buộc", trigger: "blur" },
    { whitespace: true, message: "Không được để trống", trigger: "blur" },
    {
      pattern: /^[^@#$%^*{}\[\]\\]+$/,
      message: "Không chứa ký tự đặc biệt (@, #, $, %...)",
      trigger: "blur",
    },
  ],
  accessLevel: [
    { required: true, message: "Bắt buộc chọn", trigger: "change" },
  ],
});

// Hàm lấy danh sách Survey từ Backend
const fetchSurveyOptions = async () => {
  try {
    const res = await DiscService.getSurveys();
    if (res.code === 1000) {
      surveyOptions.value = res.result;
    }
  } catch (e) {
    console.error("Lỗi lấy danh sách Survey", e);
  }
};

onMounted(() => {
  fetchSurveyOptions();

  // TỰ ĐỘNG SINH MÃ (AUTO-GENERATE CODE) KHI TẠO MỚI
  if (props.isCreate) {
    // Format ngày: YYYYMMDD
    const datePart = new Date().toISOString().slice(0, 10).replace(/-/g, "");
    // Random 3 số cuối (ví dụ: 042, 915)
    const randomSuffix = Math.floor(Math.random() * 1000)
      .toString()
      .padStart(3, "0");
    form.code = `DISC-${datePart}-${randomSuffix}`;
  }
});

watch(
  () => discStore.currentTemplate,
  (newVal) => {
    if (newVal && !props.isCreate) {
      form.code = newVal.code;
      form.title = newVal.title;
      form.description = newVal.description || "";

      form.targetType = newVal.targetType;
      form.accessLevel = newVal.accessLevel || "OPEN";
      form.price = newVal.price || 0;
      form.hasHollandTest = newVal.hasHollandTest || false;
      form.linkedSurveyId = newVal.linkedSurveyId || null;
    }
  },
  { immediate: true },
);

const handleSave = async (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  await formEl.validate(async (valid) => {
    if (valid) {
      loading.value = true;
      try {
        const payload = {
          ...form,
          title: form.title.trim(),
          code: form.code.trim(),
          description: form.description.trim(),
          targetType: form.targetType,
          accessLevel: form.accessLevel,
        };

        if (props.isCreate) {
          const res = await DiscService.createTemplate(payload);
          if (res.code === 1000) {
            ElMessage.success("Tạo mới thành công");
            emit("saved", res.result.id);
          }
        } else {
          if (!discStore.currentTemplate?.id) return;
          const res = await DiscService.updateTemplate(
            discStore.currentTemplate.id,
            payload,
          );
          if (res.code === 1000) {
            ElMessage.success("Cập nhật thành công");
            discStore.fetchTemplateDetail(discStore.currentTemplate.id);
          }
        }
      } catch (e: any) {
        const msg = e.response?.data?.message || "Lỗi khi lưu thông tin";
        ElMessage.error(msg);
      } finally {
        loading.value = false;
      }
    } else {
      ElMessage.warning("Vui lòng kiểm tra lại các trường bị lỗi!");
    }
  });
};
</script>

<template>
  <div class="max-w-3xl mx-auto py-4">
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      :disabled="loading"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="Mã đề thi (Code)" prop="code">
            <el-input
              v-model="form.code"
              placeholder="Hệ thống tự động sinh mã..."
              maxlength="50"
              readonly
              class="is-auto-code"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
            <small
              style="
                color: #909399;
                font-size: 11px;
                margin-top: 4px;
                display: block;
              "
            >
              * Mã này được tự động tạo để đảm bảo tính duy nhất.
            </small>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="Đối tượng (Target Type)" prop="targetType">
            <el-select v-model="form.targetType" class="w-full">
              <el-option label="Cá nhân (Individual)" value="INDIVIDUAL" />
              <el-option label="Học sinh (Student)" value="STUDENT" />
              <el-option
                label="Sinh viên ĐH (Undergraduate)"
                value="UNDERGRADUATE"
              />
              <el-option label="Doanh nghiệp (Company)" value="COMPANY" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="Quyền truy cập (Access Level)"
            prop="accessLevel"
          >
            <el-select
              v-model="form.accessLevel"
              class="w-full"
              :disabled="!props.isCreate"
              placeholder="Chỉ có thể sửa ở tab Cài đặt"
            >
              <el-option label="Công khai (Open)" value="OPEN" />
              <el-option label="Nội bộ (Internal)" value="INTERNAL" />
              <el-option
                label="Link riêng (Private Link)"
                value="PRIVATE_LINK"
              />
            </el-select>
          </el-form-item>
        </el-col>

        <el-col :span="12">
          <el-form-item label="Giá niêm yết (VNĐ)" prop="price">
            <el-input-number
              v-model="form.price"
              :min="0"
              :step="10000"
              class="w-full"
              controls-position="right"
              :disabled="!props.isCreate"
            />
          </el-form-item>
        </el-col>
      </el-row>

      <div
        class="bg-blue-50/50 p-4 rounded-lg border border-blue-100 mb-6 mt-2"
      >
        <h4
          class="font-bold text-blue-800 mb-4 text-sm uppercase tracking-wide"
        >
          Cấu hình luồng Premium (Tùy chọn)
        </h4>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Bật bài test Holland (Gợi ý nghề)?">
              <el-switch
                v-model="form.hasHollandTest"
                active-text="Có bật"
                inactive-text="Không"
              />
              <div class="text-[11px] text-gray-500 mt-1 leading-snug">
                Sau khi thi DISC, user sẽ tự động chuyển sang làm trắc nghiệm
                Holland (Mật mã RIASEC).
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="Chọn Form Khảo sát (Intake Survey)">
              <el-select
                v-model="form.linkedSurveyId"
                placeholder="Chọn bài khảo sát..."
                class="w-full"
                clearable
                filterable
              >
                <el-option label="-- Không sử dụng --" :value="null" />
                <el-option
                  v-for="item in surveyOptions"
                  :key="item.id"
                  :label="`${item.title} (ID: ${item.id})`"
                  :value="item.id"
                />
              </el-select>

              <div class="text-[11px] text-gray-500 mt-1 leading-snug">
                Người dùng sẽ làm khảo sát này sau cùng để cung cấp thông tin
                cho AI phân tích.
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </div>

      <el-form-item label="Tiêu đề bài Test" prop="title">
        <el-input
          v-model="form.title"
          placeholder="Nhập tên bài kiểm tra..."
          size="large"
          maxlength="100"
          show-word-limit
          @input="handleTitleInput"
        />
      </el-form-item>

      <el-form-item label="Mô tả / Hướng dẫn" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="6"
          maxlength="500"
          show-word-limit
          placeholder="Mô tả về bài test này..."
          @input="handleDescInput"
        />
      </el-form-item>

      <div class="flex justify-end mt-4">
        <el-button
          v-permission="
            props.isCreate ? 'DISC_TEMPLATE_CREATE' : 'DISC_TEMPLATE_UPDATE'
          "
          type="primary"
          :loading="loading"
          @click="handleSave(formRef)"
          class="hover-lift"
        >
          {{ isCreate ? "Tạo bài Test" : "Lưu thay đổi" }}
        </el-button>
      </div>
    </el-form>
  </div>
</template>

<style scoped>
/* THÊM MỚI CSS ĐỂ LÀM MỜ INPUT AUTO-CODE */
.is-auto-code :deep(.el-input__wrapper) {
  background-color: #f5f7fa !important;
  box-shadow: 0 0 0 1px #e4e7ed inset !important;
}

.is-auto-code :deep(.el-input__inner) {
  color: #909399 !important;
  font-weight: 500;
  cursor: not-allowed !important;
}

.is-auto-code :deep(.el-input__prefix) {
  color: #909399;
}
</style>
