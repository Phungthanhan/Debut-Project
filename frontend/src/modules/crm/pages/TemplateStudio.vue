<template>
  <div class="p-6 min-h-screen bg-slate-50">
    <div class="flex justify-between items-end mb-8">
      <div>
        <div class="flex items-center gap-3 mb-1">
          <div
            class="w-10 h-10 rounded-xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-lg shadow-indigo-200"
          >
            <span class="text-xl text-white">🪄</span>
          </div>
          <h1 class="text-2xl font-black text-slate-800 tracking-tight">
            Thiết Kế Mẫu
          </h1>
        </div>
        <p class="text-slate-500 text-sm ml-14">
          Thiết kế mẫu truyền thông tự động cho chiến dịch Marketing
        </p>
      </div>

      <el-button
        type="primary"
        @click="submitTemplate"
        :loading="automationStore.isSubmitting"
        class="!rounded-xl !px-8 !h-11 !font-bold !bg-slate-800 hover:!bg-slate-700 !border-none shadow-xl shadow-slate-200 transition-all hover:-translate-y-0.5"
      >
        <span class="text-lg mr-2">💾</span> Lưu Mẫu Truyền Thông
      </el-button>
    </div>

    <el-form
      :model="form"
      :rules="rules"
      ref="formRef"
      label-position="top"
      hide-required-asterisk
    >
      <div class="flex flex-col lg:flex-row gap-6">
        <div class="w-full lg:w-1/3 flex flex-col gap-6">
          <el-card shadow="never" class="!rounded-2xl !border-slate-200">
            <h3
              class="font-bold text-slate-800 mb-5 pb-3 border-b border-slate-100 flex items-center gap-2"
            >
              <span>⚙️</span> Thông tin cơ bản
            </h3>

            <el-form-item prop="name">
              <template #label>
                <span class="font-semibold text-slate-700 text-[14px]"
                  >Tên mẫu truyền thông
                  <span class="text-red-500">*</span></span
                >
              </template>
              <el-input
                v-model="form.name"
                placeholder="VD: Cẩm nang du học VIP..."
                class="custom-input"
                size="large"
              />
            </el-form-item>

            <el-form-item prop="type">
              <template #label>
                <span class="font-semibold text-slate-700 text-[14px]"
                  >Kênh gửi</span
                >
              </template>
              <el-radio-group v-model="form.type" class="w-full custom-radio">
                <el-radio-button value="EMAIL" class="flex-1 text-center"
                  >📧 Email HTML</el-radio-button
                >
                <el-radio-button value="SMS" class="flex-1 text-center"
                  >📱 SMS</el-radio-button
                >
              </el-radio-group>
            </el-form-item>
          </el-card>

          <el-card
            shadow="never"
            class="!rounded-2xl !border-indigo-100 bg-indigo-50/50"
          >
            <div class="flex items-center gap-2 mb-2">
              <span class="text-lg">🧩</span>
              <h3 class="font-bold text-indigo-900">
                Biến Động (Dynamic Tags)
              </h3>
            </div>
            <p class="text-[13px] text-indigo-600/80 mb-5 leading-relaxed">
              Click vào các thẻ dưới đây để tự động chèn biến cá nhân hóa vào vị
              trí đang soạn thảo.
            </p>

            <div class="flex flex-wrap gap-2.5">
              <el-tooltip
                v-for="v in availableVariables"
                :key="v.code"
                :content="v.code"
                placement="top"
              >
                <button
                  type="button"
                  @click="insertVariable(v.code)"
                  class="px-3 py-1.5 bg-white border border-indigo-200 rounded-lg text-[13px] font-semibold text-indigo-700 hover:bg-indigo-600 hover:text-white hover:border-indigo-600 transition-all shadow-sm flex items-center gap-1.5"
                >
                  <span class="text-[10px] opacity-70">⬡</span> {{ v.label }}
                </button>
              </el-tooltip>
            </div>
          </el-card>
        </div>

        <div class="w-full lg:w-2/3 flex flex-col gap-6">
          <el-card
            shadow="never"
            class="!rounded-2xl !border-slate-200 h-full flex flex-col"
          >
            <el-form-item prop="content" class="mb-0 flex-1">
              <template #label>
                <div class="flex items-center gap-2 mb-1 w-full">
                  <span class="font-bold text-slate-800 text-[15px]"
                    >📝 Nội dung chi tiết
                    <span class="text-red-500">*</span></span
                  >
                  <span
                    class="text-[13px] text-slate-400 font-normal border-l border-slate-200 pl-2"
                    >Hỗ trợ định dạng HTML cơ bản</span
                  >
                </div>
              </template>

              <el-input
                ref="contentInputRef"
                v-model="form.content"
                type="textarea"
                :rows="12"
                placeholder="Xin chào {{student_name}}, bắt đầu soạn thảo nội dung tại đây..."
                class="premium-editor"
              />
            </el-form-item>
          </el-card>

          <el-card
            shadow="never"
            class="!rounded-2xl !border-slate-200 bg-[#1e293b] text-slate-100"
          >
            <h3
              class="font-bold text-slate-300 mb-4 text-sm flex items-center gap-2"
            >
              <span
                class="w-2.5 h-2.5 rounded-full bg-green-400 animate-pulse border-2 border-green-200/20"
              ></span>
              Live Preview (Dành cho Học viên Nguyễn Văn A)
            </h3>
            <div
              class="p-5 rounded-xl bg-[#0f172a] border border-slate-700/50 min-h-[120px] text-[15px] leading-relaxed font-sans whitespace-pre-wrap shadow-inner"
              v-html="previewContent"
            ></div>
          </el-card>
        </div>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { useCrmAutomationStore } from "@/modules/crm/stores/crm-automation.store";

const formRef = ref<FormInstance>();
const contentInputRef = ref();

const automationStore = useCrmAutomationStore();

const form = reactive({
  name: "",
  type: "EMAIL",
  content: "",
  variables: [] as string[],
});

const rules: FormRules = {
  name: [{ required: true, message: "Vui lòng nhập tên mẫu", trigger: "blur" }],
  content: [
    { required: true, message: "Vui lòng nhập nội dung", trigger: "blur" },
  ],
};

const availableVariables = [
  { label: "Tên Học Viên", code: "{{student_name}}" },
  { label: "Tên Lớp Học", code: "{{class_name}}" },
  { label: "Người Hỗ Trợ", code: "{{sale_name}}" },
  { label: "Link Thanh Toán", code: "{{payment_link}}" },
];

const insertVariable = (variableCode: string) => {
  const cleanVarCode = variableCode.replace(/[{}]/g, "");
  if (!form.variables.includes(cleanVarCode)) {
    form.variables.push(cleanVarCode);
  }

  const inputEl = contentInputRef.value?.textarea;
  if (inputEl) {
    const startPos = inputEl.selectionStart;
    const endPos = inputEl.selectionEnd;

    form.content =
      form.content.substring(0, startPos) +
      variableCode +
      form.content.substring(endPos, form.content.length);

    setTimeout(() => {
      inputEl.focus();
      inputEl.setSelectionRange(
        startPos + variableCode.length,
        startPos + variableCode.length,
      );
    }, 0);
  } else {
    form.content += variableCode;
  }
};

const previewContent = computed(() => {
  if (!form.content)
    return '<span class="text-slate-500 italic font-light">Chưa có nội dung. Bạn hãy gõ thử gì đó nhé...</span>';

  let preview = form.content;
  preview = preview.replace(
    /{{student_name}}/g,
    '<strong class="text-[#facc15] bg-[#facc15]/10 px-1.5 py-0.5 rounded-md mx-0.5">Nguyễn Văn A</strong>',
  );
  preview = preview.replace(
    /{{class_name}}/g,
    '<strong class="text-[#facc15] bg-[#facc15]/10 px-1.5 py-0.5 rounded-md mx-0.5">Lớp học định hướng</strong>',
  );
  preview = preview.replace(
    /{{sale_name}}/g,
    '<strong class="text-[#facc15] bg-[#facc15]/10 px-1.5 py-0.5 rounded-md mx-0.5">Trần Sale</strong>',
  );
  preview = preview.replace(
    /{{payment_link}}/g,
    '<a href="#" class="text-[#38bdf8] underline decoration-[#38bdf8]/40 underline-offset-4 hover:decoration-[#38bdf8] transition-colors mx-0.5">Link thanh toán</a>',
  );
  return preview;
});

const submitTemplate = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await automationStore.createTemplate({
          name: form.name,
          type: form.type,
          content: form.content,
          variables: form.variables,
        });

        form.name = "";
        form.content = "";
        form.variables = [];
        if (formRef.value) formRef.value.clearValidate();
      } catch (error) {
        console.error(error);
      }
    }
  });
};
</script>

<style scoped>
:deep(.custom-input .el-input__wrapper) {
  border-radius: 8px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  padding: 8px 14px;
  transition: all 0.2s;
}
:deep(.custom-input .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #6366f1 inset !important;
}

:deep(.custom-radio .el-radio-button__inner) {
  border-radius: 8px !important;
  border: 1px solid #e2e8f0;
  box-shadow: none !important;
  margin-right: 12px;
  background: white;
  color: #64748b;
  font-weight: 600;
  transition: all 0.2s;
}
:deep(.custom-radio .el-radio-button.is-active .el-radio-button__inner) {
  background-color: #f8fafc;
  color: #0f172a;
  border-color: #cbd5e1;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05) !important;
}
:deep(.custom-radio .el-radio-button:last-child .el-radio-button__inner) {
  margin-right: 0;
}

:deep(.premium-editor .el-textarea__inner) {
  font-family: "Inter", system-ui, sans-serif;
  font-size: 15px;
  line-height: 1.8;
  padding: 16px;
  border-radius: 12px;
  background-color: #f8fafc;
  border: 1px solid #e2e8f0;
  color: #1e293b;
  resize: vertical;
  transition: all 0.2s;
}
:deep(.premium-editor .el-textarea__inner:focus) {
  box-shadow: 0 0 0 2px #e0e7ff;
  border-color: #818cf8;
  background-color: #ffffff;
}
</style>
