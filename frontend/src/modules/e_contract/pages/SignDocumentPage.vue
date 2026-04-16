<template>
  <div class="bg-[#f1f5f9] min-h-screen pb-12 flex flex-col font-sans">
    
    <header class="bg-white border-b border-gray-200 sticky top-0 z-40 shadow-sm">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
        <div class="flex items-center gap-4">
          <el-button circle @click="goBack" class="hover:bg-gray-100 transition-colors">
            <el-icon><Back /></el-icon>
          </el-button>
          <div>
            <h1 class="text-xl font-extrabold text-gray-900 tracking-tight">{{ currentDoc?.name || 'Ký Hợp Đồng' }}</h1>
            <p class="text-xs text-gray-500 font-medium">Mã tài liệu: {{ currentDoc?.code || 'Đang tải...' }}</p>
          </div>
        </div>
        
        <div class="flex items-center gap-2" v-if="store.pendingTemplates.length > 0">
          <span class="text-sm font-bold text-gray-600">Tiến độ:</span>
          <el-tag type="danger" effect="dark" class="font-bold rounded-full">
            {{ currentIndex + 1 }} / {{ store.pendingTemplates.length }} Hợp đồng
          </el-tag>
        </div>
      </div>
    </header>

    <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mt-8 flex-1 flex flex-col w-full">
      <div v-if="store.pendingTemplates.length === 0" class="py-20 text-center flex-1 bg-white rounded-2xl shadow-sm border border-gray-200">
        <el-icon class="text-6xl text-green-500 mb-4"><SuccessFilled /></el-icon>
        <h2 class="text-2xl font-bold text-gray-800">Hoàn Thành Tuyệt Vời!</h2>
        <p class="text-gray-500 mt-2">Bạn đã ký xong toàn bộ hợp đồng. Không còn khoản nợ pháp lý nào cả.</p>
        <el-button type="primary" class="mt-6" @click="goBack">Về Trang Chủ</el-button>
      </div>

      <div v-else class="flex flex-col lg:flex-row gap-8 items-start flex-1 w-full">
        
        <div class="w-full lg:w-3/5 bg-white rounded-2xl shadow-lg border border-gray-200 overflow-hidden flex flex-col h-[780px]">
          
          <div class="bg-blue-600 p-3 text-sm text-white font-semibold flex items-center justify-between z-30 shadow-md">
            <div class="flex items-center gap-2"><el-icon><Document /></el-icon> Bản Xem Trước Hợp Đồng</div>
            
            <div class="flex items-center gap-3">
              <div class="flex items-center gap-1 bg-blue-700 rounded-lg px-2 py-1 shadow-inner">
                <el-button size="small" circle plain @click="prevPage" :disabled="currentPage <= 1">
                  <el-icon><ArrowLeft /></el-icon>
                </el-button>
                
                <span class="text-xs px-2 font-bold w-[90px] text-center">Trang {{ currentPage }} / {{ maxPages }}</span>
                
                <el-button size="small" circle plain @click="nextPage" :disabled="currentPage >= maxPages">
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>

              <el-button 
                v-if="parsedCoordinates.length > 0 && !isSignatureOnCurrentPage" 
                size="small" type="warning" 
                class="font-bold shadow-md animate-bounce" 
                @click="jumpToSignature"
              >
                <el-icon class="mr-1"><Location /></el-icon> Tìm chỗ ký
              </el-button>
            </div>
          </div>
          
          <div class="relative w-full flex-1 bg-gray-200 flex items-center justify-center p-4 overflow-hidden">
            <div class="relative bg-white shadow-xl w-full max-w-[480px] aspect-[595/842] overflow-hidden" ref="pdfContainerRef">
              
              <template v-for="(coords, index) in parsedCoordinates" :key="index">
                <div 
                  v-if="currentPage === coords.page" 
                  class="absolute z-20 pointer-events-none flex items-center justify-center transition-all duration-300"
                  :class="currentSignatureUrl ? 'border-none' : 'border-[3px] border-dashed border-red-500 bg-red-100 bg-opacity-40 animate-pulse shadow-lg'"
                  :style="getPreviewStyle(coords)"
                >
                  <span v-if="!currentSignatureUrl" class="text-red-600 font-black text-sm lg:text-lg drop-shadow bg-white px-2 py-1 rounded-md bg-opacity-80">
                    KÝ VÀO ĐÂY
                  </span>
                  <img v-if="currentSignatureUrl" :src="currentSignatureUrl" class="w-full h-full object-contain mix-blend-multiply drop-shadow-sm" />
                </div>
              </template>

              <iframe 
                :key="currentPage"
                v-if="pdfBlobUrl" 
                :src="`${pdfBlobUrl}#page=${currentPage}&toolbar=0&navpanes=0&scrollbar=0&view=Fit`"
                scrolling="no"
                class="absolute inset-0 w-full h-full z-10 pointer-events-none" 
                frameborder="0">
              </iframe>
            </div>
          </div>
        </div>

        <div class="w-full lg:w-2/5 bg-white p-6 rounded-2xl shadow-lg border border-gray-200 lg:sticky lg:top-24 max-h-[780px] flex flex-col">
          <div class="flex-1 overflow-y-auto pr-2 custom-scrollbar">
            <h2 class="text-base font-bold text-gray-800 uppercase tracking-wide mb-4 border-b-2 border-gray-100 pb-2 flex items-center gap-2">
              <span class="bg-blue-100 text-blue-600 w-6 h-6 rounded-full flex items-center justify-center text-xs">1</span> 
              Khai báo thông tin
            </h2>
            <el-form :model="formData" label-position="top">
              <el-form-item label="Họ và tên đầy đủ (Viết hoa có dấu)">
                <el-input v-model="formData.fullName" placeholder="NGUYỄN VĂN A" size="large" class="font-medium" />
              </el-form-item>
              <el-form-item label="Số CMND / Căn cước công dân">
                <el-input v-model="formData.cccd" placeholder="Nhập 12 số CCCD" size="large" class="font-medium" />
              </el-form-item>
            </el-form>

            <h2 class="text-base font-bold text-gray-800 uppercase tracking-wide mt-6 mb-4 border-b-2 border-gray-100 pb-2 flex items-center gap-2">
              <span class="bg-blue-100 text-blue-600 w-6 h-6 rounded-full flex items-center justify-center text-xs">2</span> 
              Chữ ký điện tử
            </h2>
            <p class="text-xs text-gray-500 mb-3 leading-relaxed">Dùng chuột hoặc ngón tay để ký.</p>
            
            <SignaturePad ref="signaturePadRef" @endStroke="handleSignatureChange" />

            <div class="mt-6 p-4 bg-blue-50 rounded-xl border border-blue-100">
              <el-checkbox v-model="isAgreed" class="items-start">
                <span class="text-sm text-blue-900 leading-snug block mt-0.5 whitespace-normal font-medium">
                  Tôi cam kết thông tin là chính xác. Việc bấm "Hoàn tất" tương đương với việc ký tay trên bản cứng.
                </span>
              </el-checkbox>
            </div>
          </div>

          <div class="mt-4 pt-4 border-t border-gray-100">
            <el-button 
              type="primary" size="large" 
              class="w-full font-bold h-14 text-base rounded-xl shadow-lg shadow-blue-200 transition-all hover:-translate-y-0.5" 
              :disabled="!isAgreed" :loading="store.isSubmitting"
              @click="handleSubmit"
            >
              <el-icon class="mr-2 text-xl"><SuccessFilled /></el-icon> ĐỒNG Ý KÝ & HOÀN TẤT
            </el-button>
          </div>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Back, Document, SuccessFilled, ArrowLeft, ArrowRight, Location } from '@element-plus/icons-vue';
import { useEContractStore } from '../stores/e_contract.store';
import { EContractService } from '../services/e_contract.service';
import SignaturePad from '../components/SignaturePad.vue';

const router = useRouter();
const store = useEContractStore();

const signaturePadRef = ref<InstanceType<typeof SignaturePad> | null>(null);
const isAgreed = ref(false);
const pdfBlobUrl = ref('');
const pdfContainerRef = ref<HTMLElement | null>(null);

const formData = reactive({ fullName: '', cccd: '' });
const currentSignatureUrl = ref<string | null>(null);
const goBack = () => { router.push('/'); };

const currentIndex = ref(0);
const currentDoc = computed(() => store.pendingTemplates[currentIndex.value] || null);

// --- LOGIC PHÂN TÍCH JSON & ĐIỀU HƯỚNG TRANG ---
const parsedConfig = computed(() => {
  if (!currentDoc.value?.mappingConfig) return null;
  try { return JSON.parse(currentDoc.value.mappingConfig); } catch (error) { return null; }
});

const maxPages = computed(() => {
  if (!parsedConfig.value) return 1;
  return parsedConfig.value.totalPages || 1;
});

const parsedCoordinates = computed<any[]>(() => {
  if (!parsedConfig.value) return [];
  if (parsedConfig.value.signatures) return parsedConfig.value.signatures; 
  if (parsedConfig.value.signature) return [parsedConfig.value.signature]; 
  return [];
});

const isSignatureOnCurrentPage = computed(() => {
  return parsedCoordinates.value.some(coords => coords.page === currentPage.value);
});

const currentPage = ref(1);
const nextPage = () => { if (currentPage.value < maxPages.value) currentPage.value++; };
const prevPage = () => { if (currentPage.value > 1) currentPage.value--; };

const jumpToSignature = () => {
  if (parsedCoordinates.value.length > 0) {
    currentPage.value = parsedCoordinates.value[0].page;
  }
};

const getPreviewStyle = (coords: any) => {
  if (!pdfContainerRef.value) return { display: 'none' };
  const scale = pdfContainerRef.value.offsetWidth / 595; 
  return {
    left: `${coords.x * scale}px`, top: `${(842 - coords.y - coords.height) * scale}px`, 
    width: `${coords.width * scale}px`, height: `${coords.height * scale}px`,
  };
};

const handleSignatureChange = (dataUrl: string | null) => {
  currentSignatureUrl.value = dataUrl;
};

watch(currentDoc, async (newDoc) => {
  if (newDoc) {
    try {
      const blob = await EContractService.streamPdf(newDoc.code);
      pdfBlobUrl.value = URL.createObjectURL(blob);
      signaturePadRef.value?.clear();
      isAgreed.value = false;
      currentPage.value = 1; 
    } catch (error) {
      ElMessage.error(`Không tải được PDF của mẫu ${newDoc.code}`);
    }
  }
}, { immediate: true });

const handleSubmit = async () => {
  if (!formData.fullName || !formData.cccd) return ElMessage.warning('Vui lòng điền đầy đủ Họ tên và CCCD!');
  const base64Signature = signaturePadRef.value?.getSignatureData();
  if (!base64Signature) return ElMessage.warning('Bạn chưa vẽ chữ ký!');
  if (!currentDoc.value) {
    ElMessage.error('Không tìm thấy thông tin hợp đồng hiện tại!');
    return;
  }

  const success = await store.submitSignature(base64Signature, formData, currentDoc.value.code);
  
  if (success) {
    if (currentIndex.value < store.pendingTemplates.length - 1) {
      ElMessage.success('Đã lưu thành công! Đang chuyển sang hợp đồng tiếp theo...');
      currentIndex.value++; 
    } else {
      ElMessageBox.alert(
        'Tất cả hợp đồng đã được ký kết và lưu trữ an toàn. Cảm ơn bạn!', 
        'Hoàn Tất Toàn Bộ', 
        {
          confirmButtonText: 'Về Trang Chủ',
          type: 'success',
          center: true,
          callback: () => {
            store.pendingTemplates = [];
            router.push('/');
          },
        }
      );
    }
  }
};

onMounted(async () => {
  await store.checkPendingContracts();
});
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 8px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
</style>