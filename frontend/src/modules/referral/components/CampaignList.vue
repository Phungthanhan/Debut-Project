<template>
  <div class="bg-white rounded-2xl shadow-sm border border-gray-200 flex flex-col h-[800px]">
    <div class="p-4 border-b border-gray-100 bg-gray-50/50 flex justify-between items-center">
      <h2 class="font-bold text-gray-700 uppercase tracking-wide text-sm">Danh sách Chiến dịch</h2>
      <el-button type="primary" size="small" @click="openModal(null)">+ Tạo mới</el-button>
    </div>
    
    <div class="flex-1 overflow-y-auto p-3 space-y-3" v-loading="loading">
      <div v-if="campaigns.length === 0" class="text-center py-10 text-gray-400">
        <el-icon class="text-4xl mb-2 text-gray-300"><Calendar /></el-icon>
        <p class="text-sm">Chưa có chiến dịch nào.</p>
      </div>

      <div 
        v-for="camp in campaigns" :key="camp.id"
        @click="selectCamp(camp)"
        class="p-4 rounded-xl border cursor-pointer transition-all duration-200 relative group"
        :class="activeId === camp.id ? 'bg-blue-50 border-blue-400 shadow-md' : 'bg-white border-gray-100 hover:border-blue-200 hover:bg-gray-50'"
      >
        <div class="absolute top-4 right-4">
          <span class="flex items-center gap-1 text-[10px] font-bold uppercase" :class="camp.isActive ? 'text-green-600' : 'text-gray-400'">
            <span class="w-2 h-2 rounded-full" :class="camp.isActive ? 'bg-green-500 animate-pulse' : 'bg-gray-300'"></span>
            {{ camp.isActive ? 'Đang chạy' : 'Đã tắt' }}
          </span>
        </div>

        <h3 class="font-bold text-gray-800 mb-1 pr-20 truncate">{{ camp.name }}</h3>
        <div class="text-xs text-gray-500 mt-2">
          📅 {{ formatDate(camp.startAt) }} - {{ formatDate(camp.endAt) }}
        </div>
        
        <div class="mt-3 pt-3 border-t border-gray-100 flex gap-2 opacity-0 group-hover:opacity-100 transition-opacity" v-if="activeId === camp.id">
           <el-button size="small" type="primary" plain @click.stop="openModal(camp)">Sửa</el-button>
           <el-button size="small" type="danger" plain @click.stop="handleDelete(camp.id)">Xóa</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="showModal" :title="form.id ? 'Sửa Chiến Dịch' : 'Tạo Chiến Dịch'" width="500px">
      <el-form :model="form" label-position="top">
        <el-form-item label="Tên chiến dịch" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Thời gian áp dụng" required>
          <el-date-picker v-model="form.dateRange" type="datetimerange" value-format="YYYY-MM-DDTHH:mm:ss" class="!w-full" />
        </el-form-item>
        <el-form-item label="Trạng thái">
          <el-switch v-model="form.isActive" active-text="Bật" inactive-text="Tắt" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showModal = false">Hủy</el-button>
        <el-button type="primary" @click="save" :loading="isSubmitting">Lưu</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import request from '@/modules/auth/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Calendar } from '@element-plus/icons-vue';

const emit = defineEmits(['select']);

const campaigns = ref<any[]>([]);
const loading = ref(false);
const activeId = ref<number | null>(null);

const showModal = ref(false);
const isSubmitting = ref(false);
const form = reactive({ id: 0, name: '', isActive: true, dateRange: [] as string[] });

onMounted(() => fetchCamps());

const fetchCamps = async () => {
  loading.value = true;
  try {
    const res: any = await request.get('/super-admin/referral-campaigns');
    let payload = res.data || res.result || res;
    campaigns.value = Array.isArray(payload?.content) ? payload.content : (Array.isArray(payload) ? payload : []);
  } catch (e) { ElMessage.error('Lỗi lấy chiến dịch'); } 
  finally { loading.value = false; }
};

const selectCamp = (camp: any) => {
  activeId.value = camp.id;
  emit('select', camp); // Báo cho cha biết
};

const openModal = (camp: any) => {
  if (camp) {
    form.id = camp.id; form.name = camp.name; form.isActive = camp.isActive;
    form.dateRange = [camp.startAt, camp.endAt];
  } else {
    form.id = 0; form.name = ''; form.isActive = true; form.dateRange = [];
  }
  showModal.value = true;
};

const save = async () => {
  isSubmitting.value = true;
  const payload = { name: form.name, startAt: form.dateRange[0], endAt: form.dateRange[1], isActive: form.isActive };
  try {
    if (form.id) await request.patch(`/super-admin/referral-campaigns/${form.id}`, payload);
    else await request.post('/super-admin/referral-campaigns', payload);
    showModal.value = false;
    ElMessage.success('Lưu thành công');
    await fetchCamps();
  } catch (e) {} finally { isSubmitting.value = false; }
};

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('Xóa chiến dịch này?', 'Cảnh báo', { type: 'error' });
    await request.delete(`/super-admin/referral-campaigns/${id}`);
    ElMessage.success('Đã xóa');
    if (activeId.value === id) { activeId.value = null; emit('select', null); }
    fetchCamps();
  } catch (e) {}
};

const formatDate = (d: string) => d ? new Date(d).toLocaleDateString('vi-VN') : '---';
</script>