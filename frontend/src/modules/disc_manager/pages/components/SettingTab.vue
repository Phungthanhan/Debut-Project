<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { CopyDocument, Refresh, Link } from '@element-plus/icons-vue';
import { useDiscStore } from '../../stores/disc.store';
import DiscService, { DiscAccessLevel } from '../../services/disc.service';

const discStore = useDiscStore();
const loading = ref(false);
const shareInfo = ref({ url: '', token: '', qrCode: '' });
const isPublished = computed(() => discStore.currentTemplate?.status === 'PUBLISHED');

// Form Config
const configForm = reactive({
  accessLevel: DiscAccessLevel.OPEN,
  price: 0
});

// Load data ban đầu
watch(() => discStore.currentTemplate, (val) => {
  if (val) {
    configForm.accessLevel = val.accessLevel;
    configForm.price = val.price || 0;
    
    // Nếu là Private Link -> Gọi API lấy link ngay
    if (val.accessLevel === DiscAccessLevel.PRIVATE_LINK) {
      fetchShareLink();
    }
  }
}, { immediate: true });

// --- ACTIONS ---

// 1. Lưu cấu hình giá & access level
const handleSaveConfig = async () => {
  if (!discStore.currentTemplate) return;
  loading.value = true;
  try {
    // Gọi API 1.7 (Cần thêm vào Service)
    await DiscService.updatePricing(discStore.currentTemplate.id, configForm);
    ElMessage.success('Cập nhật cấu hình thành công');
    
    // Nếu chuyển sang Private -> Load link
    if (configForm.accessLevel === DiscAccessLevel.PRIVATE_LINK) {
      fetchShareLink();
    }
  } catch (e) {
    ElMessage.error('Lỗi khi lưu cấu hình');
  } finally {
    loading.value = false;
  }
};

// 2. Lấy Link Share (API B.1)
const fetchShareLink = async () => {
  if (!discStore.currentTemplate) return;
  try {
    const res = await DiscService.getShareLink(discStore.currentTemplate.id);
    if (res.code === 1000) {
      shareInfo.value = res.result;
    }
  } catch (e) {
    console.error(e);
  }
};

// 3. Regenerate Token (API B.2)
const handleRegenerate = () => {
  ElMessageBox.confirm(
    'Link cũ sẽ bị vô hiệu hóa ngay lập tức. Bạn có chắc chắn muốn tạo link mới?',
    'Cảnh báo bảo mật',
    {
      confirmButtonText: 'Tạo link mới',
      cancelButtonText: 'Hủy',
      type: 'warning',
    }
  ).then(async () => {
    if (!discStore.currentTemplate) return;
    try {
      const res = await DiscService.regenerateToken(discStore.currentTemplate.id);
      if (res.code === 1000) {
        ElMessage.success('Đã tạo link truy cập mới');
        // Update lại UI
        shareInfo.value.token = res.result.token;
        shareInfo.value.url = res.result.url;
        shareInfo.value.qrCode = res.result.qrCode;
      }
    } catch (e) {
      ElMessage.error('Lỗi khi tạo lại token');
    }
  });
};

// 4. Copy Link
const copyToClipboard = () => {
  navigator.clipboard.writeText(shareInfo.value.url);
  ElMessage.success('Đã sao chép link vào bộ nhớ tạm');
};

</script>

<template>
  <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 py-4">
    
    <div class="ui-card">
      <h3 class="font-bold text-lg mb-4">Cấu hình Truy cập & Giá</h3>
      
      <el-alert
        v-if="isPublished"
        title="Không thể chỉnh sửa"
        type="warning"
        description="Bài test này đã được xuất bản không thể chỉnh sửa cấu hình!"
        show-icon
        class="mb-4"
        :closable="false"
      />

      <el-form label-position="top">
        <el-form-item label="Loại truy cập (Access Level)">
          <el-select v-model="configForm.accessLevel" class="w-full" :disabled="isPublished">
            <el-option label="Công khai (Free/Open)" :value="DiscAccessLevel.OPEN" />
            <el-option label="Nội bộ (Internal - Staff Only)" :value="DiscAccessLevel.INTERNAL" />
            <el-option label="Link riêng tư (Private Link)" :value="DiscAccessLevel.PRIVATE_LINK" />
          </el-select>
          <p class="text-xs text-gray-400 mt-2" v-if="configForm.accessLevel === DiscAccessLevel.PRIVATE_LINK">
            * Bài test sẽ bị ẩn khỏi danh sách công khai. Chỉ người có Link/QR Code mới truy cập được.
          </p>
        </el-form-item>

        <el-form-item label="Giá tiền (VNĐ)" v-if="configForm.accessLevel === 'OPEN'">
          <el-input-number v-model="configForm.price" :min="0" :step="10000" class="w-full" :disabled="isPublished" />
        </el-form-item>

        <el-button v-permission="'DISC_TEMPLATE_MANAGE_PRICING'" type="primary" @click="handleSaveConfig" :loading="loading" class="w-full mt-4" :disabled="isPublished">
          Lưu cấu hình
        </el-button>
      </el-form>
    </div>

    <div class="ui-card border-l-4 border-[var(--color-royal)]" v-if="configForm.accessLevel === DiscAccessLevel.PRIVATE_LINK">
      <div class="flex items-center justify-between mb-4">
        <h3 class="font-bold text-lg text-[var(--color-royal)]">Chia sẻ Bài Test</h3>
        <el-tag type="warning">Private Mode</el-tag>
      </div>

      <div class="flex justify-center mb-6 bg-white p-4 rounded border border-dashed">
        <img 
          v-if="shareInfo.qrCode" 
          :src="shareInfo.qrCode" 
          alt="QR Code" 
          class="w-48 h-48 object-contain"
        />
        <div v-else class="w-48 h-48 flex items-center justify-center text-gray-400">
          Chưa có QR Code
        </div>
      </div>

      <div class="space-y-4">
        <div>
          <label class="text-xs font-semibold text-gray-500 uppercase">Đường dẫn truy cập</label>
          <el-input v-model="shareInfo.url" readonly size="large">
            <template #append>
              <el-button :icon="CopyDocument" @click="copyToClipboard" />
            </template>
          </el-input>
        </div>

        <div>
          <label class="text-xs font-semibold text-gray-500 uppercase">Token Bí mật</label>
          <div class="font-mono text-xs bg-gray-100 p-2 rounded truncate">{{ shareInfo.token }}</div>
        </div>

        <el-divider />

        <div class="text-center">
          <el-button v-permission="'DISC_TEMPLATE_SHARE'" type="danger" plain :icon="Refresh" @click="handleRegenerate">
            Làm mới Link & QR Code
          </el-button>
          <p class="text-[10px] text-gray-400 mt-2">
            Hành động này sẽ vô hiệu hóa link cũ. Dùng khi link bị lộ ra ngoài.
          </p>
        </div>
      </div>
    </div>

    <div v-else class="ui-card flex items-center justify-center text-gray-400 italic">
      Chọn chế độ "Link riêng tư" để kích hoạt tính năng chia sẻ QR Code.
    </div>

  </div>
</template>