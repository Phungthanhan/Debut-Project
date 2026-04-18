<template>
  <div class="p-8 bg-[#F8FAFC] min-h-screen font-sans">
    <div class="mb-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
      <div class="relative">
        <div class="absolute -left-4 top-1 w-1 h-10 bg-blue-600 rounded-full"></div>
        <h1 class="text-3xl font-black text-slate-900 tracking-tight">Quản lý Template Email</h1>
        <p class="text-slate-500 font-medium mt-2">Cấu hình luồng thông báo và thiết kế giao diện tự động</p>
      </div>
      
      <el-button @click="fetchAllData" :loading="isLoading || isBrevoSyncing" class="modern-sync-btn">
        <template #icon><el-icon><Refresh /></el-icon></template>
        Làm mới dữ liệu
      </el-button>
    </div>

    <div class="mb-10 flex flex-wrap gap-2 p-1 bg-slate-200/50 rounded-2xl w-fit backdrop-blur-sm">
      <button 
        v-for="tab in moduleTabs" :key="tab"
        @click="activeTab = tab"
        :class="[
          'px-6 py-2.5 rounded-xl text-sm font-bold transition-all duration-300',
          activeTab === tab 
            ? 'bg-white text-blue-600 shadow-sm transform scale-105' 
            : 'text-slate-500 hover:text-slate-800'
        ]"
      >
        {{ tab }}
      </button>
    </div>

    <div v-if="isLoading" class="py-32 flex flex-col items-center justify-center space-y-4">
      <div class="w-10 h-10 border-4 border-blue-100 border-t-blue-600 rounded-full animate-spin"></div>
      <span class="text-slate-400 font-bold tracking-widest uppercase text-xs">Đang đồng bộ dữ liệu...</span>
    </div>

    <div v-else class="grid grid-cols-1 xl:grid-cols-2 gap-8 items-stretch animate-slide-up">
      <div 
        v-for="config in filteredTemplates" 
        :key="config.id"
        class="modern-card flex flex-col h-full bg-white p-8 rounded-2xl border border-slate-200 shadow-sm hover:shadow-md transition-shadow"
      >
        <div class="mb-6">
          <div class="flex items-center gap-3 mb-3">
            <span :class="['module-badge', getModuleColor(config.moduleName)]">
              {{ config.moduleName || 'CHUNG' }}
            </span>
            <span class="text-[11px] text-slate-400 font-mono font-bold tracking-wider">
              {{ config.typeCode }}
            </span>
          </div>
          <h3 class="text-xl font-bold text-slate-900 leading-snug">{{ config.typeName }}</h3>
        </div>

        <div class="flex-grow flex flex-col justify-center mb-6">
          <div v-if="!isEditing(config.id) && config.brevoTemplateId > 6" class="space-y-4">
            <div class="flex items-center justify-between bg-emerald-50 border border-emerald-100 p-4 rounded-xl">
              <div class="flex items-center gap-3">
                <div class="w-10 h-10 bg-emerald-500 rounded-full flex items-center justify-center text-white shadow-sm">
                  <el-icon><Check /></el-icon>
                </div>
                <div>
                  <p class="text-[11px] font-bold text-emerald-600 uppercase tracking-wide mb-0.5">Đang sử dụng mẫu</p>
                  <p class="text-sm font-bold text-slate-800 truncate max-w-[220px]">
                    {{ getTemplateName(config.brevoTemplateId) }}
                  </p>
                </div>
              </div>
              <el-button link @click="toggleEdit(config.id)" class="!text-slate-400 hover:!text-blue-600 font-bold text-xs underline">Thay đổi</el-button>
            </div>
            
            <el-button class="action-btn-blue w-full" @click="openBrevoEditor(config.brevoTemplateId)">
              <template #icon><el-icon><EditPen /></el-icon></template>
              Sửa giao diện thiết kế
            </el-button>
          </div>

          <div v-else class="space-y-4">
            <div class="flex flex-col sm:flex-row gap-3">
              <el-select 
                v-model="config.brevoTemplateId" 
                placeholder="Chọn mẫu thiết kế..." 
                class="flex-1 modern-select"
                filterable
              >
                <el-option-group label="Mẫu gợi ý cho chức năng này">
                  <el-option
                    v-for="bt in getRecommendedTemplates(config.typeCode)"
                    :key="bt.id" :label="bt.name" :value="bt.id"
                  >
                    <span class="font-bold text-blue-600">{{ bt.name }}</span>
                    <span class="float-right text-slate-400 text-[10px]">ID: {{ bt.id }}</span>
                  </el-option>
                </el-option-group>
                <el-option-group label="Các mẫu khác">
                  <el-option
                    v-for="bt in getOtherTemplates(config.typeCode)"
                    :key="bt.id" :label="bt.name" :value="bt.id"
                  >
                    <span>{{ bt.name }}</span>
                    <span class="float-right text-slate-400 text-[10px]">ID: {{ bt.id }}</span>
                  </el-option>
                </el-option-group>
              </el-select>
              <el-button type="primary" class="save-btn" @click="handleSave(config)" :loading="processingId === config.id">Lưu</el-button>
            </div>

            <div class="flex gap-3">
              <el-button class="action-btn-ghost flex-1" @click="handleCreateGuided(config)">
                <template #icon><el-icon><Plus /></el-icon></template>
                ✨ Tạo 1 mẫu mới
              </el-button>
              <el-button v-if="isEditing(config.id)" @click="toggleEdit(null)" icon="Close" class="!h-12 !w-12 !border-none !bg-slate-100 hover:!bg-red-100 hover:!text-red-500 rounded-xl transition-colors" />
            </div>
          </div>
        </div>

        <div class="mt-auto pt-5 border-t border-slate-100">
          <div class="bg-slate-50 rounded-xl p-4 border border-slate-100">
            <div class="flex items-center gap-2 mb-3">
              <el-icon class="text-indigo-500"><DocumentCopy /></el-icon>
              <span class="text-[11px] font-bold text-slate-500 uppercase tracking-wide">Biến dữ liệu sử dụng (Click để copy)</span>
            </div>
            <div class="flex flex-wrap gap-2">
              <button 
                v-for="sc in getShortcodesArray(config.allowedShortcodes)" 
                :key="sc"
                @click="copyToClipboard(sc)"
                class="shortcode-tag"
              >
                {{ sc }}
              </button>
            </div>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Refresh, Check, EditPen, Plus, Loading, Close, DocumentCopy } from '@element-plus/icons-vue';
import { getNotificationTemplates, updateTemplateBrevoId, getBrevoTemplatesList } from '@/modules/notification/services/notification-template.service';

// --- State ---
const templates = ref<any[]>([]);
const brevoTemplates = ref<any[]>([]);
const isLoading = ref(true);
const isBrevoSyncing = ref(false);
const activeTab = ref('TẤT CẢ');
const editingId = ref<number | null>(null);
const processingId = ref<number | null>(null);

// --- Computed ---
const moduleTabs = computed(() => {
  const tabs = new Set(['TẤT CẢ']);
  templates.value.forEach(t => t.moduleName && tabs.add(t.moduleName));
  return Array.from(tabs);
});

const filteredTemplates = computed(() => {
  return activeTab.value === 'TẤT CẢ' 
    ? templates.value 
    : templates.value.filter(t => t.moduleName === activeTab.value);
});

// --- Logic ---
const fetchAllData = async () => {
  isLoading.value = true;
  isBrevoSyncing.value = true;
  try {
    const [sys, brv]: any = await Promise.all([getNotificationTemplates(), getBrevoTemplatesList()]);
    if (sys && sys.code === 1000) templates.value = sys.result;
    if (brv && brv.code === 1000) brevoTemplates.value = brv.result;
  } catch(e) {
    ElMessage.error("Lỗi kết nối máy chủ.");
  } finally {
    isLoading.value = false;
    isBrevoSyncing.value = false;
  }
};

const handleSave = async (config: any) => {
  if (!config.brevoTemplateId || config.brevoTemplateId <= 0) {
    ElMessage.warning("Vui lòng chọn mẫu thiết kế hợp lệ.");
    return;
  }
  processingId.value = config.id;
  try {
    await updateTemplateBrevoId(config.id, config.brevoTemplateId);
    ElMessage.success("Đã lưu và liên kết mẫu thành công!");
    editingId.value = null;
  } finally {
    processingId.value = null;
  }
};

// Luồng tạo thông minh & an toàn (Guided UX) - Đã sửa lỗi logic Hủy
const handleCreateGuided = async (config: any) => {
  const searchPrefix = `[${config.typeCode}]`;
  const existingCount = brevoTemplates.value.filter(t => t.name.includes(searchPrefix)).length;
  const suggestedName = `[${config.typeCode}] ${config.typeName} - Bản ${existingCount + 1}`;

  try {
    await navigator.clipboard.writeText(suggestedName);
  } catch (err) {
    console.warn("Không thể copy tự động");
  }

  ElMessageBox.confirm(
    `<div class="space-y-5 text-left py-2">
      <p class="text-[15px] text-slate-600 leading-relaxed">Hệ thống đã tự động copy tên quy chuẩn dành cho mẫu này:</p>
      <div class="bg-blue-50/50 p-4 rounded-xl border border-blue-100 text-center">
        <code class="text-blue-700 font-black text-lg tracking-wide">${suggestedName}</code>
      </div>
      <p class="text-[15px] text-slate-600 leading-relaxed">Khi trang Brevo mở ra, hãy <b>Dán (Ctrl+V)</b> tên này vào và chọn chế độ <b>Drag and drop editor</b> để được hỗ trợ kéo thả giao diện.</p>
    </div>`,
    'Tạo mẫu mới trên Brevo',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: 'Mở trang Brevo ngay',
      cancelButtonText: 'Hủy bỏ',
      customClass: 'enterprise-popup',
      center: true,
      // Sử dụng .then và .catch để xử lý luồng xác nhận/hủy bỏ chính xác 100%
    }
  ).then(() => {
    // Chỉ chạy khi bấm nút Xanh (Xác nhận)
    window.open('https://app.brevo.com/templates/email/create', '_blank');
    ElMessage.info({
      message: 'Sau khi lưu mẫu bên Brevo, nhớ bấm "Làm mới dữ liệu" ở đây để chọn nhé!',
      duration: 6000,
    });
  }).catch(() => {
    // Chạy khi bấm nút Hủy, dấu X, hoặc click ra ngoài popup
    // Do nothing (Hủy lệnh an toàn)
  });
};

const openBrevoEditor = (id: number) => window.open(`https://app.brevo.com/templates/email/edit/${id}`, '_blank');
const toggleEdit = (id: number | null) => editingId.value = id;
const isEditing = (id: number) => editingId.value === id;
const getTemplateName = (id: number) => brevoTemplates.value.find(b => b.id === id)?.name || `Không tìm thấy ID: ${id}`;
const getShortcodesArray = (s: string) => s ? s.split(',').map(v => v.trim()) : [];
const copyToClipboard = (t: string) => {
  navigator.clipboard.writeText(t);
  ElMessage.success(`Đã copy biến: ${t}`);
};

const getRecommendedTemplates = (code: string) => brevoTemplates.value.filter(b => b.name.includes(`[${code}]`));
const getOtherTemplates = (code: string) => brevoTemplates.value.filter(b => !b.name.includes(`[${code}]`));

const getModuleColor = (m: string) => {
  const map: Record<string, string> = { 
    'LMS': 'bg-orange-100 text-orange-700', 
    'CRM': 'bg-purple-100 text-purple-700', 
    'COACHING': 'bg-sky-100 text-sky-700', 
    'DISC': 'bg-indigo-100 text-indigo-700', 
    'TÀI KHOẢN': 'bg-emerald-100 text-emerald-700',
    'THƯ MỜI': 'bg-rose-100 text-rose-700',
    'MARKETING': 'bg-fuchsia-100 text-fuchsia-700',
    'BÁO CÁO': 'bg-cyan-100 text-cyan-700',
    'HỆ THỐNG': 'bg-red-100 text-red-700'
  };
  return map[m] || 'bg-slate-200 text-slate-700';
};

onMounted(fetchAllData);
</script>

<style>
/* Ghi đè CSS toàn cục cho Popup rộng rãi và hiện đại hơn */
.enterprise-popup {
  width: 550px !important; 
  max-width: 90vw !important;
  border-radius: 16px !important;
  padding: 12px !important;
  font-family: inherit;
}
.enterprise-popup .el-message-box__header {
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}
.enterprise-popup .el-message-box__title {
  font-weight: 800 !important;
  color: #0f172a !important;
  font-size: 1.25rem;
}
.enterprise-popup .el-button--primary {
  background-color: #2563eb !important;
  border-color: #2563eb !important;
  border-radius: 10px !important;
  font-weight: 700 !important;
  padding: 12px 24px !important;
  height: 44px !important;
}
.enterprise-popup .el-button--primary:hover {
  background-color: #1d4ed8 !important;
}
.enterprise-popup .el-button--default {
  border-radius: 10px !important;
  font-weight: 600 !important;
  padding: 12px 24px !important;
  height: 44px !important;
}
</style>

<style scoped>
.module-badge {
  @apply px-3 py-1 rounded-full text-xs font-black uppercase tracking-wider;
}
.shortcode-tag {
  @apply px-3 py-1.5 bg-white text-indigo-600 border border-indigo-100 rounded-lg text-xs font-mono font-bold hover:bg-indigo-500 hover:text-white transition-colors shadow-sm;
}
.action-btn-blue {
  @apply !bg-blue-600 !border-blue-600 !text-white !rounded-xl !font-bold hover:!bg-blue-700 shadow-sm transition-all !h-12;
}
.action-btn-ghost {
  @apply !bg-slate-50 !border-slate-200 !text-slate-700 !rounded-xl !font-bold hover:!bg-white hover:!border-blue-500 hover:!text-blue-600 transition-all !h-12;
}
.save-btn {
  @apply !bg-slate-900 !border-slate-900 !text-white !rounded-xl !font-bold !px-8 hover:!bg-slate-800 transition-colors;
}
.modern-select :deep(.el-input__wrapper) {
  @apply !rounded-xl !bg-white !shadow-none !h-12 border border-slate-200 focus-within:!border-blue-500 focus-within:!ring-2 focus-within:!ring-blue-100 transition-all;
}
.modern-sync-btn {
  @apply !bg-white !border-slate-200 !text-slate-700 !rounded-xl !font-bold hover:!border-blue-500 hover:!text-blue-600 shadow-sm !h-12;
}
.animate-slide-up {
  animation: slideUp 0.5s ease-out;
}
@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>