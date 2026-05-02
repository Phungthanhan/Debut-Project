<template>
  <div class="bg-white p-6 rounded-2xl shadow-sm border border-gray-100">
    <div class="flex flex-col xl:flex-row gap-8">
      
      <div class="xl:w-1/3 flex flex-col gap-6">
        <div class="bg-slate-50 p-5 rounded-xl border border-slate-200">
          <label class="block text-sm font-bold text-gray-800 mb-2">1. Phôi Chứng Chỉ (PDF A4 Ngang)</label>
          <input type="file" accept="application/pdf" @change="handleFileUpload" class="text-sm w-full" />
        </div>

        <div class="bg-slate-50 p-5 rounded-xl border border-slate-200 overflow-y-auto max-h-[500px]">
          <label class="block text-sm font-bold text-gray-800 mb-4">2. Điều chỉnh vị trí & Font</label>
          
          <div v-for="(field, index) in fields" :key="index" class="mb-4 bg-white p-4 border border-gray-200 rounded-xl shadow-sm">
            <div class="flex justify-between items-center mb-3">
              <span class="font-bold text-sm text-blue-700">{{ getFieldLabel(field.type) }}</span>
              <el-icon class="cursor-pointer text-red-400 hover:text-red-600" @click="removeField(index)"><Delete /></el-icon>
            </div>
            
            <div class="space-y-3">
              <div class="flex items-center justify-between">
                <span class="text-xs text-gray-500 font-bold">Cỡ chữ:</span>
                <el-input-number v-model="field.fontSize" :min="8" :max="120" size="small" />
              </div>
              
              <!-- 🔥 THÊM MỚI: Cấu hình Độ rộng khung chữ để Backend biết đường căn giữa -->
              <div class="flex items-center justify-between">
                <span class="text-xs text-gray-500 font-bold" title="Rất quan trọng để căn giữa tên học viên">Độ rộng khung:</span>
                <el-input-number v-model="field.width" :min="100" :max="800" :step="10" size="small" />
              </div>

              <div class="flex flex-col">
                <span class="text-xs text-gray-500 font-bold mb-1">Font chữ:</span>
                <el-select v-model="field.fontName" size="small" placeholder="Chọn font từ server" class="w-full">
                  <el-option v-for="font in serverFonts" :key="font" :label="font" :value="font" />
                </el-select>
              </div>
            </div>
          </div>

          <el-dropdown trigger="click" @command="addField" class="w-full mt-2">
            <el-button type="primary" plain class="w-full border-dashed font-bold">+ THÊM TRƯỜNG MỚI</el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="STUDENT_NAME">Tên Học Viên</el-dropdown-item>
                <el-dropdown-item command="COURSE_NAME">Tên Khóa Học</el-dropdown-item>
                <el-dropdown-item command="CERT_CODE">Mã Chứng Chỉ</el-dropdown-item>
                <el-dropdown-item command="ISSUED_AT">Ngày Cấp</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>

        <el-button type="primary" size="large" @click="saveConfig" :loading="isSaving" class="w-full font-black shadow-lg rounded-xl">
          LƯU CẤU HÌNH PDF
        </el-button>
      </div>

      <div class="xl:w-2/3 bg-gray-200 p-6 rounded-xl flex justify-center items-center overflow-auto shadow-inner min-h-[650px]">
        <div ref="canvasRef" class="relative bg-white shadow-2xl" style="width: 842px; height: 595px; flex-shrink: 0;">
          
          <iframe v-if="pdfPreviewUrl" :src="`${pdfPreviewUrl}#toolbar=0&navpanes=0&scrollbar=0&view=Fit`" class="absolute inset-0 w-full h-full pointer-events-none opacity-80"></iframe>
          <div v-else class="absolute inset-0 flex flex-col items-center justify-center text-gray-300 border-2 border-dashed border-gray-300 m-4 rounded-xl">
            <el-icon class="text-6xl mb-2"><Document /></el-icon>
            <span class="text-xl font-bold tracking-widest uppercase">Kéo thả phôi PDF vào đây</span>
          </div>

          <!-- 🔥 ĐÃ SỬA CSS: Áp dụng width, căn giữa text trong hộp để Admin dễ hình dung -->
         <div
            v-for="(field, index) in fields" :key="index"
            class="absolute border border-dashed border-blue-500 bg-blue-100/40 cursor-move flex items-center justify-center select-none hover:bg-blue-200/60 transition-colors"
            :style="{ 
              left: field.x + 'px', 
              bottom: field.y + 'px', 
              width: (field.width || 400) + 'px', 
              fontSize: field.fontSize + 'px',
              
              /* 🔥 ĐÃ SỬA: Ép chặt hộp vào chữ, loại bỏ mọi sai số padding */
              padding: '0px', 
              lineHeight: 1, 
              
              textAlign: 'center' 
            }"
            @mousedown.stop="startDrag($event, field)"
          >
            <!-- Thêm thẻ w-full và truncate để chữ không tràn ra ngoài hộp -->
            <span class="font-bold text-slate-800 leading-none whitespace-nowrap w-full truncate px-2 text-center" style="text-shadow: 1px 1px 2px white;">
              {{ getMockText(field.type) }}
            </span>
          </div>
        </div>
      </div>
      
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue';
import { Delete, Document } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import { CertificationService } from '../services/certification.service';
import { useLmsAdminStore } from '@/modules/lms_admin/stores/lms-admin.store'; 

const lmsStore = useLmsAdminStore();

const props = defineProps<{ courseId: number }>();
const canvasRef = ref<HTMLElement | null>(null);
const isSaving = ref(false);
const pdfFile = ref<File | null>(null);
const pdfPreviewUrl = ref('');
const serverFonts = ref<string[]>([]);

// Mock Data để bạn nhìn thấy chữ thật khi căn chỉnh
const getMockText = (type: string) => {
  const mocks: Record<string, string> = {
    STUDENT_NAME: 'TỐNG AN KHANG (tongankhang0407@gmail.com)',
    COURSE_NAME: 'VĂN HÓA DOANH NGHIỆP GOALIN 2026',
    CERT_CODE: 'CERT-D9EA982C',
    ISSUED_AT: '02/04/2026'
  };
  return mocks[type] || type;
};

const fields = ref<any[]>([]);

const handleFileUpload = (e: any) => {
  const file = e.target.files?.[0];
  if (file) {
    pdfFile.value = file;
    pdfPreviewUrl.value = URL.createObjectURL(file);
  }
};

// 🔥 ĐÃ SỬA: Thêm mặc định trường width = 400px khi tạo mới
const addField = (type: string) => {
  fields.value.push({ type, x: 100, y: 100, width: 400, fontSize: 20, fontName: 'arial.ttf' });
};

const removeField = (index: number) => fields.value.splice(index, 1);

const getFieldLabel = (type: string) => {
  const map: any = { STUDENT_NAME: 'Học viên', COURSE_NAME: 'Khóa học', CERT_CODE: 'Mã Cert', ISSUED_AT: 'Ngày cấp' };
  return map[type] || type;
};

// --- DRAG LOGIC ---
const isDragging = ref(false);
const activeField = ref<any>(null);
const dragOffset = { x: 0, y: 0 };

const startDrag = (e: MouseEvent, field: any) => {
  activeField.value = field;
  isDragging.value = true;
  const rect = (e.currentTarget as HTMLElement).getBoundingClientRect();
  dragOffset.x = e.clientX - rect.left;
  dragOffset.y = e.clientY - rect.top;
  document.addEventListener('mousemove', onDrag);
  document.addEventListener('mouseup', stopDrag);
};

const onDrag = (e: MouseEvent) => {
  if (!isDragging.value || !activeField.value || !canvasRef.value) return;
  const canvasRect = canvasRef.value.getBoundingClientRect();
  
  // 🔥 ĐÃ SỬA: Lấy đúng chiều cao của font chữ làm chuẩn thay vì elHeight bị dính border
  const exactHeight = activeField.value.fontSize;

  activeField.value.x = Math.max(0, Math.min(e.clientX - canvasRect.left - dragOffset.x, 842 - 100));
  activeField.value.y = Math.max(0, Math.min(canvasRect.bottom - e.clientY - exactHeight + dragOffset.y, 595 - 20));
};

const stopDrag = () => {
  isDragging.value = false;
  document.removeEventListener('mousemove', onDrag);
  document.removeEventListener('mouseup', stopDrag);
};

const loadFonts = async () => {
  try {
    const res = await CertificationService.getAvailableFonts();
    serverFonts.value = res.result || ['arial.ttf'];
  } catch (e) {
    serverFonts.value = ['arial.ttf'];
  }
};

const saveConfig = async () => {
  if (!props.courseId) return ElMessage.error("Thiếu ID khóa học");
  isSaving.value = true;
  
  try {
    const formData = new FormData();
    formData.append('configJson', JSON.stringify(fields.value));
    
    if (pdfFile.value) {
      formData.append('file', pdfFile.value);
    }
    
    await CertificationService.saveConfig(props.courseId, formData);
    ElMessage.success("Đã lưu cấu hình và upload Phôi thành công!");
    
  } catch (e: any) {
    console.error("🚨 LỖI API LƯU CHỨNG CHỈ:", e);
    ElMessage.error(e.response?.data?.message || "Có lỗi xảy ra từ Server (Xem F12)");
  } finally {
    isSaving.value = false;
  }
};

// --- TẢI LẠI DỮ LIỆU CŨ TỪ DATABASE ---
const loadExistingConfig = async () => {
  if (!lmsStore.courses || lmsStore.courses.length === 0) {
    await lmsStore.fetchCourses();
  }

  const course: any = lmsStore.courses.find((c: any) => c.id === props.courseId);

  if (course) {
    const configStr = course.certificateConfig || course.certificate_config;
    if (configStr) {
      try {
        const parsedFields = JSON.parse(configStr);
        // 🔥 ĐÃ SỬA: Đảm bảo các cấu hình cũ (chưa có width) sẽ được gắn mặc định để không bị lỗi UI
        fields.value = parsedFields.map((f: any) => ({
          ...f,
          width: f.width || 400
        }));
      } catch (error) {
        console.error("Lỗi khi đọc JSON cấu hình:", error);
      }
    }

    const templateUrl = course.certificateTemplateUrl || course.certificate_template_url;
    if (templateUrl) {
      pdfPreviewUrl.value = templateUrl;
    }
  }
};

onMounted(() => {
  loadFonts();
  loadExistingConfig();
});
onUnmounted(stopDrag);
</script>