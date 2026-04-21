<template>
  <div class="p-8 bg-[#F8FAFC] min-h-screen font-sans">
    <div class="mb-8 flex flex-col md:flex-row md:items-center justify-between gap-6">
      <div class="relative">
        <div class="absolute -left-4 top-1 w-1 h-10 bg-blue-600 rounded-full"></div>
        <h1 class="text-3xl font-black text-slate-900 tracking-tight text-uppercase">Quản lý Email</h1>
        <p class="text-slate-500 font-medium mt-1">Cấu hình thông báo hệ thống và chiến dịch tự do</p>
      </div>
      
      <el-button @click="fetchAllData" :loading="isLoading" class="modern-sync-btn">
        <template #icon><el-icon><Refresh /></el-icon></template>
        Đồng bộ dữ liệu
      </el-button>
    </div>

    <div class="mb-8 flex justify-center">
      <div class="bg-slate-200/60 p-1.5 rounded-2xl flex gap-1 backdrop-blur-md shadow-inner">
        <button 
          @click="currentMasterTab = 'SYSTEM'; activeSubTab = 'TẤT CẢ'"
          :class="[
            'px-8 py-3 rounded-xl text-sm font-black transition-all duration-300 flex items-center gap-2',
            currentMasterTab === 'SYSTEM' 
              ? 'bg-white text-blue-600 shadow-lg scale-105' 
              : 'text-slate-500 hover:text-slate-700'
          ]"
        >
          <el-icon><Setting /></el-icon> THÔNG BÁO HỆ THỐNG
        </button>
        <button 
          @click="currentMasterTab = 'CUSTOM'; activeSubTab = 'TẤT CẢ'"
          :class="[
            'px-8 py-3 rounded-xl text-sm font-black transition-all duration-300 flex items-center gap-2',
            currentMasterTab === 'CUSTOM' 
              ? 'bg-white text-indigo-600 shadow-lg scale-105' 
              : 'text-slate-500 hover:text-slate-700'
          ]"
        >
          <el-icon><MagicStick /></el-icon> CHIẾN DỊCH TỰ DO
        </button>
      </div>
    </div>

    <div class="mb-10 flex flex-wrap gap-2 p-1 bg-white border border-slate-200 rounded-2xl w-fit mx-auto shadow-sm">
      <button 
        v-for="tab in currentSubTabs" :key="tab"
        @click="activeSubTab = tab"
        :class="[
          'px-6 py-2 rounded-xl text-xs font-bold transition-all duration-300',
          activeSubTab === tab 
            ? 'bg-slate-900 text-white shadow-md' 
            : 'text-slate-400 hover:bg-slate-50 hover:text-slate-600'
        ]"
      >
        {{ tab }}
      </button>
    </div>

    <div v-if="isLoading" class="py-32 flex flex-col items-center justify-center space-y-4">
      <div class="w-10 h-10 border-4 border-blue-100 border-t-blue-600 rounded-full animate-spin"></div>
      <span class="text-slate-400 font-bold tracking-widest uppercase text-[10px]">Đang tải...</span>
    </div>

    <div v-else>
      <div v-if="displayTemplates.length === 0" class="py-24 flex flex-col items-center text-center">
        <div class="w-24 h-24 bg-slate-100 rounded-full flex items-center justify-center mb-6">
          <el-icon class="text-4xl text-slate-300"><Files /></el-icon>
        </div>
        <h3 class="text-xl font-bold text-slate-800">Chưa có dữ liệu</h3>
        <p class="text-slate-500 mt-2 max-w-sm">
          Phân hệ này hiện tại chưa có mẫu thông báo nào.
          <span v-if="currentMasterTab === 'CUSTOM'"> Hãy tạo chiến dịch đầu tiên của bạn!</span>
        </p>
        <el-button v-if="currentMasterTab === 'CUSTOM'" type="primary" class="mt-6 !rounded-xl !h-11 font-bold" @click="showCreateDialog = true">
          <template #icon><el-icon><Plus /></el-icon></template>
          Tạo chiến dịch mới
        </el-button>
      </div>

      <div v-else class="grid grid-cols-1 xl:grid-cols-2 gap-8 items-stretch animate-slide-up">
        <div 
          v-for="config in displayTemplates" :key="config.id"
          class="modern-card flex flex-col h-full bg-white p-8 rounded-[2rem] border border-slate-100 shadow-sm hover:shadow-xl hover:shadow-blue-100/50 transition-all duration-500"
        >
          <div class="flex items-start justify-between mb-6">
            <div class="flex-1">
              <div class="flex items-center gap-2 mb-3">
                <span :class="['module-badge', getModuleColor(config.moduleName)]">{{ config.moduleName }}</span>
                <span class="text-[10px] text-slate-400 font-mono font-bold">{{ config.typeCode }}</span>
              </div>
              <h3 class="text-xl font-bold text-slate-900">{{ config.typeName }}</h3>
            </div>
            
            <el-button 
              v-if="config.isCustom"
              @click="handleDelete(config.id)"
              circle icon="Delete" 
              class="!bg-red-50 !text-red-500 !border-none hover:!bg-red-500 hover:!text-white transition-all shadow-sm"
            />
          </div>

          <div class="flex-grow flex flex-col justify-center mb-6">
            <div v-if="!isEditing(config.id) && config.brevoTemplateId > 0" class="space-y-4">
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
              
              <el-button class="action-btn-blue w-full" @click="openEditor(config.brevoTemplateId)">
                <template #icon><el-icon><EditPen /></el-icon></template>
                Sửa giao diện thiết kế
              </el-button>
            </div>

            <div v-else class="space-y-4">
              <div class="flex flex-col sm:flex-row gap-3">
  <el-select 
    v-model="config.brevoTemplateId" 
    placeholder="Chọn mẫu thiết kế..." 
    class="flex-1 modern-select" filterable
  >
    <el-option
      v-for="bt in brevoTemplates" :key="bt.id" :label="bt.name" :value="bt.id"
    >
      <span>{{ bt.name }}</span>
      <span class="float-right text-slate-400 text-[10px]">ID: {{ bt.id }}</span>
    </el-option>
  </el-select>
    
  <el-button type="primary" class="save-btn" @click="handleSave(config)" :loading="processingId === config.id">Lưu</el-button>
</div>

              <div class="flex gap-3">
                <el-button class="action-btn-ghost flex-1" @click="handleCreateGuided(config)">
                  <template #icon><el-icon><Plus /></el-icon></template>
                  ✨ Tạo 1 mẫu mới
                </el-button>
                <el-button v-if="isEditing(config.id)" @click="toggleEdit(null)" icon="Close" class="!h-12 !w-12 !border-none !bg-slate-100 hover:!bg-red-100 hover:!text-red-500 rounded-xl" />
              </div>
            </div>
          </div>

          <div class="mt-auto pt-5 border-t border-slate-100">
            <div class="bg-slate-50 rounded-xl p-4 border border-slate-100">
              <div class="flex items-center gap-2 mb-3">
                <el-icon class="text-indigo-500"><DocumentCopy /></el-icon>
                <span class="text-[11px] font-bold text-slate-500 uppercase tracking-wide">Biến dữ liệu sử dụng</span>
              </div>
              <div class="flex flex-wrap gap-2">
                <button 
                  v-for="sc in getShortcodesArray(config.allowedShortcodes)" :key="sc"
                  @click="copyToClipboard(sc)" class="shortcode-tag"
                >
                  {{ sc }}
                </button>
              </div>
            </div>
          </div>
        </div>
        
        <div 
          v-if="currentMasterTab === 'CUSTOM'"
          class="border-4 border-dashed border-slate-200 rounded-[2rem] flex flex-col items-center justify-center p-8 hover:border-indigo-400 hover:bg-indigo-50/30 transition-all group cursor-pointer"
          @click="showCreateDialog = true"
        >
          <div class="w-16 h-16 bg-white rounded-full flex items-center justify-center shadow-sm group-hover:scale-110 transition-transform">
            <el-icon class="text-2xl text-slate-400 group-hover:text-indigo-600"><Plus /></el-icon>
          </div>
          <span class="mt-4 font-black text-slate-400 group-hover:text-indigo-600 uppercase tracking-widest text-sm">Tạo chiến dịch mới</span>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="showCreateDialog"
      title="Tạo Chiến Dịch Email Mới"
      width="450px"
      class="enterprise-dialog"
      :close-on-click-modal="false"
    >
      <div class="space-y-5 pt-2">
        <div>
          <label class="block text-sm font-bold text-slate-700 mb-2">Tên Chiến Dịch / Sự Kiện</label>
          <el-input 
            v-model="newCampaign.typeName" 
            placeholder="VD: Chúc mừng ngày Nhà giáo Việt Nam 20/11" 
            class="custom-input h-11"
          />
        </div>
        <div>
          <label class="block text-sm font-bold text-slate-700 mb-2">Phân hệ (Nhóm)</label>
          <el-select 
            v-model="newCampaign.moduleName" 
            filterable 
            allow-create
            default-first-option
            placeholder="Chọn phân hệ hoặc Gõ tên phân hệ mới..." 
            class="w-full custom-select"
          >
            <el-option v-for="mod in availableCustomModules" :key="mod" :label="mod" :value="mod" />
          </el-select>
          <p class="text-[11px] text-slate-400 mt-2 italic">Gợi ý: MARKETING, SỰ KIỆN, NEWSLETTER... hoặc bạn có thể tự gõ tên mới.</p>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer flex justify-end gap-3 mt-4">
          <el-button @click="showCreateDialog = false" class="!rounded-xl !h-10 !font-bold">Hủy bỏ</el-button>
          <el-button type="primary" @click="handleSubmitCustom" :loading="isCreating" class="!rounded-xl !h-10 !font-bold !px-6">
            Tạo chiến dịch
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Refresh, Setting, MagicStick, Files, Plus, Delete, EditPen, Check, DocumentCopy, Close } from '@element-plus/icons-vue';
// Giả định bạn có các service này (import thực tế của bạn)
import { getNotificationTemplates, updateTemplateBrevoId, getBrevoTemplatesList } from '@/modules/notification/services/notification-template.service';

// --- State Phase 1 & 2 ---
const templates = ref<any[]>([]);
const brevoTemplates = ref<any[]>([]);
const isLoading = ref(true);
const currentMasterTab = ref<'SYSTEM' | 'CUSTOM'>('SYSTEM');
const activeSubTab = ref('TẤT CẢ');
const editingId = ref<number | null>(null);
const processingId = ref<number | null>(null);

// --- STATE MỚI CHO PHASE 3 ---
const showCreateDialog = ref(false);
const isCreating = ref(false);
const newCampaign = reactive({
  typeName: '',
  moduleName: ''
});

// Lấy danh sách các module Custom đang có để gợi ý trong Dropdown
const availableCustomModules = computed(() => {
  const mods = new Set(['MARKETING', 'SỰ KIỆN', 'NEWSLETTER']); // Các module gợi ý cứng
  templates.value.filter(t => t.isCustom).forEach(t => {
    if (t.moduleName) mods.add(t.moduleName.toUpperCase());
  });
  return Array.from(mods);
});

// --- Logic Phân tầng Tabs ---
const systemTemplates = computed(() => templates.value.filter(t => !t.isCustom));
const customTemplates = computed(() => templates.value.filter(t => t.isCustom));

const currentActiveList = computed(() => 
  currentMasterTab.value === 'SYSTEM' ? systemTemplates.value : customTemplates.value
);

const currentSubTabs = computed(() => {
  const tabs = new Set(['TẤT CẢ']); // Luôn có Tab Tất cả ở đầu tiên
  
  // Quét toàn bộ danh sách đang hiển thị (Hệ thống hoặc Custom)
  currentActiveList.value.forEach(t => {
    if (t.moduleName && t.moduleName.trim() !== '') {
      tabs.add(t.moduleName.toUpperCase()); // Tự động gom các Module Name lấy từ Database
    }
  });
  
  return Array.from(tabs);
});

const displayTemplates = computed(() => {
  if (activeSubTab.value === 'TẤT CẢ') return currentActiveList.value;
  return currentActiveList.value.filter(t => t.moduleName === activeSubTab.value);
});

// --- Actions (API Calls) ---
const fetchAllData = async () => {
  isLoading.value = true;
  try {
    const [sys, brv]: any = await Promise.all([getNotificationTemplates(), getBrevoTemplatesList()]);
    if (sys && sys.code === 1000) templates.value = sys.result;
    if (brv && brv.code === 1000) brevoTemplates.value = brv.result;
  } catch(e) {
    console.error(e);
  } finally {
    isLoading.value = false;
  }
};

// ĐÃ SỬA LỖI 1: Định nghĩa openEditor
const openEditor = (id: number) => {
  window.open(`https://app.brevo.com/templates/email/edit/${id}`, '_blank');
};

const toggleEdit = (id: number | null) => editingId.value = id;
const isEditing = (id: number) => editingId.value === id;
const getTemplateName = (id: number) => brevoTemplates.value.find(b => b.id === id)?.name || `Không tìm thấy ID: ${id}`;
const getShortcodesArray = (s: string) => s ? s.split(',').map(v => v.trim()) : [];

const copyToClipboard = (t: string) => {
  // Dùng Regex để đổi [ten_bien] thành {{ params.ten_bien }}
  const brevoFormat = t.replace(/\[(.*?)\]/g, '{{ params.$1 }}');
  navigator.clipboard.writeText(brevoFormat);
  ElMessage.success(`Đã copy chuẩn Brevo: ${brevoFormat}`);
};

const handleSave = async (config: any) => {
  if (!config.brevoTemplateId || config.brevoTemplateId <= 0) return;
  processingId.value = config.id;
  try {
    await updateTemplateBrevoId(config.id, config.brevoTemplateId);
    ElMessage.success("Đã lưu và liên kết mẫu thành công!");
    editingId.value = null;
  } catch (error) {
    ElMessage.error("Lỗi khi lưu");
  } finally {
    processingId.value = null;
  }
};

const handleCreateGuided = async (config: any) => {
  const suggestedName = `[${config.typeCode}] ${config.typeName} - Bản 1`;
  try { await navigator.clipboard.writeText(suggestedName); } catch (err) {}

  ElMessageBox.confirm(
    `<div class="space-y-3 text-left">
       <p>Hệ thống đã copy sẵn tên quy chuẩn dưới đây:</p>
       <div class="p-2 bg-slate-100 rounded text-blue-600 font-mono font-bold text-sm border border-slate-200">
         ${suggestedName}
       </div>
       <p class="text-sm text-slate-500">1. Khi trang Brevo mở ra, hãy <b>Dán (Ctrl+V)</b> tên này vào.<br/>2. Sau khi tạo xong trên Brevo, hãy quay lại đây và bấm nút <b>Đồng bộ mini (🔄)</b> để mẫu xuất hiện trong danh sách xổ xuống.</p>
     </div>`,
    'Tạo mẫu trên Brevo',
    { dangerouslyUseHTMLString: true, confirmButtonText: 'Mở Brevo ngay', cancelButtonText: 'Hủy bỏ' }
  ).then(() => {
    window.open('https://app.brevo.com/templates/email/create', '_blank');
  }).catch(() => {});
};

// --- LOGIC PHASE 3: Tạo và Xóa Custom Campaign ---
const handleSubmitCustom = async () => {
  if (!newCampaign.typeName.trim() || !newCampaign.moduleName.trim()) {
    ElMessage.warning("Vui lòng nhập đủ Tên và Phân hệ.");
    return;
  }
  
  isCreating.value = true;
  try {
    // Tích hợp API thực tế của bạn ở đây. Dưới đây là mô phỏng thêm vào list:
    // await createCustomTemplateAPI(newCampaign);
    
    // Giả lập Frontend cập nhật tạm (Xóa dòng này khi ráp API thực)
    templates.value.push({
      id: Date.now(),
      typeCode: 'CUSTOM_' + Date.now(),
      typeName: newCampaign.typeName,
      moduleName: newCampaign.moduleName.toUpperCase(),
      brevoTemplateId: 0,
      isCustom: true,
      allowedShortcodes: '[TEN_NGUOI_NHAN], [NOI_DUNG]'
    });

    ElMessage.success("Đã tạo chiến dịch thành công!");
    showCreateDialog.value = false;
    newCampaign.typeName = '';
    newCampaign.moduleName = '';
    // Chuyển Focus ngay sang Tab vừa tạo
    activeSubTab.value = templates.value[templates.value.length - 1].moduleName;
  } catch (error) {
    ElMessage.error("Có lỗi xảy ra khi tạo chiến dịch.");
  } finally {
    isCreating.value = false;
  }
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm('Hành động này sẽ xóa vĩnh viễn chiến dịch trên Goalin. Mẫu bên Brevo vẫn sẽ được giữ lại. Tiếp tục?', 'Xóa Chiến dịch', {
    type: 'error', confirmButtonText: 'Xóa ngay', cancelButtonText: 'Hủy'
  }).then(async () => {
    try {
      // Gọi API Delete: await deleteCustomTemplateAPI(id);
      
      // Cập nhật lại UI sau khi xóa thành công
      templates.value = templates.value.filter(t => t.id !== id);
      ElMessage.success("Đã xóa chiến dịch.");
    } catch (error) {
      ElMessage.error("Không thể xóa lúc này.");
    }
  }).catch(() => {});
};

onMounted(fetchAllData);

const getModuleColor = (m: string) => {
  const map: any = { 
    'HỆ THỐNG': 'bg-red-100 text-red-700', 'LMS': 'bg-orange-100 text-orange-700', 
    'TÀI KHOẢN': 'bg-emerald-100 text-emerald-700', 'MARKETING': 'bg-pink-100 text-pink-700',
    'SỰ KIỆN': 'bg-purple-100 text-purple-700'
  };
  return map[m] || 'bg-slate-100 text-slate-700';
};
</script>

<style>
/* CSS cho Popup chuẩn Enterprise */
.enterprise-dialog { border-radius: 20px !important; }
.enterprise-dialog .el-dialog__header { padding-bottom: 10px; border-bottom: 1px solid #f1f5f9; }
.enterprise-dialog .el-dialog__title { font-weight: 800; color: #0f172a; }
.custom-input .el-input__wrapper { border-radius: 12px; box-shadow: 0 0 0 1px #e2e8f0 inset; }
.custom-input .el-input__wrapper.is-focus { box-shadow: 0 0 0 2px #3b82f6 inset; }
.custom-select .el-input__wrapper { border-radius: 12px; height: 44px; box-shadow: 0 0 0 1px #e2e8f0 inset; }
</style>

<style scoped>
.modern-card { transition: all 0.4s cubic-bezier(0.16, 1, 0.3, 1); }
.module-badge { @apply px-3 py-1 rounded-md text-[10px] font-black uppercase tracking-wider; }
.action-btn-blue { @apply !bg-blue-600 !border-blue-600 !text-white !rounded-xl !h-12 !font-bold hover:!bg-blue-700 hover:!shadow-lg transition-all; }
.action-btn-ghost { @apply !bg-slate-50 !border-slate-200 !text-slate-700 !rounded-xl !font-bold hover:!bg-white hover:!border-blue-500 hover:!text-blue-600 transition-all !h-12; }
.save-btn { @apply !bg-slate-900 !border-slate-900 !text-white !rounded-xl !font-bold !px-8 hover:!bg-slate-800 transition-colors; }
.modern-select :deep(.el-input__wrapper) { @apply !rounded-xl !bg-white !shadow-none !h-12 border border-slate-200; }
.shortcode-tag { @apply px-3 py-1.5 bg-white text-indigo-600 border border-indigo-100 rounded-lg text-xs font-mono font-bold hover:bg-indigo-500 hover:text-white transition-colors shadow-sm; }
.animate-slide-up { animation: slideUp 0.4s ease-out; }
@keyframes slideUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
</style>