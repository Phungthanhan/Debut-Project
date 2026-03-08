<!-- frontend/src/modules/system_governance/pages/MasterRecoveryView.vue -->
<script setup lang="ts">
import { onMounted, ref, reactive } from 'vue';
import { superAdminService } from '../services/super-admin.service';
import { ElMessageBox, ElMessage } from 'element-plus';
import { Lock, Warning, CopyDocument, CircleCheck } from '@element-plus/icons-vue';

const loading = ref(false);
const showSuccessModal = ref(false);
const newMasterKey = ref('');
const hasCopied = ref(false);

const form = reactive({
  key: '',
  email: ''
});

onMounted(async () => {
  // [CẬP NHẬT 100%] Bắn cảnh báo ngay khi vừa truy cập trang
  try {
    await superAdminService.triggerAccessAlert();
  } catch (e) {
    console.error("Silent alert failed");
  }
});

const handleRecovery = async () => {
  if (!form.key || !form.email) {
    return ElMessage.warning("Vui lòng nhập đầy đủ thông tin xác thực.");
  }

  try {
    await ElMessageBox.confirm(
      'Hành động này sẽ xóa quyền Super Admin hiện tại và cấp cho Email mới. Bạn có chắc chắn?',
      'CẢNH BÁO NGUY HIỂM',
      { confirmButtonText: 'XÁC NHẬN THAY ĐỔI', cancelButtonText: 'HỦY', type: 'error' }
    );

    loading.value = true;
    const res: any = await superAdminService.executeRecovery(form);
    
    // Nếu thành công, nhận Key mới và hiện Modal cưỡng chế lưu trữ
    newMasterKey.value = res.result || res.data;
    showSuccessModal.value = true;
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Mã Recovery không chính xác hoặc bạn đã bị chặn IP.");
  } finally {
    loading.value = false;
  }
};

const copyKey = () => {
  navigator.clipboard.writeText(newMasterKey.value);
  hasCopied.value = true;
  ElMessage.success("Đã copy mã mới vào bộ nhớ tạm.");
};
</script>

<template>
  <div class="recovery-page">
    <div class="vault-card">
      <div class="security-header">
        <el-icon class="lock-icon"><Lock /></el-icon>
        <h1>GOALIN SECURITY VAULT</h1>
        <p>Hệ thống phục hồi quyền quản trị cao cấp</p>
      </div>

      <div class="alert-banner">
        <el-icon><Warning /></el-icon>
        <span>Chú ý: Hành động này được giám sát bởi hệ thống Audit Log và sẽ gửi cảnh báo đến toàn bộ đội ngũ kỹ thuật.</span>
      </div>

      <el-form label-position="top" class="custom-form">
        <el-form-item label="MASTER RECOVERY KEY (Mã trên giấy)">
          <el-input v-model="form.key" type="password" show-password placeholder="Nhập mã 32 ký tự..." />
        </el-form-item>
        
        <el-form-item label="EMAIL SUPER ADMIN MỚI">
          <el-input v-model="form.email" placeholder="email-moi@goalin.com" />
        </el-form-item>

        <el-button type="danger" class="btn-execute" :loading="loading" @click="handleRecovery">
          KÍCH HOẠT PHỤC HỒI HỆ THỐNG
        </el-button>
      </el-form>
    </div>

    <el-dialog
      v-model="showSuccessModal"
      title="🚨 THAY ĐỔI THÀNH CÔNG"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      center
    >
      <div class="success-content">
        <el-result icon="success" title="Quyền đã được chuyển giao" />
        <p class="warning-text">LƯU Ý: Mã cũ đã bị hủy. Đây là mã RECOVERY MỚI của bạn. Hãy lưu nó vào nơi an toàn (in ra giấy).</p>
        
        <div class="new-key-box">
          <code>{{ newMasterKey }}</code>
          <el-button :icon="CopyDocument" circle @click="copyKey" />
        </div>

        <el-checkbox v-model="hasCopied" class="mt-4">
          Tôi xác nhận đã lưu trữ mã này an toàn.
        </el-checkbox>
      </div>
      <template #footer>
        <el-button type="primary" :disabled="!hasCopied" @click="window.location.href='/auth/login'">
          HOÀN TẤT & ĐĂNG NHẬP LẠI
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.recovery-page {
  height: 100vh; background: #0f172a;
  display: flex; align-items: center; justify-content: center;
  font-family: 'JetBrains Mono', monospace;
}
.vault-card {
  width: 450px; background: #1e293b; padding: 40px;
  border-radius: 16px; border: 1px solid #334155;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
}
.security-header { text-align: center; margin-bottom: 30px; }
.lock-icon { font-size: 48px; color: #ef4444; margin-bottom: 10px; }
.security-header h1 { color: white; font-size: 20px; margin: 0; letter-spacing: 2px; }
.security-header p { color: #94a3b8; font-size: 12px; }

.alert-banner {
  background: rgba(239, 68, 68, 0.1); border: 1px solid #ef4444;
  padding: 12px; border-radius: 8px; color: #fca5a5;
  font-size: 11px; display: flex; gap: 10px; margin-bottom: 25px;
}

.new-key-box {
  background: #f1f5f9; padding: 15px; border-radius: 8px;
  display: flex; justify-content: space-between; align-items: center;
  margin: 20px 0; border: 2px dashed #6366f1;
}
.new-key-box code { font-size: 18px; font-weight: bold; color: #1e293b; }
.warning-text { color: #ef4444; font-weight: bold; font-size: 13px; text-align: center; }
.btn-execute { width: 100%; height: 50px; font-weight: bold; letter-spacing: 1px; margin-top: 20px; }
</style>