<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen flex flex-col h-screen">
    
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center mb-6 gap-4 shrink-0">
      <div>
        <h1 class="text-2xl font-bold text-gray-800 flex items-center gap-2">
          Khách hàng của tôi <el-icon class="text-indigo-500"><UserFilled /></el-icon>
        </h1>
        <p class="text-gray-500 text-sm mt-1">Theo dõi tiến trình chốt đơn và để lại lời nhắn cho Sale.</p>
      </div>

      <div class="flex gap-3 w-full md:w-auto">
        <el-select 
          v-model="crmStore.currentPipelineId" 
          placeholder="Chọn phễu bán hàng" 
          class="w-full md:w-64"
          @change="crmStore.changePipeline"
        >
          <el-option v-for="p in crmStore.pipelines" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>

        <el-button type="primary" class="font-bold shadow-md shadow-indigo-200" @click="showCreateModal = true">
          <el-icon class="mr-1"><Plus /></el-icon> Tạo thủ công
        </el-button>
      </div>
    </div>

    <div v-loading="crmStore.loadingBoard" class="flex-1 overflow-x-auto overflow-y-hidden pb-4">
      <div class="flex gap-6 h-full items-start min-w-max px-2">
        
        <div 
          v-for="stage in crmStore.stages" 
          :key="stage.id" 
          class="w-72 md:w-80 flex flex-col max-h-full bg-gray-100/70 rounded-xl p-3 border border-gray-200"
        >
          <div class="flex justify-between items-center mb-4 px-1">
            <h3 class="font-bold text-gray-700 flex items-center gap-2">
              <span class="w-3 h-3 rounded-full" :style="{ backgroundColor: stage.color || '#cbd5e1' }"></span>
              {{ stage.name }}
            </h3>
            <span class="bg-white text-gray-500 text-xs px-2 py-1 rounded-full font-bold shadow-sm">
              {{ getLeadsByStage(stage.id).length }}
            </span>
          </div>

          <div class="flex-1 overflow-y-auto space-y-3 pr-1 scrollbar-hide">
            <div 
              v-for="lead in getLeadsByStage(stage.id)" 
              :key="lead.id"
              class="bg-white p-4 rounded-lg shadow-sm border border-gray-100 cursor-pointer hover:shadow-md hover:border-indigo-200 transition-all"
              @click="openLeadDetail(lead)"
            >
              <div class="font-bold text-gray-800 mb-1 truncate">
                {{ lead.custom_data?.student_name || 'Khách vãng lai' }}
              </div>
              <div class="text-xs text-gray-500 flex items-center gap-1 mb-3">
                <el-icon><Phone /></el-icon> {{ lead.custom_data?.phone || 'Chưa có SĐT' }}
              </div>
              
              <div v-if="lead.custom_data?.affiliate_note" class="bg-yellow-50 text-yellow-700 text-xs p-2 rounded border border-yellow-100 truncate line-clamp-2 whitespace-normal">
                <span class="font-bold">Ghi chú:</span> {{ lead.custom_data.affiliate_note }}
              </div>
            </div>
            
            <div v-if="getLeadsByStage(stage.id).length === 0" class="text-center text-gray-400 text-xs py-6 border-2 border-dashed border-gray-200 rounded-lg">
              Chưa có khách hàng
            </div>
          </div>
        </div>

      </div>
    </div>

    <el-dialog v-model="showCreateModal" title="Giới thiệu Khách hàng mới" width="450px" destroy-on-close>
      <el-form :model="createForm" label-position="top">
        <el-form-item label="Họ và tên khách hàng (*)">
          <el-input v-model="createForm.student_name" placeholder="VD: Nguyễn Văn A" />
        </el-form-item>
        <el-form-item label="Số điện thoại (*)">
          <el-input v-model="createForm.phone" placeholder="VD: 0912345678" />
        </el-form-item>
        <el-form-item label="Ghi chú thêm cho bộ phận Sale">
          <el-input v-model="createForm.notes" type="textarea" rows="3" placeholder="Sở thích, nhu cầu, thời gian rảnh để gọi điện..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateModal = false">Hủy</el-button>
        <el-button type="primary" :loading="isCreating" @click="handleCreateLead">Gửi thông tin</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailModal" title="Cập nhật thông tin hỗ trợ Sale" width="450px" destroy-on-close>
      <div v-if="selectedLead" v-loading="isUpdating">
        <div class="bg-indigo-50 p-4 rounded-lg mb-4 flex items-center gap-4 border border-indigo-100">
          <div class="w-12 h-12 bg-indigo-500 text-white rounded-full flex items-center justify-center font-bold text-xl">
            {{ selectedLead.custom_data?.student_name?.charAt(0) || 'K' }}
          </div>
          <div>
            <div class="font-bold text-gray-800 text-lg">{{ selectedLead.custom_data?.student_name || 'Khách vãng lai' }}</div>
            <div class="text-gray-500 text-sm">{{ selectedLead.custom_data?.phone || 'Chưa cập nhật SĐT' }}</div>
          </div>
        </div>

        <el-form label-position="top">
          <el-form-item label="Lời nhắn của bạn cho Sale (Chỉ xem được nội dung gần nhất)">
            <el-input 
              v-model="updateNoteContent" 
              type="textarea" 
              rows="4" 
              placeholder="Ví dụ: Khách hẹn thứ 6 tuần sau gọi lại nhé!" 
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="showDetailModal = false">Đóng</el-button>
        <el-button type="primary" :loading="isUpdating" @click="handleUpdateNote">Lưu lời nhắn</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useAffiliateCrmStore } from '../stores/affiliate-crm.store';
import AffiliateCrmService, { type LeadListResponse } from '../services/affiliate-crm.service';
import { ElMessage } from 'element-plus';
import { UserFilled, Plus, Phone } from '@element-plus/icons-vue';

const crmStore = useAffiliateCrmStore();

// Logic lọc thẻ theo cột
const getLeadsByStage = (stageId: number) => {
  return crmStore.leads.filter(l => l.stage_id === stageId);
};

onMounted(() => {
  crmStore.initBoard();
});

// ==========================================
// TẠO LEAD THỦ CÔNG
// ==========================================
const showCreateModal = ref(false);
const isCreating = ref(false);
const createForm = ref({ student_name: '', phone: '', notes: '' });

const handleCreateLead = async () => {
  if (!createForm.value.student_name || !createForm.value.phone) {
    ElMessage.warning('Vui lòng nhập Tên và Số điện thoại!');
    return;
  }
  if (!crmStore.currentPipelineId) {
    ElMessage.error('Hệ thống chưa cấu hình Phễu. Vui lòng thử lại sau.');
    return;
  }

  isCreating.value = true;
  try {
    const payload = {
      pipeline_id: crmStore.currentPipelineId,
      student_name: createForm.value.student_name,
      phone: createForm.value.phone,
      utm_source: 'affiliate_manual',
      custom_data: {
        affiliate_note: createForm.value.notes
      }
    };

    const res = await AffiliateCrmService.createLead(payload);
    if (res.code === 1000) {
      ElMessage.success('Đã gửi khách hàng cho bộ phận Sale chăm sóc!');
      showCreateModal.value = false;
      createForm.value = { student_name: '', phone: '', notes: '' };
      // Load lại board để thấy thẻ mới
      await crmStore.loadBoardData(crmStore.currentPipelineId);
    }
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || 'Lỗi tạo khách hàng');
  } finally {
    isCreating.value = false;
  }
};

// ==========================================
// CẬP NHẬT GHI CHÚ
// ==========================================
const showDetailModal = ref(false);
const isUpdating = ref(false);
const selectedLead = ref<LeadListResponse | null>(null);
const updateNoteContent = ref('');

const openLeadDetail = (lead: LeadListResponse) => {
  selectedLead.value = lead;
  updateNoteContent.value = lead.custom_data?.affiliate_note || '';
  showDetailModal.value = true;
};

const handleUpdateNote = async () => {
  if (!selectedLead.value) return;
  isUpdating.value = true;
  
  try {
    const payload = {
      custom_data: {
        affiliate_note: updateNoteContent.value
      }
    };
    const res = await AffiliateCrmService.updateLead(selectedLead.value.id, payload);
    if (res.code === 1000) {
      ElMessage.success('Đã lưu lời nhắn cho Sale!');
      showDetailModal.value = false;
      // Cập nhật thẻ ngay trên giao diện không cần load lại API
      if (selectedLead.value.custom_data) {
        selectedLead.value.custom_data.affiliate_note = updateNoteContent.value;
      }
    }
  } catch (e: any) {
    ElMessage.error('Lỗi khi lưu lời nhắn');
  } finally {
    isUpdating.value = false;
  }
};
</script>

<style scoped>
/* Ẩn thanh scroll bar cho đẹp mà vẫn vuốt mượt */
.scrollbar-hide::-webkit-scrollbar {
    display: none;
}
.scrollbar-hide {
    -ms-overflow-style: none;
    scrollbar-width: none;
}
</style>