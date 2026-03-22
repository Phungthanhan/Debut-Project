<template>
  <el-drawer
    v-model="visible"
    direction="rtl"
    size="480px"
    class="premium-drawer"
    :destroy-on-close="true"
    :with-header="false"
  >
    <div class="flex flex-col h-full bg-slate-50/50">
      <div
        class="p-6 bg-white border-b border-slate-100 shadow-[0_4px_20px_-10px_rgba(0,0,0,0.05)] relative z-10 flex justify-between items-center"
      >
        <div class="flex items-center gap-4">
          <div
            class="w-12 h-12 rounded-2xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-lg shadow-indigo-500/30"
          >
            <span class="text-2xl text-white">⚡</span>
          </div>
          <div>
            <h2
              class="text-xl font-extrabold bg-clip-text text-transparent bg-gradient-to-r from-slate-800 to-slate-600 tracking-tight"
            >
              Tạo Lead Nhanh
            </h2>
            <div class="flex items-center gap-2 mt-1">
              <span class="relative flex h-2 w-2">
                <span
                  class="animate-ping absolute inline-flex h-full w-full rounded-full bg-green-400 opacity-75"
                ></span>
                <span
                  class="relative inline-flex rounded-full h-2 w-2 bg-green-500"
                ></span>
              </span>
              <span class="text-xs font-semibold text-slate-500"
                >AI Scoring Ready</span
              >
            </div>
          </div>
        </div>
        <el-button
          circle
          @click="visible = false"
          class="!bg-slate-100 hover:!bg-slate-200 !border-none"
        >
          <span class="text-lg text-slate-500">✕</span>
        </el-button>
      </div>

      <div class="flex-1 overflow-y-auto p-6 custom-scrollbar">
        <div
          class="mb-6 p-4 bg-indigo-50/80 rounded-2xl border border-indigo-100/50"
        >
          <p class="text-[13px] text-indigo-800/80 leading-relaxed font-medium">
            💡 Ghi nhận nhanh nhu cầu của học viên tại lớp học. Hệ thống AI
            Engine sẽ tự động tổng hợp điểm và phân bổ cho đội Sale phù hợp
            nhất.
          </p>
        </div>

        <el-form
          :model="form"
          :rules="rules"
          ref="formRef"
          label-position="top"
          class="space-y-6"
        >
          <div class="input-group">
            <el-form-item prop="studentId">
              <template #label
                ><span class="font-bold text-slate-700 text-[15px]"
                  >👨‍🎓 Học viên có nhu cầu</span
                ></template
              >
              <el-select
                v-model="form.studentId"
                disabled
                class="w-full custom-select !bg-slate-100"
                size="large"
              >
                <el-option
                  v-for="student in classStudents"
                  :key="student.student_id"
                  :label="student.full_name"
                  :value="student.student_id"
                />
              </el-select>
            </el-form-item>
          </div>

          <div class="input-group">
            <el-form-item prop="tags">
              <template #label
                ><span class="font-bold text-slate-700 text-[15px]"
                  >🏷️ Nhãn nhu cầu (Tags)</span
                ></template
              >
              <el-select
                v-model="form.tags"
                multiple
                filterable
                placeholder="Nhấp để chọn nhãn nhu cầu..."
                class="w-full custom-select"
                size="large"
              >
                <el-option
                  v-for="tag in availableTags"
                  :key="tag.code"
                  :label="tag.name"
                  :value="tag.code"
                >
                  <span class="flex items-center justify-between w-full">
                    <span class="flex items-center gap-2 font-medium">
                      <span
                        class="w-2.5 h-2.5 rounded-full shadow-sm"
                        :style="{ backgroundColor: tag.color || '#4f46e5' }"
                      ></span>
                      {{ tag.name }}
                    </span>
                    <span
                      class="text-xs text-slate-400 font-mono font-semibold"
                      >{{ tag.code }}</span
                    >
                  </span>
                </el-option>
              </el-select>
            </el-form-item>
          </div>

          <div class="input-group">
            <el-form-item prop="instructorRating">
              <template #label
                ><span class="font-bold text-slate-700 text-[15px]"
                  >⭐ Giảng viên đánh giá mức độ</span
                ></template
              >
              <div
                class="p-4 border-2 border-dashed border-slate-200 rounded-2xl bg-white flex justify-center hover:border-yellow-400 transition-colors"
              >
                <el-rate
                  v-model="form.instructorRating"
                  :max="5"
                  size="large"
                  show-score
                  text-color="#f59e0b"
                  score-template="{value} Sao tiềm năng"
                  class="custom-rate"
                />
              </div>
            </el-form-item>
          </div>

          <div class="input-group">
            <el-form-item prop="quickNote">
              <template #label
                ><span class="font-bold text-slate-700 text-[15px]"
                  >📝 Ghi chú cho Sale (Tùy chọn)</span
                ></template
              >
              <el-input
                v-model="form.quickNote"
                type="textarea"
                :rows="4"
                placeholder="VD: Học sinh hỏi về học phí và lịch học, mong muốn du học vào năm sau. Cần gọi vào buổi tối..."
                class="custom-textarea"
              />
            </el-form-item>
          </div>
        </el-form>
      </div>

      <div
        class="p-5 bg-white border-t border-slate-100 flex justify-end gap-3 shadow-[0_-4px_20px_-10px_rgba(0,0,0,0.05)] relative z-10"
      >
        <el-button
          @click="visible = false"
          class="!rounded-xl !px-6 !h-12 hover:!bg-slate-100 font-semibold text-slate-600 border-none"
        >
          Hủy bỏ
        </el-button>
        <el-button
          type="primary"
          @click="submitForm"
          :loading="leadStore.isSubmitting"
          class="!rounded-xl !px-8 !h-12 !font-bold !bg-gradient-to-r !from-indigo-600 !to-purple-600 border-none shadow-[0_8px_15px_-3px_rgba(99,102,241,0.4)] hover:shadow-[0_12px_20px_-3px_rgba(99,102,241,0.5)] transition-all hover:-translate-y-0.5"
        >
          <span class="text-lg mr-2">🚀</span> Bắn Lead Cho Sale
        </el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { crmConfigService } from "@/modules/crm/services/crm-config.service";
import { useCrmLeadStore } from "@/modules/crm/stores/crm-lead.store";
import { ElMessage } from "element-plus";

const visible = ref(false);
const formRef = ref<FormInstance>();
const availableTags = ref<any[]>([]);

// 🌟 Khai báo biến chứa danh sách học sinh thật
const classStudents = ref<any[]>([]);

const leadStore = useCrmLeadStore();

const form = reactive({
  studentId: null as number | null,
  classId: null as number | null,
  instructorRating: 3,
  tags: [] as string[], // 🌟 Đã sửa từ tagIds thành tags (mảng String)
  quickNote: "",
});

// 🌟 Hàm open nhận đủ 3 tham số để đổ dữ liệu động
const open = (
  currentClassId: number,
  targetStudentId: number,
  students: any[],
) => {
  form.classId = currentClassId;
  form.studentId = targetStudentId;

  // Gán mảng học sinh thật vào dropdown
  classStudents.value = students || [];

  form.tags = [];
  form.quickNote = "";
  form.instructorRating = 3;

  visible.value = true;
};

const rules: FormRules = {
  studentId: [
    { required: true, message: "Vui lòng chọn học viên", trigger: "change" },
  ],
  instructorRating: [
    { required: true, message: "Vui lòng đánh giá sao", trigger: "change" },
  ],
};

onMounted(async () => {
  try {
    availableTags.value = await crmConfigService.getTags();
  } catch (error) {
    console.error("Không tải được Tags", error);
  }
});

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      // 🌟 1. IN RA CONSOLE ĐỂ KIỂM TRA TRƯỚC KHI GỬI
      console.log(
        "📦 Dữ liệu chuẩn bị gửi xuống Backend:",
        JSON.parse(JSON.stringify(form)),
      );

      try {
        await leadStore.quickCapture(form);
        setTimeout(() => {
          visible.value = false;
        }, 500);
      } catch (error: any) {
        // 🌟 2. BẮT CHI TIẾT LỖI TỪ BACKEND TRẢ VỀ
        console.error("❌ Chi tiết lỗi Backend từ chối:", error.response?.data);

        // Hiển thị thẳng cái lỗi của Backend ra màn hình cho dễ sửa
        const errorMsg =
          error.response?.data?.message ||
          JSON.stringify(error.response?.data) ||
          "Lỗi 400: Sai định dạng dữ liệu";
        ElMessage.error(errorMsg);
      }
    }
  });
};

defineExpose({ open });
</script>

<style scoped>
:deep(.el-drawer__body) {
  padding: 0 !important;
}

:deep(.custom-select .el-input__wrapper),
:deep(.custom-textarea .el-textarea__inner) {
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  padding: 12px 16px;
  transition: all 0.2s ease;
}

:deep(.custom-select .el-input__wrapper:hover),
:deep(.custom-textarea .el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #cbd5e1 inset;
}

:deep(.custom-select .el-input__wrapper.is-focus),
:deep(.custom-textarea .el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px #6366f1 inset !important;
  background-color: #ffffff;
}

:deep(.custom-rate .el-rate__icon) {
  font-size: 32px;
  margin-right: 8px;
  transition: transform 0.2s;
}
:deep(.custom-rate .el-rate__icon.hover) {
  transform: scale(1.2);
}
:deep(.custom-rate .el-rate__text) {
  font-weight: 700;
  margin-left: 12px;
  font-size: 16px;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 20px;
}
</style>
