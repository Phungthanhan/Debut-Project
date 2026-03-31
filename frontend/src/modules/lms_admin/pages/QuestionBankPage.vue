<template>
  <div class="p-6 max-w-7xl mx-auto">
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 mb-8">
      <div>
        <h1 class="text-2xl font-bold text-slate-800">🗄️ Ngân hàng Câu hỏi</h1>
        <p class="text-slate-500 text-sm mt-1">Quản lý kho câu hỏi tập trung cho mọi bài kiểm tra</p>
      </div>
      <div class="flex flex-wrap gap-3">
        <el-select v-model="filterLevel" placeholder="Lọc độ khó" clearable class="w-40" @change="fetchQuestions">
          <el-option label="🟢 Dễ (EASY)" value="EASY" />
          <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
          <el-option label="🔴 Khó (HARD)" value="HARD" />
        </el-select>

        <el-select v-model="filterCategoryId" placeholder="Lọc theo Chủ đề" clearable class="w-48" @change="fetchQuestions">
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>

        <el-button @click="showCategoryManager = true">⚙️ Quản lý Danh mục</el-button>

        <el-button type="primary" class="!bg-indigo-600 !border-none" @click="openDrawer">
          ➕ Thêm Câu Hỏi
        </el-button>
      </div>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-slate-200 p-1" v-loading="isLoading">
      <el-table :data="questions" style="width: 100%" stripe>
        <el-table-column type="index" label="STT" width="60" align="center" />

        <el-table-column prop="content" label="Nội dung câu hỏi" min-width="300">
          <template #default="scope">
            <span class="font-medium text-slate-700">{{ scope.row.content }}</span>
            <div class="text-xs text-slate-400 mt-1">Có {{ scope.row.options?.length || 0 }} đáp án</div>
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
            <el-tag type="primary" effect="plain" round>
              {{ getCategoryName(scope.row) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="questionType" label="Loại" width="160" align="center">
          <template #default="scope">
            <el-tag :effect="scope.row.questionType === 'MULTIPLE_CHOICE' ? 'dark' : 'plain'" :type="scope.row.questionType === 'MULTIPLE_CHOICE' ? 'warning' : 'info'">
              {{ scope.row.questionType === 'SINGLE_CHOICE' ? '1 Đáp án đúng' : 'Nhiều đáp án đúng' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="120" align="center">
          <template #default="scope">
            <el-button type="primary" link @click="openEditDrawer(scope.row)">Sửa</el-button>
            <el-button type="danger" link @click="handleDeleteQuestion(scope.row.id)">Xóa</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!isLoading && questions.length === 0" description="Kho câu hỏi đang trống" />
    </div>

    <el-dialog v-model="showCategoryManager" title="⚙️ Quản lý Danh mục Master" width="500px" destroy-on-close>
      <div class="space-y-4">
        <div class="flex gap-2">
          <el-input v-model="newCatName" placeholder="Tên danh mục mới (ví dụ: Marketing)..." @keyup.enter="handleAddCategory" />
          <el-button type="success" @click="handleAddCategory">Thêm</el-button>
        </div>
        <el-table :data="categories" size="small" border max-height="300">
          <el-table-column prop="name" label="Tên danh mục" />
          <el-table-column label="Thao tác" width="80" align="center">
            <template #default="scope">
                <el-button type="danger" link @click="handleDeleteCategory(scope.row.id)">Xóa</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-drawer v-model="showDrawer" :title="editingId ? '✏️ Chỉnh Sửa Câu Hỏi' : '✨ Thêm Câu Hỏi Mới'" size="600px" destroy-on-close>
      <div class="flex flex-col h-full">
        <div class="flex-1 overflow-y-auto pr-2 space-y-5 pb-6">
          
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-bold text-slate-700 mb-1">Chủ đề <span class="text-red-500">*</span></label>
              <el-select v-model="form.categoryId" placeholder="Chọn danh mục..." class="w-full">
                <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
              </el-select>
            </div>
            <div>
              <label class="block text-sm font-bold text-slate-700 mb-1">Độ khó <span class="text-red-500">*</span></label>
              <el-select v-model="form.level" class="w-full">
                <el-option label="🟢 Dễ (EASY)" value="EASY" />
                <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
                <el-option label="🔴 Khó (HARD)" value="HARD" />
              </el-select>
            </div>
          </div>

          <div>
            <label class="block text-sm font-bold text-slate-700 mb-2">Loại câu hỏi <span class="text-red-500">*</span></label>
            <el-radio-group v-model="form.questionType" class="w-full flex" @change="handleTypeChange">
              <el-radio-button label="SINGLE_CHOICE" class="flex-1 text-center">◉ 1 Đáp án đúng</el-radio-button>
              <el-radio-button label="MULTIPLE_CHOICE" class="flex-1 text-center">☑ Nhiều đáp án đúng</el-radio-button>
            </el-radio-group>
          </div>

          <div>
            <label class="block text-sm font-bold text-slate-700 mb-1">Nội dung câu hỏi <span class="text-red-500">*</span></label>
            <el-input v-model="form.content" type="textarea" :rows="3" placeholder="Nhập nội dung câu hỏi..." />
          </div>

          <div class="border-t border-slate-200 pt-4">
            <div class="flex justify-between items-center mb-3">
              <label class="block text-sm font-bold text-slate-700">Các đáp án <span class="text-red-500">*</span></label>
              <el-button size="small" plain type="primary" @click="addOption">+ Thêm đáp án</el-button>
            </div>

            <div class="space-y-3">
              <div v-for="(opt, index) in form.options" :key="index" class="flex items-center gap-3">
                
                <el-radio v-if="form.questionType === 'SINGLE_CHOICE'" v-model="correctIndex" :label="index" size="large" @change="markCorrectOption(index)">
                  <span class="sr-only">Đúng</span>
                </el-radio>

                <el-checkbox v-else v-model="opt.isCorrect" size="large"></el-checkbox>

                <el-input v-model="opt.content" placeholder="Nhập nội dung đáp án..." class="flex-1" :class="{ '!border-green-500 bg-green-50/30': form.questionType === 'SINGLE_CHOICE' ? index === correctIndex : opt.isCorrect }" />
                
                <el-button type="danger" text circle @click="removeOption(index)">✖</el-button>
              </div>
            </div>
            <p class="text-xs text-slate-500 mt-3 italic" v-if="form.questionType === 'MULTIPLE_CHOICE'">
              * Tích vào các ô vuông bên trái để chỉ định những đáp án đúng (có thể tích 2, 3 hoặc cả 4).
            </p>
          </div>
        </div>

        <div class="pt-4 mt-auto border-t border-slate-200 flex justify-end gap-3 bg-white">
          <el-button @click="showDrawer = false">Hủy bỏ</el-button>
          <el-button type="primary" class="!bg-indigo-600 !border-none" @click="handleSave" :loading="isSubmitting">
            💾 Lưu vào kho
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { QuestionBankService, type QuestionBank } from '../services/question-bank.service';
import request from '@/shared/services/request';

// State quản lý danh sách & lọc
const questions = ref<QuestionBank[]>([]);
const categories = ref<any[]>([]); 
const isLoading = ref(false);
const filterLevel = ref('');
const filterCategoryId = ref<number | null>(null);

// State quản lý danh mục
const showCategoryManager = ref(false);
const newCatName = ref('');

// Drawer Form State
const showDrawer = ref(false);
const editingId = ref<number | null>(null);
const isSubmitting = ref(false);
const correctIndex = ref(0); // Dùng cho Single Choice

const form = reactive({
    content: '',
    categoryId: null as number | null, 
    questionType: 'SINGLE_CHOICE', // Mặc định là 1 đáp án
    level: 'EASY',
    options: [
        { content: '', isCorrect: true },
        { content: '', isCorrect: false }
    ]
});

// --- API CATEGORY ---
const fetchCategories = async () => {
    try {
        const res: any = await request.get('/admin/lms/categories'); 
        if (res.code === 1000) categories.value = res.result;
    } catch (error) {}
};

const getCategoryName = (row: any) => {
    const id = row.categoryId || row.category_id;
    if (!id) return 'Chưa phân loại';
    const cat = categories.value.find((c: any) => c.id == id);
    return cat ? cat.name : 'Chưa phân loại';
};

const handleAddCategory = async () => {
  if (!newCatName.value.trim()) return;
  try {
    const res: any = await request.post('/admin/lms/categories', { name: newCatName.value });
    if (res.code === 1000) {
      ElMessage.success('Đã thêm danh mục mới');
      newCatName.value = '';
      await fetchCategories();
    }
  } catch (e) { ElMessage.error('Không thể thêm danh mục'); }
};

const handleDeleteCategory = (id: number) => {
  ElMessageBox.confirm('Xóa danh mục này có thể ảnh hưởng đến các câu hỏi liên quan. Bạn chắc chứ?', 'Cảnh báo', {
    type: 'warning', confirmButtonText: 'Xóa ngay', cancelButtonText: 'Hủy'
  }).then(async () => {
    await request.delete(`/admin/lms/categories/${id}`);
    await fetchCategories();
    ElMessage.success('Đã xóa danh mục');
  }).catch(() => {});
};

// --- API QUESTIONS ---
const fetchQuestions = async () => {
  isLoading.value = true;
  try {
    const params = new URLSearchParams();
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

// --- Logic Form ---
const openDrawer = () => {
  editingId.value = null;
  form.content = '';
  form.categoryId = null;
  form.level = 'EASY';
  form.questionType = 'SINGLE_CHOICE';
  form.options = [
    { content: '', isCorrect: true },
    { content: '', isCorrect: false }
  ];
  correctIndex.value = 0;
  showDrawer.value = true;
};

const openEditDrawer = (row: any) => {
  editingId.value = row.id;
  form.content = row.content;
  form.level = row.level || 'EASY';
  form.categoryId = row.categoryId || row.category_id || null;
  form.questionType = row.questionType || row.question_type || 'SINGLE_CHOICE';

  if (row.options && row.options.length > 0) {
    form.options = row.options.map((opt: any) => ({
      content: opt.content,
      isCorrect: opt.isCorrect !== undefined ? opt.isCorrect : opt.is_correct
    }));
    
    // Nếu là Single Choice, tìm index để set cho Radio button
    if (form.questionType === 'SINGLE_CHOICE') {
      const idx = form.options.findIndex((o: any) => o.isCorrect);
      correctIndex.value = idx !== -1 ? idx : 0;
      markCorrectOption(correctIndex.value);
    }
  }
  showDrawer.value = true;
};

// 🌟 Logic an toàn: Chuyển từ "Nhiều đáp án" về "1 đáp án" sẽ tự động reset về 1 cái tick
const handleTypeChange = (val: string) => {
  if (val === 'SINGLE_CHOICE') {
    const firstCorrect = form.options.findIndex(o => o.isCorrect);
    correctIndex.value = firstCorrect !== -1 ? firstCorrect : 0;
    markCorrectOption(correctIndex.value);
  }
};

const addOption = () => { form.options.push({ content: '', isCorrect: false }); };
const removeOption = (index: number) => {
  if (form.options.length <= 2) { ElMessage.warning('Phải có ít nhất 2 đáp án!'); return; }
  form.options.splice(index, 1);
  if (form.questionType === 'SINGLE_CHOICE' && correctIndex.value === index) {
      correctIndex.value = 0;
      markCorrectOption(0);
  } else if (form.questionType === 'SINGLE_CHOICE' && correctIndex.value > index) {
      correctIndex.value -= 1;
  }
};

const markCorrectOption = (selectedIndex: number) => {
  if (form.questionType === 'SINGLE_CHOICE') {
    form.options.forEach((opt, idx) => { opt.isCorrect = (idx === selectedIndex); });
  }
};

const handleSave = async () => {
  if (!form.content.trim() || form.categoryId === null || form.options.some(o => !o.content.trim())) {
    ElMessage.warning('Vui lòng nhập đầy đủ Chủ đề, Câu hỏi và các Đáp án!');
    return;
  }

  // 🌟 Validate: Đã là Nhiều đáp án thì phải chọn ít nhất 1 cái đúng
  if (form.questionType === 'MULTIPLE_CHOICE') {
      const correctCount = form.options.filter(o => o.isCorrect).length;
      if (correctCount === 0) {
          ElMessage.warning('Bạn chưa chọn đáp án đúng nào cả! Hãy tích vào các ô vuông bên trái.');
          return;
      }
  }

  isSubmitting.value = true;
  try {
    if (editingId.value) {
      await QuestionBankService.updateQuestion(editingId.value, form as any);
      ElMessage.success('Cập nhật câu hỏi thành công!');
    } else {
      await QuestionBankService.createQuestion(form as any);
      ElMessage.success('Đã thêm câu hỏi thành công!');
    }
    showDrawer.value = false;
    await fetchQuestions();
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || 'Lỗi khi lưu câu hỏi!');
  } finally { isSubmitting.value = false; }
};

const handleDeleteQuestion = (id: number) => {
  ElMessageBox.confirm(
    'Bạn chắc chắn muốn xóa câu hỏi này không? (Không thể hoàn tác)',
    'Cảnh báo xóa',
    { confirmButtonText: 'Xóa ngay', cancelButtonText: 'Hủy bỏ', type: 'warning', center: true }
  ).then(async () => {
    try {
      await QuestionBankService.deleteQuestion(id);
      ElMessage.success('Đã xóa câu hỏi!');
      await fetchQuestions();
    } catch (error: any) {}
  }).catch(() => {});
};
</script>