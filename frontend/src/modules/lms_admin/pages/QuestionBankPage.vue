<template>
  <div class="lms-admin-page min-h-screen bg-gradient-to-br from-slate-50 via-indigo-50/30 to-sky-50/50 px-4 py-6 sm:px-6 lg:px-8"><div class="mx-auto max-w-[1500px] space-y-7">
    <div class="overflow-hidden rounded-[28px] border border-white/70 bg-white/90 p-6 shadow-xl shadow-indigo-100/60 backdrop-blur lg:flex lg:items-center lg:justify-between lg:p-8">
      <div class="flex items-center gap-5">
        <div
          class="w-16 h-16 rounded-2xl bg-gradient-to-br from-indigo-500 to-purple-600 flex items-center justify-center shadow-lg shadow-indigo-500/30 shrink-0 transform transition-transform hover:scale-105">
          <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"
            xmlns="http://www.w3.org/2000/svg">h
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 002-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10">
            </path>
          </svg>
        </div>
        <div>
          <h1
            class="text-3xl md:text-4xl font-black text-transparent bg-clip-text bg-gradient-to-r from-slate-800 to-indigo-900 tracking-tight mb-1">
            Ngân hàng câu hỏi nội bộ
          </h1>
          <p class="text-slate-500 font-medium text-sm">Quản trị kho câu hỏi chuẩn hóa cho kiểm tra năng lực, onboarding và đào tạo định kỳ của nhân viên</p>
        </div>
      </div>

      <div class="w-full lg:w-auto flex flex-wrap gap-3 justify-end">
        
        <el-button
          class="!rounded-xl !h-12 !px-6 !font-bold border-amber-200 text-amber-700 bg-amber-50 hover:bg-amber-100 transition-colors"
          @click="downloadTemplate">
           Tải File Mẫu
        </el-button>

        <div class="relative overflow-hidden group">
          <el-button
            class="!rounded-xl !h-12 !px-6 !font-bold border-indigo-200 text-indigo-700 bg-indigo-50 hover:bg-indigo-100 transition-colors">
             Nhập Excel
          </el-button>
          <input type="file" accept=".xlsx, .xls" class="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
            @change="handleImportExcel" />
        </div>

        <el-button
          class="!rounded-xl !h-12 !px-6 !font-bold border-emerald-200 text-emerald-700 bg-emerald-50 hover:bg-emerald-100 transition-colors"
          @click="handleExportExcel">
           Xuất Excel
        </el-button>

        <el-button type="primary"
          class="!h-12 !px-8 !rounded-xl !text-base !font-bold !border-none !bg-gradient-to-r !from-indigo-600 !to-blue-600 shadow-lg shadow-indigo-500/40 hover:shadow-indigo-500/60 transition-all hover:-translate-y-1"
          @click="openDrawer">
          Thêm câu hỏi
        </el-button>
      </div>
    </div>

    <div class="rounded-[24px] border border-white/80 bg-white/95 p-5 shadow-lg shadow-slate-200/60 backdrop-blur transition-all duration-300" :class="{ 'ring-2 ring-red-100 bg-red-50/20': selectedIds.length > 0 }">
      
      <div class="mb-5 flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between border-b border-slate-100 pb-4">
        <div>
          <h2 class="text-base font-black text-slate-900">Bộ lọc tìm kiếm</h2>
          <p class="text-xs font-medium text-slate-500 mt-0.5">Lọc nhanh câu hỏi theo nội dung, độ khó và danh mục.</p>
        </div>
        <div class="rounded-2xl bg-indigo-50 border border-indigo-100 px-4 py-2 text-sm font-bold text-slate-600 shadow-sm">
          Hiện đang có: <span class="text-indigo-600 text-base">{{ totalItems }}</span> câu hỏi
        </div>
      </div>

      <div v-if="selectedIds.length === 0" class="flex flex-wrap items-center gap-3 w-full">
        
        <el-input v-model="filterKeyword" placeholder="Tìm kiếm nội dung..." clearable class="w-full md:flex-1 min-w-[200px] !rounded-lg" :prefix-icon="Search" @keyup.enter="handleFilterChange" @clear="handleFilterChange" />

        <el-select v-model="filterLevel" placeholder="Lọc độ khó" clearable class="w-full md:w-32" @change="handleFilterChange">
          <el-option label="Dễ" value="EASY" />
          <el-option label="Trung bình" value="MEDIUM" />
          <el-option label="Khó" value="HARD" />
        </el-select>

        <el-select v-model="filterQuestionType" placeholder="Loại câu hỏi" clearable class="w-full md:w-40" @change="handleFilterChange">
          <el-option label="1 Đáp án" value="SINGLE_CHOICE" />
          <el-option label="Nhiều đáp án" value="MULTIPLE_CHOICE" />
          <el-option label="Tự luận" value="ESSAY" />
        </el-select>

        <div class="flex items-center gap-2 w-full md:w-auto">
          <el-select v-model="filterCategoryId" placeholder="Chủ đề đào tạo" clearable class="w-full md:w-48" @change="handleFilterChange">
            <el-option label="Chưa phân loại" :value="-1" />
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
          <el-button class="!rounded-lg !h-11 shrink-0" @click="showCategoryManager = true" title="Quản lý Danh mục">⚙️ Danh mục</el-button>
        </div>

        <el-button 
          v-if="filterKeyword || filterLevel || filterQuestionType || filterCategoryId"
          type="info" plain class="!rounded-lg !h-11 !px-3 shrink-0" title="Xóa tất cả bộ lọc" 
          @click="resetFilters"
        >
          🔄
        </el-button>
      </div>

      <div v-else class="flex items-center gap-3 w-full bg-red-50 p-3 rounded-xl border border-red-100">
        <span class="text-sm font-bold text-red-600 ml-2">
          Đã chọn: {{ selectedIds.length }} câu hỏi
        </span>
        <div class="ml-auto flex gap-2">
          <el-button @click="clearSelection" class="!rounded-lg">Hủy</el-button>
          <el-button type="danger" class="!rounded-lg !font-bold" @click="handleBulkDelete">
             Xóa hàng loạt
          </el-button>
        </div>
      </div>
    </div>

    <div class="overflow-hidden rounded-[28px] border border-white/80 bg-white/90 p-3 shadow-xl shadow-slate-200/60" v-loading="isLoading || isImporting">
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
                 Câu hỏi tự luận
              </span>
              <span v-else class="text-slate-500 bg-slate-100 px-2.5 py-0.5 rounded-md border border-slate-200">
                 Có {{ scope.row.options?.length || 0 }} đáp án
              </span>

              <span v-if="scope.row.explanation && scope.row.explanation.trim() !== ''"
                class="text-indigo-600 bg-indigo-50 px-2.5 py-0.5 rounded-md border border-indigo-100">
                 Có giải thích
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
      <el-empty v-if="!isLoading && questions.length === 0" description="Kho câu hỏi nội bộ đang trống" />
      <div v-if="questions.length > 0" class="flex justify-end p-4 border-t border-slate-100 mt-2 bg-white">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalItems"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <el-dialog v-model="showCategoryManager" title=" Quản lý danh mục câu hỏi" width="800px" destroy-on-close>
      <div class="space-y-4">
        <div class="bg-slate-50 p-5 rounded-xl border border-slate-200 shadow-sm space-y-4">
          <div class="flex gap-3">
            <div class="flex-1">
              <label class="block text-xs font-bold text-slate-500 mb-1 uppercase tracking-wider">Tên danh mục</label>
              <el-input v-model="newCatName" placeholder="Ví dụ: Marketing Online..." clearable />
            </div>
            <div class="flex items-end gap-2">
              <el-button v-if="!editingCatId" type="success" class="!px-6 !rounded-lg" @click="handleAddCategory">Thêm mới</el-button>
              <template v-else>
                <el-button type="primary" class="!px-4 !rounded-lg" @click="handleUpdateCategory">Lưu</el-button>
                <el-button type="info" plain class="!px-4 !rounded-lg" @click="cancelEditCategory">Hủy</el-button>
              </template>
            </div>
          </div>
          <div>
            <label class="block text-xs font-bold text-slate-500 mb-1 uppercase tracking-wider">Mô tả chi tiết</label>
            <el-input v-model="newCatDescription" type="textarea" :rows="3" placeholder="Nhập mô tả ngắn gọn..." maxlength="200" show-word-limit />
          </div>
        </div>

        <el-table :data="categories" size="default" border max-height="450" class="rounded-lg overflow-hidden">
          <el-table-column prop="name" label="Tên danh mục" width="200" font-class="font-bold" />
          <el-table-column label="Mô tả" min-width="300">
            <template #default="scope">
              <div class="max-h-20 overflow-y-auto pr-2 text-slate-600 leading-relaxed custom-scrollbar">{{ scope.row.description || '---' }}</div>
            </template>
          </el-table-column>
          <el-table-column label="Thao tác" width="120" align="center">
            <template #default="scope">
              <el-button type="primary" link @click="startEditCategory(scope.row)">Sửa</el-button>
              <el-button type="danger" link @click="handleDeleteCategory(scope.row.id)">Xóa</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <QuestionDrawer v-model:visible="showDrawer" :editing-id="editingId" :initial-data="editingData"
      :categories="categories" @refresh="fetchQuestions" />

  </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Search } from '@element-plus/icons-vue';
import { QuestionBankService, type QuestionBank } from '../services/question-bank.service';
import request from '@/shared/services/request';
import QuestionDrawer from '../components/QuestionDrawer.vue';
import * as XLSX from 'xlsx';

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
const currentPage = ref(1);
const pageSize = ref(10);
const totalItems = ref(0);
const editingCatId = ref<number | null>(null);

// Drawer State
const showDrawer = ref(false);
const editingId = ref<number | null>(null);
const editingData = ref<any>(null);

// State cho Bulk Actions (Xóa hàng loạt)
const selectedIds = ref<number[]>([]);
const questionTableRef = ref<any>(null);
const filterQuestionType = ref('');
const isSavingCategory = ref(false);

const validateCategoryForm = (name: string, desc: string) => {
  if (!name || name.length < 2 || name.length > 100) {
    ElMessage.warning('Tên danh mục phải từ 2 đến 100 ký tự!');
    return false;
  }
  const specialCharsForName = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?`~]+/;
  if (specialCharsForName.test(name)) {
    ElMessage.warning('Tên danh mục KHÔNG được chứa ký tự đặc biệt!');
    return false;
  }

  const isDuplicate = categories.value.some(c => 
    c.name.trim().toLowerCase() === name.toLowerCase() && 
    c.id !== editingCatId.value 
  );
  
  if (isDuplicate) {
    ElMessage.warning('Tên danh mục này đã tồn tại trong hệ thống!');
    return false;
  }

  if (desc && desc.length > 200) {
    ElMessage.warning('Mô tả không được vượt quá 200 ký tự!');
    return false;
  }
  
  const strictRegex = /[<>{}\[\]\\|^~`]+/; 
  if (desc && strictRegex.test(desc)) {
    ElMessage.warning('Mô tả không được chứa ký tự ngoặc nhọn hoặc ký tự nguy hiểm!');
    return false;
  }
  
  return true;
};

const resetFilters = () => {
  filterKeyword.value = '';
  filterLevel.value = '';
  filterQuestionType.value = '';
  filterCategoryId.value = null;
  currentPage.value = 1;
  fetchQuestions();
};

// --- API CATEGORY ---
const fetchCategories = async () => {
  try {
    const res: any = await request.get('/admin/lms/categories');
    if (res.code === 1000) categories.value = res.result;
  } catch (error) { }
};

const startEditCategory = (row: any) => {
  editingCatId.value = row.id;
  newCatName.value = row.name;
  newCatDescription.value = row.description || '';
};

//  MỚI: Hủy sửa
const cancelEditCategory = () => {
  editingCatId.value = null;
  newCatName.value = '';
  newCatDescription.value = '';
};

//  MỚI: Lưu cập nhật danh mục
const handleUpdateCategory = async () => {
 const name = newCatName.value.trim();
  const desc = newCatDescription.value.trim();

  if (!validateCategoryForm(name, desc)) return;

  try {
    isSavingCategory.value = true;
    await request.put(`/admin/lms/categories/${editingCatId.value!}`, { 
      name, 
      description: desc 
    });
    ElMessage.success('Đã cập nhật danh mục');
    cancelEditCategory();
    await fetchCategories();
  } catch (e) {
    ElMessage.error('Lỗi khi cập nhật danh mục');
  } finally {
    isSavingCategory.value = false;
  }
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
  if (!validateCategoryForm(name, desc)) return;
  try {
    isSavingCategory.value = true;
    const res: any = await request.post('/admin/lms/categories', { name, description: desc });
    if (res.code === 1000) {
      ElMessage.success('Đã thêm danh mục thành công');
      newCatName.value = '';
      newCatDescription.value = '';
      await fetchCategories();
    }
  } catch (e) { 
    ElMessage.error('Lỗi khi thêm danh mục'); 
  } finally {
    isSavingCategory.value = false;
  }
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
    if (filterQuestionType.value) params.append('questionType', filterQuestionType.value);
    if (filterCategoryId.value !== null) params.append('categoryId', String(filterCategoryId.value));
    
    params.append('page', String(currentPage.value - 1));
    params.append('size', String(pageSize.value));

    const res: any = await QuestionBankService.getQuestions(params.toString());
    
    if (res.result && res.result.content) {
      questions.value = res.result.content;
      totalItems.value = res.result.page ? res.result.page.totalElements : (res.result.totalElements || 0);
    } else {
      questions.value = res.result || [];
      totalItems.value = res.result?.length || 0;
    }
  } catch (error) {
    ElMessage.error('Lỗi khi tải kho câu hỏi');
  } finally { isLoading.value = false; }
};

const handleFilterChange = () => {
  currentPage.value = 1; // Reset về trang 1 khi đổi bộ lọc
  fetchQuestions();
};

const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchQuestions();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchQuestions();
};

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
//  XỬ LÝ CHỌN HÀNG LOẠT VÀ EXCEL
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

//  Hàm Xuất Excel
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
  const data = [
    [
      "ID (Bỏ trống)", "Chủ đề (Tên)", "Độ khó (EASY/MEDIUM/HARD)", 
      "Loại (SINGLE_CHOICE/MULTIPLE_CHOICE/ESSAY)", "Chế độ chấm (AUTO_PASS/MANUAL)", 
      "Nội dung câu hỏi", "Giải thích/Đáp án mẫu", 
      "Đáp án 1", "Đúng/Sai (1/0)", "Đáp án 2", "Đ/S", "Đáp án 3", "Đ/S", "Đáp án 4", "Đ/S"
    ],
    [
      "", "Sales", "EASY", "SINGLE_CHOICE", "AUTO_PASS", 
      "Mục tiêu của Telesale là gì?", "Tạo cuộc hẹn thành công", 
      "Chốt hẹn", 1, "Bán hàng", 0, "Cãi nhau", 0, "Im lặng", 0
    ]
  ];

  // 2. Tạo Workbook và Sheet bằng thư viện XLSX
  const ws = XLSX.utils.aoa_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, "Template_Import");

  // 3. Xuất file .xlsx
  XLSX.writeFile(wb, "Mau_Import_Cau_Hoi_GoalIn.xlsx");
  ElMessage.success("Đã tải file mẫu .xlsx!");
};
onMounted(() => {
  fetchCategories();
  fetchQuestions();
});
</script>
<style scoped>
.lms-admin-page {
  color: #0f172a;
}
.lms-field-label {
  margin-bottom: 8px;
  display: block;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: #64748b;
}
.lms-admin-page :deep(.el-input__wrapper),
.lms-admin-page :deep(.el-select__wrapper),
.lms-admin-page :deep(.el-input-number .el-input__wrapper),
.lms-admin-page :deep(.el-textarea__inner),
.custom-dialog :deep(.el-input__wrapper),
.custom-dialog :deep(.el-select__wrapper),
.custom-quiz-dialog :deep(.el-input__wrapper),
.custom-quiz-dialog :deep(.el-select__wrapper) {
  min-height: 44px;
  border-radius: 14px;
  box-shadow: 0 0 0 1px #e2e8f0 inset;
}
.lms-admin-page :deep(.el-input__wrapper:hover),
.lms-admin-page :deep(.el-select__wrapper:hover),
.lms-admin-page :deep(.el-textarea__inner:hover) {
  box-shadow: 0 0 0 1px #a5b4fc inset;
}
.lms-admin-page :deep(.el-table__inner-wrapper::before) {
  display: none;
}
.lms-admin-page :deep(.el-table__header th) {
  background: #f8fafc !important;
  color: #64748b;
  font-weight: 800;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}
.lms-admin-page :deep(.el-table__row:hover > td) {
  background: #f8fafc !important;
}
.custom-dialog :deep(.el-dialog),
.custom-quiz-dialog :deep(.el-dialog) {
  overflow: hidden;
  border-radius: 28px;
}
.custom-dialog :deep(.el-dialog__header),
.custom-quiz-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 22px 28px;
  border-bottom: 1px solid #e2e8f0;
  background: linear-gradient(135deg, #ffffff 0%, #eef2ff 100%);
}
.custom-dialog :deep(.el-dialog__title),
.custom-quiz-dialog :deep(.el-dialog__title) {
  font-weight: 900;
  color: #0f172a;
}
.lesson-drawer :deep(.el-drawer__header),
.path-drawer :deep(.el-drawer__header) {
  margin-bottom: 0;
  padding: 22px 24px;
  border-bottom: 1px solid #e2e8f0;
  font-weight: 900;
  color: #0f172a;
}
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  border-radius: 999px;
  background: #cbd5e1;
}
</style>
