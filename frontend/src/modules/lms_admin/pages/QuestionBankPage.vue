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
              {{ getCategoryName(scope.row.categoryId) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="questionType" label="Loại" width="130" align="center">
          <template #default="scope">
            <el-tag effect="plain" type="info">{{ scope.row.questionType === 'SINGLE_CHOICE' ? 'Một đáp án' : 'Nhiều đáp án' }}</el-tag>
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
        <div class="flex-1 overflow-y-auto pr-2 space-y-5">
          <div>
            <label class="block text-sm font-bold text-slate-700 mb-1">Chủ đề (Category) <span class="text-red-500">*</span></label>
            <el-select v-model="form.categoryId" placeholder="Chọn danh mục chuẩn..." class="w-full">
              <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
            </el-select>
            <p class="text-[11px] text-slate-400 mt-1 italic">* Nếu không thấy chủ đề cần tìm, hãy vào nút Quản lý Danh mục ngoài màn hình chính.</p>
          </div>

          <div>
            <label class="block text-sm font-bold text-slate-700 mb-1">Độ khó <span class="text-red-500">*</span></label>
            <el-select v-model="form.level" class="w-full">
              <el-option label="🟢 Dễ (EASY)" value="EASY" />
              <el-option label="🟡 Trung bình (MEDIUM)" value="MEDIUM" />
              <el-option label="🔴 Khó (HARD)" value="HARD" />
            </el-select>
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
                <el-radio v-model="correctIndex" :label="index" size="large" @change="markCorrectOption(index)">
                  <span class="sr-only">Đúng</span>
                </el-radio>
                <el-input v-model="opt.content" placeholder="Nhập nội dung đáp án..." class="flex-1" :class="{ '!border-green-500': opt.isCorrect }" />
                <el-button type="danger" text circle @click="removeOption(index)">✖</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="pt-4 mt-auto border-t border-slate-200 flex justify-end gap-3">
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

// State quản lý danh mục (Category Manager)
const showCategoryManager = ref(false);
const newCatName = ref('');

// Drawer Form State
const showDrawer = ref(false);
const editingId = ref<number | null>(null);
const isSubmitting = ref(false);
const correctIndex = ref(0);

const form = reactive({
    content: '',
    categoryId: null as number | null, 
    questionType: 'SINGLE_CHOICE',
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
        if (res.code === 1000) {
           categories.value = res.result;
        }
    } catch (error) {
        console.error('Lỗi khi tải danh mục', error);
    }
};

// 🌟 HÀM MỚI: Dò ID để lấy Tên danh mục hiển thị ra Bảng
const getCategoryName = (id: number | null) => {
    if (!id) return 'Chưa phân loại';
    const cat = categories.value.find((c: any) => c.id === id);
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
  form.options = [
    { content: '', isCorrect: true },
    { content: '', isCorrect: false }
  ];
  correctIndex.value = 0;
  showDrawer.value = true;
};

const openEditDrawer = (row: QuestionBank) => {
  editingId.value = row.id;
  form.content = row.content;
  form.level = row.level || 'EASY';
  form.categoryId = row.categoryId || null;

  if (row.options && row.options.length > 0) {
    form.options = row.options.map(opt => ({
      content: opt.content,
      isCorrect: opt.is_correct
    }));
    const idx = form.options.findIndex(o => o.isCorrect);
    correctIndex.value = idx !== -1 ? idx : 0;
  }
  showDrawer.value = true;
};

const addOption = () => { form.options.push({ content: '', isCorrect: false }); };
const removeOption = (index: number) => {
  if (form.options.length <= 2) { ElMessage.warning('Phải có ít nhất 2 đáp án!'); return; }
  form.options.splice(index, 1);
};

const markCorrectOption = (selectedIndex: number) => {
  form.options.forEach((opt, idx) => { opt.isCorrect = (idx === selectedIndex); });
};

const handleSave = async () => {
  if (!form.content.trim() || form.categoryId === null || form.options.some(o => !o.content.trim())) {
    ElMessage.warning('Vui lòng nhập đầy đủ Chủ đề, Câu hỏi và các Đáp án!');
    return;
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
    'Bạn có chắc chắn muốn xóa câu hỏi này không? Hành động này sẽ xóa luôn cả các đáp án đi kèm và không thể hoàn tác.',
    'Cảnh báo xóa',
    {
      confirmButtonText: 'Xóa ngay',
      cancelButtonText: 'Hủy bỏ',
      type: 'warning',
      center: true
    }
  ).then(async () => {
    try {
      await QuestionBankService.deleteQuestion(id);
      ElMessage.success('Đã xóa câu hỏi thành công!');
      await fetchQuestions();
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Có lỗi xảy ra khi xóa!');
    }
  }).catch(() => {
    // User cancelled
  });
};
</script>