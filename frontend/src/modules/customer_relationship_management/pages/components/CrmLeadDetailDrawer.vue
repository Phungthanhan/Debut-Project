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
              {{ store.leadData.studentName || store.leadData.fullName || 'Khách hàng #' + store.leadData.id }}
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

        <div class="mt-4">
          <label class="text-sm font-bold text-slate-500 mb-2 block">Nhãn Phân Loại:</label>
          <el-select
            v-model="selectedTagIds"
            multiple
            placeholder="Chọn nhãn cho khách hàng..."
            class="w-full"
            @change="handleTagChange"
            :disabled="isTagging"
          >
            <el-option
              v-for="tag in settingsStore.activeTags"
              :key="tag.id"
              :label="tag.name"
              :value="tag.id"
            >
              <div class="flex items-center gap-2">
                <span class="w-3 h-3 rounded-full shadow-sm border border-slate-200" :style="{ backgroundColor: tag.color }"></span>
                <span class="font-bold text-slate-700">{{ tag.name }}</span>
              </div>
            </el-option>
            <template #tag>
               <span 
                  v-for="tagId in selectedTagIds" :key="tagId"
                  class="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-md font-bold text-[11px] border mr-1" 
                  :style="{ 
                    backgroundColor: getTagColor(tagId) + '1A', 
                    color: getTagColor(tagId), 
                    borderColor: getTagColor(tagId) + '33' 
                  }"
                >
                  {{ getTagName(tagId) }}
                </span>
            </template>
          </el-select>
        </div>
      </div>

      <div class="flex-1 overflow-y-auto p-6">
        <el-tabs v-model="activeTab" class="crm-custom-tabs">
          
          <el-tab-pane label="📝 Thông tin" name="info">
            <el-form :model="infoForm" label-position="top" class="bg-white p-5 rounded-xl border border-slate-200">
              <el-form-item label="Sản phẩm / Dịch vụ quan tâm">
                <el-input v-model="infoForm.interestedService" placeholder="VD: Khóa IELTS 6.5, Đi du học Hàn..." clearable class="!rounded-lg" />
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
                  :type="act.isPinned ? 'warning' : (act.activityType === 'CALL' ? 'primary' : 'success')"
                >
                  <el-card shadow="never" class="!border-slate-200 !rounded-xl">
                    <div class="text-sm font-bold text-slate-700 mb-1">
                      {{ act.activityType === 'CALL' ? 'Đã gọi điện' : 'Ghi chú hệ thống' }}
                    </div>
                    <p class="text-slate-600 text-sm whitespace-pre-wrap">{{ act.content }}</p>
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

          <el-tab-pane label="⏰ Lịch Hẹn" name="tasks">
            <div class="bg-white p-4 rounded-xl border border-slate-200 shadow-sm mb-6">
              <h3 class="font-bold text-slate-700 mb-3 border-b pb-2">Thêm lịch hẹn mới</h3>
              <el-form :model="taskForm" label-position="top">
                <el-form-item label="Nội dung nhắc nhở" class="!mb-3">
                  <el-input v-model="taskForm.subject" placeholder="VD: Gọi điện báo giá ưu đãi..." />
                </el-form-item>
                <div class="grid grid-cols-2 gap-3">
                  <el-form-item class="!mb-3">
                    <el-select v-model="taskForm.taskType" class="w-full">
                      <el-option label="📞 Gọi điện" value="CALL" />
                      <el-option label="🤝 Hẹn gặp" value="MEETING" />
                      <el-option label="💬 Nhắn Zalo" value="CHAT" />
                    </el-select>
                  </el-form-item>
                  <el-form-item class="!mb-3">
                    <el-date-picker v-model="taskForm.dueDate" type="datetime" format="HH:mm DD/MM" placeholder="Chọn ngày giờ" class="w-full" />
                  </el-form-item>
                </div>
                <el-button type="primary" class="w-full !rounded-lg !bg-orange-500 !border-none font-bold" @click="createTask" :loading="store.isSubmitting">
                  Tạo Nhắc Hẹn
                </el-button>
              </el-form>
            </div>

            <div class="mb-4">
              <h3 class="font-bold text-slate-700 mb-4">Danh sách công việc</h3>
              
              <div v-if="store.tasks && store.tasks.length > 0" class="flex flex-col gap-3">
                <div 
                  v-for="task in store.tasks" :key="task.id"
                  class="bg-white p-3 rounded-xl border shadow-sm flex items-start gap-3 transition-all"
                  :class="task.status === 'COMPLETED' ? 'border-slate-200 opacity-60 bg-slate-50' : (dayjs(task.dueDate).isBefore(dayjs()) ? 'border-red-300 bg-red-50' : 'border-indigo-100')"
                >
                  <div class="mt-1">
                    <div 
                      class="w-5 h-5 rounded-full border-2 flex items-center justify-center text-transparent"
                      :class="task.status === 'COMPLETED' ? 'bg-emerald-500 border-emerald-500 !text-white' : 'border-slate-300'"
                    >
                      <el-icon :size="12"><Check /></el-icon>
                    </div>
                  </div>

                  <div class="flex-1 min-w-0">
                    <div class="flex justify-between items-start">
                      <h4 class="font-bold text-sm text-slate-800 line-clamp-1" :class="{'line-through text-slate-500': task.status === 'COMPLETED'}">
                        {{ task.subject }}
                      </h4>
                      <el-tag size="small" :type="task.status === 'COMPLETED' ? 'info' : (dayjs(task.dueDate).isBefore(dayjs()) ? 'danger' : 'primary')" class="!rounded shrink-0 ml-2">
                        {{ task.status === 'COMPLETED' ? 'Đã xong' : (dayjs(task.dueDate).isBefore(dayjs()) ? 'Quá hạn' : 'Sắp tới') }}
                      </el-tag>
                    </div>
                    
                    <div class="flex items-center gap-2 mt-1.5 text-xs">
                      <span class="font-bold" :class="task.status === 'COMPLETED' ? 'text-slate-400' : (dayjs(task.dueDate).isBefore(dayjs()) ? 'text-red-500' : 'text-indigo-600')">
                        🕒 {{ formatDateTime(task.dueDate) }}
                      </span>
                      <span class="text-slate-400">•</span>
                      <span class="text-slate-500 font-medium">{{ getTaskTypeName(task.taskType) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-else description="Chưa có lịch hẹn nào" :image-size="60" />
            </div>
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
    <el-dialog v-model="showWonModal" title="🏆 Xác Nhận Chốt Hợp Đồng" width="450px" class="!rounded-3xl" append-to-body>
      <el-form label-position="top">
        <div class="p-4 bg-slate-50 rounded-2xl border border-slate-200 flex justify-between items-center mb-4">
          <div>
            <span class="text-sm font-bold text-slate-700 block">Đây là đơn 0đ / Hỗ trợ?</span>
          </div>
          <el-switch v-model="isFreeOrder" active-color="#10b981" inactive-color="#cbd5e1" @change="wonForm.actualRevenue = 0; wonForm.note = ''" />
        </div>
        <el-form-item v-if="!isFreeOrder" label="Doanh thu thực thu (VNĐ)" required>
          <el-input-number v-model="wonForm.actualRevenue" :min="0" :step="500000" class="w-full" />
        </el-form-item>
        <el-form-item v-if="!isFreeOrder" label="Mã đối soát / Chuyển khoản" required>
          <el-input v-model="wonForm.note" placeholder="VD: VNPAY12345" class="!rounded-xl !font-black" clearable />
        </el-form-item>
      </el-form>
      <template #footer>
  <el-button @click="showWonModal = false" class="!rounded-xl">Hủy</el-button>
  <el-button 
    type="success" 
    @click="submitWon" 
    :loading="store.isSubmitting" 
    :disabled="!isFreeOrder && (!wonForm.note || wonForm.note.trim() === '')" 
    class="!rounded-xl !bg-emerald-500 !border-none font-black"
  >
    {{ isFreeOrder ? 'Xác Nhận Đơn Hỗ Trợ' : 'Kiểm Tra Mã & Chốt' }}
  </el-button>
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
const emit = defineEmits(['refresh']);

// UI States
const visible = ref(false);
const activeTab = ref('activities');
const timelineView = ref('SALE'); 
const showLostModal = ref(false);
const currentLeadId = ref<number | null>(null);
const showWonModal = ref(false);
const isFreeOrder = ref(false);
const wonForm = reactive({ serviceId: null, actualRevenue: 0, note: '' });

// Form & Data States
const isTagging = ref(false);
const selectedTagIds = ref<number[]>([]); // 🌟 Dùng mảng số nguyên để quản lý logic Tag mới

const infoForm = reactive({ interestedService: '', expectedRevenue: 0, expectedClosingDate: null });
const activityForm = reactive({ actionType: 'CALL', description: '' });
const taskForm = reactive({ subject: '', taskType: 'CALL', description: '', dueDate: null });
const lostForm = reactive({ lostReasonId: null, note: '' });


// ==========================================
// HÀM MỞ DRAWER 
// ==========================================
const open = async (leadId: number) => {
  currentLeadId.value = leadId;
  activeTab.value = 'activities'; 
  timelineView.value = 'SALE';
  visible.value = true;
  
  // Nạp danh sách Master Tags từ Backend nếu chưa có
  if (settingsStore.activeTags.length === 0) {
    await settingsStore.fetchActiveTags();
  }

  // Tải chi tiết Khách
  await store.fetchLeadFullDetail(leadId);
  
  if (store.fetchInteractions) await store.fetchInteractions(leadId);
  if (store.fetchEnrollments) await store.fetchEnrollments(leadId);
  
  if (store.leadData) {
    infoForm.interestedService = store.leadData.interestedService || '';
    infoForm.expectedRevenue = store.leadData.expectedRevenue;
    infoForm.expectedClosingDate = store.leadData.expectedClosingDate;

    // 🌟 Gán mảng ID tags hiện tại của khách vào El-Select
    selectedTagIds.value = store.leadData.tags ? store.leadData.tags.map((t: any) => t.id) : [];
  }
};

defineExpose({ open });

// ==========================================
// 🌟 THUẬT TOÁN ĐỒNG BỘ TAG MỚI (DIFF ALGORITHM)
// ==========================================
const handleTagChange = async (newTagIds: number[]) => {
  if (!currentLeadId.value) return;
  isTagging.value = true;
  
  // Lấy mảng ID cũ trước khi thay đổi
  const oldTagIds = store.leadData?.tags?.map((t: any) => t.id) || [];
  
  // Tìm ra Tag nào vừa được Thêm, Tag nào vừa bị Xóa
  const addedTags = newTagIds.filter(id => !oldTagIds.includes(id));
  const removedTags = oldTagIds.filter((id: number) => !newTagIds.includes(id));

  try {
    // Bắn API cho các Tag được thêm
    for (const id of addedTags) {
      await crmLeadService.addTagToLead(currentLeadId.value, id);
    }
    // Bắn API cho các Tag bị xóa
    for (const id of removedTags) {
      await crmLeadService.removeTagFromLead(currentLeadId.value, id);
    }
    
    // Cập nhật lại UI Store bằng cách lọc từ Master Data
    store.leadData.tags = settingsStore.activeTags.filter((t: any) => newTagIds.includes(t.id));
    
  } catch (e: any) {
    ElMessage.error("Lỗi khi đồng bộ nhãn. Đang hoàn tác...");
    selectedTagIds.value = oldTagIds; // Rollback UI nếu gọi API lỗi
  } finally {
    isTagging.value = false;
  }
};

// UI Helpers lấy màu và tên Tag cho template
const getTagColor = (id: number) => {
  const t = settingsStore.activeTags.find((tag: any) => tag.id === id);
  return t ? t.color : '#cbd5e1';
};
const getTagName = (id: number) => {
  const t = settingsStore.activeTags.find((tag: any) => tag.id === id);
  return t ? t.name : 'Unknown';
};


// ==========================================
// LOGIC MARKETING & AUTOMATION
// ==========================================
const handleToggleEmail = async (val: string | number | boolean) => {
  if (currentLeadId.value && store.toggleEmailSubscription) {
    const success = await store.toggleEmailSubscription(currentLeadId.value, Boolean(val));
    if (!success && store.leadData) {
      store.leadData.isSubscribedEmail = !val; 
    }
  }
};

const handleRetryAutomation = (enrollmentId: number) => {
  if (currentLeadId.value && store.retryAutomation) store.retryAutomation(enrollmentId, currentLeadId.value);
};

const handleCancelAutomation = (enrollmentId: number) => {
  if (currentLeadId.value && store.cancelAutomation) store.cancelAutomation(enrollmentId, currentLeadId.value);
};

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
// CÁC LOGIC FORM CŨ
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
  showWonModal.value = true;
};

// const handleWon = () => {
//   ElMessageBox.confirm('Xác nhận chốt đơn thành công khách hàng này?', 'Chúc mừng', {
//     confirmButtonText: 'Đồng ý',
//     cancelButtonText: 'Hủy',
//     type: 'success',
//   }).then(async () => {
//     if (currentLeadId.value) {
//       await store.closeLead(currentLeadId.value, 'WON');
//       visible.value = false;
//     }
//   }).catch(() => {});
// };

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
      
      // 🌟 ĐÁNH ĐỘNG RA BÊN NGOÀI ĐỂ KANBAN LOAD LẠI TRANG
      emit('refresh'); 
    }
  }
};

const formatDate = (dateString: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('DD/MM/YYYY HH:mm');
};

// 🌟 BỔ SUNG THÊM HÀM NÀY NGAY BÊN DƯỚI:
const formatDateTime = (dateString: string) => {
  if (!dateString) return '';
  return dayjs(dateString).format('HH:mm - DD/MM/YYYY');
};

const submitWon = async () => {
  if (currentLeadId.value) {
    // Để gọi đúng chuẩn, ta mượn API updateStage của Kanban thay vì markAsWon
    // Ở file crm-lead-detail.service.ts bạn thêm API này nhé
    const payload = {
      actualRevenue: isFreeOrder.value ? 0 : wonForm.actualRevenue,
      transactionCode: isFreeOrder.value ? '' : wonForm.note
    };
    
    // Gọi store (Sửa lại action closeLead trong store một chút để nó map với API updateStage)
    const success = await store.closeLead(currentLeadId.value, 'WON', payload);
    if (success) {
      showWonModal.value = false;
      visible.value = false;
      
      // 🌟 ĐÁNH ĐỘNG RA BÊN NGOÀI ĐỂ KANBAN LOAD LẠI TRANG
      emit('refresh'); 
    }
  }
};

const getTaskTypeName = (type: string) => {
  const map: Record<string, string> = { CALL: 'Gọi điện', MEETING: 'Hẹn gặp', CHAT: 'Nhắn tin', EMAIL: 'Gửi Email' };
  return map[type] || type;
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
:deep(.crm-drawer .el-drawer__body) {
  padding: 0;
  display: flex;
  flex-direction: column;
}
</style>