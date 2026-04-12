<template>
  <div class="max-w-4xl mx-auto py-4 space-y-6 pb-10">
    
    <section class="bg-white p-5 rounded border shadow-sm relative overflow-hidden">
      <div class="absolute left-0 top-0 bottom-0 w-1 bg-indigo-500"></div>

      <div v-if="!(store.currentSchedule as any)?.is_custom_meeting_link" class="flex items-center gap-3">
        <div class="bg-green-100 p-3 rounded-full text-green-600">
          <el-icon :size="24"><VideoCameraFilled /></el-icon>
        </div>
        <div>
          <h3 class="font-bold text-gray-800">Hệ thống đang ghi hình tự động</h3>
          <p class="text-sm text-gray-500">
            Bạn đang sử dụng Link Meet mặc định. Bot sẽ tự động lưu video sau 24h. 
            <span class="text-green-600 font-medium">Bạn không cần làm gì cả.</span>
          </p>
        </div>
      </div>

      <div v-else>
        <div class="flex justify-between items-start mb-3">
          <div>
            <h3 class="font-bold text-gray-800 text-lg flex items-center gap-2">
              1. Lưu trữ Video Record (Nội bộ)
              <el-tag v-if="!currentRecordingUrl" type="danger" effect="dark" size="small">Chưa lưu</el-tag>
              <el-tag v-else type="success" effect="dark" size="small">Đã lưu hệ thống</el-tag>
            </h3>
          </div>
        </div>
        
        <el-alert
          title="Bạn đã thay đổi Link Meet!"
          description="Vì bạn không dùng link của Bot, hệ thống KHÔNG THỂ tự lưu video. Vui lòng dán thủ công link record vào đây."
          type="warning"
          show-icon
          :closable="false"
          class="mb-3"
        />

        <div class="flex gap-3">
          <el-input 
            v-model="inputRecordUrl" 
            placeholder="Dán link Drive/Youtube record vào đây..." 
            clearable
          >
            <template #prefix>
<el-icon>
    <Link/>
</el-icon></template>
          </el-input>

          <el-button 
            v-if="inputRecordUrl" 
            tag="a" 
            :href="inputRecordUrl" 
            target="_blank" 
            circle 
            plain 
            type="info"
          >
            <el-icon><VideoPlay /></el-icon>
          </el-button>

          <el-button v-permission="'OPERATING_ACTION_EXECUTE'" type="primary" :loading="store.processing" @click="saveRecord">
            Lưu Link
          </el-button>
        </div>
      </div>
    </section>

    <section class="bg-white p-5 rounded border shadow-sm">
      <div class="flex justify-between items-center mb-4">
        <div>
          <h3 class="font-bold text-gray-800 text-lg">2. Email Tổng kết buổi học</h3>
          <p class="text-xs text-gray-400">Gửi nội dung bài học, nhận xét và BTVN cho học viên.</p>
        </div>
        <el-button v-permission="'OPERATING_ACTION_EXECUTE'" plain size="small" :loading="store.processing" @click="saveDraft">
          <el-icon class="mr-1"><EditPen /></el-icon> Lưu nháp
        </el-button>
      </div>

      <el-form label-position="top">
        <el-form-item label="Tiêu đề Email">
          <el-input v-model="recapForm.title" placeholder="Vd: Tổng kết buổi học Java Core - Buổi 5" />
        </el-form-item>

        <el-form-item label="Tài liệu đính kèm">
          <div class="w-full space-y-3">
            <div 
              v-for="(file, index) in recapForm.attachments" 
              :key="index" 
              class="flex flex-col md:flex-row gap-2 items-start md:items-center bg-gray-50 p-2 rounded border border-gray-200"
            >
              <el-input 
                v-model="file.name" 
                placeholder="Tên hiển thị (Vd: Slide bài 1)" 
                class="w-full md:w-1/3"
              >
                 <template #prefix><el-icon><Document/></el-icon></template>
              </el-input>

              <div class="flex items-center gap-2 w-full md:w-2/3">
                <el-input 
                  v-model="file.url" 
                  placeholder="Dán link Drive hoặc Upload file..." 
                  class="flex-1"
                >
                  <template #prefix><el-icon><Link/></el-icon></template>
                </el-input>
                
                <el-upload
                  action=""
                  :http-request="(opts) => handleUploadFile(opts, index)"
                  :show-file-list="false"
                  accept=".jpg,.jpeg,.png,.webp,.pdf"
                >
                  <el-button type="primary" plain :loading="uploadingIndex === index">
                    <el-icon class="mr-1"><Upload /></el-icon> Tải lên
                  </el-button>
                </el-upload>
              </div>
              
              <el-button type="danger" circle plain @click="removeAttachment(index)">
                <el-icon><Minus /></el-icon>
              </el-button>
            </div>

            <el-button type="primary" link @click="addAttachment">
              <el-icon class="mr-1"><Plus /></el-icon> Thêm tài liệu
            </el-button>
          </div>
          <p class="text-xs text-gray-400 mt-1">* Có thể dán link URL bên ngoài hoặc tải file trực tiếp lên hệ thống (Tối đa 10MB/file).</p>
        </el-form-item>
      </el-form>
    </section>

    <section class="bg-gray-50 p-5 rounded border border-gray-200">
      <div class="flex flex-col md:flex-row justify-between items-end gap-4">
        
        <div class="w-full md:w-2/3">
          <label class="text-sm font-medium text-gray-600 mb-1 block">CC Emails (Gửi thêm)</label>
             
          <el-select
            v-model="ccEmails"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="Nhập email, hoặc Paste danh sách từ Excel..."
            class="w-full"
            @paste="handlePaste" 
          >
             <el-option-group label="Đã dùng gần đây" v-if="historyEmails.length > 0">
                <el-option v-for="email in historyEmails" :key="email" :label="email" :value="email" />
             </el-option-group>
          </el-select>
          <p class="text-xs text-gray-400 mt-1 italic">
             Mẹo: Bạn có thể copy cột Email từ Excel và dán thẳng vào đây (hỗ trợ tách dòng tự động).
          </p>
        </div>

        <div class="w-full md:w-auto text-right">
          <p v-if="store.currentRecap?.status === 'SENT'" class="text-green-600 font-bold text-sm mb-2 flex justify-end items-center">
             <el-icon class="mr-1"><Check /></el-icon> Đã gửi lúc {{ formatDate(store.currentRecap.last_updated_at) }}
          </p>
          
          <el-button 
            v-permission="'OPERATING_ACTION_EXECUTE'"
            type="success" 
            size="large" 
            class="w-full font-bold shadow-md transition-transform active:scale-95"
            :disabled="store.currentRecap?.status === 'SENT'"
            :loading="store.processing"
            @click="handlePublish"
          >
            <el-icon class="mr-2"><Promotion /></el-icon> GỬI EMAIL & KẾT THÚC
          </el-button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import { useOperatingStore } from '../../stores/operating.store';
import { ElMessageBox, ElMessage } from 'element-plus';
import { Promotion, Check, Link, EditPen, VideoCameraFilled, VideoPlay, Plus, Minus, Document, Upload } from '@element-plus/icons-vue';
import type { ScheduleType, SaveRecapRequest, RecapAttachment } from '../../services/operating.service';
import dayjs from 'dayjs';
import request from '@/shared/services/request';

const props = defineProps<{
  scheduleId: number;
  type: ScheduleType;
}>();

const store = useOperatingStore();

// Form Data
const inputRecordUrl = ref('');
// Khởi tạo recapForm với attachments là mảng object
const recapForm = ref<SaveRecapRequest>({ title: '', content_html: '', attachments: [] });
const ccEmails = ref<string[]>([]);
const historyEmails = ref<string[]>([]);

// Computed
const currentRecordingUrl = computed(() => store.currentSchedule?.recording_url);

// State quản lý trạng thái loading của từng nút upload
const uploadingIndex = ref<number | null>(null);

/// Hàm xử lý Upload File lên hệ thống (Cloudinary)
// Hàm xử lý Upload File lên hệ thống (Cloudinary)
const handleUploadFile = async (options: any, index: number) => {
  const file = options.file;
  
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.error('File quá lớn, vui lòng chọn file dưới 10MB!');
    return;
  }

  const formData = new FormData();
  formData.append('file', file);
  formData.append('folder', 'goalin_recap');

  uploadingIndex.value = index;
  
  try {
    const res: any = await request.post('/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
    
    // Bóc tách URL dựa theo đúng cấu trúc BE của bạn trả về
    let fileUrl = '';
    if (res.result && res.result.startsWith('http')) fileUrl = res.result;
    // 🔥 ĐÂY LÀ DÒNG FIX LỖI: Lấy URL từ trường message nếu nó là link
    else if (res.message && res.message.startsWith('http')) fileUrl = res.message; 
    else if (res.data?.result && res.data.result.startsWith('http')) fileUrl = res.data.result;
    else if (res.data?.message && res.data.message.startsWith('http')) fileUrl = res.data.message;

    // Nếu bóc tách được URL thành công
    if (fileUrl) {
      const targetAttachment = recapForm.value.attachments[index];
      if (targetAttachment) {
        targetAttachment.url = fileUrl; // Đổ link vào input URL
        
        if (!targetAttachment.name) {
          targetAttachment.name = file.name; // Đổ tên vào input Name
        }
      }
      ElMessage.success('Tải file lên thành công!');
    } else {
      ElMessage.warning('Không lấy được link từ server. Vui lòng thử lại!');
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Có lỗi xảy ra khi tải file lên hệ thống.');
  } finally {
    uploadingIndex.value = null;
  }
};

// --- INIT DATA ---
onMounted(async () => {
  await store.fetchRecap(props.scheduleId, props.type);
  if (store.currentRecap) {
    recapForm.value.title = store.currentRecap.title || '';
    recapForm.value.content_html = store.currentRecap.content_html || '';
    
    // [LOGIC MỚI] Map dữ liệu attachments từ API (Deep copy)
    if (store.currentRecap.attachments && store.currentRecap.attachments.length > 0) {
       // Deep copy để tránh tham chiếu trực tiếp đến store
       recapForm.value.attachments = JSON.parse(JSON.stringify(store.currentRecap.attachments));
    } else {
       // Nếu rỗng, tạo 1 dòng trống mặc định
       recapForm.value.attachments = [{ name: '', url: '' }]; 
    }
  } else {
     recapForm.value.attachments = [{ name: '', url: '' }];
  }
  
  const history = localStorage.getItem('cc_email_history');
  if (history) historyEmails.value = JSON.parse(history);
});

// Thêm dòng tài liệu
const addAttachment = () => {
  recapForm.value.attachments.push({ name: '', url: '' });
};

// Xóa dòng tài liệu
const removeAttachment = (index: number) => {
  recapForm.value.attachments.splice(index, 1);
};

// Hàm lọc dữ liệu rỗng (chỉ lấy dòng nào có link)
const getCleanAttachments = () => {
  return recapForm.value.attachments.filter(item => item.url && item.url.trim() !== '');
};

// Watch Auto-fill Link Record
watch(
  () => store.currentSchedule,
  (newSchedule) => {
    if (newSchedule?.recording_url && !inputRecordUrl.value) {
      inputRecordUrl.value = newSchedule.recording_url;
    }
  },
  { immediate: true, deep: true }
);

// --- XỬ LÝ PASTE TỪ EXCEL ---
const handlePaste = (event: ClipboardEvent) => {
  const clipboardData = event.clipboardData;
  if (!clipboardData) return;
  const pastedText = clipboardData.getData('text');

  if (!pastedText) return;

  event.preventDefault();

  // Tách dòng/dấu phẩy
  const items = pastedText.split(/[\n,;]+/)
    .map(item => item.trim())
    .filter(item => item.length > 0);

  const validItems = items; 

  if (validItems.length > 0) {
    const newSet = new Set([...ccEmails.value, ...validItems]);
    ccEmails.value = Array.from(newSet);
    ElMessage.success(`Đã thêm ${validItems.length} dòng từ Excel.`);
  } else {
    ElMessage.warning('Không tìm thấy dữ liệu hợp lệ.');
  }
};

// --- ACTIONS ---
const saveRecord = async () => {
  if(!inputRecordUrl.value) return;
  await store.saveRecordingLink(props.scheduleId, props.type, inputRecordUrl.value);
  if (store.currentSchedule) store.currentSchedule.recording_url = inputRecordUrl.value;
};

const saveDraft = async () => {
  const cleanData = {
    ...recapForm.value,
    attachments: getCleanAttachments() // Lọc rỗng
  };
  await store.saveDraftRecap(props.scheduleId, props.type, cleanData);
};

const handlePublish = async () => {
  const isCustomLink = (store.currentSchedule as any)?.is_custom_meeting_link;
  const hasRecord = !!store.currentSchedule?.recording_url;
  
  if (isCustomLink && !hasRecord) {
     try {
       await ElMessageBox.confirm(
         'Chưa có Link Record (Link ngoài). Gửi luôn?', 'Cảnh báo', { confirmButtonText: 'Vẫn gửi', type: 'warning' }
       );
     } catch { return; }
  } else if (!hasRecord) {
     try {
        await ElMessageBox.confirm('Chưa có Link Record (Bot). Gửi luôn?', 'Xác nhận', { confirmButtonText: 'Gửi' });
     } catch { return; }
  } else {
     try {
        await ElMessageBox.confirm('Xác nhận gửi email?', 'Xác nhận', { confirmButtonText: 'Gửi ngay', type: 'info' });
     } catch { return; }
  }

  const newHistory = [...new Set([...historyEmails.value, ...ccEmails.value])].slice(0, 5);
  localStorage.setItem('cc_email_history', JSON.stringify(newHistory));

  const payload = {
    title: recapForm.value.title,
    content_html: recapForm.value.content_html,
    cc_emails: ccEmails.value,
    attachments: getCleanAttachments() // Gửi list object {name, url}
  };
    
  await store.publishRecap(props.scheduleId, props.type, payload);
};

const formatDate = (date: string) => dayjs(date).format('HH:mm DD/MM/YYYY');
</script>