<template>
  <div class="page-container bg-slate-50 min-h-screen p-8">
    <div class="page-header flex justify-between items-center mb-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">Cấu hình Hệ thống</h1>
        <p class="text-slate-500 text-sm mt-1">
          Quản lý tham số vận hành và Tính năng (Feature Flags).
        </p>
      </div>
    </div>

    <BaseCard class="config-card border-none shadow-sm bg-white p-2">
      <el-tabs v-model="activeTab" class="px-4 pt-2">
        <el-tab-pane label="Tham số (System Rules)" name="rules">
          <div class="w-full overflow-x-auto mt-4">
            <div class="min-w-[1000px]">
              <BaseTable
                :data="store.systemRules"
                :columns="rulesColumns"
                v-loading="loadingRules"
              />
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="Tính năng (Feature Flags)" name="flags">
          <div class="w-full overflow-x-auto mt-4">
            <div class="min-w-[1000px]">
              <BaseTable
                :data="store.featureFlags"
                :columns="flagsColumns"
                v-loading="loadingFlags"
              />
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </BaseCard>

    <el-dialog
      v-model="showEditModal"
      title="Cập nhật cấu hình"
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="form-layout pt-2">
        <div class="form-group mb-4">
          <label class="block text-[13px] font-semibold text-slate-600 mb-1.5">Mô tả cấu hình</label>
          <BaseInput v-model="editingRule.description" disabled />
        </div>
        <div class="form-group mb-2">
          <label class="block text-[13px] font-semibold text-slate-600 mb-1.5">
            Giá trị mới <span class="text-red-500">*</span>
          </label>
          <BaseInput
            v-model="editingRule.ruleValue"
            placeholder="Nhập giá trị cấu hình (Hỗ trợ JSON)"
            :error="formErrors.ruleValue"
            @input="clearError('ruleValue')"
          />
        </div>
      </div>
      <template #footer>
        <div class="flex justify-end gap-3 mt-2">
          <BaseButton variant="outline" @click="showEditModal = false">
            Hủy
          </BaseButton>
          <BaseButton variant="primary" @click="saveRule">
            Lưu thay đổi
          </BaseButton>
        </div>
      </template>
    </el-dialog>

    <BaseDialog
      :isOpen="showConfirmSave"
      title="Xác nhận cập nhật"
      description="Bạn có chắc chắn muốn thay đổi giá trị cấu hình này? Thao tác này có thể ảnh hưởng đến vận hành của hệ thống."
      confirmText="Đồng ý lưu"
      cancelText="Hủy bỏ"
      :loading="savingRule" 
      @confirm="executeSaveRule"
      @cancel="showConfirmSave = false"
    />

    <el-dialog
      v-model="showOtpModal"
      title="Xác thực bảo mật"
      width="400px"
      :close-on-click-modal="false"
      :show-close="false"
    >
      <div class="text-center pb-4 pt-2">
        <p class="mb-3 text-slate-700">
          Bạn đang thay đổi tính năng:
          <strong class="text-red-500 bg-red-50 px-2 py-0.5 rounded ml-1">{{ pendingFlag?.featureKey }}</strong>
        </p>
        <p class="text-slate-500 text-[13px] mb-6">
          Mã xác nhận (OTP) đã được gửi đến email của bạn.
        </p>

        <div class="flex justify-center gap-2 mb-2">
          <BaseInput
            v-model="otpCode"
            placeholder="Nhập 6 số OTP"
            maxlength="6"
            class="font-mono text-center w-32"
            :error="formErrors.otpCode"
            @input="clearError('otpCode')"
          />
          <BaseButton
            variant="outline"
            @click="sendOtp"
            :disabled="countdown > 0"
          >
            {{ countdown > 0 ? `${countdown}s` : "Gửi lại" }}
          </BaseButton>
        </div>
      </div>

      <template #footer>
        <div class="flex justify-center gap-3">
          <BaseButton variant="outline" @click="cancelOtp">Hủy bỏ</BaseButton>
          <BaseButton
            variant="primary"
            @click="confirmToggleWithOtp"
            :loading="verifyingOtp"
          >
            Xác nhận
          </BaseButton>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref, reactive, h } from "vue";
import { Edit } from "lucide-vue-next";
import { useSuperAdminStore } from "@/modules/system_governance/stores/super-admin.store";
import { ElMessage } from "element-plus";
import BaseCard from "@/shared/components/base/BaseCard.vue";
import BaseTable from "@/shared/components/base/BaseTable.vue";
import BaseButton from "@/shared/components/base/BaseButton.vue";
import BaseBadge from "@/shared/components/base/BaseBadge.vue";
import BaseSwitch from "@/shared/components/base/BaseSwitch.vue";
import BaseInput from "@/shared/components/base/BaseInput.vue";
import BaseDialog from "@/shared/components/base/BaseDialog.vue";

// --- FIX 4: TYPESCRIPT INTERFACES CHUẨN ---
interface SystemRule {
  key?: string;
  ruleKey?: string;
  value?: string;
  ruleValue?: string;
  description: string;
}

interface FeatureFlag {
  featureKey: string;
  description: string;
  isEnabled: boolean;
}

const store = useSuperAdminStore();
const activeTab = ref("rules");
const loadingRules = ref(false);
const loadingFlags = ref(false);

const showEditModal = ref(false);
const showConfirmSave = ref(false);
const savingRule = ref(false);
const editingRule = reactive({ ruleKey: "", ruleValue: "", description: "" });
const formErrors = reactive({ ruleValue: "", otpCode: "" });

const togglingFlag = ref<string | null>(null);
const showOtpModal = ref(false);
const otpCode = ref("");
const pendingFlag = ref<FeatureFlag | null>(null);
const verifyingOtp = ref(false);
const countdown = ref(0);

onMounted(async () => {
  loadingRules.value = true;
  loadingFlags.value = true;
  await Promise.all([store.fetchSystemRules(), store.fetchFeatureFlags()]);
  loadingRules.value = false;
  loadingFlags.value = false;
});

// --- FIX 1: CHỐNG RÒ RỈ BỘ NHỚ (MEMORY LEAK) ---
let countdownInterval: any = null;

onUnmounted(() => {
  if (countdownInterval) clearInterval(countdownInterval);
});

// ==========================================
// BẢNG 1: SYSTEM RULES (THAM SỐ)
// ==========================================
const rulesColumns = [
  {
    key: "key", // 🟢 SỬA TỪ "ruleKey" THÀNH "key" ĐỂ KHỚP VỚI BACKEND
    label: "Key",
    filterable: true,
    render: (val: string) =>
      h(
        "div",
        { class: "w-[250px] px-4 py-4" },
        h(BaseBadge, { type: "info", class: "font-mono" }, () => val || "UNKNOWN"),
      ),
  },
  {
    key: "description",
    label: "Mô tả",
    filterable: true,
    render: (val: string) =>
      h(
        "div",
        {
          class:
            "min-w-[300px] px-4 py-4 text-[13px] text-slate-600 leading-relaxed",
        },
        val,
      ),
  },
  {
    key: "value", // 🟢 SỬA TỪ "ruleValue" THÀNH "value" ĐỂ KHỚP VỚI BACKEND
    label: "Giá trị",
    render: (val: string) =>
      h(
        "div",
        { class: "w-[200px] px-4 py-4 font-bold text-slate-800 break-all" },
        val || "TRỐNG",
      ),
  },
  {
    key: "actions",
    label: "Thao tác",
    render: (_: unknown, row: SystemRule) =>
      h("div", { class: "w-[120px] px-4 py-4 flex justify-end" }, [
        h(
          BaseButton,
          {
            variant: "outline",
            size: "sm",
            class:
              "flex items-center text-slate-600 hover:text-primary-600 hover:bg-blue-50 transition-colors",
            onClick: () => openEditRule(row),
          },
          () => [h(Edit, { class: "w-3.5 h-3.5 mr-2" }), "Sửa"],
        ),
      ]),
  },
];

const flagsColumns = [
  {
    key: "featureKey",
    label: "Key",
    filterable: true,
    render: (val: string) =>
      h("div", { class: "w-[250px] px-4 py-4" },
        h(BaseBadge, { type: "warning", class: "font-mono" }, () => val),
      ),
  },
  {
    key: "description",
    label: "Mô tả",
    filterable: true,
    render: (val: string) =>
      h("div", { class: "min-w-[350px] px-4 py-4 text-[13px] text-slate-600 leading-relaxed" }, val),
  },
  {
    key: "isEnabled",
    label: "Trạng thái",
    render: (val: boolean, row: FeatureFlag) =>
      h("div", { class: "w-[150px] px-4 py-4 flex items-center justify-center" }, [
        h(BaseSwitch, {
          modelValue: val,
          // Chặn update tự động, ép phải qua OTP
          "onUpdate:modelValue": () => interceptToggle(row),
        }),
      ]),
  },
];

const clearError = (field: keyof typeof formErrors) => {
  formErrors[field] = "";
};

const validateRuleForm = (): boolean => {
  let isValid = true;
  formErrors.ruleValue = "";
  const value = editingRule.ruleValue.trim();

  if (!value) {
    formErrors.ruleValue = "Giá trị không được để trống";
    isValid = false;
  // FIX 3: Bỏ chặn {}, cho phép lưu cấu hình dạng JSON
  } else if (/[<>]/.test(value)) {
    formErrors.ruleValue = "Giá trị không được chứa ký tự HTML (<, >)";
    isValid = false;
  }
  return isValid;
};

const validateOtp = (): boolean => {
  formErrors.otpCode = "";
  const code = otpCode.value.trim();

  if (!code) {
    formErrors.otpCode = "Vui lòng nhập mã OTP";
    return false;
  }
  if (!/^\d{6}$/.test(code)) {
    formErrors.otpCode = "Mã OTP phải gồm đúng 6 chữ số";
    return false;
  }
  return true;
};

const openEditRule = (row: SystemRule) => {
  editingRule.ruleKey = row.ruleKey || row.key || "";
  editingRule.ruleValue = row.ruleValue || row.value || "";
  editingRule.description = row.description;

  clearError("ruleValue");
  showEditModal.value = true;
};

const saveRule = () => {
  if (!validateRuleForm()) {
    ElMessage.warning("Vui lòng nhập thông tin hợp lệ trước khi lưu!");
    return;
  }
  showConfirmSave.value = true;
};

const executeSaveRule = async () => {
  savingRule.value = true;
  try {
    await store.updateSystemRule(editingRule.ruleKey, editingRule.ruleValue);
    ElMessage.success("Đã cập nhật cấu hình thành công");
    showConfirmSave.value = false;
    showEditModal.value = false;
    store.fetchSystemRules();
  } catch (e) {
    ElMessage.error("Lỗi cập nhật cấu hình. Vui lòng thử lại.");
  } finally {
    savingRule.value = false;
  }
};

const interceptToggle = (row: FeatureFlag) => {
  pendingFlag.value = row;
  otpCode.value = "";
  clearError("otpCode");
  showOtpModal.value = true;

  if (countdown.value <= 0) {
    sendOtp();
  }
  return false; // Ép Switch không được tự gạt
};

const sendOtp = async () => {
  try {
    await store.requestOtpForAction();
    ElMessage.info("Đã gửi mã OTP về email.");
    startCountdown();
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Không thể gửi OTP.");
  }
};

const confirmToggleWithOtp = async () => {
  if (!validateOtp()) return;

  verifyingOtp.value = true;
  if (pendingFlag.value) {
    togglingFlag.value = pendingFlag.value.featureKey;
  }

  try {
    const newValue = !pendingFlag.value.isEnabled;
    await store.toggleFeatureFlagWithOtp(
      pendingFlag.value.featureKey,
      newValue,
      otpCode.value,
    );

    pendingFlag.value.isEnabled = newValue;
    ElMessage.success("Đổi trạng thái Feature Flag thành công!");
    showOtpModal.value = false;
    
    // FIX 2: CHỈ XÓA FLAG KHI THÀNH CÔNG (Hoặc khi Hủy). Chống gãy luồng nhập lại OTP.
    togglingFlag.value = null;
    pendingFlag.value = null;
  } catch (e: any) {
    formErrors.otpCode = "Mã OTP không đúng hoặc đã hết hạn";
  } finally {
    verifyingOtp.value = false;
  }
};

const cancelOtp = () => {
  showOtpModal.value = false;
  pendingFlag.value = null; // Hủy thì mới clear cờ
  otpCode.value = "";
  clearError("otpCode");
};

const startCountdown = () => {
  countdown.value = 60;
  if (countdownInterval) clearInterval(countdownInterval);
  
  countdownInterval = setInterval(() => {
    countdown.value--;
    if (countdown.value <= 0) clearInterval(countdownInterval);
  }, 1000);
};
</script>

<style scoped>
:deep(.base-table) {
  width: 100%;
  table-layout: auto;
}
:deep(.base-table th) {
  padding: 16px !important;
  background-color: #f8fafc !important;
  color: #64748b !important;
  font-size: 11px !important;
  font-weight: 800 !important;
  text-transform: uppercase;
  border-bottom: 2px solid #f1f5f9;
  text-align: left !important;
}
:deep(.base-table td) {
  padding: 0 !important;
}

:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #e2e8f0;
}
:deep(.el-tabs__item) {
  font-weight: 600;
  color: #64748b;
}
:deep(.el-tabs__item.is-active) {
  color: var(--color-primary);
}
</style>