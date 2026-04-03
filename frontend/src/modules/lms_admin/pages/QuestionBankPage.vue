<template>
  <div class="p-4 md:p-6 max-w-7xl mx-auto space-y-6">

    <div class="flex flex-col lg:flex-row justify-between items-start lg:items-center gap-6">
      <div class="flex items-center gap-5">
        <div
          class="w-16 h-16 rounded-2xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-lg shadow-indigo-500/30 shrink-0 transform transition-transform hover:scale-105">
          <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"
            xmlns="http://www.w3.org/2000/svg">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 002-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10">
            </path>
          </svg>
        </div>
        <div>
          <h1
            class="text-3xl md:text-4xl font-black text-transparent bg-clip-text bg-gradient-to-r from-slate-800 to-indigo-900 tracking-tight mb-1">
            Ngân hàng Câu hỏi
          </h1>
          <p class="text-slate-500 font-medium text-sm">Quản lý kho câu hỏi tập trung cho mọi bài kiểm tra</p>
        </div>
      </div>

      <div class="w-full lg:w-auto flex flex-wrap gap-3 justify-end">
        
        <el-button
          class="!rounded-xl !h-12 !px-6 !font-bold border-amber-200 text-amber-700 bg-amber-50 hover:bg-amber-100 transition-colors"
          @click="downloadTemplate">
          📋 Tải File Mẫu
        </el-button>

        <div class="relative overflow-hidden group">
          <el-button
            class="!rounded-xl !h-12 !px-6 !font-bold border-indigo-200 text-indigo-700 bg-indigo-50 hover:bg-indigo-100 transition-colors">
            📥 Nhập Excel
          </el-button>
          <input type="file" accept=".xlsx, .xls" class="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
            @change="handleImportExcel" />
        </div>

        <el-button
          class="!rounded-xl !h-12 !px-6 !font-bold border-emerald-200 text-emerald-700 bg-emerald-50 hover:bg-emerald-100 transition-colors"
          @click="handleExportExcel">
          📤 Xuất Excel
        </el-button>

        <el-button type="primary"
          class="!h-12 !px-8 !rounded-xl !text-base !font-bold !border-none !bg-gradient-to-r !from-indigo-600 !to-blue-600 shadow-lg shadow-indigo-500/40 hover:shadow-indigo-500/60 transition-all hover:-translate-y-1"
          @click="openDrawer">
          Thêm Câu Hỏi Mới
        </el-button>
      </div>
    </div>

    <div
      class="bg-white p-3 md:p-4 rounded-2xl shadow-sm border border-slate-200 flex flex-wrap items-center gap-3 relative transition-all duration-300"
      :class="{ 'ring-2 ring-red-100 bg-red-50/20': selectedIds.length > 0 }">

      <template v-if="selectedIds.length === 0">
        <el-input v-model="filterKeyword" placeholder="Tìm kiếm nội dung..." clearable
          class="w-full md:w-64 !rounded-lg" :prefix-icon="Search" @keyup.enter="fetchQuestions"
          @clear="fetchQuestions" />

        <el-select v-model="filterLevel" placeholder="Lọc độ khó" clearable class="w-full md:w-40"
          @change="fetchQuestions">
          <el-option label="🟢 Dễ (EASY)" value="EASY" />
          <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
          <el-option label="🔴 Khó (HARD)" value="HARD" />
        </el-select>

        <el-select v-model="filterCategoryId" placeholder="Lọc theo Chủ đề" clearable class="w-full md:w-48"
          @change="fetchQuestions">
          <el-option label="📁 Chưa phân loại" :value="-1" />
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>

        <div class="ml-auto w-full md:w-auto">
          <el-button class="w-full md:w-auto !rounded-lg !h-8" @click="showCategoryManager = true">
            Quản lý Danh mục
          </el-button>
        </div>
      </template>

      <template v-else>
        <div class="flex items-center gap-2 px-3 py-1 bg-red-100 text-red-600 rounded-lg font-bold text-sm">
          <span>Đã chọn {{ selectedIds.length }} câu hỏi</span>
        </div>
        <el-button type="danger" class="!rounded-lg !font-bold !h-9 shadow-md shadow-red-500/20"
          @click="handleBulkDelete">
          🗑️ Xóa tất cả các câu đã chọn
        </el-button>
        <el-button link type="info" @click="clearSelection" class="font-medium ml-2">Hủy chọn</el-button>
      </template>

    </div>

    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-1 overflow-hidden"
      v-loading="isLoading || isImporting">
      <el-table ref="questionTableRef" :data="questions" style="width: 100%" stripe
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" align="center" />

        <el-table-column type="index" label="STT" width="60" align="center" />

        <el-table-column prop="content" label="Nội dung câu hỏi" min-width="300">
          <template #default="scope">
            <span class="font-bold text-slate-700 line-clamp-2" :title="scope.row.content">{{ scope.row.content
              }}</span>
            <div class="text-xs mt-1.5 font-medium flex items-center gap-2 flex-wrap">
              <span v-if="scope.row.questionType === 'ESSAY' || scope.row.question_type === 'ESSAY'"
                class="text-purple-600 bg-purple-50 px-2.5 py-0.5 rounded-md border border-purple-100">
                📝 Câu hỏi tự luận
              </span>
              <span v-else class="text-slate-500 bg-slate-100 px-2.5 py-0.5 rounded-md border border-slate-200">
                ☑ Có {{ scope.row.options?.length || 0 }} đáp án
              </span>

              <span v-if="scope.row.explanation && scope.row.explanation.trim() !== ''"
                class="text-indigo-600 bg-indigo-50 px-2.5 py-0.5 rounded-md border border-indigo-100">
                💡 Có giải thích
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="level" label="Độ khó" width="120" align="center">
          <template #default="scope">
            <el-tag v-if="scope.row.level === 'EASY'" type="success" effect="light" round>Dễ</el-tag>
            <el-tag v-else-if="scope.row.level === 'MEDIUM'" type="warning" effect="light" round>Trung bình</el-tag>
            <el-tag v-else-if="scope.row.level === 'HARD'" type="danger" effect="light" round>Khó</el-tag>
            <el-tag v-else type="info" round>Chưa phân loại</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Chủ đề" width="150" align="center">
          <template #default="scope">
            <el-tag type="primary" effect="plain" round class="!border-indigo-200 !text-indigo-600 !bg-indigo-50">
              {{ getCategoryName(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="120" align="center">
          <template #default="scope">
            <el-button type="primary" link @click="openEditDrawer(scope.row)" class="!font-bold">Sửa</el-button>
            <el-button type="danger" link @click="handleDeleteQuestion(scope.row.id)" class="!font-bold">Xóa</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!isLoading && questions.length === 0" description="Kho câu hỏi đang trống" />
    </div>

    <el-dialog v-model="showCategoryManager" title="⚙️ Quản lý Danh mục Master" width="800px" destroy-on-close>
      <div class="space-y-4">
        <div class="bg-slate-50 p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
          <div class="flex gap-3">
            <div class="flex-1">
              <label class="block text-xs font-bold text-slate-500 mb-1 uppercase tracking-wider">Tên danh mục</label>
              <el-input v-model="newCatName" placeholder="Ví dụ: Marketing Online..." clearable />
            </div>
            <div class="flex items-end">
              <el-button type="success" class="!px-6 !rounded-lg" @click="handleAddCategory">Thêm mới</el-button>
            </div>
          </div>
          <div>
            <label class="block text-xs font-bold text-slate-500 mb-1 uppercase tracking-wider">Mô tả chi tiết</label>
            <el-input v-model="newCatDescription" type="textarea" :rows="3"
              placeholder="Nhập mô tả ngắn gọn (tối đa 200 ký tự, không ký tự đặc biệt)..." maxlength="200"
              show-word-limit />
          </div>
        </div>

        <el-table :data="categories" size="default" border max-height="450" class="rounded-lg overflow-hidden">
          <el-table-column prop="name" label="Tên danh mục" width="200" font-class="font-bold" />

          <el-table-column label="Mô tả" min-width="300">
            <template #default="scope">
              <div class="max-h-20 overflow-y-auto pr-2 text-slate-600 leading-relaxed custom-scrollbar">
                {{ scope.row.description || '---' }}
              </div>
            </template>
          </el-table-column>

          <el-table-column label="Thao tác" width="100" align="center">
            <template #default="scope">
              <el-button type="danger" link @click="handleDeleteCategory(scope.row.id)">Xóa</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <QuestionDrawer v-model:visible="showDrawer" :editing-id="editingId" :initial-data="editingData"
      :categories="categories" @refresh="fetchQuestions" />

  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search } from '@element-plus/icons-vue';
import { QuestionBankService, type QuestionBank } from '../services/question-bank.service';
import request from '@/shared/services/request';
import QuestionDrawer from '../components/QuestionDrawer.vue';

// State quản lý danh sách & lọc
const questions = ref<QuestionBank[]>([]);
const categories = ref<any[]>([]);
const isLoading = ref(false);
const isImporting = ref(false);
const filterKeyword = ref('');
const filterLevel = ref('');
const filterCategoryId = ref<number | null>(null);

// State Quản lý Danh mục
const showCategoryManager = ref(false);
const newCatName = ref('');
const newCatDescription = ref('');

// Drawer State
const showDrawer = ref(false);
const editingId = ref<number | null>(null);
const editingData = ref<any>(null);

// State cho Bulk Actions (Xóa hàng loạt)
const selectedIds = ref<number[]>([]);
const questionTableRef = ref<any>(null);

// --- API CATEGORY ---
const fetchCategories = async () => {
  try {
    const res: any = await request.get('/admin/lms/categories');
    if (res.code === 1000) categories.value = res.result;
  } catch (error) { }
};

const getCategoryName = (row: any) => {
  const id = row.categoryId || row.category_id;
  if (!id) return 'Chưa phân loại';
  const cat = categories.value.find((c: any) => c.id == id);
  return cat ? cat.name : 'Chưa phân loại';
};

const handleAddCategory = async () => {
  const name = newCatName.value.trim();
  const desc = newCatDescription.value.trim();

  if (!name || name.length < 2) { ElMessage.warning('Tên danh mục hợp lệ phải có ít nhất 2 ký tự!'); return; }

  if (desc.length > 200) { ElMessage.warning('Mô tả không được vượt quá 200 ký tự'); return; }
  const specialCharsRegex = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]+/;
  if (desc && specialCharsRegex.test(desc)) { ElMessage.warning('Mô tả không được chứa ký tự đặc biệt!'); return; }

  try {
    const res: any = await request.post('/admin/lms/categories', { name: name, description: desc });
    if (res.code === 1000) {
      ElMessage.success('Đã thêm danh mục thành công');
      newCatName.value = '';
      newCatDescription.value = '';
      await fetchCategories();
    }
  } catch (e) { ElMessage.error('Lỗi khi thêm danh mục'); }
};

const handleDeleteCategory = (id: number) => {
  ElMessageBox.confirm('Xóa danh mục này có thể ảnh hưởng đến các câu hỏi liên quan. Bạn chắc chứ?', 'Cảnh báo', { type: 'warning' })
    .then(async () => {
      await request.delete(`/admin/lms/categories/${id}`);
      await fetchCategories();
      ElMessage.success('Đã xóa danh mục');
    }).catch(() => { });
};

// --- API QUESTIONS ---
const fetchQuestions = async () => {
  isLoading.value = true;
  try {
    const params = new URLSearchParams();
    if (filterKeyword.value) params.append('keyword', filterKeyword.value);
    if (filterLevel.value) params.append('level', filterLevel.value);
    if (filterCategoryId.value) params.append('categoryId', String(filterCategoryId.value));
    const res: any = await QuestionBankService.getQuestions(params.toString() || '');
    questions.value = res.result || [];
  } catch (error) {
    ElMessage.error('Lỗi khi tải kho câu hỏi');
  } finally { isLoading.value = false; }
};

onMounted(() => {
  fetchCategories();
  fetchQuestions();
});

// --- Logic Mở Drawer ---
const openDrawer = () => { editingId.value = null; editingData.value = null; showDrawer.value = true; };
const openEditDrawer = (row: any) => { editingId.value = row.id; editingData.value = row; showDrawer.value = true; };

const handleDeleteQuestion = (id: number) => {
  ElMessageBox.confirm('Bạn chắc chắn muốn xóa câu hỏi này không?', 'Cảnh báo xóa', { type: 'warning', center: true })
    .then(async () => {
      await QuestionBankService.deleteQuestion(id);
      ElMessage.success('Đã xóa câu hỏi!');
      await fetchQuestions();
    }).catch(() => { });
};

// ==========================================
// 🌟 XỬ LÝ CHỌN HÀNG LOẠT VÀ EXCEL
// ==========================================
const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id);
};

const clearSelection = () => {
  if (questionTableRef.value) { questionTableRef.value.clearSelection(); }
};

const handleBulkDelete = () => {
  if (selectedIds.value.length === 0) return;
  ElMessageBox.confirm(`Bạn đang chuẩn bị XÓA VĨNH VIỄN ${selectedIds.value.length} câu hỏi. Thao tác này KHÔNG THỂ hoàn tác!`, 'Xóa dữ liệu hàng loạt', {
    confirmButtonText: 'Xóa tất cả', cancelButtonText: 'Hủy bỏ', type: 'error', center: true
  }).then(async () => {
    try {
      isLoading.value = true;
      await QuestionBankService.deleteQuestionsBulk(selectedIds.value);
      ElMessage.success(`Đã xóa thành công ${selectedIds.value.length} câu hỏi!`);
      clearSelection();
      await fetchQuestions();
    } catch (error) {
      ElMessage.error('Có lỗi xảy ra khi xóa dữ liệu!');
    } finally { isLoading.value = false; }
  }).catch(() => { });
};

// 🌟 Hàm Xuất Excel
const handleExportExcel = async () => {
  try {
    ElMessage.info('Đang chuẩn bị file Excel, vui lòng đợi...');

    const response: any = await QuestionBankService.exportExcel();

    const blob = new Blob([response], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
    const url = window.URL.createObjectURL(blob);

    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'Ngan_hang_Cau_hoi_GoalIn.xlsx');
    document.body.appendChild(link);
    link.click();

    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);

    ElMessage.success('Đã tải xuống file Excel thành công!');
  } catch (error) {
    console.error('Lỗi Export:', error);
    ElMessage.error('Có lỗi xảy ra khi xuất file Excel! Hãy kiểm tra lại phân quyền.');
  }
};

// 🌟 Hàm Nhập Excel
const handleImportExcel = async (event: any) => {
  const file = event.target.files[0];
  if (!file) return;

  if (!file.name.endsWith('.xlsx') && !file.name.endsWith('.xls')) {
    ElMessage.warning('Vui lòng chọn file định dạng Excel (.xlsx hoặc .xls)');
    event.target.value = '';
    return;
  }

  isImporting.value = true;
  try {
    ElMessage.info('Đang xử lý file Excel, vui lòng đợi...');
    await QuestionBankService.importExcel(file);
    ElMessage.success('Nhập dữ liệu từ Excel thành công!');
    await fetchQuestions();
  } catch (error: any) {
    console.error('Lỗi Import:', error);
    ElMessage.error(error.response?.data?.message || 'File Excel sai định dạng hoặc có lỗi xảy ra!');
  } finally {
    isImporting.value = false;
    event.target.value = '';
  }
};

const downloadTemplate = () => {
  // Tạo Header cho file mẫu (Dùng Tên chủ đề thay vì ID)
  const headers = [
    "ID (Bỏ trống)", "Chủ đề (Tên)", "Độ khó (EASY/MEDIUM/HARD)", "Loại (SINGLE_CHOICE/MULTIPLE_CHOICE/ESSAY)", 
    "Chế độ chấm (AUTO_PASS/MANUAL)", "Nội dung câu hỏi", "Giải thích/Đáp án mẫu", 
    "Đáp án 1", "Đúng/Sai (1/0)", "Đáp án 2", "Đ/S", "Đáp án 3", "Đ/S", "Đáp án 4", "Đ/S"
  ];
  
  const sampleRow = [
    "", "Sales (Bán hàng)", "EASY", "SINGLE_CHOICE", "AUTO", "Mục tiêu của Telesale là gì?", "Tạo cuộc hẹn", 
    "Chốt hẹn", "1", "Bán hàng", "0", "Cãi nhau", "0", "Im lặng", "0"
  ];

  // Chuyển mảng thành định dạng CSV đơn giản (ngăn cách bởi tab để dán vào Excel chuẩn nhất)
  const tsvContent = [headers, sampleRow].map(e => e.join("\t")).join("\n");
  const blob = new Blob(["\ufeff" + tsvContent], { type: 'text/csv;charset=utf-16;' }); // \ufeff để fix lỗi font tiếng Việt
  
  const link = document.createElement("a");
  link.href = URL.createObjectURL(blob);
  link.setAttribute("download", "Mau_Import_Cau_Hoi.xls");
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
};
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}

.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 10px;
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}
</style>