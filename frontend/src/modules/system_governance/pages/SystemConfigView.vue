<template>
  <div class="p-6 max-w-6xl mx-auto">
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-900">Cấu hình Hệ thống</h1>
      <p class="text-gray-500">Quản lý các tham số vận hành và bật/tắt tính năng (Feature Flags).</p>
    </div>

    <el-tabs type="border-card" class="rounded-lg shadow-sm">
      
      <el-tab-pane label="Feature Flags (Tính năng)">
        <div class="p-4">
          <el-alert title="Lưu ý: Tắt tính năng có thể ảnh hưởng đến trải nghiệm người dùng." type="warning" show-icon class="mb-4"/>
          
          <el-table :data="store.featureFlags" v-loading="loading">
            <el-table-column prop="featureKey" label="Mã tính năng" width="250">
              <template #default="{ row }">
                <el-tag effect="plain" class="font-mono">{{ row.featureKey }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="Mô tả" />
            <el-table-column label="Trạng thái" width="200" align="right">
              <template #default="{ row }">
                <div class="flex items-center justify-end gap-3">
                  <span class="text-sm" :class="row.isEnabled ? 'text-green-600 font-bold' : 'text-gray-400'">
                    {{ row.isEnabled ? 'ĐANG BẬT' : 'ĐANG TẮT' }}
                  </span>
                  <el-switch
                    v-model="row.isEnabled"
                    :loading="togglingKey === row.featureKey"
                    :before-change="() => handleToggleInterception(row)"
                  />
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="Tham số Vận hành">
        <el-table :data="store.systemRules" stripe>
          <el-table-column prop="ruleKey" label="Tham số" width="300" />
          <el-table-column prop="ruleValue" label="Giá trị hiện tại">
            <template #default="{ row }">
              <div class="font-mono bg-gray-100 px-2 py-1 rounded w-fit">{{ row.ruleValue }}</div>
            </template>
          </el-table-column>
          <el-table-column align="right" width="100">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditRule(row)">Chỉnh sửa</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showOtpModal" title="Xác thực Bảo mật" width="400px" center destroy-on-close :show-close="false">
      <div class="text-center">
        <div class="mb-4 text-gray-600">
          Bạn đang thay đổi trạng thái của: <br>
          <strong class="text-lg text-black">{{ pendingRow?.featureKey }}</strong>
        </div>
        <p class="text-sm text-gray-500 mb-4">Vui lòng nhập mã OTP đã được gửi đến email của bạn.</p>
        
        <el-input 
          v-model="otpCode" 
          placeholder="● ● ● ● ● ●" 
          class="text-center font-mono text-xl mb-4" 
          maxlength="6"
          input-style="text-align: center; letter-spacing: 4px;"
        />
        
        <div class="flex justify-between text-sm mb-4">
          <span class="text-gray-400">Hết hạn trong: {{ countdown }}s</span>
          <el-button link type="primary" :disabled="countdown > 0" @click="requestOtp">Gửi lại mã</el-button>
        </div>
      </div>
      <template #footer>
        <div class="flex gap-2 w-full">
          <el-button class="flex-1" @click="cancelToggle">Hủy bỏ</el-button>
          <el-button type="primary" class="flex-1" :loading="verifying" @click="confirmToggle">Xác nhận</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="showRuleModal" title="Cập nhật tham số" width="500px">
      <el-form label-position="top">
        <el-form-item label="Mã tham số">
          <el-input v-model="editingRule.ruleKey" disabled />
        </el-form-item>
        <el-form-item label="Giá trị mới">
          <el-input v-model="editingRule.ruleValue" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRuleModal = false">Hủy</el-button>
        <el-button type="primary" @click="saveRule">Lưu</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive } from "vue";
import { useSystemSettingStore } from '@/modules/system_governance/stores/system-setting.store';
import { ElMessage } from "element-plus";

const store = useSystemSettingStore();
const loading = ref(false);
const togglingKey = ref("");

// OTP State
const showOtpModal = ref(false);
const pendingRow = ref<any>(null);
const otpCode = ref("");
const countdown = ref(0);
const verifying = ref(false);

// Rule State
const showRuleModal = ref(false);
const editingRule = reactive({ ruleKey: "", ruleValue: "" });

onMounted(async () => {
  loading.value = true;
  await Promise.all([store.fetchFeatureFlags(), store.fetchSystemRules()]);
  loading.value = false;
});

// FEATURE FLAG LOGIC
const handleToggleInterception = (row: any) => {
  pendingRow.value = row;
  otpCode.value = "";
  showOtpModal.value = true;
  requestOtp(); // Gửi OTP ngay khi mở modal
  return false; // Chặn switch đổi màu ngay lập tức
};

const requestOtp = async () => {
  await store.requestOtpForAction();
  startCountdown();
};

const confirmToggle = async () => {
  if (otpCode.value.length < 6) return ElMessage.warning("Vui lòng nhập đủ 6 số OTP");
  
  verifying.value = true;
  try {
    const newValue = !pendingRow.value.isEnabled; // Đảo ngược giá trị cũ
    await store.toggleFeatureFlagWithOtp(pendingRow.value.featureKey, newValue, otpCode.value);
    
    // Update UI thủ công sau khi thành công
    pendingRow.value.isEnabled = newValue;
    ElMessage.success("Cập nhật thành công!");
    showOtpModal.value = false;
  } catch (e) {
    // Error handled in store
  } finally {
    verifying.value = false;
  }
};

const cancelToggle = () => {
  showOtpModal.value = false;
  pendingRow.value = null;
};

const startCountdown = () => {
  countdown.value = 60;
  const interval = setInterval(() => {
    countdown.value--;
    if (countdown.value <= 0) clearInterval(interval);
  }, 1000);
};

// SYSTEM RULE LOGIC
const openEditRule = (row: any) => {
  Object.assign(editingRule, row);
  showRuleModal.value = true;
};

const saveRule = async () => {
  await store.updateSystemRule(editingRule.ruleKey, editingRule.ruleValue);
  showRuleModal.value = false;
  store.fetchSystemRules(); // Reload
  ElMessage.success("Đã cập nhật");
};
</script>