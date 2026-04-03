<template>
  <el-drawer 
    v-model="visible" 
    :size="650" 
    :with-header="false"
    class="!bg-slate-50 crm-drawer"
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

            <div class="bg-slate-50 border border-slate-200 px-3 py-1.5 rounded-lg flex items-center gap-3 shadow-sm mt-3 w-fit">
              <span class="text-[11px] uppercase tracking-wide font-black" :class="store.leadData.isSubscribedEmail ? 'text-emerald-600' : 'text-slate-400'">
                {{ store.leadData.isSubscribedEmail ? 'Đang nhận Marketing' : 'Đã Tắt Marketing' }}
              </span>
              <el-switch 
                v-model="store.leadData.isSubscribedEmail" 
                size="small"
                style="--el-switch-on-color: #10b981;"
                @change="handleToggleEmail"
              />
            </div>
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

        <div class="flex flex-wrap items-center gap-2 mt-4">
          <span class="text-sm font-medium text-slate-500 mr-1">Nhãn:</span>
          
          <template v-if="store.leadData.tags && store.leadData.tags.length > 0">
             <span 
                v-for="tag in store.leadData.tags" :key="tag.id"
                class="inline-flex items-center gap-1 px-2.5 py-1 rounded-md font-bold text-[11px] border group" 
                :style="{ backgroundColor: tag.color + '1A', color: tag.color, borderColor: tag.color + '33' }"
              >
                {{ tag.name }}
                <el-icon class="cursor-pointer ml-1 opacity-50 hover:opacity-100 hover:text-rose-500 transition-all" @click="handleRemoveTag(tag.id)">
                  <Close />
                </el-icon>
              </span>
          </template>
          
          <span v-else class="text-xs text-slate-300 italic">Chưa có nhãn</span>

          <el-popover placement="bottom-start" :width="250" trigger="click" @show="settingsStore.fetchActiveTags()">
            <template #reference>
              <el-button size="small" class="!rounded-full ml-1" :loading="isTagging">
                + Thêm Nhãn
              </el-button>
            </template>
            
            <div class="flex flex-col gap-2 p-1">
               <p class="text-xs font-bold text-slate-400 uppercase tracking-widest mb-1">Chọn nhãn phân loại</p>
               
               <div 
                  v-for="tag in availableTags" 
                  :key="tag.id"
                  class="flex items-center gap-2 px-3 py-2 hover:bg-slate-50 rounded-lg cursor-pointer transition-colors border border-transparent hover:border-slate-100"
                  @click="handleAddTag(tag)"
               >
                  <span class="w-3 h-3 rounded-full shadow-sm" :style="{ backgroundColor: tag.color }"></span>
                  <span class="text-sm font-bold text-slate-700">{{ tag.name }}</span>
               </div>

               <div v-if="availableTags.length === 0" class="text-center text-xs text-slate-400 py-3">
                 Không còn nhãn nào để thêm.
               </div>
            </div>
          </el-popover>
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

          <el-tab-pane label="⏱ Nhật ký & Tương tác" name="activities">
            <div class="flex justify-between items-center mb-4">
              <h3 class="font-bold text-slate-700">Lịch sử Chăm sóc</h3>
              <el-radio-group v-model="timelineView" size="small">
                <el-radio-button label="SALE">Ghi chú Sale</el-radio-button>
                <el-radio-button label="MARKETING">Log Marketing</el-radio-button>
              </el-radio-group>
            </div>

            <div v-if="timelineView === 'SALE'">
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

              <el-timeline v-if="store.activities && store.activities.length > 0">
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
              <el-empty v-else description="Chưa có lịch sử chăm sóc từ Sale" :image-size="60" />
            </div>

            <div v-if="timelineView === 'MARKETING'" v-loading="store.isLoadingTimeline">
              <el-timeline v-if="store.interactions && store.interactions.length > 0">
                <el-timeline-item
                  v-for="log in store.interactions"
                  :key="log.id"
                  :timestamp="formatDate(log.interactedAt)"
                  :type="getTimelineType(log.interactionType)"
                  :icon="getTimelineIcon(log.interactionType)"
                  placement="top"
                >
                  <el-card shadow="never" class="!border-slate-200 !rounded-xl">
                    <div class="text-sm font-bold mb-1" :class="getTextColor(log.interactionType)">
                      {{ formatInteractionName(log.interactionType) }}
                    </div>
                    <p class="text-xs text-slate-500 mt-1" v-if="log.description">{{ log.description }}</p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
              <el-empty v-else description="Khách hàng chưa có tương tác Email/Zalo nào" :image-size="60" />
            </div>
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

          <el-tab-pane label="🤖 Automation" name="automation">
            <div class="flex flex-col gap-4 h-full" v-loading="store.isLoadingAutomation">
              <div class="bg-indigo-50 border border-indigo-100 p-3 rounded-xl flex items-center gap-3">
                <span class="text-2xl">⚙️</span>
                <p class="text-xs text-indigo-700 font-medium">Theo dõi các kịch bản tự động mà khách này đang tham gia. Có thể can thiệp nếu cần.</p>
              </div>

              <div v-if="store.enrollments && store.enrollments.length > 0" class="space-y-4">
                <div 
                  v-for="en in store.enrollments" :key="en.id"
                  class="bg-white rounded-2xl border p-4 shadow-sm relative overflow-hidden transition-all"
                  :class="{
                    'border-emerald-200 bg-emerald-50/20': en.status === 'WAITING',
                    'border-rose-300 bg-rose-50': en.status === 'FAILED',
                    'border-slate-200 opacity-60': en.status === 'COMPLETED' || en.status === 'CANCELLED'
                  }"
                >
                  <div class="flex justify-between items-start mb-2">
                    <h4 class="font-black text-slate-800 text-sm flex-1">{{ en.campaignName }}</h4>
                    <el-tag :type="getStatusType(en.status)" size="small" effect="dark" class="!rounded-md !font-bold !border-none ml-2 shrink-0">
                      {{ formatStatus(en.status) }}
                    </el-tag>
                  </div>

                  <div v-if="en.status === 'FAILED'" class="mb-3 bg-white p-2 rounded-lg border border-rose-100">
                    <p class="text-[11px] font-bold text-rose-500 uppercase tracking-wide">Lý do lỗi:</p>
                    <p class="text-xs text-rose-700 font-mono mt-0.5">{{ en.errorMessage || 'Lỗi hệ thống không xác định' }}</p>
                  </div>

                  <div class="flex items-center justify-between mt-3 pt-3 border-t border-slate-100/60">
                    <div>
                      <p class="text-[10px] font-bold text-slate-400 uppercase">Hành động tiếp theo</p>
                      <p class="text-xs font-medium text-slate-600 mt-0.5" v-if="en.status === 'WAITING'">Lúc: {{ formatDate(en.executeAt) }}</p>
                      <p class="text-xs font-medium text-slate-400 mt-0.5" v-else>Đã dừng/kết thúc</p>
                    </div>
                    
                    <div class="flex gap-2" v-if="en.status === 'WAITING' || en.status === 'FAILED'">
                      <el-button v-if="en.status === 'FAILED'" type="primary" size="small" plain class="!rounded-lg" @click="handleRetryAutomation(en.id)">
                        Thử lại
                      </el-button>
                      <el-popconfirm title="Rút khách khỏi kịch bản này?" @confirm="handleCancelAutomation(en.id)">
                        <template #reference>
                          <el-button type="danger" size="small" plain class="!rounded-lg">Dừng ngay</el-button>
                        </template>
                      </el-popconfirm>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="Khách hàng chưa nằm trong phễu Automation nào." :image-size="60" />
            </div>
          </el-tab-pane>

        </el-tabs>
      </div>
    </div>

    <el-dialog v-model="showLostModal" title="Xác nhận thẻ Thất bại" width="400px" class="!rounded-2xl" append-to-body>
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
import { ref, reactive, computed } from 'vue';
import { Close, Clock, Message, Check } from '@element-plus/icons-vue';
import { useCrmLeadDetailStore } from '../../stores/crm-lead-detail.store';
import { useCrmSettingsStore } from '../../stores/crm-settings.store'; 
import { crmLeadService } from '../../services/crm-lead.service'; 
import { ElMessage, ElMessageBox } from 'element-plus';
import dayjs from 'dayjs';

const store = useCrmLeadDetailStore();
const settingsStore = useCrmSettingsStore();

// UI States
const visible = ref(false);
const activeTab = ref('activities');
const timelineView = ref('SALE'); // Chuyển đổi giữa Sale và Marketing Logs
const showLostModal = ref(false);
const currentLeadId = ref<number | null>(null);
const isTagging = ref(false);

// Forms
const infoForm = reactive({ serviceId: null, expectedRevenue: 0, expectedClosingDate: null });
const activityForm = reactive({ actionType: 'CALL', description: '' });
const taskForm = reactive({ subject: '', taskType: 'CALL', description: '', dueDate: null });
const lostForm = reactive({ lostReasonId: null, note: '' });


// 🌟 HÀM MỞ DRAWER ĐƯỢC NÂNG CẤP
const open = async (leadId: number) => {
  currentLeadId.value = leadId;
  activeTab.value = 'activities'; 
  timelineView.value = 'SALE';
  visible.value = true;
  
  // Tải dữ liệu cũ
  await store.fetchLeadFullDetail(leadId);
  
  // Tải dữ liệu Automation MỚI (Đảm bảo store của bác đã tích hợp 2 hàm này)
  if (store.fetchInteractions) await store.fetchInteractions(leadId);
  if (store.fetchEnrollments) await store.fetchEnrollments(leadId);
  
  if (store.leadData) {
    infoForm.serviceId = store.leadData.serviceId;
    infoForm.expectedRevenue = store.leadData.expectedRevenue;
    infoForm.expectedClosingDate = store.leadData.expectedClosingDate;
  }
};

defineExpose({ open });

// ==========================================
// LOGIC QUẢN LÝ NHÃN (TAG)
// ==========================================
const availableTags = computed(() => {
  if (!store.leadData) return [];
  const currentTags = store.leadData.tags || [];
  return settingsStore.activeTags.filter((t: any) => !currentTags.some((ct: any) => ct.id === t.id));
});

const handleAddTag = async (tag: any) => {
  if (!currentLeadId.value) return;
  isTagging.value = true;
  try {
    await crmLeadService.addTagToLead(currentLeadId.value, tag.id);
    if (!store.leadData.tags) store.leadData.tags = [];
    store.leadData.tags.push({ id: tag.id, name: tag.name, color: tag.color });
    ElMessage.success("Đã dán nhãn thành công!");
  } catch (e: any) {
    ElMessage.error(e.response?.data?.message || "Lỗi khi gắn nhãn");
  } finally {
    isTagging.value = false;
  }
};

const handleRemoveTag = async (tagId: number) => {
  if (!currentLeadId.value) return;
  try {
    await crmLeadService.removeTagFromLead(currentLeadId.value, tagId);
    store.leadData.tags = store.leadData.tags.filter((t: any) => t.id !== tagId);
  } catch (e: any) {
    ElMessage.error("Không thể gỡ nhãn");
  }
};

// ==========================================
// 🌟 LOGIC MỚI: AUTOMATION & TƯƠNG TÁC
// ==========================================

const handleToggleEmail = async (val: string | number | boolean) => {
  if (currentLeadId.value && store.toggleEmailSubscription) {
    const success = await store.toggleEmailSubscription(currentLeadId.value, Boolean(val));
    if (!success && store.leadData) {
      store.leadData.isSubscribedEmail = !val; // Hoàn tác UI nếu API lỗi
    }
  }
};

const handleRetryAutomation = (enrollmentId: number) => {
  if (currentLeadId.value && store.retryAutomation) {
    store.retryAutomation(enrollmentId, currentLeadId.value);
  }
};

const handleCancelAutomation = (enrollmentId: number) => {
  if (currentLeadId.value && store.cancelAutomation) {
    store.cancelAutomation(enrollmentId, currentLeadId.value);
  }
};

// UI Helpers cho Timeline Marketing
const getTimelineType = (type: string) => {
  if (type.includes('OPEN')) return 'success';
  if (type.includes('CLICK')) return 'warning';
  if (type.includes('FAILED') || type.includes('BOUNCED')) return 'danger';
  return 'primary';
};

const getTimelineIcon = (type: string) => {
  if (type.includes('OPEN')) return Check;
  if (type.includes('CLICK')) return Clock;
  if (type.includes('FAILED') || type.includes('BOUNCED')) return Close;
  return Message;
};

const getTextColor = (type: string) => {
  if (type.includes('OPEN')) return 'text-emerald-600';
  if (type.includes('CLICK')) return 'text-amber-600';
  if (type.includes('FAILED') || type.includes('BOUNCED')) return 'text-rose-600';
  return 'text-blue-600';
};

const formatInteractionName = (type: string) => {
  const map: Record<string, string> = {
    'EMAIL_DELIVERED': '📤 Đã nhận Email',
    'EMAIL_OPENED': '👁️ Đã Mở Email',
    'EMAIL_CLICKED': '🖱️ Đã Click Link (Mở Web)',
    'EMAIL_BOUNCED': '🛑 Gửi Email thất bại',
    'EMAIL_SPAM': '⚠️ Khách report thư rác',
    'ZALO_DELIVERED': '💬 Đã gửi tin Zalo',
  };
  return map[type] || type;
};

// UI Helpers cho Automation Trạng thái
const getStatusType = (status: string) => {
  switch (status) {
    case 'WAITING': return 'success';
    case 'FAILED': return 'danger';
    case 'CANCELLED': return 'info';
    case 'COMPLETED': return 'info';
    default: return 'primary';
  }
};

const formatStatus = (status: string) => {
  switch (status) {
    case 'WAITING': return 'Đang chạy ⏳';
    case 'FAILED': return 'Bị Lỗi ❌';
    case 'CANCELLED': return 'Đã dừng 🛑';
    case 'COMPLETED': return 'Hoàn tất ✅';
    default: return status;
  }
};

// ==========================================
// CÁC LOGIC FORM CŨ CỦA BÁC
// ==========================================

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
  if (success) activityForm.description = ''; 
};

const createTask = async () => {
  if (!currentLeadId.value || !taskForm.subject || !taskForm.dueDate) {
    ElMessage.warning('Vui lòng nhập tiêu đề và thời gian nhắc hẹn');
    return;
  }
  const success = await store.createLeadTask({ leadId: currentLeadId.value, ...taskForm });
  if (success) {
    taskForm.subject = ''; taskForm.description = ''; taskForm.dueDate = null;
    activeTab.value = 'activities';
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
    }
  }
};

const formatDate = (dateString: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('DD/MM/YYYY HH:mm');
};
</script>

<style scoped>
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
/* Đảm bảo drawer layout full chiều cao */
:deep(.crm-drawer .el-drawer__body) {
  padding: 0;
  display: flex;
  flex-direction: column;
}
</style>