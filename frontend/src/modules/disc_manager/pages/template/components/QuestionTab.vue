<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  Delete, 
  Plus, 
  Upload, 
  Check, 
  DocumentAdd,
  Download
} from '@element-plus/icons-vue';
import * as XLSX from 'xlsx'; // [THÊM MỚI] Import thư viện xử lý Excel
import { useDiscStore } from '../../../stores/disc.store';
import DiscService, { type Question, type QuestionOption } from '../../../services/disc.service';

const discStore = useDiscStore();
const questions = ref<Question[]>([]);
const loading = ref(false);
const importLoading = ref(false);
const fileInput = ref<HTMLInputElement | null>(null); // Ref để trigger input file

const templateId = computed(() => discStore.currentTemplate?.id);

// 1. Fetch Danh sách câu hỏi
const fetchQuestions = async () => {
  if (!templateId.value) return;
  
  loading.value = true;
  try {
    const res = await DiscService.getQuestions(templateId.value);
    if (res.code === 1000) {
      questions.value = res.result;
    }
  } catch (e) {
    console.error(e);
  } finally {
    loading.value = false;
  }
};

watch(templateId, (newId) => {
  if (newId) fetchQuestions();
}, { immediate: true });

// 2. Thêm câu hỏi mới (Local State)
// Trong file QuestionsTab.vue

const addNewQuestion = () => {
  questions.value.push({
    id: null as any,
    
    // [SỬA LỖI QUAN TRỌNG]
    // Sinh mã ngay tại đây để đảm bảo biến 'code' luôn tồn tại và có giá trị
    code: `Q_${Date.now()}_${questions.value.length + 1}`, 
    
    content: '',
    orderIndex: questions.value.length + 1,
    isRequired: true,
    options: [
      { id: null as any, content: '', discFactor: 'D', weight: 1 },
      { id: null as any, content: '', discFactor: 'I', weight: 1 },
      { id: null as any, content: '', discFactor: 'S', weight: 1 },
      { id: null as any, content: '', discFactor: 'C', weight: 1 },
    ]
  });
  
  // Scroll xuống dưới cùng
  setTimeout(() => {
    window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' });
  }, 100);
};

// 3. Xử lý Thêm/Xóa Option (Local State)
const addOption = (q: Question) => {
  q.options.push({
    id: null as any,
    content: '',
    discFactor: 'D',
    weight: 1
  });
};

const removeOption = (q: Question, optIdx: number) => {
  q.options.splice(optIdx, 1);
};

// 4. LƯU CÂU HỎI (Create hoặc Update)
// Trong QuestionsTab.vue
const handleSaveQuestion = async (q: Question, index: number) => {
  if (!templateId.value) return;
  if (!q.content.trim()) {
    ElMessage.warning(`Câu hỏi ${index + 1} chưa có nội dung!`);
    return;
  }

  // [FIX LỖI 400] Tự động sinh mã câu hỏi nếu chưa có
  // Format: Q_TIMESTAMP_INDEX (Ví dụ: Q_17277123_1)
  if (!q.code) {
    q.code = `Q_${Date.now()}_${index + 1}`;
  }

  try {
    // Nếu chưa có ID thật -> Gọi API Tạo mới
    if (!q.id || q.id < 0) {
      // Backend sẽ nhận được q.code vừa sinh -> Hết lỗi NotBlank
      const res = await DiscService.createQuestion(templateId.value, q);
      if (res.code === 1000) {
        ElMessage.success('Thêm câu hỏi thành công');
        // Cập nhật lại data từ server trả về (có ID thật)
        questions.value[index] = res.result; 
      }
    } else {
      // Nếu đã có ID -> Gọi API Cập nhật
      const res = await DiscService.updateQuestion( q.id, q);
      if (res.code === 1000) {
        ElMessage.success('Cập nhật thành công');
      }
    }
  } catch (e: any) {
    // Log lỗi chi tiết ra để dễ debug
    console.error(e);
    const msg = e.response?.data?.message || 'Có lỗi xảy ra khi lưu';
    ElMessage.error(msg);
  }
};

// 5. XÓA CÂU HỎI
const handleDeleteQuestion = (q: Question, index: number) => {
  ElMessageBox.confirm(
    'Bạn có chắc chắn muốn xóa câu hỏi này không?',
    'Cảnh báo',
    { type: 'warning' }
  ).then(async () => {
    // Nếu là câu hỏi mới chưa lưu (chưa có ID) -> Xóa local luôn
    if (!q.id) {
      questions.value.splice(index, 1);
      return;
    }

    // Nếu đã có ID -> Gọi API Xóa
    try {
      if (!templateId.value) return;
      await DiscService.deleteQuestion(templateId.value, q.id);
      ElMessage.success('Đã xóa câu hỏi');
      questions.value.splice(index, 1); // Xóa khỏi list UI
    } catch (e) {
      ElMessage.error('Xóa thất bại');
    }
  });
};

// 6. IMPORT EXCEL
const triggerImport = () => {
  fileInput.value?.click();
};

const handleFileChange = async (event: Event) => {
  const target = event.target as HTMLInputElement;
  const file = target.files?.[0];
  
  if (!file || !templateId.value) return;

  importLoading.value = true;
  try {
    const res = await DiscService.importQuestions(templateId.value, file);
    if (res.code === 1000) {
      ElMessage.success('Import dữ liệu thành công!');
      fetchQuestions(); // Reload lại danh sách
    }
  } catch (e) {
    ElMessage.error('Lỗi khi import file Excel');
  } finally {
    importLoading.value = false;
    if (fileInput.value) fileInput.value.value = ''; // Reset input
  }
};

// [THÊM MỚI] 7. TẢI FILE MẪU EXCEL
const downloadTemplate = () => {
  // Định nghĩa header và dữ liệu mẫu dựa trên file bạn upload
  const headers = ['Code', 'Content', 'Opt D', 'Opt I', 'Opt S', 'Opt C'];
  const sampleData = [
    {
      'Code': 'Q-001',
      'Content': 'Khi đối mặt với thử thách, bạn thường:',
      'Opt D': 'Quyết đoán và hành động ngay',
      'Opt I': 'Thảo luận và tìm kiếm sự ủng hộ',
      'Opt S': 'Kiên nhẫn và chờ đợi thời cơ',
      'Opt C': 'Phân tích kỹ lưỡng các rủi ro'
    }
  ];
  // Tạo Sheet từ JSON
  const ws = XLSX.utils.json_to_sheet(sampleData, { header: headers });

  // Thiết lập độ rộng cột cho dễ nhìn
  const wscols = [
    {wch: 15}, // Code
    {wch: 50}, // Content
    {wch: 30}, // Opt D
    {wch: 30}, // Opt I
    {wch: 30}, // Opt S
    {wch: 30}  // Opt C
  ];
  ws['!cols'] = wscols;

  // Tạo Workbook và thêm Sheet vào
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, "Mau_Cau_Hoi");

  // Xuất file
  XLSX.writeFile(wb, "Mau_Import_Cau_Hoi_DISC.xlsx");
};
</script>

<template>
  <div class="py-4" v-loading="loading">
    <div class="flex justify-between items-center mb-6 bg-white p-4 rounded-lg shadow-sm border border-gray-100">
       <div>
         <h3 class="font-bold text-gray-700">Danh sách câu hỏi ({{ questions.length }})</h3>
         <p class="text-xs text-gray-400">Quản lý nội dung bài test trắc nghiệm</p>
       </div>
       <div class="flex gap-2">
         <input 
           ref="fileInput"
           type="file" 
           accept=".xlsx, .xls" 
           class="hidden" 
           @change="handleFileChange"
         />

         <el-button 
            type="info" 
            plain 
            :icon="Download" 
            @click="downloadTemplate"
         >
           Tải file mẫu
        </el-button>
         
         <el-button 
            type="success" 
            plain 
            :icon="Upload" 
            :loading="importLoading"
            @click="triggerImport"
         >
           Import Excel
         </el-button>
         
         <el-button type="primary" :icon="DocumentAdd" @click="addNewQuestion">
           Thêm câu hỏi mới
         </el-button>
       </div>
    </div>

    <el-empty v-if="questions.length === 0" description="Chưa có câu hỏi nào. Hãy thêm mới hoặc Import Excel." />

    <div v-for="(q, qIdx) in questions" :key="qIdx" class="ui-card mb-6 border border-gray-200 shadow-sm hover:shadow-md transition-shadow">
      
      <div class="flex justify-between items-center mb-4 pb-2 border-b border-gray-100">
        <span class="font-bold text-lg text-primary">
          <span class="bg-blue-100 text-blue-800 text-xs font-semibold mr-2 px-2.5 py-0.5 rounded">#{{ qIdx + 1 }}</span>
          Câu hỏi
        </span>
        
        <div class="flex gap-2">
           <el-button 
             type="primary" 
             size="small" 
             :icon="Check" 
             @click="handleSaveQuestion(q, qIdx)"
           >
             {{ q.id ? 'Lưu cập nhật' : 'Lưu mới' }}
           </el-button>

           <el-button 
             type="danger" 
             plain 
             size="small" 
             :icon="Delete" 
             @click="handleDeleteQuestion(q, qIdx)"
           >
             Xóa
           </el-button>
        </div>
      </div>

      <div class="mb-4">
        <label class="text-sm font-medium text-gray-700 mb-1 block">Nội dung câu hỏi</label>
        <el-input 
            v-model="q.content" 
            type="textarea"
            :rows="2"
            placeholder="Nhập nội dung câu hỏi..." 
        />
      </div>

      <div class="pl-4 border-l-4 border-gray-100 bg-gray-50 p-3 rounded-r-md">
        <label class="text-xs font-bold text-gray-500 uppercase mb-2 block">Các phương án trả lời</label>
        
        <div v-for="(opt, optIdx) in q.options" :key="optIdx" class="flex items-center gap-2 mb-2">
           <el-input 
              v-model="opt.content" 
              placeholder="Nội dung đáp án" 
              class="flex-1"
           />
           
           <el-select v-model="opt.discFactor" placeholder="Nhóm" style="width: 110px">
             <el-option label="D - Dẫn dắt" value="D" />
             <el-option label="I - Ảnh hưởng" value="I" />
             <el-option label="S - Kiên định" value="S" />
             <el-option label="C - Tuân thủ" value="C" />
           </el-select>

           <el-input-number 
              v-model="opt.weight" 
              :min="1" :max="10" 
              style="width: 100px" 
              controls-position="right"
           />

           <el-button 
              type="danger" 
              link 
              :icon="Delete" 
              @click="removeOption(q, optIdx)" 
           />
        </div>
        
        <el-button 
            link 
            type="primary" 
            size="small" 
            :icon="Plus" 
            class="mt-2 ml-1"
            @click="addOption(q)"
        >
          Thêm phương án
        </el-button>
      </div>
    </div>
    
    <div v-if="questions.length > 0" class="flex justify-center mt-4 pb-8">
      <el-button round size="large" @click="addNewQuestion">
         <el-icon class="mr-1"><Plus /></el-icon> Thêm câu hỏi tiếp theo
      </el-button>
    </div>

  </div>
</template>

<style scoped>
.text-primary {
  color: var(--color-primary);
}
</style>