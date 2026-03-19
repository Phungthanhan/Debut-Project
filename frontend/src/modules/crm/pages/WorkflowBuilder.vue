<template>
  <div class="p-6 min-h-screen bg-slate-50">
    <div class="flex justify-between items-end mb-8">
      <div>
        <div class="flex items-center gap-3 mb-1">
          <div
            class="w-10 h-10 rounded-xl bg-gradient-to-br from-teal-400 to-emerald-600 flex items-center justify-center shadow-lg shadow-emerald-200"
          >
            <span class="text-xl text-white">🤖</span>
          </div>
          <h1 class="text-2xl font-black text-slate-800 tracking-tight">
            Kịch Bản Tự Động
          </h1>
        </div>
        <p class="text-slate-500 text-sm ml-14">
          Cài đặt "Trợ lý ảo" tự động chăm sóc khách hàng thay cho Sale
        </p>
      </div>

      <el-button
        type="primary"
        @click="submitWorkflow"
        :loading="automationStore.isSubmitting"
        class="!rounded-xl !px-8 !h-11 !font-bold !bg-teal-600 hover:!bg-teal-700 !border-none shadow-xl shadow-teal-200 transition-all"
      >
        <span class="text-lg mr-2">🚀</span> Bật Trợ Lý Tự Động
      </el-button>
    </div>

    <div class="max-w-4xl mx-auto flex flex-col gap-6">
      <div
        class="bg-slate-800 rounded-2xl p-6 text-white shadow-xl relative overflow-hidden"
      >
        <div
          class="absolute top-0 right-0 w-32 h-32 bg-teal-500/20 rounded-full blur-3xl"
        ></div>
        <h3 class="text-teal-400 font-bold mb-3 flex items-center gap-2">
          <span>👁️</span> Tóm tắt cách Trợ lý hoạt động:
        </h3>
        <p class="text-lg leading-relaxed font-medium">
          "Khi một khách hàng
          <strong
            class="text-amber-300 border-b border-dashed border-amber-300"
            >{{ triggerText }}</strong
          >
          <span v-if="form.trigger.condition"
            >với điều kiện
            <strong class="text-amber-300"
              >[{{ form.trigger.condition }}]</strong
            ></span
          >, hệ thống sẽ chờ
          <strong class="text-teal-300"
            >{{ form.action.delayMinutes }} phút</strong
          >, sau đó tự động
          <strong
            class="text-pink-300 border-b border-dashed border-pink-300"
            >{{ actionText }}</strong
          >."
        </p>
      </div>

      <el-form
        :model="form"
        :rules="rules"
        ref="formRef"
        label-position="top"
        hide-required-asterisk
      >
        <el-card shadow="never" class="!rounded-2xl !border-slate-200 mb-6">
          <el-form-item prop="ruleName" class="mb-0">
            <template #label
              ><span class="font-bold text-slate-700"
                >Tên gợi nhớ cho kịch bản này</span
              ></template
            >
            <el-input
              v-model="form.ruleName"
              placeholder="VD: Nhắc nhở nộp học phí..."
              size="large"
              class="custom-input"
            />
          </el-form-item>
        </el-card>

        <div class="grid grid-cols-1 gap-6">
          <el-card
            shadow="never"
            class="!rounded-2xl !border-slate-200 overflow-visible relative"
          >
            <div
              class="absolute -left-3 top-6 w-6 h-6 rounded-full bg-amber-400 text-white flex items-center justify-center font-bold text-sm shadow-lg"
            >
              1
            </div>
            <div class="pl-4">
              <h3 class="font-bold text-slate-800 mb-1">
                Khi nào thì Trợ lý bắt đầu làm việc?
              </h3>
              <p class="text-slate-500 text-sm mb-4">
                Chọn một sự kiện để kích hoạt kịch bản
              </p>
              <div class="flex flex-col sm:flex-row gap-4">
                <el-form-item prop="trigger.type" class="mb-0 flex-1">
                  <el-select
                    v-model="form.trigger.type"
                    size="large"
                    class="w-full custom-select"
                  >
                    <el-option
                      label="Được gắn Tag (Nhãn nhu cầu)"
                      value="TAG_ADDED"
                    />
                    <el-option
                      label="Bị quá hạn xử lý (SLA Violated)"
                      value="SLA_VIOLATED"
                    />
                    <el-option
                      label="Trở thành khách Nóng (HOT Lead)"
                      value="BECAME_HOT"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item prop="trigger.condition" class="mb-0 flex-1">
                  <el-select
                    v-if="form.trigger.type === 'TAG_ADDED'"
                    v-model="form.trigger.condition"
                    size="large"
                    class="w-full custom-select"
                    placeholder="Chọn Tag nhu cầu..."
                  >
                    <el-option
                      v-for="tag in tagList"
                      :key="tag.id"
                      :label="tag.name"
                      :value="tag.code"
                    >
                      <span :style="{ color: tag.color }" class="font-bold mr-2"
                        >#</span
                      >
                      {{ tag.name }} ({{ tag.code }})
                    </el-option>
                  </el-select>

                  <el-input
                    v-else
                    v-model="form.trigger.condition"
                    placeholder="Nhập điều kiện cụ thể..."
                    size="large"
                    class="custom-input"
                  >
                    <template #prepend>Điều kiện =</template>
                  </el-input>
                </el-form-item>
              </div>
            </div>
          </el-card>

          <el-card
            shadow="never"
            class="!rounded-2xl !border-slate-200 overflow-visible relative"
          >
            <div
              class="absolute -left-3 top-6 w-6 h-6 rounded-full bg-teal-500 text-white flex items-center justify-center font-bold text-sm shadow-lg"
            >
              2
            </div>
            <div class="pl-4">
              <h3 class="font-bold text-slate-800 mb-1">
                Trợ lý có cần chờ đợi không?
              </h3>
              <p class="text-slate-500 text-sm mb-4">
                Thời gian tính từ lúc sự kiện xảy ra đến lúc hành động
              </p>
              <div class="flex items-center gap-3">
                <span class="text-slate-600 font-medium">Đợi đúng</span>
                <el-input-number
                  v-model="form.action.delayMinutes"
                  :min="0"
                  :max="10080"
                  size="large"
                  class="w-32"
                />
                <span class="text-slate-600 font-medium"
                  >phút rồi mới làm.</span
                >
                <span class="text-slate-400 text-sm italic ml-2"
                  >(Để số 0 nếu muốn làm ngay lập tức)</span
                >
              </div>
            </div>
          </el-card>

          <el-card
            shadow="never"
            class="!rounded-2xl !border-slate-200 overflow-visible relative"
          >
            <div
              class="absolute -left-3 top-6 w-6 h-6 rounded-full bg-pink-500 text-white flex items-center justify-center font-bold text-sm shadow-lg"
            >
              3
            </div>
            <div class="pl-4">
              <h3 class="font-bold text-slate-800 mb-1">
                Trợ lý sẽ tự động làm gì?
              </h3>
              <p class="text-slate-500 text-sm mb-4">
                Hành động tự động thay cho con người
              </p>
              <div class="flex flex-col sm:flex-row gap-4">
                <el-form-item prop="action.type" class="mb-0 flex-1">
                  <el-select
                    v-model="form.action.type"
                    size="large"
                    class="w-full custom-select"
                  >
                    <el-option label="Gửi Email tự động" value="SEND_EMAIL" />
                    <el-option label="Gửi tin nhắn SMS" value="SEND_SMS" />
                    <el-option
                      label="Gửi thông báo nhắc nhở Quản lý"
                      value="NOTIFY_MANAGER"
                    />
                  </el-select>
                </el-form-item>

                <el-form-item
                  v-if="['SEND_EMAIL', 'SEND_SMS'].includes(form.action.type)"
                  prop="action.templateId"
                  class="mb-0 flex-1"
                >
                  <el-select
                    v-model="form.action.templateId"
                    size="large"
                    class="w-full custom-select"
                    placeholder="Chọn Mẫu nội dung muốn gửi..."
                  >
                    <el-option
                      v-for="tpl in templateList"
                      :key="tpl.id"
                      :label="`[${tpl.type}] ${tpl.name}`"
                      :value="tpl.id"
                    />
                  </el-select>
                </el-form-item>
              </div>
            </div>
          </el-card>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from "vue";
import type { FormInstance, FormRules } from "element-plus";
import { useCrmAutomationStore } from "@/modules/crm/stores/crm-automation.store";
// 🌟 LỖI 1 ĐÃ SỬA: IMPORT THÊM FILE SERVICE VÀO ĐÂY
import { crmAutomationService } from "@/modules/crm/services/crm-automation.service";

const formRef = ref<FormInstance>();
const automationStore = useCrmAutomationStore();

// Biến lưu danh sách Template thật
const templateList = ref<any[]>([]);

const form = reactive({
  ruleName: "",
  trigger: {
    type: "TAG_ADDED",
    condition: "",
  },
  action: {
    type: "SEND_EMAIL",
    templateId: null as number | null,
    delayMinutes: 0,
  },
});

const triggerText = computed(() => {
  switch (form.trigger.type) {
    case "TAG_ADDED":
      return "được gắn thẻ (Tag)";
    case "SLA_VIOLATED":
      return "bị quá hạn chăm sóc";
    case "BECAME_HOT":
      return "trở thành khách tiềm năng (HOT)";
    default:
      return "thỏa mãn điều kiện";
  }
});

const actionText = computed(() => {
  switch (form.action.type) {
    case "SEND_EMAIL":
      return "gửi Email chăm sóc đến khách hàng";
    case "SEND_SMS":
      return "gửi tin nhắn SMS cho khách hàng";
    case "NOTIFY_MANAGER":
      return "báo động cho Quản lý biết";
    default:
      return "thực hiện hành động";
  }
});

const rules: FormRules = {
  ruleName: [
    {
      required: true,
      message: "Vui lòng đặt tên cho kịch bản",
      trigger: "blur",
    },
  ],
  "trigger.condition": [
    {
      required: true,
      message: "Vui lòng nhập điều kiện kích hoạt",
      trigger: "blur",
    },
  ],
  "action.templateId": [
    {
      required: true,
      validator: (rule, value, callback) => {
        if (["SEND_EMAIL", "SEND_SMS"].includes(form.action.type) && !value) {
          callback(new Error("Vui lòng chọn Mẫu nội dung (Viên đạn) để gửi"));
        } else {
          callback();
        }
      },
      trigger: "change",
    },
  ],
};

const submitWorkflow = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await automationStore.createWorkflow({
          ruleName: form.ruleName,
          trigger: form.trigger,
          action: form.action,
        });

        form.ruleName = "";
        form.trigger.condition = "";
        form.action.templateId = null;
        form.action.delayMinutes = 0;
        if (formRef.value) formRef.value.clearValidate();
      } catch (error) {
        console.error(error);
      }
    }
  });
};

// 🌟 THÊM BIẾN LƯU DANH SÁCH TAG
const tagList = ref<any[]>([]);

onMounted(async () => {
  // Lấy danh sách Template
  try {
    const tplRes = await crmAutomationService.getTemplates();
    const tplData = tplRes.data || tplRes;
    templateList.value = tplData.result || tplData.data || tplData || [];
  } catch (error) {
    console.error("Lỗi khi tải Template:", error);
  }

  // 🌟 LẤY DANH SÁCH TAGS TỪ DATABASE
  try {
    const tagRes = await crmAutomationService.getTags();
    const tagData = tagRes.data || tagRes;
    tagList.value = tagData.result || tagData.data || tagData || [];
  } catch (error) {
    console.error("Lỗi khi tải Tags:", error);
  }
});
</script>

<style scoped>
:deep(.custom-input .el-input__wrapper),
:deep(.custom-select .el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
  padding: 8px 14px;
  transition: all 0.2s;
}
:deep(.custom-input .el-input__wrapper.is-focus),
:deep(.custom-select .el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px #14b8a6 inset !important;
}
:deep(.el-input-group__prepend) {
  background-color: #f8fafc;
  color: #475569;
  font-weight: 600;
  border-right: none;
  border-top-left-radius: 10px;
  border-bottom-left-radius: 10px;
}
</style>
