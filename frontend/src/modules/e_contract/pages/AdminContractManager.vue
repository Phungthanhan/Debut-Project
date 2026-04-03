<template>
  <div class="p-4 md:p-8 bg-gray-50 min-h-screen">
    <div class="mb-8">
      <h1 class="text-3xl font-black text-gray-900 tracking-tight">Quản lý Hợp Đồng Điện Tử</h1>
      <p class="text-gray-500 mt-2 text-sm">Upload mẫu PDF, cấu hình tọa độ và Phát hành yêu cầu ký kết.</p>
    </div>

    <div class="grid grid-cols-1 xl:grid-cols-2 gap-8">
      
      <div class="bg-white p-6 rounded-2xl border border-gray-200 shadow-sm flex flex-col">
        <div class="flex items-center gap-2 mb-6 border-b pb-3">
          <div class="w-8 h-8 rounded-full bg-blue-100 text-blue-600 flex items-center justify-center font-bold">1</div>
          <h2 class="text-xl font-bold text-gray-900">Upload & Cấu hình Mẫu</h2>
        </div>
        
        <el-form :model="templateForm" label-position="top">
          <div class="grid grid-cols-2 gap-4">
            <el-form-item label="Mã Hợp Đồng (Code)">
              <el-input v-model="templateForm.code" placeholder="VD: AFFILIATE_V1" />
            </el-form-item>
            <el-form-item label="Tên Hiển Thị">
              <el-input v-model="templateForm.name" placeholder="VD: Hợp đồng CTV 2026" />
            </el-form-item>
          </div>

          <el-form-item label="File PDF gốc (Trắng)">
            <input 
              type="file" 
              @change="handleFileChange" 
              accept="application/pdf" 
              class="w-full text-sm text-gray-500 file:mr-4 file:py-2 file:px-4 file:rounded-full file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-blue-700 hover:file:bg-blue-100 transition-colors" 
            />
          </el-form-item>

          <div class="mt-4 mb-6 bg-gray-50 p-4 rounded-xl border border-gray-200">
            <div class="flex items-center justify-between mb-4 bg-white p-2 rounded shadow-sm border border-gray-200">
              <div class="flex items-center gap-2">
                <span class="text-sm font-bold text-gray-700">Đang lật trang:</span>
                <el-input-number v-model="viewPage" :min="1" :max="maxPages" size="small" />
                <span class="text-xs text-gray-500 font-bold ml-1">/ {{ maxPages }}</span>
              </div>
              <el-button type="primary" size="small" @click="addSignatureBox" plain>
                <el-icon class="mr-1"><Plus /></el-icon> Thêm điểm ký
              </el-button>
            </div>
            
            <div 
              ref="paperRef"
              class="relative bg-white border border-gray-300 mx-auto shadow-sm overflow-hidden rounded" 
              style="width: 300px; height: 424px;"
            >
              <iframe 
                :key="viewPage"
                v-if="pdfPreviewUrl" 
                :src="`${pdfPreviewUrl}#page=${viewPage}&toolbar=0&navpanes=0&scrollbar=0&view=Fit`" 
                class="absolute inset-0 w-full h-full opacity-70 pointer-events-none" 
              ></iframe>
              <div v-else class="absolute inset-0 flex flex-col items-center justify-center text-gray-300 px-4 select-none pointer-events-none">
                <el-icon class="text-5xl mb-2"><Document /></el-icon>
                <span class="font-bold text-lg text-center">CHỌN FILE ĐỂ XEM TRƯỚC</span>
              </div>

              <div
                v-for="box in signatureBoxes.filter(b => b.page === viewPage)" :key="box.id"
                class="absolute border-2 border-blue-600 bg-blue-200 bg-opacity-70 flex flex-col items-center justify-center text-xs font-bold text-blue-900 shadow-lg select-none z-10 transition-colors group hover:bg-opacity-90"
                :style="{ left: box.x + 'px', top: box.y + 'px', width: box.w + 'px', height: box.h + 'px' }"
                @mousedown.stop="startDrag($event, box)"
                title="Kéo thả để di chuyển"
              >
                <el-icon @click.stop="removeBox(box.id)" class="absolute top-1 right-1 text-red-600 cursor-pointer hover:scale-125 transition-transform"><Close /></el-icon>
                <div class="pointer-events-none flex flex-col items-center">
                  <el-icon class="text-lg mb-1"><EditPen /></el-icon>
                  VÙNG KÝ TÊN
                </div>
                <div 
                  class="absolute bottom-0 right-0 w-4 h-4 bg-blue-600 cursor-se-resize rounded-tl-md"
                  @mousedown.stop="startResize($event, box)"
                ></div>
              </div>
            </div>
          </div>

          <el-button type="primary" class="w-full h-12 font-bold text-base rounded-xl shadow-md shadow-blue-200" :loading="isUploading" @click="uploadTemplate">
            LƯU MẪU HỢP ĐỒNG LÊN HỆ THỐNG
          </el-button>
        </el-form>
      </div>

      <div class="bg-white p-6 rounded-2xl border border-gray-200 shadow-sm flex flex-col h-full">
        <div class="flex items-center gap-2 mb-6 border-b pb-3">
          <div class="w-8 h-8 rounded-full bg-green-100 text-green-600 flex items-center justify-center font-bold">2</div>
          <h2 class="text-xl font-bold text-gray-900">Phát Hành Hợp Đồng</h2>
        </div>

        <el-form :model="bulkForm" label-position="top" class="flex-1 flex flex-col">
          <el-form-item label="Chọn Mẫu Hợp Đồng cần gửi (Có thể chọn nhiều)">
            <el-input v-model="searchQuery" placeholder="🔍 Tìm theo mã hoặc tên hợp đồng..." class="mb-3" clearable />
            
            <div class="grid grid-cols-2 gap-3 max-h-[250px] overflow-y-auto pr-2 custom-scrollbar w-full">
              <div 
                v-for="tpl in filteredTemplates" :key="tpl.code"
                @click="toggleTemplateSelection(tpl.code)"
                class="cursor-pointer relative p-3 rounded-xl border-2 transition-all duration-200 flex flex-col justify-center h-20"
                :class="selectedTemplateCodes.includes(tpl.code) ? 'border-blue-500 bg-blue-50 shadow-sm' : 'border-gray-200 hover:border-blue-300 hover:bg-gray-50'"
              >
                <div class="font-bold text-gray-800 text-sm truncate pr-6" :title="tpl.name">{{ tpl.name }}</div>
                <div class="text-xs text-gray-500 mt-1 font-mono">{{ tpl.code }}</div>
                <div v-if="selectedTemplateCodes.includes(tpl.code)" class="absolute top-2 right-2 text-blue-500">
                  <el-icon class="text-lg"><CircleCheckFilled /></el-icon>
                </div>
              </div>
              <div v-if="filteredTemplates.length === 0" class="col-span-2 text-center text-gray-400 py-4 text-sm">
                Không tìm thấy mẫu hợp đồng nào.
              </div>
            </div>
          </el-form-item>
          
          <el-form-item label="Danh sách Email người nhận" class="flex-1 mt-4">
            <el-input v-model="emailsText" type="textarea" :rows="5" placeholder="nguyenvana@gmail.com, lethi_b@yahoo.com..." />
          </el-form-item>
          
          <el-button type="success" class="w-full h-14 font-bold text-base rounded-xl shadow-md mt-auto transition-all hover:-translate-y-0.5" :loading="isAssigning" @click="bulkAssignContract">
            <el-icon class="mr-2 text-xl"><Promotion /></el-icon> 
            PHÁT HÀNH {{ selectedTemplateCodes.length > 0 ? selectedTemplateCodes.length + ' MẪU' : '' }}
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted, onUnmounted } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import { Promotion, EditPen, Document, CircleCheckFilled, Close, Plus } from '@element-plus/icons-vue';
import { EContractService } from '../services/e_contract.service';

const paperRef = ref<HTMLElement | null>(null);
const viewPage = ref(1);

// BÍ QUYẾT 1: Lấy MaxPages thông qua thư viện PDF.js CDN
const maxPages = ref(1);
const loadPdfJs = (): Promise<any> => {
  return new Promise((resolve) => {
    if ((window as any).pdfjsLib) return resolve((window as any).pdfjsLib);
    const script = document.createElement('script');
    script.src = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js';
    script.onload = () => {
      (window as any).pdfjsLib.GlobalWorkerOptions.workerSrc = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js';
      resolve((window as any).pdfjsLib);
    };
    document.head.appendChild(script);
  });
};

// BÍ QUYẾT 2: Quản lý Multi-Signature
const signatureBoxes = ref<any[]>([ { id: Date.now(), page: 1, x: 75, y: 300, w: 150, h: 60 } ]);

const addSignatureBox = () => {
  signatureBoxes.value.push({ id: Date.now(), page: viewPage.value, x: 75, y: 100, w: 150, h: 60 });
};
const removeBox = (id: number) => {
  signatureBoxes.value = signatureBoxes.value.filter(b => b.id !== id);
};

// --- DRAG & DROP LOGIC ---
const activeBox = ref<any>(null);
const isDragging = ref(false);
const dragOffset = { x: 0, y: 0 };

const startDrag = (e: MouseEvent, box: any) => {
  activeBox.value = box; isDragging.value = true;
  dragOffset.x = e.clientX - box.x; dragOffset.y = e.clientY - box.y;
  document.addEventListener('mousemove', onDrag); document.addEventListener('mouseup', stopDrag);
};
const onDrag = (e: MouseEvent) => {
  if (!isDragging.value || !activeBox.value) return;
  let newX = e.clientX - dragOffset.x; let newY = e.clientY - dragOffset.y;
  if (newX < 0) newX = 0; if (newY < 0) newY = 0;
  if (newX + activeBox.value.w > 300) newX = 300 - activeBox.value.w;
  if (newY + activeBox.value.h > 424) newY = 424 - activeBox.value.h;
  activeBox.value.x = newX; activeBox.value.y = newY;
};
const stopDrag = () => {
  isDragging.value = false; activeBox.value = null;
  document.removeEventListener('mousemove', onDrag); document.removeEventListener('mouseup', stopDrag);
};

// --- RESIZE LOGIC ---
const isResizing = ref(false);
const resizeStart = { x: 0, y: 0, w: 0, h: 0 };
const startResize = (e: MouseEvent, box: any) => {
  activeBox.value = box; isResizing.value = true;
  resizeStart.x = e.clientX; resizeStart.y = e.clientY;
  resizeStart.w = box.w; resizeStart.h = box.h;
  document.addEventListener('mousemove', onResize); document.addEventListener('mouseup', stopResize);
};
const onResize = (e: MouseEvent) => {
  if (!isResizing.value || !activeBox.value) return;
  let newW = resizeStart.w + (e.clientX - resizeStart.x);
  let newH = resizeStart.h + (e.clientY - resizeStart.y);
  if (newW < 50) newW = 50; if (newH < 30) newH = 30;
  if (activeBox.value.x + newW > 300) newW = 300 - activeBox.value.x;
  if (activeBox.value.y + newH > 424) newH = 424 - activeBox.value.y;
  activeBox.value.w = newW; activeBox.value.h = newH;
};
const stopResize = () => {
  isResizing.value = false; activeBox.value = null;
  document.removeEventListener('mousemove', onResize); document.removeEventListener('mouseup', stopResize);
};
onUnmounted(() => { stopDrag(); stopResize(); });

const generatedJsonConfig = computed(() => {
  const scaleX = 595 / 300; const scaleY = 842 / 424;
  const signatures = signatureBoxes.value.map(box => ({
    page: box.page,
    x: Math.round(box.x * scaleX),
    y: Math.round(842 - ((box.y + box.h) * scaleY)), 
    width: Math.round(box.w * scaleX),
    height: Math.round(box.h * scaleY)
  }));

  const firstSig = signatures[0] || { page: 1, x: 0, y: 0, width: 0, height: 0 };
  
  return JSON.stringify({
    totalPages: maxPages.value, // CHỐT CHẶN TRANG GỬI VỀ DATABASE
    signatures: signatures, // MẢNG NHIỀU CHỮ KÝ
    texts: [
      { field: "fullName", page: firstSig.page, x: firstSig.x, y: firstSig.y + firstSig.height + 40, fontSize: 12 },
      { field: "cccd", page: firstSig.page, x: firstSig.x, y: firstSig.y + firstSig.height + 20, fontSize: 12 }
    ]
  });
});

// --- LOGIC UPLOAD CÓ PDF.JS ---
const isUploading = ref(false);
const selectedFile = ref<File | null>(null);
const pdfPreviewUrl = ref<string>('');
const templateForm = reactive({ code: '', name: '' });

const handleFileChange = async (e: Event) => {
  const target = e.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;

  selectedFile.value = file;
  pdfPreviewUrl.value = URL.createObjectURL(file);
  viewPage.value = 1;
  signatureBoxes.value = [{ id: Date.now(), page: 1, x: 75, y: 300, w: 150, h: 60 }];

  try {
    const pdfjs = await loadPdfJs();
    const arrayBuffer = await file.arrayBuffer();
    const pdfDoc = await pdfjs.getDocument(arrayBuffer).promise;
    maxPages.value = pdfDoc.numPages; // Đếm số trang chính xác 100%
  } catch (error) {
    maxPages.value = 50; 
  }
};

const uploadTemplate = async () => {
  if (!selectedFile.value || !templateForm.code) return ElMessage.warning('Vui lòng điền mã và chọn file!');
  if (signatureBoxes.value.length === 0) return ElMessage.warning('Vui lòng tạo ít nhất 1 chỗ ký!');
  isUploading.value = true;
  try {
    const formData = new FormData();
    formData.append('data', JSON.stringify({ code: templateForm.code, name: templateForm.name, mappingConfig: generatedJsonConfig.value }));
    formData.append('file', selectedFile.value);
    await EContractService.createTemplate(formData);
    ElMessage.success('Tạo Mẫu Hợp Đồng thành công!');
    fetchTemplates(); 
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Lỗi hệ thống!');
  } finally {
    isUploading.value = false;
  }
};

// --- LOGIC GỬI MULTI TEMPLATES ---
const availableTemplates = ref<any[]>([]);
const searchQuery = ref('');
const selectedTemplateCodes = ref<string[]>([]);
const isAssigning = ref(false);
const emailsText = ref('');
const bulkForm = reactive({});

const filteredTemplates = computed(() => {
  if (!searchQuery.value) return availableTemplates.value;
  const lowerQuery = searchQuery.value.toLowerCase();
  return availableTemplates.value.filter(t => t.name.toLowerCase().includes(lowerQuery) || t.code.toLowerCase().includes(lowerQuery));
});

const toggleTemplateSelection = (code: string) => {
  const index = selectedTemplateCodes.value.indexOf(code);
  if (index > -1) selectedTemplateCodes.value.splice(index, 1);
  else selectedTemplateCodes.value.push(code);
};

const fetchTemplates = async () => {
  try {
    const res = await EContractService.getTemplates();
    const data = (res as any).data || res;
    availableTemplates.value = data.result || [];
  } catch (error) {}
};

onMounted(() => fetchTemplates());

const bulkAssignContract = async () => {
  if (selectedTemplateCodes.value.length === 0) return ElMessage.warning('Vui lòng chọn ít nhất 1 mẫu hợp đồng!');
  const emailArray = emailsText.value.split(',').map(e => e.trim()).filter(e => e.length > 0);
  if (emailArray.length === 0) return ElMessage.warning('Vui lòng nhập danh sách email!');

  isAssigning.value = true;
  try {
    const res = await EContractService.bulkAssign({ templateCodes: selectedTemplateCodes.value, emails: emailArray });
    const data = (res as any).data || res;
    const { successCount, skippedCount } = data.result;
    ElNotification({
      title: 'Phát Hành Thành Công',
      message: `Đã gửi: ${successCount} yêu cầu.\nBỏ qua/Trùng lặp: ${skippedCount}`,
      type: 'success'
    });
    selectedTemplateCodes.value = []; emailsText.value = '';
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Lỗi hệ thống');
  } finally {
    isAssigning.value = false;
  }
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 8px; }
</style>