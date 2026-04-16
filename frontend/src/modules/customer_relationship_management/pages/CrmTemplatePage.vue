<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight">📝 Quản lý Mẫu Giao tiếp</h1>
        <p class="text-slate-500 font-medium mt-1">Chuẩn bị nội dung tự động cho Email, Zalo và SMS.</p>
      </div>
      <div class="flex gap-3">
        <el-button v-if="activeTab === 'EMAIL'" type="primary" plain @click="store.syncBrevoAction" :loading="store.isSyncing" class="!rounded-xl font-bold !h-11 shadow-sm">
          🔄 Đồng bộ Brevo
        </el-button>
        <el-button v-if="activeTab === 'ZALO'" type="primary" plain class="!rounded-xl font-bold !h-11 shadow-sm">
          🔄 Đồng bộ Zalo OA
        </el-button>
        <el-button type="primary" class="!rounded-xl !bg-slate-800 !border-none font-bold shadow-md shadow-slate-300 !h-11 px-6" @click="openModal(null)">
          + Thêm Mẫu Mới
        </el-button>
      </div>
    </div>

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm p-2 flex-1 flex flex-col">
      <el-tabs v-model="activeTab" class="px-4 pt-2" @tab-change="handleTabChange">
        <el-tab-pane label="📧 Email (Brevo)" name="EMAIL" />
        <el-tab-pane label="💬 Zalo ZNS" name="ZALO" />
        <el-tab-pane label="📱 SMS" name="SMS" />
      </el-tabs>

      <div class="p-4 flex-1">
        <el-table :data="store.templates" v-loading="store.isLoading" class="w-full" :row-style="{ cursor: 'pointer' }">
          <el-table-column prop="providerTemplateId" label="ID Đối tác" width="120">
            <template #default="scope">
              <span class="font-mono text-xs bg-slate-100 text-slate-600 px-2 py-1 rounded-md">{{ scope.row.providerTemplateId }}</span>
            </template>
          </el-table-column>
          
          <el-table-column prop="name" label="Tên Mẫu">
            <template #default="scope">
              <p class="font-bold text-slate-800">{{ scope.row.name }}</p>
              <p class="text-xs text-slate-500 truncate mt-1" v-if="scope.row.subject">CĐ: {{ scope.row.subject }}</p>
            </template>
          </el-table-column>

          <el-table-column label="Biến số yêu cầu" min-width="200">
            <template #default="scope">
              <div class="flex flex-wrap gap-1">
                <el-tag v-for="v in scope.row.requiredVariables" :key="v" size="small" type="info" class="!rounded-md !border-none !bg-slate-100 font-mono">
                  {{ v }}
                </el-tag>
                <span v-if="!scope.row.requiredVariables?.length" class="text-xs text-slate-400 italic">Không có</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="isActive" label="Trạng thái" width="120">
            <template #default="scope">
              <el-switch v-model="scope.row.isActive" @change="toggleStatus(scope.row)" />
            </template>
          </el-table-column>

          <el-table-column label="Đồng bộ lúc" width="150">
            <template #default="scope">
              <span class="text-xs text-slate-500">{{ formatDateTime(scope.row.lastSyncedAt) }}</span>
            </template>
          </el-table-column>

          <el-table-column fixed="right" width="150" align="right">
            <template #default="scope">
              <el-button circle plain type="success" @click.stop="openTestModal(scope.row)" title="Gửi Test"><i class="el-icon-position">🚀</i></el-button>
              <el-button circle plain type="primary" @click.stop="openModal(scope.row)" title="Sửa"><i class="el-icon-edit">✏️</i></el-button>
              <el-popconfirm title="Xóa mẫu này?" @confirm="handleDelete(scope.row.id)">
                <template #reference>
                  <el-button circle plain type="danger" @click.stop title="Xóa"><i class="el-icon-delete">🗑️</i></el-button>
                </template>
              </el-popconfirm>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="isModalVisible" :title="editId ? 'Sửa Mẫu Giao Tiếp' : 'Thêm Mẫu Mới'" width="600px" class="!rounded-3xl" destroy-on-close>
      <el-form :model="formData" :rules="rules" ref="formRef" label-position="top">
        
        <div class="grid grid-cols-2 gap-4">
          <el-form-item label="Kênh gửi">
            <el-select v-model="formData.channel" class="w-full">
              <el-option label="Email" value="EMAIL" />
              <el-option label="Zalo ZNS" value="ZALO" />
              <el-option label="SMS" value="SMS" />
            </el-select>
          </el-form-item>
          <el-form-item label="Loại chiến dịch" prop="type">
            <el-select v-model="formData.type" class="w-full">
              <el-option label="Chung (General)" value="GENERAL" />
              <el-option label="Chào mừng (Welcome)" value="WELCOME" />
              <el-option label="Khuyến mãi (Promotion)" value="PROMOTION" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="Tên gợi nhớ (Trên CRM)" prop="name">
          <el-input v-model="formData.name" placeholder="VD: Mẫu chúc mừng sinh nhật" class="!rounded-xl" />
        </el-form-item>

        <el-form-item label="Provider Template ID (ID trên Brevo/Zalo)" prop="providerTemplateId">
          <el-input v-model="formData.providerTemplateId" placeholder="VD: 12" class="!rounded-xl font-mono" />
        </el-form-item>

        <el-form-item label="Tiêu đề Email (Chỉ dùng cho Email)" v-if="formData.channel === 'EMAIL'">
          <el-input v-model="formData.subject" placeholder="VD: Quà tặng bí mật dành cho bạn!" class="!rounded-xl" />
        </el-form-item>

        <el-form-item label="Khai báo Biến số (Yêu cầu để truyền data)">
          <div class="w-full bg-slate-50 border border-slate-100 rounded-2xl p-4">
            <div v-for="(v, index) in dynamicVars" :key="index" class="flex gap-2 mb-2">
              <el-select 
                v-model="v.value" 
                filterable 
                allow-create 
                default-first-option
                placeholder="Chọn hoặc gõ tên biến..." 
                class="flex-1"
              >
                <el-option v-for="av in store.availableVariables" :key="av.key" :label="`${av.key} - ${av.description}`" :value="av.key">
                  <span class="font-bold text-indigo-600">{{ av.key }}</span>
                  <span class="text-xs text-slate-400 ml-2">{{ av.description }}</span>
                </el-option>
              </el-select>
              <el-button type="danger" plain circle @click="removeVariable(index)">❌</el-button>
            </div>
            <el-button type="primary" plain class="!rounded-xl !border-dashed w-full mt-2" @click="addVariable">
              + Thêm Biến Số Mới
            </el-button>
          </div>
        </el-form-item>

      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="isModalVisible = false" class="!rounded-xl !h-10">Hủy</el-button>
          <el-button type="primary" @click="submitForm" :loading="isSaving" class="!rounded-xl !bg-slate-800 !border-none font-bold !h-10 px-6 shadow-md">Lưu Mẫu</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="isTestModalVisible" title="🚀 Thử nghiệm Gửi tin" width="400px" class="!rounded-3xl">
      <p class="text-sm text-slate-500 mb-4">Bạn đang test mẫu <b class="text-slate-800">{{ currentTestRow?.name }}</b>.</p>
      <el-input v-model="testRecipient" placeholder="Nhập Email hoặc SĐT người nhận" class="!rounded-xl !h-12" />
      <template #footer>
        <el-button @click="isTestModalVisible = false" class="!rounded-xl">Đóng</el-button>
        <el-button type="success" @click="submitTestSend" :loading="isSaving" class="!rounded-xl !bg-emerald-500 !border-none font-bold shadow-md shadow-emerald-200">Gửi Ngay</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useCrmTemplateStore } from '../stores/crm-template.store';
import type { FormInstance, FormRules } from 'element-plus';
import dayjs from 'dayjs';

const store = useCrmTemplateStore();

// UI States
const activeTab = ref('EMAIL');
const isModalVisible = ref(false);
const isTestModalVisible = ref(false);
const isSaving = ref(false);
const editId = ref<number | null>(null);

const formRef = ref<FormInstance>();
const formData = ref({
  name: '',
  type: 'GENERAL',
  channel: 'EMAIL',
  providerTemplateId: '',
  subject: '',
  isActive: true
});

// Vue 3 không support v-model trực tiếp cho string[], nên phải wrap vào mảng object
const dynamicVars = ref<{value: string}[]>([]);

const testRecipient = ref('');
const currentTestRow = ref<any>(null);

const rules = ref<FormRules>({
  name: [{ required: true, message: 'Vui lòng nhập tên mẫu', trigger: 'blur' }],
  providerTemplateId: [{ required: true, message: 'Vui lòng nhập ID Đối tác', trigger: 'blur' }],
});

onMounted(() => {
  store.fetchTemplates(activeTab.value);
  store.fetchVariables(); // Tải từ điển Autocomplete
});

const handleTabChange = () => {
  store.fetchTemplates(activeTab.value);
};

// --- MODAL LOGIC ---
const openModal = (row: any = null) => {
  if (row) {
    editId.value = row.id;
    formData.value = { 
      name: row.name, type: row.type, channel: row.channel, 
      providerTemplateId: row.providerTemplateId, subject: row.subject || '', isActive: row.isActive 
    };
    dynamicVars.value = (row.requiredVariables || []).map((v: string) => ({ value: v }));
  } else {
    editId.value = null;
    formData.value = { name: '', type: 'GENERAL', channel: activeTab.value, providerTemplateId: '', subject: '', isActive: true };
    dynamicVars.value = [];
  }
  isModalVisible.value = true;
};

const addVariable = () => {
  dynamicVars.value.push({ value: '' });
};

const removeVariable = (idx: number) => {
  dynamicVars.value.splice(idx, 1);
};

const submitForm = async () => {
  if (!formRef.value) return;
  await formRef.value.validate(async (valid) => {
    if (valid) {
      isSaving.value = true;
      // Unwrap array of objects back to array of strings
      const payload = {
        ...formData.value,
        requiredVariables: dynamicVars.value.map(v => v.value).filter(v => v.trim() !== '')
      };
      
      const success = await store.saveTemplateAction(editId.value, payload);
      if (success) {
        isModalVisible.value = false;
        store.fetchTemplates(activeTab.value);
      }
      isSaving.value = false;
    }
  });
};

const toggleStatus = async (row: any) => {
  // Save ngay khi gạt switch
  const payload = { ...row };
  await store.saveTemplateAction(row.id, payload);
};

const handleDelete = async (id: number) => {
  const success = await store.deleteTemplateAction(id);
  if (success) store.fetchTemplates(activeTab.value);
};

// --- TEST SEND LOGIC ---
const openTestModal = (row: any) => {
  currentTestRow.value = row;
  testRecipient.value = '';
  isTestModalVisible.value = true;
};

const submitTestSend = async () => {
  if (!testRecipient.value) return;
  isSaving.value = true;
  await store.testSendAction(currentTestRow.value.id, testRecipient.value);
  isSaving.value = false;
  isTestModalVisible.value = false;
};

// --- UTILS ---
const formatDateTime = (dateString?: string) => {
  if (!dateString) return 'Chưa đồng bộ';
  return dayjs(dateString).format('DD/MM/YYYY HH:mm');
};
</script>