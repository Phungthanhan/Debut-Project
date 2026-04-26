<template>
  <el-dialog v-model="visible" title="📥 Nhập liệu Khách hàng từ Excel" width="650px" class="!rounded-2xl" append-to-body @close="resetData">
    
    <div v-if="currentStep === 1">
      <div class="mb-4 bg-indigo-50 p-3 rounded-lg flex items-center justify-between border border-indigo-100">
        <span class="text-sm text-indigo-800 font-medium">Bạn chưa có file chuẩn?</span>
        <el-button size="small" type="primary" plain @click="downloadTemplate">Tải File Mẫu</el-button>
      </div>

      <el-form label-position="top">
        <el-form-item label="1. Chọn nguồn dữ liệu (UTM Source)" required>
          <el-input v-model="utmSource" placeholder="VD: FB_Ads_Thang10, HoiThao_DHBKHN..." />
        </el-form-item>

        <el-form-item label="2. Tải file Excel (.xlsx)" required>
          <el-upload
            class="w-full"
            drag
            action="#"
            :auto-upload="false"
            :on-change="handleFileChange"
            :limit="1"
            accept=".xlsx, .xls"
          >
            <el-icon class="el-icon--upload text-indigo-500"><upload-filled /></el-icon>
            <div class="el-upload__text">Kéo thả file vào đây hoặc <em>Nhấp để chọn</em></div>
          </el-upload>
        </el-form-item>
      </el-form>

      <div class="flex justify-end gap-2 mt-4">
        <el-button @click="visible = false">Hủy</el-button>
        <el-button type="primary" @click="analyzeFile" :loading="isAnalyzing" :disabled="!file || !utmSource">Phân Tích File</el-button>
      </div>
    </div>

    <div v-if="currentStep === 2">
      <div class="flex gap-4 mb-4 text-center">
        <div class="flex-1 bg-emerald-50 border border-emerald-200 p-3 rounded-xl">
          <p class="text-2xl font-black text-emerald-600">{{ analyzeResult.validRows.length }}</p>
          <p class="text-xs text-emerald-800 font-bold uppercase">Khách Hợp Lệ</p>
        </div>
        <div class="flex-1 bg-amber-50 border border-amber-200 p-3 rounded-xl">
          <p class="text-2xl font-black text-amber-600">{{ analyzeResult.conflictRows.length }}</p>
          <p class="text-xs text-amber-800 font-bold uppercase">Trùng Số ĐT</p>
        </div>
        <div class="flex-1 bg-rose-50 border border-rose-200 p-3 rounded-xl">
          <p class="text-2xl font-black text-rose-600">{{ analyzeResult.errorDetails.length }}</p>
          <p class="text-xs text-rose-800 font-bold uppercase">Dòng Lỗi</p>
        </div>
      </div>

      <div v-if="analyzeResult.errorDetails.length > 0" class="mb-4 bg-rose-50 p-3 rounded-lg text-xs text-rose-700 h-24 overflow-y-auto">
        <p class="font-bold mb-1">Chi tiết lỗi:</p>
        <p v-for="(err, i) in analyzeResult.errorDetails" :key="i">• {{ err }}</p>
      </div>

      <div class="bg-slate-50 p-4 rounded-xl border border-slate-200">
        <p class="text-sm font-bold text-slate-700 mb-2">Quyết định với khách hàng trùng lặp:</p>
        <el-radio-group v-model="conflictAction" class="flex flex-col gap-2">
          <el-radio label="skip">🚫 Bỏ qua (Chỉ tạo khách hàng mới tinh)</el-radio>
          <el-radio label="overwrite">✍️ Ghi đè (Cập nhật thông tin mới nhất vào khách cũ)</el-radio>
        </el-radio-group>
      </div>

      <div class="flex justify-between items-center mt-6">
        <el-button @click="currentStep = 1" plain>⬅️ Quay lại</el-button>
        <el-button type="success" @click="confirmImport" :loading="isImporting" class="!font-black shadow-md">🚀 BẮT ĐẦU NẠP DỮ LIỆU</el-button>
      </div>
    </div>
  </el-dialog>
</template>
<script setup>
import { ref, reactive, watch } from 'vue';
import { UploadFilled } from '@element-plus/icons-vue';
import { crmLeadService } from '../../services/crm-lead.service'
import { useCrmPipelineStore } from '../../stores/crm-pipeline.store';
import { ElMessage } from 'element-plus';

const props = defineProps({ pipelineId: Number });
const store = useCrmPipelineStore();

const visible = ref(false);
const currentStep = ref(1);
const isAnalyzing = ref(false);
const isImporting = ref(false);

const utmSource = ref('');
const file = ref(null);

// 🌟 FIX UX 3: TRẠNG THÁI RADIO TỔNG
const conflictAction = ref('skip'); 

const analyzeResult = reactive({ validRows: [], conflictRows: [], errorDetails: [] });

const open = () => { visible.value = true; };
defineExpose({ open });

const resetData = () => {
  currentStep.value = 1;
  file.value = null;
  utmSource.value = '';
  conflictAction.value = 'skip';
};

const handleFileChange = (uploadFile) => { file.value = uploadFile.raw; };

const downloadTemplate = async () => {
  const res = await crmLeadService.downloadImportTemplate();
  const url = window.URL.createObjectURL(new Blob([res.data]));
  const link = document.createElement('a');
  link.href = url;
  link.setAttribute('download', 'Goalin_Lead_Template.xlsx');
  document.body.appendChild(link);
  link.click();
};

const analyzeFile = async () => {
  if (!file.value) return;
  isAnalyzing.value = true;
  try {
    const res = await store.analyzeImportAction(file.value);
    Object.assign(analyzeResult, res);
    currentStep.value = 2; 
  } catch (e) {
    // Error handled in store
  } finally { isAnalyzing.value = false; }
};

// 🌟 Bổ sung Watcher: Không vẽ lại UI bảng nhưng đảm bảo dữ liệu gửi đi chuẩn theo ý sếp
watch(conflictAction, (newVal) => {
    if (analyzeResult.conflictRows && analyzeResult.conflictRows.length > 0) {
        analyzeResult.conflictRows.forEach(row => {
            row.selectedAction = newVal;
        });
    }
});

const confirmImport = async () => {
  isImporting.value = true;
  
  // 🌟 FIX: Đảm bảo payload gửi lên nhận đúng lệnh từ Radio
  const payload = {
    pipelineId: props.pipelineId,
    utmSource: utmSource.value,
    leadsToCreate: analyzeResult.validRows,
    leadsToOverwrite: conflictAction.value === 'overwrite' ? analyzeResult.conflictRows : []
  };

  try {
    const success = await store.confirmImportAction(payload);
    if (success) {
      visible.value = false;
      store.fetchKanbanBoard(props.pipelineId); // Load lại bảng Kanban
    }
  } finally { isImporting.value = false; }
};
</script>