<!-- frontend/src/modules/system_governance/pages/SystemConfigView.vue -->
<template>
  <div class="page-container">
    <div class="page-header">
      <h1 class="page-title">Cấu hình Hệ thống</h1>
      <p class="page-subtitle">Quản lý tham số vận hành và Feature Flags.</p>
    </div>

    <el-card shadow="never" class="config-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="Tham số (System Rules)" name="rules">
          <el-table
            :data="store.systemRules"
            style="width: 100%"
            v-loading="loadingRules"
          >
            <el-table-column prop="ruleKey" label="Key" width="250">
              <template #default="{ row }">
                <el-tag type="info" effect="plain" class="font-mono">{{
                  row.ruleKey
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="Mô tả" />
            <el-table-column prop="ruleValue" label="Giá trị">
              <template #default="{ row }">
                <strong>{{ row.ruleValue }}</strong>
              </template>
            </el-table-column>
            <el-table-column align="right" width="100">
              <template #default="{ row }">
                <el-button
                  icon="Edit"
                  circle
                  size="small"
                  @click="openEditRule(row)"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="Tính năng (Feature Flags)" name="flags">
          <el-table
            :data="store.featureFlags"
            style="width: 100%"
            v-loading="loadingFlags"
          >
            <el-table-column prop="featureKey" label="Key" width="250">
              <template #default="{ row }">
                <el-tag type="warning" effect="plain" class="font-mono">{{
                  row.featureKey
                }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="Mô tả" />
            <el-table-column label="Trạng thái" width="150" align="center">
              <template #default="{ row }">
                <el-switch
                  v-model="row.isEnabled"
                  inline-prompt
                  active-text="ON"
                  inactive-text="OFF"
                  :loading="togglingFlag === row.featureKey"
                  :before-change="() => interceptToggle(row)"
                />
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="showEditModal" title="Cập nhật cấu hình" width="500px">
      <el-form label-position="top">
        <el-form-item label="Mô tả">
          <el-input v-model="editingRule.description" disabled />
        </el-form-item>
        <el-form-item label="Giá trị mới">
          <el-input v-model="editingRule.ruleValue" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditModal = false">Hủy</el-button>
        <el-button type="primary" @click="saveRule" :loading="savingRule">
          Lưu
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showOtpModal"
      title="Xác thực bảo mật"
      width="400px"
      align-center
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
    >
      <div style="text-align: center">
        <p style="margin-bottom: 10px">
          Bạn đang thay đổi tính năng:
          <strong>{{ pendingFlag?.featureKey }}</strong>
        </p>
        <p style="color: #666; font-size: 13px; margin-bottom: 20px">
          Mã xác nhận (OTP) đã được gửi đến email của bạn.
        </p>

        <div
          style="
            display: flex;
            gap: 10px;
            justify-content: center;
            margin-bottom: 20px;
          "
        >
          <el-input
            v-model="otpCode"
            placeholder="Nhập 6 số OTP"
            maxlength="6"
            style="width: 150px; text-align: center"
            class="font-mono"
          />
          <el-button type="default" @click="sendOtp" :disabled="countdown > 0">
            {{ countdown > 0 ? `${countdown}s` : "Gửi lại" }}
          </el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="cancelOtp">Hủy bỏ</el-button>
        <el-button
          type="primary"
          @click="confirmToggleWithOtp"
          :loading="verifyingOtp"
        >
          Xác nhận
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, reactive } from "vue";
import { useSuperAdminStore } from '@/modules/system_governance/stores/super-admin.store';
import { ElMessage } from "element-plus";
import { Edit } from "@element-plus/icons-vue"; // Import icon để dùng trong template nếu cần

const store = useSuperAdminStore();
const activeTab = ref("rules");
const loadingRules = ref(false);
const loadingFlags = ref(false);

// State cho Edit Rule
const showEditModal = ref(false);
const savingRule = ref(false);
const editingRule = reactive({ ruleKey: "", ruleValue: "", description: "" });

// State cho OTP & Feature Flags
const togglingFlag = ref<string | null>(null); // Để hiển thị loading trên switch
const showOtpModal = ref(false);
const otpCode = ref("");
const pendingFlag = ref<any>(null); // Lưu dòng (row) đang được thao tác
const verifyingOtp = ref(false);
const countdown = ref(0);

onMounted(async () => {
  loadingRules.value = true;
  loadingFlags.value = true;
  await Promise.all([store.fetchSystemRules(), store.fetchFeatureFlags()]);
  loadingRules.value = false;
  loadingFlags.value = false;
});

// --- LOGIC: EDIT SYSTEM RULES ---
const openEditRule = (row: any) => {
  Object.assign(editingRule, row);
  showEditModal.value = true;
};

const saveRule = async () => {
  savingRule.value = true;
  try {
    await store.updateSystemRule(editingRule.ruleKey, editingRule.ruleValue);
    ElMessage.success("Đã cập nhật");
    showEditModal.value = false;
    store.fetchSystemRules();
  } catch (e) {
    ElMessage.error("Lỗi cập nhật");
  } finally {
    savingRule.value = false;
  }
};

// --- LOGIC: OTP & FEATURE FLAGS ---

// 1. Chặn sự kiện Toggle Switch
const interceptToggle = (row: any) => {
  pendingFlag.value = row; // Lưu lại row đang thao tác
  otpCode.value = ""; // Reset input
  showOtpModal.value = true; // Mở modal

  // Tự động gửi OTP luôn khi mở modal nếu chưa có đếm ngược
  if (countdown.value <= 0) {
    sendOtp();
  }

  return false; // QUAN TRỌNG: Trả về false để switch KHÔNG tự đổi trạng thái trên UI
};

// 2. Gửi yêu cầu lấy OTP
const sendOtp = async () => {
  try {
    await store.requestOtpForAction();
    ElMessage.info("Đã gửi mã OTP về email.");
    startCountdown();
  } catch (e: any) {
    console.error(e);
    ElMessage.error(e.response?.data?.message || "Không thể gửi OTP.");
  }
};

// 3. Xác nhận OTP (Đây là phần Confirm bạn cần)
const confirmToggleWithOtp = async () => {
  if (!otpCode.value || otpCode.value.length < 6) {
    ElMessage.warning("Vui lòng nhập đủ 6 số OTP");
    return;
  }

  verifyingOtp.value = true;
  
  // Hiển thị loading nhỏ trên nút switch ở background (để đẹp UI)
  if (pendingFlag.value) {
    togglingFlag.value = pendingFlag.value.featureKey;
  }

  try {
    // Logic: Giá trị mới mong muốn là NGƯỢC LẠI với giá trị hiện tại
    const newValue = !pendingFlag.value.isEnabled;

    // Gọi API kèm OTP
    await store.toggleFeatureFlagWithOtp(
      pendingFlag.value.featureKey,
      newValue,
      otpCode.value
    );

    // THÀNH CÔNG:
    // Cập nhật UI Switch sang trạng thái mới (thủ công vì mình đã chặn ở interceptToggle)
    pendingFlag.value.isEnabled = newValue;
    
    ElMessage.success("Cập nhật thành công!");
    showOtpModal.value = false; // Đóng modal
  } catch (e: any) {
    console.error(e);
    ElMessage.error(e.response?.data?.message || "Mã OTP không đúng hoặc lỗi hệ thống");
  } finally {
    // Dọn dẹp state
    verifyingOtp.value = false;
    togglingFlag.value = null;
    pendingFlag.value = null;
  }
};

const cancelOtp = () => {
  showOtpModal.value = false;
  pendingFlag.value = null;
  otpCode.value = "";
  // Switch sẽ giữ nguyên trạng thái cũ vì interceptToggle đã trả về false
};

const startCountdown = () => {
  countdown.value = 60;
  const interval = setInterval(() => {
    countdown.value--;
    if (countdown.value <= 0) clearInterval(interval);
  }, 1000);
};
</script>

<style scoped>
.page-container {
  padding: 24px;
}
.font-mono {
  font-family: monospace;
}
.page-header {
  margin-bottom: 24px;
}
.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
}
.config-card {
  min-height: 500px;
}
</style>