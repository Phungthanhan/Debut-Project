<template>
  <div class="p-6 max-w-7xl mx-auto min-h-[calc(100vh-80px)] flex flex-col gap-6 bg-slate-50/50">
    
    <div class="flex flex-col sm:flex-row sm:justify-between sm:items-end gap-4">
      <div>
        <h1 class="text-3xl font-black text-slate-800 tracking-tight flex items-center gap-2">
          <span>🚫</span> Danh sách đen (Blacklist)
        </h1>
        <p class="text-slate-500 font-medium mt-1">Quản lý các Email/SĐT bị cấm gửi để bảo vệ uy tín máy chủ.</p>
      </div>
      <div class="flex gap-3">
        <el-input 
          v-model="searchQuery" 
          placeholder="Tìm Email hoặc SĐT..." 
          class="!w-64 !h-11"
          clearable
          prefix-icon="Search"
        />
        <el-button type="primary" class="!rounded-xl !bg-slate-800 !border-none font-bold shadow-md shadow-slate-300 !h-11 px-6" @click="isImportModalVisible = true">
          📥 Import Blacklist
        </el-button>
      </div>
    </div>

    <div class="bg-white rounded-3xl border border-slate-100 shadow-sm p-4 flex-1">
      <el-table :data="filteredBlacklist" v-loading="store.isLoading" class="w-full">
        
        <el-table-column label="Thông tin Liên hệ" min-width="250">
          <template #default="scope">
            <div class="flex items-center gap-3">
              <div class="w-8 h-8 rounded-full bg-slate-100 flex items-center justify-center text-slate-400">
                <span v-if="scope.row.emailOrPhone.includes('@')">📧</span>
                <span v-else>📱</span>
              </div>
              <span class="font-bold text-slate-800 text-base">{{ scope.row.emailOrPhone }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="Lý do khóa" min-width="250">
          <template #default="scope">
            <el-tag :type="getReasonColor(scope.row.reason)" effect="light" class="!rounded-md !border-none font-medium">
              {{ scope.row.reason }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thời gian đưa vào" width="180">
          <template #default="scope">
            <span class="text-sm text-slate-500">{{ formatDateTime(scope.row.createdAt) }}</span>
          </template>
        </el-table-column>

        <el-table-column fixed="right" width="120" align="right">
          <template #default="scope">
            <el-popconfirm title="Gỡ người này khỏi Blacklist?" @confirm="handleRemove(scope.row.id)" confirm-button-text="Đồng ý" cancel-button-text="Hủy">
              <template #reference>
                <el-button plain type="success" size="small" class="!rounded-lg">
                  Mở Khóa
                </el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
        
        <template #empty>
          <el-empty description="Danh sách đen đang trống. Hệ thống đang an toàn!" :image-size="100" />
        </template>
      </el-table>
    </div>

    <el-dialog v-model="isImportModalVisible" title="📥 Nhập hàng loạt vào Danh sách đen" width="600px" class="!rounded-3xl" destroy-on-close>
      <div class="flex flex-col gap-4">
        
        <div class="bg-blue-50 border border-blue-100 p-3 rounded-xl flex items-start gap-3">
          <span class="text-xl">💡</span>
          <p class="text-xs text-blue-800 font-medium mt-0.5">
            Mẹo: Bạn có thể copy nguyên một cột Email/SĐT từ file Excel và paste thẳng vào ô bên dưới. Hệ thống sẽ tự động tách ra.
          </p>
        </div>

        <div>
          <label class="font-bold text-slate-800 block mb-2">Lý do khóa chung</label>
          <el-select v-model="importReason" class="w-full" placeholder="Chọn lý do...">
            <el-option label="Khách hàng khiếu nại (Spam Report)" value="Spam Report" />
            <el-option label="Email không tồn tại (Hard Bounced)" value="Bounced" />
            <el-option label="Khách hàng yêu cầu Unsubscribe" value="Unsubscribed" />
            <el-option label="Đối thủ cạnh tranh" value="Đối thủ" />
          </el-select>
        </div>

        <div>
          <label class="font-bold text-slate-800 block mb-2">Danh sách Email / Số điện thoại</label>
          <el-input 
            v-model="rawInput" 
            type="textarea" 
            :rows="6" 
            placeholder="nguyenvana@gmail.com&#10;tranb@yahoo.com&#10;0901234567" 
            class="!rounded-xl custom-textarea"
          />
          <p class="text-[11px] text-slate-400 mt-2 font-medium">Ngăn cách nhau bởi dấu phẩy, khoảng trắng, hoặc xuống dòng.</p>
        </div>

        <div v-if="parsedEmails.length > 0" class="bg-slate-50 p-3 rounded-xl border border-slate-200">
          <p class="text-xs font-bold text-slate-700">Đã nhận diện được <span class="text-indigo-600 text-lg">{{ parsedEmails.length }}</span> liên hệ hợp lệ.</p>
        </div>

      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="isImportModalVisible = false" class="!rounded-xl !h-10">Hủy</el-button>
          <el-button type="primary" @click="submitImport" :loading="store.isImporting" :disabled="parsedEmails.length === 0" class="!rounded-xl !bg-slate-800 !border-none font-bold !h-10 px-6 shadow-md">
            Khóa {{ parsedEmails.length }} Liên hệ
          </el-button>
        </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useCrmBlacklistStore } from '../stores/crm-blacklist.store';
import dayjs from 'dayjs';

const store = useCrmBlacklistStore();

// UI States
const searchQuery = ref('');
const isImportModalVisible = ref(false);

// Import Form
const importReason = ref('Bounced');
const rawInput = ref('');

onMounted(() => {
  store.fetchBlacklist();
});

// --- LỌC Ở FRONTEND ---
const filteredBlacklist = computed(() => {
  if (!searchQuery.value) return store.blacklist;
  const q = searchQuery.value.toLowerCase();
  return store.blacklist.filter(item => item.emailOrPhone.toLowerCase().includes(q));
});

// --- LOGIC PARSE EMAIL/SĐT TỪ TEXTAREA ---
const parsedEmails = computed(() => {
  if (!rawInput.value) return [];
  // Tách chuỗi dựa trên khoảng trắng, dấu phẩy, hoặc xuống dòng (\n)
  const tokens = rawInput.value.split(/[\s,;\n]+/);
  
  // Lọc ra các chuỗi không rỗng và xóa khoảng trắng thừa
  const cleanTokens = tokens.map(t => t.trim()).filter(t => t.length > 0);
  
  // Loại bỏ các giá trị trùng lặp (Set) trước khi gửi lên API
  return [...new Set(cleanTokens)];
});

// --- ACTIONS ---
const submitImport = async () => {
  if (parsedEmails.value.length === 0) return;
  
  const success = await store.importAction(parsedEmails.value, importReason.value);
  if (success) {
    isImportModalVisible.value = false;
    rawInput.value = ''; // Reset form
  }
};

const handleRemove = (id: number) => {
  store.removeAction(id);
};

// --- UTILS ---
const formatDateTime = (dateString?: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('DD/MM/YYYY HH:mm');
};

const getReasonColor = (reason: string) => {
  const r = reason.toLowerCase();
  if (r.includes('spam')) return 'danger';
  if (r.includes('bounced')) return 'warning';
  if (r.includes('đối thủ')) return 'info';
  return 'primary';
};
</script>

<style scoped>
/* Bo góc cho textarea của Element Plus */
:deep(.custom-textarea .el-textarea__inner) {
  border-radius: 0.75rem;
  padding: 12px;
}
</style>