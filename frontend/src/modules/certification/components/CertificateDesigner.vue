<template>
  <div class="min-h-full bg-gradient-to-br from-slate-50 to-blue-50/30 p-6">

    <!-- Header -->
    <div class="mb-6 flex items-center gap-3">
      <div class="w-10 h-10 rounded-xl bg-blue-600 flex items-center justify-center shadow-md shadow-blue-200">
        <el-icon class="text-white text-lg"><Document /></el-icon>
      </div>
      <div>
        <h2 class="text-lg font-bold text-gray-900 leading-tight">Cấu hình Chứng Chỉ</h2>
        <p class="text-xs text-gray-400 mt-0.5">Kéo thả các trường lên phôi PDF để định vị tọa độ</p>
      </div>
    </div>

    <div class="flex flex-col xl:flex-row gap-6">

      <!-- ===== LEFT PANEL ===== -->
      <div class="xl:w-[340px] flex-shrink-0 flex flex-col gap-4">

        <!-- Upload Phôi -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden">
          <div class="px-4 pt-4 pb-3 border-b border-gray-50 flex items-center justify-between">
            <div class="flex items-center gap-2">
              <span class="w-5 h-5 rounded-full bg-blue-100 text-blue-600 text-xs font-bold flex items-center justify-center">1</span>
              <span class="text-sm font-semibold text-gray-700">Phôi Chứng Chỉ</span>
            </div>
            <!-- 🌟 MỚI: Cho phép chọn hướng chứng chỉ để map đúng tọa độ Backend -->
            <el-select v-model="orientation" size="small" class="w-28">
              <el-option label="A4 Ngang" value="LANDSCAPE" />
              <el-option label="A4 Dọc" value="PORTRAIT" />
            </el-select>
          </div>
          <div class="p-4">
            <label
              class="flex flex-col items-center justify-center gap-2 w-full h-24 border-2 border-dashed border-blue-200 rounded-xl cursor-pointer bg-blue-50/50 hover:bg-blue-50 hover:border-blue-400 transition-all group"
            >
              <el-icon class="text-2xl text-blue-300 group-hover:text-blue-500 transition-colors"><Upload /></el-icon>
              <span class="text-xs font-medium text-blue-400 group-hover:text-blue-600 transition-colors">Nhấn để chọn file PDF</span>
              <input type="file" accept="application/pdf" @change="handleFileUpload" class="hidden" />
            </label>
            <p v-if="pdfFile" class="mt-2 text-xs text-green-600 font-medium flex items-center gap-1">
              <el-icon class="text-green-500"><CircleCheck /></el-icon>
              {{ pdfFile.name }}
            </p>
          </div>
        </div>

        <!-- Điều chỉnh Fields -->
        <div class="bg-white rounded-2xl border border-gray-100 shadow-sm overflow-hidden flex flex-col">
          <div class="px-4 pt-4 pb-3 border-b border-gray-50 flex items-center gap-2">
            <span class="w-5 h-5 rounded-full bg-indigo-100 text-indigo-600 text-xs font-bold flex items-center justify-center">2</span>
            <span class="text-sm font-semibold text-gray-700">Trường Dữ Liệu</span>
            <span class="ml-auto text-xs text-gray-400 bg-gray-50 px-2 py-0.5 rounded-full">{{ fields.length }} trường</span>
          </div>

          <div class="overflow-y-auto max-h-[420px] p-3 flex flex-col gap-2">

            <!-- Empty state -->
            <div v-if="fields.length === 0" class="py-8 flex flex-col items-center gap-2 text-gray-300">
              <el-icon class="text-4xl"><SetUp /></el-icon>
              <span class="text-xs">Chưa có trường nào. Thêm trường bên dưới.</span>
            </div>

            <!-- Field Cards -->
            <div
              v-for="(field, index) in fields"
              :key="index"
              class="bg-gray-50 border border-gray-100 rounded-xl p-3 hover:border-blue-200 hover:bg-blue-50/30 transition-all group"
            >
              <!-- Card header -->
              <div class="flex items-center justify-between mb-3">
                <div class="flex items-center gap-2">
                  <span
                    class="px-2 py-0.5 rounded-lg text-xs font-bold"
                    :class="{
                      'bg-blue-100 text-blue-700': field.type === 'STUDENT_NAME',
                      'bg-purple-100 text-purple-700': field.type === 'COURSE_NAME',
                      'bg-amber-100 text-amber-700': field.type === 'CERT_CODE',
                      'bg-green-100 text-green-700': field.type === 'ISSUED_AT',
                    }"
                  >
                    {{ getFieldLabel(field.type) }}
                  </span>
                </div>
                <button
                  @click="removeField(index)"
                  class="w-6 h-6 rounded-lg flex items-center justify-center text-gray-300 hover:text-red-500 hover:bg-red-50 transition-all opacity-0 group-hover:opacity-100"
                >
                  <el-icon class="text-sm"><Delete /></el-icon>
                </button>
              </div>

              <!-- Controls -->
              <div class="grid grid-cols-2 gap-2 mb-2">
                <div class="flex flex-col gap-1">
                  <span class="text-[10px] font-semibold text-gray-400 uppercase tracking-wide">Cỡ chữ</span>
                  <el-input-number
                    v-model="field.fontSize"
                    :min="8"
                    :max="120"
                    size="small"
                    class="w-full"
                    controls-position="right"
                  />
                </div>
                <div class="flex flex-col gap-1">
                  <span class="text-[10px] font-semibold text-gray-400 uppercase tracking-wide" title="Rất quan trọng để căn giữa tên học viên">Độ rộng</span>
                  <el-input-number
                    v-model="field.width"
                    :min="100"
                    :max="800"
                    :step="10"
                    size="small"
                    class="w-full"
                    controls-position="right"
                  />
                </div>
              </div>

              <div class="flex flex-col gap-1">
                <span class="text-[10px] font-semibold text-gray-400 uppercase tracking-wide">Font chữ</span>
                <el-select v-model="field.fontName" size="small" placeholder="Chọn font" class="w-full">
                  <el-option v-for="font in serverFonts" :key="font" :label="font" :value="font" />
                </el-select>
              </div>
            </div>
          </div>

          <!-- Add Field Button -->
          <div class="p-3 border-t border-gray-50">
            <el-dropdown trigger="click" @command="addField" class="w-full">
              <button class="w-full flex items-center justify-center gap-2 py-2.5 px-4 rounded-xl border-2 border-dashed border-gray-200 text-sm font-semibold text-gray-500 hover:border-blue-400 hover:text-blue-600 hover:bg-blue-50/50 transition-all">
                <el-icon><Plus /></el-icon>
                Thêm trường mới
              </button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="STUDENT_NAME">
                    <span class="flex items-center gap-2">
                      <span class="w-2 h-2 rounded-full bg-blue-500"></span> Tên Học Viên
                    </span>
                  </el-dropdown-item>
                  <el-dropdown-item command="COURSE_NAME">
                    <span class="flex items-center gap-2">
                      <span class="w-2 h-2 rounded-full bg-purple-500"></span> Tên Khóa Học
                    </span>
                  </el-dropdown-item>
                  <el-dropdown-item command="CERT_CODE">
                    <span class="flex items-center gap-2">
                      <span class="w-2 h-2 rounded-full bg-amber-500"></span> Mã Chứng Chỉ
                    </span>
                  </el-dropdown-item>
                  <el-dropdown-item command="ISSUED_AT">
                    <span class="flex items-center gap-2">
                      <span class="w-2 h-2 rounded-full bg-green-500"></span> Ngày Cấp
                    </span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>

        <!-- Save Button -->
        <button
          @click="saveConfig"
          :disabled="isSaving"
          class="w-full flex items-center justify-center gap-2.5 py-3.5 px-6 rounded-2xl font-bold text-sm text-white shadow-lg shadow-blue-200 transition-all
            bg-gradient-to-r from-blue-600 to-indigo-600
            hover:from-blue-700 hover:to-indigo-700
            hover:shadow-xl hover:shadow-blue-300
            active:scale-[0.98]
            disabled:opacity-60 disabled:cursor-not-allowed disabled:shadow-none"
        >
          <el-icon v-if="!isSaving" class="text-base"><Check /></el-icon>
          <el-icon v-else class="text-base animate-spin"><Loading /></el-icon>
          <span>{{ isSaving ? 'Đang lưu...' : 'Lưu Cấu Hình PDF' }}</span>
        </button>

      </div>

      <!-- ===== RIGHT PANEL — Canvas ===== -->
      <div class="flex-1 flex flex-col gap-3 min-w-0">
        <!-- Canvas area -->
        <div class="bg-gradient-to-br from-slate-300 to-slate-400 rounded-2xl p-5 flex justify-center items-center overflow-auto shadow-inner min-h-[650px]">
          <!-- 🌟 MỚI: Gắn động kích thước chiều rộng, chiều cao dựa trên lựa chọn -->
          <div
            ref="canvasRef"
            class="relative bg-white shadow-2xl rounded-sm transition-all duration-300 mx-auto"
            :style="{ width: canvasWidth + 'px', height: canvasHeight + 'px', flexShrink: 0 }"
          >
            <iframe
              v-if="pdfPreviewUrl"
              :src="`${pdfPreviewUrl}#toolbar=0&navpanes=0&scrollbar=0&view=Fit`"
              class="absolute inset-0 w-full h-full pointer-events-none opacity-80"
            />

            <!-- Empty placeholder -->
            <div
              v-else
              class="absolute inset-0 flex flex-col items-center justify-center gap-3"
            >
              <div class="w-20 h-20 rounded-2xl bg-gray-100 flex items-center justify-center">
                <el-icon class="text-4xl text-gray-300"><Document /></el-icon>
              </div>
              <div class="text-center">
                <p class="text-sm font-semibold text-gray-300 tracking-wider uppercase">Chưa có phôi PDF</p>
                <p class="text-xs text-gray-200 mt-1">Tải lên file PDF bên trái để xem trước</p>
              </div>
            </div>

            <!-- Draggable field overlays -->
            <div
              v-for="(field, index) in fields"
              :key="index"
              class="absolute cursor-move select-none flex items-center justify-center group"
              :style="{
                left: field.x + 'px',
                bottom: field.y + 'px',
                width: (field.width || 400) + 'px',
                fontSize: field.fontSize + 'px',
                padding: '0px',
                lineHeight: 1,
                textAlign: 'center'
              }"
              @mousedown.stop="startDrag($event, field)"
            >
              <!-- Field box -->
              <div
                class="absolute inset-0 rounded border-2 border-dashed transition-all"
                :class="{
                  'border-blue-400 bg-blue-100/30 group-hover:bg-blue-200/40': field.type === 'STUDENT_NAME',
                  'border-purple-400 bg-purple-100/30 group-hover:bg-purple-200/40': field.type === 'COURSE_NAME',
                  'border-amber-400 bg-amber-100/30 group-hover:bg-amber-200/40': field.type === 'CERT_CODE',
                  'border-green-400 bg-green-100/30 group-hover:bg-green-200/40': field.type === 'ISSUED_AT',
                }"
              />
              <!-- Label badge -->
              <span
                class="absolute -top-5 left-0 text-[9px] font-bold px-1.5 py-0.5 rounded opacity-0 group-hover:opacity-100 transition-opacity whitespace-nowrap"
                :class="{
                  'bg-blue-500 text-white': field.type === 'STUDENT_NAME',
                  'bg-purple-500 text-white': field.type === 'COURSE_NAME',
                  'bg-amber-500 text-white': field.type === 'CERT_CODE',
                  'bg-green-500 text-white': field.type === 'ISSUED_AT',
                }"
              >
                {{ getFieldLabel(field.type) }}
              </span>
              <!-- Text content -->
              <span
                class="relative font-bold text-slate-800 leading-none whitespace-nowrap w-full truncate px-2 text-center"
                style="text-shadow: 0 1px 3px rgba(255,255,255,0.9), 0 0 8px rgba(255,255,255,0.6);"
              >
                {{ getMockText(field.type) }}
              </span>
            </div>
          </div>
        </div>

      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { Delete, Document, Plus, Check, Loading, Upload, CircleCheck, SetUp } from '@element-plus/icons-vue';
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

// 🌟 MỚI: Biến lưu trữ hướng của giấy (Ngang hay Dọc)
const orientation = ref('LANDSCAPE');

// Kích thước chuẩn A4 theo hệ đơn vị Điểm (Point) của PDF
const canvasWidth = computed(() => orientation.value === 'LANDSCAPE' ? 842 : 595);
const canvasHeight = computed(() => orientation.value === 'LANDSCAPE' ? 595 : 842);

// Mock Data chuẩn theo format mẫu của bạn
const getMockText = (type: string) => {
  const mocks: Record<string, string> = {
    STUDENT_NAME: 'NGUYỄN VĂN A',
    COURSE_NAME: 'TÊN KHÓA HỌC CHUẨN',
    CERT_CODE: 'CERT-2026-GOALIN',
    ISSUED_AT: 'Ngày 03 tháng 05 năm 2026'
  };
  return mocks[type] || type;
};

const fields = ref<any[]>([]);

const handleFileUpload = (e: any) => {
  const file = e.target.files?.[0];
  
  if (!file) return;

  // Validate đuôi file
  if (file.type !== 'application/pdf') {
    ElMessage.error("Hệ thống chỉ chấp nhận phôi định dạng PDF!");
    e.target.value = null;
    return;
  }

  // Validate dung lượng (Max 5MB)
  const maxSizeInMB = 5;
  const fileSizeInMB = file.size / 1024 / 1024;
  
  if (fileSizeInMB > maxSizeInMB) {
    ElMessage.error(`Phôi chứng chỉ quá nặng. Kích thước tối đa cho phép là ${maxSizeInMB}MB để tối ưu tốc độ render.`);
    e.target.value = null;
    return;
  }

  pdfFile.value = file;
  pdfPreviewUrl.value = URL.createObjectURL(file);
};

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
  
  const exactHeight = activeField.value.fontSize;

  // 🌟 ĐÃ SỬA: Giới hạn kéo thả tự động thay đổi theo khung Ngang/Dọc hiện tại
  activeField.value.x = Math.max(0, Math.min(e.clientX - canvasRect.left - dragOffset.x, canvasWidth.value - 50));
  activeField.value.y = Math.max(0, Math.min(canvasRect.bottom - e.clientY - exactHeight + dragOffset.y, canvasHeight.value - exactHeight));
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
    // Chèn thêm thông tin về orientation nếu Backend cần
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