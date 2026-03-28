<template>
  <el-drawer 
    v-model="visible" 
    :size="650" 
    :with-header="false"
    class="!bg-slate-50"
  >
    <div v-if="store.isLoading" class="p-6">
      <el-skeleton :rows="10" animated />
    </div>

    <div v-else-if="store.leadData" class="h-full flex flex-col">
      <div class="p-6 bg-white border-b border-slate-200 shrink-0">
        <div class="flex justify-between items-start mb-3">
          <div>
            <h2 class="text-2xl font-bold text-slate-800">
              {{ store.leadData.studentName || 'Khách hàng #' + store.leadData.id }}
            </h2>
            <p class="text-slate-500 text-sm mt-1 flex gap-2 items-center">
              <span>SĐT: {{ store.leadData.phone || 'Chưa cập nhật' }}</span>
              <span class="text-slate-300">|</span>
              <el-tag size="small" type="info">{{ store.leadData.utmSource || 'Direct' }}</el-tag>
            </p>
          </div>
          <div class="flex gap-2">
            <el-button type="success" plain class="!font-bold !rounded-lg" @click="handleWon">
              🏆 Chốt Thành Công
            </el-button>
            <el-button type="danger" plain class="!font-bold !rounded-lg" @click="showLostModal = true">
              ❌ Báo Thất Bại
            </el-button>
          </div>
        </div>

        <div class="flex items-center gap-2 mt-4">
          <span class="text-sm font-medium text-slate-500">Nhãn:</span>
          <el-tag 
            v-for="tag in store.leadData.tagIds" 
            :key="tag" 
            closable 
            @close="removeTag(tag)"
          >
            Tag {{ tag }}
          </el-tag>
          <el-button size="small" class="!rounded-full">+ Thêm Nhãn</el-button>
        </div>
      </div>

      <div class="flex-1 overflow-y-auto p-6">
        <el-tabs v-model="activeTab" class="crm-custom-tabs">
          
          <el-tab-pane label="📝 Thông tin" name="info">
            <el-form :model="infoForm" label-position="top" class="bg-white p-5 rounded-xl border border-slate-200">
              <el-form-item label="Dịch vụ quan tâm">
                <el-select v-model="infoForm.serviceId" class="w-full" placeholder="Chọn dịch vụ...">
                  <el-option label="Khóa Giao tiếp Cơ bản" :value="1" />
                  <el-option label="Coaching 1:1 Cao cấp" :value="2" />
                </el-select>
              </el-form-item>
              
              <div class="grid grid-cols-2 gap-4">
                <el-form-item label="Doanh thu dự kiến (VNĐ)">
                  <el-input-number v-model="infoForm.expectedRevenue" :min="0" :step="500000" class="w-full" />
                </el-form-item>
                <el-form-item label="Ngày dự kiến chốt">
                  <el-date-picker v-model="infoForm.expectedClosingDate" type="date" placeholder="Chọn ngày" class="w-full" />
                </el-form-item>
              </div>

              <el-button type="primary" class="w-full !rounded-lg !bg-indigo-600 !border-none" @click="saveInfo" :loading="store.isSubmitting">
                Lưu Thay Đổi
              </el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="⏱ Nhật ký & Ghi chú" name="activities">
            <div class="bg-white p-4 rounded-xl border border-slate-200 mb-6 shadow-sm">
              <el-input 
                v-model="activityForm.description" 
                type="textarea" :rows="3" 
                placeholder="Nhập nội dung cuộc gọi hoặc ghi chú tư vấn..." 
                class="mb-3"
              />
              <div class="flex justify-between items-center">
                <el-radio-group v-model="activityForm.actionType" size="small">
                  <el-radio-button label="CALL">📞 Gọi điện</el-radio-button>
                  <el-radio-button label="NOTE">📝 Ghi chú</el-radio-button>
                  <el-radio-button label="MEETING">🤝 Gặp mặt</el-radio-button>
                </el-radio-group>
                <el-button type="primary" @click="postActivity" :loading="store.isSubmitting" class="!bg-indigo-600 !border-none !rounded-lg">
                  Lưu Nhật Ký
                </el-button>
              </div>
            </div>

            <el-timeline v-if="store.activities.length > 0">
              <el-timeline-item
                v-for="act in store.activities"
                :key="act.id"
                :timestamp="formatDate(act.createdAt)"
                placement="top"
                :type="act.actionType === 'CALL' ? 'primary' : 'success'"
              >
                <el-card shadow="never" class="!border-slate-200 !rounded-xl">
                  <div class="text-sm font-bold text-slate-700 mb-1">
                    {{ act.actionType === 'CALL' ? 'Đã gọi điện' : 'Ghi chú hệ thống' }}
                  </div>
                  <p class="text-slate-600 text-sm whitespace-pre-wrap">{{ act.description }}</p>
                </el-card>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="Chưa có lịch sử chăm sóc" :image-size="60" />
          </el-tab-pane>

          <el-tab-pane label="⏰ Đặt Lịch Hẹn" name="tasks">
            <el-form :model="taskForm" label-position="top" class="bg-white p-5 rounded-xl border border-slate-200">
              <el-form-item label="Tiêu đề nhắc hẹn">
                <el-input v-model="taskForm.subject" placeholder="VD: Gọi lại cho khách vào cuối tuần" />
              </el-form-item>
              
              <div class="grid grid-cols-2 gap-4">
                <el-form-item label="Loại hình">
                  <el-select v-model="taskForm.taskType" class="w-full">
                    <el-option label="Gọi điện lại" value="CALL" />
                    <el-option label="Gửi Email" value="EMAIL" />
                    <el-option label="Hẹn Gặp" value="MEETING" />
                  </el-select>
                </el-form-item>
                <el-form-item label="Thời gian nhắc">
                  <el-date-picker v-model="taskForm.dueDate" type="datetime" placeholder="Chọn giờ" class="w-full" />
                </el-form-item>
              </div>

              <el-form-item label="Ghi chú thêm">
                <el-input v-model="taskForm.description" type="textarea" :rows="2" />
              </el-form-item>

              <el-button type="primary" class="w-full !rounded-lg !bg-orange-500 !border-none" @click="createTask" :loading="store.isSubmitting">
                Tạo Nhắc Hẹn
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-dialog v-model="showLostModal" title="Xác nhận thẻ Thất bại" width="400px" class="!rounded-2xl">
      <el-form label-position="top">
        <el-form-item label="Chọn lý do khách không mua" required>
          <el-select v-model="lostForm.lostReasonId" class="w-full" placeholder="Vui lòng chọn...">
            <el-option label="Khách chê giá đắt" :value="1" />
            <el-option label="Khách không nghe máy nhiều lần" :value="2" />
            <el-option label="Đã đăng ký bên khác" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="Ghi chú thêm (Nếu có)">
          <el-input v-model="lostForm.note" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showLostModal = false">Hủy</el-button>
        <el-button type="danger" @click="handleLost" :loading="store.isSubmitting">Xác nhận Thất Bại</el-button>
      </template>
    </el-dialog>

  </el-drawer>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { useCrmLeadDetailStore } from '../../stores/crm-lead-detail.store';
import { ElMessage, ElMessageBox } from 'element-plus';
import dayjs from 'dayjs';

const store = useCrmLeadDetailStore();

// UI States
const visible = ref(false);
const activeTab = ref('activities');
const showLostModal = ref(false);
const currentLeadId = ref<number | null>(null);

// Forms
const infoForm = reactive({ serviceId: null, expectedRevenue: 0, expectedClosingDate: null });
const activityForm = reactive({ actionType: 'CALL', description: '' });
const taskForm = reactive({ subject: '', taskType: 'CALL', description: '', dueDate: null });
const lostForm = reactive({ lostReasonId: null, note: '' });

// HÀM MỞ DRAWER TỪ COMPONENT CHA (Kanban / Table)
const open = async (leadId: number) => {
  currentLeadId.value = leadId;
  activeTab.value = 'activities'; // Default tab
  visible.value = true;
  
  await store.fetchLeadFullDetail(leadId);
  
  if (store.leadData) {
    infoForm.serviceId = store.leadData.serviceId;
    infoForm.expectedRevenue = store.leadData.expectedRevenue;
    infoForm.expectedClosingDate = store.leadData.expectedClosingDate;
  }
};

// Cung cấp hàm `open` ra bên ngoài
defineExpose({ open });

// --- CÁC HÀM XỬ LÝ LOGIC ---

const saveInfo = async () => {
  if (!currentLeadId.value) return;
  await store.saveLeadInfo(currentLeadId.value, infoForm);
};

const postActivity = async () => {
  if (!currentLeadId.value || !activityForm.description.trim()) {
    ElMessage.warning('Vui lòng nhập nội dung ghi chú');
    return;
  }
  const success = await store.addActivityLog(currentLeadId.value, { ...activityForm });
  if (success) {
    activityForm.description = ''; // Reset form
  }
};

const createTask = async () => {
  if (!currentLeadId.value || !taskForm.subject || !taskForm.dueDate) {
    ElMessage.warning('Vui lòng nhập tiêu đề và thời gian nhắc hẹn');
    return;
  }
  const success = await store.createLeadTask({
    leadId: currentLeadId.value,
    ...taskForm
  });
  if (success) {
    taskForm.subject = ''; taskForm.description = ''; taskForm.dueDate = null;
    activeTab.value = 'activities'; // Nhảy về tab lịch sử xem cho đỡ trống
  }
};

const handleWon = () => {
  ElMessageBox.confirm('Xác nhận chốt đơn thành công khách hàng này?', 'Chúc mừng', {
    confirmButtonText: 'Đồng ý',
    cancelButtonText: 'Hủy',
    type: 'success',
  }).then(async () => {
    if (currentLeadId.value) {
      await store.closeLead(currentLeadId.value, 'WON');
      visible.value = false;
      // Emit sự kiện để Kanban load lại cột nếu cần
    }
  }).catch(() => {});
};

const handleLost = async () => {
  if (!lostForm.lostReasonId) {
    ElMessage.warning('Vui lòng chọn lý do thất bại');
    return;
  }
  if (currentLeadId.value) {
    const success = await store.closeLead(currentLeadId.value, 'LOST', { ...lostForm });
    if (success) {
      showLostModal.value = false;
      visible.value = false;
      // Emit sự kiện refresh Kanban
    }
  }
};

const removeTag = (tagId: number) => {
  console.log('Remove tag ID:', tagId);
  // Thực hiện API xóa tag
};

const formatDate = (dateString: string) => {
  return dayjs(dateString).format('DD/MM/YYYY HH:mm');
};
</script>

<style scoped>
/* Format UI của El-tabs cho hiện đại */
:deep(.crm-custom-tabs .el-tabs__item) {
  font-weight: 600;
  color: #64748b;
  font-size: 15px;
}
:deep(.crm-custom-tabs .el-tabs__item.is-active) {
  color: #4f46e5;
}
:deep(.crm-custom-tabs .el-tabs__active-bar) {
  background-color: #4f46e5;
  height: 3px;
  border-radius: 3px;
}
</style>